package com.marriott.mrt.core.util;

import java.util.Arrays;
import java.util.List;

/**
 * This class has the string constants used by the application and are not subject to translation.
 * Created by thug530 (Jack Hughes) on 7/7/16.
 *
 * @deprecated - 10.0 - Add new constants to appropriate files under v10 package.
 */
@Deprecated
public class StringConstants {

    // used through out the application to reduce the number of strings on the heap
    public static final String EMPTY_STRING = "";
    public static final String DASH_STRING = "-";
    public static final String SPACE_STRING = " ";
    public static final String SPACE_UNICODE_STRING = "&nbsp;";
    public static final String COMMA_SPACE_STRING = ", ";
    public static final String NEW_LINE_SINGLE = "\n";
    public static final String STRING_COLON = ":";
    public static final String OPEN_BRACKETS = "(";
    public static final String CLOSE_BRACKETS = ")";
    public static final String HTML_NEW_LINE_TAG_STRING = "<br />";
    public static final String COMMA_STRING = ",";
    public static final String SEMI_COLON_STRING = ";";
    public static final String BULLET_STRING = "• ";
    public static final String BULLET_WITHOUT_SPACE = "•";
    public static final String AMPERSAND = "&";
    public static final String COLON_SPACE = ": ";
    public static final String DOT = ".";
    public static final String QUESTION_MARK = "?";
    public static final String UNDERSCORE = "_";
    public static final String BACK_SLASH_STRING = "/";

    //Tracker
    public static final String NAME = "name=";

    // char constants
    public static final char SPACE_CHAR = ' ';
    public static final char ASTERISK_CHAR = '*';
    public static final String AT = "@";

    // currently used as part of a hack in PropertiesSearchResultsListFragment
    public static final String US_STRING = "US";

    public static final String UNITED_STATES_COUNTRY_CODE = "US";
    public static final String CANADA_COUNTRY_CODE = "CA";
    public static final String JAPAN_COUNTRY_CODE = "JP";
    public static final String FRANCE_COUNTRY_CODE = "FR";
    public static final String SPAIN_COUNTRY_CODE = "ES";
    public static final String GERMANY_COUNTRY_CODE = "DE";
    public static final String CHINA_COUNTRY_CODE = "CN";
    public static final String ARMENIA_COUNTRY_CODE = "AM";
    public static final String AUSTRIA_COUNTRY_CODE = "AT";
    public static final String BELARUS_COUNTRY_CODE = "BY";
    public static final String BELGIUM_COUNTRY_CODE = "BE";
    public static final String BOSNIA_HERZEGOVINA_COUNTRY_CODE = "HZ";
    public static final String CZECH_REPUBLIC_COUNTRY_CODE = "CZ";
    public static final String DENMARK_COUNTRY_CODE = "DK";
    public static final String ESTONIA_COUNTRY_CODE = "EE";
    public static final String GEORGIA_COUNTRY_CODE = "GE";
    public static final String GREECE_COUNTRY_CODE = "GR";
    public static final String HUNGARY_COUNTRY_CODE = "HU";
    public static final String IRELAND_COUNTRY_CODE = "IE";
    public static final String ITALY_COUNTRY_CODE = "IT";
    public static final String LITHUANIA_COUNTRY_CODE = "LT";
    public static final String MACEDONIA_COUNTRY_CODE = "MK";
    public static final String NETHERLANDS_COUNTRY_CODE = "NL";
    public static final String NORWAY_COUNTRY_CODE = "NO";
    public static final String POLAND_COUNTRY_CODE = "PL";
    public static final String PORTUGAL_COUNTRY_CODE = "PT";
    public static final String ROMANIA_COUNTRY_CODE = "RO";
    public static final String RUSSIAN_COUNTRY_CODE = "RU";
    public static final String SERBIA_COUNTRY_CODE = "RS";
    public static final String SWEDEN_COUNTRY_CODE = "SE";
    public static final String SWITZERLAND_COUNTRY_CODE = "CH";
    public static final String UNITED_KINGDOM_COUNTRY_CODE = "GB";
    public static final String KOREA_COUNTRY_CODE = "KR";

