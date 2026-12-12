package com.marriott.mrt.core.config;

import com.bazaarvoice.bvandroidsdk.BazaarEnvironment;
import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.util.AdobeFeatureFlagConstants;
import com.marriott.mrt.v10.core.config.EndpointConstants;
import com.marriott.mrt.v10.core.config.TargetMboxNames;

public class AppConfig {

    // API URLs
    public static final String DSAP_V1_HEADER_AUTHORIZATION_BASIC = BuildConfig.DSAP_V1_HEADER_AUTHORIZATION_BASIC_ALL_ENV;
    public static final String DSAP_CONFIG_BASE_URL = EndpointConstants.Config.DEV;
    public static final String MPG_API_BASE_URL = EndpointConstants.MPG.QA_4;
    public static final String MPG_HEADER_AUTHORIZATION_BASIC = BuildConfig.MPG_HEADER_AUTHORIZATION_BASIC_ALL_ENV;
    public static final String MPG_HEADER_LD1_AUTHORIZATION_BASIC = BuildConfig.MPG_HEADER_LD1_DEV;
    public static final String KAFKA_HEADER_AUTHORIZATION_BASIC = BuildConfig.DSAP_HEADER_AUTHORIZATION_BASIC_PERF;
    public static final String HVMB_WEB_HEADER_AUTHORIZATION_BASIC_DEV = BuildConfig.HVMB_WEB_HEADER_AUTHORIZATION_BASIC_DEV;
    public static final String SONDER_WEB_HEADER_AUTHORIZATION_BASIC_DEV = BuildConfig.SONDER_WEB_HEADER_AUTHORIZATION_BASIC_DEV;

    public static final String KILL_SWITCH_ENDPOINT = EndpointConstants.KillSwitch.DEV;

    // Quick Tracking
    public static final String QUICK_TRACKNG_APP_KEY = BuildConfig.QUICK_TRAKCING_APP_KEY_DEV;

    // Umeng
    public static final String UMENG_APP_KEY = BuildConfig.UMENG_APP_KEY_DEV;

    // Marriott base url
    public static final String MARRIOTT_BASE_URL = AppConstants.MARRIOTT_BASE_URL;

    // Marriott base url for China
    public static final String MARRIOTT_BASE_URL_CN = AppConstants.MARRIOTT_BASE_URL_CN;

    // Salesforce API URLs and Authorization
    // The test environments (API TST1 and MPG QA4) currently work with the Pre-Prod CFRST environment.
    public static final String SALESFORCE_CFRST_BASE_URL = EndpointConstants.Salesforce.STAGE;
    public static final String SALESFORCE_CFRST_COMMUNITY_ID = BuildConfig.SALESFORCE_CFRST_COMMUNITY_ID_TST_1;

    // Trust All SSL Certs (should NEVER be used in prod)
    public static final boolean TRUST_ALL_SSL_CERTS = true;

    // BazaarVoice
    public static final String BAZAAR_VOICE_CLIENT_NAME = BuildConfig.BAZAAR_VOICE_CLIENT_NAME_PROD;
    public static final String BAZAAR_VOICE_PASSKEY = BuildConfig.BAZAAR_VOICE_PASSKEY_PROD;
    public static final BazaarEnvironment BAZAAR_ENVIRONMENT_FOR_REGISTERING = AppConstants.BAZAAR_ENVIRONMENT_REGISTERING_PROD;

    // RETROFIT TIMEOUT
    public static final long RETROFIT_READ_TIMEOUT_IN_MILLISEC = AppConstants.RETROFIT_READ_TIMEOUT_IN_MILLISEC_TST;
    public static final long RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC = AppConstants.RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC_TST;

    // Adobe Enterprise Platform SDK
    public static final String ADOBE_ENTERPRISE_PLATFORM_APP_ID = BuildConfig.ADOBE_ENTERPRISE_PLATFORM_SDK_APP_ID_DEV;

    public static final String ADOBE_TARGET_PROPERTIES_PARAMETER_MBOX = BuildConfig.ADOBE_TARGET_MRT_PROPERTIES_PARAMETER_MBOX_DEV;

    //Mobile Dining IRIS base url
    public static final String MOBILE_DINING_IRIS_BASE_URL = AppConstants.MOBILE_DINING_IRIS_BASE_URL_DEV;

