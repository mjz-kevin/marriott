package com.marriott.mrt.core.util

import android.net.Uri
import com.marriott.mrt.core.util.ImageConstants.Hosts.toAbsoluteImageUrl
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.mockUri
import io.mockk.mockkStatic
import org.junit.After
import org.junit.Before
import org.junit.Test

class ImageConstantsTest : MarriottBaseTest() {

    @Before
    override fun setup() {
        super.setup()
        mockkStatic(Uri::class)
    }

    @After
    override fun tearDown() {
        DefaultImageSourceUrlHolder.clearForTests()
    }

    @Test
    fun `DefaultImageSourceUrlHolder stores url and parsed host`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")

        DefaultImageSourceUrlHolder.getDefaultImageBaseUrl() isEqualTo "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.getDefaultImageUrlHost() isEqualTo "cache.marriott.com.cn"
    }

    @Test
    fun `DefaultImageSourceUrlHolder ignores blank url`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")
        DefaultImageSourceUrlHolder.update("   ")

        DefaultImageSourceUrlHolder.getDefaultImageBaseUrl() isEqualTo "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.getDefaultImageUrlHost() isEqualTo "cache.marriott.com.cn"
    }

    @Test
    fun `toChinaCacheHost rewrites exact cache host`() {
        val targetUrl = "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.update(targetUrl)
        val url = "https://cache.marriott.com/content/dam/image.jpg"
        mockUri(sourceUrl = url, targetUrl = targetUrl)
        url.toDefaultBaseUrlIfNeeded() isEqualTo "https://cache.marriott.com.cn/content/dam/image.jpg"
    }

    @Test
    fun `toChinaCacheHost preserves query and fragment`() {
        val targetUrl = "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.update(imageBaseUrl = targetUrl)
        val url = "https://cache.marriott.com/is/image/marriotts7prod/test:Wide-Hor?fit=around%7C500%3A300#hero"
        mockUri(sourceUrl = url, targetUrl = targetUrl)
        url.toDefaultBaseUrlIfNeeded() isEqualTo
            "https://cache.marriott.com.cn/is/image/marriotts7prod/test:Wide-Hor?fit=around%7C500%3A300#hero"
    }

    @Test
    fun `toChinaCacheHost does not change configured cache host`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")
        val url = "https://cache.marriott.com.cn/content/dam/image.jpg"

        url.toDefaultBaseUrlIfNeeded() isEqualTo url
    }

    @Test
    fun `toChinaCacheHost does not change other hosts`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")
        val url = "https://www.marriott.com/content/dam/image.jpg"

        url.toDefaultBaseUrlIfNeeded() isEqualTo url
    }

    @Test
    fun `toChinaCacheHost returns original url when default image source url is blank`() {
        DefaultImageSourceUrlHolder.clearForTests()
        val url = "https://cache.marriott.com/content/dam/image.jpg"

        url.toDefaultBaseUrlIfNeeded() isEqualTo url
    }

    @Test
    fun `supportImageManipulation supports configured default image source host`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")

        ImageConstants.Hosts.supportImageManipulation(
            "https://cache.marriott.com.cn/content/dam/image.jpg"
        ) isEqualTo true
    }

    @Test
    fun `toAbsoluteImageUrl prefixes relative images with configured default image source host`() {
        DefaultImageSourceUrlHolder.update("https://cache.marriott.com.cn")
        val url = "/content/dam/marriott-renditions/AAESI/image.jpg"

        url.toAbsoluteImageUrl() isEqualTo "https://cache.marriott.com.cn/content/dam/marriott-renditions/AAESI/image.jpg"
    }

    @Test
    fun `toAbsoluteImageUrl normalizes cache host to configured default image source host`() {
        DefaultImageSourceUrlHolder.update(imageBaseUrl = "https://cache.marriott.com.cn")
        val url = "https://cache.marriott.com/content/dam/marriott-renditions/AAESI/image.jpg"
        url.toAbsoluteImageUrl() isEqualTo url
    }
}
