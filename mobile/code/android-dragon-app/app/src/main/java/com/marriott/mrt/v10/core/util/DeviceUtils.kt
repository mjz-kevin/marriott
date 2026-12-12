package com.marriott.mrt.v10.core.util

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.View
import android.view.WindowManager
import android.view.WindowMetrics
import android.view.inputmethod.InputMethodManager
import androidx.annotation.DimenRes
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.MainApplication.Companion.instance
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.util.ImageConstants
import com.marriott.mrt.core.util.MobileKeyPermissionUtils
import com.marriott.mrt.v10.core.location.MapConfig
import com.marriott.mrt.v10.core.location.MapUtils
import com.marriott.mrt.v10.core.map.MapUtilsImpl.getMapIntent
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ApplicationStatePrefs
import com.marriott.mrt.v10.core.persistence.models.common.DisplaySize
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions.getSimplePackageName
import java.util.Locale
import java.util.UUID

/**
 * Utility for device/system-level helper functions.
 */
object DeviceUtils {

    /**
     * Introduced to abstract away Build Config calls. This lets us mock these in our unit tests
     * where as BuildConfig itself cannot be mocked.
     */
    object BonvoyBuildConfig {
        fun isProd(): Boolean = BuildConfig.IS_PROD

        fun isDebug(): Boolean = BuildConfig.DEBUG

        fun versionName(): String = BuildConfig.VERSION_NAME

        fun versionCode(): Int = BuildConfig.VERSION_CODE

        fun applicationId(): String = BuildConfig.APPLICATION_ID

        fun isGoldBuild(): Boolean = BuildConfig.IS_GOLD_BUILD && isProd() && !BuildConfig.DEBUG
    }

    /**
     * Added to assist with mocking Build information
     */
    object BuildInfo {
        fun sdkVersion(): Int = Build.VERSION.SDK_INT

        fun releaseVersion(): String = Build.VERSION.RELEASE

        fun manufacturer(): String = Build.MANUFACTURER

        fun model(): String = Build.MODEL
    }

    /**
     * Utilities to check for device version information. This allows us to determine what version
     * checks are used in the app so they can be removed/maintained in the future.
     */
    object Versions {

        fun isROrAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

        fun isSOrAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        fun isTiramisuOrAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        /**
         * Get the version name from the "versionName" value set in the Gradle build script with
         * the version code from "versionCode" (ex. 10.0.0(123))
         */
        fun getVersionNameWithCode(): String =
                if (BuildConfig.IS_PROD) {
                    "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})"
                } else {
                    BuildConfig.VERSION_NAME
                }

        /**
         * Get a readable version name from the "versionName" value set in the Gradle build script
         * (ex. 10.0.0).
         *
         * This removes indicators for lower environment and debug builds. For example, a build
         * with the name "10.0.0-{buildNumber}-{Environment}-Debug" will just return "10.0.0" from
         * this method.
         */
        fun getSimpleVersionName(): String = BuildConfig.VERSION_NAME.split("-")[0]

        /**
         * Get a package name from the "applicationId" value set in the Gradle build script
         * (ex. com.marriott.mrt).
         *
         * This removes indicators for lower environment builds. For example, a TST1 build has the
         * package/application ID "com.marriott.mrt_tst1". This method will return
         * "com.marriott.mrt".
         *
         * This method should NOT be used when we need to differentiate between different
         * environments. For example, when providing the package/application ID to Adobe, Firebase,
         * etc.
         */
        fun getSimplePackageName(): String = BuildConfig.APPLICATION_ID.split("_")[0]

        /**
         * Compare two simple version Strings (ex: 1.0.0 and 1.1.0)
         *
         * @return -1 if new version is greater, 0 if the same, 1 if old version is greater
         */
        fun compareVersions(curVersion: String?, newVersion: String?): Int {
            // normalize versions to protect against empty Strings
            val curVersionNormalized = if (curVersion.isNullOrEmpty()) null else curVersion
            val newVersionNormalized = if (newVersion.isNullOrEmpty()) null else newVersion

            val curVersionParts = curVersionNormalized?.split(".") ?: emptyList()
            val newVersionParts = newVersionNormalized?.split(".") ?: emptyList()

            // find index of first non-equal number or length of shortest version string
            var i = 0
            while (i < curVersionParts.size &&
                i < newVersionParts.size &&
                curVersionParts[i] == newVersionParts[i]
            ) {
                i++
            }

            return if (i < curVersionParts.size && i < newVersionParts.size) {
                // compare first non-equal number
                val diff = Integer.valueOf(curVersionParts[i])
                        .compareTo(Integer.valueOf(newVersionParts[i]))
                Integer.signum(diff)
            } else {
                // the versions are equal or one is shorter than the other (ex. 1.0 and 1.0.1)
                Integer.signum(curVersionParts.size - newVersionParts.size)
            }
        }

