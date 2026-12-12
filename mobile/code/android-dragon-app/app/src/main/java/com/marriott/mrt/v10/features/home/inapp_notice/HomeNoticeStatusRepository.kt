package com.marriott.mrt.v10.features.home.inapp_notice

import android.content.SharedPreferences
import com.marriott.mrt.core.extensions.hashString
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class HomeNoticeStatusRepository @Inject constructor(
    @Named(SharedPreferenceConstants.InAppNoticeBannerStatusPrefs.NAME) private val sharedPrefs: SharedPreferences
) {
    fun setNoticeCanceled(noticeItem: HomeNoticeItem, member: Boolean) {
        val key = getKey(member)
        sharedPrefs.edit().putString(key, noticeItem.hashString())?.apply()
    }

    fun isNoticeCanceled(noticeItem: HomeNoticeItem, member: Boolean): Boolean {
        val key = getKey(member)
        return sharedPrefs.getString(key, "").equals(noticeItem.hashString())
    }

    private fun getKey(member: Boolean): String = if (member) {
        SharedPreferenceConstants.InAppNoticeBannerStatusPrefs.Keys.MEMBER_NOTICE_BANNER_CANCELED
    } else {
        SharedPreferenceConstants.InAppNoticeBannerStatusPrefs.Keys.GUEST_NOTICE_BANNER_CANCELED
    }
}
