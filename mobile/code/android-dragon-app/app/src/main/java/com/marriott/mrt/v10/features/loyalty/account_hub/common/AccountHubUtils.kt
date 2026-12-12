package com.marriott.mrt.v10.features.loyalty.account_hub.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.util.DeviceUtils.isChineseLocal
import com.marriott.mrt.v10.core.util.DeviceUtils.isJapaneseLocal
import com.marriott.mrt.v10.core.util.DeviceUtils.isKoreanLocal

object AccountHubUtils {
    private const val CLIPBOARD_LABEL = "text"

    /**
     *  Copies to selected text to
     */
    fun copyToClipboard(activity: FragmentActivity?, copyContent: String?) {
        activity?.let {
            val clipboardManager = it.getSystemService(
                    Context.CLIPBOARD_SERVICE
            ) as ClipboardManager
            val clipData = ClipData.newPlainText(CLIPBOARD_LABEL, copyContent ?: "")
            clipboardManager.setPrimaryClip(clipData)
        }
    }

    /**
     * @param userInfo
     * @return user name with firstName and lastName
     * eg:- if user name is BENJAMIN JONES then it will be Benjamin Jones
     */
    fun userNameFormat(userInfo: UserInfoModel): String {
        val firstName = userInfo.getUserFirstName().titleCase()
        val lastName = userInfo.getUserLastName().titleCase()

        return if (isChineseLocal() or isKoreanLocal() or isJapaneseLocal()) {
            if (lastName.isEmpty() or firstName.isEmpty()) {
                lastName.plus(firstName)
            } else {
                lastName.plus(" ").plus(firstName)
            }
        } else {
            if (firstName.isEmpty() or lastName.isEmpty()) {
                firstName.plus(lastName)
            } else {
                firstName.plus(" ").plus(lastName)
            }
        }
    }

}
