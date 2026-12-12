package com.marriott.mrt.core.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

/**
 * Created by thug530 (Jack Hughes) on 7/7/16.
 */
public class LocaleToLanguageHeaderString {
    //
    private final static String GERMAN = "de";
    private final static String FRENCH = "fr";
    private final static String SIMPLIFIED_CHINESE_REGION_HANS = "Hans";
    private final static String TRADITIONAL_CHINESE_REGION_HANT = "Hant";
    private final static String TRADITIONAL_CHINESE_REGION_HK = "HK";
    private final static String TRADITIONAL_CHINESE_REGION_TW = "TW";
    private final static String TRADITIONAL_CHINESE_REGION_MO = "MO";
    private final static String CHINESE_MAINLAND = "zh_CN";
    private final static String CHINESE_OTHER = "zh_OTHER";
    private final static String SPANISH = "es";
    private final static String JAPANESE = "ja";
    private final static String KOREAN = "ko";
    private final static String ITALY = "it";

    //
    private final static String GERMAN_HEADER = "de-DE";
    private final static String FRENCH_HEADER = "fr-FR";
    private final static String CHINESE_HEADER_MAINLAND = "zh-CN";
    private final static String CHINESE_HEADER_OTHER = "en-US";
    private final static String SPANISH_HEADER = "es-ES";
    private final static String JAPANESE_HEADER = "ja-JP";
    private final static String KOREAN_HEADER = "ko-KR";
    private final static String ITALY_HEADER = "it-IT";

    //
    private final static String ENGLISH_US = "en-US";
    private final static String ENGLISH_GB = "en-GB";
    private final static String ENGLISH_AU = "en-AU";

    //
    private final static HashMap<String, String> map = new HashMap<>();
    private final static HashSet<String> englishHeaders = new HashSet<>();

    //
    static {
        map.put(GERMAN, GERMAN_HEADER);
        map.put(FRENCH, FRENCH_HEADER);
        map.put(CHINESE_MAINLAND, CHINESE_HEADER_MAINLAND);
        map.put(CHINESE_OTHER, CHINESE_HEADER_OTHER);
        map.put(SPANISH, SPANISH_HEADER);
        map.put(JAPANESE, JAPANESE_HEADER);
        map.put(KOREAN, KOREAN_HEADER);
        map.put(ITALY, ITALY_HEADER);

        englishHeaders.add(ENGLISH_US);
        englishHeaders.add(ENGLISH_GB);
        englishHeaders.add(ENGLISH_AU);
    }

    public static String getLanguageHeaderString(final Locale locale) {
        String headerString = null;
        final String language = locale.getLanguage();

        if (Locale.CHINA.getLanguage().equals(language)) {
            headerString = getRequestChineseHeader(locale);
        } else {
            headerString = map.get(language);
        }

        if (null == headerString) {
            headerString = locale.toString();
            headerString = headerString.replace('_', '-');
            if (!englishHeaders.contains(headerString)) {
                headerString = ENGLISH_US;
            }
        }

        return headerString;
    }

    /***
     * in order to distinguishing [Simplified Chinese] and [Traditional Chinese]。
     * the function [Locale.toLanguageTag()] will return a string which contains
     * 'Hant' or 'HK' or 'TW' or 'MO' when the language is Traditional Chinese, Simplified Chinese won't.
     * @param locale
     * @return zh-CN when set language is Simplified Chinese, return en-US for Traditional Chinese.
     */
    private static String getRequestChineseHeader(Locale locale) {
        String languageTag = locale.toLanguageTag();
        boolean isTraditionalChinese = !languageTag.contains(SIMPLIFIED_CHINESE_REGION_HANS) &&
                (languageTag.contains(TRADITIONAL_CHINESE_REGION_HANT) ||
                        languageTag.contains(TRADITIONAL_CHINESE_REGION_HK) ||
                        languageTag.contains(TRADITIONAL_CHINESE_REGION_TW) ||
                        languageTag.contains(TRADITIONAL_CHINESE_REGION_MO));
        return isTraditionalChinese ? map.get(CHINESE_OTHER) : map.get(CHINESE_MAINLAND);
    }
}
