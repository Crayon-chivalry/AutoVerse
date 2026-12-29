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

@Composable fun MercedesHomeScreen(){
    val a=app
    val v=a.v
    Column(Modifier.fillMaxSize()){
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){
            Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(sk.bg,Color(0xFF182F49),Color(0xFF385472),sk.bg)))){
                Canvas(Modifier.matchParentSize()){
                    drawOval(Brush.radialGradient(listOf(Color(0xFF94B5D6).copy(.42f),Color.Transparent),
                        Offset(size.width*.54f,size.height*.68f),size.width*.62f),
                        Offset(-size.width*.12f,size.height*.2f),Size(size.width*1.32f,size.height*.86f))
                    drawLine(White.copy(.16f),Offset(0f,size.height*.69f),Offset(size.width,size.height*.69f))
                }
                Column(horizontalAlignment=Alignment.CenterHorizontally){
                    Row(Modifier.fillMaxWidth().padding(start=19.dp,end=8.dp),verticalAlignment=Alignment.CenterVertically){
                        Emblem(Brand.MERCEDES,White);Gap(10)
                        Txt("Mercedes-Benz",17,White,mod=Modifier.weight(1f),family=FontFamily.Serif,lines=1)
                        Tool(Icons.Outlined.NotificationsNone,"消息记录",White){a.go(Page.MESSAGES)}
                    }
                    Gap(17)
                    Txt(v.nickname,31,White,lines=1,family=FontFamily.Serif)
                    Txt(v.plate.ifBlank{v.model.trim},14,Color(0xFFCFDBE9))
                    Gap(8);Showcase(.94f,White)
                    Gap(12)
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal=19.dp)){
                Row(Modifier.fillMaxWidth().clickable{a.go(Page.ENERGY)}.padding(vertical=10.dp),
                    verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){
                        Txt("${v.range} km",30,White,FontWeight.Light)
                        Txt(v.energy,14,sk.dim)
                    }
                    Column(horizontalAlignment=Alignment.End){
                        Txt("${v.mileage} km  ·  "+v.state(Cmd.ENGINE),13,White)
                        Gap(4);Indicator()
                    }
                }
                BatteryBar(v.battery?:v.fuel?:0);Gap(16);Warning()
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Panel(Modifier.weight(1f),run={a.send(Cmd.LOCK)}){
                        Glyph(if(v.locked)Icons.Outlined.Lock else Icons.Outlined.LockOpen,size=26,color=sk.accent)
                        Gap(14);Txt(v.lockText,18,White,Medium)
                        Txt("点击"+v.action(Cmd.LOCK),13,sk.dim)
                    }
                    Panel(Modifier.weight(1f),run={a.go(Page.CLIMATE)}){
                        Glyph(Icons.Outlined.AcUnit,size=26,color=sk.accent)
                        Gap(14);Txt("空调与座椅",17,White,Medium)
                        Txt(v.acText,13,sk.dim)
                    }
                }
                Gap(13)
                Panel(pad=12){
                    LinkRow(Page.STATUS,Icons.Outlined.VerifiedUser,if(v.warnings.isEmpty())"一切正常" else "请检查")
                    Line();LinkRow(Page.CONTROL,Icons.Outlined.Tune,"门窗与动力")
                    Line();LinkRow(Page.TRIPS,Icons.Outlined.Route,"${v.mileage} km")
                }

            }
        }
        BrandTabs(Brand.MERCEDES)
    }
}
@Composable fun MercedesStatusScreen(){
    PageBody{
        Heading("车辆状态")
        Indicator();Warning()
        GroupLabel("安全与门窗")
        Panel{StatusRows()}
        GroupLabel("车辆数据")
        Panel{MoreLinks()}
    }
}
@Composable fun MercedesControlScreen(){
    PageBody{
        Heading("远程控制")
        GroupLabel("进入车辆")
        Panel{CommandList(listOf(Cmd.LOCK,Cmd.DOOR,Cmd.WINDOW,Cmd.ROOF,Cmd.VENT,Cmd.TRUNK))}
        GroupLabel("寻车与出行")
        Panel{CommandList(listOf(Cmd.HORN,Cmd.FLASH,Cmd.ENGINE));Line();LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,app.v.acText)}
    }
}
@Composable fun MercedesAirConditionScreen(){
    val a=app
    val v=a.v
    PageBody{
        Heading("出发前调温")
        Box(Modifier.fillMaxWidth().padding(vertical=13.dp),contentAlignment=Alignment.Center){
            val highlight=sk.accent
            Canvas(Modifier.size(210.dp)){
                val w=7.dp.toPx()
                drawArc(White.copy(.14f),135f,270f,false,style=Stroke(w,cap=StrokeCap.Round))
                drawArc(highlight,135f,270f*(v.temp-16)/14f,false,style=Stroke(w,cap=StrokeCap.Round))
            }
            Column(Modifier.widthIn(max=282.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Txt("目标温度",14,sk.dim);Step(Cmd.TEMP,true)
                Tool(Icons.Outlined.PowerSettingsNew,v.action(Cmd.AC),if(v.ac)sk.accent else sk.dim){a.send(Cmd.AC)}
                Txt(if(v.ac)"空调运行中" else "空调已关闭",13,sk.dim)
            }
        }
        Panel{Step(Cmd.FAN);AirModes()}
        GroupLabel("舒适设置")
        Panel{CommandList(comfortCommands)}
        ClimateNote()
    }
}
