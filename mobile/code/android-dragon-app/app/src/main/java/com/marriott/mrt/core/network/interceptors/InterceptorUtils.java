package com.marriott.mrt.core.network.interceptors;

import static android.os.Build.MANUFACTURER;
import static android.os.Build.MODEL;
import static android.os.Build.VERSION;

import android.content.Context;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.MainApplication;
import com.marriott.mrt.core.config.AppConfig;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.core.util.LocaleToLanguageHeaderString;
import com.marriott.mrt.core.util.StringConstants;
import com.marriott.mrt.v10.core.locale.LocaleManager;
import com.marriott.mrt.v10.core.util.DeviceUtils;

import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

/**
 * Created by thug530 (Jack Hughes) on 7/7/16.
 */
public class InterceptorUtils {

    private static final String TAG = InterceptorUtils.class.getSimpleName();
    private static String USER_AGENT_WITHOUT_LOCALE = null;

    public static class HeaderKeys {
        public static final String ACCEPT = "Accept";
        public static final String ACCEPT_LANGUAGE = "Accept-Language";
        public static final String AUTHORIZATION = "Authorization";
        public static final String X_DEVICE_ID = "X-Device-Id";
        public static final String CONTENT_TYPE = "Content-Type";
        public static final String GQL_OPERATION_SIGNATURE = "graphql-operation-signature";
        public static final String GQL_OPERATION_NAME = "graphql-operation-name";
        public static final String GQL_FORCE_SAFELISTING = "graphql-force-safelisting";
        public static final String COOKIE = "Cookie";
        public static final String MESSAGE_ID = "MessageID";
        public static final String USER_AGENT = "User-Agent";
        public static final String TIMESTAMP = "timestamp";
        public static final String API_KEY = "apiKey";
        public static final String ACCESS_KEY = "accessKey";
        public static final String SIGNATURE = "signature";
        public static final String USER_TOKEN = "userToken";
        public static final String MI_ACCESS_TOKEN = "MiAccessToken";
        public static final String SWMI_MEMBER_ID = "swmiMemberId";
        public static final String ETAG = "ETag";
        public static final String IF_MODIFIED_SINCE = "If-Modified-Since";
        public static final String LAST_MODIFIED = "Last-Modified";
        public static final String X_MEMBER_INFO = "x-member-info";
        public static final String CONFIRMATION_NUMBER = "confirmationNumber";
        public static final String LAST_NAME = "lastName";
        public static final String X_PUSH_DEVICE_TYPE_ID = "X-PushDeviceTypeId";
        public static final String OUTPACE_API_TOKEN = "x-api-access-token";
        public static final String X_REQUESTED_BY = "X-Requested-By";
        public static final String SOURCE_SYSTEM = "SOURCE_SYSTEM";
        public static final String SUB_SOURCE_SYSTEM = "SUB_SOURCE_SYSTEM";
        public static final String VERSION = "VERSION";
        public static final String GQL_CLIENT_NAME = "apollographql-client-name";
        public static final String GQL_CLIENT_VERSION = "apollographql-client-version";
        /*
         Digital Services Prequal eAPI uses oauth_client_id to distinguish mobile
         app requests from web requests, and will send web offers if it is missing.
        */
        public static final String GQL_COBRAND_CLIENT_ID = "oauth_client_id";
        public static final String X_REQUEST_ID = "x-request-id";
        public static final String CORRELATION_ID = "correlation-id";
        /**
         * Passed through UXL to CIAM so adaptive analyze / translate-token return masked contact
         * methods when "true". When "false", CIAM returns unmasked values (see CUST-20295).
         */
        public static final String ENABLE_MFA_TYPES = "enable_mfa_types";
        public static final String X_EMBRACE_PATH = "x-emb-path";
        //Headers for Maglev Fraud & Risk Reservation (Accertify SDK)
        public static final String X_PAYMENT_TRACKING_ID = "X-Payment-Tracking-ID";
        public static final String X_DEVICE_TRACKING_TOKEN = "X-Device-Tracking-Token";

