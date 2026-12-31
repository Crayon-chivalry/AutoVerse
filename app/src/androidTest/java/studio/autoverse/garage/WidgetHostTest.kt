package studio.autoverse.garage

import android.appwidget.*
import android.content.ComponentName
import android.content.Context
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay
import org.junit.Assert.*
import org.junit.Test
import org.junit.Assume.assumeTrue

class WidgetHostTest {
    @Test fun independentBindingsAndControls(){
        val test=InstrumentationRegistry.getInstrumentation()
        val c=test.targetContext
        val manager=AppWidgetManager.getInstance(c)
        val host=AppWidgetHost(c,17603)
        val ids=mutableListOf<Int>()
        val dao=GarageDb.open(c).vehicles()
        val car=BrandRepository.create(BrandRepository.get("evo"))
        val duplicate=BrandRepository.create(car.model)
        val jet=BrandRepository.create(BrandRepository.get("f35"))
        try {
            for(type in listOf(WideWidget::class.java,WideWidget::class.java,MiniWidget::class.java)){
                val id=host.allocateAppWidgetId()
                ids.add(id)
                assumeTrue("Use a dedicated emulator with widget binding enabled",manager.bindAppWidgetIdIfAllowed(id,ComponentName(c,type)))
            }
            runBlocking {
                dao.add(car);dao.add(jet);dao.add(duplicate)
                GarageWidgets.bind(c,ids[0],car.id)
                GarageWidgets.bind(c,ids[1],jet.id)
                GarageWidgets.bind(c,ids[2],duplicate.id)
                GarageWidgets.refresh(c)
                test.runOnMainSync {
                    for((i,id) in ids.withIndex()){
                        val v=listOf(car,jet,duplicate)[i]
                        val view=GarageWidgets.views(c,id,i!=2,v).apply(c,FrameLayout(c))
                        if(i<2)assertTrue(view.findViewById<ImageView>(R.id.key_0).performClick())
                    }
                }
                var tries=0
                while(tries++<125){
                    val list=dao.list()
                    if(list.any{it.id==jet.id && it.engine} && list.any{it.id==car.id && !it.locked})break
                    delay(120)
                }
                assertEquals(car.id,GarageWidgets.bound(c,ids[0]))
                assertEquals(jet.id,GarageWidgets.bound(c,ids[1]))
                assertFalse(dao.list().first{it.id==car.id}.locked)
                assertTrue(dao.list().first{it.id==jet.id}.engine)
                assertEquals(duplicate.id,GarageWidgets.bound(c,ids[2]))
                assertTrue(dao.list().first{it.id==duplicate.id}.locked)
                GarageWidgets.bind(c,ids[2],car.id)
                GarageWidgets.refresh(c)
                assertEquals(car.id,GarageWidgets.bound(c,ids[2]))
                dao.delete(jet.id)
                GarageWidgets.refresh(c)
                assertNull(GarageWidgets.bound(c,ids[1]))
                assertEquals(car.id,GarageWidgets.bound(c,ids[0]))
            }
        } finally {
            ids.forEach{GarageWidgets.bind(c,it,null);host.deleteAppWidgetId(it)}
            runBlocking { dao.delete(jet.id);dao.delete(car.id);dao.delete(duplicate.id) }
        }
    }
}