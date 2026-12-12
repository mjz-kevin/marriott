package com.marriott.mrt.core.extensions

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LabeledIntent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.CalendarContract
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.getSystemService
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.marriott.mrt.core.logging.TLogger
import java.io.IOException
import java.nio.charset.Charset

private const val GMAIL_PACKAGE_NAME = "android.gm"
private const val TWITTER_PACKAGE_NAME = "twitter"
private const val SMS_PACKAGE_NAME = "mms"
private const val MESSAGING_PACKAGE_NAME = "android.messaging"
private const val WHATSAPP_PACKAGE_NAME = "com.whatsapp"
private const val FACEBOOK_MESSENGER_PACKAGE_NAME = "com.facebook"
private const val TEXT_TYPE = "text/plain"

fun Context.readAssetsFile(filePath: String): String? {
    return runCatching {
        assets.open(filePath).bufferedReader().use {
            it.readText()
        }
    }.getOrNull()
}

/**
 * Read the provided raw resource [resId] and return its value as a String.
 */
fun Context.readResourceFile(@RawRes resId: Int): String? {
    val inputStream = resources.openRawResource(resId)
    var resourceString: String? = null
    try {
        val buffer = ByteArray(inputStream.available())
        inputStream.read(buffer)
        resourceString = String(buffer, Charset.forName("UTF-8"))
    } catch (e: IOException) {
        TLogger.e("Context", "Exception reading asset file.", e)
    } finally {
        try {
            inputStream.close()
        } catch (e: IOException) {
            TLogger.e("Context", "Exception closing InputStream after reading asset file.", e)
        }
    }
    return resourceString
}

/**
 * Extension function to quickly launch the location services settings.
 */
