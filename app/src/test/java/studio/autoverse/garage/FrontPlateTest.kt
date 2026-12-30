package studio.autoverse.garage

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.*
import org.junit.Test

class FrontPlateTest {
    @Test fun frontBoundsFollowScaleAndAlignment() {
        assertEquals(Rect(97f,184.5f,168f,212.5f),frontPlate("arrizoPro",false,Size(627f,313.5f)))
        assertEquals(Rect(158f,303f,255f,341f),frontPlate("arrizo",false,Size(887f,463f)))
        assertEquals(Rect(204f,369f,346f,425f),frontPlate("arrizoPro",false,Size(1274f,627f)))
    }

    @Test fun noPlateOnSideOrUnrelatedModels() {
        BrandRepository.all.forEach { model ->
            val size=Size(540f,270f)
            assertNull(frontPlate(model.id,true,size))
            assertEquals(model.id in setOf("arrizo","arrizoPro"),frontPlate(model.id,false,size)!=null)
        }
    }
}
