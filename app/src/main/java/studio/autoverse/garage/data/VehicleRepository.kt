package studio.autoverse.garage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.*
import kotlinx.coroutines.flow.first

@Dao
interface Vehicles {
    @Query("SELECT * FROM vehicles ORDER BY favorite DESC, rowid DESC")
    suspend fun list():List<Vehicle>
    @Insert suspend fun add(vehicle:Vehicle)
    @Update suspend fun save(vehicle:Vehicle)
    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun delete(id:String)
}
@Database(entities=[Vehicle::class],version=1,exportSchema=false)
abstract class GarageDb: RoomDatabase() { abstract fun vehicles():Vehicles }
private val Context.selection by preferencesDataStore(name="garage")
class VehicleRepository(private val context:Context) {
    private val selected=stringPreferencesKey("last_vehicle")
    private val db=Room.databaseBuilder(context,GarageDb::class.java,"vehicles.db").build()
    val cars=db.vehicles()
    suspend fun last()=context.selection.data.first()[selected]
    suspend fun last(b:Brand)=context.selection.data.first()[stringPreferencesKey(b.name)]
    suspend fun choose(id:String?,brand:Brand?) {
        context.selection.edit { if(id==null) it.remove(selected) else { it[selected]=id; if(brand!=null) it[stringPreferencesKey(brand.name)]=id } }
    }
}
