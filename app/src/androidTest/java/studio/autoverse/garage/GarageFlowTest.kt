package studio.autoverse.garage

import android.graphics.Bitmap
import android.os.SystemClock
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
        val frame=device.uiAutomation.takeScreenshot()
        output.outputStream().use{frame.compress(Bitmap.CompressFormat.PNG,100,it)}
        frame.recycle()
    }
    private fun brands(){
        rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitFor(hasText("选择品牌"))
    }
    private fun checkHome(){
        waitFor((hasText("更新",substring=true) or hasText("远程控车") or hasText("车内温度") or hasText("智能空调")))
        rule.onAllNodesWithContentDescription("我的车库").assertCountEquals(0)
        rule.onAllNodesWithContentDescription("车辆信息").assertCountEquals(0)
    }
    @Test fun cheryLocation(){
        waitFor(hasText("选择品牌") or hasText("智能空调") or hasText("更新",substring=true) or hasText("远程控车") or hasText("车内温度"))
        if(!present(hasText("选择品牌"))) brands()
        text("奇瑞汽车")
        waitFor(hasText("智能空调"))
        screenshot("chery-home")
        icon("定位设置")
        waitFor(hasText("定位文字"))
        screenshot("chery-settings")
        rule.onNode(hasSetTextAction()).performTextReplacement("滨河路 18 号")
        text("保存")
        waitFor(hasText("滨河路 18 号"))
        brands()
        text("奇瑞汽车")
        waitFor(hasText("滨河路 18 号"))
        icon("定位设置")
        text("恢复默认")
        text("保存")
        waitFor(hasText("安徽省合肥市蜀山区五里墩街道"))
    }

    @Test fun addedModels(){
        waitFor(hasText("选择品牌") or hasText("智能空调") or hasText("更新",substring=true) or hasText("远程控车") or hasText("车内温度"))
        if(!present(hasText("选择品牌"))) brands()
        text("奇瑞汽车")
        waitFor(hasText("智能空调"))
        val manager=rule.runOnIdle {
            androidx.lifecycle.ViewModelProvider(rule.activity)[GarageManager::class.java]
        }
        for (id in listOf("horch","e300l","s680","rs7","arrizo","arrizoPro")) {
            val model=BrandRepository.get(id)
            rule.runOnIdle { manager.add(model){} }
            waitFor(hasContentDescription(model.brand.cn+" "+model.name+" · 前侧"))
            screenshot(id)
        }
    }

    @Test fun catalogAndState(){
        waitFor(hasText("选择品牌") or (hasText("更新",substring=true) or hasText("远程控车") or hasText("车内温度") or hasText("智能空调")))
        if(!present(hasText("选择品牌"))) brands()
        screenshot("brands")
        for(b in Brand.entries){
            text(b.cn)
            checkHome()
            screenshot(defaultCar(b).id)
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
            brands()
        }
        icon("我的车库")
        waitFor(hasText("添加车辆"))
        rule.onAllNodesWithContentDescription("编辑车辆").onFirst().assertExists()
        screenshot("garage")
        icon("返回")
        for(m in BrandRepository.all.filter{it!=defaultCar(it.brand)}){
            icon("我的车库")
            text("添加车辆")
            text(m.brand.cn)
            waitFor(hasText("选择车型"))
            if(m.id=="e300l")screenshot("models")
            text(m.name)
            checkHome()
            screenshot(m.id)
            brands()
            text(m.brand.cn)
            checkHome()
            waitFor(hasContentDescription(m.brand.cn+" "+m.name+" · 前侧"))
            brands()
        }
        icon("我的车库")
        text("汉 EV")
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
