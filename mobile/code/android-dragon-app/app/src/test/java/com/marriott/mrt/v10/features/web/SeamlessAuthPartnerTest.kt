package com.marriott.mrt.v10.features.web

import android.net.Uri
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Mididi.MIDIDI_AUTH_ERROR_PATH
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Sonder.SONDER_PROD_DOMAIN
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import com.marriott.mrt.v10.features.web.seamless_auth.authErrorUrlWithFreshTimestamp
import com.marriott.mrt.v10.features.web.seamless_auth.getSeamlessAuthPartner
import com.marriott.mrt.v10.features.web.seamless_auth.isMiDidiAuthErrorUrl
import com.marriott.mrt.v10.features.web.seamless_auth.isMiDidiWebViewUrl
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * These tests run against multiple flavors (e.g. oneTst and oneProd) whose
 * [AppConfig] partner domains differ per environment, so expectations are
 * derived from [BuildConfig.IS_PROD] instead of hard-coded domains.
 *
 * [Uri.parse] is statically mocked because [SeamlessAuthPartner.isBrowserAuthRequired]
 * relies on [androidx.core.net.toUri], which is not available in local unit tests.
 */
class SeamlessAuthPartnerTest : MarriottBaseTest() {

    private val otherHvmbDomain =
        if (BuildConfig.IS_PROD) HVMB_NON_PROD_DOMAIN else HVMB_PROD_DOMAIN
    private val otherSonderDomain =
        if (BuildConfig.IS_PROD) SONDER_NON_PROD_DOMAIN else SONDER_PROD_DOMAIN

    @Before
    override fun setup() {
        super.setup()
        mockkStatic(Uri::class)
    }

    @After
    fun tearDownUriMocks() {
        unmockkStatic(Uri::class)
    }

    private fun stubUriParse(url: String, host: String?) {
        val uriMock = mockk<Uri>()
        every { Uri.parse(url) } returns uriMock
        every { uriMock.host } returns host
    }

    private fun urlForDomain(domain: String) = "https://$domain/"

    // region HVMB
    @Test
    fun `given hvmb partner when getting domain then it matches the domain of the current environment`() {
        val expectedDomain = if (BuildConfig.IS_PROD) HVMB_PROD_DOMAIN else HVMB_NON_PROD_DOMAIN

        SeamlessAuthPartner.HVMB.getDomain() isEqualTo expectedDomain
        SeamlessAuthPartner.HVMB.getDomain() isEqualTo AppConfig.HVMB_DOMAIN
        SeamlessAuthPartner.HVMB.getPartnerDomain() isEqualTo SeamlessAuthPartner.HVMB
    }

    @Test
    fun `given url loaded is hvmb domain of the current environment when checking if seamless auth is required then true is returned`() {
        val url = urlForDomain(AppConfig.HVMB_DOMAIN)
        stubUriParse(url, AppConfig.HVMB_DOMAIN)

        SeamlessAuthPartner.HVMB.isBrowserAuthRequired(url).isTrue()
    }

    @Test
    fun `given url loaded is hvmb domain of the other environment when checking if seamless auth is required then false is returned`() {
        val url = urlForDomain(otherHvmbDomain)
        stubUriParse(url, otherHvmbDomain)

        SeamlessAuthPartner.HVMB.isBrowserAuthRequired(url).isFalse()
    }

    @Test
    fun `given url loaded is not an hvmb domain when checking if seamless auth is required then false is returned`() {
        val url = urlForDomain("www.example.com")
        stubUriParse(url, "www.example.com")

        SeamlessAuthPartner.HVMB.isBrowserAuthRequired(url).isFalse()
    }

    @Test
    fun `given url loaded is hvmb domain of the current environment when checking which partner then hvmb enum is returned`() {
        val url = urlForDomain(AppConfig.HVMB_DOMAIN)
        stubUriParse(url, AppConfig.HVMB_DOMAIN)

        getSeamlessAuthPartner(url) isEqualTo SeamlessAuthPartner.HVMB
    }

    @Test
    fun `given url loaded is hvmb domain of the other environment when checking which partner then null is returned`() {
        val url = urlForDomain(otherHvmbDomain)
        stubUriParse(url, otherHvmbDomain)

        getSeamlessAuthPartner(url) isEqualTo null
    }
    // endregion

    // region Sonder
    @Test
    fun `given sonder partner when getting domain then it matches the domain of the current environment`() {
        val expectedDomain = if (BuildConfig.IS_PROD) SONDER_PROD_DOMAIN else SONDER_NON_PROD_DOMAIN

        SeamlessAuthPartner.SONDER.getDomain() isEqualTo expectedDomain
        SeamlessAuthPartner.SONDER.getDomain() isEqualTo AppConfig.SONDER_DOMAIN
        SeamlessAuthPartner.SONDER.getPartnerDomain() isEqualTo SeamlessAuthPartner.SONDER
    }

