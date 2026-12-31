package studio.autoverse.garage

import android.app.PendingIntent
import android.appwidget.*
import android.content.*
import android.graphics.*
import android.view.View
import android.widget.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal object GarageWidgets {
    private const val OPEN="studio.autoverse.garage.OPEN_WIDGET"
    const val KEY="studio.autoverse.garage.WIDGET_KEY"
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
    private val rendering=Mutex()
    private val flags=PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    private fun prefs(c:Context)=c.getSharedPreferences("widget_vehicles",Context.MODE_PRIVATE)
    fun requestId(intent:Intent)=if(intent.action==OPEN) intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1) else null
    fun bound(c:Context,id:Int)=prefs(c).getString(id.toString(),null)
    fun bind(c:Context,id:Int,vehicle:String?) {
        prefs(c).edit().putString(id.toString(),vehicle).apply()
    }
    fun valid(c:Context,id:Int)=AppWidgetManager.getInstance(c).getAppWidgetInfo(id)?.provider?.packageName==c.packageName
    fun refreshAsync(c:Context){
        val ctx=c.applicationContext
        scope.launch { refresh(ctx) }
    }
    suspend fun refresh(c:Context,changed:String?=null)=withContext(Dispatchers.IO){
        rendering.withLock {
            val manager=AppWidgetManager.getInstance(c)
            val ids=listOf(WideWidget::class.java,MiniWidget::class.java).flatMap { type ->
                manager.getAppWidgetIds(ComponentName(c,type)).map{ it to (type==WideWidget::class.java) }
            }
            if(ids.isEmpty())return@withLock
            val bindings=ids.associate{ it.first to bound(c,it.first) }
            val list=BrandRepository.visible(GarageDb.open(c).vehicles().list()).associateBy{it.id}
            for((id,wide) in ids)runCatching {
                val binding=bindings[id]
                if(binding!=bound(c,id) || (changed!=null && binding!=changed)) return@runCatching
                val v=list[binding]
                if(v==null && binding!=null)bind(c,id,null)
                manager.updateAppWidget(id,views(c,id,wide,v))
            }.onFailure {android.util.Log.e("GarageWidgets","Refresh failed",it)}
        }
    }

    private fun photo(c:Context,v:Vehicle):Bitmap {
        val path="vehicles/"+v.modelId+"_"+(if(v.side)1 else 0)+".png"
        val options=BitmapFactory.Options().apply {inSampleSize=2}
        val bitmap=c.assets.open(path).use{BitmapFactory.decodeStream(it,null,options)!!}
        val dst=Bitmap.createBitmap(400,220,Bitmap.Config.ARGB_8888)
        val canvas=Canvas(dst)
        val scale=minOf(400f/bitmap.width,220f/bitmap.height)
        canvas.translate((400-bitmap.width*scale)/2,(220-bitmap.height*scale)/2)
        canvas.scale(scale,scale)
        val paint=Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        val rgb=vehicleTints[v.paint]
        paint.colorFilter=ColorMatrixColorFilter(ColorMatrix().apply{setScale(rgb.first,rgb.second,rgb.third,1f)})
        canvas.drawBitmap(bitmap,0f,0f,paint)
        val size=androidx.compose.ui.geometry.Size(bitmap.width.toFloat(),bitmap.height.toFloat())
        frontPlate(v.modelId,v.side,size)?.let{
            paint.colorFilter=null;paint.color=Color.WHITE
            canvas.drawRoundRect(it.left,it.top,it.right,it.bottom,1f,1f,paint)
        }
        bitmap.recycle()
        return dst
    }
    private val keys=intArrayOf(R.id.key_0,R.id.key_1,R.id.key_2,R.id.key_3)
    internal fun views(c:Context,id:Int,wide:Boolean,v:Vehicle?,feedback:String?=null):RemoteViews {
        val rv=RemoteViews(c.packageName,if(wide)R.layout.widget_wide else R.layout.widget_mini)
        val configure=Intent(c,WidgetSetup::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
        val setup=PendingIntent.getActivity(c,id,configure,flags)
        val open=Intent(c,MainActivity::class.java).setAction(OPEN)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
        rv.setOnClickPendingIntent(R.id.widget_root,if(v==null)setup else PendingIntent.getActivity(c,id,open,flags))
        rv.setOnClickPendingIntent(R.id.widget_title,setup)
        rv.setContentDescription(R.id.widget_title,"选择绑定车辆")
        if(v==null) {
            rv.setTextViewText(R.id.widget_title,"AutoVerse")
            rv.setTextViewText(R.id.widget_range,"选择车辆")
            rv.setImageViewResource(R.id.widget_car,R.drawable.av_mark)
            if(wide)rv.setViewVisibility(R.id.widget_keys,View.GONE)
            return rv
        }
        val sky=v.aircraft
        val hue=when(v.brand){ Brand.AIR->0xff7de8ff;Brand.APOLLO->0xffff9554;else->0xffc4e2ff }.toInt()
        rv.setInt(R.id.widget_root,"setBackgroundResource",when(v.brand){
            Brand.AIR->R.drawable.widget_air;Brand.APOLLO->R.drawable.widget_evo;else->R.drawable.widget_road})
        rv.setTextViewText(R.id.widget_title,v.nickname)
        rv.setTextViewText(R.id.widget_state,if(wide)feedback?:if(sky)v.viewLabel else v.lockText else "")
        rv.setTextViewText(R.id.widget_range,if(sky)(if(v.engine)"运行中" else "已停机") else "${v.range} km")
        rv.setImageViewBitmap(R.id.widget_car,photo(c,v))
        if(!wide) {
            rv.setTextColor(R.id.widget_range,hue)
            rv.setTextColor(R.id.widget_arrow,hue)
            return rv
        }
        rv.setViewVisibility(R.id.widget_keys,View.VISIBLE)
        rv.setTextViewText(R.id.widget_energy,if(sky)(if(v.door)"舱盖已开" else "舱盖已关") else v.energy)
        val icons=if(sky) intArrayOf(R.drawable.w_power,R.drawable.w_canopy,R.drawable.w_flash,R.drawable.w_side)
            else intArrayOf(if(v.locked)R.drawable.w_unlock else R.drawable.w_lock,R.drawable.w_air,R.drawable.w_flash,R.drawable.w_horn)
        for(i in keys.indices){
            val cmd=command(sky,i)
            val intent=Intent(c,WideWidget::class.java).setAction(KEY)
                .setData(android.net.Uri.parse("garage://widget/"+id+"/"+i+"/"+v.id))
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).putExtra("index",i).putExtra("vehicle",v.id)
            val active=cmd!=null && cmd!=Cmd.LOCK && v.active(cmd)
            val icon=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888)
            c.getDrawable(icons[i])!!.mutate().apply {
                setBounds(0,0,72,72);setTint(if(active)hue else Color.WHITE);draw(Canvas(icon))
            }
            rv.setImageViewBitmap(keys[i],icon)
            rv.setContentDescription(keys[i],cmd?.let{v.action(it)}?:"切换视角")
            rv.setOnClickPendingIntent(keys[i],PendingIntent.getBroadcast(c,id*4+i,intent,flags))
        }
        return rv
    }
    fun command(air:Boolean,index:Int):Cmd?=if(air) listOf(Cmd.ENGINE,Cmd.DOOR,Cmd.FRONT,null)[index]
        else listOf(Cmd.LOCK,Cmd.AC,Cmd.FLASH,Cmd.HORN)[index]
    suspend fun press(c:Context,id:Int,index:Int,vehicle:String) {
        android.util.Log.d("GarageWidgets","press widget=$id key=$index")
        if(index !in 0..3 || !valid(c,id))return
        val feedback=GarageDb.writes.withLock {
            if(bound(c,id)!=vehicle)return
            val dao=GarageDb.open(c).vehicles()
            val v=BrandRepository.visible(dao.list()).find{it.id==vehicle}?:return
            val cmd=command(v.aircraft,index)
            try{
                val updated=if(cmd==null)v.copy(side=!v.side) else VehicleSimulator.apply(v,cmd)
                dao.save(updated)
                android.util.Log.d("GarageWidgets","saved widget=$id action=$cmd")
                GarageDb.widgetChanges.value++
                when(cmd){Cmd.HORN->"已鸣笛";Cmd.FLASH->"已闪灯";else->null}
            }catch(e:IllegalArgumentException){e.message}
        }
        refresh(c,vehicle)
        if(feedback!=null)withContext(Dispatchers.Main){Toast.makeText(c,feedback,Toast.LENGTH_SHORT).show()}
    }
}

