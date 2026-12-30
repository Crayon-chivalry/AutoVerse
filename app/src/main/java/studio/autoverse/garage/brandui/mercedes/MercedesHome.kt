package studio.autoverse.garage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.animateColorAsState

private val carbon=Color(0xFF0B0D10)
private val borderColor=Color(0xFFD9DFE8)
private val coral=Color(0xFFFF8C76)

@Composable private fun Caption(s:String,em:Dp,bold:Boolean=false,color:Color=carbon,mod:Modifier=Modifier){
    Text(s,mod,color,fontSize=em.value.sp,fontWeight=if(bold)FontWeight.Bold else FontWeight.Normal,
        maxLines=1,overflow=TextOverflow.Ellipsis,lineHeight=(em.value*1.24f).sp)
}

@Composable fun MercedesHomeScreen(){
    val a=app
    BoxWithConstraints(Modifier.fillMaxSize().background(White)){
        // Scale the artwork with the available width. Limit oversizing on landscape displays.
        val u=minOf(maxWidth,480.dp)/603f
        val width=u*603
        val inset=(maxHeight-u*1197).coerceIn(0.dp,u*33)
        Box(Modifier.width(width).fillMaxHeight().align(Alignment.TopCenter)){
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
                Spacer(Modifier.fillMaxWidth().height(inset).background(Color(0xFF22273D)))
                Box(Modifier.fillMaxWidth()){
                    BenzScene(u)
                    Column{
                        Header(u)
                        RemotePanel(u)
                    }
                }
                GapBlock(u*19)
                Row(Modifier.fillMaxWidth().height(u*216).padding(horizontal=u*24)){
                    Column(Modifier.weight(1f)){
                        listOf(Page.STATUS,Page.TRIPS).forEachIndexed{i,page->
                            if(i==1)GapBlock(u*20)
                            val shape=RoundedCornerShape(u*24)
                            Row(Modifier.fillMaxWidth().weight(1f).clip(shape)
                                .border(u*1.55f,borderColor,shape).clickable{a.go(page)}.padding(horizontal=u*22),
                                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                                Caption(if(i==0)"车辆中心" else "行程数据",u*22,true)
                                BenzMark(if(i==0)Mark.CAR else Mark.TRIP,if(i==0)u*40 else u*33)
                            }
                        }
                    }
                    Spacer(Modifier.width(u*24))
                    HiddenPosition(u,Modifier.weight(1f).fillMaxHeight())
                }
                GapBlock(u*20)
                ClimateBanner(u)
                GapBlock(u*142)
            }
            Box(Modifier.align(Alignment.BottomCenter)){BenzDock(u)}
        }
    }
}

@Composable private fun GapBlock(h:Dp)=Spacer(Modifier.height(h))

