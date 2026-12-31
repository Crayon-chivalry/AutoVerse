package studio.autoverse.garage

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import android.app.ActivityManager.TaskDescription
import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

class MainActivity:ComponentActivity(){
    internal var widgetRequest by mutableStateOf<Int?>(null)
    override fun onNewIntent(intent:android.content.Intent){
        super.onNewIntent(intent)
        widgetRequest=GarageWidgets.requestId(intent)
    }
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        if(savedInstanceState==null) widgetRequest=GarageWidgets.requestId(intent)
        enableEdgeToEdge()
        setContent { AutoVerse() }
    }
    @Suppress("DEPRECATION")
    internal fun task(desktop:Desktop){
        val name=getString(desktop.label)
        val color=desktop.brand?.let{Color(it.accent)}?:Ink
        val icon=desktop.icon
        setTaskDescription(if(Build.VERSION.SDK_INT>=33)
            TaskDescription.Builder().setLabel(name).setIcon(icon).setPrimaryColor(color.toArgb()).build()
            else if(Build.VERSION.SDK_INT>=28) TaskDescription(name,icon,color.toArgb())
            else TaskDescription(name,null,color.toArgb()))
    }
}

enum class Page(val title:String){
    PICKER("我的车辆"), GARAGE("我的车库"), HOME("车辆"), STATUS("车辆状态"), CONTROL("车辆控制"),
    CLIMATE("空调与座椅"), TIRES("轮胎压力"), TRIPS("行驶数据"), INFO("车辆信息"),
    MESSAGES("消息记录"), ENERGY("能源管理")
}
class Session(val g:Garage,val vm:GarageManager,val nav:NavHostController){
    val v get()=requireNotNull(g.current)
    fun go(p:Page)=route(p.name)
    fun route(s:String) { if(!g.saving) nav.navigate(s){launchSingleTop=true} }
    fun showPicker() {
        nav.popBackStack(Page.PICKER.name,false)
    }
    fun openVehicle(vehicle:Vehicle) {
        vm.select(vehicle) {
            nav.navigate(Page.HOME.name) { popUpTo(Page.PICKER.name); launchSingleTop=true }
        }
    }
    fun back(){if(nav.previousBackStackEntry!=null) nav.popBackStack()}
    fun send(c:Cmd,value:Int=0)=vm.send(c,value)
}
val LocalSession=staticCompositionLocalOf<Session>{error("Session missing")}
val app @Composable get()=LocalSession.current
@Composable fun AutoVerse(vm:GarageManager=viewModel()){
    val g by vm.ui.collectAsStateWithLifecycle()
    if(!g.loaded){ Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){ CircularProgressIndicator() };return }
    val nav=rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val start=Page.PICKER.name
    val route=entry?.destination?.route?:start
    val page=Page.entries.find{it.name==route}
    val brand=g.current?.brand?.takeIf { page!=null && page!=Page.GARAGE && page!=Page.PICKER }
    val palette=skin(brand)
    val dark=palette.dark
    val host=LocalContext.current as MainActivity
    LaunchedEffect(host.widgetRequest,g.saving,entry!=null){
        val widgetId=host.widgetRequest
        if(widgetId!=null && !g.saving && entry!=null){
            host.widgetRequest=null
            val id=GarageWidgets.bound(host,widgetId)
            val car=g.cars.firstOrNull{it.id==id}
            if(car==null)nav.popBackStack(Page.PICKER.name,false)
            else Session(g,vm,nav).openVehicle(car)
        }
    }
    LaunchedEffect(g.desktopBrand){host.task(g.desktopBrand)}
    SideEffect{
        WindowCompat.getInsetsController(host.window,host.window.decorView).apply{
            isAppearanceLightStatusBars=!dark
            isAppearanceLightNavigationBars=!palette.dark || (brand==Brand.MERCEDES && page==Page.HOME)
        }
    }
    val scheme=if(palette.dark)darkColorScheme(primary=palette.accent,surface=palette.panel,onSurface=palette.fg)
        else lightColorScheme(primary=palette.accent,surface=Color.White,onSurface=palette.fg)
    MaterialTheme(colorScheme=scheme){
        CompositionLocalProvider(LocalSession provides Session(g,vm,nav), LocalSkin provides palette,
            LocalContentColor provides palette.fg){
            val outer=if(page!=Page.HOME)palette.bg else when(brand){
                Brand.BYD->Color(0xFF98D3EC)
                Brand.MERCEDES->Color(0xFF1D2236)
                Brand.CHERY->Color(0xFFBBC3EF)
                Brand.XIAOMI->Color(0xFF070D24)
                Brand.AUDI->Color(0xFFE9E9E9)
                else->palette.bg
            }
            Box(Modifier.fillMaxSize().background(if(brand==Brand.MERCEDES && page==Page.HOME) Brush.verticalGradient(0f to outer,.025f to Color(0xFF22273D),.06f to Color(0xFF22273D),.96f to White,1f to White) else if(brand==Brand.CHERY && page==Page.HOME) Brush.verticalGradient(0f to outer,.065f to Color(0xFFCAD0F2),.88f to White,1f to White) else Brush.verticalGradient(listOf(outer,palette.bg))),contentAlignment=Alignment.TopCenter){
                Box(Modifier.fillMaxSize().navigationBarsPadding().imePadding().displayCutoutPadding().statusBarsPadding()
                    .background(palette.bg),contentAlignment=Alignment.TopCenter){
                    NavHost(nav,startDestination=start,modifier=Modifier.widthIn(max=610.dp).fillMaxSize(),
                        enterTransition={fadeIn(tween(200))+slideInHorizontally(tween(240)){it/10}},
                        exitTransition={fadeOut(tween(130))},
                        popEnterTransition={fadeIn(tween(160))},
                        popExitTransition={slideOutHorizontally(tween(180)){it/6}+fadeOut(tween(130))}){
                        composable(Page.PICKER.name){VehiclePicker()}
                        composable("add"){Brands()}
                        composable("models/{brand}"){ Models(Brand.valueOf(it.arguments!!.getString("brand")!!)) }
                        composable(Page.GARAGE.name){GarageScreen()}
                        Page.entries.filterNot{it==Page.PICKER || it==Page.GARAGE}.forEach{p->
                            composable(p.name){
                                val car=app.g.current
                                if(car!=null) key(car.id){
                                    BrandUIRegistry(p,car.brand)
                                }
                                else LaunchedEffect(Unit){if(nav.currentDestination?.route==p.name) nav.popBackStack(Page.PICKER.name,false)}
                            }
                        }
                    }
                    val busy=g.busy?.takeUnless{it==Cmd.TEMP||it==Cmd.FAN||it==Cmd.AIR}
                    val message=busy?.let{"正在执行 · "+g.current?.action(it)}?:g.notice
                    if(message!=null) Row(Modifier.align(Alignment.BottomCenter).padding(18.dp)
                        .background(Ink.copy(.96f),RoundedCornerShape(24.dp)).padding(horizontal=18.dp,vertical=12.dp),
                        verticalAlignment=Alignment.CenterVertically) {
                        if(busy!=null){ CircularProgressIndicator(Modifier.size(17.dp),color=Color.White,strokeWidth=2.dp);Gap(10) }
                        Txt(message,14,Color.White)
                    }
                }
            }
        }
    }
}
