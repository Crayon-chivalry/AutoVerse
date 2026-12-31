package studio.autoverse.garage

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
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import android.os.SystemClock
import java.util.Locale
import kotlinx.coroutines.delay

private val fire=Color(0xffff7436)
private val ash=Color(0xffb3aba8)

@Composable internal fun StudioHeader(brand:String,detail:String,tint:Color) {
    val a=app
    Row(Modifier.fillMaxWidth().padding(start=20.dp,end=12.dp).height(62.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Emblem(a.v.brand)
        Gap(10)
        Txt(brand,15,White,FontWeight.Black,tracking=2f)
        Spacer(Modifier.weight(1f))
        Txt(detail,10,tint,Medium,lines=1,family=FontFamily.Monospace,tracking=1f)
        Tool(Icons.Outlined.Tune,"编辑档案",White){a.go(Page.INFO)}
    }
}

@Composable internal fun ViewToggle(tint:Color) {
    val a=app
    Row(Modifier.clip(CircleShape).background(White.copy(.06f))
        .clickable { a.vm.angle() }.padding(horizontal=14.dp,vertical=9.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Glyph(Icons.Outlined.SwapHoriz,size=18,color=tint)
        Gap(6)
        Txt(if(a.v.side)"切换前侧" else "切换侧面",12,White,Medium)
    }
}

@Composable private fun TrackStage(ignition:Float) {
    val a=app
    val v=a.v
    val boost=if(v.engine).12f+ignition*.88f else 0f
    Box(Modifier.fillMaxWidth().aspectRatio(1.61f).clipToBounds()) {
        Canvas(Modifier.matchParentSize()) {
            val w=size.width;val h=size.height
            val horizon=h*.50f
            val dark=Color(0xff100f11)
            drawRect(Brush.verticalGradient(0f to dark,.3f to Color(0xff302826),.50f to Color(0xff573a2b),
                .506f to Color(0xff837369),.68f to Color(0xff403b3a),.97f to dark))
            drawRect(Brush.radialGradient(listOf(fire.copy(.22f+boost*.35f),Color.Transparent),
                Offset(w*.73f,h*.48f),w*.47f))
            for(i in 0..9) {
                val x=w*(i-.5f)*.115f
                drawLine(Brush.verticalGradient(listOf(Color.Transparent,Color.Black.copy(.3f)),0f,horizon),
                    Offset(x,0f),Offset(x,horizon),1.dp.toPx())
            }
            drawLine(Brush.horizontalGradient(listOf(fire,White,fire)),Offset(0f,horizon),Offset(w,horizon),1.4.dp.toPx())
            for(i in -5..5)drawLine(Color.Black.copy(.23f),Offset(w*(.50f+i*.125f),horizon),
                Offset(w*(.50f+i*.38f),h),1f)
            for(y in listOf(.59f,.705f,.88f))drawLine(Color.Black.copy(.24f),Offset(0f,h*y),Offset(w,h*y),1f)
            fun pool(x:Float,y:Float,rx:Float,ry:Float,col:Color,angle:Float=0f){
                val origin=Offset(x*w,y*h)
                rotate(angle,origin){
                    scale(1f,h*ry/(w*rx),origin){
                        drawCircle(Brush.radialGradient(listOf(col,col.copy(alpha=col.alpha*.7f),Color.Transparent),
                            origin,rx*w),rx*w,origin)
                    }
                }
            }
            // Separate tyre contacts, body occlusion and reflected lighting for each camera.
            val black=Color.Black
            if(v.side){
                pool(.50f,.735f,.49f,.073f,black.copy(.95f))
                pool(.25f,.737f,.113f,.034f,black)
                pool(.797f,.721f,.102f,.032f,black)
                pool(.49f,.805f,.33f,.07f,fire.copy(.10f+boost*.28f))
            }else{
                pool(.46f,.705f,.51f,.117f,black.copy(.96f),-6f)
                pool(.254f,.767f,.28f,.068f,black)
                pool(.466f,.765f,.109f,.031f,black)
                pool(.886f,.62f,.088f,.027f,black,-5f)
                pool(.229f,.853f,.235f,.08f,fire.copy(.09f+boost*.29f))
            }
            if(v.engine) {
                pool(.917f,.663f,.20f,.055f,fire.copy(.30f+boost*.38f))
                for(i in 0..2){
                    val y=h*(.847f+i*.038f)
                    val x=w*(.49f+i*.085f)
                    drawLine(Brush.horizontalGradient(listOf(Color.Transparent,fire.copy(.3f+boost*.6f)),x,w),
                        Offset(x,y),Offset(w,y),1.3.dp.toPx())
                }
            }
        }
        CarImage(v.model,Modifier.align(Alignment.Center).fillMaxWidth(.98f).aspectRatio(2f)
            .clickable(onClickLabel="切换车辆视角"){a.vm.angle()},v.paint,v.side)
    }
}

@Composable private fun ignitionLevel(engine:Boolean,muted:Boolean):Float {
    val ctx=androidx.compose.ui.platform.LocalContext.current
    val lifecycle=androidx.compose.ui.platform.LocalLifecycleOwner.current.lifecycle
    val level=remember{androidx.compose.animation.core.Animatable(0f)}
    var previous by remember{mutableStateOf(engine)}
    var player by remember{mutableStateOf<android.media.MediaPlayer?>(null)}
    fun stop(){player?.release();player=null}
    DisposableEffect(lifecycle) {
        val observer=androidx.lifecycle.LifecycleEventObserver { _,event->
            if(event==androidx.lifecycle.Lifecycle.Event.ON_STOP) stop()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer);stop() }
    }
    LaunchedEffect(muted) {if(muted)stop()}
    LaunchedEffect(engine){
        val start=engine && !previous
        previous=engine
        if(!engine){stop();level.snapTo(0f)}
        if(start) {
            if(!muted && lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)){
                stop()
                player=runCatching {android.media.MediaPlayer.create(ctx,R.raw.apollo_ignition)?.apply {
                    setOnCompletionListener { it.release();if(player===it)player=null }
                    setOnErrorListener {mp,_,_->mp.release();if(player===mp)player=null;true}
                    start()
                }}.getOrNull()
            }
            level.animateTo(.42f,androidx.compose.animation.core.tween(210))
            level.animateTo(1f,androidx.compose.animation.core.tween(1100))
            level.animateTo(0f,androidx.compose.animation.core.tween(2250))
        }
    }
    return level.value
}

