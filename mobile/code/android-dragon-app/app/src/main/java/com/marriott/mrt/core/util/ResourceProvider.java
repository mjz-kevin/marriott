package com.marriott.mrt.core.util;

import android.content.Context;

import com.marriott.mrt.MainApplication;

import java.lang.ref.WeakReference;

import androidx.annotation.ArrayRes;
import androidx.annotation.ColorRes;
import androidx.annotation.DimenRes;
import androidx.annotation.IntegerRes;
import androidx.annotation.PluralsRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

/**
 * Utility class that allows Presenters to indirectly access resources. This class can be easily
 * mocked for testing in Presenters.
 *
 * @deprecated - This was a hack to access resources from within Presenters without context. The new
 * architecture no longer needs this solution. Resources should be accessed through Activity/View
 * Context or passed around by resource ID.
 */
@Deprecated
public class ResourceProvider {

    private static WeakReference<Context> sContext;

    /**
     * Provide the Activity context. Providing the Activity context (instead of just the Application
     * context) ensures that our resources respond to configuration changes such as locale changes.
     * Should be called in onCreate() for the Activity..
     *
     * @param context
     */
    public static void setContext(Context context) {
        if (context != null) {
            sContext = new WeakReference<>(context);
        }
    }

    /**
     * Clear the Activity context. This ensures the Activity context is not leaked. Should be called
     * in onDestroy() for the Activity.
     */
    public static void clearContext() {
        if (sContext != null) {
            if (sContext.get() != null) {
                sContext.clear();
            }
            sContext = null;
        }
    }

    /**
     * Get a Context to access resources. If available, the most recent Activity context will be
     * provided, otherwise this will fall back to the Application context.
     *
     * @return Activity or Application context
     */
    private static Context getContext() {
        if (sContext != null && sContext.get() != null) {
            return sContext.get();
        }
        return MainApplication.getInstance();
    }

    public static String getString(@StringRes int resId) {
        return getContext().getString(resId);
    }

    public static String getString(@StringRes int resId, Object... formatArgs) {
        return getContext().getString(resId, formatArgs);
    }

    public static String[] getStringArray(@ArrayRes int resId) {
        return getContext().getResources().getStringArray(resId);
    }

    public static int getInteger(@IntegerRes int resId) {
        return getContext().getResources().getInteger(resId);
    }

    public static int[] getIntArray(@ArrayRes int resId) {
        return getContext().getResources().getIntArray(resId);
    }

    public static String getQuantityString(@PluralsRes int resId, int quantity) {
        return getContext().getResources().getQuantityString(resId, quantity);
    }

    public static String getQuantityString(@PluralsRes int resId, int quantity, Object... formatArgs) {
        return getContext().getResources().getQuantityString(resId, quantity, formatArgs);
    }

    public static int getColor(@ColorRes int resId) {
        return ContextCompat.getColor(getContext(), resId);
    }

    public static int getDimensionPixelSize(@DimenRes int resId) {
        return getContext().getResources().getDimensionPixelSize(resId);
    }

    public static int getDimensionPixelOffset(int resId) {
        return MainApplication.getInstance().getResources().getDimensionPixelOffset(resId);
    }
}
