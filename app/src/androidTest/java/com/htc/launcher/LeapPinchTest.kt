package com.htc.launcher

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LeapPinchTest {

    @Test
    fun pinchIn_opensLeapOverview() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = instrumentation.targetContext

        device.wakeUp()
        device.pressHome()
        device.waitForIdle(3000)

        val intent = context.packageManager.getLaunchIntentForPackage("com.htc.launcher")
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage("com.htc.launcher")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
        device.wait(Until.hasObject(By.pkg("com.htc.launcher")), 5000)
        device.waitForIdle(2000)

        val artifacts = File("/sdcard/Download")
        artifacts.mkdirs()
        device.takeScreenshot(File(artifacts, "leap-before.png"))

        val root = device.findObject(By.pkg("com.htc.launcher").depth(0)) ?: device.findObject(By.pkg("com.htc.launcher"))
        assertNotNull("Launcher root should exist", root)
        // Try pinchClose multiple times with aggressive params (UiAutomator pinch can be flaky on Compose)
        var leapVisible = false
        repeat(3) { attempt ->
            root.pinchClose(0.25f, 500)
            leapVisible = device.wait(Until.hasObject(By.textContains("LEAP VIEW")), 2500)
            if (leapVisible) return@repeat
            device.waitForIdle(500)
        }
        device.waitForIdle(1000)
        device.takeScreenshot(File(artifacts, "leap-after.png"))
        assertTrue("LEAP VIEW should appear after pinch-in", leapVisible)

        // Tap page 4 card (center row middle page) to return
        val w = device.displayWidth
        val h = device.displayHeight
        device.click(w / 2, h / 2)
        val leapGone = device.wait(Until.gone(By.textContains("LEAP VIEW")), 4000)
        device.waitForIdle(1000)
        device.takeScreenshot(File(artifacts, "leap-after-tap.png"))
        assertTrue("LEAP VIEW should be dismissed after tapping a page", leapGone)
        assertTrue(device.hasObject(By.pkg("com.htc.launcher")))
    }
}
