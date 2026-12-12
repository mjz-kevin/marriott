package com.marriott.mrt.core.config;

import com.bazaarvoice.bvandroidsdk.BazaarEnvironment;
import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.util.AdobeFeatureFlagConstants;
import com.marriott.mrt.v10.core.config.EndpointConstants;
import com.marriott.mrt.v10.core.config.TargetMboxNames;

public class AppConfig {

    // API URLs
    public static final String DSAP_V1_HEADER_AUTHORIZATION_BASIC = BuildConfig.DSAP_V1_HEADER_AUTHORIZATION_BASIC_ALL_ENV;
    public static final String DSAP_CONFIG_BASE_URL = EndpointConstants.Config.PROD;
    public static final String MPG_API_BASE_URL = EndpointConstants.MPG.PROD;
    public static final String MPG_HEADER_AUTHORIZATION_BASIC = BuildConfig.MPG_HEADER_AUTHORIZATION_BASIC_ALL_ENV;
    public static final String MPG_HEADER_LD1_AUTHORIZATION_BASIC = BuildConfig.MPG_HEADER_LD1_PROD;
    public static final String KAFKA_HEADER_AUTHORIZATION_BASIC = BuildConfig.DSAP_HEADER_AUTHORIZATION_BASIC_PROD;
    public static final String HVMB_WEB_HEADER_AUTHORIZATION_BASIC_DEV = BuildConfig.HVMB_WEB_HEADER_AUTHORIZATION_BASIC_DEV;
    public static final String SONDER_WEB_HEADER_AUTHORIZATION_BASIC_DEV = BuildConfig.SONDER_WEB_HEADER_AUTHORIZATION_BASIC_DEV;

    // Quick Tracking
    public static final String QUICK_TRACKNG_APP_KEY = BuildConfig.QUICK_TRAKCING_APP_KEY_PROD;

    // Umeng
    public static final String UMENG_APP_KEY = BuildConfig.UMENG_APP_KEY_PROD;

    // Marriott base url
    public static final String MARRIOTT_BASE_URL = AppConstants.MARRIOTT_BASE_URL;

    // Marriott base url for China
    public static final String MARRIOTT_BASE_URL_CN = AppConstants.MARRIOTT_BASE_URL_CN;

    // Salesforce API URLs and Authorization
    public static final String SALESFORCE_CFRST_BASE_URL = EndpointConstants.Salesforce.PROD;
    public static final String SALESFORCE_CFRST_COMMUNITY_ID = BuildConfig.SALESFORCE_CFRST_COMMUNITY_ID_PROD;

    // Trust All SSL Certs (should NEVER be used in prod)
    public static final boolean TRUST_ALL_SSL_CERTS = BuildConfig.DEBUG;

    // BazaarVoice
    public static final String BAZAAR_VOICE_CLIENT_NAME = BuildConfig.BAZAAR_VOICE_CLIENT_NAME_PROD;
    public static final String BAZAAR_VOICE_PASSKEY = BuildConfig.BAZAAR_VOICE_PASSKEY_PROD;
    public static final BazaarEnvironment BAZAAR_ENVIRONMENT_FOR_REGISTERING = AppConstants.BAZAAR_ENVIRONMENT_REGISTERING_PROD;

    // RETROFIT TIMEOUT
    public static final long RETROFIT_READ_TIMEOUT_IN_MILLISEC = AppConstants.RETROFIT_READ_TIMEOUT_IN_MILLISEC_PROD;
    public static final long RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC = AppConstants.RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC_PROD;

    // Adobe Enterprise Platform SDK
    public static final String ADOBE_ENTERPRISE_PLATFORM_APP_ID = BuildConfig.ADOBE_ENTERPRISE_PLATFORM_SDK_APP_ID_PROD;

    public static final String ADOBE_TARGET_PROPERTIES_PARAMETER_MBOX = BuildConfig.ADOBE_TARGET_MRT_PROPERTIES_PARAMETER_MBOX_PROD;

    //Mobile Dining IRIS base url
    public static final String MOBILE_DINING_IRIS_BASE_URL = AppConstants.MOBILE_DINING_IRIS_BASE_URL_PROD;

    public static final String KILL_SWITCH_ENDPOINT = EndpointConstants.KillSwitch.PROD;

