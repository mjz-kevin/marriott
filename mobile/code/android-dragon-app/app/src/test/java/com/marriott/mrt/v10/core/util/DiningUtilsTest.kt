package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class DiningUtilsTest : MarriottBaseTest() {

    @Test
    fun `getDefaultImage - null`() {
        val result = DiningUtils.getDefaultImage(null)
        result isEqualTo 0
    }

    @Test
    fun `getDefaultImage - not null`() {
        val ids = listOf("id 1", "id 2", "id 3", "id 4")
        //from next image
        val image1 = DiningUtils.getDefaultImage(ids[0])
        val image2 = DiningUtils.getDefaultImage(ids[1])
        val image3 = DiningUtils.getDefaultImage(ids[2])
        val image4 = DiningUtils.getDefaultImage(ids[3])

        //from cache
        DiningUtils.getDefaultImage(ids[0]) isEqualTo image1
        DiningUtils.getDefaultImage(ids[1]) isEqualTo image2
        DiningUtils.getDefaultImage(ids[2]) isEqualTo image3
        DiningUtils.getDefaultImage(ids[3]) isEqualTo image4
    }
}
