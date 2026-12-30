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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.pager.*

private val fog=Color(0xFFA4A4AC)
private val surfaceMi=Color(0xFF1E1F24)

@Composable private fun Scene(){
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.02f)){
        val w=size.width;val h=size.height
        drawRect(Brush.verticalGradient(
            0f to Color(0xFF070D24),.31f to Color(0xFF49374D),
            .537f to Color(0xFFFCC899),.546f to Color(0xFF96827C),.62f to Color(0xFF383640),
            1f to Color(0xFF0B0C10),startY=0f,endY=h))
        drawPath(Path().apply{
                moveTo(0f,h*.49f);cubicTo(w*.18f,h*.5f,w*.62f,h*.56f,w,h*.516f)
                lineTo(w,h*.54f);lineTo(0f,h*.54f);close()
            },Color(0x66513C4C))
        drawOval(Color.Black.copy(.34f),Offset(w*.1f,h*.656f),Size(w*.78f,h*.035f))
    }
}
@Composable private fun HeroCar(){
    val a=app;val v=a.v
    Box(Modifier.fillMaxWidth().aspectRatio(1.22f)){
        CarImage(v.model,Modifier.align(Alignment.BottomCenter).fillMaxWidth(.76f)
            .aspectRatio(2f).clickable{a.vm.angle()},v.paint,v.side)
        Column(Modifier.padding(horizontal=22.dp)){
            Gap(11)
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                Txt(v.nickname,16,White,Medium,Modifier.weight(1f),1)
                    Glyph(Icons.Outlined.BluetoothDisabled,size=16,color=fog);Gap(9)
                    Glyph(if(v.locked)Icons.Filled.Lock else Icons.Filled.LockOpen,size=15,color=fog)
                    Txt("   P   C169",15,fog)
            }
            Gap(13)
            Column(Modifier.clickable{a.go(Page.ENERGY)}){
                Row(verticalAlignment=Alignment.Bottom){
                    Txt(v.range.toString(),32,White,FontWeight.Light)
                    Txt(" km",14,White,mod=Modifier.padding(bottom=4.dp))
                }
                Gap(5)
                val level=v.battery?:v.fuel?:0
                Box(Modifier.width(78.dp).height(4.dp).background(White.copy(.24f),CircleShape)){
                    Box(Modifier.fillMaxHeight().fillMaxWidth(level/100f).background(Color(0xFF38CD87),CircleShape))
                }

            }
        }
    }
}

