package com.marriott.mrt.wxapi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.tencent.mm.opensdk.constants.ConstantsAPI
import com.tencent.mm.opensdk.openapi.IWXAPI
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
import com.tencent.mm.opensdk.openapi.WXAPIFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeChatSdkManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    private var api: IWXAPI? = null

    fun regToWx() {
        val api = WXAPIFactory.createWXAPI(context, BuildConfig.WECHAT_SDK_APP_ID, true)
        this.api = api

        registerApp()

        ContextCompat.registerReceiver(
            context,
            object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    registerApp()
                }
            },
            IntentFilter(ConstantsAPI.ACTION_REFRESH_WXAPP),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        logSDKInitCompleteToEmbrace()
    }

    private fun logSDKInitCompleteToEmbrace() {
        CrashReporter.logInfo("WeChat SDK - Init Complete")
    }

    private fun registerApp() {
        api?.registerApp(BuildConfig.WECHAT_SDK_APP_ID)
    }

    fun handleIntent(intent: Intent?, handler: IWXAPIEventHandler) {
        api?.handleIntent(intent, handler)
    }
}
