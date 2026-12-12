package com.marriott.mrt.v10.features.web.base

import android.Manifest
import android.webkit.PermissionRequest
import androidx.fragment.app.Fragment
import com.marriott.mrt.v10.features.common.permission.requestPermission

object WebCapabilities {

    fun requestPermission(fragment: Fragment, request: PermissionRequest) =
            request.resources.forEach { webkitPermission ->
                convertWebkitPermission(webkitPermission)?.let { permission ->
                    fragment.requestPermission(permission) {
                        onGranted {
                            request.grant(arrayOf(webkitPermission))
                        }
                        onDenied {
                            request.deny()
                        }
                    }
                }
            }

    private fun convertWebkitPermission(resource: String): String? =
            when (resource) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                else -> null
            }
}