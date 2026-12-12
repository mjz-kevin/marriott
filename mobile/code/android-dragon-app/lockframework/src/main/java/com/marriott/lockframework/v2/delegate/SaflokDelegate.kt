package com.marriott.lockframework.v2.delegate

import android.content.Context
import com.marriott.lockframework.v2.vendor_manager.SaflokManager
import com.marriott.lockframework.v2.vendor_manager.SaflokManager.SaflokConfig

/**
 * A VendorDelegate that initializes a SaflokManager
 * @param context the context required to initialize SaflokManager
 * @param saflokConfig a class that contains values for configuring Saflok/Legic SDK
 * issues with invalid build variant combinations with the main and lock framework.
 */
class SaflokDelegate(
        private val context: Context,
        private val saflokConfig: SaflokConfig,
) : VendorDelegate<SaflokManager>() {
    override fun initVendorManager() = SaflokManager(
            saflokConfig = saflokConfig,
            context = context,
    )
}
