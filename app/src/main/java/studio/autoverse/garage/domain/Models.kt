package studio.autoverse.garage

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID
import kotlin.math.roundToInt

enum class Brand(val cn:String,val title:String,val accent:Long) {
    BYD("比亚迪","BYD",0xFF067F91), MERCEDES("奔驰","Mercedes-Benz",0xFF18334C),
    BMW("宝马","BMW",0xFF1252C2), AUDI("奥迪","Audi",0xFF242629), XIAOMI("小米","Xiaomi EV",0xFF141723),
    CHERY("奇瑞汽车","CHERY",0xFF409ED3),
    APOLLO("阿波罗","APOLLO",0xFFFF6726), AIR("战斗机","AVIATION",0xFF61DEFF)
}
enum class Power(val label:String){ EV("纯电"), GAS("燃油"), PHEV("插电混动") }
data class CarModel(
    val id:String, val brand:Brand, val name:String, val trim:String, val body:String,
    val power:Power, val electricKm:Int, val gasKm:Int, val consumption:Double,
    val roof:Boolean=true, val ventilated:Boolean=true, val year:Int?=null
)
object BrandRepository {
    // Fictional metrics, not homologated vehicle specifications.
    val all=listOf(
        CarModel("byd0",Brand.BYD,"汉 EV","荣耀版 715KM","轿车",Power.EV,715,0,14.8),
        CarModel("byd1",Brand.BYD,"唐 DM-i","荣耀版 112KM","SUV",Power.PHEV,112,1040,5.8),
        CarModel("bmw0",Brand.BMW,"i7","xDrive60L","轿车",Power.EV,650,0,19.1,roof=false),
        CarModel("bmw1",Brand.BMW,"X5","xDrive40Li","SUV",Power.GAS,0,860,9.6),
        CarModel("audi0",Brand.AUDI,"A6L","45 TFSI quattro","轿车",Power.GAS,0,1122,7.8,ventilated=false),
        CarModel("ocean",Brand.BYD,"宋 PLUS EV","海洋系列","SUV",Power.EV,605,0,15.2),
        CarModel("maybach",Brand.MERCEDES,"迈巴赫 S 480","S 480 4MATIC","轿车",Power.GAS,0,496,10.6),
        CarModel("su7",Brand.XIAOMI,"Xiaomi SU7","SU7","轿跑",Power.EV,542,0,14.1),
        CarModel("s680",Brand.MERCEDES,"迈巴赫 S 680","S 680 4MATIC","轿车",Power.GAS,0,788,12.4),
        CarModel("e300l",Brand.MERCEDES,"E 300 L","长轴距豪华型","轿车",Power.GAS,0,892,7.4),
        CarModel("horch",Brand.AUDI,"A8L 霍希","Horch 创始人版","轿车",Power.GAS,0,910,9.4),
        CarModel("rs7",Brand.AUDI,"RS 7","Sportback quattro","轿跑",Power.GAS,0,763,11.9),
        CarModel("arrizoPro",Brand.CHERY,"艾瑞泽8 PRO","PRO","轿车",Power.GAS,0,869,7.3,year=2027),
        CarModel("arrizo",Brand.CHERY,"艾瑞泽8","1.6T","轿车",Power.GAS,0,881,7.0),
        CarModel("evo",Brand.APOLLO,"Project EVO","Apollo","超级跑车",Power.GAS,0,485,22.0,roof=false),
        CarModel("f35",Brand.AIR,"F-35A","Lightning II","战斗机",Power.GAS,0,1800,520.0,roof=false,ventilated=false)
    )
    fun get(id:String)=all.first { it.id==id }
    fun create(model:CarModel):Vehicle {
        val (level,km)=when(model.id){
            "byd0" -> 82 to 12860
            "byd1" -> 76 to 6923
            "bmw0" -> 72 to 5621
            "bmw1" -> 73 to 9218
            "audi0" -> 74 to 12172
            "ocean" -> 83 to 6230
            "maybach" -> 27 to 3462
            "su7" -> 83 to 987
            "s680" -> 62 to 4423
            "e300l" -> 70 to 7106
            "horch" -> 79 to 8656
            "rs7" -> 68 to 3551
            "arrizoPro" -> 45 to 4583
            "arrizo" -> 53 to 3096
            "evo" -> 78 to 1248
            "f35" -> 92 to 0
            else -> error("Missing defaults for "+model.id)
        }
        return Vehicle(modelId=model.id,nickname=if(model.id=="ocean")"汪汪警长" else model.name,
            battery=level.takeIf{model.electricKm>0},
            fuel=if(model.power==Power.PHEV)81 else level.takeIf{model.gasKm>0},
            mileage=km,temp=when(model.brand){Brand.XIAOMI->25;Brand.CHERY->22;else->23})
    }

    // Keep retired rows intact for upgrades, but never resolve their missing model or assets.
    private val activeIds=all.map{it.id}.toSet()
    fun visible(cars:List<Vehicle>)=cars.filter{it.modelId in activeIds}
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
    val aircraft get()=brand==Brand.AIR
    val viewLabel get()=if(side)"侧视图" else "前侧视图"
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
    Cmd.DOOR->if(aircraft){if(door)"关闭舱盖" else "打开舱盖"}else cmd.title
    Cmd.FRONT->if(aircraft){if(fogFront)"关闭航灯" else "打开航灯"}else cmd.title
    Cmd.LOCK->if(locked)"解锁" else "锁车"
    Cmd.WINDOW->if(windows==0)"开窗" else "关窗"
    Cmd.VENT->if(windows==1)"关闭透气" else "车窗透气"
    Cmd.ENGINE->if(aircraft){if(engine)"关闭引擎" else "启动引擎"}else if(engine)"关闭动力" else "启动动力"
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
