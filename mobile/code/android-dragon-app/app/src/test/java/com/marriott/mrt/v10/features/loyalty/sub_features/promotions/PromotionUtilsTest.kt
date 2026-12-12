package com.marriott.mrt.v10.features.loyalty.sub_features.promotions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import org.junit.Test

class PromotionUtilsTest : MarriottBaseTest() {

    @Test
    fun `when promo is q4 emirates expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "EYWR",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is future q4 emirates expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "EYWR2",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is BL22 expect show bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "BL22",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is ET23 expect show bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "ET23",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is taste of gold expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "SRG",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is future taste of gold expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "SRG1",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is TR23 expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "TR23",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is SN24 expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "SN24",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is CK24 expect hide bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "CK24",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is not taste of gold AND not TR23 expect show bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "RND",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is normal offer expect show bonus ENC`() {
        val promo = PromotionsModel(
                promotionId = "NGU",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowBonusEliteNightCredits(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is taste of gold expect hide bonus points`() {
        val promo = PromotionsModel(
                promotionId = "SRG",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldHideBonusPoints(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is future taste of gold expect hide bonus points`() {
        val promo = PromotionsModel(
                promotionId = "SRG1",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldHideBonusPoints(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is q4 emirates expect hide bonus points`() {
        val promo = PromotionsModel(
                promotionId = "EYWR",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldHideBonusPoints(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is future q4 emirates expect hide bonus points`() {
        val promo = PromotionsModel(
                promotionId = "EYWR1",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldHideBonusPoints(promo.promotionId).isTrue()
    }

    @Test
    fun `when promo is normal offer expect show bonus points`() {
        val promo = PromotionsModel(
                promotionId = "NGU",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldHideBonusPoints(promo.promotionId).isFalse()
    }

    @Test
    fun `when promo is q4 emirates expect hide promotion details description`() {
        val promo = PromotionsModel(
                promotionId = "EYWR",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowPromotionDetailsDescription(promo).isFalse()
    }

    @Test
    fun `when promo is future q4 emirates expect hide promotion details description`() {
        val promo = PromotionsModel(
                promotionId = "EYWR1",
                customerId = "",
                promotionState = ""
        )

        PromotionUtils.shouldShowPromotionDetailsDescription(promo).isFalse()
    }

    @Test
    fun `when promo description is blank expect hide promotion details description`() {
        val promo = PromotionsModel(
                promotionId = "NGU",
                customerId = "",
                promotionState = "",
                description = ""
        )

        PromotionUtils.shouldShowPromotionDetailsDescription(promo).isFalse()
    }

    @Test
    fun `when promo description is NOT blank expect show promotion details description`() {
        val promo = PromotionsModel(
                promotionId = "NGU",
                customerId = "",
                promotionState = "",
                description = "lorem"
        )

        PromotionUtils.shouldShowPromotionDetailsDescription(promo).isTrue()
    }
}
