package com.marriott.lockframework.v2.delegate

import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.vendor_manager.VendorManager
import kotlin.reflect.KProperty

/**
 * An abstract describing a VendorManager delagate.
 */
abstract class VendorDelegate<T : VendorManager> {

    private lateinit var vendorManager: T
    protected abstract fun initVendorManager(): T

    operator fun getValue(
            thisRef: KeyManager,
            property: KProperty<*>
    ): T {
        if (!this::vendorManager.isInitialized) {
            vendorManager = initVendorManager()
        }
        return vendorManager
    }
}
