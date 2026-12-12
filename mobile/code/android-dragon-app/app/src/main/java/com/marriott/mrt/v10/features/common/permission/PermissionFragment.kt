package com.marriott.mrt.v10.features.common.permission

import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment

class PermissionFragment: Fragment() {
    private var permissionCallback: PermissionCallback? = null
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) permissionCallback?.onGranted() else permissionCallback?.onDenied()
        permissionCallback = null
    }

    companion object {
        fun newInstance(callback: PermissionCallback): PermissionFragment = PermissionFragment().apply {
            permissionCallback = callback
        }
    }

    fun requestPermission(permission: String) = permissionLauncher.launch(permission)
}
interface PermissionCallback {
    val granted: (() -> Unit)?
    val denied: (() -> Unit)?

    fun onGranted() {
        granted?.invoke()
    }

    fun onDenied() {
        denied?.invoke()
    }
}
class PermissionCallbackDsl: PermissionCallback {
    override var granted: (() -> Unit)? = null
    override var denied: (() -> Unit)? = null

    fun onGranted(granted: () -> Unit) {
        this.granted = granted
    }

    fun onDenied(denied: () -> Unit) {
        this.denied = denied
    }
}