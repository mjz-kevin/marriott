package com.marriott.mrt.v10.core.networking.dem

import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.edge.identity.AuthenticatedState
import com.adobe.marketing.mobile.edge.identity.Identity
import com.adobe.marketing.mobile.edge.identity.IdentityMap
import com.adobe.marketing.mobile.optimize.DecisionScope
import com.adobe.marketing.mobile.optimize.Offer
import com.adobe.marketing.mobile.optimize.Optimize
import com.adobe.marketing.mobile.optimize.OptimizeProposition
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEmptyString
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Locale
import kotlin.math.min
import kotlin.random.Random

class AdobeTargetEdgeBridgeTest : MarriottBaseTest() {

    private val authManager = mockk<AuthManager>()
    private val debugRepository = mockk<DebugRepository>()
    private val mockedOffer = mockk<Offer>()
    private val mockedOptimizeProp = mockk<OptimizeProposition>()
    private val adobeBridge by lazy {
        AdobeTargetEdgeBridge(authManager, debugRepository)
    }
    private val capturedContentCallback =
            slot<AdobeCallbackWithError<Map<DecisionScope, OptimizeProposition>>>()

    private val capturedIdentity = slot<IdentityMap>()
    private val capturedDecisionScope = slot<List<DecisionScope>>()

    override fun setup() {
        super.setup()
        mockkObject(LocaleManager)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US

        mockkStatic(Identity::class)
        every { Identity.updateIdentities(capture(capturedIdentity)) } just Runs

        mockkStatic(Optimize::class)
        every { Optimize.clearCachedPropositions() } just Runs
        every {
            Optimize.getPropositions(
                    capture(capturedDecisionScope), capture(capturedContentCallback)
            )
        } just Runs
        every {
            Optimize.updatePropositions(
                    capture(capturedDecisionScope), any(), any()
            )
        } just Runs

        every { debugRepository.isDebugMenuEnabled } returns MutableStateFlow(false)
        every { mockedOffer.content } returns "fake content"
        every { mockedOffer.displayed() } just runs
        every { mockedOptimizeProp.offers } returns listOf(mockedOffer)
    }

    @Test
    fun `given empty dem parameters then return no content from edge`() {
        runTest {
            val result = adobeBridge.getContentFromTarget(demParameters = generateDEMParams(0))
            result.size isEqualTo 0
            verify(exactly = 0) { Identity.updateIdentities(any()) }
        }
    }

    @Test
    fun `given single dem parameter and user is signed in then return single item from edge`() {
        runTest {
            every { authManager.customerId } returns "customerId"

            val demParameters = generateDEMParams(1)
            val deferred = async(Dispatchers.IO) {
                adobeBridge.getContentFromTarget(demParameters = demParameters)
            }

            while (!capturedDecisionScope.isCaptured || !capturedContentCallback.isCaptured) {
                delay(10)
            }
            //call the adobe callback and provide it some stubbed propositions
            capturedContentCallback.captured.call(
                    capturedDecisionScope.captured.createStubbedResponse()
            )
            val result = deferred.await()

            verify { Optimize.updatePropositions(any(), any(), any()) }

            //verify identity was set
            capturedIdentity.captured.getIdentityItemsForNamespace(
                    AdobeTargetEdgeBridge.NAMESPACE
            )[0].authenticatedState isEqualTo AuthenticatedState.AUTHENTICATED

            result.size isEqualTo 1
            result.toList()[0].second!!.isNotEmptyString()

        }
    }

    @Test
    fun `given 5 dem parameters and user is not signed in, and only 3 return, then 3 items get returned with a finish`() {
        runTest {
            every { authManager.customerId } returns null

            val demParameters = generateDEMParams(5)
            val deferred = async(Dispatchers.IO) {
                adobeBridge.getContentFromTarget(demParameters = demParameters)
            }

            while (!capturedDecisionScope.isCaptured || !capturedContentCallback.isCaptured) {
                delay(10)
            }
            //call the adobe callback and provide it some stubbed propositions
            capturedContentCallback.captured.call(
                    capturedDecisionScope.captured.createStubbedResponse(3)
            )

            //wait for everything to complete
            val result = deferred.await()
            verify { Optimize.updatePropositions(any(), any(), any()) }

            //verify identity was not set
            capturedIdentity.captured.getIdentityItemsForNamespace(
                    AdobeTargetEdgeBridge.NAMESPACE
            ).size isEqualTo 0

            result.toList().run {
                size isEqualTo 5
                this[0].second isEqualTo "fake content"
                this[1].second isEqualTo "fake content"
                this[2].second isEqualTo "fake content"
                this[3].second isEqualTo null
                this[4].second isEqualTo null
            }
        }
    }

