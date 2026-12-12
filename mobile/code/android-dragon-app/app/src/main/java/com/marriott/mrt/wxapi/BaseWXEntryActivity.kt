package com.marriott.mrt.wxapi

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import com.tencent.mm.opensdk.modelbase.BaseReq
import com.tencent.mm.opensdk.modelbase.BaseResp
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
import javax.inject.Inject

abstract class BaseWXEntryActivity : ComponentActivity(), IWXAPIEventHandler {
    private val tag get() = this::class.java.simpleName

    @Inject
    lateinit var weChatSdkManager: WeChatSdkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        weChatSdkManager.handleIntent(intent, this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        weChatSdkManager.handleIntent(intent, this)
    }

    override fun onReq(req: BaseReq?) {
        Log.i(tag, "onReq : $req")
    }

    override fun onResp(resp: BaseResp?) {
        Log.i(tag, "onResp : $resp")
        finish()
    }
}
