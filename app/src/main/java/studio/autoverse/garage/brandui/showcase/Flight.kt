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
import androidx.compose.animation.core.animateFloat
import kotlin.math.cos
import kotlin.math.sin

private data class GalleryScene(val title:String,val light:Color,val sky:Color)
private val scenes=listOf(
    GalleryScene("冰蓝机库",Color(0xff62e6ff),Color(0xff164a70)),
    GalleryScene("紫色极光",Color(0xffbfabff),Color(0xff483582)),
    GalleryScene("落日余晖",Color(0xffffbc72),Color(0xff8f4333))
)

@Composable private fun AirStage(scene:GalleryScene,light:Boolean) {
    val a=app;val v=a.v
    Box(Modifier.fillMaxWidth().aspectRatio(1.38f).clipToBounds(),contentAlignment=Alignment.Center) {
        Canvas(Modifier.matchParentSize()){
            val w=size.width;val h=size.height
            val c=scene.light
            drawRect(Brush.radialGradient(listOf(scene.sky.copy(if(light)1f else .28f),Color.Transparent),center,w*.61f))
            for(i in -6..6) {
                val d=i*w/12
                drawLine(c.copy(.065f),Offset(center.x+d,0f),Offset(center.x+d,h),1f)
                drawLine(c.copy(.065f),Offset(0f,center.y+d),Offset(w,center.y+d),1f)
            }
            val r=h*.44f
            for(scale in listOf(.68f,.93f,1f)) drawCircle(c.copy(.26f),r*scale,style=Stroke(1f))
            for(i in 0..119){
                val angle=(Math.PI*i/60).toFloat()
                val dir=Offset(cos(angle),sin(angle))
                drawLine(c.copy(if(i%10==0).88f else .45f),center+dir*r,center+dir*(r+if(i%10==0)8.dp.toPx() else 3.dp.toPx()),1.dp.toPx())
            }
            for(x in listOf(-1,1))for(y in listOf(-1,1)){
                val corner=Offset(center.x+w*.44f*x,center.y+h*.41f*y)
                drawLine(c,corner,corner-Offset(x*14.dp.toPx(),0f),1.4.dp.toPx())
                drawLine(c,corner,corner-Offset(0f,y*14.dp.toPx()),1.4.dp.toPx())
            }
        }
        CarImage(v.model,Modifier.fillMaxWidth(.97f).aspectRatio(if(v.side)2f else 1.74f)
            .clickable(onClickLabel="切换飞机视角"){a.vm.angle()},v.paint,v.side)
        JetLighting(v,scene)
    }
}

