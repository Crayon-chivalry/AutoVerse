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

import androidx.compose.foundation.pager.*

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable fun BYDHomeScreen()=FitPhone(380){
    val a=app
    val v=a.v
    val ink=Color(0xFF1A202C)
    val gray=Color(0xFF63666B)
    val bg=Color(0xFFF1F2F4)
    val pager=rememberPagerState(pageCount={2})
    Box(Modifier.fillMaxSize().background(bg)){
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
            Box(Modifier.fillMaxWidth().height(308.dp)){
                AsyncImage("file:///android_asset/glass.png",null,
                    Modifier.fillMaxSize(),contentScale=ContentScale.FillBounds)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent,.77f to Color.Transparent,1f to bg)))
                HeroAuto(Modifier.align(Alignment.BottomEnd).padding(end=16.dp,bottom=13.dp).width(238.dp).height(119.dp))
                Column(Modifier.fillMaxWidth().padding(start=24.dp,end=17.dp)){
                    Row(Modifier.fillMaxWidth().height(55.dp),verticalAlignment=Alignment.CenterVertically){
                        Txt(v.nickname,19,ink,Bold,Modifier.weight(1f),1)
                        Box(Modifier.size(40.dp).clickable{a.go(Page.STATUS)}.semantics{contentDescription="车辆状态"},contentAlignment=Alignment.Center){CarKey("健康",dim=23)}
                        Tool(Icons.Outlined.NotificationsNone,"消息记录",ink){a.go(Page.MESSAGES)}
                    }
                    Row(Modifier.height(74.dp).clickable{a.go(Page.ENERGY)},verticalAlignment=Alignment.CenterVertically){
                        Txt(v.range.toString(),54,ink,FontWeight.SemiBold,tracking=-1.4f)
                        Txt("km",17,ink,mod=Modifier.offset(y=13.dp));Gap(11)
                        Box(Modifier.offset(y=10.dp).size(18.dp,15.dp)){
                            Box(Modifier.align(Alignment.BottomCenter).size(16.dp,13.dp).border(1.6.dp,ink,RoundedCornerShape(2.dp)),contentAlignment=Alignment.Center){Txt("− +",9,ink,Bold)}
                            Box(Modifier.offset(x=3.dp).size(4.dp,1.5.dp).background(ink))
                            Box(Modifier.offset(x=11.dp).size(4.dp,1.5.dp).background(ink))
                        }
                        Gap(5)
                        Column(Modifier.width(41.dp).offset(y=10.dp)){
                            Txt("${v.battery}%",13,ink);Gap(2)
                            Box(Modifier.fillMaxWidth().height(2.dp).background(ink.copy(.2f))){
                                Box(Modifier.fillMaxWidth((v.battery?:0)/100f).fillMaxHeight().background(Color(0xFF14CD44)))
                            }
                        }
                        if(v.fuel!=null){Gap(8);Txt("油 ${v.fuel}%",12,ink,mod=Modifier.offset(y=10.dp))}
                    }
                    Row(Modifier.height(35.dp),verticalAlignment=Alignment.CenterVertically){
                        Txt(v.state(Cmd.ENGINE),14,ink)
                        Gap(7);Box(Modifier.size(1.dp,10.dp).background(ink.copy(.4f)));Gap(7)
                        for(i in 0..3){
                            val color=if(i==1)Color(0xFF0E79CE) else ink
                            Box(Modifier.height(21.dp).border(.65.dp,color.copy(.38f),RoundedCornerShape(4.dp)).padding(horizontal=4.dp),contentAlignment=Alignment.Center){
                                when(i){
                                    0->Glyph(if(v.locked)Icons.Outlined.Lock else Icons.Outlined.LockOpen,size=13,color=color)
                                    1->Row(verticalAlignment=Alignment.Bottom){Glyph(Icons.Outlined.DirectionsCar,size=14,color=color);Txt("5G",8,color);Gap(2);repeat(3){j->Box(Modifier.padding(end=1.5.dp).size(1.4.dp,(6+j*3).dp).background(color))}}
                                    2->Glyph(Icons.Outlined.Bluetooth,size=13,color=color)
                                    else->Txt("NFC",11,color)
                                }
                            }
                            Gap(6)
                        }
                    }
                    Txt(elapsed(v)+"更新",12,ink.copy(.54f))
                    if(v.warnings.isNotEmpty())Txt(v.warnings.first(),12,Color(0xFFAD442F))
                }
            }
            HorizontalPager(state=pager,modifier=Modifier.fillMaxWidth().height(78.dp)){page->
                Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),horizontalArrangement=Arrangement.SpaceBetween){
                    val names=if(page==0) listOf("车门解锁","车门上锁","一键熄火","关闭车窗")
                        else listOf("开启车窗","一键启动","车辆闪灯","鸣笛寻车")
                    names.forEachIndexed{i,s->
                        val type=if(page==0) listOf("解锁","上锁","熄火","车窗")[i] else listOf("车窗","启动","闪灯","鸣笛")[i]
                        Column(Modifier.size(74.dp).clip(RoundedCornerShape(16.dp)).background(White).clickable{
                            when(page*4+i){
                                0->a.vm.activate(Cmd.LOCK,false)
                                1->a.vm.activate(Cmd.LOCK,true)
                                2->a.vm.activate(Cmd.ENGINE,false)
                                3->if(v.windows==1)a.send(Cmd.VENT) else a.vm.activate(Cmd.WINDOW,false)
                                4->a.vm.activate(Cmd.WINDOW,true)
                                5->a.vm.activate(Cmd.ENGINE,true)
                                6->a.send(Cmd.FLASH)
                                else->a.send(Cmd.HORN)
                            }
                        },horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                            if(type=="启动")Glyph(Icons.Outlined.PowerSettingsNew,size=27,color=ink) else CarKey(type,dim=27)
                            Gap(9);Txt(s,12,gray)
                        }
                    }
                }
            }
            Box(Modifier.height(30.dp).fillMaxWidth(),contentAlignment=Alignment.Center){
                Box(Modifier.size(24.dp,4.dp).background(Color(0xFFE5E6E9),CircleShape)){
                    Box(Modifier.align(if(pager.currentPage==0)Alignment.CenterStart else Alignment.CenterEnd).size(12.dp,3.dp).background(White,CircleShape))
                }
            }
            Column(Modifier.padding(horizontal=16.dp)){
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Box(Modifier.weight(1f).height(132.dp).clip(RoundedCornerShape(13.dp)).background(White).clickable{a.go(Page.CLIMATE)}.semantics{contentDescription="空调与座椅"}){
                        Canvas(Modifier.fillMaxSize()){
                            repeat(6){i->
                                drawPath(Path().apply{moveTo(0f,size.height*.5f+i*5.dp.toPx());cubicTo(size.width*.5f,size.height*.47f,size.width*.57f,size.height*.78f,size.width,size.height*.45f+i*4.dp.toPx())},Color(0xFFE4EAF0).copy(.29f),style=Stroke(2.dp.toPx()))
                            }
                        }
                        Row(Modifier.fillMaxWidth().height(67.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly){
                            Tool(Icons.Outlined.Remove,"降低温度",ink){a.send(Cmd.TEMP,-1)}
                            Row{Txt(v.temp.toString(),26,Color(0xFF343434),Medium);Txt("℃",13,ink,Medium,Modifier.padding(top=3.dp))}
                            Tool(Icons.Outlined.Add,"提高温度",ink){a.send(Cmd.TEMP,1)}
                        }
                        Box(Modifier.align(Alignment.BottomEnd).padding(15.dp).size(42.dp).clip(CircleShape).background(if(v.ac)Color(0xFFB6EDFE) else bg)
                            .clickable{a.send(Cmd.AC)}.semantics{contentDescription=v.action(Cmd.AC)},contentAlignment=Alignment.Center){CarKey("风扇",dim=23)}
                    }
                    Box(Modifier.weight(1f).height(132.dp).clip(RoundedCornerShape(13.dp)).background(White).padding(2.dp).clip(RoundedCornerShape(11.dp))){PlaceMap(false)}
                }
                Gap(12)
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    listOf("哨兵模式" to Icons.Outlined.Shield,"遥控驾驶" to Icons.Outlined.ControlCamera).forEach{(label,icon)->
                        Row(Modifier.weight(1f).height(60.dp).background(White,RoundedCornerShape(12.dp)).padding(start=16.dp),verticalAlignment=Alignment.CenterVertically){
                            Box(contentAlignment=Alignment.Center){Glyph(icon,size=26,color=ink);if(label=="哨兵模式")Glyph(Icons.Outlined.Visibility,size=14,color=ink)};Gap(11);Txt(label,14,Color(0xFF353535))
                        }
                    }
                }
                Gap(12)
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Column(Modifier.weight(1f).height(106.dp).clip(RoundedCornerShape(12.dp)).background(White).clickable{a.go(Page.TRIPS)}.padding(15.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically){Txt("能耗领先 ",13,ink);Txt("48%",23,ink,Medium)}
                        Canvas(Modifier.fillMaxWidth().height(43.dp)){
                            val w=size.width;val h=size.height
                            val p=Path().apply{moveTo(0f,h*.8f);lineTo(.32f*w,h*.36f);lineTo(.66f*w,h*.5f);lineTo(w,.06f*h)}
                            drawPath(p,Color(0xFF8EC6F4),style=Stroke(2.dp.toPx()))
                            p.lineTo(w,h);p.lineTo(0f,h);p.close()
                            drawPath(p,Brush.verticalGradient(listOf(Color(0x4480BFF6),Color.Transparent)))
                        }
                    }
                    Row(Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(12.dp)).background(White).clickable{a.go(Page.ENERGY)}.padding(start=15.dp),verticalAlignment=Alignment.CenterVertically){
                        Glyph(Icons.Outlined.Bolt,size=30,color=ink);Gap(6);Column{Txt("智慧充电",14,ink);Gap(3);Txt("未预约",11,gray)}
                    }
                }
                Gap(12)
                Panel{LinkRow(Page.CONTROL,Icons.Outlined.Tune);Line();LinkRow(Page.TRIPS,Icons.Outlined.Route,"${v.mileage} km")}
                Gap(100)
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).background(Brush.verticalGradient(listOf(Color.Transparent,bg)))){BrandTabs(Brand.BYD)}
    }
}
@Composable fun BYDStatusScreen(){
    val v=app.v
    PageBody{
        Heading("车辆状态")
        Panel(fill=Color(0xFFD6F1EE)){
            Txt(if(v.warnings.isEmpty())"车况正常" else "车辆提醒",23,sk.accent,Bold)
            Warning();Indicator()
            CarImage(v.model,Modifier.fillMaxWidth().aspectRatio(2.6f),v.paint,true)
        }
        Gap(14);Panel{StatusRows()}
        Gap(12);Panel{LinkRow(Page.CONTROL,Icons.Outlined.Tune)}
    }
}
@Composable fun BYDControlScreen(){
    val v=app.v
    PageBody{
        Heading("车辆控制");Warning()
        GroupLabel("门窗与车锁 · "+v.lockText)
        Commands(bodyCommands.take(6),3)
        GroupLabel("寻车与动力")
        Commands(bodyCommands.drop(6),3)
        Gap(10);Panel{LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,v.acText);Line();LinkRow(Page.STATUS,Icons.Outlined.VerifiedUser)}
    }
}
@Composable fun BYDAirConditionScreen(){
    PageBody{
        Heading("空调与座椅")
        Panel(fill=Color(0xFFD9F0EF)){
            ClimateSwitch();Gap(12);Step(Cmd.TEMP,true);Gap(8);Step(Cmd.FAN);AirModes()
        }
        GroupLabel("座舱舒适")
        Comfort();ClimateNote()
    }
}
