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

internal enum class Mark {
    SCAN,HEADSET,MAIL,PUMP,BATTERY,LOCK,UNLOCK,WINDOW,ROOF,FAN,
    CAR,TRIP,PRIVATE,GRID,SERVICE,STAR,BAG,PROFILE
}

private val ink=Color(0xFF090A0B)

@Composable internal fun BenzMark(mark:Mark,extent:Dp,label:String?=null,open:Boolean=false){
    val desc=if(label==null)Modifier else Modifier.semantics { contentDescription=label }
    Box(Modifier.size(extent).then(desc).drawWithCache {
        val factor=size.width/48f
        val shapes=mutableMapOf<String,Path>()
        fun path(d:String)=shapes.getOrPut(d){PathParser().parsePathString(d).toPath()}
        onDrawBehind {
            scale(factor,factor,pivot=Offset.Zero) {
                fun paint(d:String,c:Color=ink)=drawPath(path(d),c)
                fun line(d:String,thick:Float=3f,c:Color=ink)=drawPath(path(d),c,
                    style=Stroke(thick,cap=StrokeCap.Round,join=StrokeJoin.Round))
                fun box(x:Float,y:Float,w:Float,h:Float,r:Float,c:Color=ink)=
                    drawRoundRect(c,Offset(x,y),Size(w,h),CornerRadius(r))
                fun car(){
                    paint("M2 12 L9 14 L14 8 Q17 5 31 6 Q35 6 39 14 L46 12 L46 16 L42 18 Q46 21 45 37 Q45 40 43 40 L39 40 Q37 40 37 36 L11 36 Q11 40 9 40 L5 40 Q2 40 3 29 Q3 21 6 18 L2 16 Z")
                    paint("M10 17 L15 10 Q24 8 33 10 L38 17 Q24 19 10 17 Z M5 21 L16 24 Q7 30 5 21 Z M43 21 L32 24 Q41 30 43 21 Z M14 25 Q24 24 34 25 L31 29 H17 Z M10 32 H38 L39 34 H9 Z",White)
                }
                when(mark) {
                    Mark.SCAN->{
                        line("M6 13 V6 H14 M34 6 H42 V13 M42 35 V42 H34 M14 42 H6 V35",4f,White)
                        line("M5 24 H43",2f,White)
                    }
                    Mark.HEADSET->{
                        line("M7 27 V21 A17 17 0 0 1 41 21 V30 Q41 42 28 42",2.4f,White)
                        box(3f,19f,9f,17f,2.5f,White);box(36f,19f,9f,17f,2.5f,White)
                        box(20f,39.5f,10f,5f,2.5f,White)
                    }
                    Mark.MAIL->{
                        paint("M3 15 Q3 6 13 6 H34 Q44 6 44 16 V42 L36 36 H13 Q3 36 3 25 Z",White)
                        for(i in 0..2)box(11f,14f+6*i,if(i==0)18f else 25f,2.6f,1.3f,Color(0xFF282D43))
                        drawCircle(Color(0xFF272B41),10.5f,Offset(40f,9f))
                        drawCircle(Color(0xFFFF051C),8.4f,Offset(40f,9f))
                    }
                    Mark.PUMP->{
                        paint("M3 43 V40 H7 V4 H29 V40 H33 V43 Z",White)
                        box(10f,7f,16f,12f,0f,Color(0xFF9699B1))
                        line("M29 21 H32 Q35 21 35 25 V33 Q35 39 39 39 Q43 39 43 33 V14 L35 7",2.8f,White)
                        line("M39 11 V16 L43 20",2.2f,White)
                    }
                    Mark.BATTERY->{
                        box(18f,1f,12f,4f,1f,White)
                        line("M12 8 H36 V44 H12 Z",3f,White);box(15f,20f,18f,21f,1f,White)
                    }
                    Mark.LOCK,Mark.UNLOCK->{
                        if(mark==Mark.LOCK)line("M13 14 L14 9 Q14 6 17 6 H31 Q34 6 34 9 L35 14",3.6f)
                        else line("M34 14 L36 10 Q36 8 33 7 L21 2 Q18 1 16 5",3.6f)
                        paint("M10 22 Q10 18 14 18 Q24 17 34 18 Q38 18 38 22 L36 39 Q36 43 32 43 H16 Q12 43 12 39 Z")
                        box(22f,26f,4f,8f,2f,White)
                    }
                    Mark.WINDOW->{
                        paint("M1 24 L19 11 Q22 9 26 9 H43 Q47 9 47 13 V36 Q47 40 43 40 H8 Q4 40 4 37 Z")
                        paint("M6 23 L21 13 Q23 12 26 12 H44 V23 Z",White)
                        if(!open)paint("M13 21 L23 15 H41 V21 Z")
                    }
                    Mark.ROOF->{
                        line("M13 5 H35 Q38 5 38 8 V40 Q38 43 35 43 H13 Q10 43 10 40 V8 Q10 5 13 5 Z",3f)
                        for(i in (if(open)6 else 0)..8) box(14f,9f+3.5f*i,20f,2f,.8f)
                    }
                    Mark.FAN->{
                        repeat(4){i->
                            rotate(i*90f,Offset(24f,24f)){
                                paint("M23 25 C12 23 5 15 7 8 C10 -2 24 1 23 10 C23 14 19 18 25 22 Z")
                            }
                        }
                        drawCircle(ink,3.5f,Offset(24f,24f))
                    }
                    Mark.CAR->car()
                    Mark.TRIP->{
                        paint("M3 42 L25 32 L15 26 L29 19 L21 26 L33 33 L17 42 Z")
                        paint("M26 12 A8 8 0 1 1 42 12 Q41 17 34 28 Q27 17 26 12 Z")
                        drawCircle(White,3.6f,Offset(34f,12f))
                    }
                    Mark.PRIVATE->{
                        paint("M2 24 Q19 -4 46 24 Q23 52 2 24 Z")
                        drawCircle(White,11f,Offset(24f,24f));drawCircle(ink,7f,Offset(24f,24f))
                        line("M7 8 L40 41",8f,Color(0xFFEDEDED));line("M7 8 L40 41",4.3f)
                    }
                    Mark.GRID->for(i in 0..3)box(4f+(i%2)*22,4f+(i/2)*22,18f,18f,2.4f)
                    Mark.SERVICE->{
                        scale(.78f,.78f,Offset(0f,45f)){car()}
                        val diamond="M17 10 L24 2 H40 L47 10 L32 27 Z"
                        line(diamond,5f,White);paint(diamond)
                        line("M38 5 L43 10 L33 22",1.7f,White)
                    }
                    Mark.STAR->{
                        drawCircle(ink,21.8f,Offset(24f,24f),style=Stroke(2.3f))
                        repeat(3){i->rotate(120f*i,Offset(24f,24f)){
                            paint("M24 1 L26.6 24 L24 26 L21.4 24 Z")
                        }}
                    }
                    Mark.BAG->{
                        paint("M6 13 H42 L46 40 Q46 44 41 44 H7 Q2 44 2 40 Z")
                        line("M16 18 V8 Q16 4 20 4 H28 Q32 4 32 8 V18",2.3f)
                        line("M16 13 V18 M32 13 V18",2.3f,White)
                    }
                    Mark.PROFILE->{
                        drawCircle(ink,11.6f,Offset(24f,13f))
                        paint("M2 46 L6 32 L15 28 L24 34 L33 28 L42 32 L46 46 Z")
                    }
                }
            }
        }
    })
}
