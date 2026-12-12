package com.marriott.mrt.v10.core.actionable_share

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.Intent.EXTRA_CHOSEN_COMPONENT
import android.content.pm.PackageManager
import com.marriott.mrt.core.extensions.getApplicationInformation
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getParcelableExtras
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * This [BroadcastReceiver] is registered in the Manifest to be triggered when an app is selected
 * from the chooser to share the information. Action that need to be triggered when this happens can be started here.
 */
@AndroidEntryPoint
class ActionableShareReceiver : BroadcastReceiver() {

    @Inject
    lateinit var analytics: ActionableShareAnalytics

    companion object {
        const val APP_CATEGORY_SOCIAL = "Social"
        const val APP_CATEGORY_SMS = "SMS"
        const val APP_CATEGORY_EMAIL = "Email"
    }

    private val socialMediaPackageNames = arrayOf(
            "com.facebook.katana", // Facebook
            "com.facebook.orca", // Facebook Messenger
            "com.twitter.android", // Twitter
            "com.sina.weibo", // Weibo
            "com.tencent.mm", // WeChat
            "com.whatsapp" // Whatsapp
    )

    private val smsPackageNames = arrayOf(
            "com.android.mms", // Default system sms app
            "com.google.android.apps.messaging" // Android messages
    )

    private val emailPackageNames = arrayOf(
            "com.android.email", // Android Email App
            "com.google.android.gm", // Gmail App
            "com.microsoft.office.outlook", // Outlook
            "com.yahoo.mobile.client.android.mail" // Yahoo Mail
    )

    override fun onReceive(context: Context, intent: Intent) {
        intent.extras?.let { bundle ->
            val pageName: String? = bundle.getString(Intent.EXTRA_TITLE)
            var description: String? = bundle.getString(Intent.EXTRA_TEXT)
            val location: String? = bundle.getString(ActionableShareAnalytics.EXTRA_LOCATION)
            val propertyCode: String? = bundle.getString(ActionableShareAnalytics.EXTRA_MARSHA_CODE)

            var appName = ""
            val packageManager: PackageManager = context.packageManager
            //We will need to remove following check when we target Minimum SDK version to 33
            val componentInfo: ComponentName? = intent.getParcelableExtras(
                    EXTRA_CHOSEN_COMPONENT,
                    ComponentName::class.java
            )
            componentInfo?.let {
                appName = when {
                    smsPackageNames.contains(it.packageName) -> {
                        APP_CATEGORY_SMS
                    }

                    emailPackageNames.contains(it.packageName) -> {
                        APP_CATEGORY_EMAIL
                    }

                    else -> {
                        packageManager.getApplicationLabel(
                                packageManager.getApplicationInformation(
                                        it.packageName,
                                        PackageManager.GET_META_DATA
                                )
                        ) as String
                    }
                }
                description = if (socialMediaPackageNames.contains(it.packageName)) APP_CATEGORY_SOCIAL else description
            }
            analytics.trackActionShareOption(
                    pageName.getOrDefault(),
                    location.getOrDefault(),
                    description.getOrDefault(),
                    appName,
                    propertyCode.getOrDefault()
            )
        }
    }
}
