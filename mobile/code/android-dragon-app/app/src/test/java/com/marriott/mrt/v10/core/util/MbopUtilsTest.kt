package com.marriott.mrt.v10.core.util

import android.net.Uri
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.offers.observeOffer
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class MbopUtilsTest : MarriottBaseTest() {

    private val offerRepository: OfferRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    @Before
    override fun setup() {
        super.setup()
        mockkStatic(Uri::class)
    }

    @After
    fun tearDownUriMocks() {
        unmockkStatic(Uri::class)
    }

    /**
     * Resolve the NPE: Parameter specified as non-null is null:
     * method com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isMarriottScheme
     */
    private fun stubUriParse(url: String, scheme: String) {
        val uriMock = mockk<Uri>()
        every { Uri.parse(url) } returns uriMock
        every { uriMock.scheme } returns scheme
    }

    @Test
    fun `handleMBOPOffer feature flag off`() {
        val utils = MbopUtils(
                offerRepository = offerRepository,
                bookingRepository = bookingRepository,
                featureFlagRepository = featureFlagRepository
        )

        val mockedLoader = mockk<(Boolean) -> Unit>()
        val mockedNavigation = mockk<(String, String) -> Unit>()
        val url = "marriottcn://mobile?fid=mbo&oid=OFF-76397"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)
        } returns false

        runTest {
            val result = utils.handleMBOPOffer(
                    url = url,
                    displayFullProgressLoaderEvent = mockedLoader,
                    navigateToOfferDetailsEvent = mockedNavigation
            )

            result isEqualTo null
            verify(exactly = 0) {
                mockedLoader.invoke(any())
            }

            verify(exactly = 0) {
                mockedNavigation.invoke(any(), any())
            }
        }
    }

    @Test
    fun `handleMBOPOffer feature flag on null offer in repository`() {
        val utils = MbopUtils(
                offerRepository = offerRepository,
                bookingRepository = bookingRepository,
                featureFlagRepository = featureFlagRepository
        )

        val mockedLoader = mockk<(Boolean) -> Unit>(relaxed = true)
        val mockedNavigation = mockk<(String, String) -> Unit>(relaxed = true)
        val mockedMRTModelState = mockk<MRTModelState<OfferModel>>()
        val url = "marriottcn://mobile?fid=mbo&oid=OFF-76397"
        stubUriParse(url, "marriottcn")
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)
        } returns true

        coEvery {
            offerRepository.getOfferById(any())
        } returns mockedMRTModelState

        every {
            mockedMRTModelState.observeOffer().filterTerminalValues()
        } returns flowOf(LoadingState.Error())

        runTest {
            val result = utils.handleMBOPOffer(
                    url = url,
                    displayFullProgressLoaderEvent = mockedLoader,
                    navigateToOfferDetailsEvent = mockedNavigation
            )

            result isEqualTo null
            verify(exactly = 1) {
                mockedLoader.invoke(true)
            }

            verify(exactly = 1) {
                mockedLoader.invoke(false)
            }

            verify(exactly = 0) {
                mockedNavigation.invoke(any(), any())
            }
        }
    }

        @Test
        fun `handleMBOPOffer feature flag on offer present in repository`() {
        val utils = MbopUtils(
                offerRepository = offerRepository,
                bookingRepository = bookingRepository,
                featureFlagRepository = featureFlagRepository
        )

        val mockedLoader = mockk<(Boolean) -> Unit>(relaxed = true)
        val mockedNavigation = mockk<(String, String) -> Unit>(relaxed = true)
        val mockedMRTModelState = mockk<MRTModelState<OfferModel>>()
        val url = "marriottcn://mobile?fid=mbo&oid=OFF-76397"
        stubUriParse(url, "marriottcn")
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)
        } returns true

        coEvery {
            offerRepository.getOfferById(any())
        } returns mockedMRTModelState

        val stubbedOffer = defaultData<OfferModel>()
        every {
            mockedMRTModelState.observeOffer().filterTerminalValues()
        } returns flowOf(LoadingState.Success(stubbedOffer))

        runTest {
            val result = utils.handleMBOPOffer(
                    url = url,
                    displayFullProgressLoaderEvent = mockedLoader,
                    navigateToOfferDetailsEvent = mockedNavigation
            )

            result isEqualTo stubbedOffer
            verify(exactly = 1) {
                mockedLoader.invoke(true)
            }

            verify(exactly = 1) {
                mockedLoader.invoke(false)
            }

            verify(exactly = 1) {
                mockedNavigation.invoke(any(), any())
            }

            coVerify {
                bookingRepository.clearBooking()
            }
        }
    }

    @Test
    fun `Convert Web URL to DeepLink`() {
        val utils = MbopUtils(
                offerRepository = offerRepository,
                bookingRepository = bookingRepository,
                featureFlagRepository = featureFlagRepository
        )

        val preLink = "https://www.marriott.com/offers/save-on-a-staycation-in-the-us-and-canada-1355589?ct=Asheville&st=NC&cn=US"
        stubUriParse(preLink, "https")
        val result = utils.convertWebUrlToDeepLink(preLink)
        result isEqualTo "marriottcn://mobile?fid=mbo&oid=1355589&ct=Asheville&st=NC&cn=US"
    }

}
