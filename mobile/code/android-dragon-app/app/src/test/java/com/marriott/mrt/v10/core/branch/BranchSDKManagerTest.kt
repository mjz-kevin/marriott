package com.marriott.mrt.v10.core.branch

import android.net.Uri
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import io.branch.indexing.BranchUniversalObject
import io.branch.referral.Branch
import io.branch.referral.Branch.InitSessionBuilder
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.BranchEvent
import io.branch.referral.util.BranchEvent.BranchLogEventCallback
import io.branch.referral.util.LinkProperties
import io.mockk.OfTypeMatcher
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkConstructor
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.json.JSONObject
import org.junit.Test
import java.util.Date

class BranchSDKManagerTest : MarriottBaseTest() {

    val authManager = mockk<AuthManager>(relaxed = true)
    private val debugRepository = mockk<DebugRepository>(relaxed = true)
    private val okHttpClient = mockk<OkHttpClient>(relaxed = true)

    override fun setup() {
        super.setup()
        mockkStatic(Branch::class)
        mockkStatic(MainApplication::class)
        MainApplication.instance = mockk(relaxed = true)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkStatic(Branch::class)
        unmockkStatic(MainApplication::class)
    }

    @Test
    fun `Test Initialize method`() {
        val branch = mockk<Branch>(relaxed = true)
        every { Branch.getAutoInstance(any()) } returns branch
        every { Branch.getInstance() } returns branch
        every { authManager.customerIdFlow } returns flowOf("customer_id")
        val branchSDKManager = createBranchManagerObject()
        runTest {
            branchSDKManager.initialize()
            delay(10)
            verify {
                Branch.getAutoInstance(any())
                branch.setRequestMetadata(any(), any())
            }
        }
    }

    @Test
    fun `Test setRequestMetaData method if Branch is not null`() {
        val branch = mockk<Branch>(relaxed = true)
        every { Branch.getInstance() } returns branch
        val branchSDKManager = createBranchManagerObject()
        branchSDKManager.setRequestMetaData("key", "value")
        verify {
            branch.setRequestMetadata("key", "value")
        }
    }

    @Test
    fun `Test setRequestMetaData method if Branch is  null`() {
        val branch = mockk<Branch>(relaxed = true)
        every { Branch.getInstance() } returns null
        val branchSDKManager = createBranchManagerObject()
        branchSDKManager.setRequestMetaData("key", "value")
        verify(exactly = 0) {
            branch.setRequestMetadata("key", "value")
        }
    }

    @Test
    fun `Test onDeeplinkCall method`() {
        val sessionBuilder = mockk<InitSessionBuilder>(relaxed = true)
        val callback = slot<Branch.BranchReferralInitListener>()
        every { Branch.sessionBuilder(any()) } returns sessionBuilder
        every { sessionBuilder.withCallback(capture(callback)) } returns sessionBuilder
        every { sessionBuilder.withData(any()) } returns sessionBuilder
        every { sessionBuilder.init() } returns Unit
        val deeplinkUri = Uri.parse("https://marriott.test-app.link/X7vlqzMfbZ")
        val result = JSONObject()
        result.put("key", "value")
        val branchSDKManager = createBranchManagerObject()
        branchSDKManager.onDeepLinkCall(deeplinkUri, mockk(relaxed = true)) { value, error ->
            assert(value == result)
            assert(error == null)
        }
        callback.captured.onInitFinished(result, null)
    }

    @Test
    fun `Test logBranchEvent method when Success`() {
        val callback = slot<BranchLogEventCallback>()
        mockkStatic(TLogger::class)
        mockkConstructor(BranchEvent::class)
        every {
            constructedWith<BranchEvent>(
                    OfTypeMatcher<BRANCH_STANDARD_EVENT>(BRANCH_STANDARD_EVENT::class)
            ).logEvent(any(), capture(callback))
        } returns true
        val branchSDKManager = createBranchManagerObject()
        val call = slot<BranchEvent.() -> Unit>()
        call.captured = { call.isCaptured = true }
        branchSDKManager.logBranchEvent(BRANCH_STANDARD_EVENT.PURCHASE, call.captured)
        callback.captured.onSuccess(200)
        verify {
            assert(call.isCaptured)
            TLogger.d(any(), any())
        }

    }

    @Test
    fun `Test logBranchEvent method when failed`() {
        val callback = slot<BranchLogEventCallback>()
        mockkObject(CrashReporter)
        mockkStatic(TLogger::class)
        mockkConstructor(BranchEvent::class)
        every {
            constructedWith<BranchEvent>(
                    OfTypeMatcher<BRANCH_STANDARD_EVENT>(BRANCH_STANDARD_EVENT::class)
            ).logEvent(any(), capture(callback))
        } returns true
        val branchSDKManager = createBranchManagerObject()
        val call = slot<BranchEvent.() -> Unit>()
        call.captured = { call.isCaptured = true }
        branchSDKManager.logBranchEvent(BRANCH_STANDARD_EVENT.PURCHASE, call.captured)
        callback.captured.onFailure(Exception("exception"))
        verify {
            assert(call.isCaptured)
            TLogger.e(any(), any(), any())
        }
        verify {
            CrashReporter.logWarning(title = any<String>(), message = any<String>())
        }
        unmockkStatic(TLogger::class)
        unmockkObject(CrashReporter)
    }

    @Test
    fun `Test Disabled Branch Tracking`() {
        val branch = mockk<Branch>(relaxed = true)
        every { Branch.getInstance() } returns branch
        val branchSDKManager = createBranchManagerObject()
        branchSDKManager.disableBranchTracking()
        verify {
            branch.disableTracking(true)
        }
    }

    @Test
    fun `Test enabled Branch Tracking`() {
        val branch = mockk<Branch>(relaxed = true)
        every { Branch.getInstance() } returns branch
        val branchSDKManager = createBranchManagerObject()
        branchSDKManager.enableBranchTracking()
        verify {
            branch.disableTracking(false)
        }
    }

    private fun createBranchManagerObject() = BranchSDKManager(authManager, debugRepository, okHttpClient, testScope)

    @Test
    fun `Test Generate Branch Deeplink method`() {
        val sampleLink = "https://marriott.test-app.link/X7vlqzMfbZ"
        mockkConstructor(BranchUniversalObject::class)
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(
                    any(), any(), any()
            )
        } answers {
            lastArg<Branch.BranchLinkCreateListener>().onLinkCreate(sampleLink, null)
        }
        mockkConstructor(LinkProperties::class)
        every { anyConstructed<LinkProperties>().setFeature(any()) } returns mockk<LinkProperties>(relaxed = true)
        val date = Date()
        val deepLinkData = BranchDeepLinkData(
                title = "title",
                contentDescription = "contentDescription",
                contentImageUrl = "contentImageUrl",
                linkPropertyFeature = "linkPropertyFeature",
                contentExpiration = date,
                linkPropertyParams = mapOf("key" to "value")
        )
        BranchSDKManager.generateBranchDeepLink(deepLinkData) { url, error ->
            assert(url == sampleLink)
            assert(error == null)
        }
        verify {
            anyConstructed<BranchUniversalObject>().setTitle(any())
            anyConstructed<BranchUniversalObject>().setContentDescription(any())
            anyConstructed<BranchUniversalObject>().setContentImageUrl(any())
            anyConstructed<BranchUniversalObject>().setContentExpiration(any())
            anyConstructed<LinkProperties>().setFeature(any())
            anyConstructed<LinkProperties>().addControlParameter(
                    any(),
                any()
            )
        }
        unmockkConstructor(BranchUniversalObject::class)
        unmockkConstructor(LinkProperties::class)
    }
}
