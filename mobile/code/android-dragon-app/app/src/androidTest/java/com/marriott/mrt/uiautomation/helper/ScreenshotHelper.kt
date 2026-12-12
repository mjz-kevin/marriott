package com.marriott.mrt.uiautomation.helper

import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Assert
import java.io.File
import java.io.FileNotFoundException

object ScreenshotHelper {

    private const val BASELINE_DIR = "screenshots" // stored in project assets
    private const val TEST_SCREENSHOT_PATH = "/sdcard/Download/" // stored in device

    private fun takeScreenshot(fileName: String): File? {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val screenshotFile = File(TEST_SCREENSHOT_PATH, "$fileName.png")

        return if (device.takeScreenshot(screenshotFile)) {
            println("Screenshot saved at: ${screenshotFile.absolutePath}")
            screenshotFile
        } else {
            println("Failed to take screenshot")
            null
        }
    }

    private fun compareScreenshots(
            baselineFileName: String,
            testFile: File,
            tolerance: Float = 9.0f
    ): Boolean {
        val context = InstrumentationRegistry.getInstrumentation().context
        val assetManager = context.assets
        // Construct the full asset path
        val assetPath = "$BASELINE_DIR/$baselineFileName.png"
        return try {
            assetManager.open(assetPath).use { inputStream ->
                val baselineBitmap = BitmapFactory.decodeStream(inputStream)
                val testBitmap = BitmapFactory.decodeFile(testFile.absolutePath)
                if (baselineBitmap == null || testBitmap == null) {
                    println("One or both bitmaps could not be loaded")
                    return false
                }
                if (baselineBitmap.width != testBitmap.width ||
                    baselineBitmap.height != testBitmap.height
                ) {
                    println("Bitmap dimensions don't match")
                    return false
                }
                val width = baselineBitmap.width
                val height = baselineBitmap.height
                var diffPixels = 0
                for (y in 0 until height) {
                    for (x in 0 until width) {
                        if (baselineBitmap.getPixel(x, y) != testBitmap.getPixel(x, y)) {
                            diffPixels++
                        }
                    }
                }
                val diffPercentage = (diffPixels.toFloat() / (width * height)) * 100
                println("UI Difference Detected: ${"%.5f".format(diffPercentage)}%")
                return diffPercentage < tolerance
            }
        } catch (e: FileNotFoundException) {
            println("Baseline screenshot not found: $assetPath")
            false
        } catch (e: Exception) {
            println("Error comparing screenshots: ${e.message}")
            false
        }
    }

    fun compareWithStoredScreenShot(storedFileName: String) {
        val file = generateRandomString(14)
        val testShot = takeScreenshot(file)
        Assert.assertTrue(
                "Screenshot comparison failed! UI has changed.",
                testShot != null && compareScreenshots(storedFileName, testShot),
        )
    }

    private fun generateRandomString(length: Int): String {
        val allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length)
                .map { allowedChars.random() }
                .joinToString("")
    }
}
