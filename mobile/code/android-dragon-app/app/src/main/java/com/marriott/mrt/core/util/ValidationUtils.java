package com.marriott.mrt.core.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * Created by jmcbride on 2/14/17.
 */

public class ValidationUtils {

    public static boolean isEmailValidFormat(String emailString) {
        // If the emailString is null or empty, assume it isn't valid
        if (StringUtils.isEmpty(emailString)) {
            return false;
        }
        return Pattern.compile(StringConstants.REGEX_EMAIL_ADDRESS, Pattern.CASE_INSENSITIVE).matcher(emailString).matches();
    }
}
