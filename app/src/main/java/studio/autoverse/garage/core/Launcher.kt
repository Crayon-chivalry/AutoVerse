package studio.autoverse.garage

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi

internal enum class Desktop(val brand:Brand?,val label:Int,val icon:Int) {
    Default(null,R.string.name_mark,R.drawable.av_mark),
    BYD(Brand.BYD,R.string.name_byd,R.drawable.av_byd),
    MERCEDES(Brand.MERCEDES,R.string.name_benz,R.drawable.av_benz),
    BMW(Brand.BMW,R.string.name_bmw,R.drawable.av_bmw),
    AUDI(Brand.AUDI,R.string.name_audi,R.drawable.av_audi),
    AUDI_SAIC(Brand.AUDI,R.string.name_saic,R.drawable.av_saic),
    CHERY(Brand.CHERY,R.string.name_chery,R.drawable.av_chery),
    XIAOMI(Brand.XIAOMI,R.string.name_xiaomi,R.drawable.av_xiaomi),
    APOLLO(Brand.APOLLO,R.string.name_apollo,R.drawable.av_apollo),
    AIR(Brand.AIR,R.string.name_air,R.drawable.av_air);

    fun aliasName() = ".launcher." + name

    companion object {
        fun forVehicle(car:Vehicle?, follow:Boolean, saic:Set<String>):Desktop {
            if (!follow || car == null) return Default
            return when(car.brand) {
                Brand.BYD -> BYD
                Brand.MERCEDES -> MERCEDES
                Brand.BMW -> BMW
                Brand.AUDI -> if(car.id in saic) AUDI_SAIC else AUDI
                Brand.CHERY -> CHERY
                Brand.XIAOMI -> XIAOMI
                Brand.APOLLO -> APOLLO
                Brand.AIR -> AIR
            }
        }
    }
}

// Only aliases change. The actual activity stays enabled, even during a switch.
internal object Launcher {
    private const val KEEP = PackageManager.DONT_KILL_APP
    private const val ON = PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    private const val OFF = PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    @Synchronized
    fun apply(context:Context, target:Desktop) {
        val pm = context.packageManager
        fun alias(brand:Desktop) = ComponentName(context, context.packageName + brand.aliasName())
        val current = Desktop.entries.filter { brand ->
            when (pm.getComponentEnabledSetting(alias(brand))) {
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> brand == Desktop.Default
                ON -> true
                else -> false
            }
        }
        val changes = plan(current, target).map { (brand, enable) ->
            alias(brand) to if (enable) ON else OFF
        }
        if (changes.isEmpty()) return
        if (Build.VERSION.SDK_INT >= 33) {
            batch(pm, changes)
        } else {
            changes.forEach { (component, state) ->
                pm.setComponentEnabledSetting(component, state, KEEP)
            }
        }
    }

    // Enable first on older Android releases. A retry also fixes duplicate entries
    // if the app was interrupted halfway through the previous switch.
    internal fun plan(current:List<Desktop>, target:Desktop) = buildList {
        if (target !in current) add(target to true)
        current.filter { it != target }.forEach { add(it to false) }
    }

    @RequiresApi(33)
    private fun batch(pm:PackageManager, changes:List<Pair<ComponentName,Int>>) {
        pm.setComponentEnabledSettings(changes.map { (component, state) ->
            PackageManager.ComponentEnabledSetting(component, state, KEEP)
        })
    }
}