        /**
         * Check if the provided version is greater than the current app version.
         * For example, 10.0.0 is greater than 9.0.1.
         *
         * @param currVersion the current version to compare against
         * @param newVersion the version to check if it's newer
         * @return true if [newVersion] is greater than the [currVersion]
         */
        fun isNewerVersion(
                newVersion: String?,
                currVersion: String? = getSimpleVersionName()
        ): Boolean = compareVersions(currVersion, newVersion) == -1

        /**
         * Check if the provided version is greater than or equal to the current app version.
         * For example, 10.0.0 is greater than 9.0.1.
         *
         * @param currVersion the current version to compare against
         * @param newVersion the version to check if it's newer
         * @return true if [newVersion] is greater than or equal to the [currVersion]
         */
        fun isNewerOrSameVersion(
                newVersion: String?,
                currVersion: String? = getSimpleVersionName()
        ): Boolean = compareVersions(currVersion, newVersion).let { it == -1 || it == 0 }
    }

    object Intents {
        /**
         * Create an [Intent.ACTION_VIEW] Intent that can be used to open app links. This can
         * include web URLs (ex. http://...) as well as deep links for other apps
         * (ex. market://...).
         */
        fun openLink(link: String): Intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(link)
        }

        /**
         * Create an [Intent.ACTION_VIEW] intent that can be used to open external web links.
         * This function enforces that the url is prefixed with [ImageConstants.Hosts.SCHEMA_HTTPS].
         */
        fun openHttpsWebLink(link: String): Intent = Intent(Intent.ACTION_VIEW).apply {
            val urlPrefix = ImageConstants.Hosts.SCHEMA_HTTPS
            val linkWithPrefix = link.takeIf { it.startsWith(urlPrefix) } ?: "${urlPrefix}$link"
            data = Uri.parse(linkWithPrefix)
        }

        /**
         * Open a map intent dependent on the build. if china will attempt to open a Baidu map intent
         * otherwise will open a generic map intent.
         *
         * @return Intent
         */
        fun openMaps(
                lat: Double,
                long: Double,
                name: String,
                address: String,
                countryCode: String
        ): Intent? = MapUtils {
            getMapIntent(it)
        }.getMapIntent(
                MapConfig(
                        lat = lat,
                        long = long,
                        name = name,
                        address = address,
                        countryCode = countryCode,
                        context = MainApplication.getInstance().applicationContext,
                        geoFormat = R.string.GEO_INTENT_FORMAT,
                        simplePackageName = getSimplePackageName()
                )
        )

