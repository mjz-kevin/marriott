package com.marriott.mrt.v10.core.util

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.readResourceFile
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.junit.Test

class ResourceUtilsTest : MarriottBaseTest() {

    @Test
    fun `Read Resource from file`() {
        val response = defaultData<UserInfoModel>()
        mockkStatic(GsonObject::class)
        every {
            GsonObject.fromJson(any(), UserInfoModel::class.java)
        } returns response

        val mockedContext = mockk<Context>(relaxed = true)
        mockkStatic(mockedContext::readResourceFile)
        every {
            mockedContext.readResourceFile(any())
        } returns "string"

        val result = ResourceUtils.readJsonResourceFile(mockedContext, R.raw.rc_hotel_info, UserInfoModel::class.java)

        result isEqualTo response
    }
}
