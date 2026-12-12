package com.marriott.mrt.core.network.services.config.response;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.MainApplication;
import com.marriott.mrt.R;
import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards;
import com.marriott.mrt.core.network.services.contents.common.models.Rules;
import com.marriott.mrt.core.util.ResourceProvider;
import com.marriott.mrt.core.util.StringConstants;
import com.marriott.mrt.v10.core.persistence.models.config.EarningSummaryBrandShops;

import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides app config content such as benefits URL links, earn points URL links, redeem points URL
 * links, etc.
 */
public class ContentResponse extends BaseConfigResponse {

    public static final String LINK_BOOK_WITH_POINTS = "link_book_with_points";
    public static final String KEY_LINK_SIGNUP = "signup";
    public static final String KEY_LINK_UPDATE = "update";
    public static final String KEY_LINK_MEMBER_SUPPORT_URL = "contactMemberSupportUrl";

    public static final String KEY_LINK_MEMBER_BENEFITS_REWARDS_URL = "memberBenefitsRewardsUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL = "memberBenefitsSilverEliteUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL = "memberBenefitsGoldEliteUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL = "memberBenefitsPlatinumEliteUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_PLATINUM_PREMIER_ELITE_URL = "memberBenefitsPlatinumPremierEliteUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_AMBASSADOR_URL = "memberBenefitsPlatinumEliteAmbassadorUrl";
    public static final String KEY_LINK_MEMBER_BENEFITS_LIFETIME_STATUS_URL = "memberBenefitsLifetimeStatusUrl";
    public static final String KEY_LINK_EARN_POINTS_HOTEL_STAYS_URL = "earnPointsHotelStaysUrl";
    public static final String KEY_LINK_EARN_POINTS_AIRLINE_MILES_URL = "earnPointsAirlineMilesUrl";
    public static final String KEY_LINK_EARN_POINTS_HERTZ_URL = "earnPointsHertzUrl";
    public static final String KEY_LINK_EARN_POINTS_REWARDS_PARTNERS_URL = "earnPointsRewardsPartnersUrl";
    public static final String KEY_LINK_REDEEM_POINTS_SHOP_STYLE_URL = "redeemPointsShopStyleUrl";
    public static final String KEY_LINK_EARN_AND_REDEEM_POINTS_FAQS_URL = "earnAndRedeemPointsFAQsUrl";
    public static final String KEY_LINK_REDEEM_POINTS_SHARE_DONATE_URL = "redeemPointsShareDonateUrl";
    public static final String KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL = "redeemPointsBuyPointsUrl";
    public static final String KEY_LINK_POINTS_PROGRAM_GIFT_POINTS = "pointsProgramGiftPoints";
    public static final String KEY_LINK_POINTS_PROGRAM_MULTIPLY_POINTS = "pointsProgramMultiplyPoints";
    public static final String KEY_LINK_POINTS_PROGRAM_BUY_POINTS = "pointsProgramBuyPoints";
    public static final String KEY_LINK_REDEEM_POINTS_TRANSFER_POINTS_URL = "redeemPointsTransferPointsUrl";
    public static final String KEY_LINK_POINT_CENTRAL_REDEEM_POINTS_URL = "pointCentralRedeemPointsUrl";
    public static final String KEY_LINK_POINT_CENTRAL_EARN_POINTS_URL = "pointCentralEarnPointsUrl";
    private static final String KEY_LINK_MEMBER_CARD_DINING_LINK_URL = "memberCardDiningLinkUrl";
    private static final String KEY_CCPA_POLICY_URL = "californiaPrivacyPolicyUrl";
    private static final String KEY_EXCHANGE_KNOWLEDGE_BASE_URL = "externalKnowledgeBaseUrl";
    public static final String KEY_ABOUT_PRIVACY_URL = "aboutPrivacyUrl";
    public static final String KEY_REGION_CHINA_PRIVACY_EXCLUDE_CN_URL = "regionChinaPrivacyExcludeCNUrl";
    private static final String KEY_WHAT_TO_EXPECT_URL = "whatToExpectUrl";
    private static final String KEY_RESERVATION_LOOKUP_URL = "reservationLookupUrl";
    private static final String KEY_FIND_RESERVATION_URL = "findReservationUrl";
    private static final String KEY_WELCOME_GIFT_MESSAGE_KEYS = "Welcome_Gift_Message_Keys";
    private static final String KEY_WELCOME_GIFT_MESSAGE_STRINGS = "Welcome_Gift_Message_Strings";