@Composable private fun RevBar(engine:Boolean,level:Float) {
    val rpm=if(engine)1100+(level*6850).toInt() else 0
    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),verticalAlignment=Alignment.CenterVertically){
        Canvas(Modifier.weight(1f).height(10.dp)){
            val step=size.width/32
            for(i in 0..31){
                val x=i*step
                drawLine(if(i<rpm/250) (if(i>25)Color(0xffff4124) else fire) else White.copy(.14f),
                    Offset(x,size.height),Offset(x+step*.38f,0f),step*.63f)
            }
        }
        Gap(10);Txt("$rpm RPM",12,if(engine)fire else ash,Bold,family=FontFamily.Monospace)
    }
}
@Composable private fun RowScope.Metric(value:String,unit:String,label:String){
    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
        Row(verticalAlignment=Alignment.Bottom){
            Txt(value,23,White,Bold,tracking=-.8f)
            Gap(3);Txt(unit,11,ash,mod=Modifier.padding(bottom=3.dp))
        }
        Txt(label,12,ash)
    }
}

@Composable private fun RowScope.SwitchTile(icon:ImageVector,title:String,active:Boolean,run:()->Unit){
    Column(Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
        .background(if(active)fire.copy(.15f) else White.copy(.055f))
        .border(1.dp,if(active)fire.copy(.5f) else White.copy(.07f),RoundedCornerShape(15.dp))
        .clickable(onClick=run).padding(vertical=15.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Glyph(icon,size=25,color=if(active)fire else White)
        Gap(8);Txt(title,13,White,Medium)
    }
}

@Composable private fun Stopwatch(){
    var start by rememberSaveable{mutableLongStateOf(-1L)}
    var saved by rememberSaveable{mutableLongStateOf(0L)}
    var tick by remember{mutableLongStateOf(SystemClock.elapsedRealtime())}
    val running=start>=0
    LaunchedEffect(start){
        while(running){tick=SystemClock.elapsedRealtime();delay(40)}
    }
    val t=saved+if(running)(tick-start).coerceAtLeast(0L) else 0L
    Row(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xff31231e),Color(0xff1d1b1b))),
        RoundedCornerShape(18.dp)).padding(16.dp),verticalAlignment=Alignment.CenterVertically){
        Column(Modifier.weight(1f)) {
            Txt("赛道计时",12,fire,Medium,tracking=1f)
            Gap(6)
            Txt(String.format(Locale.ROOT,"%02d:%02d.%02d",t/60000,t/1000%60,t/10%100),
                24,White,Bold,lines=1,family=FontFamily.Monospace)
        }
        Tool(Icons.Outlined.RestartAlt,"复位",ash){saved=0;start=-1}
        Box(Modifier.size(48.dp).clip(CircleShape).background(fire).clickable {
            tick=SystemClock.elapsedRealtime()
            if(running){ saved+=tick-start;start=-1 }else start=tick
        },contentAlignment=Alignment.Center){
            Glyph(if(running)Icons.Outlined.Pause else Icons.Outlined.PlayArrow,if(running)"暂停计时" else "开始计时",26,Color.Black)
        }
    }
}

