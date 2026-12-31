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
import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.delay
import org.junit.Rule
import org.junit.Test
import java.io.File
import kotlin.math.sin

// Render production RemoteViews on a sample desktop background.
class WidgetPreviewTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()
    @Test fun concept(){
        rule.runOnUiThread {rule.activity.setContent { HomeConcept() }}
        rule.waitForIdle()
        android.os.SystemClock.sleep(1900)
        val image=rule.onRoot().captureToImage().asAndroidBitmap()
        File(rule.activity.filesDir,"widgets.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG,100,it)
        }
    }
}

@Composable private fun HomeConcept(){
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0xff15294e),
        .32f to Color(0xff738ec1),.57f to Color(0xffffc4ac),1f to Color(0xff263558)))){
        Canvas(Modifier.matchParentSize()) {
            val w=size.width; val h=size.height
            for(i in 1..86) drawCircle(White.copy(.48f),if(i%6==0)1.5f else .84f,Offset((i*173%499)*w/500,(i*i*47%300)*h/1100))
            for(i in 0..5){
                val path=Path().apply{
                    moveTo(0f,h)
                    for(j in 0..300){
                        val x=j/300f
                        val y=.59f+i*.057f+.051f*sin(x*5+i*2f)+.009f*sin(x*27+i)+.003f*sin(x*135+i)
                        lineTo(w*x,h*y)
                    }
                    lineTo(w,h);close()
                }
                drawPath(path, Brush.verticalGradient(listOf(Color(0xff3d4a77),Color(0xff101936)),h*.5f,h),alpha=.38f+i*.115f)
            }
        }
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal=17.dp),horizontalAlignment=Alignment.CenterHorizontally){
            Spacer(Modifier.weight(1f))
            Txt("18:36",57,White,FontWeight.Light,tracking=-2f)
            Txt("10 月 18 日    星期日    ·    晴  23°",14,White,Medium)
            Spacer(Modifier.weight(1.4f))
            SampleWidget("e300l",true,Modifier.fillMaxWidth().aspectRatio(1.98f))
            Gap(12)
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                SampleWidget("evo",false,Modifier.weight(1f).aspectRatio(1f))
                SampleWidget("f35",false,Modifier.weight(1f).aspectRatio(1f))
            }
            Spacer(Modifier.weight(2f))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                repeat(3){ Box(Modifier.size(6.dp).background(White.copy(if(it==1)1f else .36f),CircleShape)) }
            }
            Gap(17)
            Row(Modifier.fillMaxWidth().background(White.copy(.13f),RoundedCornerShape(25.dp)).padding(vertical=12.dp),horizontalArrangement=Arrangement.SpaceEvenly){
                listOf(Icons.Outlined.Phone,Icons.Outlined.ChatBubbleOutline,Icons.Outlined.Language,Icons.Outlined.PhotoCamera).forEachIndexed{i,icon->
                    Box(Modifier.size(47.dp).background(listOf(Color(0xff16be78),Color(0xff2885fb),Color(0xff7a65e7),Color(0xff303744))[i],RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center){
                        Glyph(icon,size=26,color=White)
                    }
                }
            }
            Gap(12)
        }
    }
}
@Composable private fun SampleWidget(model:String,wide:Boolean,modifier:Modifier) {
    androidx.compose.ui.viewinterop.AndroidView(factory={ctx->
        val v=BrandRepository.create(BrandRepository.get(model))
        GarageWidgets.views(ctx,-model.length,wide,v).apply(ctx,android.widget.FrameLayout(ctx))
    },modifier=modifier)
}