    //Accertify URL
    public static final String ACCERTIFY_URL = EndpointConstants.Accertify.ACCERTIFY_URL_PROD;
    public static final String ACCERTIFY_ACCOUNT_GUID = EndpointConstants.Accertify.ACCERTIFY_ACCOUNT_GUID_PROD;
    public static final String ACCERTIFY_APPID = EndpointConstants.Accertify.ACCERTIFY_APPID_PROD;

    public static final String FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_JOIN = AdobeFeatureFlagConstants.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_JOIN_PROD;
    public static final String FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_BOOKING = AdobeFeatureFlagConstants.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_BOOKING_PROD;

    /**
     * V10 constants
     */
    public static final String TARGET_KEY_HOME_SMALL_CREDITCARD = TargetMboxNames.TARGET_KEY_HOME_SMALL_CREDITCARD_PROD;
    public static final String TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD = TargetMboxNames.TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD_PROD;
    public static final String TARGET_KEY_HOME_DESTINATION = TargetMboxNames.TARGET_KEY_HOME_DESTINATION_PROD;
    public static final String TARGET_KEY_HOME_FNB = TargetMboxNames.TARGET_KEY_HOME_FNB_PROD;
    public static final String TARGET_KEY_HOME_PROMOTION_EXPLORE = TargetMboxNames.TARGET_KEY_HOME_PROMOTION_EXPLORE_PROD;
    public static final String TARGET_KEY_HOME_RECOMMEND_FOR_YOU = TargetMboxNames.TARGET_KEY_HOME_RECOMMEND_FOR_YOU_PROD;
    // Look Home Keys
    public static final String TARGET_KEY_HOME_HERO = TargetMboxNames.TARGET_KEY_HOME_DISCOVER_HERO_PROD;
    public static final String TARGET_KEY_HOME_FLEXIBLE_LINEUP = TargetMboxNames.TARGET_KEY_HOME_FLEXIBLE_LINEUP_PROD;
    public static final String TARGET_KEY_HOME_CATEGORY_SEARCH = TargetMboxNames.TARGET_KEY_HOME_CATEGORY_SEARCH_PROD;
    public static final String TARGET_KEY_HOME_NOTICE_BANNER = TargetMboxNames.TARGET_KEY_HOME_NOTICE_BANNER_PROD;


    public static final String TARGET_KEY_BOOKING_OFFERS = TargetMboxNames.TARGET_KEY_BOOKING_OFFERS_PROD;
    public static final String TARGET_KEY_BOOKING_FEATURED_DESTINATIONS = TargetMboxNames.TARGET_KEY_BOOKING_FEATURED_DESTINATIONS_PROD;
    public static final String TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE = TargetMboxNames.TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE_PROD;
    public static final String TARGET_KEY_BOOKING_LUXURY = TargetMboxNames.TARGET_KEY_BOOKING_LUXURY;
    public static final String TARGET_KEY_BOOKING_PREMIUM = TargetMboxNames.TARGET_KEY_BOOKING_PREMIUM;
    public static final String TARGET_KEY_BOOKING_SELECT = TargetMboxNames.TARGET_KEY_BOOKING_SELECT;
    public static final String TARGET_KEY_BOOKING_MIDSCALE = TargetMboxNames.TARGET_KEY_BOOKING_MIDSCALE;
    public static final String TARGET_KEY_BOOKING_LONGER_STAYS = TargetMboxNames.TARGET_KEY_BOOKING_LONGER_STAYS;

    public static final String TARGET_KEY_AMB_SUPPORT_NUMBER = TargetMboxNames.TARGET_KEY_AMB_SUPPORT_NUMBER_PROD;

    public static final String TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD = TargetMboxNames.TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD_PROD;
    public static final String TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD = TargetMboxNames.TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD_PROD;
    public static final String TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD = TargetMboxNames.TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD_PROD;
    public static final String TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD = TargetMboxNames.TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD_PROD;
    public static final String TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION = TargetMboxNames.TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION;
    public static final String TARGET_KEY_STAY_DETAILS_PROMOTIONS = TargetMboxNames.TARGET_KEY_STAY_DETAILS_PROMOTIONS_PROD;

    public static final String TARGET_KEY_STAY_DETAILS_BRAND_CONTENT = TargetMboxNames.TARGET_KEY_STAY_DETAILS_BRAND_CONTENT_PROD;

    public static final String TARGET_KEY_ONBOARDING_OFFER = TargetMboxNames.TARGET_KEY_ONBOARDING_OFFER_PROD;

