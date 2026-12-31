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

import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.pointerInput

@Composable fun FitPhone(designWidth:Int,content:@Composable ()->Unit){
    BoxWithConstraints(Modifier.fillMaxSize()){
        val density=LocalDensity.current
        val ratio=(maxWidth.value/designWidth).coerceIn(.79f,1.23f)
        CompositionLocalProvider(LocalDensity provides Density(density.density*ratio,density.fontScale)){content()}
    }
}
@Composable fun elapsed(v:Vehicle):String{
    var now by remember {mutableLongStateOf(System.currentTimeMillis())}
    LaunchedEffect(v.updated){while(true){now=System.currentTimeMillis();delay(30000)}}
    val t=(now-v.updated)/60000
    return when{ t<1->"刚刚"; t<60->"${t}分钟前";t<1440->"${t/60}小时前";else->"${t/1440}天前" }
}
@Composable fun HeroAuto(mod:Modifier){
    val a=app
    val v=a.v
    Box(mod.clickable(onClickLabel="切换视角"){a.vm.angle()}){
        Crossfade(v.side,animationSpec=tween(250),label="angle"){side->
            CarImage(v.model,Modifier.fillMaxSize(),v.paint,side)
        }
    }
}
private val redMark=Color(0xFFD71946)
@Composable fun CarKey(type:String,audi:Boolean=false,dim:Int=28){
    Box(Modifier.size(dim.dp),contentAlignment=Alignment.Center){
        Canvas(Modifier.fillMaxSize()){
            scale(size.width/32f,pivot=Offset.Zero){
                val ink=if(audi)Color.Black else Color(0xFF191A22)
                val accent=if(audi)redMark else ink
                val w=if(audi)1.45f else 1.8f
                val brush=Stroke(w,cap=StrokeCap.Round,join=StrokeJoin.Round)
                fun line(x:Float,y:Float,u:Float,v:Float,c:Color=ink){
                    drawLine(c,Offset(x,y),Offset(u,v),w,StrokeCap.Round)
                }
                when(type){
                    "上锁","解锁"->{
                        val open=type=="解锁"
                        val x=if(open)20f else 10f
                        val y=if(open)3f else 2.5f
                        drawRoundRect(ink,Offset(if(open && audi)4f else 6f,14f),Size(if(open && audi)20f else 20f,14.5f),
                            CornerRadius(if(audi)0f else 2.4f),style=brush)
                        if(open && !audi){
                            drawArc(ink,-131f,141f,false,Offset(12f,2f),Size(14f,14f),style=brush)
                        } else {
                            drawArc(ink,180f,180f,false,Offset(x,y),Size(11f,11f),style=brush)
                            line(x,8.5f,x,14f);line(x+11f,8.5f,x+11f,if(open)11f else 14f)
                        }
                        if(audi && !open)line(13.5f,20f,18.5f,20f,accent)
                        else line(if(open && audi)14f else 16f,19f,if(open && audi)14f else 16f,23.4f,accent)
                    }
                    "熄火"->{
                        drawArc(ink,128f,280f,false,Offset(3.7f,3.7f),Size(24.6f,24.6f),style=brush)
                        drawPath(Path().apply{moveTo(22f,28f);lineTo(23f,24f);lineTo(26.5f,27f);close()},ink)
                    }
                    "车窗"->{
                        drawPath(Path().apply{moveTo(2f,17f);lineTo(10f,8f);lineTo(27f,8f);quadraticBezierTo(30f,8f,30f,11f);lineTo(30f,23f);lineTo(2f,23f);close()},ink,style=brush)
                        line(2f,17f,30f,17f)
                        drawPath(Path().apply{moveTo(18f,10f);lineTo(15f,15f);lineTo(21f,15f);close()},ink)
                    }
                    "闪灯"->{
                        drawArc(ink,-90f,180f,false,Offset(3f,4f),Size(26f,24f),style=brush)
                        line(16f,4f,16f,28f)
                        for(i in 0..2)line(2f,10f+8*i,11f,7f+8*i,if(i==1)accent else ink)
                    }
                    "鸣笛"->{
                        drawPath(Path().apply{moveTo(3f,11f);lineTo(14f,5f);lineTo(14f,27f);lineTo(3f,21f);close()},ink,style=brush)
                        drawArc(accent,-63f,126f,false,Offset(12f,11f),Size(10f,10f),style=brush)
                        drawArc(ink,-56f,112f,false,Offset(5f,4f),Size(24f,24f),style=brush)
                    }
                    "风扇"->repeat(5){i->rotate(i*72f,Offset(16f,16f)){
                        drawPath(Path().apply{moveTo(16f,16f);cubicTo(6f,15f,7f,2f,14f,2f);cubicTo(18f,2f,12f,8f,16f,16f)},ink,style=brush)
                    }}
                    "健康"->{
                        drawPath(Path().apply{moveTo(3f,14f);lineTo(8f,5f);lineTo(24f,5f);lineTo(29f,14f);lineTo(29f,27f);lineTo(24f,27f);lineTo(24f,24f);lineTo(8f,24f);lineTo(8f,27f);lineTo(3f,27f);close()},ink,style=brush)
                        drawPath(Path().apply{moveTo(7f,16f);lineTo(11f,16f);lineTo(14f,12f);lineTo(17f,20f);lineTo(20f,11f);lineTo(22f,16f);lineTo(25f,16f)},ink,style=brush)
                    }
                }
            }
        }
        if(type=="熄火")Txt("stop",8,Color.Black,Bold,family=FontFamily.SansSerif,tracking=-.5f)
    }
}