    public static final String KEY_LINK_POINTS_PROGRAM_BUY_POINTS_WALLET = "pointsProgramBuyPointsForWallet";
    public static final String KEY_LINK_POINTS_PROGRAM_GIFT_POINTS_WALLET = "pointsProgramGiftPointsForWallet";

    /**
     * @deprecated - Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.
     */
    @Deprecated
    @SerializedName("Mobile_Native_App_Elite_Benefit_CheckIn")
    private HashMap<String, Object> mobileNativeAppEliteBenefitCheckInHashMap;

    @SerializedName("Mobile_Native_App_Elite_Benefit_CheckIn_V2")
    private WelcomeGiftContentResponse welcomeGiftContentResponse;

    @SerializedName("Mobile_Native_App_Phone_Numbers")
    public Map<String, String> mNativeAppPhoneNumbers;

    @SerializedName("Mobile_Native_App_Links")
    private HashMap<String, Object> mobileNativeAppLinksHashMap;

    @SerializedName("Mobile_Password_Rules")
    private HashMap<String, Rules> mobilePasswordRulesHashMap;

    @SerializedName("EarningSummaryBrandShops")
    private List<EarningSummaryBrandShops> earningSummaryBrandShops;

    /**
     * @deprecated - Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.
     */
    @Deprecated
    public HashMap<String, Object> getMobileNativeAppEliteBenefitCheckInHashMap() {
        return mobileNativeAppEliteBenefitCheckInHashMap;
    }

    public WelcomeGiftContentResponse getWelcomeGiftMessagesResponse() {
        return welcomeGiftContentResponse;
    }

    public HashMap<String, Object> getMobileNativeAppLinksHashMap() {
        return mobileNativeAppLinksHashMap;
    }

    public HashMap<String, Rules> getMobilePasswordRulesHashMap() {
        return mobilePasswordRulesHashMap;
    }

    public List<EarningSummaryBrandShops> getEarningSummaryBrandShops() {
        return earningSummaryBrandShops;
    }

    public String getAboutPrivacyUrl() {
        return String.format(getLinksBaseUrl(), getMarriottMobileNativeAppLink(KEY_ABOUT_PRIVACY_URL));
    }

    /**
     * // 2. get each of the earn points links, using the lookup pattern, and add to base ur Get the
     * base URL for member benefits links. This can change across rewards program and build types.
     *
     * @return the base URL to use for member benefits links based on the rewards program and buid
     * type.
     */
    private String getLinksBaseUrl() {
        String baseUrl;
        if (BuildConfig.IS_PROD) {
            baseUrl = ResourceProvider.getString(R.string.base_url_mi_prod);
        } else {
            baseUrl = ResourceProvider.getString(R.string.base_url_mi_test);
        }
        if (StringUtils.isEmpty(baseUrl)) {
            // should never happen - fall back to Marriott
            if (BuildConfig.IS_PROD) {
                baseUrl = ResourceProvider.getString(R.string.base_url_mi_prod);
            } else {
                baseUrl = ResourceProvider.getString(R.string.base_url_mi_test);
            }
        }

        return baseUrl;
    }

    public String getKeyLinkMemberCardDiningLinkUrl() {
        return getGenericMobileNativeAppLink(KEY_LINK_MEMBER_CARD_DINING_LINK_URL);
    }

    /**
     * Gets the generic url for native app. Here we will pass the rewardsProgramType as empty
     *
     * @param key
     * @return
     */
    private String getGenericMobileNativeAppLink(String key) {
        return getMobileNativeAppLink(key, StringConstants.EMPTY_STRING);
    }

    /**
     * Gets the url for native app link. Here we will pass the rewardsProgramType as HGH which is
     * rewards program type for Marriott
     *
     * @param key
     * @return
     */
    private String getMarriottMobileNativeAppLink(String key) {
        return getMobileNativeAppLink(key, Rewards.REWARDS_PROGRAM_TYPE_MARRIOTT);
    }

