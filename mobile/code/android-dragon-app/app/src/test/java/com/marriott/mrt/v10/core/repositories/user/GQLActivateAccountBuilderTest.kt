package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.AccountActivationReadiness
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.Data
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnAccountAlreadyActive
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnAccountEmailAlreadyInUse
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnAccountPhoneAlreadyInUse
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnAccountReadyForActivation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnInvalidAccountIdError
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery.OnProfileMatchError
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidActivateCustomerMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLActivateAccountBuilderTest : MarriottBaseBuilderTest<GQLActivateAccountBuilder>() {

    private val userGQLService = mockk<UserGQLService>()

    override fun builderProvider() = GQLActivateAccountBuilder(userGQLService)

    @Test
    fun `given fetchCustomerActivationReadiness request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = buildGQLData("test@gmail.com")
        setupBuilder()

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkSuccessResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Success
            //then
            assert(customerActivationResponse?.value != null)
            customerActivationResponse?.verifySuccess()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called and then verify api response is success with email null`() {
        //given
        val mockkSuccessResponse = buildGQLData(null)
        setupBuilder()

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkSuccessResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then
            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "ActivateCustomer")
        )

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then
            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify the Response email is already in use error`() {
        //given
        setupBuilder()
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onAccountEmailAlreadyInUse = DataDefaults.defaultData<OnAccountEmailAlreadyInUse>()
                                        .copy(
                                                httpStatus = 202
                                        )
                        )
        val queryData = Data(
                accountActivationReadiness = data
        )
        val mockkEmailAlreadyInUseResponse = EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkEmailAlreadyInUseResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then

            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify the Response phone is in use error`() {
        //given
        setupBuilder()
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onAccountPhoneAlreadyInUse = DataDefaults.defaultData<OnAccountPhoneAlreadyInUse>()
                                        .copy(
                                                httpStatus = 202
                                        )
                        )
        val queryData = Data(
                accountActivationReadiness = data
        )
        val mockkEmailAlreadyInUseResponse = EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkEmailAlreadyInUseResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then

            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify the Response account already active error`() {
        //given
        setupBuilder()
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onAccountAlreadyActive = DataDefaults.defaultData<OnAccountAlreadyActive>()
                                        .copy(
                                                httpStatus = 202
                                        )
                        )
        val queryData = Data(
                accountActivationReadiness = data
        )
        val mockkEmailAlreadyInUseResponse = EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkEmailAlreadyInUseResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then

            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify the Response invalid account id error`() {
        //given
        setupBuilder()
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onInvalidAccountIdError = DataDefaults.defaultData<OnInvalidAccountIdError>()
                                        .copy(
                                                httpStatus = 202
                                        )
                        )
        val queryData = Data(
                accountActivationReadiness = data
        )
        val mockkEmailAlreadyInUseResponse = EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkEmailAlreadyInUseResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then

            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchCustomerActivationReadiness request is called when initiate api call then verify the Response profile match error`() {
        //given
        setupBuilder()
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onProfileMatchError = DataDefaults.defaultData<OnProfileMatchError>()
                                        .copy(
                                                httpStatus = 202
                                        )
                        )
        val queryData = Data(
                accountActivationReadiness = data
        )
        val mockkEmailAlreadyInUseResponse = EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")

        coEvery {
            userGQLService.fetchAccountActivationReadiness(
                    any(), any(), any(), any(), any(), any()
            )
        } returns mockkEmailAlreadyInUseResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    country = "",
                    givenName = "",
                    postalCode = "",
                    surname = "",
                    username = ""
            ) as? Either.Failure
            //then

            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given activateCustomer request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = buildActivateCustomerData()
        setupBuilder()

        coEvery {
            userGQLService.activateCustomer(
                    any(), any(), any(), any(), any(), any(), any(), any()
            )
        } returns mockkSuccessResponse

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    countryCode = "",
                    givenName = "",
                    surname = "",
                    password = "",
                    postalCode = "",
                    rewardsNumber = "",
                    emailAddress = ""
            ) as? Either.Success
            //then
            assert(customerActivationResponse?.value != null)
            customerActivationResponse?.verifySuccess()
        }
    }

    @Test
    fun `given activateCustomer request is called and then verify api response is success with activateCustomer null`() {
        //given
        setupBuilder()

        coEvery {
            userGQLService.activateCustomer(
                    any(), any(), any(), any(), any(), any(), any(), any()
            )
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidActivateCustomerMutation.Data(
                        activateCustomer = null
                )
        )

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    countryCode = "",
                    givenName = "",
                    surname = "",
                    password = "",
                    postalCode = "",
                    rewardsNumber = "",
                    emailAddress = ""
            ) as? Either.Failure
            //then
            customerActivationResponse?.verifyError()
        }
    }

    @Test
    fun `given activateCustomer request is called when initiate api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery {
            userGQLService.activateCustomer(
                    any(), any(), any(), any(), any(), any(), any(), any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "ActivateCustomer")
        )

        //when
        runTest {
            val customerActivationResponse = builder.build(
                    activationSource = "",
                    countryCode = "",
                    givenName = "",
                    surname = "",
                    password = "",
                    postalCode = "",
                    rewardsNumber = "",
                    emailAddress = ""
            ) as? Either.Failure
            //then
            customerActivationResponse?.verifyError()
        }
    }

    private fun buildGQLData(
            email: String?
    ): Either.Success<GQLResponse<Data>> {
        val data =
                DataDefaults.defaultData<AccountActivationReadiness>()
                        .copy(
                                onAccountReadyForActivation = DataDefaults.defaultData<OnAccountReadyForActivation>()
                                        .copy(
                                                emailAddress = email
                                        )
                        )

        val queryData = Data(
                accountActivationReadiness = data
        )

        return EitherUtils.buildGQLSuccessEither(queryData, "AccountActivationReadiness")
    }

    private fun buildActivateCustomerData(): Either.Success<GQLResponse<AndroidActivateCustomerMutation.Data>> {
        val data = AndroidActivateCustomerMutation.Data(
                activateCustomer = AndroidActivateCustomerMutation.ActivateCustomer(
                        rewardsNumber = "72345687",
                        status = listOf(
                                AndroidActivateCustomerMutation.Status(
                                        __typename = "CustomerActivationReadiness",
                                        responseStatus = ResponseStatus(
                                                code = "200",
                                                httpStatus = 200,
                                                messages = emptyList()
                                        )
                                )
                        )
                )
        )

        return EitherUtils.buildGQLSuccessEither(data, "CustomerActivationReadiness")
    }
}
