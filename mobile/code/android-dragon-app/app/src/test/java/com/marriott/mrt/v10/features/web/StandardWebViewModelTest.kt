package com.marriott.mrt.v10.features.web

import android.net.Uri
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.config.EndpointConstants.Mididi.MIDIDI_AUTH_ERROR_PATH
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewEvents
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewState
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinator
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowHost
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import com.marriott.mrt.v10.features.web.standard.view_model.StandardWebViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.net.URI

@OptIn(ExperimentalCoroutinesApi::class)
class StandardWebViewModelTest :
        MarriottBaseViewModelTest<BaseWebViewState, BaseWebViewEvents, StandardWebViewModel>() {
    private val url = "https://www.marriott.com"
    private val title = "Hello Marriott"

    private val authManager: AuthManager = mockk(relaxed = true)
    private val seamlessAuthController: SeamlessAuthController = mockk(relaxed = true)
    private val pendingSeamlessAuthStore: PendingSeamlessAuthStore = mockk(relaxed = true)
    private val seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory =
        mockk(relaxed = true)

    @Before
    fun stubSeamlessAuthFlowCoordinatorFactory() {
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } answers {
            val parsedUrl = firstArg<String>()
            val javaUri = runCatching { URI(parsedUrl) }.getOrNull()
            mockk<Uri>(relaxed = true) {
                every { host } returns javaUri?.host
                every { path } returns javaUri?.path
            }
        }
        every { seamlessAuthFlowCoordinatorFactory.create(any()) } answers {
            SeamlessAuthFlowCoordinator(
                seamlessAuthController = seamlessAuthController,
                host = args[0] as SeamlessAuthFlowHost,
                // The exchange defaults to Dispatchers.IO, a real thread that advanceUntilIdle()
                // cannot await and that can outlive the test (calling Uri.parse after the static
                // mock is removed -> NPE). Run it eagerly on the test thread instead.
            ).apply { workDispatcher = Dispatchers.Unconfined }
        }
    }

    @After
    fun tearDownUriMocks() {
        unmockkStatic(Uri::class)
    }

    override fun viewModelProvider(): StandardWebViewModel {
        every { pendingSeamlessAuthStore.consume() } returns null
        val viewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = pendingSeamlessAuthStore,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        viewModel.setData(url = url, title = title)
        viewModel.onWebViewReady()
        return viewModel
    }

    @Test
    fun `Check init state`() {
        setupViewModel()
        val state = viewModel.buildInitialState()
        (state.title == title).isTrue()
        (state.url == url).isTrue()
    }

    @Test
    fun `Check Close Button`() {
        setupViewModel()
        viewModel.close()
        verifyEvents(BaseWebViewEvents.Close)
    }

    @Test
    fun `normal web load enables loading progress`() {
        every { pendingSeamlessAuthStore.consume() } returns null
        val viewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = pendingSeamlessAuthStore,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        viewModel.setData(url = url, title = title)

        (viewModel.viewState.value?.showLoadingProgress == true).isTrue()
        (viewModel.viewState.value?.loadingProgress == 0).isTrue()
    }

    @Test
    fun `pending seamless auth does not load url until exchange completes`() = runTest {
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.HVMB,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success("https://redirect.example")

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.HVMB)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)

        (pendingViewModel.viewState.value?.url == "").isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()

        advanceUntilIdle()

        pendingViewModel.viewState.value?.url isEqualTo ""
        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
        (pendingViewModel.viewState.value?.loadingProgress == PROGRESS_TOKEN_AUTH_COMPLETE).isTrue()

        pendingViewModel.onWebViewReady()

        pendingViewModel.viewState.value?.url isEqualTo "https://redirect.example"
        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
    }

    @Test
    fun `about blank finish does not hide loading progress before resolved url loads`() = runTest {
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.HVMB,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success("https://redirect.example")

        val store = PendingSeamlessAuthStore()
        store.set(url, SeamlessAuthPartner.HVMB)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewFinishLoading("about:blank")

        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
    }

    @Test
    fun `finish alone does not hide loading bar`() = runTest {
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.HVMB,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success("https://redirect.example")

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.HVMB)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewStartLoading("https://redirect.example")
        pendingViewModel.onWebViewFinishLoading("https://redirect.example")

        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
    }

    @Test
    fun `progress reaching 100 hides loading bar`() = runTest {
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.HVMB,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success("https://redirect.example")

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.HVMB)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewStartLoading("https://redirect.example")
        pendingViewModel.onWebViewLoadingProgress(100)

        (pendingViewModel.viewState.value?.showLoadingProgress == false).isTrue()
        (pendingViewModel.viewState.value?.loadingProgress == 100).isTrue()
    }

    @Test
    fun `redirect after intermediate finish keeps progress bar visible`() = runTest {
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.HVMB,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success("https://www.marriott.com/loyalty/redeem/transfer-points/start.mi")

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.HVMB)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        val resolvedUrl = "https://www.marriott.com/loyalty/redeem/transfer-points/start.mi"
        val signInUrl = "https://www.marriott.com/sign-in.mi?returnTo=%2Floyalty%2Fredeem%2Ftransfer-points%2Fstart.mi"

        pendingViewModel.onWebViewStartLoading(resolvedUrl)
        pendingViewModel.onWebViewLoadingProgress(10)
        pendingViewModel.onWebViewFinishLoading(resolvedUrl)

        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()

        pendingViewModel.onWebViewStartLoading(signInUrl)
        pendingViewModel.onWebViewLoadingProgress(50)

        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
        pendingViewModel.viewState.value?.loadingProgress isEqualTo 50.toWebLoadingProgress()

        pendingViewModel.onWebViewLoadingProgress(100)

        (pendingViewModel.viewState.value?.showLoadingProgress == false).isTrue()
    }

    @Test
    fun `mi didi auth error page load failure shows general error`() = runTest {
        val authErrorUrl = "https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH"
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Failure(authErrorUrl)

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.MI_DIDI)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewLoadFailed(authErrorUrl)

        (pendingViewModel.viewState.value?.showGeneralError == true).isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == false).isTrue()
    }

    @Test
    fun `mi didi landing page load failure shows general error`() = runTest {
        val normalDidiUrl = "https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app"
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success(normalDidiUrl)

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.MI_DIDI)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewLoadFailed(normalDidiUrl)

        (pendingViewModel.viewState.value?.showGeneralError == true).isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == false).isTrue()
    }

    @Test
    fun `mi didi auth callback url load failure shows general error`() = runTest {
        val callbackUrl = "https://${AppConfig.MIDIDI_DOMAIN}/didi/api/auth/callback/didi?code=xxx"
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        } returns SeamlessAuthResult.Success(callbackUrl)

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.MI_DIDI)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()

        pendingViewModel.onWebViewLoadFailed(callbackUrl)

        (pendingViewModel.viewState.value?.showGeneralError == true).isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == false).isTrue()
    }

    @Test
    fun `mi didi landing page load failure retry re-runs seamless auth`() = runTest {
        val normalDidiUrl = "https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app"
        val refreshedDidiUrl = "https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app&retry=1"
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        } returnsMany listOf(
            SeamlessAuthResult.Success(normalDidiUrl),
            SeamlessAuthResult.Success(refreshedDidiUrl),
        )

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.MI_DIDI)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()
        pendingViewModel.onWebViewLoadFailed(normalDidiUrl)

        pendingViewModel.retryWebLoad()
        advanceUntilIdle()

        (pendingViewModel.viewState.value?.showGeneralError == false).isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
        pendingViewModel.url isEqualTo refreshedDidiUrl
        coVerify(exactly = 2) {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        }
    }

    @Test
    fun `non mi didi page load failure does not show general error`() = runTest {
        setupViewModel()
        viewModel.onWebViewLoadFailed("https://www.example.com/page")

        (viewModel.viewState.value?.showGeneralError == false).isTrue()
    }

    @Test
    fun `retry web load clears general error and re-runs seamless auth`() = runTest {
        val authErrorUrl = "https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH"
        val normalDidiUrl = "https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app"
        coEvery {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        } returnsMany listOf(
            SeamlessAuthResult.Failure(authErrorUrl),
            SeamlessAuthResult.Success(normalDidiUrl),
        )

        val store = PendingSeamlessAuthStore()
        store.set(destinationUrl = url, partner = SeamlessAuthPartner.MI_DIDI)

        val pendingViewModel = StandardWebViewModel(
            authManager = authManager,
            pendingSeamlessAuthStore = store,
            seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
        )
        pendingViewModel.setData(url = "", title = title)
        advanceUntilIdle()
        pendingViewModel.onWebViewReady()
        pendingViewModel.onWebViewLoadFailed(authErrorUrl)

        pendingViewModel.retryWebLoad()
        advanceUntilIdle()

        (pendingViewModel.viewState.value?.showGeneralError == false).isTrue()
        (pendingViewModel.viewState.value?.showLoadingProgress == true).isTrue()
        (pendingViewModel.viewState.value?.reloadKey == 0).isTrue()
        pendingViewModel.url isEqualTo normalDidiUrl
        coVerify(exactly = 2) {
            seamlessAuthController.exchangeToken(
                destinationUrl = url,
                seamlessAuthPartner = SeamlessAuthPartner.MI_DIDI,
                onProgress = any(),
            )
        }
    }
}
