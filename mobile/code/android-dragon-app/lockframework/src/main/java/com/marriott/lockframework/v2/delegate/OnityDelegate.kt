package com.marriott.lockframework.v2.delegate

import android.content.Context
import com.marriott.lockframework.v2.vendor_manager.OnityManager

/**
 * A VendorDelegate that initializes an OnityManager
 * @param context the context required to initialize OnityManager
 * @param onityUrl the url used by the Onity SDK in order to authorize with the framework
 */
class OnityDelegate(
        private val context: Context,
        private val onityUrl: String,
) : VendorDelegate<OnityManager>() {

    override fun initVendorManager() = OnityManager(context, onityUrl)
}
