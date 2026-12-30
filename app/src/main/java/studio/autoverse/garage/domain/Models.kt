package studio.autoverse.garage

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID
import kotlin.math.roundToInt

enum class Brand(val cn:String,val title:String,val accent:Long) {
    BYD("比亚迪","BYD",0xFF067F91), MERCEDES("奔驰","Mercedes-Benz",0xFF18334C),
    BMW("宝马","BMW",0xFF1252C2), AUDI("奥迪","Audi",0xFF242629), XIAOMI("小米","Xiaomi EV",0xFF141723)
}
enum class Power(val label:String){ EV("纯电"), GAS("燃油"), PHEV("插电混动") }
data class CarModel(
    val id:String, val brand:Brand, val name:String, val trim:String, val body:String,
    val power:Power, val electricKm:Int, val gasKm:Int, val consumption:Double,
    val roof:Boolean=true, val ventilated:Boolean=true, val year:Int=2024
)
object BrandRepository {
    // Fictional metrics, not homologated vehicle specifications.
    val all=listOf(
        CarModel("byd0",Brand.BYD,"汉 EV","荣耀版 715KM","轿车",Power.EV,715,0,14.8),
        CarModel("byd1",Brand.BYD,"唐 DM-i","荣耀版 112KM","SUV",Power.PHEV,112,1040,5.8),
        CarModel("benz0",Brand.MERCEDES,"S 级","S 450 L 4MATIC","轿车",Power.GAS,0,820,9.1),
        CarModel("benz1",Brand.MERCEDES,"EQS","EQS 450+","轿车",Power.EV,810,0,17.2),
        CarModel("bmw0",Brand.BMW,"i7","xDrive60L","轿车",Power.EV,650,0,19.1,roof=false),
        CarModel("bmw1",Brand.BMW,"X5","xDrive40Li","SUV",Power.GAS,0,860,9.6),
        CarModel("audi0",Brand.AUDI,"A6L","45 TFSI quattro","轿车",Power.GAS,0,1122,7.8,ventilated=false),
        CarModel("audi1",Brand.AUDI,"e-tron GT","quattro","轿跑",Power.EV,480,0,20.3,roof=false),
        CarModel("ocean",Brand.BYD,"宋 PLUS EV","海洋系列","SUV",Power.EV,605,0,15.2),
        CarModel("maybach",Brand.MERCEDES,"迈巴赫 S 480","S 480 4MATIC","轿车",Power.GAS,0,496,10.6),
        CarModel("su7",Brand.XIAOMI,"Xiaomi SU7","SU7","轿跑",Power.EV,542,0,14.1)
    )
    fun get(id:String)=all.first { it.id==id }
    fun create(model:CarModel):Vehicle {
        val n=all.indexOf(model)
        return Vehicle(modelId=model.id,nickname=if(model.id=="ocean")"汪汪警长" else model.name,
            battery=if(model.electricKm>0) listOf(82,76,0,89,72,0,0,84,83,0,83)[n] else null,
            fuel=if(model.gasKm>0) listOf(0,81,62,0,0,73,74,0,0,27,0)[n] else null,
            mileage=listOf(12860,6923,18570,8651,5621,9218,12172,4832,6230,3462,987)[n],temp=if(model.id=="su7")25 else 23)
    }
}

@Entity(tableName="vehicles")
data class Vehicle(
    @PrimaryKey val id:String=UUID.randomUUID().toString(),
    val modelId:String, val nickname:String, val plate:String="",
    val paint:Int=0, val side:Boolean=false, val favorite:Boolean=false,
    val battery:Int?, val fuel:Int?, val mileage:Int,
    val locked:Boolean=true, val engine:Boolean=false, val door:Boolean=false,
    val windows:Int=0, val roofOpen:Boolean=false, val trunk:Boolean=false,
    val ac:Boolean=false, val temp:Int=23, val fan:Int=3, val direction:Int=0,
    val recirculate:Boolean=false, val heat:Int=0, val cool:Int=0,
    val fogFront:Boolean=false, val fogRear:Boolean=false,
    val lowTire:Boolean=false, val updated:Long=System.currentTimeMillis(),
    val log:String="", val trips:String=""
) {
    val model get()=BrandRepository.get(modelId)
    val brand get()=model.brand
    val range get()=((model.electricKm*(battery?:0)+model.gasKm*(fuel?:0))/100.0).roundToInt()
    val energy get()=listOfNotNull(battery?.let{"电量 $it%"},fuel?.let{"燃油 $it%"}).joinToString("   ")
    val lockText get()=if(locked) "已锁车" else "未锁车"
    val windowText get()=listOf("已关闭","透气中","已打开")[windows]
    val acText get()=if(ac) "$temp°C · $fan 档" else "已关闭"
    val warnings get()=listOfNotNull("左前轮胎压偏低".takeIf{lowTire},"车门未关".takeIf{door},
        "后备箱未关".takeIf{trunk},"车窗未关".takeIf{windows>0},"天窗未关".takeIf{roofOpen},
        "剩余续航较低".takeIf{range<60})
    val pressures get()=listOf(if(lowTire) 178 else 248,246,251,250)
}
val paints=listOf("原色","冰川蓝","暮光金","玫瑰红","石墨灰")
val directions=listOf("吹面","吹脚","面脚","挡风")
enum class Cmd(val title:String) {
    LOCK("车锁"), HORN("鸣笛"), FLASH("闪灯"), DOOR("车门"), WINDOW("车窗"),
    VENT("车窗透气"), ROOF("天窗"), TRUNK("后备箱"), ENGINE("动力"),
    AC("空调"), TEMP("温度"), FAN("风量"), AIR("风向"), LOOP("内循环"),
    HEAT("座椅加热"), COOL("座椅通风"), FRONT("前除雾"), REAR("后除雾"),
    TIRE("胎压检测"), CHARGE("充电"), REFUEL("加油"), DRIVE("添加 20 km 行程")
}
fun Vehicle.supports(cmd:Cmd)=when(cmd){
    Cmd.COOL->model.ventilated
    Cmd.ROOF->model.roof
    Cmd.CHARGE->battery!=null
    Cmd.REFUEL->fuel!=null
    else->true
}
fun Vehicle.action(cmd:Cmd)=when(cmd){
    Cmd.LOCK->if(locked)"解锁" else "锁车"
    Cmd.WINDOW->if(windows==0)"开窗" else "关窗"
    Cmd.VENT->if(windows==1)"关闭透气" else "车窗透气"
    Cmd.ENGINE->if(engine)"关闭动力" else "启动动力"
    Cmd.AC->if(ac)"关闭空调" else "开启空调"
    Cmd.TIRE->if(lowTire)"恢复正常胎压" else "测试低胎压提醒"
    Cmd.REFUEL->"加满燃油"
    Cmd.CHARGE->"充至 100%"
    else->cmd.title
}
fun level(i:Int)=if(i==0)"关闭" else "$i 档"
fun Vehicle.active(c:Cmd)=when(c){
    Cmd.LOCK->locked
    Cmd.DOOR->door
    Cmd.WINDOW->windows==2
    Cmd.VENT->windows==1
    Cmd.ROOF->roofOpen
    Cmd.TRUNK->trunk
    Cmd.ENGINE->engine
    Cmd.AC->ac
    Cmd.LOOP->recirculate
    Cmd.HEAT->heat>0
    Cmd.COOL->cool>0
    Cmd.FRONT->fogFront
    Cmd.REAR->fogRear
    Cmd.TIRE->lowTire
    else->false
}
