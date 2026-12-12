package com.marriott.mrt.v10.core.repositories.great_landing

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.v3.services.first_copy.FirstCopyService
import com.marriott.mrt.core.network.v3.services.first_copy.response.FirstCopyResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.FirstCopyAnalytics
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class GreatLandingJoinBuilderTest : MarriottBaseBuilderTest<GreatLandingJoinBuilder>() {

    private val contentResolver = mockk<MRTContentResolver>()
    private val featureFlagRepository = mockk<FeatureFlagRepository>()
    private val copyAnalytics = mockk<FirstCopyAnalytics>(relaxed = true)
    private val endpoint = mockk<RetrofitEndpoint>()
    private val glService = mockk<FirstCopyService>()

    override fun builderProvider() = GreatLandingJoinBuilder(
            mrtContentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            firstCopyAnalytics = copyAnalytics,
            glEndpoint = endpoint,
    )

    @Test
    fun `given feature flag is disabled and locale is CN then return success immediately`() {
        setupEligibility(featureFlagEnabled = false)
        setupBuilder()

        runTest {
            val result = builder.build(
                    communicationPreferences = emptyList(),
                    countryCode = "CN",
                    emailAddress = "email@email.com",
                    givenName = "first",
                    phone = "17039060493",
                    postalCode = "22153",
                    surname = "last",
            )

            result.verifySuccess()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given feature flag is enabled but locale is not CN then return success immediately`() {
        setupEligibility(cnLocale = false)
        setupBuilder()

        runTest {
            val result = builder.build(
                    communicationPreferences = emptyList(),
                    countryCode = "CN",
                    emailAddress = "email@email.com",
                    givenName = "first",
                    phone = "17039060493",
                    postalCode = "22153",
                    surname = "last",
            )

            result.verifySuccess()

            coVerify(exactly = 0) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given great landing eligible when communication prefs are not empty then return success`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()

        val commPrefs = EnrollmentCommunicationPreference(
                optIn = true.toOptional(),
                type = LookupInput(code = "code").toOptional()
        )
        runTest {
            val result = builder.build(
                    communicationPreferences = listOf(commPrefs),
                    countryCode = "CN",
                    emailAddress = "email@email.com",
                    givenName = "first",
                    phone = "17039060493",
                    postalCode = "22153",
                    surname = "last",
            )

            result.verifySuccess()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }

        }
    }

    @Test
    fun `given great landing eligible when communication prefs are empty then return success`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse()

        runTest {
            val result = builder.build(
                    communicationPreferences = emptyList(),
                    countryCode = "CN",
                    emailAddress = "email@email.com",
                    givenName = "first",
                    phone = "17039060493",
                    postalCode = "22153",
                    surname = "last",
            )

            result.verifySuccess()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    @Test
    fun `given great landing eligible when communication prefs are empty then return failure`() {
        setupEligibility()
        setupBuilder()
        setupApiResponse(success = false)
        every { contentResolver.getString(any()) } returns "error message"

        runTest {
            val result = builder.build(
                    communicationPreferences = emptyList(),
                    countryCode = "CN",
                    emailAddress = "email@email.com",
                    givenName = "first",
                    phone = "17039060493",
                    postalCode = "22153",
                    surname = "last",
            )

            result.verifyFailure()

            coVerify(exactly = 1) {
                endpoint.service<FirstCopyService>()
            }

            verify(exactly = 0) {
                copyAnalytics.trackFirstCopyAPISuccess(any())
            }

            verify(exactly = 1) {
                copyAnalytics.trackFirstCopyAPIError(
                        pageName = any(),
                        url = any(),
                        errorCode = any(),
                        message = any()
                )
            }
        }
    }

    private fun setupEligibility(
            featureFlagEnabled: Boolean = true,
            cnLocale: Boolean = true
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CHINA_FIRST_COPY_JOIN
            )
        } returns featureFlagEnabled

        mockkObject(LocaleUtils)
        every { LocaleUtils.isMainlandChinaLocale() } returns cnLocale
    }

    private fun setupApiResponse(success: Boolean = true) {
        coEvery { endpoint.service<FirstCopyService>() } returns glService
        if (success) {
            coEvery { glService.postFirstCopyConsumer(any()) } returns FirstCopyResponse(
                    documentId = "someid"
            )
        } else {
            coEvery { glService.postFirstCopyConsumer(any()) } throws HttpException(
                    Response.error<FirstCopyResponse>(400, mockk<ResponseBody>(relaxed = true))
            )
        }

    }
}