        // Salesforce CFRST header keys
        public static final String X_CHATTER_ENTITY_ENCODING = "X-Chatter-Entity-Encoding";
        public static final String X_PRETTY_PRINT = "X-PrettyPrint";
        // First Copy header keys
        public static final String X_CORRELATION_ID = "X-CORRELATION-ID";

        public static final String X_PROPERTY_CODE = "x-property-code";
        // Tencent EdgeOne
        public static final String X_ATTEST_TOKEN = "EO-Attest-Token";
        public static final String X_ATTEST_CHALLENGE = "EO-Attest-Challenge";

        //Shape Header to redirect the traffic to Shape QA Cluster
        public static final String SHAPE_TEST_HEADER_NAME = "x-ion-test";

        //Shape Header to allow the Production Debug build to bypass Debug security check at Shape
        public static final String SHAPE_DEBUG_HEADER_NAME = "X-Marriott-Test";

        public static final String TRACE_ID = "traceId";

        // DSAP header used to indicate if a 403 is coming from a high risk transaction endpoint
        public static final String HRT_403_HEADER_NAME = "Hrt-403";
        public static final String AKAMAI_BMP_HEADER_NAME = "X-acf-sensor-data";
        
        // Privacy header to ignore privacy tracking
        public static final String X_PRIVACY_IGNORE = "x-privacy-ignore";
    }

    public static class HeaderValues {
        public static final String ACCEPT_APPLICATION_JSON = "application/json";
        public static final String ACCEPT_APPLICATION_KAFKA = "application/vnd.kafka.json.v1+json";
        public static final String ACCEPT_APPLICATION_CONFLUENT_KAFKA = "application/vnd.kafka.json.v2+json";
        public static final String ACCEPT_APPLICATION_FORM_URL_ENCODED = "application/x-www-form-urlencoded";
        public static final String AUTHORIZATION_BASIC_MPG = AppConfig.MPG_HEADER_AUTHORIZATION_BASIC;
        public static final String AUTHORIZATION_BASIC_MPG_LD1 = AppConfig.MPG_HEADER_LD1_AUTHORIZATION_BASIC;
        public static final String AUTHORIZATION_BASIC_DSAP = AppConfig.DSAP_HEADER_AUTHORIZATION_BASIC;
        public static final String AUTHORIZATION_BASIC_KAFKA = AppConfig.KAFKA_HEADER_AUTHORIZATION_BASIC;
        public static final String AUTHORIZATION_BASIC_DSAP_V1 = AppConfig.DSAP_V1_HEADER_AUTHORIZATION_BASIC;

        public static final String BASIC = "Basic";
        public static final String BEARER = "Bearer";
        public static final String MESSAGE_ID_DEBUG = "12345667890"; //TODO SHOULD BE RANDOMIZED PER CALL
        public static final String GQL_CLIENT_NAME = "cn_marriott_android";
        public static final String GREAT_LANDING_CLIENT_NAME = "mobile-android_";

        //V3
        public static final String SOURCE_SYSTEM_VALUE = "I";
        public static final String SUB_SOURCE_SYSTEM_VALUE = "MARRIOTT.COM PROFILE";
        public static final String VERSION_VALUE = "1.0";

        // Salesforce CFRST header keys
        public static final String X_CHATTER_ENTITY_ENCODING_FALSE = "false";
        public static final String X_PRETTY_PRINT_1 = "1";

        public static final String SHAPE_TEST_HEADER_VALUE = "sdk33";

        public static final String SHAPE_DEBUG_HEADER_VALUE = "true";


        /**
         * @return a generated value for the x-request-id header. This will be in the format:
         * "generatedDeviceId : timeInMillis"
         */
        public static String getXRequestId() {
            return DeviceUtils.Application.INSTANCE.getGeneratedDeviceId() + " : "
                    + System.currentTimeMillis();
        }

        public static String getXDeviceIdAndroid(Context context) {
            TLogger.d(TAG, "Getting value for X_DEVICE_ID_ANDROID");
            if (context == null) {
                return null;
            }
            return DeviceUtils.Application.INSTANCE.getDeviceId();
        }
    }

