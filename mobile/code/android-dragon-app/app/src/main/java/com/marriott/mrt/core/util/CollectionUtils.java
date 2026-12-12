package com.marriott.mrt.core.util;

import android.os.Bundle;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility methods for managing collections.
 *
 * @author Andrew mykich
 * @deprecated as of 10.0. Keeping for now to maintain larger dependency to remove.
 */
@Deprecated
public class CollectionUtils {
    private static final String TAG = CollectionUtils.class.getSimpleName();

    /**
     * Utility method for converting a Map containing String values to a Bundle. This is a more
     * efficient way of passing a Map through Intents or implementing Parcelable.
     * <p>
     * Use mapFromBundleString(Bundle) method to convert back to a Map.
     *
     * @param map
     *         The Map to convert to a Bundle.
     *
     * @return The Bundle equivalent of the passed in Map.
     */
    public static Bundle mapToBundleString(Map<String, String> map) {
        Bundle output = new Bundle();
        if (map != null) {
            for (String key : map.keySet()) {
                output.putString(key, map.get(key));
            }
        }
        return output;
    }

    /**
     * Utility method for converting a Bundle back to a Map containing String values. This can be
     * used after a Map has been converted to a Bundle using mapToBundleString(Map).
     *
     * @param bundle
     *         The Bundle to convert back to a Map.
     *
     * @return The Map equivalent of the passed in Bundle.
     */
    public static Map<String, String> mapFromBundleString(Bundle bundle) {
        Map<String, String> output = new HashMap<>();
        if (bundle != null) {
            for (String key : bundle.keySet()) {
                output.put(key, bundle.getString(key));
            }
        }
        return output;
    }

    /**
     * Utility method for converting a Map containing Long values to a Bundle. This is a more
     * efficient way of passing a Map through Intents or implementing Parcelable.
     * <p>
     * Use mapFromBundleLong(Bundle) method to convert back to a Map.
     *
     * @param map
     *         The Map to convert to a Bundle.
     *
     * @return The Bundle equivalent of the passed in Map.
     */
    public static Bundle mapToBundleLong(Map<String, Long> map) {
        Bundle output = new Bundle();
        if (map != null) {
            for (String key : map.keySet()) {
                output.putLong(key, map.get(key));
            }
        }
        return output;
    }

    /**
     * Utility method for converting a Bundle back to a Map containing Long values. This can be
     * used after a Map has been converted to a Bundle using mapToBundleLong(Map).
     *
     * @param bundle
     *         The Bundle to convert back to a Map.
     *
     * @return The Map equivalent of the passed in Bundle.
     */
    public static Map<String, Long> mapFromBundleLong(Bundle bundle) {
        Map<String, Long> output = new HashMap<>();
        if (bundle != null) {
            for (String key : bundle.keySet()) {
                output.put(key, bundle.getLong(key));
            }
        }
        return output;
    }
}