@Composable fun PlaceMap(compact:Boolean){
    Canvas(Modifier.fillMaxSize().clipToBounds()){
        val w=size.width; val h=size.height
        fun pt(x:Float,y:Float)=Offset(x*w,y*h)
        drawRect(Color(0xFFEFF1ED))
        drawPath(Path().apply{moveTo(0f,0f);lineTo(w*.38f,0f);lineTo(w*.16f,h);lineTo(0f,h);close()},Color(0xFFDDEEF8))
        for(i in -1..6){
            val x=i*.22f
            drawLine(White,pt(x,-.1f),pt(x+.23f,1.1f),3.dp.toPx())
            drawLine(White,pt(0f,x+.24f),pt(1f,x-.14f),4.dp.toPx())
        }
        val c=pt(if(compact).74f else .55f,.5f)
        drawCircle(Color(0xFF9ECF90).copy(.33f),24.dp.toPx(),c)
        drawLine(Color(0xFFB2D5A4),c,c+Offset(12.dp.toPx(),32.dp.toPx()),3.dp.toPx())
        rotate(-18f,c){
            drawRoundRect(Color(0xFF677783),c-Offset(6.dp.toPx(),12.dp.toPx()),Size(12.dp.toPx(),24.dp.toPx()),CornerRadius(4.dp.toPx()))
            drawRoundRect(Color(0xFFE5EBEE),c-Offset(5.dp.toPx(),8.dp.toPx()),Size(10.dp.toPx(),16.dp.toPx()),CornerRadius(3.dp.toPx()))
        }
    }
}
@Composable fun AudiMini(){
    Canvas(Modifier.size(31.dp,23.dp)){
        val w=size.width;val h=size.height
        drawPath(Path().apply{
            moveTo(.04f*w,.92f*h);lineTo(.04f*w,.47f*h);lineTo(.18f*w,.23f*h);lineTo(.24f*w,.05f*h)
            lineTo(.76f*w,.05f*h);lineTo(.82f*w,.23f*h);lineTo(.96f*w,.47f*h);lineTo(.96f*w,.92f*h)
            lineTo(.81f*w,.92f*h);lineTo(.81f*w,.84f*h);lineTo(.19f*w,.84f*h);lineTo(.19f*w,.92f*h);close()
        },Brush.verticalGradient(listOf(Color.Black,Color.Gray,Color.Black,Color.DarkGray)))
        drawRoundRect(Color(0xFF222222),Offset(w*.22f,h*.1f),Size(w*.56f,h*.22f),CornerRadius(3.dp.toPx()))
        drawLine(White,Offset(w*.06f,h*.46f),Offset(w*.28f,h*.5f),1.5.dp.toPx())
        drawLine(White,Offset(w*.94f,h*.46f),Offset(w*.72f,h*.5f),1.5.dp.toPx())
        repeat(4){drawCircle(White,w*.032f,Offset(w*(.42f+it*.052f),h*.62f),style=Stroke(.45.dp.toPx()))}
    }
}
@Composable fun BrandTabs(b:Brand){
    val ocean=b==Brand.BYD
    val audi=b==Brand.AUDI
    val dark=b==Brand.MERCEDES
    val neutral=when{audi->Color(0xFFD3D3D3);dark->Color(0xFFA9B7C7);else->Color(0xFF999999)}
    val labels=when(b){
        Brand.BYD->listOf("","","海洋","","")
        Brand.AUDI->listOf("发现","服务","爱车","商城","我的")
        Brand.BMW->listOf("车辆","地图","商城","探索","我的")
        Brand.APOLLO,Brand.AIR,Brand.CHERY,Brand.XIAOMI,Brand.MERCEDES->listOf("车辆","地图","服务","商城","我的")
    }
    val glyphs=with(Icons.Outlined){when(b){
        Brand.BYD->listOf(Explore,ShoppingBag,DirectionsCar,BookmarkBorder,PersonOutline)
        Brand.AUDI->listOf(Home,FavoriteBorder,DirectionsCar,ShoppingBag,PersonOutline)
        Brand.BMW->listOf(DirectionsCar,Map,ShoppingBag,Explore,PersonOutline)
        Brand.APOLLO,Brand.AIR,Brand.CHERY,Brand.XIAOMI,Brand.MERCEDES->listOf(DirectionsCar,Map,Build,ShoppingBag,PersonOutline)
    }}
    val selected=if(audi||ocean)2 else 0
    Row(Modifier.fillMaxWidth().pointerInput(Unit){
        // A decorative bar must intercept taps before they reach cards behind it.
        awaitPointerEventScope { while(true){ awaitPointerEvent().changes.forEach{it.consume()} } }
    }.then(if(ocean)Modifier.padding(horizontal=16.dp,vertical=4.dp) else Modifier)
        .height(if(ocean)62.dp else 60.dp).background(if(dark)Color(0xFF101B27) else White, RoundedCornerShape(if(ocean)17.dp else 0.dp)),
        verticalAlignment=Alignment.CenterVertically){
        glyphs.forEachIndexed{i,icon->
            val col=if(i!=selected)neutral else when(b){
                Brand.BMW->Blue
                Brand.APOLLO,Brand.AIR,Brand.CHERY,Brand.XIAOMI,Brand.MERCEDES->White
                Brand.BYD->Color(0xFF009FCE)
                Brand.AUDI->Color.Black
            }
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                if(ocean && i==2) Txt(labels[i],25,col,Medium,tracking=1f)
                else {
                    Box{
                        if(audi && i==2)AudiMini()
                        else if(audi || ocean) ReferenceTabMark(i,ocean,col)
                        else Glyph(icon,size=23,color=col)
                        if(ocean && i==4)Box(Modifier.offset(25.dp,2.dp).size(8.dp).background(Color(0xFFCA3527),CircleShape))
                    }
                    if(!ocean){Gap(3);Txt(labels[i],11,col,if(i==selected)Medium else FontWeight.Normal)}
                }
            }
        }
    }
}
@Composable private fun ReferenceTabMark(index:Int,ocean:Boolean,c:Color){
    Canvas(Modifier.size(if(ocean)25.dp else 22.dp)){
        scale(size.width/28f,pivot=Offset.Zero){
            val pen=Stroke(if(ocean)1.9f else 1.6f,cap=StrokeCap.Round,join=StrokeJoin.Round)
            fun trace(p:Path)=drawPath(p,c,style=pen)
            when{
                index==0 && ocean->{
                    drawCircle(c,11.4f,Offset(14f,14f),style=pen)
                    drawPath(Path().apply{moveTo(8.5f,19.5f);lineTo(11.9f,12f);lineTo(19.5f,8.5f);lineTo(16.1f,16f);close()},c)
                }
                index==0->trace(Path().apply{
                    moveTo(4f,24f);lineTo(4f,11f);lineTo(14f,3f);lineTo(24f,11f);lineTo(24f,24f);close()
                    moveTo(14f,15f);lineTo(14f,19f)
                })
                index==1 && !ocean->trace(Path().apply{
                    moveTo(14f,24f);lineTo(4f,14f);cubicTo(-2f,6f,7f,-1f,14f,7f)
                    cubicTo(21f,-1f,30f,6f,24f,14f);close()
                    moveTo(14f,17f);lineTo(20f,11f)
                })
                index==4->{
                    drawCircle(c,5.1f,Offset(14f,8f),style=pen)
                    trace(Path().apply{moveTo(4f,24f);cubicTo(4f,12f,24f,12f,24f,24f);close()})
                }
                index==3 && ocean->trace(Path().apply{
                    moveTo(4f,24f);lineTo(4f,8f);quadraticBezierTo(4f,3f,9f,3f);lineTo(19f,3f);quadraticBezierTo(24f,3f,24f,8f)
                    lineTo(24f,24f);lineTo(14f,19f);close();moveTo(10f,10f);lineTo(18f,10f)
                })
                else->{
                    trace(Path().apply{moveTo(4f,24f);lineTo(5.5f,if(ocean)4f else 8f);lineTo(22.5f,if(ocean)4f else 8f);lineTo(24f,24f);close()})
                    if(ocean)drawArc(c,38f,104f,false,Offset(8f,1f),Size(12f,11f),style=pen)
                    else trace(Path().apply{moveTo(10f,11f);lineTo(10f,6f);cubicTo(10f,0f,18f,0f,18f,6f);lineTo(18f,11f);moveTo(11f,19f);lineTo(17f,19f)})
                }
            }
        }
    }
}
