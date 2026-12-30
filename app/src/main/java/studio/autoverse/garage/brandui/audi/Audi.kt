package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AudiHomeScreen()=FitPhone(420){
    val a=app
    val v=a.v
    val ink=Color(0xFF121212)
    val canvas=Color(0xFFF5F5F5)
    val mute=Color(0xFF999999)
    val level=v.fuel?:v.battery?:0
    var drawer by rememberSaveable{mutableStateOf(false)}
    Box(Modifier.fillMaxSize().background(canvas)){
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
            Box(Modifier.fillMaxWidth().height(336.dp)){
                Canvas(Modifier.matchParentSize().clipToBounds()){
                    drawRect(Brush.verticalGradient(listOf(Color(0xFFEAEAEA),canvas)))
                    val w=size.width;val h=size.height
                    for(i in 0..5){
                        val x=w*(.05f+i*.125f)
                        val y=h*(-.23f+i*.15f)
                        val origin=Offset(x+w*.72f,y+w*.72f)
                        drawCircle(Brush.radialGradient(0f to Color.Transparent,.68f to Color.Transparent,1f to Color.Black.copy(.038f),
                            center=origin,radius=w*.72f),radius=w*.72f,center=origin)
                    }
                    drawRect(Brush.verticalGradient(0f to Color.Transparent,.47f to canvas.copy(.32f),1f to canvas))
                }
                Column(Modifier.padding(horizontal=20.dp)){
                    Row(Modifier.height(56.dp).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        Txt(v.nickname,17,ink,Medium,Modifier.weight(1f),1)
                        PositionSettings(38.dp)
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                        Column(Modifier.clickable{a.go(Page.ENERGY)}){
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Txt(v.range.toString(),42,Color.Black,tracking=.6f)
                                Gap(4);Txt("km",14,ink)
                            }
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Box(Modifier.width(74.dp).height(13.dp)){
                                    Box(Modifier.align(Alignment.CenterStart).fillMaxWidth().height(3.dp).background(Color(0xFFBCBCBC))){
                                        Box(Modifier.fillMaxHeight().fillMaxWidth(level/100f).background(ink))
                                    }
                                }
                                Glyph(if(v.fuel!=null)Icons.Outlined.WaterDrop else Icons.Outlined.Bolt,size=13,color=ink)
                                Gap(5);Txt("$level%",15,ink)
                            }
                        }
                        Column(Modifier.clickable{a.go(Page.STATUS)},horizontalAlignment=Alignment.End){
                            Row(Modifier.background(White.copy(.68f),CircleShape).padding(horizontal=9.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
                                val ok=v.warnings.isEmpty()
                                Box(Modifier.size(12.dp).background(if(ok)Color(0xFF00AE21) else Color(0xFFC5362B),CircleShape),contentAlignment=Alignment.Center){
                                    Glyph(if(ok)Icons.Outlined.Check else Icons.Outlined.PriorityHigh,size=10,color=White)
                                }
                                Gap(5);Txt(if(ok)"车辆正常" else "车辆提醒",14,ink);Gap(6)
                                Glyph(Icons.AutoMirrored.Outlined.ArrowForward,size=14,color=mute)
                            }
                            Gap(6);Txt("更新时间："+elapsed(v),12,mute)
                        }
                    }
                }
                HeroAuto(Modifier.align(Alignment.BottomCenter).padding(bottom=17.dp).width(324.dp).height(162.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal=19.dp),horizontalArrangement=Arrangement.SpaceBetween){
                listOf("上锁","解锁","闪灯","闪灯鸣笛").forEachIndexed{i,key->
                    Column(Modifier.width(66.dp).clickable{
                        when(i){
                            0->a.vm.activate(Cmd.LOCK,true)
                            1->a.vm.activate(Cmd.LOCK,false)
                            2->a.send(Cmd.FLASH)
                            else->a.vm.flashHorn()
                        }
                    },horizontalAlignment=Alignment.CenterHorizontally){
                        Box(Modifier.size(63.dp).shadow(8.dp,CircleShape,spotColor=Color(0xFFB5B5B5),ambientColor=Color(0xFF999999))
                            .background(White,CircleShape),contentAlignment=Alignment.Center){CarKey(if(i==3)"鸣笛" else key,true,29)}
                        Gap(13);Txt(key,15,Color(0xFF666666))
                    }
                }
            }
            Gap(19)
            Column(Modifier.padding(horizontal=20.dp)){
                Row(Modifier.fillMaxWidth().height(78.dp).background(White).padding(horizontal=15.dp),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f).clickable{a.go(Page.CLIMATE)}){
                        Txt(if(v.fuel!=null)"远程启动" else "远程空调",16,ink)
                        Gap(6);Txt(if(v.ac)v.acText else if(v.fuel!=null)"将启动引擎用于开启空调" else "提前调节车内温度",12,Color(0xFFA6A6A6))
                    }
                    listOf("启动","关闭").forEachIndexed{i,label->
                        val on=i==0
                        Box(Modifier.padding(start=12.dp).size(48.dp).clip(CircleShape)
                            .background(if(v.ac && on)Color(0xFFE1E4E6) else canvas)
                            .clickable{if(v.fuel!=null)a.vm.ignition(on) else a.vm.activate(Cmd.AC,on)},contentAlignment=Alignment.Center){
                            Txt(label,15,ink)
                        }
                    }
                }
                Gap(15)
                Box(Modifier.fillMaxWidth().height(78.dp).background(White)){
                    Box(Modifier.fillMaxHeight().fillMaxWidth(.65f).align(Alignment.CenterEnd)){
                        PlaceMap(true)
                        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(White,White.copy(.5f),Color.Transparent))))
                    }
                    Column(Modifier.align(Alignment.CenterStart).padding(start=15.dp)){
                        Txt("停车位置",16,ink);Gap(6)
                        Txt(a.g.location.ifBlank{"滨河大道 · 地下停车场 B1"},13,Color(0xFF777777),mod=Modifier.fillMaxWidth(.63f),lines=2)
                    }
                }
                Gap(15)
                Column(Modifier.fillMaxWidth().background(White).padding(horizontal=15.dp)){
                    listOf("车辆监控","日历","Audi Connect服务","空调与座椅","行驶数据","能源管理","消息记录").forEachIndexed{i,title->
                        val dest=listOf(Page.STATUS,null,Page.CONTROL,Page.CLIMATE,Page.TRIPS,Page.ENERGY,Page.MESSAGES)[i]
                        Row(Modifier.fillMaxWidth().height(58.dp).then(if(dest!=null)Modifier.clickable{
                            if(i==2)drawer=true else a.go(dest)
                        } else Modifier),verticalAlignment=Alignment.CenterVertically){
                            Txt(title,16,ink,mod=Modifier.weight(1f));Glyph(Icons.AutoMirrored.Outlined.ArrowForward,size=16,color=mute)
                        }
                    }
                }
                Gap(98)
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)){BrandTabs(Brand.AUDI)}
    }
    if(drawer) ModalBottomSheet(onDismissRequest={drawer=false},containerColor=White,tonalElevation=0.dp,
        sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true),shape=RoundedCornerShape(topStart=14.dp,topEnd=14.dp)){
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal=22.dp).navigationBarsPadding()){
            Txt("快捷操作",23,sk.fg,Bold)
            Gap(5)
            Txt(a.g.busy?.let{"正在执行 · "+v.action(it)}?:a.g.notice?:"${v.lockText} · 车窗${v.windowText}",14,sk.dim)
            Gap(14)
            CommandList(listOf(Cmd.LOCK,Cmd.WINDOW,Cmd.TRUNK,Cmd.FLASH,Cmd.HORN,Cmd.AC))
            Gap(14);Action("全部车辆控制",Icons.Outlined.Tune,sk.fg){drawer=false;a.go(Page.CONTROL)}
            Gap(24)
        }
    }
}
@Composable fun AudiStatusScreen(){
    val v=app.v
    PageBody{
        Heading("状态详情")
        Box(Modifier.size(39.dp,4.dp).background(sk.accent));Gap(14)
        Section(v.nickname,clock(v.updated)+" 更新")
        Warning();Line();StatusRows();Line()
        LinkRow(Page.CONTROL,Icons.Outlined.Tune);Line()
        MoreLinks()
    }
}
@Composable fun AudiControlScreen(){
    val v=app.v
    PageBody{
        Heading("全部车辆控制")
        Section("门窗与动力",v.lockText+" · "+v.state(Cmd.ENGINE))
        Panel{CommandList(bodyCommands.filter{it!=Cmd.FLASH && it!=Cmd.HORN})}
        GroupLabel("寻车")
        Row(horizontalArrangement=Arrangement.spacedBy(2.dp)){
            Quick(Cmd.FLASH,Modifier.weight(1f),White,sk.fg)
            Quick(Cmd.HORN,Modifier.weight(1f),White,sk.fg)
        }
        LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,v.acText)
    }
}
@Composable fun AudiAirConditionScreen(){
    PageBody{
        Heading("空调")
        Panel{ClimateSwitch();Line();Step(Cmd.TEMP,true)}
        GroupLabel("送风")
        Panel{Step(Cmd.FAN);AirModes();Gap(14);CommandList(comfortCommands.take(3))}
        GroupLabel("座椅舒适")
        Panel{CommandList(comfortCommands.drop(3))}
        ClimateNote()
    }
}
