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
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class WidgetSetup:ComponentActivity(){
    private var vehicles by mutableStateOf<List<Vehicle>?>(null)
    private var id=AppWidgetManager.INVALID_APPWIDGET_ID
    private var completing=false
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID)
        if(!GarageWidgets.valid(this,id)){finish();return}
        setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize().background(Fog).systemBarsPadding().padding(20.dp)){
                    Gap(12);Txt("选择桌面展示",24,Ink,Bold)
                    Gap(7);Txt("每个小组件可以单独绑定，点名称可换车。",14,Muted);Gap(20)
                    val cars=vehicles
                    if(cars==null) CircularProgressIndicator()
                    else if(cars.isEmpty()){
                        Txt("车库里还没有车辆",18,Ink,Bold)
                        Gap(16)
                        Action("去添加车辆",Icons.Outlined.Add,Blue,White) {
                            startActivity(Intent(this@WidgetSetup,MainActivity::class.java))
                        }
                    }else{
                        val names=remember(cars){Garage(cars=cars).displayNames}
                        LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)){
                            items(cars,key={it.id}){car ->
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                    .background(White).clickable{choose(car)}.padding(14.dp),
                                    verticalAlignment=Alignment.CenterVertically){
                                    CarImage(car.model,Modifier.fillMaxWidth(.40f).aspectRatio(1.8f),car.paint,car.side)
                                    Gap(12)
                                    Column(Modifier.weight(1f)){
                                        Txt(names.getValue(car.id),17,Ink,Bold)
                                        Txt(car.plate.ifBlank {car.brand.cn+" · "+car.model.name},12,Muted)
                                    }
                                    if(GarageWidgets.bound(this@WidgetSetup,id)==car.id)
                                        Glyph(Icons.Outlined.CheckCircle,color=Blue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    override fun onResume(){
        super.onResume()
        if(!isFinishing) lifecycleScope.launch {
            vehicles=BrandRepository.visible(GarageDb.open(applicationContext).vehicles().list())
        }
    }
    private fun choose(car:Vehicle){
        if(completing)return
        completing=true
        lifecycleScope.launch{
            GarageWidgets.bind(applicationContext,id,car.id)
            GarageWidgets.refresh(applicationContext)
            setResult(RESULT_OK,Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id))
            finish()
        }
    }
}