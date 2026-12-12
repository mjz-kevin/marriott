package com.marriott.mrt.v10.model.property

import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.core.util.DefaultImageSourceUrlHolder
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.mockUri
import org.junit.After
import org.junit.Test
import java.util.HashMap

class RCPropertyInfoModelTest : MarriottBaseTest() {

    @After
    override fun tearDown() {
        DefaultImageSourceUrlHolder.clearForTests()
    }

    @Test
    fun `withChinaCacheHost normalizes parsed RC hotel info image urls`() {
        val targetUrl = "https://cache.marriott.com.cn"
        DefaultImageSourceUrlHolder.update(imageBaseUrl = targetUrl)
        val imageUrl = "https://cache.marriott.com/is/image/marriotts7prod/rz-test:Classic-Hor"
        val hotelInfoMap = LinkedTreeMap<String, String>().apply {
            this["activities_image_en"] = imageUrl
            this["activities_segment_en"] = "experiences"
        }
        val model = RCPropertyInfoModel(
            rcPropertyInfoData = hashMapOf("TESTRZ" to hotelInfoMap)
        )
        mockUri(sourceUrl = imageUrl, targetUrl = targetUrl)
        val result = model.withDefaultImageBaseUrl()

        result.rcPropertyInfoData["TESTRZ"]?.get("activities_image_en") isEqualTo
            "https://cache.marriott.com.cn/is/image/marriotts7prod/rz-test:Classic-Hor"
        result.rcPropertyInfoData["TESTRZ"]?.get("activities_segment_en") isEqualTo "experiences"
    }

    @Test
    fun `withChinaCacheHost does not mutate original RC hotel info map`() {
        val hotelInfoMap = LinkedTreeMap<String, String>().apply {
            this["activities_image_en"] = "https://cache.marriott.com/is/image/marriotts7prod/rz-test:Classic-Hor"
        }
        val model = RCPropertyInfoModel(
            rcPropertyInfoData = HashMap(mapOf("TESTRZ" to hotelInfoMap))
        )

        model.withDefaultImageBaseUrl()

        model.rcPropertyInfoData["TESTRZ"]?.get("activities_image_en") isEqualTo
            "https://cache.marriott.com/is/image/marriotts7prod/rz-test:Classic-Hor"
    }
}