    public static final String TARGET_KEY_HOTEL_DETAILS_MAX = TargetMboxNames.TARGET_KEY_HOTEL_DETAILS_MAX_PROD;

    public static final String TARGET_KEY_WELCOME_TO_THE_PROGRAM = TargetMboxNames.TARGET_KEY_WELCOME_TO_THE_PROGRAM_PROD;

    public static final String TARGET_KEY_ACCOUNT_LOYALTY_OFFER = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_OFFER_PROD;
    public static final String TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION_PROD;

    public static final String TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND = TargetMboxNames.TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND_PROD;

    public static final String TARGET_KEY_LAUNCH_ADS = TargetMboxNames.TARGET_KEY_LAUNCH_ADS_PROD;

    public static final String TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION_PROD;
    public static final String TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING_PROD;
    public static final String TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER = TargetMboxNames.TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER_PROD;

    public static final String TARGET_KEY_DISCOVER_BRAND = TargetMboxNames.TARGET_KEY_DISCOVER_BRAND_PROD;

    public static final String TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM = TargetMboxNames.TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM_PROD;
    public static final String TARGET_KEY_ACCOUNT_SIGNOUT_EARN = TargetMboxNames.TARGET_KEY_ACCOUNT_SIGNOUT_EARN_PROD;

    // APIs
    public static final String DSAP_API_BASE_URL = EndpointConstants.EAPI.PROD;
    public static final String AKAMAI_API_BASE_URL = EndpointConstants.AkamaiConfig.PROD;
    public static final String PARTNER_SESSION_API_BASE_URL = EndpointConstants.PartnerSession.PROD;
    public static final String DSAP_HEADER_AUTHORIZATION_BASIC = EndpointConstants.ClientSecret.PROD;
    public static final String CN_CLIENT_ID = EndpointConstants.CNClientId.PROD;
    public static final String MRT_GQL_ENDPOINT = EndpointConstants.GQL.PROD;
    public static final String CMS_GQL_ENDPOINT = EndpointConstants.CMS.PROD;

    // First Copy API's
    public static final String FIRST_COPY_BASE_URL = EndpointConstants.FirstCopy.PROD;

    //Cert Pinning
    public static final String[] CERTIFICATE_PINS = EndpointConstants.MarriottCertificatePinning.INSTANCE.getPROD();

    // Mobile Key Framework
    public static final String ONITY_URL = EndpointConstants.MobileKey.ONITY_PROD;
    public static final String SAFLOK_URL = EndpointConstants.MobileKey.SAFLOK_URL_PROD;
    public static final String SAFLOK_KEY = EndpointConstants.MobileKey.SAFLOK_KEY_PROD;

    // Allianz Travel Insurance
    public static final String ALLIANZ_BASE_URL = EndpointConstants.Allianz.PROD;

    // Sonder
    public static final String SONDER_BASE_URL = EndpointConstants.Sonder.SONDER_DEFAULT_URL;
    public static final String SONDER_REDIRECT_URL = EndpointConstants.Sonder.SONDER_REDIRECT_PROD_URL;

    // Seamless auth
    public static final String HVMB_DOMAIN = EndpointConstants.Hvmb.HVMB_PROD_DOMAIN;
    public static final String SONDER_DOMAIN = EndpointConstants.Sonder.SONDER_PROD_DOMAIN;
    public static final String MCOM_DOMAIN = EndpointConstants.Mcom.MCOM_PROD_DOMAIN;
    public static final String MIDIDI_DOMAIN = EndpointConstants.Mididi.MIDIDI_FE_PROD_DOMAIN;
    public static final String MIDIDI_API_BASE_URL = EndpointConstants.Mididi.PROD;

    public static final String MCOM_PAR_DOMAIN = EndpointConstants.Mcom.PROD;

    public static final String QRV_CORPORATE_PAR_DOMAIN =  EndpointConstants.QrvCorporate.PROD;
    public static final String QRV_CORPORATE_DOMAIN = EndpointConstants.QrvCorporate.QRV_CORPORATE_PROD_DOMAIN;

    public static final String BASE_PUSH_REGISTER_URL = "https://marriott-intl-mkt-prod13-m.adobe-campaign.com/mar/captureSubscriptions.jssp";
    public static final String BASE_PUSH_UNREGISTER_URL = "https://marriott-intl-mkt-prod13-m.adobe-campaign.com/mar/tpnsUpdateAppSubDisable.jssp";
}
