package com.marriott.mrt.core.config;

import com.bazaarvoice.bvandroidsdk.BazaarEnvironment;

/**
 * Please use classes inside com.marriott.mrt.v10.core.config
 */
@Deprecated
public class AppConstants {

    public static final String USA = "en_US";
    // Caching
    public static final long CACHE_EXPIRATION_NONE = -1L; // use any cache
    public static final long CACHE_EXPIRATION_NOW = 0L; // millis (0 seconds)
    public static final String CACHE_FILENAME = "app_cached_data";
    // BazaarVoice
    public static final BazaarEnvironment BAZAAR_ENVIRONMENT_REGISTERING_DEV = BazaarEnvironment.STAGING;
    public static final BazaarEnvironment BAZAAR_ENVIRONMENT_REGISTERING_PROD = BazaarEnvironment.PRODUCTION;
    //Fingerprint related constants
    public static final String EMPTY_STRING = "";
    //Upcoming reservation property display count

    //RETROFIT TIMEOUT
    public static final long RETROFIT_READ_TIMEOUT_IN_MILLISEC_TST = 30000;
    public static final long RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC_TST = 30000;
    public static final long RETROFIT_READ_TIMEOUT_IN_MILLISEC_PROD = 30000;
    public static final long RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC_PROD = 30000;

    //Mobile Dining IRIS URLS
    public static final String MOBILE_DINING_IRIS_BASE_URL_DEV = "https://marriott-fb.sandbox.iris.net";
    public static final String MOBILE_DINING_IRIS_BASE_URL_PROD = "https://marriott-fb.iris.net";

    // Marriott Base Url
    protected static final String MARRIOTT_BASE_URL = "https://www.marriott.com";

    // Marriott Base Url for China
    protected static final String MARRIOTT_BASE_URL_CN = "https://www.marriott.com.cn/";

    // Broadcasting
    public static class BroadcastConstants {
        private static final String PREFIX = "com.marriott.mrt.";

        public static class Actions {
            public static final String AUTHENTICATION_REQUIRED = PREFIX + "AUTHENTICATION_REQUIRED";
            public static final String FRAGMENT_ON_HIDDEN_CHANGED = PREFIX + "FRAGMENT_ON_HIDDEN_CHANGED";
        }
    }
}