@Composable fun ApolloHome(){
    val a=app;val v=a.v
    var muted by rememberSaveable(v.id){ mutableStateOf(false) }
    val revs=ignitionLevel(v.engine,muted)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
        StudioHeader("APOLLO","EVO  /  01",fire)
        Column(Modifier.padding(horizontal=21.dp)){
            Text("PROJECT EVO",fontSize=38.sp,fontStyle=FontStyle.Italic,fontWeight=FontWeight.Black,
                letterSpacing=(-1.6).sp,color=White,maxLines=1)
            Row(verticalAlignment=Alignment.CenterVertically){
                repeat(3){Box(Modifier.padding(end=3.dp).width(5.dp).height(11.dp).rotate(22f).background(fire))}
                Gap(7)
                Txt(if(v.nickname==v.model.name)"HYPERCAR" else v.nickname,12,fire,Bold,Modifier.weight(1f),1,tracking=1.8f)
                Txt(if(v.engine)"动力已启动" else "动力已关闭",12,ash)
            }
        }
        TrackStage(revs)
        RevBar(v.engine,revs);Gap(12)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
            ViewToggle(fire);Gap(10)
            Row(Modifier.clip(CircleShape).background(White.copy(.06f)).clickable{muted=!muted}.padding(horizontal=13.dp,vertical=9.dp),
                verticalAlignment=Alignment.CenterVertically){
                Glyph(if(muted)Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,size=18,color=fire)
                Gap(5);Txt(if(muted)"已静音" else "启动音效",12,White)
            }
        }
        Column(Modifier.padding(horizontal=18.dp)) {
            Gap(18)
            Row(Modifier.fillMaxWidth()){
                Metric(v.range.toString(),"km","剩余续航")
                Metric(v.fuel.toString(),"%","燃油")
                Metric(v.mileage.toString(),"km","总里程")
            }
            Gap(22)
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                SwitchTile(if(v.locked)Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    if(v.locked)"解锁" else "锁车",!v.locked){a.send(Cmd.LOCK)}
                SwitchTile(Icons.Outlined.PowerSettingsNew,if(v.engine)"关闭动力" else "启动动力",v.engine){a.send(Cmd.ENGINE)}
                SwitchTile(Icons.Outlined.AcUnit,if(v.ac)"关闭空调" else "开启空调",v.ac){a.send(Cmd.AC)}
            }
            Gap(14); Stopwatch(); Gap(14)
            Panel(pad=2){
                LinkRow(Page.ENERGY,Icons.Outlined.LocalGasStation,v.energy)
                LinkRow(Page.TRIPS,Icons.Outlined.Route)
            }
            Gap(22)
        }
    }
}