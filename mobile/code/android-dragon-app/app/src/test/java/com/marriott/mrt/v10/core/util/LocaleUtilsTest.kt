package com.marriott.mrt.v10.core.util

import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import org.junit.Test
import java.util.Locale

class LocaleUtilsTest : MarriottBaseTest() {

    @Test
    fun `Confirm all Asia Pacific Country Codes`() {
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.AUSTRALIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.BANGLADESH_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.BHUTAN_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.CAMBODIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.FIJI_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.FRENCH_POLYNESIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.GUAM_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.HONG_KONG_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.INDIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.INDONESIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.JAPAN_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.MACAU_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.MALAYSIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.MALDIVES_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.NEPAL_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.NEW_CALEDONIA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.NEW_ZEALAND_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.PHILIPPINES_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.SINGAPORE_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.SRI_LANKA_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.TAIWAN_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.THAILAND_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.VIETNAM_COUNTRY_CODE).isTrue()
        LocaleUtils.isAsiaPacificLocal(LocaleUtils.WESTERN_SAMOA_COUNTRY_CODE).isTrue()
    }

    @Test
    fun `is US Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.US)
        LocaleUtils.isUSLocale().isTrue()
        LocaleUtils.isEnglishLocale().isTrue()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is UK Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.UK)
        LocaleUtils.isUKLocale().isTrue()
        LocaleUtils.isEnglishLocale().isTrue()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is KR Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.KOREA)
        LocaleUtils.isKRLocale().isTrue()
        LocaleUtils.isEnglishLocale().isFalse()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is JP Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.JAPAN)
        LocaleUtils.isJPLocale().isTrue()
        LocaleUtils.isEnglishLocale().isFalse()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is CN Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.CHINA)
        LocaleUtils.isCNLocale().isTrue()
        LocaleUtils.isEnglishLocale().isFalse()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is Mainland CN  Locale`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.SIMPLIFIED_CHINESE)
        LocaleUtils.isMainlandChinaLocale().isTrue()

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is get current country and current language`() {
        val originalLocale = Locale.getDefault()
        //set new default
        Locale.setDefault(Locale.JAPAN)
        LocaleUtils.getCurrentLocaleCountry() isEqualTo Locale.JAPAN.country
        LocaleUtils.getDeviceLanguage() isEqualTo Locale.JAPAN.language

        //reset to original locale
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `is Chinese Locale - CHINA`() {
        //given
        setupMockData(Locale.CHINA)

        //then
        LocaleUtils.isChineseLocale().isTrue()
    }

    @Test
    fun `is Chinese Locale - Chinese`() {
        //given
        setupMockData(Locale.CHINESE)

        //then
        LocaleUtils.isChineseLocale().isTrue()
    }

    @Test
    fun `given locale language as SIMPLIFIED_CHINESE then check whether selected language is SIMPLIFIED_CHINESE as true`() {
        //given
        setupMockData(Locale.SIMPLIFIED_CHINESE)

        //then
        LocaleUtils.isChineseLocale().isTrue()
    }

    @Test
    fun `is Chinese Locale - TRADITIONAL_CHINESE`() {
        //given
        setupMockData(Locale.TRADITIONAL_CHINESE)

        LocaleUtils.isChineseLocale().isTrue()
    }

    @Test
    fun `given local language when device language selected as SMPLIFIED CHINESE then check whether locale language is - SIMPLIFIED_CHINESE`() {
        //given
        setupMockData(Locale.SIMPLIFIED_CHINESE)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as US then check whether locale language is - US`() {
        //given
        setupMockData(Locale.US)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as UK then check whether locale language is - UK`() {
        //given
        setupMockData(Locale.UK)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as FRANCE then check whether locale language is - FRANCE`() {
        //given
        setupMockData(Locale.FRANCE)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as KOREA then check whether locale language is - KOREA`() {
        //given
        setupMockData(Locale.KOREA)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as JAPAN then check whether locale language is - JAPAN`() {
        //given
        setupMockData(Locale.JAPAN)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as GERMANY then check whether locale language is - GERMANY`() {
        //given
        setupMockData(Locale.GERMANY)

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as SPAINISH then check whether locale language is - SPAINISH`() {
        //given
        setupMockData(Locale("es", "ES"))

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    @Test
    fun `given local language when device language selected as SPAINISH with US  then check whether locale language is - SPAINISH with US `() {
        //given
        setupMockData(Locale("es", "US"))

        //then
        LocaleUtils.isLocaleLanguageSupported().isTrue()
    }

    private fun setupMockData(locale: Locale) {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedResources = mockk<Resources>(relaxed = true)
        val mockedConfig = mockk<Configuration>(relaxed = true)
        val mockedLocaleList = mockk<LocaleList>(relaxed = true)

        every { MainApplication.instance } returns mockedApp
        every { mockedApp.resources } returns mockedResources
        every { mockedResources.configuration } returns mockedConfig
        every { mockedConfig.locales } returns mockedLocaleList
        every {
            mockedLocaleList.get(any())
        } returns locale
    }
}
