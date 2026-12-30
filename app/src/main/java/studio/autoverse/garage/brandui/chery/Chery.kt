package studio.autoverse.garage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

import androidx.compose.foundation.pager.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

private val ink=Color(0xFF17171B)
private val dim=Color(0xFF85868A)
private val paper=Color(0xFFF1F4F5)
private val skyBlue=Color(0xFF46A5D7)

@Composable private fun Label(text:String,size:Dp,color:Color=ink,mod:Modifier=Modifier,lines:Int=1,weight:FontWeight=FontWeight.Normal){
    Text(text,mod,color,fontSize=size.value.sp,lineHeight=(size.value*1.33f).sp,
        fontWeight=weight,maxLines=lines,overflow=TextOverflow.Ellipsis)
}

@Composable internal fun PositionSettings(size:Dp=30.dp){
    val a=app
    val v=a.v
    var visible by rememberSaveable(v.id){ mutableStateOf(false) }
    val fallback=if(v.brand==Brand.CHERY)"安徽省合肥市蜀山区五里墩街道" else "滨河大道 · 地下停车场 B1"
    Box(Modifier.size(size).clip(CircleShape).clickable{visible=true},contentAlignment=Alignment.Center){
        ChIcon(ChMark.HEX,size*.53f,Color(0xFF33343A),"定位设置")
    }
    if(visible){
        var value by rememberSaveable(v.id){mutableStateOf(a.g.location.ifEmpty{fallback})}
        AlertDialog(onDismissRequest={visible=false},title={Text("定位文字")},text={
            Column {
                Text(v.nickname,style=MaterialTheme.typography.titleMedium)
                Gap(12)
                OutlinedTextField(value,{if(it.length<=80)value=it},label={Text("显示地址")},
                    maxLines=4,modifier=Modifier.fillMaxWidth(),
                    supportingText={Text("仅修改这辆车的文字，地图图片保持不变。")})
                TextButton(onClick={value=fallback}){Text("恢复默认")}
            }
        },confirmButton={TextButton(enabled=!a.g.saving&&value.isNotBlank(),onClick={
            a.vm.saveLocation(if(value.trim()==fallback)"" else value){visible=false}
        }){Text("保存")}},dismissButton={TextButton(onClick={visible=false}){Text("取消")}})
    }
}

@Composable private fun Landscape(u:Dp){
    Canvas(Modifier.fillMaxWidth().height(u*529)){
        val factor=size.width/604f
        scale(factor,factor,Offset.Zero){
            drawRect(Brush.verticalGradient(0f to Color(0xFFCAD0F2),.24f to Color(0xFFEAD6ED),
                .58f to Color(0xFFFFDDD2),.84f to Color(0xFFF8BDC3),1f to Color(0xFFB1B2D2),endY=367f),
                size=Size(605f,368f))
            drawRect(Brush.radialGradient(listOf(Color(0x88FFF0D9),Color.Transparent),
                center=Offset(580f,210f),radius=390f),size=Size(605f,367f))
            drawPath(Path().apply{
                moveTo(0f,350f);lineTo(300f,312f);lineTo(428f,324f);lineTo(472f,331f)
                lineTo(531f,342f);lineTo(569f,346f);lineTo(605f,338f)
                lineTo(605f,368f);lineTo(0f,368f);close()
            },Color(0xFFADB2D1))
            drawPath(Path().apply{
                moveTo(0f,311f);lineTo(15f,305f);lineTo(24f,307f);lineTo(34f,304f)
                lineTo(62f,309f);lineTo(71f,307f);lineTo(84f,313f);lineTo(94f,311f)
                lineTo(113f,319f);lineTo(140f,321f);lineTo(235f,350f)
                lineTo(375f,367f);lineTo(0f,367f);close()
            },Brush.verticalGradient(listOf(Color(0xFF7A99C4),Color(0xFFAFBFD8)),304f,368f))
            drawRect(Brush.verticalGradient(0f to Color(0xFF596E97),.24f to Color(0xFF788AA8),
                .69f to paper,1f to paper,startY=365f,endY=518f),Offset(0f,365f),Size(605f,164f))
            drawLine(White.copy(.22f),Offset(0f,366f),Offset(604f,366f),1f)
            rotate(-4f,Offset(300f,469f)){
                drawOval(Brush.radialGradient(listOf(Color.Black.copy(.54f),Color.Black.copy(.1f)),
                    center=Offset(300f,474f),radius=270f),Offset(38f,453f),Size(521f,30f))
            }
        }
    }
}

