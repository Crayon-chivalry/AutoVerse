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

@Composable fun MercedesStatusScreen(){
    PageBody{
        Heading("车辆状态")
        Indicator();Warning()
        GroupLabel("安全与门窗")
        Panel{StatusRows()}
        GroupLabel("车辆数据")
        Panel{MoreLinks()}
    }
}
@Composable fun MercedesControlScreen(){
    PageBody{
        Heading("远程控制")
        GroupLabel("进入车辆")
        Panel{CommandList(listOf(Cmd.LOCK,Cmd.DOOR,Cmd.WINDOW,Cmd.ROOF,Cmd.VENT,Cmd.TRUNK))}
        GroupLabel("寻车与出行")
        Panel{CommandList(listOf(Cmd.HORN,Cmd.FLASH,Cmd.ENGINE));Line();LinkRow(Page.CLIMATE,Icons.Outlined.AcUnit,app.v.acText)}
    }
}
@Composable fun MercedesAirConditionScreen(){
    val a=app
    val v=a.v
    PageBody{
        Heading("出发前调温")
        Box(Modifier.fillMaxWidth().padding(vertical=13.dp),contentAlignment=Alignment.Center){
            val highlight=sk.accent
            Canvas(Modifier.size(210.dp)){
                val w=7.dp.toPx()
                drawArc(White.copy(.14f),135f,270f,false,style=Stroke(w,cap=StrokeCap.Round))
                drawArc(highlight,135f,270f*(v.temp-16)/14f,false,style=Stroke(w,cap=StrokeCap.Round))
            }
            Column(Modifier.widthIn(max=282.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Txt("目标温度",14,sk.dim);Step(Cmd.TEMP,true)
                Tool(Icons.Outlined.PowerSettingsNew,v.action(Cmd.AC),if(v.ac)sk.accent else sk.dim){a.send(Cmd.AC)}
                Txt(if(v.ac)"空调运行中" else "空调已关闭",13,sk.dim)
            }
        }
        Panel{Step(Cmd.FAN);AirModes()}
        GroupLabel("舒适设置")
        Panel{CommandList(comfortCommands)}
        ClimateNote()
    }
}
