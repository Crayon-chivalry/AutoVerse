package studio.autoverse.garage

import org.junit.Assert.*
import org.junit.Test

class VehiclePickerTest {
    @Test fun emptyPickerHasNoDefaultCar() {
        val garage=Garage()
        assertTrue(garage.displayNames.isEmpty())
        assertNull(garage.current)
    }

    @Test fun sameBrandAndSameNameStayIndividuallySelectable() {
        val e=BrandRepository.create(BrandRepository.get("e300l"))
        val other=BrandRepository.create(e.model).copy(plate="沪A12345")
        val s=BrandRepository.create(BrandRepository.get("s680"))
        val garage=Garage(cars=listOf(e,other,s),selected=other.id)
        assertEquals(other,garage.current)
        assertEquals(e,garage.copy(selected=e.id).current)
        assertEquals(3,garage.displayNames.values.toSet().size)
        assertEquals(garage.displayNames,garage.copy(cars=garage.cars.reversed()).displayNames)
        assertEquals(s.nickname,garage.displayNames[s.id])
    }
}
