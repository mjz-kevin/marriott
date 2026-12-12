package com.marriott.mrt.v10.core.persistence.models.config

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelCode
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class ConfigWelcomeGiftTest : MarriottBaseTest() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    /**
     * Units for welcome gift benefit key generation logic.
     * @see [generateWelcomeGiftBenefitKey]
     */

    @Test
    fun `Verify welcome gift benefit key contains 3 segments`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = true
        )

        result.split("_").size isEqualTo 3
    }

    @Test
    fun `Verify brandId is first segment of welcome gift benefit key`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = true
        )

        // brand ID should be first segment of the key
        result.split("_").first() isEqualTo BrandConstants.BRAND_AR
    }

    @Test
    fun `Given the member level is gold, then correct level code is second segment of key`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = true
        )

        // Gold member level should be second segment of the key
        result.split("_")[1] isEqualTo "Gold"
    }

    @Test
    fun `Given the member level is platinum, then correct level code is second segment of key`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.PLATINUM,
                isResort = true
        )

        // Platinum member level should be second segment of the key
        result.split("_")[1] isEqualTo "Platinum"
    }

    @Test
    fun `Given the property is a resort, then resort tag should be last segment of key`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = true
        )

        // resort tag should be last segment of the key
        result.split("_").last() isEqualTo "Resort"
    }

    @Test
    fun `Given the property is a NOT resort, then non resort tag should be last segment of key`() {
        val result = generateWelcomeGiftBenefitKey(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = false
        )

        // non resort tag should be last segment of the key
        result.split("_").last() isEqualTo "NonResort"
    }

    /**
     * Units for welcome gift message logic.
     * @see [getMobileNativeAppEliteBenefitCheckInWelcomeMessageV2]
     */

    @Test
    fun `Given gold member is eligible for welcome gift of 250 points, then correct welcome gift message is returned`() {
        every {
            contentResolver.getStringArray(R.array.config_locale_codes)
        } returns arrayOf("_en", "")

        val configModel = FakeModels.configModel(
                welcomeGiftMessagesV2 = WelcomeGiftMessages(
                        welcomeGiftMessageKeys = mapOf("AR_Gold_NonResort" to "Benefits250"),
                        welcomeGiftMessageStrings = mapOf(
                                "Benefits250" to "Enjoy a welcome gift of 250 points."
                        )
                )
        )

        val result = configModel.getWelcomeGiftMessage(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.GOLD,
                isResort = false,
                isDomestic = false,
                contentResolver = contentResolver,
                isWelcomeGiftMessageV2Enabled = true
        )
        result isEqualTo "Enjoy a welcome gift of 250 points."
    }

    @Test
    fun `Given platinum member is eligible for welcome gift of 500 points or a food and beverage offering, then correct welcome gift message is returned`() {
        every {
            contentResolver.getStringArray(R.array.config_locale_codes)
        } returns arrayOf("_en", "")

        val configModel = FakeModels.configModel(
                welcomeGiftMessagesV2 = WelcomeGiftMessages(
                        welcomeGiftMessageKeys = mapOf("AR_Platinum_NonResort" to "Benefits500FB"),
                        welcomeGiftMessageStrings = mapOf(
                                "Benefits500FB" to "Enjoy a welcome gift of 500 points or a food and beverage offering. If you prefer the food and beverage offering, let us know when you arrive."
                        )
                )
        )

        val result = configModel.getWelcomeGiftMessage(
                brandId = BrandConstants.BRAND_AR,
                currentLevelCode = LevelCode.PLATINUM,
                isResort = false,
                isDomestic = false,
                contentResolver = contentResolver,
                isWelcomeGiftMessageV2Enabled = true
        )
        result isEqualTo "Enjoy a welcome gift of 500 points or a food and beverage offering. If you prefer the food and beverage offering, let us know when you arrive."
    }
}