@Composable fun FlightGallery(){
    val a=app;val v=a.v
    var index by rememberSaveable(v.id){mutableIntStateOf(0)}
    var light by rememberSaveable(v.id){mutableStateOf(true)}
    val scene=scenes[index];val c=scene.light
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
        StudioHeader("HANGAR",v.plate.ifBlank{"AIR  /  035"},c)
        Row(Modifier.padding(horizontal=21.dp),verticalAlignment=Alignment.CenterVertically){
            Column(Modifier.weight(1f)){
                Txt("F-35A",42,White,FontWeight.Black,tracking=-1.5f)
                Txt(if(v.nickname==v.model.name)"LIGHTNING II" else v.nickname,13,c,Medium,lines=1,tracking=2.3f)
            }
            Column(horizontalAlignment=Alignment.End){
                Txt(if(v.side)"02 / 02" else "01 / 02",13,c,Medium,family=FontFamily.Monospace)
                Gap(4);Txt(v.viewLabel,13,sk.dim)
            }
        }
        Gap(8);AirStage(scene,light);Gap(6)
        AircraftControls(c);Gap(14)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
            ViewToggle(c); Gap(12)
            Row(Modifier.clip(CircleShape).background(if(light)c.copy(.14f) else White.copy(.05f))
                .clickable {light=!light}.padding(horizontal=14.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically){
                Glyph(Icons.Outlined.Lightbulb,size=18,color=if(light)c else sk.dim);Gap(6)
                Txt(if(light)"关闭展灯" else "打开展灯",12,White)
            }
        }
        Column(Modifier.padding(20.dp)){
            Txt("机库环境",16,White,Bold)
            Gap(12)
            Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){
                scenes.forEachIndexed { i,s ->
                    val shape=RoundedCornerShape(12.dp)
                    Column(Modifier.weight(1f).clip(shape)
                        .background(Brush.linearGradient(listOf(s.sky,Color(0xff102031))))
                        .border(1.dp,if(i==index)c else White.copy(.10f),shape)
                        .clickable{index=i}.padding(11.dp)){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                            Box(Modifier.size(11.dp).background(s.light,CircleShape))
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.size(17.dp)){if(i==index) Glyph(Icons.Outlined.Check,size=17,color=c)}
                        }
                        Gap(12);Txt(s.title,13,White,Medium,lines=1)
                    }
                }
            }
            Gap(16)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(White.copy(.06f))
                .clickable{a.go(Page.INFO)}.padding(17.dp),verticalAlignment=Alignment.CenterVertically){
                Glyph(Icons.Outlined.Flight,size=28,color=c);Gap(14)
                Column(Modifier.weight(1f)){
                    Txt("机身档案",16,White,Bold)
                    Gap(4);Txt("单座战斗机  /  "+if(v.paint==0)"石墨原色" else paints[v.paint],12,sk.dim)
                }
                Glyph(Icons.Outlined.ChevronRight,color=c)
            }
        }
    }
}
@Composable private fun JetLighting(v:Vehicle,scene:GalleryScene) {
    val blink=if(v.engine || v.fogFront){
        val cycle=androidx.compose.animation.core.rememberInfiniteTransition(label="airframe")
        cycle.animateFloat(0f,1f,androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(1400,easing=androidx.compose.animation.core.LinearEasing)),label="pulse").value
    }else 0f
    Canvas(Modifier.fillMaxWidth(.97f).aspectRatio(if(v.side)2f else 1.74f)){
        val scale=minOf(size.width/1254f,size.height/if(v.side)552f else 702f)
        val h=if(v.side)552f else 702f
        translate((size.width-1254f*scale)/2,(size.height-h*scale)/2){
            scale(scale,scale,Offset.Zero){
                fun glow(center:Offset,col:Color,radius:Float){
                    drawCircle(Brush.radialGradient(listOf(col,Color.Transparent),center,radius),radius,center)
                }
                if(v.engine){
                    val exhaust=if(v.side) Offset(1142f,285f) else Offset(877f,199f)
                    val strength=.78f+.19f*sin(blink*31.416f)
                    glow(exhaust,Color(0xff3fbfff).copy(strength),103f)
                    rotate(if(v.side)0f else -23f,exhaust) {
                        scale(1f,.32f,exhaust) {
                            glow(exhaust+Offset(49f,0f),Color(0xff57eaff),91f+strength*17f)
                            glow(exhaust+Offset(16f,0f),White,57f)
                        }
                    }
                }
                if(v.fogFront){
                    val points=if(v.side) listOf(Offset(580f,323f),Offset(1068f,93f))
                        else listOf(Offset(256f,181f),Offset(1149f,477f))
                    points.forEachIndexed { i,pt->
                        val col=if(i==0)Color(0xff4affc0) else Color(0xffff4a48)
                        glow(pt,col,if(blink<.17f)60f else 30f)
                        drawCircle(White,6f,pt)
                    }
                }
                if(v.door){
                    // A projected outline shows the canopy position in either view.
                    val pivot=if(v.side) Offset(169f,257f) else Offset(190f,501f)
                    rotate(if(v.side)-5f else -32f,pivot){
                        translate(pivot.x,pivot.y){
                            val outline=Path().apply{
                                moveTo(0f,0f)
                                cubicTo(56f,-57f,116f,-80f,218f,-41f)
                                lineTo(183f,-5f);lineTo(0f,0f);close()
                            }
                            drawPath(outline,Color(0xff091420).copy(.94f))
                            drawPath(outline,scene.light.copy(.7f),style=Stroke(3f))
                            rotate(-53f,Offset.Zero){
                                drawPath(outline,Brush.linearGradient(listOf(scene.light.copy(.25f),White.copy(.55f),scene.light.copy(.45f))))
                                drawPath(outline,scene.light,style=Stroke(5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun AircraftControls(c:Color) {
    val a=app; val v=a.v
    val level by androidx.compose.animation.core.animateFloatAsState(
        if(v.engine)1f else 0f,androidx.compose.animation.core.tween(1450),label="engine")
    Column(Modifier.padding(horizontal=18.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(8.dp).background(if(v.engine)c else sk.dim,CircleShape))
            Gap(7)
            Txt(if(v.engine) "引擎运行中" else "引擎已关闭",13,if(v.engine)c else sk.dim,Bold)
            Spacer(Modifier.weight(1f))
            Txt("燃油  ${v.fuel}%",13,White,Medium)
        }
        Gap(8)
        Canvas(Modifier.fillMaxWidth().height(6.dp)){
            val step=size.width/48
            repeat(48){ i ->
                drawRect(if(i<level*48)c.copy(.56f+i/112f) else White.copy(.12f),
                    Offset(i*step,0f),Size(step*.73f,size.height))
            }
        }
        Gap(14)
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){
            listOf(Cmd.ENGINE,Cmd.DOOR,Cmd.FRONT).forEach { cmd->
                val icon=when(cmd){Cmd.ENGINE->Icons.Outlined.PowerSettingsNew;Cmd.DOOR->Icons.Outlined.FlightTakeoff;else->Icons.Outlined.Flare}
                val active=v.active(cmd)
                val shape=RoundedCornerShape(13.dp)
                Column(Modifier.weight(1f).clip(shape)
                    .background(if(active)c.copy(.22f) else Color(0xff102838))
                    .border(1.dp,if(active)c.copy(.65f) else White.copy(.08f),shape)
                    .clickable(enabled=!a.g.saving){a.send(cmd)}.padding(vertical=12.dp),
                    horizontalAlignment=Alignment.CenterHorizontally){
                    Glyph(icon,size=23,color=if(active||cmd==Cmd.ENGINE)c else White)
                    Gap(7);Txt(v.action(cmd),13,White,Medium)
                }
            }
        }
    }
}