@Composable private fun Dock(){
    val names=listOf("车辆","服务","发现","商城","我的")
    val icons=with(Icons.Filled){listOf(DirectionsCar,LocalOffer,Explore,ShoppingBag,Person)}
    Row(Modifier.fillMaxWidth().padding(horizontal=0.dp,vertical=0.dp)
        .pointerInput(Unit){awaitPointerEventScope{while(true)awaitPointerEvent().changes.forEach{it.consume()}}}
        .background(Color.Black,RectangleShape)
        .border(1.dp,Color.Black,RectangleShape)
        .padding(3.dp),verticalAlignment=Alignment.CenterVertically){
        names.forEachIndexed{i,label->
            val c= if(i==0)White else Color.Gray
            Column(Modifier.weight(1f)
                .padding(vertical=5.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Glyph(icons[i],size=23,color=c)
                Txt(label,11,c,Medium)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable private fun Controls(){
    val a=app;val v=a.v
    val state=rememberPagerState{2}
    HorizontalPager(state,Modifier.fillMaxWidth()){page->
        val commands=if(page==1)listOf(Cmd.FLASH,Cmd.HORN,Cmd.ENGINE,Cmd.AC)
            else listOf(Cmd.LOCK,Cmd.DOOR,Cmd.TRUNK,Cmd.WINDOW)
        Row(Modifier.fillMaxWidth().padding(horizontal=13.dp)){
            commands.forEach{c->
                val active=if(c==Cmd.LOCK)!v.locked else v.active(c)
                val shape=CircleShape
                Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                    Box(Modifier.fillMaxWidth(.63f).aspectRatio(1f).clip(shape)
                        .background(Color(0xFF23242A))
                        .border(1.dp,Color(0xFF2A2B31),shape)
                        .clickable{a.send(c)},contentAlignment=Alignment.Center){
                        val icon=when(c){
                            Cmd.LOCK->if(v.locked)Icons.Outlined.Lock else Icons.Outlined.LockOpen
                            Cmd.ROOF->Icons.Outlined.Blinds
                            Cmd.AC->Icons.Filled.AcUnit
                            Cmd.DOOR,Cmd.TRUNK->Icons.Outlined.DirectionsCar
                            Cmd.WINDOW->Icons.Outlined.CropLandscape
                            else->symbol(c,v)
                        }
                        if(c==Cmd.AC) FanMark(White,v.action(c)) else Glyph(icon,v.action(c),23,if(active)sk.accent else White)
                        if(c==Cmd.DOOR||c==Cmd.TRUNK)Canvas(Modifier.size(22.dp)){
                            val x=if(c==Cmd.DOOR)0f else size.width
                            drawLine(White,Offset(x,0f),Offset((x+center.x)/2f,size.height*.24f),1.5.dp.toPx())
                        }
                    }
                }
            }
        }
    }
    Gap(10)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center){
        repeat(2){i->
            Box(Modifier.padding(horizontal=0.dp).size(14.dp,3.dp)
                .background(if(i==state.currentPage)Color.DarkGray else surfaceMi,CircleShape))
        }
    }
}

@Composable fun XiaomiHomeScreen(){
    val a=app;val v=a.v
    Box(Modifier.fillMaxSize().background(sk.bg)){
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
            Scene()
            Column{
                HeroCar()
                Gap(17);Controls();Gap(25)
                Column(Modifier.padding(horizontal=13.dp)){
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        repeat(2){i->
                            val air=i==1
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(surfaceMi)
                                .clickable{a.go(if(air)Page.CLIMATE else Page.ENERGY)}.padding(15.dp)){
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                                    Txt(if(air)if(v.ac)"${v.temp}°" else "30°" else "30",28,White)
                                    if(!air)Txt(" 快充",11,White)
                                    Spacer(Modifier.weight(1f))
                                    Box(Modifier.size(33.dp).background(White.copy(.045f),CircleShape),contentAlignment=Alignment.Center){
                                        if(air)FanMark(if(v.ac)sk.accent else White,"空调") else Glyph(Icons.Outlined.CropFree,size=18,color=White)
                                    }
                                }
                                Txt(if(air)"车内温度" else "附近充电站",12,fog)
                                Gap(27)
                                Txt(if(air)"预设温度 ${v.temp}.0°" else "车位号 C169 已拍照",12,White,lines=1)
                            }
                        }
                    }
                    Gap(8)
                    Row(Modifier.fillMaxWidth().background(surfaceMi,RoundedCornerShape(12.dp)).height(65.dp),
                        horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                        Glyph(Icons.Outlined.LocalParking);Txt("遥控泊车辅助",14)
                        Glyph(Icons.Outlined.SwapVert);Txt("直线移车辅助",14)
                    }
                    Gap(10)
                    Panel(pad=15){
                        PairRow("预约","",Icons.Outlined.Schedule)
                        PairRow("钥匙","未连接",Icons.Outlined.Key)
                        LinkRow(Page.STATUS,Icons.Outlined.DirectionsCar)
                        LinkRow(Page.CONTROL,Icons.Outlined.Tune)
                        LinkRow(Page.TRIPS,Icons.Outlined.Route)
                        LinkRow(Page.MESSAGES,Icons.Outlined.Notifications)
                    }
                    Gap(85)
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)){Dock()}
    }
}

@Composable private fun FanMark(ink:Color,label:String){
    Canvas(Modifier.size(24.dp).semantics{contentDescription=label}){
        val r=center.x
        repeat(4){i->
            rotate(i*90f){
                drawPath(Path().apply{
                    moveTo(r,r)
                    cubicTo(r*.14f,r*.85f,r*.28f,0f,r*.91f,0f)
                    cubicTo(r*1.65f,0f,r*.88f,r*.58f,r*1.12f,r)
                    close()
                },ink)
            }
        }
        drawCircle(ink,r*.17f)
    }
}