    //Accertify URL
    public static final String ACCERTIFY_URL = EndpointConstants.Accertify.ACCERTIFY_URL_DEV;
    public static final String ACCERTIFY_ACCOUNT_GUID = BuildConfig.ACCERTIFY_ACCOUNT_GUID_DEV;
    public static final String ACCERTIFY_APPID = BuildConfig.ACCERTIFY_APPID_DEV;

    public static final String FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_JOIN = AdobeFeatureFlagConstants.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_JOIN_DEV;
    public static final String FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_BOOKING = AdobeFeatureFlagConstants.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_BOOKING_DEV;
    /**
     * V10 constants
     */
    public static final String TARGET_KEY_HOME_SMALL_CREDITCARD = TargetMboxNames.TARGET_KEY_HOME_SMALL_CREDITCARD_DEV;
    public static final String TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD = TargetMboxNames.TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD_DEV;
    public static final String TARGET_KEY_HOME_DESTINATION = TargetMboxNames.TARGET_KEY_HOME_DESTINATION_DEV;
    public static final String TARGET_KEY_HOME_FNB = TargetMboxNames.TARGET_KEY_HOME_FNB_DEV;
    public static final String TARGET_KEY_HOME_PROMOTION_EXPLORE = TargetMboxNames.TARGET_KEY_HOME_PROMOTION_EXPLORE_DEV;
    public static final String TARGET_KEY_HOME_RECOMMEND_FOR_YOU = TargetMboxNames.TARGET_KEY_HOME_RECOMMEND_FOR_YOU_DEV;
    // Look Home Keys
    public static final String TARGET_KEY_HOME_HERO = TargetMboxNames.TARGET_KEY_HOME_DISCOVER_HERO_DEV;
    public static final String TARGET_KEY_HOME_FLEXIBLE_LINEUP = TargetMboxNames.TARGET_KEY_HOME_FLEXIBLE_LINEUP_DEV;
    public static final String TARGET_KEY_HOME_CATEGORY_SEARCH = TargetMboxNames.TARGET_KEY_HOME_CATEGORY_SEARCH_DEV;
    public static final String TARGET_KEY_HOME_NOTICE_BANNER = TargetMboxNames.TARGET_KEY_HOME_NOTICE_BANNER_DEV;

    public static final String TARGET_KEY_BOOKING_OFFERS = TargetMboxNames.TARGET_KEY_BOOKING_OFFERS_DEV;
    public static final String TARGET_KEY_BOOKING_FEATURED_DESTINATIONS = TargetMboxNames.TARGET_KEY_BOOKING_FEATURED_DESTINATIONS_DEV;
    public static final String TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE = TargetMboxNames.TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE_DEV;
    public static final String TARGET_KEY_BOOKING_LUXURY = TargetMboxNames.TARGET_KEY_BOOKING_LUXURY;
    public static final String TARGET_KEY_BOOKING_PREMIUM = TargetMboxNames.TARGET_KEY_BOOKING_PREMIUM;
    public static final String TARGET_KEY_BOOKING_SELECT = TargetMboxNames.TARGET_KEY_BOOKING_SELECT;
    public static final String TARGET_KEY_BOOKING_MIDSCALE = TargetMboxNames.TARGET_KEY_BOOKING_MIDSCALE;
    public static final String TARGET_KEY_BOOKING_LONGER_STAYS = TargetMboxNames.TARGET_KEY_BOOKING_LONGER_STAYS;

    public static final String TARGET_KEY_AMB_SUPPORT_NUMBER = TargetMboxNames.TARGET_KEY_AMB_SUPPORT_NUMBER_DEV;

    public static final String TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD = TargetMboxNames.TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD_DEV;
    public static final String TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD = TargetMboxNames.TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD_DEV;
    public static final String TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD = TargetMboxNames.TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD_DEV;
    public static final String TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD = TargetMboxNames.TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD_DEV;
    public static final String TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION = TargetMboxNames.TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION;
    public static final String TARGET_KEY_STAY_DETAILS_PROMOTIONS = TargetMboxNames.TARGET_KEY_STAY_DETAILS_PROMOTIONS_DEV;

    public static final String TARGET_KEY_STAY_DETAILS_BRAND_CONTENT = TargetMboxNames.TARGET_KEY_STAY_DETAILS_BRAND_CONTENT_DEV;


    public static final String TARGET_KEY_ONBOARDING_OFFER = TargetMboxNames.TARGET_KEY_ONBOARDING_OFFER_DEV;

