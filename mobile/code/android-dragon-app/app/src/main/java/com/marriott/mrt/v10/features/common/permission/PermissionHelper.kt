package com.marriott.mrt.v10.features.common.permission

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

fun Fragment.requestPermission(permission: String, callback: PermissionCallbackDsl.() -> Unit) {
    val permissionCallback: PermissionCallback = PermissionCallbackDsl().apply { callback() }
    if (context?.hasPermission(permission) == true) {
        permissionCallback.onGranted()
        return
    }

    val fragmentManager = childFragmentManager
    val permissionFragment: PermissionFragment = fragmentManager.findFragmentByTag(PermissionFragment::class.java.canonicalName) as? PermissionFragment
            ?: PermissionFragment.newInstance(permissionCallback).apply fragment@{
                fragmentManager.beginTransaction().apply {
                    add(this@fragment, PermissionFragment::class.java.canonicalName)
                    commitNow()
                }
            }

    permissionFragment.requestPermission(permission)
}

private fun Context.hasPermission(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED