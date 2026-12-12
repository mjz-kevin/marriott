package com.marriott.mrt.v10.features.web

import android.net.Uri
import android.webkit.HttpAuthHandler
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewEvents
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewModel
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewState
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import junit.framework.TestCase.assertFalse
import org.junit.Test

class BaseWebViewModelTest : MarriottBaseViewModelTest<BaseWebViewState, BaseWebViewEvents, BaseWebViewModel>() {

   private class BaseWebViewModelImpl : BaseWebViewModel()

    private val url = "https://www.marriott.com"
    private val title = "Marriott"

    override fun viewModelProvider(): BaseWebViewModel {
        val baseWebViewModel: BaseWebViewModel = BaseWebViewModelImpl()
        baseWebViewModel.setData(url, title)
        return baseWebViewModel
    }

    @Test
    fun `Initial state check`() {
        setupViewModel()
        currentState.url isEqualTo url
        currentState.headers isEqualTo emptyMap<String, String>()
        currentState.title isEqualTo title
    }

    @Test
    fun `Should override Url Loading`() {
        mockkStatic(Uri::class)
        val uriMock: Uri = mockk()

        setupViewModel()
        val shouldOverride = viewModel.shouldOverrideUrlLoading(uriMock)
        assertFalse(shouldOverride)

        unmockkStatic(Uri::class)
    }

    @Test
    fun `On receive Http Auth Request - auth required`() {
        mockkStatic(HttpAuthHandler::class)
        val httpAuthHandler = mockk<HttpAuthHandler>()
        every { httpAuthHandler.proceed(any(), any()) } just Runs

        setupViewModel()
        viewModel.authRequiredHosts.forEach { authRequiredHost ->
            viewModel.onReceivedHttpAuthRequest(httpAuthHandler, authRequiredHost, "")
        }
        verify(exactly = viewModel.authRequiredHosts.size) { httpAuthHandler.proceed(any(), any()) }

        unmockkStatic(HttpAuthHandler::class)
    }

    @Test
    fun `On receive Http Auth Request - auth not required`() {
        mockkStatic(HttpAuthHandler::class)
        val httpAuthHandler = mockk<HttpAuthHandler>()
        every { httpAuthHandler.proceed(any(), any()) } just Runs

        setupViewModel()
        viewModel.onReceivedHttpAuthRequest(httpAuthHandler, "marriott.com", "")
        verify(exactly = 0) { httpAuthHandler.proceed(any(), any()) }

        unmockkStatic(HttpAuthHandler::class)
    }

    @Test
    fun `Close WebView`() {
        setupViewModel()
        viewModel.close()
        verifyEvent(BaseWebViewEvents.Close)
    }

    @Test
    fun `Set data - with title`() {
        val baseWebViewModel: BaseWebViewModel = BaseWebViewModelImpl()
        baseWebViewModel.setData(url, title)

        val state = baseWebViewModel.buildInitialState()
        state.url isEqualTo url
        state.title isEqualTo title
    }

    @Test
    fun `Set data - no title`() {
        val baseWebViewModel: BaseWebViewModel = BaseWebViewModelImpl()
        baseWebViewModel.setData(url, "")

        val state = baseWebViewModel.buildInitialState()
        state.url isEqualTo url
        state.title isEqualTo url
    }
}