    //Contains the list of European countries
    public static final List<String> mEuropeCountryCodeList = Arrays.asList(
            StringConstants.ARMENIA_COUNTRY_CODE,
            StringConstants.AUSTRIA_COUNTRY_CODE,
            StringConstants.BELARUS_COUNTRY_CODE,
            StringConstants.BELGIUM_COUNTRY_CODE,
            StringConstants.BOSNIA_HERZEGOVINA_COUNTRY_CODE,
            StringConstants.CZECH_REPUBLIC_COUNTRY_CODE,
            StringConstants.DENMARK_COUNTRY_CODE,
            StringConstants.ESTONIA_COUNTRY_CODE,
            StringConstants.FRANCE_COUNTRY_CODE,
            StringConstants.GEORGIA_COUNTRY_CODE,
            StringConstants.GERMANY_COUNTRY_CODE,
            StringConstants.GREECE_COUNTRY_CODE,
            StringConstants.HUNGARY_COUNTRY_CODE,
            StringConstants.IRELAND_COUNTRY_CODE,
            StringConstants.ITALY_COUNTRY_CODE,
            StringConstants.LITHUANIA_COUNTRY_CODE,
            StringConstants.MACEDONIA_COUNTRY_CODE,
            StringConstants.NETHERLANDS_COUNTRY_CODE,
            StringConstants.NORWAY_COUNTRY_CODE,
            StringConstants.POLAND_COUNTRY_CODE,
            StringConstants.PORTUGAL_COUNTRY_CODE,
            StringConstants.ROMANIA_COUNTRY_CODE,
            StringConstants.RUSSIAN_COUNTRY_CODE,
            StringConstants.SERBIA_COUNTRY_CODE,
            StringConstants.SPAIN_COUNTRY_CODE,
            StringConstants.SWEDEN_COUNTRY_CODE,
            StringConstants.SWITZERLAND_COUNTRY_CODE,
            StringConstants.UNITED_KINGDOM_COUNTRY_CODE
    );

    public static final String RATE_TYPE_NONE = "";
    public static final String STRING_ANDROID = "Android";

    //Using for tracking
    public static final String WEEKDAYS_ONLY = "Weekdays Only";
    public static final String WEEKEND_ONLY = "Weekend Only";
    public static final String WEEKDAY_AND_WEEKEND_STAY = "Weekday and Weekend Stay";
    public static final String LOCATION = "Location";

    //Using for Date Format
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_REGEX = "[0-9]{4}-[0-9]{2}-[0-9]{2}";
    // DEEPLINK - Redemption rates link out.
    public static final String RESERVATION = "reservation";
    public static final String AVAILABILITY_SEARCH_MI = "availabilitySearch.mi";
    public static final String NUMBER_OF_ROOMS = "numberOfRooms";
    public static final String PROPERTY_CODE = "propertyCode";
    public static final String SCID = "scid";
    public static final String NUMBER_OF_GUESTS = "numberOfGuests";
    public static final String GROUP_CODE = "groupCode";
    public static final String CORPORATE_CODE = "corporateCode";
    public static final String IS_SEARCH = "isSearch";
    public static final String IS_RATE_CALENDAR = "isRateCalendar";
    public static final String USE_REWARDS_POINTS = "useRewardsPoints";
    public static final String TO_DATE = "toDate";
    public static final String CLUSTER_CODE = "clusterCode";
    public static final String PID = "pid";
    public static final String FROM_DATE = "fromDate";
    public static final String INCENTIVE_TYPE = "incentiveType";
    public static final String IS_FLEXIBLE_DATE_SEARCH = "isFlexibleDateSearchRateDisplay";
    public static final String INCENTIVE_TYPE_NUMBER = "incentiveType_Number";
    public static final String STOP_MOBI = "stop_mobi";
    public static final String FLEXIBLE_DATE_LOWEST_RATE_DATE = "flexibleDateLowestRateDate";
    public static final String FLEXIBLE_DATE_LOWEST_RATE_MONTH = "flexibleDateLowestRateMonth";

    public static final String STRING_PLUS_WITHOUT_SPACE = "+";

    /**
     * Following Email Regex accepts following characters: A-Z , a-z ,0-9 and special characters :
     * .,-,_ . White space is not accepted.
     * <p>
     * It supports general domains like .com,.gov.,.info,edu,and .co.in,
     */
    public static final String REGEX_EMAIL_ADDRESS = "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])";
    // REL Codes
    public static final String REL_CODE_PROPERTIES = "properties";

    //Trip Requests
    public static final String TRIPS_REQUEST_REWARDS_NUMBER = "rewards-number";
    public static final String TRIPS_REQUEST_STATUS = "status";

    // Push Notifications
    public static final String COMMUNICATIONS_PUSH_TYPE_CODE = "MRKT";

    /**
     * List of API Field constants - API sends these values while there is any error related to
     * business logic
     */
    public interface APIErrorReasonConstants {
        String REASON_FORCE_CHANGE_PASSWORD_WITHOUT_HURDLE = "force.change.password.without.hurdle";
        String REASON_FORCE_CHANGE_PASSWORD_WITH_HURDLE = "force.change.password.with.hurdle";
        String REASON_ADDED_DUPLICATE_CREDIT_CARD = "ccrd.tokenized.pan.duplicate";
        String REASON_ADDED_DUPLICATE_CREDIT_CARD_FREEDOMPAY = "ccrd.freedompay.token.duplicate";
        String REASON_PASSWORD_USERNAME_INVALID = "INVALID_PASSWORD_ERROR";

    }

    public static final String FRAUD_RISK_CHECK_QUERY_PARAM_VERSION = "3.1";
}