    @Test
    fun `given 6 dem parameters and user is not signed in, and only  return, then 2 items get returned after a timeout`() {
        runTest {
            every { authManager.customerId } returns null

            val demParameters = generateDEMParams(6)
            val deferred = async(Dispatchers.IO) {
                adobeBridge.getContentFromTarget(demParameters = demParameters)
            }

            while (!capturedDecisionScope.isCaptured || !capturedContentCallback.isCaptured) {
                delay(10)
            }
            //call the adobe callback and provide it some stubbed propositions
            capturedContentCallback.captured.call(
                    capturedDecisionScope.captured.createStubbedResponse(2)
            )

            //wait for everything to complete
            val result = deferred.await()
            verify { Optimize.updatePropositions(any(), any(), any()) }

            //verify identity was not set
            capturedIdentity.captured.getIdentityItemsForNamespace(
                    AdobeTargetEdgeBridge.NAMESPACE
            ).size isEqualTo 0

            result.toList().run {
                size isEqualTo 6
                this[0].second isEqualTo "fake content"
                this[1].second isEqualTo "fake content"
                this[2].second isEqualTo null
                this[3].second isEqualTo null
                this[4].second isEqualTo null
            }
        }
    }

    @Test
    fun `given 40 dem items and user is signed in, ensure batches of 30 and 10 trigger and then 40 items are returned`() {
        runTest {
            val requestedContentSize = 40
            every { authManager.customerId } returns "customerId"

            every { Optimize.getPropositions(any(), any()) } answers {
                (secondArg() as AdobeCallbackWithError<Map<DecisionScope, OptimizeProposition>>).call(
                        capturedDecisionScope.captured.createStubbedResponse(requestedContentSize)
                )
            }
            //wait for everything to complete
            val result = adobeBridge.getContentFromTarget(
                    demParameters = generateUniqueDEMParams(requestedContentSize)
            )
            verify(exactly = 2) { Optimize.updatePropositions(any(), any(), any()) }
            verify(exactly = 2) { Optimize.getPropositions(any(), any()) }
            result.size isEqualTo requestedContentSize
            //verify identity was set
            capturedIdentity.captured.getIdentityItemsForNamespace(
                    AdobeTargetEdgeBridge.NAMESPACE
            )[0].authenticatedState isEqualTo AuthenticatedState.AUTHENTICATED
        }
    }

    @Test
    fun `given 5 feature flag entries return 5 feature flag entries`() {
        runTest {
            every { authManager.customerId } returns null

            val featureFlagRequest = listOf(
                    FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE,
                    FeatureFlagEntry.BRANCH_DEEP_LINK,
                    FeatureFlagEntry.MBOP_FEATURE,
                    FeatureFlagEntry.REUNIFY_FLAG,
                    FeatureFlagEntry.CATEGORY_SEARCH_FEATURE,
            )
            val deferred = async(Dispatchers.IO) {
                adobeBridge.getFeatureFlagsFromTarget(featureFlagEntries = featureFlagRequest)
            }

            while (!capturedDecisionScope.isCaptured || !capturedContentCallback.isCaptured) {
                delay(10)
            }
            //call the adobe callback and provide it some stubbed propositions
            capturedContentCallback.captured.call(
                    capturedDecisionScope.captured.createStubbedResponse(5)
            )

            //wait for everything to complete
            val result = deferred.await()
            verify { Optimize.updatePropositions(any(), any(), any()) }

            //verify identity was not set
            capturedIdentity.captured.getIdentityItemsForNamespace(
                    AdobeTargetEdgeBridge.NAMESPACE
            ).size isEqualTo 0

            result.toList().run {
                size isEqualTo 5
                this[0].second isEqualTo "fake content"
                this[1].second isEqualTo "fake content"
                this[2].second isEqualTo "fake content"
                this[3].second isEqualTo "fake content"
                this[4].second isEqualTo "fake content"

                this[0].first isEqualTo FeatureFlagEntry.ALLIANZ_TRIP_INSURANCE.targetFlagName
                this[1].first isEqualTo FeatureFlagEntry.BRANCH_DEEP_LINK.targetFlagName
                this[2].first isEqualTo FeatureFlagEntry.MBOP_FEATURE.targetFlagName
                this[3].first isEqualTo FeatureFlagEntry.REUNIFY_FLAG.targetFlagName
                this[4].first isEqualTo FeatureFlagEntry.CATEGORY_SEARCH_FEATURE.targetFlagName
            }
        }
    }

