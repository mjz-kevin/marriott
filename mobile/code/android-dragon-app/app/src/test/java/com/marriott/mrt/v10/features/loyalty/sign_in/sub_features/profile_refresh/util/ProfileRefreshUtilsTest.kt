package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ProfileRefreshUtilsTest : MarriottBaseTest() {

    private val profileRefreshUtils: ProfileRefreshUtils = ProfileRefreshUtils()

    @Test
    fun `Given send the profile refresh event when observe the profile refresh event then receive the event`() {
        runTest {
            profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ProfileRefreshSuccess)

            val result = profileRefreshUtils.profileRefreshEvent.first()

            result isInstanceOf ProfileRefreshEvent.ProfileRefreshSuccess::class.java
        }
    }
}
