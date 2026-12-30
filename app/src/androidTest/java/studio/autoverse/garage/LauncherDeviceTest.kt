package studio.autoverse.garage

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class LauncherDeviceTest {
    @Suppress("DEPRECATION")
    @Test fun brandIconsAndLabels() {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val pm=ctx.packageManager
        val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(ctx.packageName)
        fun active()=pm.queryIntentActivities(intent,0).single()
        val original=active().activityInfo.name
        val initial=Desktop.entries.first { ctx.packageName+it.aliasName()==original }
        val bmp=Bitmap.createBitmap(1280,570,Bitmap.Config.ARGB_8888)
        val canvas=Canvas(bmp)
        canvas.drawColor(Color.rgb(240,243,248))
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize=34f; textAlign=Paint.Align.CENTER; color=Color.rgb(17,28,49)
        }
        try {
            Desktop.entries.forEachIndexed { i,brand ->
                Launcher.apply(ctx,brand)
                val entry=active()
                assertEquals(ctx.packageName+brand.aliasName(),entry.activityInfo.name)
                val title=entry.loadLabel(pm).toString()
                assertEquals(ctx.getString(brand.label),title)
                val x=160+(i%4)*320+if(i>=4)160 else 0
                val y=118+(i/4)*278
                entry.loadIcon(pm).apply {
                    setBounds(x-80,y-80,x+80,y+80)
                    draw(canvas)
                }
                canvas.drawText(title,x.toFloat(),y+133f,paint)
            }
            File(ctx.getExternalFilesDir(null),"launcher-grid.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG,100,it)
            }
        } finally {
            Launcher.apply(ctx,initial)
            bmp.recycle()
        }
        assertEquals(original,active().activityInfo.name)
    }
}