@Composable private fun CheryHero(u:Dp){
    val a=app
    val v=a.v
    Box(Modifier.fillMaxWidth().height(u*611)){
        Landscape(u)
        Box(Modifier.padding(top=u*200).fillMaxWidth().height(u*310)
            .clickable(onClickLabel="切换车辆视角"){a.vm.angle()},contentAlignment=Alignment.Center){
            CarImage(v.model,Modifier.fillMaxWidth().aspectRatio(2f),v.paint,v.side)
        }
        Column(Modifier.padding(horizontal=u*24)){
            Spacer(Modifier.height(u*20))
            Row(Modifier.fillMaxWidth().height(u*58),verticalAlignment=Alignment.CenterVertically){
                Label(v.nickname,u*25,mod=Modifier.widthIn(max=u*203),weight=Medium)
                Icon(Icons.Outlined.ArrowDropDown,null,Modifier.size(u*31),tint=ink)
                Spacer(Modifier.width(u*14))
                Row(Modifier.background(White.copy(.78f),RoundedCornerShape(u*6)).padding(horizontal=u*7,vertical=u*3),
                    verticalAlignment=Alignment.CenterVertically){
                    Icon(Icons.Outlined.Bluetooth,null,Modifier.size(u*19),tint=dim)
                    Label("未连接",u*17,dim)
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(u*56).clip(CircleShape).clickable{a.go(Page.MESSAGES)},contentAlignment=Alignment.Center){
                    ChIcon(ChMark.BELL,u*33,Color(0xFF36363B),"消息记录")
                }
                Spacer(Modifier.width(u*11));PositionSettings(u*56)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                Column(Modifier.clickable{a.go(Page.ENERGY)}){
                    Row(verticalAlignment=Alignment.Bottom){
                        Label(v.range.toString(),u*64,weight=FontWeight.Light)
                        Label(" KM",u*19,mod=Modifier.padding(bottom=u*12))
                    }
                    Label("油 ${v.fuel}%",u*20)
                    Spacer(Modifier.height(u*5))
                    Box(Modifier.size(u*96,u*6).background(Color.Black.copy(.08f),CircleShape)){
                        Box(Modifier.fillMaxHeight().fillMaxWidth((v.fuel?:0)/100f).background(skyBlue,CircleShape))
                    }
                }
                Label(v.lockText,u*19,mod=Modifier.padding(top=u*9).clip(CircleShape).background(White.copy(.42f))
                    .clickable{a.go(Page.STATUS)}.padding(horizontal=u*13,vertical=u*5))
            }
        }
        Label("最后上线： "+clock(v.updated,"yyyy-MM-dd HH:mm:ss"),u*18,dim,
            Modifier.align(Alignment.BottomCenter).padding(bottom=u*17).clickable{a.go(Page.STATUS)})
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable private fun Shortcuts(u:Dp){
    val a=app
    val v=a.v
    val pager=rememberPagerState{2}
    HorizontalPager(state=pager,modifier=Modifier.fillMaxWidth()){page->
        val commands=if(page==0)listOf(Cmd.LOCK,Cmd.ENGINE,Cmd.HORN,Cmd.ROOF)
            else listOf(Cmd.DOOR,Cmd.WINDOW,Cmd.TRUNK,Cmd.FLASH)
        Row(Modifier.fillMaxWidth().padding(horizontal=u*29)){
            commands.forEachIndexed{i,c->
                val label=when(c){Cmd.ENGINE->"发动机";Cmd.HORN->"闪灯鸣笛";else->c.title}
                val on=if(c==Cmd.LOCK)!v.locked else v.active(c)
                val tint=if(on)White else Color(0xFF303338)
                Column(Modifier.weight(1f).clip(RoundedCornerShape(u*18))
                    .clickable{if(c==Cmd.HORN)a.vm.flashHorn() else a.send(c)},horizontalAlignment=Alignment.CenterHorizontally){
                    Box(Modifier.size(u*81).background(if(on)skyBlue else White,CircleShape),contentAlignment=Alignment.Center){
                        if(page==0)ChIcon(listOf(if(v.locked)ChMark.LOCK else ChMark.OPEN,ChMark.ENGINE,ChMark.SOUND,ChMark.ROOF)[i],u*43,tint)
                        else Icon(symbol(c,v),null,Modifier.size(u*38),tint)
                        if(c==Cmd.LOCK||c==Cmd.ROOF){
                            Icon(Icons.Outlined.ArrowRight,null,Modifier.size(u*21).align(Alignment.CenterEnd),tint)
                        }
                    }
                    Spacer(Modifier.height(u*11));Label(label,u*19)
                }
            }
        }
    }
    Spacer(Modifier.height(u*20))
    Box(Modifier.size(u*60,u*6).background(Color(0xFFE1E2E3),CircleShape)){
        Box(Modifier.align(if(pager.currentPage==0)Alignment.CenterStart else Alignment.CenterEnd)
            .size(u*30,u*6).background(Color(0xFFB4B6B8),CircleShape))
    }
    Spacer(Modifier.height(u*24))
}

@Composable private fun Cards(u:Dp){
    val a=app;val v=a.v
    val shape=RoundedCornerShape(u*10)
    Column(Modifier.padding(horizontal=u*24)){
        Row(Modifier.fillMaxWidth().height(u*254),horizontalArrangement=Arrangement.spacedBy(u*12)){
            Column(Modifier.weight(1f).fillMaxHeight().clip(shape).background(White).padding(u*25),
                verticalArrangement=Arrangement.SpaceBetween){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                    Label("智能空调",u*25,mod=Modifier.clickable{a.go(Page.CLIMATE)})
                    Box(Modifier.size(u*56).clip(CircleShape).background(if(v.ac)skyBlue else Color(0xFFF8F8F8))
                        .clickable{a.send(Cmd.AC)},contentAlignment=Alignment.Center){
                        ChIcon(ChMark.FAN,u*36,if(v.ac)White else ink,v.action(Cmd.AC))
                    }
                }
                Row(Modifier.fillMaxWidth().height(u*74).background(Color(0xFFF5F5F5),CircleShape),
                    horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                    listOf(-1,1).forEach{step->
                        if(step==1)Label("${v.temp}.0°",u*35,mod=Modifier.clickable{a.go(Page.CLIMATE)})
                        Icon(if(step<0)Icons.Outlined.Remove else Icons.Outlined.Add,if(step<0)"降温" else "升温",
                            Modifier.size(u*49).clip(CircleShape).clickable{a.send(Cmd.TEMP,step)}.padding(u*9),ink)
                    }
                }
            }
            Column(Modifier.weight(1f).clip(shape).background(White)){
                Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal=u*24),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){
                        Label("车辆离线",u*19)
                        Label(a.g.location.ifBlank{"安徽省合肥市蜀山区五里墩街道"},u*19,dim,lines=2)
                    }
                    Spacer(Modifier.width(u*8))
                    Box(Modifier.size(u*49).background(Color(0xFFF7F7F7),CircleShape),contentAlignment=Alignment.Center){
                        ChIcon(ChMark.ARROW,u*27,ink)
                    }
                }
                Image(painterResource(R.drawable.chery_street),"停车位置示意图",Modifier.fillMaxWidth().height(u*124),contentScale=ContentScale.Crop)
            }
        }
        Spacer(Modifier.height(u*13))
        Row(horizontalArrangement=Arrangement.spacedBy(u*12)){
            listOf("行程记录","电子围栏").forEachIndexed{i,t->
                Row(Modifier.weight(1f).height(u*106).clip(shape).background(White)
                    .then(if(i==0)Modifier.clickable{a.go(Page.TRIPS)} else Modifier).padding(horizontal=u*26),
                    verticalAlignment=Alignment.CenterVertically){
                    ChIcon(if(i==0)ChMark.TRIPS else ChMark.FENCE,u*36,ink)
                    Spacer(Modifier.width(u*17));Label(t,u*23)
                }
            }
        }
        Spacer(Modifier.height(u*13))
        Panel(pad=12){LinkRow(Page.STATUS,Icons.Outlined.DirectionsCar);Line();LinkRow(Page.CONTROL,Icons.Outlined.Tune)}
        Spacer(Modifier.height(u*135))
    }
}