        /**
         * Creates an intent to launch the phone dialer with the provided phone number.
         * If no dialer app is found on the device, the optional `onError` lambda is executed.
         *
         * @param context The [Context] used to check if an activity can handle the intent.
         * @param phoneNumber The phone number to dial.
         * @param onError An optional lambda function that is invoked if no dialer app is found.
         * If `onError` is `null`, no action will be taken if the dialer app is unavailable.
         * @return An [Intent] to launch the phone dialer, or `null` if no dialer app is found.
         */
        fun openDialer(
                context: Context?,
                phoneNumber: String,
                onError: (() -> Unit)? = null
        ): Intent? {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }
            // Check if there is an app to handle the intent and return the intent if found
            return if (context?.packageManager?.let { dialIntent.resolveActivity(it) } != null) {
                dialIntent
            } else {
                onError?.invoke() // Call the lambda function if no app is found, if it is not null
                null
            }
        }

    }

    object Application {

        fun getDevicePixel(): Int =
                MainApplication.getInstance().applicationContext.resources.displayMetrics.densityDpi

        /**
         * Returns a device/system user agent value. Example:
         * Dalvik/2.1.0 (Linux; U; Android 14; Pixel 6a Build/AP21.240305.005)
         *
         * This method provides the System/Device user agent value. This is different from our
         * InterceptorUtil's getAppUserAgent() method that provides a custom user agent for all
         * DSAP calls.
         */
        fun getDeviceUserAgent(): String? = System.getProperty("http.agent")

        /**
         * Get the device ID provided by the Android OS. This ID is unique per device and will
         * be consistent across user sessions and installations.
         */
        @SuppressLint("HardwareIds")
        fun getDeviceId(): String = if (!MainApplication.instance.isStartUpConsentRequired()) {
            Settings.Secure.getString(
                    MainApplication.getInstance().applicationContext.contentResolver,
                    Settings.Secure.ANDROID_ID
            )
        } else {
            /*
            Fallback that should never happen. The consent dialog should block any of these from
            firing, but adding just as a precaution.
             */
            getGeneratedDeviceId()
        }

        /**
         * Get the guest service device ID provided by the push notification service (FCM or TPNS).
         */
        suspend fun getGuestServiceDeviceId(): String = MainApplication.getInstance()
                .providePushNotificationProvider().getGuestServiceDeviceId()

        /**
         * Get a generated device ID. This is a UUID that is persisted after it's first accessed.
         * This will be reset if the user clears app storage or uninstalls the app. While a repeat
         * is unlikely, there is no guarantee this ID will be unique for all devices.
         */
        fun getGeneratedDeviceId(): String {
            val applicationStatePrefs = MainApplication.getInstance().getSharedPreferences(
                    ApplicationStatePrefs.NAME,
                    Context.MODE_PRIVATE
            )
            var generatedDeviceId = applicationStatePrefs.getString(
                    ApplicationStatePrefs.Keys.GENERATED_DEVICE_ID,
                    null
            )
            if (generatedDeviceId.isNullOrEmpty()) {
                generatedDeviceId = getUniqueIdentifier()
                applicationStatePrefs.edit().putString(
                        ApplicationStatePrefs.Keys.GENERATED_DEVICE_ID,
                        generatedDeviceId
                ).apply()
            }

            return generatedDeviceId
        }

        fun currentSystemTimeInMillis() = System.currentTimeMillis()
    }

    /**
     * Generates UUID (Universally Unique Identifier)
     */
    fun getUniqueIdentifier() = UUID.randomUUID().toString()

    /**
     * Checks whether the device is connected to the internet
     * @param context
     */
    fun isDeviceConnected(context: Context?): Boolean {
        var isConnected = true
        if (context != null) {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            isConnected = activeNetwork != null
        }
        return isConnected
    }

    /**
     * Converts dp to px value.
     *
     * @param context the application context.
     */
    fun Int.px(
            context: Context = MainApplication.getInstance()
    ) = (this * context.resources.displayMetrics.density).toInt()

    /**
     * Get pixel height of device's display
     *
     * @param context the context
     * @param percentResId the dimen res for the percent value of the display width
     */
    fun pxHeightForDevice(context: Context, @DimenRes percentResId: Int? = null): Int {
        val displayMetrics = context.resources.displayMetrics
        return percentResId?.let {
            val percentageValue = getPercentageValue(context, percentResId)
            (displayMetrics.heightPixels * percentageValue).toInt()
        } ?: displayMetrics.heightPixels
    }

    /**
     * Get pixel width of device's display
     *
     * @param context the context
     * @param percentResId the dimen res for the percent value of the display width
     */
    fun pxWidthForDevice(context: Context, @DimenRes percentResId: Int? = null): Int {
        val displayMetrics = context.resources.displayMetrics
        return percentResId?.let {
            val percentageValue = getPercentageValue(context, percentResId)
            (displayMetrics.widthPixels * percentageValue).toInt()
        } ?: displayMetrics.widthPixels
    }

    /**
     * Gets the real display size in pixels, considering system bars and window decorations.
     *
     * This function retrieves the actual physical dimensions of the display, including the
     * status bar, navigation bar, and any other system UI elements that might be present.
     *
     * It handles different Android API levels to ensure compatibility:
     * - API level 30 (R) and above: Uses `WindowManager.currentWindowMetrics` to get the display size.
     * - API levels below 30: Uses the deprecated `WindowManager` and `Display.getMetrics()` methods.
     *
     * @return A `Pair` representing the width and height of the display in pixels.
     *         The first element of the pair is the width, and the second element is the height.
     */
    fun getRealDisplaySizeInPixel(): DisplaySize {
        val context = MainApplication.getInstance().applicationContext
        val displayMetrics = DisplayMetrics()
        return when {
            Versions.isROrAbove() -> { // API level 30 (R) and above
                val windowManager = context.getSystemService(WindowManager::class.java)
                val windowMetrics: WindowMetrics = windowManager.currentWindowMetrics
                DisplaySize(windowMetrics.bounds.width(), windowMetrics.bounds.height())
            }

            else -> { // API levels below 30
                val windowManager = context.getSystemService(WindowManager::class.java)
                val display = windowManager.defaultDisplay
                display.getMetrics(displayMetrics)
                DisplaySize(displayMetrics.widthPixels, displayMetrics.heightPixels)
            }
        }
    }

    val mobileKeyPermissions: Array<String>
        get() = MobileKeyPermissionUtils.mobileKeyPermissions

    /**
     * Determines if device has permissions to the list of permissions provided.
     *
     * Returns true if all permissions in list are granted, else false
     */
    fun hasPermissions(permissions: Array<String>): Boolean =
        MobileKeyPermissionUtils.hasPermissions(
            context = MainApplication.getInstance().applicationContext,
            permissions = permissions,
        )

    /**
     * Determines if the device has bluetooth capability
     *
     * @returns true if device has bluetooth
     */
    fun hasBluetooth(): Boolean =
            MainApplication.getInstance().applicationContext.packageManager.hasSystemFeature(
                    PackageManager.FEATURE_BLUETOOTH
            ) ||
                    MainApplication.getInstance().applicationContext.packageManager.hasSystemFeature(
                            PackageManager.FEATURE_BLUETOOTH_LE
                    )

    /**
     * Determines if the device has bluetooth turned on.
     *
     * @returns true bluetooth is on
     */
    fun isBluetoothEnabled(): Boolean =
            (
                    MainApplication.getInstance().applicationContext.getSystemService(
                            Context.BLUETOOTH_SERVICE
                    ) as? BluetoothManager
                    )?.adapter?.isEnabled.getOrFalse()

    /**
     * Determines if the device is secure.
     *
     * @returns true if a PIN, pattern or password was set.
     */
    fun isDeviceSecure(): Boolean =
            (
                    MainApplication.getInstance().applicationContext.getSystemService(
                            Context.KEYGUARD_SERVICE
                    ) as? KeyguardManager
                    )?.isDeviceSecure.getOrFalse()

    fun showSoftKeyboard(view: View, context: Context?) {
        val inputMethodManager =
                context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

    /**
     * Utility extension to quickly convert an int representing a DP value to a pixel value
     */
    fun Int.dp(): Int =
            TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    this.toFloat(),
                    MainApplication.getInstance().resources.displayMetrics
            ).toInt()

    /**
     * Method checks if the widget shows by languages.
     *
     * @return
     * <code>false</code> if current system language is in German, Spain, French.
     * otherwise <code>true</code>.
     */
    fun isShowByLanguage(): Boolean {
        val language = getCurrentLocale(instance)?.language
        val isGerman = Locale.GERMAN.language.equals(language, true) ||
                Locale.GERMANY.language.equals(language, true)
        val isSpanish = "es".equals(language, true)
        val isFrench = Locale.FRENCH.language.equals(language, true) ||
                Locale.FRANCE.language.equals(language, true)
        return !(isGerman || isSpanish || isFrench)
    }

    /**
     * Method checks if current locale is Korean.
     *
     * @return <code>true</code> if current locale is Korean otherwise <code>false</code>.
     */
    fun isKoreanLocal(): Boolean {
        val language = getCurrentLocale(instance)?.language
        return Locale.KOREA.language.equals(language, true) ||
                Locale.KOREAN.language.equals(language, true)
    }

    /**
     * Method checks if current locale is Japanese.
     *
     * @return <code>true</code> if current locale is Japanese otherwise <code>false</code>.
     */
    fun isJapaneseLocal(): Boolean {
        val language = getCurrentLocale(instance)?.language
        return Locale.JAPAN.language.equals(language, true) ||
                Locale.JAPANESE.language.equals(language, true)
    }

    /**
     * Method checks if current locale is Chinese.
     *
     * @return <code>true</code> if current locale is Chinese otherwise <code>false</code>.
     */
    fun isChineseLocal(): Boolean {
        val language = getCurrentLocale(instance)?.language
        return Locale.CHINA.language.equals(language, true) ||
                Locale.CHINESE.language.equals(language, true) ||
                Locale.SIMPLIFIED_CHINESE.language.equals(language, true) ||
                Locale.TRADITIONAL_CHINESE.language.equals(language, true)
    }

    fun getCurrentLocale(mContext: Context?): Locale? {
        if (mContext == null) {
            return Locale.getDefault()
        }
        return mContext.resources.configuration.locales[0]
    }

    /**
     * Get the percentage value based on an integer dimension res id.
     */
    private fun getPercentageValue(context: Context, @DimenRes percentResId: Int): Float {
        val percentageValue = TypedValue()
        context.resources.getValue(percentResId, percentageValue, true)
        return (percentageValue.float / 100)
    }

    /**
     * Method checks if current device is Xiaomi.
     */
    fun isBrandXiaomi() =
            "Xiaomi".equals(Build.BRAND, true) || "Xiaomi".equals(Build.MANUFACTURER, true)

    /**
     * Method checks if current device is Xiaomi.
     */
    fun isBrandViVo() = "vivo".equals(Build.BRAND, true) || "vivo".equals(Build.MANUFACTURER, true)
}
