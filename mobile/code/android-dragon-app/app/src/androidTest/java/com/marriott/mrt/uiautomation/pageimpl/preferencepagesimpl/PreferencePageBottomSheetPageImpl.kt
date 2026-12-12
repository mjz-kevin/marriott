package com.marriott.mrt.uiautomation.pageimpl.preferencepagesimpl

import android.util.Log
import androidx.test.uiautomator.UiObject
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.pages.preferencepages.PreferencePageBottomSheetPage

class PreferencePageBottomSheetPageImpl : PreferencePageBottomSheetPage {

    private val personalizedStarDescription =
            "根据个人偏好为我打造精彩住宿体验。我随时可以在通讯设置中更新该同意信息。"

    override fun closeButton(): UiObject {
        return findElementByRId("close")
    }

    override fun pageTitle(): UiObject {
        return findElementByText("分享您的偏好？")
    }

    override fun pageSubtitle(): UiObject {
        return findElementByText("与万豪旗下酒店分享个人偏好，畅享精彩纷呈的住宿体验。")
    }

    override fun personalizedStaySwitch(): UiObject {
        return findElementByRId("stayExperienceSwitch")

    }

    override fun personalizedStayDescription(): UiObject {
        return findElementByText(personalizedStarDescription)

    }

    override fun saveButton(): UiObject {
        return findElementByRId("saveButton")
    }

    override fun closeNotificationIfExist() {
        try {
            var attempts = 0
            while (attempts < 3 && closeButton().waitForExists(5000)) {
                closeButton().click()
                Log.d("Notification", "Attempt ${attempts + 1}: Close button clicked.")

                Thread.sleep(500)
                attempts++
            }

            if (closeButton().waitForExists(1000)) {
                Log.w("Notification", "Close button still exists after 3 attempts.")
            } else {
                Log.d("Notification", "Notification closed successfully.")
            }
        } catch (e: Exception) {
            Log.e("Notification", "Error while closing notification: ${e.message}")
        }
    }
}