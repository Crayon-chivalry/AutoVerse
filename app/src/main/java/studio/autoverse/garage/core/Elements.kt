package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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

val Ink=Color(0xFF111D33)
val Fog=Color(0xFFF3F5F9)
val Blue=Color(0xFF1255CC)
val Muted=Color(0xFF637188)
val White=Color.White
val Bold=FontWeight.Bold
val Medium=FontWeight.Medium
data class Skin(val bg:Color=Fog,val panel:Color=White,val fg:Color=Ink,val dim:Color=Muted,
    val accent:Color=Blue,val radius:Int=20,val dark:Boolean=false)
fun skin(b:Brand?)=when(b){
    Brand.BYD->Skin(bg=Color(0xFFF1F8F9),accent=Color(0xFF007C87),radius=22)
    Brand.MERCEDES->Skin(Color(0xFF07101C),Color(0xFF152333),White,Color(0xFFB1BFD2),Color(0xFF77C8FF),14,true)
    Brand.BMW->Skin(Color(0xFFF0F3F6),White,Color(0xFF101B2B),Color(0xFF536479),Color(0xFF1456CF),7)
    Brand.APOLLO->Skin(Color(0xff100f11),Color(0xff211f21),White,Color(0xffb9b1ae),Color(0xffff7636),16,true)
    Brand.AIR->Skin(Color(0xff061522),Color(0xff102b3c),White,Color(0xff9abcca),Color(0xff65e2ff),12,true)
    Brand.CHERY->Skin(Color(0xFFF2F4F5),White,Color(0xFF18191C),Color(0xFF747780),Color(0xFF268EC3),9)
    Brand.XIAOMI->Skin(Color(0xFF0B0C10),Color(0xFF1E1F25),White,Color(0xFFAAABB2),Color(0xFF45CF91),14,true)
    Brand.AUDI->Skin(Color(0xFFF6F6F6),White,Color(0xFF131313),Color(0xFF606165),Color(0xFFB21130),2)
    else->Skin()
}
val LocalSkin=staticCompositionLocalOf{Skin()}
val sk @Composable get()=LocalSkin.current

