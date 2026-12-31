package studio.autoverse.garage

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Garage(
    val location:String="",val saicIds:Set<String> = emptySet(),
    val followBrand:Boolean=true,val loaded:Boolean=false,val cars:List<Vehicle> = emptyList(),val selected:String?=null,
    val busy:Cmd?=null,val saving:Boolean=false,val notice:String?=null
){
    internal val desktopBrand get()=Desktop.forVehicle(current,followBrand,saicIds)
    // Disambiguate identical names on selection screens without changing saved nicknames.
    val displayNames:Map<String,String> by lazy {
        val groups=cars.groupBy { it.nickname }
        buildMap {
            for ((name, group) in groups) {
                group.sortedBy { it.id }.forEachIndexed { index, car ->
                    put(car.id, if(group.size==1) name else name+" · "+(index+1))
                }
            }
        }
    }
    val current get()=cars.firstOrNull { it.id==selected }
}
class GarageManager(app:Application): AndroidViewModel(app){
    private val repo=VehicleRepository(app)
    private val data=MutableStateFlow(Garage())
    val ui=data.asStateFlow()
    private var noticeJob:Job?=null
    init {
        write { refresh(repo.last()) }
        viewModelScope.launch {
            GarageDb.widgetChanges.collect { if(it>0) GarageDb.writes.withLock {
                data.value=data.value.copy(cars=BrandRepository.visible(repo.cars.list()))
            } }
        }
    }
    private suspend fun refresh(preferred:String?) {
        val list=BrandRepository.visible(repo.cars.list())
        val id=list.find{it.id==preferred}?.id ?: list.firstOrNull()?.id
        repo.choose(id)
        data.value=data.value.copy(loaded=true,cars=list,selected=id,location=id?.let{repo.location(it)}.orEmpty(),followBrand=repo.followBrand(),saicIds=repo.saicIds())
        syncDesktop()
    }
    fun saveLocation(value:String,done:()->Unit)=write(done=done){
        val v=data.value.current?:return@write
        val text=value.trim().take(80)
        repo.saveLocation(v.id,text)
        data.value=data.value.copy(location=text)
    }
    fun setAudiLabel(v:Vehicle,saic:Boolean)=write{
        require(v.brand==Brand.AUDI)
        repo.setSaic(v.id,saic)
        data.value=data.value.copy(saicIds=repo.saicIds())
        if(v.id==data.value.selected) syncDesktop()
    }
    fun setFollowBrand(on:Boolean)=write{
        repo.followBrand(on)
        data.value=data.value.copy(followBrand=on)
        syncDesktop()
    }
    private suspend fun syncDesktop(){
        val target=data.value.desktopBrand
        try {
            withContext(Dispatchers.IO){ Launcher.apply(getApplication<Application>(),target) }
        } catch(e:CancellationException){ throw e }
        catch(e:RuntimeException){
            android.util.Log.w("AutoVerse","Launcher update failed",e)
            inform("桌面图标更新失败，请在我的车库重试")
        }
    }
    private fun write(cmd:Cmd?=null,done:()->Unit={},block:suspend ()->Unit) {
        if(data.value.saving)return
        noticeJob?.cancel()
        data.value=data.value.copy(saving=true,busy=cmd,notice=null)
        viewModelScope.launch {
            var ok=false
            try {
                GarageDb.writes.withLock {
                    val previous=data.value.cars
                    if(data.value.loaded && GarageDb.widgetChanges.value>0)
                        data.value=data.value.copy(cars=BrandRepository.visible(repo.cars.list()))
                    block()
                    if(previous!=data.value.cars) GarageWidgets.refreshAsync(getApplication())
                }
                ok=true
            }
            catch(e:CancellationException){throw e}
            catch(e:IllegalArgumentException){ inform(e.message?:"操作失败") }
            catch(e:Exception){ android.util.Log.e("AutoVerse","Storage",e)
                data.value=data.value.copy(loaded=true)
                inform("本地保存失败，请检查可用空间") }
            finally { data.value=data.value.copy(saving=false,busy=null) }
            if(ok) done()
        }
    }
    private fun inform(text:String){
        noticeJob?.cancel()
        data.value=data.value.copy(notice=text)
        noticeJob=viewModelScope.launch { delay(1900); data.value=data.value.copy(notice=null) }
    }
    fun activate(c:Cmd,enabled:Boolean){
        val v=data.value.current?:return
        if(v.active(c)!=enabled) send(c) else if(!data.value.saving) inform(v.state(c))
    }
    fun flashHorn()=write(Cmd.FLASH){
        val v=data.value.current?:return@write
        delay(550)
        val now=System.currentTimeMillis()
        update(v.copy(updated=now,log=("${clock(now)}|闪灯鸣笛\n"+v.log).trim().lines().take(40).joinToString("\n")))
        inform("已闪灯鸣笛")
    }
    fun ignition(on:Boolean)=write(Cmd.ENGINE){
        val v=data.value.current?:return@write
        delay(500)
        require(!on || v.range>0){"请先补充能源"}
        val label=if(on) "远程启动" else "关闭动力"
        val now=System.currentTimeMillis()
        update(v.copy(ac=on,engine=on,updated=now,log=("${clock(now)}|$label\n"+v.log).trim().lines().take(40).joinToString("\n")))
        inform(if(on)"已启动空调" else "已关闭")
    }
    fun add(m:CarModel,done:()->Unit)=write(done=done) {
        val car=BrandRepository.create(m)
        repo.cars.add(car)
        refresh(car.id)
    }
    fun select(v:Vehicle,done:()->Unit)=write(done=done){ refresh(v.id) }
    fun delete(v:Vehicle,done:()->Unit)=write(done=done){
        repo.cars.delete(v.id)
        repo.saveLocation(v.id,"")
        if(v.id in data.value.saicIds) repo.setSaic(v.id,false)
        refresh(data.value.selected)
        inform("已从本机车库移除")
    }
    private suspend fun update(v:Vehicle){
        repo.cars.save(v)
        data.value=data.value.copy(cars=data.value.cars.map { if(it.id==v.id)v else it }.sortedByDescending{it.favorite})
    }
    fun favorite(v:Vehicle)=write{data.value.cars.find{it.id==v.id}?.let{update(it.copy(favorite=!it.favorite))}}
    fun angle()=write{data.value.current?.let {update(it.copy(side=!it.side))}}
    fun edit(name:String,plate:String,paint:Int,done:()->Unit)=write(done=done){
        val v=data.value.current?:return@write
        update(v.copy(nickname=name.trim().ifEmpty{v.model.name},plate=plate.trim(),paint=paint))
        inform("车辆信息已保存")
    }
    fun send(cmd:Cmd,value:Int=0)=write(cmd){
        val v=data.value.current?:return@write
        if(!v.aircraft && v.brand!=Brand.APOLLO && cmd !in listOf(Cmd.TEMP,Cmd.FAN,Cmd.AIR)) delay(550)
        val next=VehicleSimulator.apply(v,cmd,value)
        update(next)
        if(cmd !in listOf(Cmd.TEMP,Cmd.FAN,Cmd.AIR))
            inform("操作成功 · "+next.log.substringBefore('\n').substringAfter('|'))
    }
}
