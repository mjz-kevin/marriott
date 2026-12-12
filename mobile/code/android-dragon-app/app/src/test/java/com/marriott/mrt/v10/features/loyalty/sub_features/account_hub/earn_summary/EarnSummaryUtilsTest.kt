package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_summary

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils.EarnSummaryUtils
import org.junit.Test
import java.util.Calendar
import java.util.Date

class EarnSummaryUtilsTest : MarriottBaseTest() {

    @Test
    fun `given brand code when calculate num of nights of two nights expect two nights`() {
        // given
        val brandCode = "DD"
        val numOfNights = 2
        val expected = 2
        val startDate = Date()
        val endDate = getEndDate(startDate, numOfNights)

        // when
        val result = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate,
                endDate = endDate,
                brandCode = brandCode,
                limitedBrands = getLimitedBrands()
        )

        // then
        result.isEqualTo(expected)
    }

    @Test
    fun `given brand code when calculate num of nights of one night expect one night`() {
        // given
        val brandCode = "DD"
        val numOfNights = 1
        val expected = 1
        val startDate = Date()
        val endDate = getEndDate(startDate, numOfNights)

        // when
        val result = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate,
                endDate = endDate,
                brandCode = brandCode,
                limitedBrands = getLimitedBrands()
        )

        // then
        result.isEqualTo(expected)
    }

    @Test
    fun `given limited brand code when calculate num of nights of two nights expect one night`() {
        // given
        val brandCode = "AA"
        val numOfNights = 2
        val expected = 1
        val startDate = Date()
        val endDate = getEndDate(startDate, numOfNights)

        // when
        val result = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate,
                endDate = endDate,
                brandCode = brandCode,
                limitedBrands = getLimitedBrands()
        )

        // then
        result.isEqualTo(expected)
    }

    @Test
    fun `given limited brand code when calculate num of nights of one night expect zero nights`() {
        // given
        val brandCode = "AA"
        val numOfNights = 1
        val expected = 0
        val startDate = Date()
        val endDate = getEndDate(startDate, numOfNights)

        // when
        val result = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate,
                endDate = endDate,
                brandCode = brandCode,
                limitedBrands = getLimitedBrands()
        )

        // then
        result.isEqualTo(expected)
    }

    @Test
    fun `given limited brand code when calculate num of nights of three nights expect one and a half night`() {
        // given
        val brandCode = "AA"
        val numOfNights = 3
        val expected = 1
        val startDate = Date()
        val endDate = getEndDate(startDate, numOfNights)

        // when
        val result = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate,
                endDate = endDate,
                brandCode = brandCode,
                limitedBrands = getLimitedBrands()
        )

        // then
        result.isEqualTo(expected)
    }

    @Test
    fun `given past trip is not null when getEarnSummaryInfo is called then value returned should be empty`() {
        //given
        val pastDetails = defaultData<AccountActivityDetails>().copy(
                _startDate = 123456789,
                _postDate = 234567890,
                propertyId = "PropId"
        )
        //when
        val earnSummaryInfo = EarnSummaryUtils.getEarnSummaryInfo(pastDetails)
        //then
        earnSummaryInfo isEqualTo "PropId:123456789:234567890"
    }

    @Test
    fun `given past trip is null when getEarnSummaryInfo is called then value returned should be empty`() {
        //given
        val pastDetails: AccountActivityDetails? = null
        //when
        val earnSummaryInfo = EarnSummaryUtils.getEarnSummaryInfo(pastDetails)
        //then
        earnSummaryInfo isEqualTo ""
    }

    private fun getLimitedBrands(): List<EarnSummaryEncLimitedBrand> = listOf(
            EarnSummaryEncLimitedBrand(
                    "AA",
                    2
            ),
            EarnSummaryEncLimitedBrand(
                    "BB",
                    2
            ),
            EarnSummaryEncLimitedBrand(
                    "CC",
                    2
            )
    )

    private fun getEndDate(startDate: Date, numOfNights: Int): Date {
        return with(startDate) {
            val cal = Calendar.getInstance()
            cal.time = this
            cal.add(Calendar.DATE, numOfNights)
            cal.time
        }
    }
}