    public static class QueryParamKeys {
        public static final String DSAP_CLUSTER = "AKAQA";
    }

    public static String getAuthorization(AuthManager authManager, String authBasic,
            boolean withBearer) {
        TLogger.d(TAG, "Getting DSAP value for AUTHORIZATION. authBasic = " + authBasic
                       + " withBearer = " + withBearer);

        StringBuilder stringBuilder = new StringBuilder();
        if (StringUtils.isNotEmpty(authBasic)) {
            stringBuilder.append(authBasic);
        }
        if (withBearer && authManager != null) {
            //If access token is empty then use last known access token.
            String accessToken = authManager.getAccessToken();
            if (StringUtils.isNotEmpty(accessToken)) {
                if(!stringBuilder.toString().isEmpty()){
                    stringBuilder.append(StringConstants.COMMA_SPACE_STRING);
                }
                stringBuilder.append(HeaderValues.BEARER)
                        .append(StringConstants.SPACE_STRING)
                        .append(accessToken);
            }
        }
        return stringBuilder.toString();
    }

    public static String getSalesforceAuthorization(AuthManager authManager, boolean withBearer) {
        TLogger.d(TAG, "Getting MPG value for AUTHORIZATION. withBearer = " + withBearer);

        StringBuilder stringBuilder = new StringBuilder();
        if (withBearer) {
            String accessToken = authManager.getSalesforceToken();
            if (!TextUtils.isEmpty(accessToken)) {
                stringBuilder.append(HeaderValues.BEARER)
                        .append(StringConstants.SPACE_STRING)
                        .append(accessToken);
            }
        }
        return stringBuilder.toString();
    }

    // TODO REPLACE THIS IN THE FUTURE WITH A CLEANER IMPLEMENTATION
    public static String getLanguageLocale() {
        return LocaleToLanguageHeaderString.getLanguageHeaderString(Locale.getDefault());
    }

    /**
     * Method returns the application's user agent. Method caches the new user agent value in {@link
     * InterceptorUtils#USER_AGENT_WITHOUT_LOCALE} and return the caller.
     * <p>
     * Format of the user agent : <APP-NAME>/<APP-VERSION> (<DEVICE-MAKE-&-MODEL>;<ANDROID-VERSION>
     * <API-VERSION>;<DEVICE-LANGUAGE> <COUNTRY>
     *
     * @return
     */
    public static String getAppUserAgent() {
        if (USER_AGENT_WITHOUT_LOCALE == null) {
            TelephonyManager tm = (TelephonyManager) MainApplication.getInstance().getSystemService(Context.TELEPHONY_SERVICE);
            String countryCode = null;
            if (tm != null) {
                countryCode = tm.getNetworkCountryIso();
            }
            String appName = "Marriott";
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(appName).append(StringConstants.BACK_SLASH_STRING).append(BuildConfig.VERSION_NAME);
            if (BuildConfig.IS_PROD) {
                stringBuilder.append(StringConstants.STRING_COLON).append(BuildConfig.VERSION_CODE);
            }
            stringBuilder.append(StringConstants.SPACE_STRING).append(StringConstants.OPEN_BRACKETS);
            String manufacturer = MANUFACTURER;
            String model = MODEL;
            int version = VERSION.SDK_INT;
            String versionRelease = VERSION.RELEASE;
            stringBuilder.append(manufacturer).append(StringConstants.SPACE_STRING).append(model).append(StringConstants.SEMI_COLON_STRING).append(StringConstants.STRING_ANDROID).append(StringConstants.SPACE_STRING)
                    .append(versionRelease + " " + version).append(StringConstants.SEMI_COLON_STRING);
            if (StringUtils.isNotEmpty(countryCode)) {
                stringBuilder.append(countryCode).append(StringConstants.SPACE_STRING);
            }
            USER_AGENT_WITHOUT_LOCALE = stringBuilder.toString();
        }

        return USER_AGENT_WITHOUT_LOCALE + LocaleManager.getINSTANCE().getApplicationLocale() + StringConstants.CLOSE_BRACKETS;
    }
}
