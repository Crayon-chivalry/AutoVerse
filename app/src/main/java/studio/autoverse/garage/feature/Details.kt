package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage

@Composable fun Messages(){
    val v=app.v
    PageBody{
        Heading("消息记录");Warning()
        Section(v.nickname,"最近 40 条操作记录")
        Panel{
            if(v.log.isBlank()) Txt("还没有操作记录。试试在主页闪灯或鸣笛。",14,sk.dim)
            else v.log.lines().forEachIndexed{i,s->
                if(i>0)Line()
                PairRow(s.substringAfter('|').removePrefix("模拟"),s.substringBefore('|'))
            }
        }
    }
}
@Composable fun Tires(){
    val a=app
    val v=a.v
    PageBody{
        Heading("轮胎压力")
        Panel{
            Txt(if(v.lowTire)"左前轮胎压偏低" else "四轮胎压正常",21,if(v.lowTire)Color(0xFFE3692B) else sk.accent,Bold)
            Gap(4);Indicator()
            CarImage(v.model,Modifier.fillMaxWidth().aspectRatio(2.3f),v.paint,true)
            listOf("左前轮","右前轮","左后轮","右后轮").forEachIndexed{i,w->
                PairRow(w,"${v.pressures[i]} kPa",Icons.Outlined.TireRepair)
                if(i<3)Line()
            }
        }
        Gap(18);Action(v.action(Cmd.TIRE)){a.send(Cmd.TIRE)}
        Gap(12);Txt("测试期间，车辆主页与车况页会显示低胎压提醒。",13,sk.dim)
    }
}
@Composable fun Energy(){
    val a=app
    val v=a.v
    PageBody{
        Heading("能源管理")
        Panel{
            Txt("剩余续航",14,sk.dim)
            Txt("${v.range} km",39,sk.fg,FontWeight.Light)
            listOfNotNull(v.battery?.let{Cmd.CHARGE to it},v.fuel?.let{Cmd.REFUEL to it}).forEach{(c,p)->
                PairRow(if(c==Cmd.CHARGE)"电量" else "燃油","$p%",symbol(c,v))
                BatteryBar(p);Gap(14)
                if(p<100)Action(v.action(c)){a.send(c)}
            }
        }
        Gap(14);Panel{LinkRow(Page.TRIPS,Icons.Outlined.Route,"${v.mileage} km")}
        Gap(14);Txt("续航为预估值，随行程变化。",13,sk.dim)
    }
}
@Composable fun Trips(){
    val a=app
    val v=a.v
    val data=v.trips.lines().filter{it.isNotBlank()}+listOf("初始行程 03|18|27","初始行程 02|42|54","初始行程 01|12|18")
    val records=data.take(30).map{it.split('|')}
    val unit=if(v.model.power==Power.EV)"kWh" else "L"
    PageBody{
        Heading("行驶数据");Warning()
        Panel{
            Txt("累计里程",13,sk.dim);Txt("${v.mileage} km",32,sk.fg,Medium)
            PairRow("平均能耗","${v.model.consumption} $unit / 100 km")
            Line();PairRow("最近行程",records.first()[1]+" km · "+records.first()[2]+" 分钟")
            Line();LinkRow(Page.ENERGY,Icons.Outlined.Bolt,"${v.range} km")
        }
        Gap(12);Action(Cmd.DRIVE.title,Icons.Outlined.Route){a.send(Cmd.DRIVE)}
        GroupLabel("行程记录")
        Panel{
            Txt("${records.size} 次  ·  ${records.sumOf{it[1].toInt()}} km  ·  ${records.sumOf{it[2].toInt()}} 分钟",15,sk.accent,Medium)
            Gap(14)
            Row(Modifier.fillMaxWidth().height(85.dp),verticalAlignment=Alignment.Bottom,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                records.take(10).reversed().forEach{r->
                    Box(Modifier.weight(1f).fillMaxHeight(r[1].toFloat()/45f).background(sk.accent.copy(.78f),RoundedCornerShape(3.dp)))
                }
            }
            Gap(8);Txt("最近 ${minOf(records.size,10)} 次行程距离 · 由左至右",12,sk.dim)
            Gap(10)
            records.forEach{r->Line();PairRow(r[0],r[1]+" km  ·  "+r[2]+" 分钟")}
        }
    }
}
