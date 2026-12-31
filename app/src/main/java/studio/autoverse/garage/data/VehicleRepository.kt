package studio.autoverse.garage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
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
abstract class GarageDb: RoomDatabase() {
    abstract fun vehicles():Vehicles
    companion object {
        private var database:GarageDb?=null
        @Synchronized fun open(context:Context)=database ?: Room.databaseBuilder(
            context.applicationContext,GarageDb::class.java,"vehicles.db").build().also{ database=it }
        val writes=kotlinx.coroutines.sync.Mutex()
        val widgetChanges=kotlinx.coroutines.flow.MutableStateFlow(0L)
    }
}
private val Context.selection by preferencesDataStore(name="garage")
class VehicleRepository(private val context:Context) {
    private fun locationKey(id:String)=stringPreferencesKey("location_"+id)
    suspend fun location(id:String)=context.selection.data.first()[locationKey(id)].orEmpty()
    suspend fun saveLocation(id:String,value:String){
        context.selection.edit {
            if(value.isBlank())it.remove(locationKey(id)) else it[locationKey(id)]=value
        }
    }
    private val saic=stringSetPreferencesKey("saic_audi_ids")
    suspend fun saicIds()=context.selection.data.first()[saic].orEmpty()
    suspend fun setSaic(id:String,on:Boolean) {
        context.selection.edit {
            val ids=it[saic].orEmpty()
            it[saic]=if(on) ids+id else ids-id
        }
    }
    private val follow=booleanPreferencesKey("follow_launcher_brand")
    suspend fun followBrand()=context.selection.data.first()[follow] ?: true
    suspend fun followBrand(on:Boolean){ context.selection.edit { it[follow]=on } }
    private val selected=stringPreferencesKey("last_vehicle")
    private val db=GarageDb.open(context)
    val cars=db.vehicles()
    suspend fun last()=context.selection.data.first()[selected]
    suspend fun choose(id:String?) {
        context.selection.edit { if(id==null) it.remove(selected) else it[selected]=id }
    }
}