fun Context.openLocationServices() {
    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * Extension function to quickly launch the application settings
 */
fun Context.openApplicationSettings() {
    val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * Extension function to launch the application Notification settings
 */
fun Context.openApplicationNotificationSettings() {
    val intent = Intent().apply {
        action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * Extension function to quickly launch the bluetooth settings
 */
fun Context.openBluetoothSettings() {
    val intent = Intent(
            Settings.ACTION_BLUETOOTH_SETTINGS
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * Extension function to quickly launch the security settings
 */
fun Context.openSecuritySettings() {
    val intent = Intent(
            Settings.ACTION_SECURITY_SETTINGS
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * Extension function to add a calendar event.
 *
 * @param title the event's title.
 * @param description a description for the event.
 * @param location the event's location.
 * @param startMillis the event's start time in milliseconds.
 * @param endMillis the event's end time in milliseconds.
 */
fun Context.addCalendarEvent(
        title: String,
        description: String? = null,
        location: String,
        startMillis: Long,
        endMillis: Long
) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.DESCRIPTION, description)
        putExtra(CalendarContract.Events.EVENT_LOCATION, location)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        putExtra(CalendarContract.Events.ALL_DAY, true)
    }

    // We need to verify an activity will receive the intent to avoid crash.
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

/**
 * Extension function for sharing the content.
 *
 * @param text - sharing content string.
 * @param broadcastReceiver - BroadcastReceiver that receives event when an app is selected in the chooser
 * @param pageName - Page name to be sent to analytics
 * @param location - Location data to be sent in analytics
 * @param propertyCode - Property code to be sent in analytics
 * @param subject - Subject to be sent to email
 */
fun Context.startShareIntent(
    text: String,
                             broadcastReceiver: BroadcastReceiver,
                             pageName: String = "",
                             location: String = "",
                             propertyCode: String = "",
                             subject: String = ""
) {
    val intent = Intent().apply {
        action = Intent.ACTION_SEND
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        type = TEXT_TYPE
    }
    try {
        val receiverIntent = Intent(this, broadcastReceiver::class.java).apply {
            if (pageName.isNotEmpty()) {
                putExtra(Intent.EXTRA_TITLE, pageName)
            }

            if (location.isNotEmpty()) {
                putExtra("extra_location", location)
            }

            if (propertyCode.isNotEmpty()) {
                putExtra("extra_marsha_code", propertyCode)
            }
        }
        val pendingIntent = PendingIntent.getBroadcast(this, 0, receiverIntent, getPendingIntentFlag())
        val chooser = Intent.createChooser(intent, "", pendingIntent.intentSender)

        startActivity(chooser)

    } catch (ex: Exception) {
        TLogger.e("Context", ex.message)
    }
}

/**
 * Extension function for sharing to SMS supported apps.
 *
 * @param body - SMS body message
 * @param pageName - Page name to be sent to analytics
 * @param location - Location data to be sent in analytics
 * @param propertyCode - Property code to be sent in analytics
 * @param broadcastReceiver - BroadcastReceiver that receives event when an app is selected in the chooser
 */
fun Context.startSmsShareIntent(
        body: String,
        pageName: String = "",
        location: String = "",
        propertyCode: String = "",
        broadcastReceiver: BroadcastReceiver
) {
    try {
        // Business wants to send a smsIntent, however these intents may only accept a plain/text intent
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:")
            putExtra("sms_body", body)
        }

        // We need to cross reference the required smsIntents with textIntents to get all shared apps
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = TEXT_TYPE
            putExtra(Intent.EXTRA_TEXT, body)
        }

        // Get a list of activities that can handle both smsIntent and textIntent. This is needed
        // because several messaging apps have had issues handling the sms intent but work fine
        // when opening with a plain/text intent. In order to fix these launch issues while still
        // only displaying SMS apps in the share sheet, we query the activities that can handle both
        // sms and plain/text intents and then create a list of explicit plain/text intents using
        // the activity package names.
        val resolveInfoList = packageManager.getMatchingIntentActivities(smsIntent, textIntent)

        // Now we build a list of explicit intents to send plain/text
        val customIntentList = mutableListOf<Intent>()
        for (resolveInfo in resolveInfoList) {
            // Using the shared cross referenced activity list, create plain/text intents
            // and add them to our custom intent list.
            resolveInfo.activityInfo.packageName?.orNull()?.let { packageName ->
                // Do not add the facebook intent to the customList.
                if (packageName.contains(FACEBOOK_MESSENGER_PACKAGE_NAME).not()) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = TEXT_TYPE
                        putExtra(Intent.EXTRA_TEXT, body)
                        setPackage(packageName)
                    }
                    customIntentList.add(intent)
                }
            }
        }
        if (customIntentList.isNotEmpty()) {
            // Use the first intent in the list as basis to create shareSheet
            val targetIntent = customIntentList.firstOrNull()
            customIntentList.removeAt(0)

            // Create pending intent to report analytics after activity is resolved
            val receiverIntent = Intent(this, broadcastReceiver::class.java).apply {
                putExtra(Intent.EXTRA_TITLE, pageName)
                putExtra("extra_location", location)
                putExtra("extra_marsha_code", propertyCode)
            }
            val pendingIntent = PendingIntent.getBroadcast(this, 0, receiverIntent, getPendingIntentFlag())

            // Create the base shareSheet intent using the first customIntent in our list.
            val chooserIntent = Intent.createChooser(targetIntent, "", pendingIntent.intentSender)
            if (customIntentList.isNotEmpty()) {
                val extraIntents: Array<Intent> = customIntentList.toTypedArray()
                // add all additional intents, which are in our customIntentList.
                chooserIntent.putExtra(Intent.EXTRA_ALTERNATE_INTENTS, extraIntents)
            }
            // chooserIntent will either launch a shareSheet with many intents
            // or open the single intent if it exist
            startActivity(chooserIntent)
        } else {
            TLogger.e("Context", "There is no app to handle")
        }
    } catch (ex: ActivityNotFoundException) {
        TLogger.e("Context", ex.message)
    }
}

/**
 * This function identifies which activities are shared between two intents and returns a new list of
 * shared activities
 *
 * @param intent1
 * @param intent2
 */
private fun PackageManager.getMatchingIntentActivities(intent1: Intent, intent2: Intent): List<ResolveInfo> {
    val intentResolveInfoList1: List<ResolveInfo> = queryIntentActivities(intent1, PackageManager.MATCH_DEFAULT_ONLY)
    val intentResolveInfoList2: List<ResolveInfo> = queryIntentActivities(intent2, PackageManager.MATCH_DEFAULT_ONLY)
    return intentResolveInfoList1.filter { resolveInfo1 ->
        intentResolveInfoList2.any { resolveInfo2 ->
            resolveInfo1.hasMatchingComponentNames(resolveInfo2)
        }
    }
}

/**
 * This function takes the resolvedInfo which comes from the Intent
 * to gather the packageNames used to create it.
 *
 * @param other: resolvedInfo from a secondarys intent
 */
private fun ResolveInfo.hasMatchingComponentNames(other: ResolveInfo): Boolean {
    return activityInfo?.packageName == other.activityInfo?.packageName
}

/**
 * Extension function for sharing the Image
 *
 * @param intentType - Sharing content Intent Type like  image/jpg etc
 * @param screenshotUri - Screenshot Uri
 * @param subject - Subject line in Email
 * @param text - text to be shared as part of Body in Email, SMS etc
 * @param chooserTitle - Title to be displayed in Intent chooser
 * @param pageName - Page name to be sent to analytics
 * @param description - Description to be sent in analytics
 * @param location - Location data to be sent in analytics
 * @param propertyCode - Property code to be sent in analytics
 * @param broadcastReceiver - BroadcastReceiver that receives event when an app is selected in the chooser
 */
fun Context.shareImageIntent(
        intentType: String?,
        screenshotUri: Uri,
        subject: String?,
        text: String?,
        chooserTitle: String?,
        pageName: String,
        description: String,
        location: String = "",
        propertyCode: String = "",
        broadcastReceiver: BroadcastReceiver
) {
    val actionIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = intentType
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        putExtra(Intent.EXTRA_STREAM, screenshotUri)
        putExtra(Intent.EXTRA_TEXT, subject + text)
        putExtra(Intent.EXTRA_TITLE, chooserTitle)
    }
    try {
        val receiverIntent = Intent(this, broadcastReceiver::class.java).apply {
            putExtra(Intent.EXTRA_TITLE, pageName)
            putExtra(Intent.EXTRA_TEXT, description)
            putExtra("extra_location", location)
            putExtra("extra_marsha_code", propertyCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(this, 0, receiverIntent, getPendingIntentFlag())
        val chooser = Intent.createChooser(actionIntent, chooserTitle, pendingIntent.intentSender)
        // EXTRA_INITIAL_INTENTS will show double choosers on Huawei device.
        if (("HUAWEI".equals(Build.BRAND, true) || "HUAWEI".equals(Build.MANUFACTURER, true)).not()) {
            val extraIntents = createChooserIntents(
                packageManager,
                actionIntent,
                subject,
                text.orEmpty()
            ).toTypedArray()
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extraIntents)
        }
        startActivity(chooser)
    } catch (ex: ActivityNotFoundException) {
        TLogger.e("Context", ex.message)
    }
}

/**
 * Function call to return the device Height in Int or 0 if it cannot be resolved.
 */
fun Context.getDeviceHeight(): Int {
    val windowManager: WindowManager? = getSystemService()
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        windowManager?.currentWindowMetrics?.bounds?.height() ?: 0
    } else {
        windowManager?.defaultDisplay?.height ?: 0
    }
}

/**
 * Function call to return the device Height in Int or 0 if it cannot be resolved.
 */
fun Context.getDeviceWidth(): Int {
    val windowManager: WindowManager? = getSystemService()
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        windowManager?.currentWindowMetrics?.bounds?.width() ?: 0
    } else {
        windowManager?.defaultDisplay?.width ?: 0
    }
}

