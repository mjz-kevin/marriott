package com.marriott.mrt.v10.core.extensions

import androidx.fragment.app.FragmentTransaction
import androidx.navigation.fragment.NavHostFragment
import com.marriott.mrt.core.logging.TLogger

fun FragmentTransaction.safeDetach(fragment: NavHostFragment?, tag: String? = null) {
    if (fragment?.isDetached == false) {
        try {
            detach(fragment)
        } catch (e: Exception) {
            TLogger.e(
                tag = tag,
                message = e.message.orEmpty(),
                throwable = e,
            )
        }
    }
}