    private fun List<DecisionScope>.createStubbedResponse(
            maxSize: Int = Integer.MAX_VALUE
    ): Map<DecisionScope, OptimizeProposition> {
        val responses = mutableMapOf<DecisionScope, OptimizeProposition>()

        for (i in 0..<min(size, maxSize)) {
            responses[this[i]] = mockedOptimizeProp
        }

        return responses
    }

    private fun generateDEMParams(count: Int): List<DEMParameter> {
        val allMBoxes = mutableListOf<Any>().apply { addAll(mBoxes) }

        val params = mutableListOf<DEMParameter>()
        repeat(count) {
            if (allMBoxes.isEmpty()) {
                // If we exhausted all unique mBoxes, refill from the original list to allow reuse
                allMBoxes.addAll(mBoxes)
            }
            val pos = Random.nextInt(allMBoxes.size)
            val mBox = allMBoxes[pos]
            allMBoxes.removeAt(pos)

            val param = DEMParameter.Builder().apply {
                when (mBox) {
                    is TargetMbox.Home -> setMbox(mBox)
                    is TargetMbox.Booking -> setMbox(mBox)
                    is TargetMbox.MyAccount -> setMbox(mBox)
                    is TargetMbox.Trips -> setMbox(mBox)
                }
                addTargetProperty("prop", 2)
            }.build()

            params.add(param)

        }

        return params
    }

    private fun generateUniqueDEMParams(count: Int): List<DEMParameter> {
        return (0..<count).map { index ->
            DEMParameter.Builder()
                    .setMbox("unique_mbox_$index")
                    .addTargetProperty("prop", 2)
                    .build()
        }
    }

    private val mBoxes = listOf(
            TargetMbox.Home.TARGET_KEY_HOME_HERO,
            TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD,
            TargetMbox.Home.TARGET_KEY_HOME_DESTINATION,
            TargetMbox.Home.TARGET_KEY_HOME_FNB,
            TargetMbox.Home.TARGET_KEY_HOME_PROMOTION_EXPLORE,
            TargetMbox.Home.TARGET_KEY_HOME_RECOMMEND_FOR_YOU,
            TargetMbox.Home.TARGET_KEY_HOME_FLEXIBLE_LINEUP,
            TargetMbox.Home.TARGET_KEY_HOME_CATEGORY_SEARCH,
            TargetMbox.Booking.BOOKING_OFFERS,
            TargetMbox.Booking.BOOKING_FEATURED_DESTINATION,
            TargetMbox.Booking.BOOKING_PROMOTIONS_EXPLORE,
            TargetMbox.Booking.BOOKING_LUXURY,
            TargetMbox.Booking.BOOKING_PREMIUM,
            TargetMbox.Booking.BOOKING_SELECT,
            TargetMbox.Booking.BOOKING_MIDSCALE,
            TargetMbox.Booking.BOOKING_LONGER_STAYS,
            TargetMbox.Booking.REVIEW_RESERVATION_CREDIT_CARD,
            TargetMbox.MyAccount.AMB_ACCOUNT_SUPPORT_NUMBER,
            TargetMbox.MyAccount.MY_ACCOUNT_WELCOME_TO_THE_PROGRAM,
            TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_OFFER,
            TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_ACTIVATION,
            TargetMbox.Trips.RESERVATION_DETAILS_SMB_RESERVATION,
            TargetMbox.Trips.STAY_DETAILS_SHOPPING,
            TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT,
    )
}