/**
 * Extension function for launching a simple dialog with options for title, body, positive, and negative buttons
 *
 * @param title - optional title
 * @param body - optional body, but may look odd without this
 * @param positive - required text for single positive button
 * @param negative - optional negative text, required if you want two buttons
 * @param cancelable - can the user close this without selecting a button? true/false defaults to true
 * @param dialogCallback - callback hit when the user presses a button or closes the dialog
 */
fun Context.simpleDialog(
        title: String? = "",
        body: String?,
        positive: String,
        negative: String? = null,
        cancelable: Boolean = true,
        maxHeight: Boolean = false,
        dialogCallback: DialogCallback? = null
) {
    MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(body)
            .setCancelable(cancelable)
            .setPositiveButton(positive) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Positive)
            }
            .setNegativeButton(negative) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Negative)
            }
            .setOnCancelListener {
                dialogCallback?.invoke(DialogSelection.Cancel)
            }
            .show()
            .expandSize(maxHeight)
}

/**
 * Extension function for launching a simple dialog with options for title, body, positive, and negative buttons
 *
 * @param title - optional string resource title
 * @param body - optional string resource body, but may look odd without this
 * @param positive - required string resource text for single positive button
 * @param negative - optional string resource negative text, required if you want two buttons
 * @param cancelable - can the user close this without selecting a button? true/false defaults to true
 * @param dialogCallback - callback hit when the user presses a button or closes the dialog
 */
