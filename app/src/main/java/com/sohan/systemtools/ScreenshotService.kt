package com.sohan.systemtools

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.os.Build
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.RequiresApi
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@RequiresApi(Build.VERSION_CODES.R)
class ScreenshotService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        var instance: ScreenshotService? = null

        fun capture(): Bitmap? {
            val svc = instance ?: return null
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
            val latch = CountDownLatch(1)
            var bmp: Bitmap? = null
            try {
                svc.takeScreenshot(
                    Display.DEFAULT_DISPLAY,
                    Executors.newSingleThreadExecutor(),
                    object : TakeScreenshotCallback {
                        override fun onSuccess(result: ScreenshotResult) {
                            try {
                                bmp = Bitmap.wrapHardwareBuffer(result.hardwareBuffer, result.colorSpace)
                                    ?.copy(Bitmap.Config.ARGB_8888, false)
                                result.hardwareBuffer.close()
                            } catch (e: Exception) { e.printStackTrace() }
                            latch.countDown()
                        }
                        override fun onFailure(errorCode: Int) {
                            latch.countDown()
                        }
                    }
                )
            } catch (e: Exception) { e.printStackTrace() }
            latch.await(5, TimeUnit.SECONDS)
            return bmp
        }
    }
}
