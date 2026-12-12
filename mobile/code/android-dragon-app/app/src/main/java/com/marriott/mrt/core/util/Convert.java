package com.marriott.mrt.core.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Static utility class for doing conversions.
 */
public class Convert {

    public static final int ERROR_VALUE = -1;

    /**
     * Scales a given value down by the specified number of decimal places. Example: 35999 and 2
     * returns 359.99.
     *
     * @param originalValue
     *         The value to scale down.
     * @param places
     *         The number of decimal place to scale by.
     *
     * @return The given value scaled by the number of decimal places.
     */
    public static String scaleValueByDecimalPlaces(Double originalValue, Integer places) {
        if (originalValue != null && places != null) {
            double factor = Math.pow(10, places);
            double result = originalValue / factor;
            // If the price ends in .00, we need to remove the zeroes
            if (result % 1 == 0) {
                return String.valueOf((int) result);
            }
            return String.valueOf(result);
        }
        else {
            return String.valueOf(originalValue);
        }
    }

    /**
     * Scales a given value down by the specified number of decimal places. Example: 35999 and 2
     * returns 359.99.
     *
     * @param originalValue
     *         The value to scale down.
     * @param places
     *         The number of decimal place to scale by.
     *
     * @return The given value scaled by the number of decimal places.
     */
    public static String scaleValueByDecimalPlacesWithoutZeroStripping(Double originalValue, Integer places) {
        if (originalValue != null && places != null) {
            double factor = Math.pow(10, places);
            double result = originalValue / factor;

            // Apply locale formatting
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());

            // Ensure we always show two, and only two, places after decimal point.
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);

            return nf.format(result);
        }
        else {
            return StringConstants.EMPTY_STRING;
        }
    }


    /**
     * Scales a given value down by the specified number of decimal places. Example: 35999 and 2
     * returns 359.99.
     *
     * @param originalValue
     *         The value to scale down.
     * @param places
     *         The number of decimal place to scale by.
     *
     * @return The given value scaled by the number of decimal places. Returns -1 if anything is
     * null. Therefore we need to check to see if it's equal to -1.
     */
    public static double formatToDecimalPlaces(Double originalValue, Integer places) {
        if (originalValue == null || places == null) {
            return ERROR_VALUE;
        }
        double factor = Math.pow(10, places);
        double result = originalValue / factor;
        return result;
    }
}
