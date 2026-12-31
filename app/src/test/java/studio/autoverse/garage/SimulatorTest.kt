package studio.autoverse.garage

import org.junit.Assert.*
import org.junit.Test

class SimulatorTest {
    private val han=BrandRepository.create(BrandRepository.all.first())
    private fun Vehicle.doIt(c:Cmd,n:Int=0)=VehicleSimulator.apply(this,c,n)
    @Test fun catalogIncludesCarsAndAircraft(){
        assertEquals(16,BrandRepository.all.map{it.id}.distinct().size)
        Brand.entries.forEach{b->assertTrue(BrandRepository.all.count{it.brand==b}>=1)}
    }
    @Test fun retiredIdsAreHiddenBeforeResolvingModel(){
        val old=listOf("benz0","benz1","audi1").map{han.copy(modelId=it)}
        assertEquals(listOf(han),BrandRepository.visible(old+han))
        assertTrue(BrandRepository.visible(old).isEmpty())
        assertEquals(8,Brand.entries.size)
        assertEquals("E 300 L",BrandRepository.get("e300l").name)
        val pro=BrandRepository.create(defaultCar(Brand.CHERY))
        assertEquals("arrizoPro",pro.modelId)
        assertEquals(2027,pro.model.year)
        assertNull(BrandRepository.get("horch").year)
        assertEquals(391,pro.range)
        assertEquals(22,pro.temp)
    }
    @Test fun independentIdsAndLogs(){
        assertNotEquals(han.id,BrandRepository.create(han.model).id)
        assertTrue(han.doIt(Cmd.FLASH).log.contains("闪灯"))
        assertTrue(han.log.isEmpty())
    }
    @Test fun lockRequiresClosure(){
        assertThrows(IllegalArgumentException::class.java){han.doIt(Cmd.TRUNK)}
        val open=han.doIt(Cmd.LOCK).doIt(Cmd.DOOR)
        assertTrue(open.warnings.isNotEmpty())
        assertThrows(IllegalArgumentException::class.java){open.doIt(Cmd.LOCK)}
        assertTrue(open.doIt(Cmd.DOOR).doIt(Cmd.LOCK).locked)
    }
    @Test fun hvacBoundariesAndMutualExclusion(){
        val hot=han.doIt(Cmd.TEMP,100).doIt(Cmd.FAN,-20).doIt(Cmd.AC).doIt(Cmd.HEAT)
        assertEquals(30,hot.temp);assertEquals(1,hot.fan);assertTrue(hot.ac)
        val cold=hot.doIt(Cmd.COOL).doIt(Cmd.TEMP,-99).doIt(Cmd.FAN,99)
        assertEquals(16,cold.temp);assertEquals(7,cold.fan)
        assertEquals(0,cold.heat);assertEquals(1,cold.cool)
        assertEquals(0,cold.doIt(Cmd.COOL).doIt(Cmd.COOL).doIt(Cmd.COOL).cool)
    }
    @Test fun drivingConsumesAppropriateEnergy(){
        BrandRepository.all.forEach{m->
            val v=BrandRepository.create(m)
            val n=v.doIt(Cmd.DRIVE)
            assertEquals(v.mileage+20,n.mileage)
            assertTrue(n.range<v.range)
            assertEquals(m.power!=Power.GAS,n.battery!=null)
            assertEquals(m.power!=Power.EV,n.fuel!=null)
            assertTrue(n.trips.contains("|20|"))
            if(m.power==Power.PHEV){
                assertEquals(v.fuel,n.fuel)
                assertTrue(v.copy(battery=0).doIt(Cmd.DRIVE).fuel!!<v.fuel!!)
            }
        }
    }
    @Test fun errorsAndUnsupportedStates(){
        assertThrows(IllegalArgumentException::class.java){han.doIt(Cmd.REFUEL)}
        assertThrows(IllegalArgumentException::class.java){han.doIt(Cmd.TIRE).doIt(Cmd.DRIVE)}
        assertThrows(IllegalArgumentException::class.java){han.copy(battery=0).doIt(Cmd.DRIVE)}
        assertEquals(100,han.doIt(Cmd.CHARGE).battery)
        assertEquals(0,han.doIt(Cmd.VENT).doIt(Cmd.WINDOW).windows)
    }

    @Test fun airControls() {
        val jet=BrandRepository.create(BrandRepository.get("f35"))
        val run=jet.doIt(Cmd.ENGINE)
        assertTrue(run.engine)
        assertThrows(IllegalArgumentException::class.java){run.doIt(Cmd.DOOR)}
        val open=run.doIt(Cmd.ENGINE).doIt(Cmd.DOOR)
        assertTrue(open.door)
        assertThrows(IllegalArgumentException::class.java){open.doIt(Cmd.ENGINE)}
        assertTrue(open.doIt(Cmd.FRONT).fogFront)
    }
    @Test fun carAndAircraftKeysAreDifferent() {
        assertEquals(listOf(Cmd.LOCK,Cmd.AC,Cmd.FLASH,Cmd.HORN),(0..3).map{GarageWidgets.command(false,it)})
        assertEquals(listOf(Cmd.ENGINE,Cmd.DOOR,Cmd.FRONT,null),(0..3).map{GarageWidgets.command(true,it)})
    }
}