@Composable fun Gap(n:Int){Spacer(Modifier.size(n.dp))}
@Composable fun Txt(s:String,size:Int=15,color:Color=LocalContentColor.current,
    weight:FontWeight=FontWeight.Normal,mod:Modifier=Modifier,lines:Int=3,
    family:FontFamily?=null,tracking:Float=0f){
    Text(s,mod,color=color,fontSize=size.sp,fontWeight=weight,fontFamily=family,
        maxLines=lines,overflow=TextOverflow.Ellipsis,lineHeight=(size*1.32f).sp,letterSpacing=tracking.sp)
}
@Composable fun Glyph(icon:ImageVector,desc:String?=null,size:Int=23,color:Color=LocalContentColor.current){
    Icon(icon,desc,Modifier.size(size.dp),tint=color)
}
@Composable fun Tool(icon:ImageVector,desc:String,tint:Color=LocalContentColor.current,run:()->Unit){
    IconButton(onClick=run){Glyph(icon,desc,24,tint)}
}
@Composable fun PageBody(pad:Int=20,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=pad.dp)){
        content()
        Gap(34)
    }
}
@Composable fun Heading(title:String,back:Boolean=true,right:@Composable RowScope.()->Unit={}){
    val a=app
    Row(Modifier.fillMaxWidth().heightIn(min=62.dp),verticalAlignment=Alignment.CenterVertically){
        if(back)Tool(Icons.AutoMirrored.Outlined.ArrowBack,"返回"){a.back()}
        Txt(title,20,sk.fg,Bold,Modifier.weight(1f),1)
        right()
    }
}
@Composable fun Panel(mod:Modifier=Modifier,pad:Int=18,fill:Color=sk.panel,run:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit){
    Column(mod.fillMaxWidth().clip(RoundedCornerShape(sk.radius.dp)).background(fill)
        .then(if(run!=null)Modifier.clickable(onClick=run) else Modifier).padding(pad.dp),content=content)
}
@Composable fun Action(title:String,icon:ImageVector?=null,fill:Color=sk.accent,
    text:Color=if(sk.dark) Ink else White,run:()->Unit){
    Row(Modifier.fillMaxWidth().heightIn(min=54.dp).clip(RoundedCornerShape(sk.radius.coerceAtMost(16).dp))
        .background(fill).clickable(onClick=run).padding(12.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.Center){
        if(icon!=null){Glyph(icon,color=text);Gap(9)}
        Txt(title,16,text,Medium)
    }
}
@Composable fun Line(){HorizontalDivider(color=sk.dim.copy(.13f))}
@Composable fun PairRow(label:String,value:String,icon:ImageVector?=null,onClick:(()->Unit)?=null){
    Row(Modifier.fillMaxWidth().heightIn(min=52.dp).then(if(onClick==null)Modifier else Modifier.clickable(onClick=onClick)),
        verticalAlignment=Alignment.CenterVertically){
        if(icon!=null){Glyph(icon,size=21,color=sk.accent);Gap(12)}
        Txt(label,15,sk.fg,Medium,Modifier.weight(1f))
        Txt(value,14,sk.dim,mod=Modifier.widthIn(max=180.dp))
        if(onClick!=null)Glyph(Icons.Outlined.ChevronRight,size=19,color=sk.dim)
    }
}
@Composable fun LinkRow(page:Page,icon:ImageVector,value:String="",label:String=page.title){
    val a=app
    PairRow(label,value,icon){a.go(page)}
}
@Composable fun GroupLabel(s:String){Gap(19);Txt(s,17,sk.fg,Bold);Gap(10)}
@Composable fun BatteryBar(level:Int,tint:Color=sk.accent,track:Color=sk.dim.copy(.14f)){
    Box(Modifier.fillMaxWidth().height(5.dp).background(track,CircleShape)){
        Box(Modifier.fillMaxWidth(level/100f).fillMaxHeight().background(tint,CircleShape))
    }
}
// Front-plate bounds in source pixels, centered like AsyncImage's ContentScale.Fit.
internal fun frontPlate(id:String,side:Boolean,viewport:Size):Rect? {
    if(side || viewport.isEmpty()) return null
    val source:Size
    val plate:Rect
    when(id) {
        "arrizoPro" -> { source=Size(1254f,627f); plate=Rect(194f,369f,336f,425f) }
        "arrizo" -> { source=Size(887f,443f); plate=Rect(158f,293f,255f,331f) }
        else -> return null
    }
    val scale=minOf(viewport.width/source.width,viewport.height/source.height)
    val origin=viewport.center-source.center*scale
    return Rect(origin+plate.topLeft*scale,plate.size*scale)
}

internal val vehicleTints=listOf(Triple(1f,1f,1f),Triple(.51f,.77f,1f),Triple(1f,.82f,.59f),
            Triple(1f,.39f,.46f),Triple(.48f,.52f,.59f))
@Composable fun CarImage(m:CarModel,mod:Modifier=Modifier,paint:Int=0,side:Boolean=false){
    val tint=remember(paint){
        val factors=vehicleTints[paint]
        ColorFilter.colorMatrix(ColorMatrix().apply{ setToScale(factors.first,factors.second,factors.third,1f) })
    }
    val asset="file:///android_asset/vehicles/${m.id}_${if(side)1 else 0}.png"
    val showPlate=!side && m.brand==Brand.CHERY
    val loaded=remember(asset){mutableStateOf(false)}
    // Draw after applying the paint color so the plate stays white.
    val layer=if(!showPlate) mod else mod.drawWithContent {
        drawContent()
        if(loaded.value) frontPlate(m.id,side,size)?.let { plate ->
            drawRoundRect(White,plate.topLeft,plate.size,CornerRadius(plate.height*.045f))
        }
    }
    AsyncImage(asset,"${m.brand.cn} ${m.name} · "+if(side)"侧面" else "前侧",layer,
        contentScale=ContentScale.Fit,colorFilter=if(paint==0)null else tint,
        onSuccess={if(showPlate) loaded.value=true})
}
@Composable fun Showcase(width:Float=1f,dot:Color=sk.accent){
    val a=app
    val v=a.v
    Column(Modifier.fillMaxWidth().clickable(onClickLabel="切换车辆视角"){a.vm.angle()},
        horizontalAlignment=Alignment.CenterHorizontally){
        Crossfade(v.side,animationSpec=tween(260),label="vehicle viewpoint"){side->
            CarImage(v.model,Modifier.fillMaxWidth(width).aspectRatio(2f),v.paint,side)
        }
        Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
            listOf(false,true).forEach{on->
                Box(Modifier.width(if(v.side==on)16.dp else 5.dp).height(5.dp)
                    .background(dot.copy(if(v.side==on)1f else .3f),CircleShape))
            }
        }
    }
}
@Composable fun Section(s:String,sub:String=""){
    Txt(s,26,sk.fg,Bold)
    if(sub.isNotEmpty()){Gap(4);Txt(sub,13,sk.dim)}
    Gap(16)
}
@Composable fun Note(){
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center,modifier=Modifier.fillMaxWidth().padding(top=18.dp)){
        Glyph(Icons.Outlined.Info,size=15,color=sk.dim);Gap(5);Txt("非官方体验 · 不连接真实车辆",12,sk.dim)
    }
}