    /**
     * Look up the value in {@code mobileNativeAppLinksHashMap} HashMap. Links will be searched for
     * with all combinations of the following parameters:
     * <p>
     * key_[platform]_[rewardsProgramType]_[locale]
     *
     * @return the value found for the provided key, first checking with parameters appended.
     */
    private String getMobileNativeAppLink(String key, String rewardsProgramType) {
        Object value;
        String platformCode = ResourceProvider.getString(R.string.config_platform_code);
        String[] localeCodes = MainApplication.getInstance().getResources()
                .getStringArray(R.array.config_locale_codes);

        for (String localeCode : localeCodes) {
            // key_[android/ios]_[HGA]_[locale]
            value = mobileNativeAppLinksHashMap.get(key + platformCode + StringConstants.UNDERSCORE + rewardsProgramType + localeCode);
            if ((value instanceof String)
                    && StringUtils.isNotEmpty(value.toString())) {
                return value.toString();
            }

            // key_[HGA]_[locale]
            value = mobileNativeAppLinksHashMap.get(key + StringConstants.UNDERSCORE + rewardsProgramType + localeCode);
            if ((value instanceof String)
                    && StringUtils.isNotEmpty(value.toString())) {
                return value.toString();
            }

            // key_[android/ios]_[locale]
            value = mobileNativeAppLinksHashMap.get(key + platformCode + localeCode);
            if ((value instanceof String)
                    && StringUtils.isNotEmpty(value.toString())) {
                return value.toString();
            }

            // key_[locale]
            value = mobileNativeAppLinksHashMap.get(key + localeCode);
            if ((value instanceof String)
                    && StringUtils.isNotEmpty(value.toString())) {
                return value.toString();
            }
        }

        // key_[android/ios]_[HGA]
        value = mobileNativeAppLinksHashMap.get(key + platformCode + StringConstants.UNDERSCORE + rewardsProgramType);
        if ((value instanceof String)
                && StringUtils.isNotEmpty(value.toString())) {
            return value.toString();
        }

        // key_[HGA]
        value = mobileNativeAppLinksHashMap.get(key + StringConstants.UNDERSCORE + rewardsProgramType);
        if ((value instanceof String)
                && StringUtils.isNotEmpty(value.toString())) {
            return value.toString();
        }

        // key_[android/ios]
        value = mobileNativeAppLinksHashMap.get(key + platformCode);
        if ((value instanceof String)
                && StringUtils.isNotEmpty(value.toString())) {
            return value.toString();
        }

        // key
        value = mobileNativeAppLinksHashMap.get(key);
        if ((value instanceof String)
                && StringUtils.isNotEmpty(value.toString())) {
            return value.toString();
        }

        return !(value instanceof String) ? StringConstants.EMPTY_STRING : value.toString();
    }

    public Rules getMobilePasswordRules(String key) {
        Rules value = null;
        if (mobilePasswordRulesHashMap != null) {
            String[] localeCodes = MainApplication.getInstance().getResources()
                    .getStringArray(R.array.config_locale_codes);
            for (String localeCode : localeCodes) {
                value = mobilePasswordRulesHashMap.get(key + localeCode);
                if (value != null) {
                    return value;
                }
            }

            value = mobilePasswordRulesHashMap.get(key);
        }
        return value;
    }

    /**
     * Get the CCPA Policy URL
     *
     * @return
     */
    public String getCCPAPolicyUrl() {
        return getGenericMobileNativeAppLink(KEY_CCPA_POLICY_URL);
    }

    /**
     * Get the Exchange Knowledge Base URL (EKM - Help center url)
     */
    public String getExchangeKnowledgeBaseUrl() {
        return getGenericMobileNativeAppLink(KEY_EXCHANGE_KNOWLEDGE_BASE_URL);
    }

    /**
     * Get the What To Expect Base URL
     */
    public String getWhatToExpectBaseUrl() {
        return getGenericMobileNativeAppLink(KEY_WHAT_TO_EXPECT_URL);
    }

    public String getSummaryOfChargesUrl() {
        return String.format(getLinksBaseUrl(), getMarriottMobileNativeAppLink(KEY_RESERVATION_LOOKUP_URL));
    }

    public String getFindReservationUrl() {
        return String.format(getLinksBaseUrl(), getMarriottMobileNativeAppLink(KEY_FIND_RESERVATION_URL));
    }

}