    public static final String TARGET_KEY_HOTEL_DETAILS_MAX = TargetMboxNames.TARGET_KEY_HOTEL_DETAILS_MAX_DEV;

    public static final String TARGET_KEY_WELCOME_TO_THE_PROGRAM = TargetMboxNames.TARGET_KEY_WELCOME_TO_THE_PROGRAM_DEV;

    public static final String TARGET_KEY_ACCOUNT_LOYALTY_OFFER = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_OFFER_DEV;

    public static final String TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION_DEV;

    public static final String TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND_DEV;

    public static final String TARGET_KEY_LAUNCH_ADS = TargetMboxNames.TARGET_KEY_LAUNCH_ADS_DEV;
    public static final String TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION_DEV;
    public static final String TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING_DEV;
    public static final String TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER_DEV;

    public static final String TARGET_KEY_DISCOVER_BRAND = TargetMboxNames.TARGET_KEY_DISCOVER_BRAND_DEV;

    public static final String TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM = TargetMboxNames.TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM_DEV;
    public static final String TARGET_KEY_ACCOUNT_SIGNOUT_EARN = TargetMboxNames.TARGET_KEY_ACCOUNT_SIGNOUT_EARN_DEV;

    // APIs
    public static final String DSAP_API_BASE_URL = EndpointConstants.EAPI.STG;
    public static final String AKAMAI_API_BASE_URL = EndpointConstants.AkamaiConfig.STG;
    public static final String PARTNER_SESSION_API_BASE_URL = EndpointConstants.PartnerSession.STG_1;
    public static final String DSAP_HEADER_AUTHORIZATION_BASIC = EndpointConstants.ClientSecret.TEST;
    public static final String CN_CLIENT_ID = EndpointConstants.CNClientId.TEST;

    public static final String MRT_GQL_ENDPOINT = EndpointConstants.GQL.STG;
    public static final String CMS_GQL_ENDPOINT = EndpointConstants.CMS.TEST;
    // First Copy API's
    public static final String FIRST_COPY_BASE_URL = EndpointConstants.FirstCopy.DEV;
    //Cert Pinning
    public static final String[] CERTIFICATE_PINS = EndpointConstants.MarriottCertificatePinning.INSTANCE.getSTG();
    // Mobile Key Framework
    public static final String ONITY_URL = EndpointConstants.MobileKey.ONITY_DEV;
    public static final String SAFLOK_URL = EndpointConstants.MobileKey.SAFLOK_URL_DEV;
    public static final String SAFLOK_KEY = EndpointConstants.MobileKey.SAFLOK_KEY_DEV;
    // Allianz Travel Insurance
    public static final String ALLIANZ_BASE_URL = EndpointConstants.Allianz.DEV;

    // Sonder
    public static final String SONDER_BASE_URL = EndpointConstants.Sonder.SONDER_DEFAULT_LLE_URL;
    public static final String SONDER_REDIRECT_URL = EndpointConstants.Sonder.SONDER_REDIRECT_LLE_URL;

    // Seamless auth
    public static final String HVMB_DOMAIN = EndpointConstants.Hvmb.HVMB_NON_PROD_DOMAIN;
    public static final String SONDER_DOMAIN = EndpointConstants.Sonder.SONDER_NON_PROD_DOMAIN;
    public static final String MCOM_DOMAIN = EndpointConstants.Mcom.MCOM_NON_PROD_DOMAIN;

    public static final String MCOM_PAR_DOMAIN = EndpointConstants.Mcom.LLE;

    public static final String MIDIDI_DOMAIN = EndpointConstants.Mididi.MIDIDI_FE_STG_DOMAIN;
    public static final String MIDIDI_API_BASE_URL = EndpointConstants.Mididi.STG;

    public static final String QRV_CORPORATE_PAR_DOMAIN =  EndpointConstants.QrvCorporate.LLE;
    public static final String QRV_CORPORATE_DOMAIN = EndpointConstants.QrvCorporate.QRV_CORPORATE_NON_PROD_DOMAIN;

    public static final String BASE_PUSH_REGISTER_URL = "https://marriott-intl-mkt-stage5-m.adobe-campaign.com/mar/captureSubscriptions.jssp";
    public static final String BASE_PUSH_UNREGISTER_URL = "https://marriott-intl-mkt-stage5.campaign.adobe.com/mar/tpnsUpdateAppSubDisable.jssp";
}
