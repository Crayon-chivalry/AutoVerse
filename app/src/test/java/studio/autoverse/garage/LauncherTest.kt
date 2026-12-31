package studio.autoverse.garage

import org.junit.Assert.*
import org.junit.Test

class LauncherTest {
    @Test fun everyTransitionKeepsOneReachableLauncher() {
        assertEquals(10,Desktop.entries.map { it.aliasName() }.distinct().size)
        for (from in Desktop.entries) for (to in Desktop.entries) {
            val current = mutableListOf(from)
            for ((brand,on) in Launcher.plan(current,to)) {
                if (on) current.add(brand) else current.remove(brand)
                assertTrue(current.isNotEmpty())
            }
            assertEquals(listOf(to),current)
            assertTrue(Launcher.plan(current,to).isEmpty())
        }
    }

    @Test fun repairInterruptedSwitchAndRespectPreference() {
        assertEquals(listOf(Desktop.Default to false),Launcher.plan(listOf(Desktop.Default,Desktop.BMW),Desktop.BMW))
        assertEquals(listOf(Desktop.Default to true),Launcher.plan(emptyList(),Desktop.Default))
        val v=BrandRepository.create(BrandRepository.get("maybach"))
        val garage=Garage(cars=listOf(v),selected=v.id)
        assertEquals(Desktop.MERCEDES,garage.desktopBrand)
        assertEquals(Desktop.Default,garage.copy(followBrand=false).desktopBrand)
        assertEquals(Desktop.Default,garage.copy(cars=emptyList()).desktopBrand)
    }
    @Test fun audiLabelBelongsToEachCar() {
        val a=BrandRepository.create(BrandRepository.get("audi0"))
        val b=BrandRepository.create(a.model)
        val garage=Garage(cars=listOf(a,b),selected=a.id,saicIds=setOf(b.id))
        assertEquals(Desktop.AUDI,garage.desktopBrand)
        assertEquals(Desktop.AUDI_SAIC,garage.copy(selected=b.id).desktopBrand)
        assertEquals(Desktop.Default,garage.copy(selected=b.id,followBrand=false).desktopBrand)
    }
}
