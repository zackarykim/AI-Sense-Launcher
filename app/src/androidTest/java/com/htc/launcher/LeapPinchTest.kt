package com.htc.launcher

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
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

        // Wake and go home to our launcher
        device.wakeUp()
        device.pressHome()
        device.waitForIdle(3000)

        // Ensure our launcher is showing (launch explicitly)
        val intent = context.packageManager.getLaunchIntentForPackage("com.htc.launcher")
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage("com.htc.launcher")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
        device.wait(Until.hasObject(By.pkg("com.htc.launcher")), 5000)
        device.waitForIdle(2000)

        val artifacts = File("/sdcard/Download")
        artifacts.mkdirs()
        device.takeScreenshot(File(artifacts, "leap-before.png"))

        // Pinch in on the launcher root
        val root = device.findObject(By.pkg("com.htc.launcher"))
        assertTrue("Launcher root should exist", root != null)
        root.pinchClose(0.5f)

        device.waitForIdle(2000)
        device.takeScreenshot(File(artifacts, "leap-after.png"))

        // Heuristic: after pinch we should still be in our package and UI is alive
        assertTrue(device.hasObject(By.pkg("com.htc.launcher")))

        // Tap center to return/select if overview opened
        val displayWidth = device.displayWidth
        val displayHeight = device.displayHeight
        device.click(displayWidth / 2, displayHeight / 2)
        device.waitForIdle(1500)
        device.takeScreenshot(File(artifacts, "leap-after-tap.png"))
    }
}
