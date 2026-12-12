package com.marriott.mrt.v10.core.util

import android.net.Uri
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_NON_PROD_DOMAIN
import com.marriott.mrt.v10.core.config.EndpointConstants.Hvmb.HVMB_PROD_DOMAIN
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Before
import org.junit.Test

class URLUtilsTest : MarriottBaseTest() {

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
    fun `getMBOPOfferId - DeepLink with MBOP`() {
        val returnedID = "fake_id"
        val fid = "mbo"
        val test = "marriottcn://mobile?fid=$fid&oid=$returnedID&ct=NewYork&st=NY&cn=US"
        stubUriParse(test, "marriottcn")
        val result = URLUtils.getMBOPOfferId(test)
        result isEqualTo returnedID
    }

    @Test
    fun `getMBOPOfferId - DeepLink with Non mbo`() {
        val returnedID = "fake_id"
        val fid = "srs"
        val test = "marriottcn://mobile?fid=$fid&oid=$returnedID&ct=NewYork&st=NY&cn=US"
        stubUriParse(test, "marriottcn")
        val result = URLUtils.getMBOPOfferId(test)
        result isEqualTo null
    }

    @Test
    fun `getMBOPOfferId - standard URL with MBOP`() {
        val returnedID = "OFF-fake_id"
        val test = "https://www.marriott.com/en/offers/fun-filled-quarantine-stay-package-in-hong-kong-$returnedID/hkgfp-four-points-hong-kong-tung-chung"
        stubUriParse(test, "https")
        val result = URLUtils.getMBOPOfferId(test)
        result isEqualTo returnedID
    }

    @Test
    fun `getMBOPOfferId - standard URL with No MBOP off`() {
        val test = "https://www.marriott.com/en/fun-filled-quarantine-stay-package-in-hong-kong/hkgfp-four-points-hong-kong-tung-chung"
        stubUriParse(test, "https")
        val result = URLUtils.getMBOPOfferId(test)
        result isEqualTo null
    }

    @Test
    fun `getMBOPOfferId - standard URL with No MBOP off but last segment returned`() {
        val test = "https://www.marriott.com/en/offers/fun-filled-quarantine-stay-package-in-hong-kong/hkgfp-four-points-hong-kong-tung-chung"
        stubUriParse(test, "https")
        val result = URLUtils.getMBOPOfferId(test)
        result isEqualTo "kong"
    }

    @Test
    fun `isBrowserAuthRequired - prod HVMB_PROD_DOMAIN`() {
        val test = "$HVMB_PROD_DOMAIN/sub/page"
        mockkObject(DeviceUtils.BonvoyBuildConfig)
        every {
            DeviceUtils.BonvoyBuildConfig.isProd()
        } returns true
        val result = URLUtils.isBrowserAuthRequired(test)
        result.isTrue()
    }

    @Test
    fun `isBrowserAuthRequired - prod any url`() {
        val test = "https://www.marriott.com/sub/page"
        mockkObject(DeviceUtils.BonvoyBuildConfig)
        every {
            DeviceUtils.BonvoyBuildConfig.isProd()
        } returns true
        val result = URLUtils.isBrowserAuthRequired(test)
        result.isFalse()
    }

    @Test
    fun `isBrowserAuthRequired - non-prod HVMB_NON_PROD_DOMAIN`() {
        val test = "$HVMB_NON_PROD_DOMAIN/sub/page"
        mockkObject(DeviceUtils.BonvoyBuildConfig)
        every {
            DeviceUtils.BonvoyBuildConfig.isProd()
        } returns false
        val result = URLUtils.isBrowserAuthRequired(test)
        result.isTrue()
    }

    @Test
    fun `isBrowserAuthRequired - non-prod any url`() {
        val test = "https://www.marriott.com/sub/page"
        mockkObject(DeviceUtils.BonvoyBuildConfig)
        every {
            DeviceUtils.BonvoyBuildConfig.isProd()
        } returns false
        val result = URLUtils.isBrowserAuthRequired(test)
        result.isFalse()
    }
}