abstract class GarageProvider:AppWidgetProvider(){
    override fun onReceive(context:Context,intent:Intent) {
        if(intent.action !in setOf(AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED,AppWidgetManager.ACTION_APPWIDGET_RESTORED,GarageWidgets.KEY)){
            super.onReceive(context,intent)
            return
        }
        val pending=goAsync()
        val c=context.applicationContext
        CoroutineScope(Dispatchers.IO).launch{
            try{
                if(intent.action==GarageWidgets.KEY){
                    GarageWidgets.press(c,intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1),
                        intent.getIntExtra("index",-1),intent.getStringExtra("vehicle").orEmpty())
                }else{
                    if(intent.action==AppWidgetManager.ACTION_APPWIDGET_RESTORED){
                        val old=intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_OLD_IDS).orEmptyIds()
                        val new=intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS).orEmptyIds()
                        old.zip(new).forEach{(from,to)->GarageWidgets.bind(c,to,GarageWidgets.bound(c,from))}
                    }
                    GarageWidgets.refresh(c)
                }
            }catch(e:Exception){android.util.Log.e("GarageWidgets","Widget command failed",e)}
            finally{pending.finish()}
        }
    }
    private fun IntArray?.orEmptyIds()=this?:intArrayOf()
    override fun onDeleted(context:Context,ids:IntArray){ids.forEach{GarageWidgets.bind(context,it,null)}}
}
class MiniWidget:GarageProvider()
class WideWidget:GarageProvider()