@Composable private fun CheryDock(u:Dp){
    Row(Modifier.fillMaxWidth().height(u*99).background(White).pointerInput(Unit){
        awaitPointerEventScope{while(true)awaitPointerEvent().changes.forEach{it.consume()}}
    },verticalAlignment=Alignment.CenterVertically){
        listOf("首页","同学","爱车","商城","我的").forEachIndexed{i,t->
            val tint=if(i==2)ink else Color(0xFF77787A)
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                Box{
                    ChIcon(listOf(ChMark.HOME,ChMark.CLUB,ChMark.CAR,ChMark.BAG,ChMark.ME)[i],u*33,tint)
                    if(i==4)Label("99+",u*14,White,Modifier.offset(u*19,-u*6)
                        .background(Color(0xFFFF6048),CircleShape).padding(horizontal=u*5))
                }
                Spacer(Modifier.height(u*4));Label(t,u*16,tint)
            }
        }
    }
}

@Composable fun CheryHome(){
    BoxWithConstraints(Modifier.fillMaxSize().background(paper)){
        val u=minOf(maxWidth,485.dp)/604
        Column(Modifier.align(Alignment.TopCenter).width(u*604).fillMaxHeight().verticalScroll(rememberScrollState()),
            horizontalAlignment=Alignment.CenterHorizontally){
            CheryHero(u);Shortcuts(u);Cards(u)
        }
        Box(Modifier.align(Alignment.BottomCenter)){CheryDock(u)}
    }
}
@Composable fun CheryStatus(){
    PageBody{
        Heading("车辆状态")
        Indicator();Warning()
        Panel{StatusRows()}
        Gap(14);Panel{MoreLinks()}
    }
}
@Composable fun CheryAir(){
    PageBody{
        Heading("智能空调")
        Panel{ClimateSwitch();Step(Cmd.TEMP,true);Step(Cmd.FAN);AirModes()}
        GroupLabel("座舱舒适")
        Comfort();ClimateNote()
    }
}
