package com.marriott.mrt.features.in_stay.in_stay;

import android.util.Base64;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * Created by pgiri437 on 15/06/17.
 */

public class InStayUtils {
    private static final String TAG = InStayUtils.class.getSimpleName();
    private static final String[] AMENITIES_INTERNET_SERVICES_HAC_ATTRIBUTES = {"HAC.223",
            "HAC.178", "HAC.259"};

    public static String encodeServiceId(String confirmationId) {
        if (StringUtils.isEmpty(confirmationId)) {
            return StringConstants.EMPTY_STRING;
        }
        String serviceId = confirmationId + "_item";

        try {
            return new String(Base64.encode(serviceId.getBytes(), Base64.NO_WRAP), "UTF-8");
        } catch (Exception e) {
            TLogger.e(TAG, e.getMessage(), e);
            return StringConstants.EMPTY_STRING;
        }

    }

    public static boolean isInternetServiceAttribute(String attributeCode) {
        return Arrays.asList(AMENITIES_INTERNET_SERVICES_HAC_ATTRIBUTES).contains(attributeCode);
    }
}
