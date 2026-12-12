package com.marriott.mrt.core.util;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources.NotFoundException;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;

import androidx.annotation.RawRes;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.MainApplication;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Added to access all system resources using this class.
 * <p>
 * Created by pchau561 on 12/22/16.
 *
 * @deprecated as of 10.0. Migrate to DeviceUtils.kt or find similar implementation in new code.
 */
@Deprecated
public class DeviceUtils {
    private static final String TAG = DeviceUtils.class.getSimpleName();

    /**
     * @param context The context that will be used to access the raw resources.
     * @param resId   The resource ID of the file in the raw resources directory.
     * @return String representation of the file's contents.
     * @deprecated ResourceUtils.kt's readResourceFile() should be used instead.
     * <p>
     * Read a file from the raw resources directory. Get a String representation of the file's
     * contents.
     */
    @Deprecated
    public static String readResourceFile(Context context, @RawRes int resId) {
        if (context != null) {
            try {
                return readInputStream(context.getResources().openRawResource(resId));
            }
            catch (NotFoundException e) {
                TLogger.e(TAG, "Exception reading resource file. Not found.", e);
            }
        }
        return null;
    }

    /**
     * Reads an {@link InputStream} and returns a String representation.
     *
     * @param inputStream
     *         The input stream to read.
     *
     * @return String representation of the input stream.
     */
    private static String readInputStream(InputStream inputStream) {
        String fileString = null;
        try {
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            fileString = new String(buffer, "UTF-8");
        }
        catch (IOException e) {
            TLogger.e(TAG, "Exception reading asset file.", e);
        }
        finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                }
                catch (IOException e) {
                    TLogger.e(TAG, "Exception closing InputStream after reading asset file.", e);
                }
            }
        }

        return fileString;
    }

    /**
     * Used to convert an API response text that when displayed, displays a junk character. This was
     * seen when displaying a '-' that was coming as a junk character
     *
     * @param source
     *
     * @return
     */
    @SuppressWarnings("deprecation")
    public static Spanned fromHtml(String source) {
        if (StringUtils.isEmpty(source)) {
            return null;
        }
        return Html.fromHtml(source, Html.FROM_HTML_MODE_LEGACY);
    }

    public static TimeZone getGMTTimeZone() {
        return TimeZone.getTimeZone("GMT");
    }

    public static Locale getCurrentLocale(Context mContext) {
        if (mContext == null) {
            return Locale.getDefault();
        }
        return mContext.getResources().getConfiguration().getLocales().get(0);
    }

    public static String getDeviceLocale() {
        return Locale.getDefault().getLanguage();
    }

    public static String getDeviceId(Context context) {
        if (context == null) {
            return null;
        }
        return HeaderValues.getXDeviceIdAndroid(context);
    }

    public static String getAppVersion() {
        Context context = MainApplication.getInstance().getApplicationContext();
        PackageInfo pInfo = getPackageInfo(context);
        if (pInfo != null) {
            return pInfo.versionName;
        }

        return null;
    }

    public static PackageInfo getPackageInfo(Context context) {
        if (context != null) {
            try {
                return context.getPackageManager().getPackageInfo(
                        context.getPackageName(), 0);
            }
            catch (PackageManager.NameNotFoundException e) {
                TLogger.e(TAG, "NameNotFoundException getting PackageInfo.\n" + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Method checks if current locale is Chinese.
     *
     * @return <code>true</code> if current locale is Chinese otherwise <code>false</code>.
     */

    public static final boolean isChineseLocale() {
        Locale locale = getCurrentLocale(MainApplication.getInstance());
        return (StringUtils.equalsIgnoreCase(locale.getLanguage(), Locale.CHINA.getLanguage())
                || StringUtils.equalsIgnoreCase(locale.getLanguage(), Locale.CHINESE.getLanguage())
                || StringUtils.equalsIgnoreCase(locale.getLanguage(), Locale.SIMPLIFIED_CHINESE.getLanguage())
                || StringUtils.equalsIgnoreCase(locale.getLanguage(), Locale.TRADITIONAL_CHINESE.getLanguage()));
    }

    /**
     * Method check if application is production version regardless release or debug . It returns
     * <code>true</code> if app is a production flavor.
     *
     * @return
     */
    public static final boolean isProductionVersion() {
        return (BuildConfig.FLAVOR.toLowerCase().endsWith("prod")
                || BuildConfig.FLAVOR.toLowerCase().endsWith("prodzh"));
    }
}