@Composable private fun Header(u:Dp){
    val a=app
    val v=a.v
    val title=when{
        v.nickname!=v.model.name->v.nickname
        v.modelId=="maybach" || v.modelId=="s680"->"梅赛德斯-"+v.model.name
        else->"Mercedes-Benz "+v.model.name
    }
    Box(Modifier.fillMaxWidth().height(u*625)){
        BenzShadow(u,v.side)
        CarImage(v.model,Modifier.align(Alignment.TopCenter).padding(top=u*336)
            .width(u*528).height(u*264).clickable(onClickLabel="切换车辆视角"){a.vm.angle()},v.paint,v.side)
        Column(Modifier.fillMaxWidth().padding(horizontal=u*24)){
            GapBlock(u*16)
            Row(Modifier.fillMaxWidth().height(u*64),verticalAlignment=Alignment.CenterVertically){
                Spacer(Modifier.width(u*13));BenzMark(Mark.SCAN,u*34)
                Spacer(Modifier.weight(1f))
                BenzMark(Mark.HEADSET,u*32)
                Spacer(Modifier.width(u*18))
                Box(Modifier.size(u*61).clip(CircleShape).clickable{a.go(Page.MESSAGES)},contentAlignment=Alignment.Center){
                    BenzMark(Mark.MAIL,u*35,"消息记录")
                }
            }
            GapBlock(u*24)
            Text(title,style=androidx.compose.ui.text.TextStyle(color=White,fontFamily=FontFamily.Serif,
                fontWeight=FontWeight.Light,fontSize=(u.value*42).sp,lineHeight=(u.value*55).sp,
                letterSpacing=(-.35f*u.value).sp,shadow=Shadow(Color.Black.copy(.8f),Offset(0f,2f),2f)),
                maxLines=1,overflow=TextOverflow.Ellipsis)
            GapBlock(u*15)
            Column(Modifier.clickable{a.go(Page.ENERGY)}){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Caption(v.range.toString(),u*40,true,White)
                    Caption(" 公里",u*23,color=White,mod=Modifier.padding(top=u*6))
                }
                GapBlock(u*12)
                val level=v.battery?:v.fuel?:0
                Box(Modifier.width(u*253).height(u*6).background(White.copy(.20f),CircleShape)){
                    Box(Modifier.fillMaxHeight().fillMaxWidth(level/100f).background(White,CircleShape))
                }
                GapBlock(u*11)
                Row(verticalAlignment=Alignment.CenterVertically){
                    BenzMark(if(v.fuel!=null)Mark.PUMP else Mark.BATTERY,u*28)
                    Caption(" $level%",u*22,color=White)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable private fun RemotePanel(u:Dp){
    val a=app;val v=a.v
    val state=rememberPagerState{2}
    Row(Modifier.fillMaxWidth().height(u*46).padding(horizontal=u*24),
        horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
        Caption("远程控车",u*22,true)
        Caption("自定义",u*22,mod=Modifier.clickable{a.go(Page.CONTROL)})
    }
    GapBlock(u*13)
    HorizontalPager(state,Modifier.fillMaxWidth()){page->
        val commands=if(page==0)listOf(Cmd.LOCK,Cmd.WINDOW,Cmd.ROOF,Cmd.AC)
            else listOf(Cmd.FLASH,Cmd.HORN,Cmd.ENGINE,Cmd.AC)
        Row(Modifier.fillMaxWidth().padding(horizontal=u*25),horizontalArrangement=Arrangement.SpaceBetween){
            commands.forEach{c->
                val active=if(c==Cmd.LOCK)!v.locked else v.active(c)
                val label=when{
                    c==Cmd.LOCK->if(active)"已解锁" else "已锁止"
                    page==1->c.title
                    c==Cmd.WINDOW->v.windowText
                    active->"已开启"
                    else->"已关闭"
                }
                Column(Modifier.width(u*109),horizontalAlignment=Alignment.CenterHorizontally){
                    val shape=RoundedCornerShape(u*23)
                    val light by animateColorAsState(if(active)Color(0xFFF75448) else Color(0xFF87878B),label="control light")
                    Box(Modifier.size(u*109).clip(shape).background(White)
                        .clickable(onClickLabel=v.action(c)){a.send(c)}
                        .border(u*1.4f,borderColor,shape),contentAlignment=Alignment.Center){
                        val mark=when(c){
                            Cmd.LOCK->if(active)Mark.UNLOCK else Mark.LOCK
                            Cmd.ROOF->Mark.ROOF
                            Cmd.WINDOW->Mark.WINDOW
                            Cmd.AC->Mark.FAN
                            else->null
                        }
                        if(mark!=null)BenzMark(mark,when(c){
                            Cmd.WINDOW->u*45
                            Cmd.ROOF->u*42
                            Cmd.AC->u*43
                            else->u*44
                        },v.action(c),active)
                        else IconForCommand(c,v,u)
                        Canvas(Modifier.align(Alignment.BottomCenter).width(u*64).height(u*24)){
                            val w=size.width;val h=size.height
                            if(active)drawRect(Brush.radialGradient(listOf(light.copy(.2f),Color.Transparent),Offset(w/2,h),w*.55f))
                            val cap=Path().apply{
                                moveTo(0f,h);quadraticBezierTo(0f,h*.7f,w*.12f,h*.7f)
                                lineTo(w*.88f,h*.7f);quadraticBezierTo(w,h*.7f,w,h);close()
                            }
                            drawPath(cap,Brush.verticalGradient(listOf(if(active)Color(0xFFBC3526) else Color(0xFF4F4F54),light,light.copy(.65f)),h*.70f,h))
                        }
                    }
                    GapBlock(u*13)
                    Caption(label,u*18)
                }
            }
        }
    }
    GapBlock(u*24)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center){
        repeat(2){i->
            Box(Modifier.padding(horizontal=u*6).size(u*12)
                .background(if(i==state.currentPage)coral else Color(0xFFC9C9C9),CircleShape))
        }
    }
}

@Composable private fun IconForCommand(c:Cmd,v:Vehicle,u:Dp){
    androidx.compose.material3.Icon(symbol(c,v),v.action(c),Modifier.size(u*42),tint=carbon)
}

@Composable private fun BenzDock(u:Dp){
    val glass=Brush.verticalGradient(listOf(Color(0xEEFFFFFF),Color(0xEAF8F8F9),Color(0xCDEAE8EA)))
    Row(Modifier.fillMaxWidth().padding(horizontal=u*31,vertical=u*8)
        .height(u*93).pointerInput(Unit){
            awaitPointerEventScope{while(true)awaitPointerEvent().changes.forEach{it.consume()}}
        }
        .shadow(u*7,CircleShape,ambientColor=Color(0x33404454),spotColor=Color(0x44404454))
        .background(glass,CircleShape)
        .border(u*1.2f,Brush.verticalGradient(listOf(Color(0xFFDFE0E4),White.copy(.85f),Color(0xFFCFCDD1))),CircleShape)
        .padding(horizontal=u*9,vertical=u*6),verticalAlignment=Alignment.CenterVertically){
        val labels=listOf("发现","服务","车辆","商店","我的")
        listOf(Mark.GRID,Mark.SERVICE,Mark.STAR,Mark.BAG,Mark.PROFILE).forEachIndexed{i,mark->
            Column(Modifier.weight(if(i==2)1.13f else 1f).fillMaxHeight()
                .background(if(i==2)Color.Black.copy(.075f) else Color.Transparent,CircleShape),
                verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                Box(Modifier.height(u*40),contentAlignment=Alignment.Center){
                    BenzMark(mark,u*when(i){1->43;2->38;else->35})
                }
                GapBlock(u*2)
                Caption(labels[i],u*14,true)
            }
        }
    }
}

@Composable private fun ClimateBanner(u:Dp){
    val a=app
    Row(Modifier.fillMaxWidth().padding(horizontal=u*24).height(u*202).clip(RoundedCornerShape(u*24))
        .background(Brush.linearGradient(listOf(Color(0xFF37303A),Color(0xFF975740),Color(0xFFE0935D),Color(0xFF343444))))
        .drawBehind{
            val w=size.width;val h=size.height
            drawPath(Path().apply{
                moveTo(0f,h*.18f);lineTo(w*.33f,h*.59f);lineTo(w*.48f,h*.42f)
                lineTo(w*.61f,h*.62f);lineTo(w*.87f,h*.27f);lineTo(w,h*.4f)
                lineTo(w,h);lineTo(0f,h);close()
            },Color(0x88301D2E))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent,Color(0xBB131724))))
        }.clickable{a.go(Page.CLIMATE)}.padding(start=u*24,end=u*24,top=u*60),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
        Caption("空调设置",u*24,true,White)
        Caption(a.v.acText,u*21,color=White)
    }
}