fun Context.simpleDialog(
        @StringRes title: Int?,
        @StringRes body: Int?,
        @StringRes positive: Int,
        @StringRes negative: Int? = null,
        cancelable: Boolean = true,
        maxHeight: Boolean = false,
        dialogCallback: DialogCallback? = null
) {
    MaterialAlertDialogBuilder(this).apply {
        title?.let {
            setTitle(title)
        }

        body?.let {
            setMessage(body)
        }

        setCancelable(cancelable)

        setPositiveButton(positive) { _, _ ->
            dialogCallback?.invoke(DialogSelection.Positive)
        }

        negative?.let {
            setNegativeButton(negative) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Negative)
            }
        }

        setOnCancelListener {
            dialogCallback?.invoke(DialogSelection.Cancel)
        }
    }.show().expandSize(maxHeight)
}

/**
 * Extension function for launching a dialog with a custom view and options for title, positive, and negative buttons
 *
 * @param title - optional title
 * @param view - the view to show as the body
 * @param positive - required text for single positive button
 * @param negative - optional negative text, required if you want two buttons
 * @param cancelable - can the user close this without selecting a button? true/false defaults to true
 * @param dialogCallback - callback hit when the user presses a button or closes the dialog
 */
fun Context.customViewDialog(
        title: String? = "",
        view: View?,
        positive: String,
        negative: String? = null,
        cancelable: Boolean = true,
        maxHeight: Boolean = false,
        dialogCallback: DialogCallback? = null
) {
    MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(view)
            .setCancelable(cancelable)
            .setPositiveButton(positive) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Positive)
            }
            .setNegativeButton(negative) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Negative)
            }
            .setOnCancelListener {
                dialogCallback?.invoke(DialogSelection.Cancel)
            }
            .show()
            .expandSize(maxHeight)
}

/**
 * Extension function for launching a single choice (radio button) dialog with options for
 * title, body, positive, and negative buttons
 *
 * @param title - optional title
 * @param singleChoiceList - required list of choices to select from
 * @param defaultChoice - what should be the item defaulted to selected, defaults to 0
 * @param positive - required text for single positive button
 * @param negative - optional negative text, required if you want two buttons
 * @param cancelable - can the user close this without selecting a button? true/false defaults to true
 * @param dialogCallback - callback hit when the user presses a button or closes the dialog, passes in user selection too
 */
fun Context.singleChoiceDialog(
        title: String?,
        positive: String,
        singleChoiceList: Array<String>,
        defaultChoice: Int = 0,
        negative: String? = null,
        cancelable: Boolean = true,
        maxHeight: Boolean = false,
        dialogCallback: SingleChoiceDialogCallback? = null
) {
    var checkedItem = defaultChoice
    MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setCancelable(cancelable)
            .setSingleChoiceItems(singleChoiceList, checkedItem) { _, which ->
                checkedItem = which
            }
            .setOnCancelListener {
                dialogCallback?.invoke(DialogSelection.Cancel, checkedItem)
            }
            .setPositiveButton(positive) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Positive, checkedItem)
            }
            .setNegativeButton(negative) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Negative, checkedItem)
            }
            .show()
            .expandSize(maxHeight)

}

/**
 * Extension function for launching a single choice (radio button) dialog with options for
 * title, body, positive, and negative buttons
 *
 * @param title - optional title string resource
 * @param singleChoiceList - required list of choices to select from
 * @param defaultChoice - what should be the item defaulted to selected, defaults to 0
 * @param positive - required string resource text for single positive button
 * @param negative - optional string resource negative text, required if you want two buttons
 * @param cancelable - can the user close this without selecting a button? true/false defaults to true
 * @param dialogCallback - callback hit when the user presses a button or closes the dialog, passes in user selection too
 */
