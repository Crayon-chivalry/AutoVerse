package studio.autoverse.garage

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import java.io.File

class FrontPlateDeviceTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()

    @Test fun whitePlatesOnBothCars() {
        rule.runOnUiThread {
            rule.activity.setContent {
                Column(Modifier.statusBarsPadding()) {
                    Column(Modifier.testTag("cars").background(Color(0xfff1f4f7))) {
                        for (id in listOf("arrizoPro","arrizo")) {
                            CarImage(BrandRepository.get(id),Modifier.fillMaxWidth().aspectRatio(2f))
                        }
                    }
                }
            }
        }
        val cars=rule.onNodeWithTag("cars")
        rule.waitUntil(15000) {
            val image=cars.captureToImage()
            val pixels=image.toPixelMap()
            val w=image.width
            fun white(x:Float,y:Float)=pixels[(w*x).toInt(),(w*y).toInt()].toArgb()==Color.White.toArgb()
            val ready=(0..8).all {
                white(.165f+.011f*it,.318f) && white(.19f+.011f*it,.852f)
            }
            if(ready) File(rule.activity.filesDir,"chery-plates.png").outputStream().use {
                image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)
            }
            ready
        }
    }
}
