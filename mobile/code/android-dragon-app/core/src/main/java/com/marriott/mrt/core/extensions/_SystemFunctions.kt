package com.marriott.mrt.core.extensions

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/**
 * This file is created to abstract away all of the deprecated apis provided by Android system.
 *
 */

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
private fun isSystemTiramisuAndAbove() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Following method abstracts the usage of deprecated method  [Intent.getParcelableExtra]
 * (deprecated in API level 33) and the new method. We should use this method if we are reading a
 * parcelable value from intent.We can ignore when we set the minimum target version to 33
 *
 */
fun <T> Intent.getParcelableExtras(key: String, cls: Class<T>): T? =
        if (isSystemTiramisuAndAbove()) {
            getParcelableExtra(key, cls)
        } else {
            getParcelableExtra(key)
        }

/**
 *
 * Following method abstracts the usage of deprecated method  [PackageManager.getPackageInfo]
 * (deprecated in API level 33) and the new method. We should use this method if we are the application
 * information from Package manager .We can ignore this method when we set the
 * minimum target version to 33
 */
fun PackageManager.getApplicationInformation(packageName: String, flag: Int): ApplicationInfo =
        if (isSystemTiramisuAndAbove()) {
            getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(flag.toLong()))
        } else {
            getApplicationInfo(packageName, flag)
        }
