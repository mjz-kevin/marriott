package com.marriott.mrt.v10.features.loyalty.sub_features.look_up_member_number

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.member_number.MemberNumberModel
import com.marriott.mrt.v10.core.repositories.member_number.GQLMemberNumberBuilder
import com.marriott.mrt.v10.core.repositories.member_number.MemberNumberRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MemberNumberRepositoryTest : MarriottBaseTest() {
    private val memberNumberBuilder: GQLMemberNumberBuilder = mockk()

    private fun setupRepository() =
            MemberNumberRepository(memberNumberBuilder = memberNumberBuilder)

    @Test
    fun `GIVEN member number call is executed WHEN the inputs are valid THEN a non null response returned in a success loading state`() {
        coEvery {
            memberNumberBuilder.build(any(), any(), any(), any())
        } returns Either.Success(
                MemberNumberModel(
                        message = "message",
                        code = "200",
                        httpStatus = 200
                )
        )

        runTest {
            val repository = setupRepository()
            val loadingState = repository.performLookUpMemberNumber(
                    rewardOrEmail = "test@test.com",
                    firstName = "test",
                    lastName = "test",
                    country = "US"
            )

            loadingState.verifySuccess {
                it != null
            }
        }
    }

    @Test
    fun `GIVEN member number call is executed WHEN the inputs are not valid THEN response returned in a failure loading state`() {
        coEvery {
            memberNumberBuilder.build(any(), any(), any(), any())
        } returns Either.Failure(
                reason = ApiError("apiError")
        )

        runTest {
            val repository = setupRepository()
            val loadingState = repository.performLookUpMemberNumber(
                    rewardOrEmail = "",
                    firstName = "test",
                    lastName = "test",
                    country = "US"
            )

            loadingState.getApiError()?.message isEqualTo "apiError"
        }
    }
}
