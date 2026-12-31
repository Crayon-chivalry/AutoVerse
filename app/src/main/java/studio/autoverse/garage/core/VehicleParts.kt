package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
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

val bodyCommands=listOf(Cmd.LOCK,Cmd.WINDOW,Cmd.VENT,Cmd.DOOR,Cmd.TRUNK,Cmd.ROOF,Cmd.FLASH,Cmd.HORN,Cmd.ENGINE)
val comfortCommands=listOf(Cmd.LOOP,Cmd.FRONT,Cmd.REAR,Cmd.HEAT,Cmd.COOL)
fun symbol(c:Cmd,v:Vehicle):ImageVector=with(Icons.Outlined){when(c){
    Cmd.LOCK->if(v.locked)LockOpen else Lock
    Cmd.HORN->Icons.AutoMirrored.Outlined.VolumeUp
    Cmd.FLASH->Flare
    Cmd.WINDOW->Window
    Cmd.VENT->Air
    Cmd.DOOR->MeetingRoom
    Cmd.ROOF->WbSunny
    Cmd.TRUNK->AirportShuttle
    Cmd.ENGINE,Cmd.AC->PowerSettingsNew
    Cmd.LOOP->Sync
    Cmd.FRONT->BlurOn
    Cmd.REAR->GridOn
    Cmd.HEAT->AirlineSeatReclineNormal
    Cmd.COOL->AcUnit
    Cmd.CHARGE->EvStation
    Cmd.REFUEL->LocalGasStation
    Cmd.TIRE->TireRepair
    Cmd.DRIVE->Route
    else->Air
}}
fun opened(value:Boolean)=if(value)"已打开" else "已关闭"
fun Vehicle.state(c:Cmd)=when(c){
    Cmd.LOCK->lockText
    Cmd.DOOR->opened(door)
    Cmd.WINDOW->windowText
    Cmd.ROOF->opened(roofOpen)
    Cmd.TRUNK->opened(trunk)
    Cmd.ENGINE->if(engine)"已启动" else "已熄火"
    Cmd.AC->acText
    Cmd.HEAT->level(heat)
    Cmd.COOL->level(cool)
    Cmd.LOOP->if(recirculate)"内循环" else "外循环"
    Cmd.HORN,Cmd.FLASH->"单次"
    else->opened(active(c))
}
@Composable fun Indicator(tint:Color=sk.dim){
    val v=app.v
    val stamp=clock(v.updated,"HH:mm")
    val label=when(v.brand){
        Brand.BYD -> "更新于 $stamp"
        Brand.MERCEDES -> "更新于 "+clock(v.updated,"MM/dd  HH:mm")
        Brand.BMW -> "上次更新  "+clock(v.updated,"MM/dd  HH:mm")
        Brand.APOLLO,Brand.AIR,Brand.CHERY,Brand.XIAOMI,Brand.AUDI -> "$stamp 更新"
    }
    Txt(label,12,tint)
}
@Composable fun Warning(){
    val v=app.v
    if(v.warnings.isNotEmpty()){
        Row(Modifier.fillMaxWidth().padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
            val col=if(sk.dark)Color(0xFFFFB98D) else Color(0xFFBC4217)
            Glyph(Icons.Outlined.WarningAmber,color=col);Gap(8);Txt(v.warnings.joinToString(" · "),14,col)
        }
    }
}
@Composable fun Quick(c:Cmd,mod:Modifier=Modifier,fg:Color=sk.fg,bg:Color=sk.panel,round:Int=sk.radius){
    val a=app
    val v=a.v
    Column(mod.clip(RoundedCornerShape(round.dp)).background(bg).clickable{a.send(c)}.padding(vertical=14.dp,horizontal=2.dp),
        horizontalAlignment=Alignment.CenterHorizontally){
        if(a.g.busy==c)CircularProgressIndicator(Modifier.size(25.dp),color=fg,strokeWidth=2.dp)
        else Glyph(symbol(c,v),size=25,color=fg)
        Gap(7);Txt(v.action(c),13,fg,Medium,lines=1)
    }
}
@Composable fun Commands(list:List<Cmd>,columns:Int){
    val v=app.v
    list.filter(v::supports).chunked(columns).forEach{group->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
            group.forEach{c->
                val on=v.active(c) && c!=Cmd.LOCK
                Quick(c,Modifier.weight(1f),if(on)sk.accent else sk.fg,
                    if(on)sk.accent.copy(.13f) else sk.panel)
            }
            repeat(columns-group.size){Spacer(Modifier.weight(1f))}
        }
        Gap(10)
    }
}
@Composable fun CommandList(list:List<Cmd>){
    val a=app
    val v=a.v
    list.filter(v::supports).forEachIndexed{i,c->
        if(i>0)Line()
        PairRow(v.action(c),v.state(c),symbol(c,v)){a.send(c)}
    }
}
@Composable fun StatusRows(list:List<Cmd> = listOf(Cmd.LOCK,Cmd.DOOR,Cmd.WINDOW,Cmd.ROOF,Cmd.TRUNK,Cmd.ENGINE)){
    val v=app.v
    list.filter(v::supports).forEach{c->PairRow(c.title,v.state(c),symbol(c,v));Line()}
    LinkRow(Page.TIRES,Icons.Outlined.TireRepair,if(v.lowTire)"偏低" else "正常")
}
@Composable fun MoreLinks(){
    val v=app.v
    LinkRow(Page.ENERGY,if(v.battery!=null)Icons.Outlined.EvStation else Icons.Outlined.LocalGasStation,v.energy)
    Line();LinkRow(Page.TRIPS,Icons.Outlined.Route,"${v.mileage} km")
    Line();LinkRow(Page.INFO,Icons.Outlined.Tune,v.plate.ifBlank{"编辑"})
    Line();LinkRow(Page.MESSAGES,Icons.Outlined.NotificationsNone)
}
@Composable fun ClimateSwitch(){
    val a=app
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Glyph(Icons.Outlined.AcUnit,color=sk.accent);Gap(11)
        Txt(if(a.v.ac)"空调运行中" else "空调已关闭",17,sk.fg,Medium,Modifier.weight(1f))
        Switch(a.v.ac,{a.send(Cmd.AC)},Modifier.semantics{contentDescription="空调开关"})
    }
}
@Composable fun Step(c:Cmd,large:Boolean=false){
    val a=app
    val temp=c==Cmd.TEMP
    val n=if(temp)a.v.temp else a.v.fan
    Row(Modifier.fillMaxWidth().heightIn(min=64.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.SpaceBetween){
        if(!large)Txt(c.title,15,sk.fg,Medium)
        Tool(Icons.Outlined.Remove,"降低"+c.title,sk.accent){a.send(c,-1)}
        Txt(if(temp)"$n°C" else "$n 档",if(large)42 else 21,sk.fg,if(large)FontWeight.Light else Medium)
        Tool(Icons.Outlined.Add,"提高"+c.title,sk.accent){a.send(c,1)}
    }
    if(!temp){
        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
            repeat(7){Box(Modifier.weight(1f).height(5.dp).background(if(it<n)sk.accent else sk.dim.copy(.18f),CircleShape))}
        }
        Gap(8)
    }
}
@Composable fun AirModes(){
    val a=app
    Gap(14)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        directions.forEachIndexed{i,s->
            val chosen=a.v.direction==i
            Box(Modifier.weight(1f).clip(RoundedCornerShape(sk.radius.dp))
                .background(if(chosen)sk.accent else sk.dim.copy(.09f)).clickable{a.send(Cmd.AIR,i)}
                .height(48.dp),contentAlignment=Alignment.Center){
                Txt(s,14,if(chosen){if(sk.dark)Ink else White}else sk.fg)
            }
        }
    }
}
@Composable fun Comfort(){
    val a=app
    val v=a.v
    val cs=comfortCommands.filter(v::supports)
    cs.chunked(2).forEach{group->
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){
            group.forEach{c->
                val on=v.active(c)
                Row(Modifier.weight(1f).clip(RoundedCornerShape(sk.radius.dp))
                    .background(if(on)sk.accent.copy(.14f) else sk.panel).clickable{a.send(c)}
                    .padding(13.dp),verticalAlignment=Alignment.CenterVertically){
                    Glyph(symbol(c,v),size=21,color=if(on)sk.accent else sk.dim);Gap(9)
                    Column{
                        Txt(c.title,14,sk.fg,Medium)
                        Txt(v.state(c),12,if(on)sk.accent else sk.dim)
                    }
                }
            }
            if(group.size==1)Spacer(Modifier.weight(1f))
        }
        Gap(9)
    }
}
@Composable fun ClimateNote(){
    Gap(8);Txt("关闭时可预设温度、风量与风向。轻点座椅功能可切换 1–3 档或关闭。",12,sk.dim)
}
