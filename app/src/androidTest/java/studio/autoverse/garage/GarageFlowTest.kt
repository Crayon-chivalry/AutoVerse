package studio.autoverse.garage

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * Run on a dedicated emulator. Adds demo cars and leaves them available for inspection.
 */
class GarageFlowTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()
    private fun present(matcher:SemanticsMatcher)=rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    private fun waitFor(matcher:SemanticsMatcher){
        try {
            rule.waitUntil(timeoutMillis=20000){present(matcher)}
        } catch(error:Throwable){
            screenshot("timeout")
            throw AssertionError("Missing $matcher",error)
        }
        rule.waitForIdle()
    }
    private fun tap(matcher:SemanticsMatcher){
        waitFor(matcher)
        val node=rule.onAllNodes(matcher).onFirst()
        if(present(matcher and hasAnyAncestor(hasScrollAction()))) node.performScrollTo()
        node.performClick()
        rule.waitForIdle()
    }
    private fun text(s:String)=tap(hasText(s))
    private fun icon(s:String)=tap(hasContentDescription(s))
    private fun screenshot(name:String){
        // Allow the asynchronous vehicle asset and RenderThread to finish.
        SystemClock.sleep(1100)
        val device=InstrumentationRegistry.getInstrumentation()
        val output=File(device.targetContext.filesDir,"$name.png")
        val frame=rule.onRoot().captureToImage().asAndroidBitmap()
        output.outputStream().use{frame.compress(Bitmap.CompressFormat.PNG,100,it)}
        frame.recycle()
    }
    private fun picker(){
        rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitFor(hasText("我的车辆"))
    }
    private fun checkHome(){
        waitFor((hasText("PROJECT EVO") or hasText("F-35A") or hasText("更新",substring=true) or hasText("远程控车") or hasText("车内温度") or hasText("智能空调")))
        rule.onAllNodesWithContentDescription("我的车库").assertCountEquals(0)
        rule.onAllNodesWithContentDescription("车辆信息").assertCountEquals(0)
    }
    private val garage get()=rule.runOnIdle { ViewModelProvider(rule.activity)[GarageManager::class.java] }
    @Test fun emptyPicker() {
        val vm=garage
        rule.runOnUiThread {
            rule.activity.setContent {
                val session=Session(Garage(loaded=true),vm,rememberNavController())
                CompositionLocalProvider(LocalSession provides session,LocalSkin provides skin(null)){
                    Box(Modifier.systemBarsPadding()){ VehiclePicker() }
                }
            }
        }
        waitFor(hasText("请添加车辆"))
        rule.onNodeWithText("添加车辆").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("选择品牌").assertDoesNotExist()
        screenshot("picker-empty")
    }
    private fun add(model:CarModel):String {
        waitFor(hasText("我的车辆"))
        text("添加车辆")
        waitFor(hasText("选择品牌"))
        text(model.brand.cn)
        waitFor(hasText(if(model.brand==Brand.AIR)"选择机型" else "选择车型"))
        if(model.id=="e300l") screenshot("models")
        text(model.name)
        waitFor(hasText("我的车辆"))
        return requireNotNull(garage.ui.value.selected)
    }
    private fun open(id:String) {
        val card=hasTestTag("vehicle-"+id)
        val list=rule.onAllNodes(hasScrollToIndexAction()).onFirst()
        val index=garage.ui.value.cars.indexOfFirst { it.id==id }
        list.performScrollToIndex(index)
        waitFor(card)
        rule.onNode(card).performClick()
        checkHome()
        check(garage.ui.value.selected==id)
    }
    @Test fun newShowrooms(){
        open(add(BrandRepository.get("evo")))
        waitFor(hasText("PROJECT EVO"))
        screenshot("apollo")
        text("解锁")
        waitFor(hasText("锁车"))
        text("启动动力")
        waitFor(hasText("动力已启动"))
        screenshot("apollo-run")
        text("关闭动力")
        waitFor(hasText("动力已关闭"))
        text("切换侧面")
        waitFor(hasText("切换前侧"))
        icon("开始计时")
        icon("暂停计时")
        icon("复位")
        picker()
        open(add(BrandRepository.get("f35")))
        waitFor(hasText("冰蓝机库"))
        text("启动引擎")
        waitFor(hasText("引擎运行中"))
        text("打开航灯")
        waitFor(hasText("关闭航灯"))
        screenshot("flight")
        text("切换侧面")
        text("落日余晖")
        waitFor(hasText("侧视图"))
        screenshot("flight-side")
        text("关闭引擎")
        text("打开舱盖")
        waitFor(hasText("关闭舱盖"))
        screenshot("canopy")
        text("关闭舱盖")
        text("关闭展灯")
        waitFor(hasText("打开展灯"))
        text("机身档案")
        waitFor(hasText("飞机信息"))
        icon("返回")
        picker()
        screenshot("picker16")
    }
    @Test fun sameBrandPicker(){
        waitFor(hasText("我的车辆"))
        if(garage.ui.value.cars.isEmpty()){
            rule.onNodeWithText("请添加车辆").assertIsDisplayed()
            screenshot("picker-empty")
        }
        val first=add(BrandRepository.get("s680"))
        val second=add(BrandRepository.get("e300l"))
        check(first!=second)
        screenshot("picker-cars")
        open(first)
        waitFor(hasContentDescription("奔驰 迈巴赫 S 680 · 前侧"))
        picker()
        open(second)
        waitFor(hasContentDescription("奔驰 E 300 L · 前侧"))
        screenshot("e300l")
        picker()
        rule.activityRule.scenario.recreate()
        waitFor(hasText("我的车辆"))
        check(garage.ui.value.selected==second)
        check(garage.ui.value.cars.any { it.id==first })
    }
    @Test fun cheryLocation(){
        val chery=add(defaultCar(Brand.CHERY))
        open(chery)
        waitFor(hasText("智能空调"))
        screenshot("chery-home")
        icon("定位设置")
        waitFor(hasText("定位文字"))
        screenshot("chery-settings")
        rule.onNode(hasSetTextAction()).performTextReplacement("滨河路 18 号")
        text("保存")
        waitFor(hasText("滨河路 18 号"))
        picker()
        open(chery)
        waitFor(hasText("滨河路 18 号"))
        icon("定位设置")
        text("恢复默认")
        text("保存")
        waitFor(hasText("安徽省合肥市蜀山区五里墩街道"))
    }

    @Test fun addedModels(){
        for (id in listOf("horch","e300l","s680","rs7","arrizo","arrizoPro")) {
            val model=BrandRepository.get(id)
            open(add(model))
            waitFor(hasContentDescription(model.brand.cn+" "+model.name+" · 前侧"))
            screenshot(id)
            picker()
        }
    }

    @Test fun catalogAndState(){
        waitFor(hasText("我的车辆"))
        for(b in Brand.entries){
            open(add(defaultCar(b)))
            screenshot(defaultCar(b).id)
            if(b==Brand.APOLLO || b==Brand.AIR){ picker(); continue }
            if(b==Brand.AUDI){
                rule.onNodeWithText("爱车").assertIsDisplayed().assertHasNoClickAction()
                text("解锁")
                waitFor(hasText("操作成功",substring=true))
                text("上锁")
                waitFor(hasText("操作成功",substring=true))
                text("Audi Connect服务")
                waitFor(hasText("全部车辆控制"))
                screenshot("drawer")
                text("全部车辆控制")
                waitFor(hasText("门窗与动力"))
                icon("返回")
            }
            if(b==Brand.BYD) {
                rule.onNodeWithText("海洋").assertIsDisplayed().assertHasNoClickAction()
                icon("空调与座椅")
            } else when(b){
                Brand.MERCEDES->text("空调设置")
                Brand.CHERY->text("智能空调")
                Brand.XIAOMI->text("车内温度")
                else->text("空调与座椅")
            }
            waitFor(hasContentDescription("提高温度"))
            icon("提高温度")
            icon("提高风量")
            screenshot(defaultCar(b).id+"_air")
            icon("返回")
            checkHome()
            picker()
        }
        text("管理")
        waitFor(hasText("添加车辆"))
        rule.onAllNodesWithContentDescription("编辑车辆").onFirst().assertExists()
        screenshot("garage")
        icon("返回")
        for(m in BrandRepository.all.filter{it!=defaultCar(it.brand)}){
            val id=add(m)
            open(id)
            screenshot(m.id)
            picker()
            open(id)
            waitFor(hasContentDescription(m.brand.cn+" "+m.name+" · 前侧"))
            picker()
        }
        open(garage.ui.value.cars.first { it.modelId=="byd0" }.id)
        checkHome()
        icon("车辆状态")
        text("轮胎压力")
        text("测试低胎压提醒")
        waitFor(hasText("左前轮胎压偏低"))
        screenshot("warning")
        text("恢复正常胎压")
        waitFor(hasText("四轮胎压正常"))
        icon("返回")
        icon("返回")
        text("行驶数据")
        text("添加 20 km 行程")
        waitFor(hasText("12880 km"))
        screenshot("trips")
    }
}
