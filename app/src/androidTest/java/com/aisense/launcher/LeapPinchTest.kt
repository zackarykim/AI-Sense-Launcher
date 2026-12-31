package com.aisense.launcher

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

        val intent = context.packageManager.getLaunchIntentForPackage("com.aisense.launcher")
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage("com.aisense.launcher")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
        device.wait(Until.hasObject(By.pkg("com.aisense.launcher")), 5000)
        device.waitForIdle(2000)

        val artifacts = File("/sdcard/Download")
        artifacts.mkdirs()
        listOf("leap-before.png", "leap-after.png", "leap-after-tap.png", "window-dump.xml", "window-dump-after.xml").forEach {
            File(artifacts, it).delete()
        }
        device.takeScreenshot(File(artifacts, "leap-before.png"))

        // Wait for home to settle (software GPU can be slow)
        device.wait(Until.hasObject(By.pkg("com.aisense.launcher")), 5000)
        Thread.sleep(4000)
        device.waitForIdle(2000)
        val root = device.findObject(By.pkg("com.aisense.launcher"))
        assertNotNull("Launcher root should exist", root)
        // Use params proven to work in runtime3 (0.5f, default speed)
        root!!.pinchClose(0.5f)

        var leapVisible = device.wait(Until.hasObject(By.textContains("LEAP VIEW")), 10000)
        if (!leapVisible) {
            // fallback: check hierarchy XML for Compose text that may not be exposed as UiObject text
            val dump = File(artifacts, "window-dump.xml")
            device.dumpWindowHierarchy(dump)
            val xml = dump.readText()
            leapVisible = xml.contains("LEAP VIEW")
        }
        device.waitForIdle(1000)
        device.takeScreenshot(File(artifacts, "leap-after.png"))
        assertTrue("LEAP VIEW should appear after pinch-in", leapVisible)

        // Tap page 4 card (center row middle page) to return
        val w = device.displayWidth
        val h = device.displayHeight
        device.click(w / 2, h / 2)
        var leapGone = device.wait(Until.gone(By.textContains("LEAP VIEW")), 6000)
        if (!leapGone) {
            val dump = File(artifacts, "window-dump-after.xml")
            device.dumpWindowHierarchy(dump)
            leapGone = !dump.readText().contains("LEAP VIEW")
        }
        device.waitForIdle(1000)
        device.takeScreenshot(File(artifacts, "leap-after-tap.png"))
        assertTrue("LEAP VIEW should be dismissed after tapping a page", leapGone)
        assertTrue(device.hasObject(By.pkg("com.aisense.launcher")))
    }
}

