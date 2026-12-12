package com.marriott.lockframework.v2.delegate

import android.content.Context
import com.marriott.lockframework.v2.vendor_manager.VingManager

/**
 * A VendorDelegate that initializes a VingManager
 * @param context the context required to initialize the VingManager
 */
class VingDelegate(
        private val context: Context,
) : VendorDelegate<VingManager>() {

    override fun initVendorManager() = VingManager(context)
}
