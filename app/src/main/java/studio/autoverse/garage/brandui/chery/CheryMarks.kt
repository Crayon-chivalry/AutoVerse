package studio.autoverse.garage

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

internal enum class ChMark { LOCK,OPEN,ENGINE,SOUND,ROOF,FAN,ARROW,HEX,BELL,TRIPS,FENCE,CAR,HOME,BAG,CLUB,ME }

@Composable internal fun ChIcon(mark:ChMark,dim:Dp,color:Color,description:String?=null){
    val semantics=if(description==null)Modifier else Modifier.semantics{contentDescription=description}
    Box(Modifier.size(dim).then(semantics).drawWithCache{
        val ratio=size.width/48f
        val paths=mutableMapOf<String,Path>()
        onDrawBehind{
            scale(ratio,ratio,Offset.Zero){
                fun trace(d:String,width:Float=1.9f,fill:Boolean=false,c:Color=color){
                    val path=paths.getOrPut(d){PathParser().parsePathString(d).toPath()}
                    drawPath(path,c,style=if(fill)Fill else Stroke(width,cap=StrokeCap.Round,join=StrokeJoin.Round))
                }
                fun ring(x:Float,y:Float,r:Float,weight:Float=2f)=drawCircle(color,r,Offset(x,y),style=Stroke(weight))
                when(mark){
                    ChMark.LOCK,ChMark.OPEN->{
                        trace("M10 18 H38 Q42 18 42 23 V39 Q42 44 37 44 H11 Q6 44 6 39 V23 Q6 18 10 18 Z M15 30 Q24 38 33 30")
                        trace(if(mark==ChMark.LOCK)"M14 18 V13 A10 10 0 0 1 34 13 V18" else "M14 18 V13 A10 10 0 0 1 34 13")
                    }
                    ChMark.ENGINE->trace("M2 14 V32 M20 6 H33 M26 6 V12 M9 14 Q9 12 11 12 H35 Q37 12 37 14 V18 H42 Q46 18 46 23 V33 Q46 35 43 35 H40 L37 40 H18 L9 32 Z M26 20 L22 26 H29 L25 32")
                    ChMark.SOUND->trace("M9 16 H13 L25 6 Q32 1 32 10 V38 Q32 47 25 42 L13 32 H9 C1 32 1 16 9 16 Z M38 16 L42 12 M39 24 H46 M38 32 L42 36",2.3f)
                    ChMark.ROOF->trace("M13 4 H35 L40 15 L36 42 H12 L8 15 Z M16 18 H32 M19 33 H29")
                    ChMark.FAN->repeat(4){i->rotate(i*90f,Offset(24f,24f)){
                        trace("M24 24 V5 C35 1 38 14 30 19 Z",2.2f)
                    }}
                    ChMark.ARROW->trace("M5 20 L43 4 L29 44 L21 28 Z M21 28 L30 18")
                    ChMark.HEX->{
                        trace("M15 5 H33 Q36 5 38 9 L46 23 Q47 24 45 27 L37 41 Q36 43 32 43 H15 Q12 43 10 40 L2 26 Q1 24 3 21 L11 8 Q12 5 15 5 Z")
                        ring(24f,24f,5.5f)
                    }
                    ChMark.BELL->trace("M3 38 H45 M8 37 V22 A16 16 0 0 1 40 22 V37 M24 3 V6 M20 43 Q24 47 28 43")
                    ChMark.TRIPS->trace("M8 8 H40 Q44 8 44 12 V37 Q44 41 40 41 H8 Q4 41 4 37 V12 Q4 8 8 8 Z M5 17 H43 M11 34 L19 26 L26 31 L36 23",2.4f)
                    ChMark.FENCE->{
                        trace("M13 8 H35 M13 40 H35 M8 13 V35 M40 13 V35",2.3f)
                        for(x in listOf(8f,40f))for(y in listOf(8f,40f))ring(x,y,4.3f,2.3f)
                    }
                    ChMark.CAR->{
                        trace("M2 17 L9 18 L13 9 Q15 5 20 5 H30 Q35 5 37 10 L40 18 L46 17 L43 22 Q46 25 45 41 H38 L37 37 H11 L10 41 H3 Q1 27 5 22 Z",fill=true)
                        trace("M8 22 L18 25 H30 L40 22 L34 28 H14 Z",fill=true,c=White)
                    }
                    ChMark.HOME->trace("M6 15 L24 3 L42 15 V37 Q42 44 36 44 H12 Q6 44 6 37 Z M15 28 Q24 36 33 28",2.2f)
                    ChMark.BAG->trace("M6 8 Q6 3 11 3 H37 Q42 3 42 8 V44 H6 Z M15 17 Q24 27 33 17",2.2f)
                    ChMark.CLUB->{
                        ring(24f,24f,20f)
                        trace("M5 23 Q24 10 43 23 M13 13 Q24 7 35 13 M17 33 Q24 39 31 33 M13 27 H18 M30 27 H35")
                    }
                    ChMark.ME->{
                        ring(24f,24f,20f)
                        trace("M19 21 V26 M29 21 V26 M18 33 Q24 37 30 33")
                    }
                }
            }
        }
    })
}
