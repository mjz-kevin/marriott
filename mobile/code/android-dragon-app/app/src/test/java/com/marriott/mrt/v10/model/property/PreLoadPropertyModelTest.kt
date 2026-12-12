package com.marriott.mrt.v10.model.property

import android.net.Uri
import com.marriott.mrt.core.util.DefaultImageSourceUrlHolder
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.mockUri
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import io.mockk.mockkStatic
import org.junit.After
import org.junit.Before
import org.junit.Test

class PreLoadPropertyModelTest : MarriottBaseTest() {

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
    fun `withChinaCacheHost normalizes preload image fields`() {
        val targetUrl = "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.update(imageBaseUrl = targetUrl)

        val imageUrl = "https://cache.marriott.com/marriottassets/marriott/AAESI/image.jpg"
        val primaryImageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/AAESI/image.jpg"
        val model = PreLoadPropertyModel(
            propertyCode = "AAESI",
            propertyName = "Sheraton",
            imageURL = imageUrl,
            primaryImageURL = primaryImageUrl
        )

        mockUri(sourceUrl = imageUrl, targetUrl = targetUrl)
        mockUri(sourceUrl = primaryImageUrl, targetUrl = targetUrl)

        val result = model.withDefaultImageBaseUrl()

        result.imageURL isEqualTo "https://cache.marriott.com.cn/marriottassets/marriott/AAESI/image.jpg"
        result.primaryImageURL isEqualTo
            "https://cache.marriott.com.cn/content/dam/marriott-renditions/AAESI/image.jpg"
    }

    @Test
    fun `withChinaCacheHost leaves unsupported preload image fields unchanged`() {
        val imageUrl = "https://example.com/marriottassets/marriott/AAESI/image.jpg"
        val model = PreLoadPropertyModel(
            propertyCode = "AAESI",
            propertyName = "Sheraton",
            imageURL = imageUrl,
            primaryImageURL = null
        )

        val result = model.withDefaultImageBaseUrl()

        result.imageURL isEqualTo imageUrl
        result.primaryImageURL isEqualTo null
    }

    @Test
    fun `withChinaCacheHost preserves base model data`() {
        val model = PreLoadPropertyModel(
            propertyCode = "AAESI",
            propertyName = "Sheraton",
            imageURL = "https://cache.marriott.com/marriottassets/marriott/AAESI/image.jpg"
        ).addDefaultModelData()

        val result = model.withDefaultImageBaseUrl()

        result.modelVersion.version isEqualTo model.modelVersion.version
        result.modelLanguage isEqualTo model.modelLanguage
        result.modelUpdateTime.time isEqualTo model.modelUpdateTime.time
    }
}
