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

private fun outline(d:String) = PathParser().parsePathString(d).toPath()

// The glass panels share the horizon at y=523 in a 603-wide design grid.
@Composable internal fun BenzScene(unit:Dp) {
    Box(Modifier.fillMaxWidth().height(unit*888).drawWithCache {
        val factor=size.width/603f
        val sky=Brush.verticalGradient(
            0f to Color(0xFF22273D), .14f to Color(0xFF343A55),
            .38f to Color(0xFF727997), .62f to Color(0xFFA0A2BA),
            .90f to Color(0xFFD5D6E4), 1f to Color(0xFFFAFAFF),
            endY=445f
        )
        val floor=Brush.verticalGradient(
            0f to Color(0xFFB5BDD7), .12f to Color(0xFFC4CBE2),
            .41f to Color(0xFFD4D8E8), .73f to Color(0xFFEDEFF6), 1f to Color.White,
            startY=445f,endY=876f
        )
        data class Glass(val body:Path,val rim:Path,val fill:Brush,val highlight:Float)
        fun sheet(edge:String,back:String,top:Long,mid:Long,base:Long,y:Float,depth:Float,shine:Float):Glass =
            Glass(outline(edge+back+"Z"),outline(edge),
                Brush.verticalGradient(listOf(Color(top),Color(mid),Color(base)),y,depth),shine)
        val panels=listOf(
            sheet("M-12 319 C83 295 141 264 255 288 S447 298 620 269",
                " C412 333 301 302 182 336 S53 357 -12 372",
                0x995C658B,0xBB626D91,0x11747BA1,279f,371f,.27f),
            sheet("M-12 365 C120 378 217 338 312 287 S473 218 621 237",
                " L621 287 C531 304 448 272 326 314 S114 412 -12 425",
                0x66333D67,0x99525F84,0x88485981,230f,417f,.25f),
            sheet("M-12 339 C108 292 133 276 238 282 S396 307 620 259",
                " C448 330 334 283 235 305 S94 388 -12 385",
                0x9944517E,0x77495B86,0x22545B86,271f,378f,.5f),
            sheet("M-12 311 C143 251 221 306 318 286 S469 256 620 253",
                " L620 274 C455 246 406 316 244 299 S67 307 -12 332",
                0x77535E81,0x33405381,0x66485077,245f,330f,.24f),
            sheet("M-12 365 C70 362 135 342 212 308 S388 283 488 289 S551 283 621 262",
                " C497 315 392 275 291 303 S130 391 -12 386",
                0x6654618C,0x8860709F,0x77526492,279f,386f,.47f),
            sheet("M-12 427 C152 405 251 295 330 281 S492 262 622 247",
                " L622 278 C482 298 418 262 331 291 S122 412 -12 430",
                0x88707EA9,0x7796A1C5,0x440F2B61,250f,430f,.86f),
            sheet("M-12 378 C180 384 220 302 393 304 S515 280 620 274",
                " C540 284 504 321 412 314 S201 373 -12 386",
                0x663E4F7B,0x66445584,0x22556384,286f,386f,.67f),
            sheet("M-12 387 C214 395 295 327 387 316 S511 320 620 269",
                " C495 338 475 312 386 320 S184 402 -12 389",
                0x99556491,0x9996A5C6,0x33FFFFFF,290f,388f,.65f)
        )
        val gleam=Brush.horizontalGradient(listOf(Color(0x66C8D5FF),White,
            Color(0xFFD7DDF7),White,Color(0x55DFE9FF)),0f,603f)
        val horizon=Brush.verticalGradient(listOf(Color.Transparent,White.copy(.88f),Color.Transparent),433f,455f)
        onDrawBehind {
            scale(factor,factor,pivot=Offset.Zero){
                drawRect(sky,size=Size(604f,446f))
                drawRect(floor,Offset(0f,445f),Size(604f,443f))
                panels.forEach { g->
                    drawPath(g.body,g.fill)
                    drawPath(g.rim,gleam,g.highlight*.09f,style=Stroke(10f))
                    drawPath(g.rim,gleam,g.highlight*.2f,style=Stroke(5f))
                    drawPath(g.rim,gleam,g.highlight,style=Stroke(2.2f))
                    drawPath(g.rim,gleam,g.highlight*.7f,style=Stroke(.8f))
                }
                drawRect(horizon,Offset(0f,433f),Size(603f,22f))
                drawLine(Color(0xFFB2B7D3),Offset(0f,445f),Offset(603f,445f),1f)
            }
        }
    })
}

@Composable internal fun BenzShadow(u:Dp,side:Boolean) {
    Box(Modifier.fillMaxWidth().height(u*610).drawWithCache {
        val factor=size.width/603f
        val shade=if(side) outline("M57 551 Q69 542 171 541 L507 541 Q584 547 530 554 Q370 572 71 559 Z")
            else outline("M55 554 Q48 548 102 542 L466 507 Q555 505 548 512 Q512 525 229 570 C180 582 78 568 55 554 Z")
        val pigment=Brush.horizontalGradient(listOf(Color(0xB14B4C58),Color(0xDD1B1D27),Color(0xBA393E4C)),55f,550f)
        onDrawBehind {
            scale(factor,factor,pivot=Offset.Zero) {
                for(i in 4 downTo 1) drawPath(shade,Color.Black.copy(.025f),style=Stroke(i*1.7f))
                drawPath(shade,pigment)
            }
        }
    })
}

@Composable internal fun HiddenPosition(u:Dp,mod:Modifier){
    Box(mod.clip(RoundedCornerShape(u*24)).background(Color(0xFFE9E9E9)).drawBehind {
        val w=size.width;val h=size.height
        fun haze(x:Float,y:Float,r:Float,c:Color) {
            drawRect(Brush.radialGradient(listOf(c,c.copy(alpha=0f)),Offset(w*x,h*y),w*r))
        }
        haze(.23f,.04f,.56f,Color(0xFFCACDD0))
        haze(.94f,.42f,.52f,Color(0xFFF7F7F7))
        haze(.24f,1f,.7f,Color(0xFFDBDDDF))
        haze(.5f,.69f,.28f,Color(0xFFD6D7D7))
        haze(.15f,.52f,.32f,Color(0xFFF0F1F2))
    }.border(u*1.4f,Color(0xFFD9DFE6),RoundedCornerShape(u*24)).padding(u*14)){
        Box(Modifier.align(Alignment.TopEnd)){BenzMark(Mark.PRIVATE,u*31,"位置已隐藏")}
    }
}
