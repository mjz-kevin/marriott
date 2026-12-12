package com.marriott.mrt.v10.core.mlkit

import android.content.Context
import com.google.mlkit.common.MlKit

/**
 * Initialize MlKit manually to avoid compliance issue in China Market
 */
fun Context.initializeMlKit() {
    MlKit.initialize(this)
}