    @Test
    fun `given url loaded is sonder domain of the current environment when checking if seamless auth is required then true is returned`() {
        val url = urlForDomain(AppConfig.SONDER_DOMAIN)
        stubUriParse(url, AppConfig.SONDER_DOMAIN)

        SeamlessAuthPartner.SONDER.isBrowserAuthRequired(url).isTrue()
    }

    @Test
    fun `given url loaded is sonder domain of the other environment when checking if seamless auth is required then false is returned`() {
        val url = urlForDomain(otherSonderDomain)
        stubUriParse(url, otherSonderDomain)

        SeamlessAuthPartner.SONDER.isBrowserAuthRequired(url).isFalse()
    }

    @Test
    fun `given url loaded is not a sonder domain when checking if seamless auth is required then false is returned`() {
        val url = urlForDomain("www.example.com")
        stubUriParse(url, "www.example.com")

        SeamlessAuthPartner.SONDER.isBrowserAuthRequired(url).isFalse()
    }

    @Test
    fun `given url loaded is sonder domain of the current environment when checking which partner then sonder enum is returned`() {
        val url = urlForDomain(AppConfig.SONDER_DOMAIN)
        stubUriParse(url, AppConfig.SONDER_DOMAIN)

        getSeamlessAuthPartner(url) isEqualTo SeamlessAuthPartner.SONDER
    }

    @Test
    fun `given url loaded is sonder domain of the other environment when checking which partner then null is returned`() {
        val url = urlForDomain(otherSonderDomain)
        stubUriParse(url, otherSonderDomain)

        getSeamlessAuthPartner(url) isEqualTo null
    }
    // endregion

    // region unknown partner
    @Test
    fun `given url loaded matches no partner domain when checking which partner then null is returned`() {
        val url = urlForDomain("www.example.com")
        stubUriParse(url, "www.example.com")

        getSeamlessAuthPartner(url) isEqualTo null
    }
    // endregion

    // region client ids
    @Test
    fun `given seamless auth partner is Sonder when grabbing client id then sonder is sent back`() {
        SeamlessAuthPartner.SONDER.getClientId() isEqualTo "sonder"
    }

    @Test
    fun `given seamless auth partner is HVMB when grabbing client id then hvmi is returned`() {
        SeamlessAuthPartner.HVMB.getClientId() isEqualTo "hvmi"
    }
    // endregion

    // region MI-DIDI
    @Test
    fun `given mi didi partner when getting failure url then auth error page url with cache buster is returned`() {
        val failureUrl = SeamlessAuthPartner.MI_DIDI.getFailureUrl("https://ignored.example/didi")

        failureUrl.startsWith("https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH").isTrue()
        failureUrl.contains("_t=").isTrue()
    }

    @Test
    fun `given mi didi auth error url when refreshing timestamp then new cache buster is returned`() {
        val authErrorUrl = "https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH?_t=1"
        val refreshedUrl = authErrorUrlWithFreshTimestamp(authErrorUrl)

        refreshedUrl.startsWith("https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH").isTrue()
        refreshedUrl.contains("_t=").isTrue()
        (refreshedUrl != authErrorUrl).isTrue()
    }

    @Test
    fun `given mi didi auth error url when checking isMiDidiAuthErrorUrl then true is returned`() {
        val authErrorUrl = "https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH"

        isMiDidiAuthErrorUrl(authErrorUrl).isTrue()
    }

    @Test
    fun `given non mi didi auth error url when checking isMiDidiAuthErrorUrl then false is returned`() {
        isMiDidiAuthErrorUrl("https://www.example.com/page").isFalse()
    }

    @Test
    fun `given mi didi landing url when checking isMiDidiWebViewUrl then true is returned`() {
        isMiDidiWebViewUrl("https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app").isTrue()
    }

    @Test
    fun `given mi didi auth error url when checking isMiDidiWebViewUrl then true is returned`() {
        isMiDidiWebViewUrl("https://${AppConfig.MIDIDI_DOMAIN}$MIDIDI_AUTH_ERROR_PATH").isTrue()
    }

    @Test
    fun `given mi didi auth callback url when checking isMiDidiWebViewUrl then true is returned`() {
        isMiDidiWebViewUrl(
            "https://${AppConfig.MIDIDI_DOMAIN}/didi/api/auth/callback/didi?code=xxx",
        ).isTrue()
    }

    @Test
    fun `given non mi didi url when checking isMiDidiWebViewUrl then false is returned`() {
        isMiDidiWebViewUrl("https://www.example.com/page").isFalse()
    }
    // endregion
}
