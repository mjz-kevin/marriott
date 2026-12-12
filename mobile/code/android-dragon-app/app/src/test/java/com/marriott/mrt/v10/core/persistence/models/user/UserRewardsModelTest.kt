package com.marriott.mrt.v10.core.persistence.models.user

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isAtLeast
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class UserRewardsModelTest : MarriottBaseTest() {

    @Test
    fun `given enrollment date is date when calculating days since enrollment then expect positive integer`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "2025-01-01"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isAtLeast 0
    }

    @Test
    fun `given enrollment date is date with offset id when calculating days since enrollment then expect positive integer`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "2025-01-01Z"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isAtLeast 0
    }

    @Test
    fun `given enrollment date is date with offset value when calculating days since enrollment then expect positive integer`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "2025-01-01+01:00"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isAtLeast 0
    }

    @Test
    fun `given enrollment date is invalid value when calculating days since enrollment then expect 0`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "string"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isEqualTo 0
    }

    @Test
    fun `given enrollment date is datetime with offset when calculating days since enrollment then expect 0`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "2011-12-03T10:15:30+01:00"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isEqualTo 0
    }

    @Test
    fun `given enrollment date is datetime with instant when calculating days since enrollment then expect 0`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "2011-12-03T10:15:30Z"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isEqualTo 0
    }

    @Test
    fun `given enrollment date is time when calculating days since enrollment then expect 0`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "00:00:01"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isEqualTo 0
    }

    @Test
    fun `given enrollment date is time with offset when calculating days since enrollment then expect 0`() {
        // given
        val userRewards = defaultData<UserRewardsModel>().copy(
                enrollmentDate = "00:00:01+01:00"
        )

        // when
        val result = userRewards.daysSinceJoiningFromZero()

        // then
        result isEqualTo 0
    }
}