fun Context.singleChoiceDialog(
        @StringRes title: Int?,
        @StringRes positive: Int,
        singleChoiceList: Array<String>,
        defaultChoice: Int = 0,
        @StringRes negative: Int? = null,
        cancelable: Boolean = true,
        maxHeight: Boolean = false,
        dialogCallback: SingleChoiceDialogCallback? = null
) {
    var checkedItem = defaultChoice
    MaterialAlertDialogBuilder(this).apply {
        title?.let {
            setTitle(title)
        }

        setCancelable(cancelable)

        setSingleChoiceItems(singleChoiceList, checkedItem) { _, which ->
            checkedItem = which
        }

        setOnCancelListener {
            dialogCallback?.invoke(DialogSelection.Cancel, checkedItem)
        }

        setPositiveButton(positive) { _, _ ->
            dialogCallback?.invoke(DialogSelection.Positive, checkedItem)
        }

        negative?.let {
            setNegativeButton(negative) { _, _ ->
                dialogCallback?.invoke(DialogSelection.Negative, checkedItem)
            }
        }
    }.show().expandSize(maxHeight)

}

fun Context.dropDownDialog(
        @StringRes title: Int?,
        dropDownList: Array<String>,
        style: Int,
        maxHeight: Boolean = false,
        dialogCallback: SingleChoiceDialogCallback? = null
) {
    MaterialAlertDialogBuilder(this, style).apply {
        title?.let {
            setTitle(title)
        }
        setCancelable(true)

        setItems(dropDownList) { _, which ->
            dialogCallback?.invoke(DialogSelection.Positive, which)
        }

    }.show().expandSize(maxHeight)
}

/**
 * Extension Function to determine if dark mode is enabled or not.
 */
fun Context.isDarkModeEnabled(): Boolean {
    return when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
        Configuration.UI_MODE_NIGHT_YES -> true
        Configuration.UI_MODE_NIGHT_NO -> false
        Configuration.UI_MODE_NIGHT_UNDEFINED -> false
        else -> false
    }
}

private fun getPendingIntentFlag() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    PendingIntent.FLAG_MUTABLE
} else {
    PendingIntent.FLAG_UPDATE_CURRENT
}

private fun AlertDialog.expandSize(maxHeight: Boolean) {
    val height = if (maxHeight) {
        WindowManager.LayoutParams.MATCH_PARENT
    } else {
        WindowManager.LayoutParams.WRAP_CONTENT
    }

    window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, height)
}

/**
 * fun creates LabeledIntent objects and set with putExtra to the list of choices in chooser.
 */
private fun createChooserIntents(
    pm: PackageManager,
    intent: Intent,
    headerText: String?,
    body: String
): ArrayList<LabeledIntent> {
    val resInfo = pm.queryIntentActivities(intent, 0)
    val intentList = ArrayList<LabeledIntent>()

    resInfo.forEachIndexed { _, ri ->
        // Extract the label, append it, and repackage it in a LabeledIntent
        val packageName = ri.activityInfo.packageName
        val labelOriginIntent = Intent()
        labelOriginIntent.component = ComponentName(packageName, ri.activityInfo.name)
        labelOriginIntent.action = Intent.ACTION_SEND
        labelOriginIntent.type = TEXT_TYPE
        if (packageName.contains(TWITTER_PACKAGE_NAME) || packageName.contains(WHATSAPP_PACKAGE_NAME) || packageName.contains(MESSAGING_PACKAGE_NAME) || packageName.contains(SMS_PACKAGE_NAME)) {
            labelOriginIntent.putExtra(Intent.EXTRA_TEXT, headerText + body)
        } else if (packageName.contains(GMAIL_PACKAGE_NAME)) {
            labelOriginIntent.putExtra(Intent.EXTRA_TEXT, body)
            labelOriginIntent.putExtra(Intent.EXTRA_SUBJECT, headerText)
        }
        intentList.add(LabeledIntent(labelOriginIntent, packageName, ri.loadLabel(pm), ri.icon))
    }
    return intentList
}

/**
 * Functional Callback for Simple Dialog. Passes the button pressed.
 */
typealias DialogCallback = (DialogSelection) -> Unit

/**
 * Functional Callback for SingleChoiceDialog. Passes the button pressed as well as the position selected.
 */
typealias SingleChoiceDialogCallback = (DialogSelection, Int) -> Unit

sealed class DialogSelection {
    /**
     * user pressed the positive button
     */
    object Positive : DialogSelection()

    /**
     * user pressed the negative button
     */
    object Negative : DialogSelection()

    /**
     * user cancelled the dialog.
     */
    object Cancel : DialogSelection()
}
