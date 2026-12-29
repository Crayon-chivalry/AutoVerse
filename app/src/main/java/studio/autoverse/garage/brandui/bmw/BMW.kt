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

@Composable fun BMWHomeScreen(){
    val a=app
    val v=a.v
    Box(Modifier.fillMaxSize()){
    PageBody(0){
        Column(Modifier.background(White)){
            Row(Modifier.fillMaxWidth().padding(start=20.dp,end=7.dp,top=5.dp),verticalAlignment=Alignment.CenterVertically){
                Emblem(Brand.BMW);Gap(10)
                Txt("BMW "+v.nickname,18,sk.fg,Bold,Modifier.weight(1f),1)
                Tool(Icons.Outlined.NotificationsNone,"消息记录"){a.go(Page.MESSAGES)}
            }
            Column(Modifier.padding(horizontal=22.dp,vertical=9.dp).clickable{a.go(Page.STATUS)}){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Glyph(if(v.warnings.isEmpty())Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                        size=26,color=if(v.warnings.isEmpty())Color(0xFF007E5D) else Color(0xFFD65C1C))
                    Gap(10)
                    Txt(if(v.warnings.isEmpty())"车辆状态良好" else "查看车辆提醒",25,sk.fg,Bold)
                    Gap(7);Glyph(Icons.Outlined.ChevronRight,size=22)
                }
                Gap(3);Indicator()
            }
            Box(Modifier.fillMaxWidth()){
                Canvas(Modifier.matchParentSize()){
                    val h=size.height;val w=size.width
                    drawPath(Path().apply{moveTo(0f,h*.57f);lineTo(w,h*.18f);lineTo(w,h);lineTo(0f,h);close()},
                        Brush.linearGradient(listOf(Color(0xFFE4EFFB),Color(0xFF86ACDD))))
                    drawPath(Path().apply{moveTo(0f,h*.89f);lineTo(w,h*.54f);lineTo(w,h);lineTo(0f,h);close()},
                        White.copy(.22f))
                }
                Column{
                    Showcase(.93f,Color(0xFF173667));Gap(15)
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF0848A5)).clickable{a.go(Page.ENERGY)}
                .padding(horizontal=21.dp,vertical=16.dp),verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){
                    Txt(if(v.battery!=null)"电动续航" else "燃油续航",13,White.copy(.86f))
                    Txt("${v.range} km",29,White,Medium)
                }
                Column(Modifier.weight(1f)){
                    Txt(v.energy,14,White,Medium);Gap(8)
                    BatteryBar(v.battery?:v.fuel?:0,White,White.copy(.26f))
                }
                Gap(15);Glyph(Icons.Outlined.ChevronRight,color=White)
            }
        }
        Column(Modifier.padding(horizontal=16.dp)){
            Warning()
            Gap(12)
            Panel(pad=16){
                Row(Modifier.fillMaxWidth().clickable{a.go(Page.CONTROL)},verticalAlignment=Alignment.CenterVertically){
                    Txt("远程服务",18,sk.fg,Bold,Modifier.weight(1f))
                    Txt(v.lockText,14,sk.dim);Gap(6);Glyph(Icons.Outlined.ChevronRight,size=19)
                }
                Gap(9);Line()
                Row{
                    listOf(Cmd.LOCK,Cmd.FLASH,Cmd.HORN).forEach{Quick(it,Modifier.weight(1f),sk.accent)}
                    Column(Modifier.weight(1f).clickable{a.go(Page.CONTROL)}.padding(vertical=14.dp),
                        horizontalAlignment=Alignment.CenterHorizontally){
                        Glyph(Icons.Outlined.MoreHoriz,size=25,color=sk.accent);Gap(7);Txt("更多",13,sk.accent,Medium)
                    }
                }
            }
            Gap(12)
            Panel(pad=16){
                LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,v.acText)
                Line();LinkRow(Page.TRIPS,Icons.Outlined.Route,"${v.mileage} km")
                Line();LinkRow(Page.STATUS,Icons.Outlined.DirectionsCar,v.state(Cmd.ENGINE))
                Line();LinkRow(Page.ENERGY,Icons.Outlined.Bolt,if(v.battery!=null)"充电管理" else "燃油管理")
            }

        }
        Gap(74)
    }
    Box(Modifier.align(Alignment.BottomCenter)){BrandTabs(Brand.BMW)}
    }
}
@Composable fun BMWStatusScreen(){
    val a=app
    val v=a.v
    PageBody{
        Heading("车辆检查")
        Warning()
        Panel{
            Txt("轮胎状态",18,sk.fg,Bold);Gap(12)
            Row(Modifier.fillMaxWidth().clickable{a.go(Page.TIRES)},horizontalArrangement=Arrangement.SpaceBetween){
                listOf("左前","右前","左后","右后").forEachIndexed{i,t->
                    Column{
                        Txt(t,12,sk.dim)
                        Txt("${v.pressures[i]}",22,if(i==0 && v.lowTire)Color(0xFFD75D11) else sk.accent,Bold)
                        Txt("kPa",12,sk.dim)
                    }
                }
            }
        }
        Gap(13);Panel{StatusRows()}
        Gap(13);Action("查看远程服务",Icons.Outlined.Tune){a.go(Page.CONTROL)}
    }
}
@Composable fun BMWControlScreen(){
    val v=app.v
    PageBody{
        Heading("远程服务")
        GroupLabel("车辆安全  /  "+v.lockText)
        Commands(listOf(Cmd.LOCK,Cmd.DOOR,Cmd.TRUNK,Cmd.ENGINE),2)
        GroupLabel("通风与寻车")
        Commands(listOf(Cmd.VENT,Cmd.WINDOW,Cmd.ROOF,Cmd.FLASH,Cmd.HORN),3)
        Gap(10);Panel{LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,v.acText);Line();LinkRow(Page.STATUS,Icons.Outlined.DirectionsCar)}
    }
}
@Composable fun BMWAirConditionScreen(){
    PageBody{
        Heading("座舱预调节")
        Panel{
            ClimateSwitch();Line();Step(Cmd.TEMP)
        }
        Gap(12)
        Panel{
            Row(verticalAlignment=Alignment.CenterVertically){Glyph(Icons.Outlined.Air,size=28,color=sk.accent);Gap(10);Txt("通风设置",17,sk.fg,Bold)}
            Step(Cmd.FAN);AirModes()
        }
        GroupLabel("除雾与循环")
        Panel{CommandList(comfortCommands.take(3))}
        GroupLabel("座椅")
        Panel{CommandList(comfortCommands.drop(3))}
        ClimateNote()
    }
}
