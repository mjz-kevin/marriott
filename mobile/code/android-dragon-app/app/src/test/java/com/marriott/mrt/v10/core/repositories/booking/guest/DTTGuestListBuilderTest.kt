package com.marriott.mrt.v10.core.repositories.booking.guest

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCreateGuestInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCreateGuestListSuccessResponse
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateGuestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateGuestListInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestEmailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestNameInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EmailFormatType
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.GuestListGQLService
import com.marriott.mrt.v10.core.repositories.guest.DTTGuestListBuilder
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class DTTGuestListBuilderTest : MarriottBaseBuilderTest<DTTGuestListBuilder>() {

    private val guestListGQLService: GuestListGQLService = mockk()

    private val cashCartId = "cashCart"
    private val lineItemGroupId = "1"
    private val lineItemIds = listOf("1")
    private val rewardsNumber = "123456789"
    private val validGuestId = "Valid Guest Id"
    private val tempGuestInfo = defaultData<TemporaryGuestInfo>()

    override fun builderProvider(): DTTGuestListBuilder = DTTGuestListBuilder(
            guestListGQLService = guestListGQLService
    )

    @Before
    fun setupTest() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns false
        every { LocaleUtils.isEnglishLocale() } returns true
        setupBuilder()
    }

    @Test
    fun `GIVEN valid inputs WHEN createCommerceGuestInfo() is called THEN a valid guest id should be returned`() {
        coEvery {
            guestListGQLService.createCommerceGuestList(
                    input = createCommerceCreateGuestInput()
            )
        } returns EitherUtils.buildGQLSuccessEither(createCreateGuestListSuccessMockResponse())

        runTest {
            val result = builder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )

            coVerify(exactly = 1) {
                guestListGQLService.createCommerceGuestList(createCommerceCreateGuestInput())
            }

            result.verifySuccess {
                this isEqualTo validGuestId
            }
        }
    }

    @Test
    fun `GIVEN there is an error response status in a successful gql response WHEN createCommerceGuestInfo() is called THEN an error should be returned`() {
        val errorMessage = "Content Error Message"

        coEvery {
            guestListGQLService.createCommerceGuestList(
                    input = createCommerceCreateGuestInput()
            )
        } returns EitherUtils.buildGQLSuccessEither(createCreateGuestListSuccessWithErrorMockResponse(errorMessage))

        runTest {
            val result = builder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )

            coVerify(exactly = 1) {
                guestListGQLService.createCommerceGuestList(createCommerceCreateGuestInput())
            }

            result.verifyFailure {
                this.message isEqualTo errorMessage
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN createCommerceGuestInfo() is called THEN an error should be returned`() {
        val apiErrorMessage = "API Error"

        coEvery {
            guestListGQLService.createCommerceGuestList(
                    input = createCommerceCreateGuestInput()
            )
        } returns EitherUtils.buildGQLFailureError(apiErrorMessage)

        runTest {
            val result = builder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )

            coVerify(exactly = 1) {
                guestListGQLService.createCommerceGuestList(createCommerceCreateGuestInput())
            }

            result.verifyFailure {
                this.message isEqualTo apiErrorMessage
            }
        }
    }

    @Test
    fun `GIVEN the response body is empty WHEN createCommerceGuestInfo() is called THEN an error should be returned`() {
        val errorMessage = "Missing guestId in response body for CreateGuestList"

        coEvery {
            guestListGQLService.createCommerceGuestList(
                    input = createCommerceCreateGuestInput()
            )
        } returns EitherUtils.buildGQLSuccessEither(createCreateGuestListSuccessWithNullGuestMockResponse())

        runTest {
            val result = builder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )

            coVerify(exactly = 1) {
                guestListGQLService.createCommerceGuestList(createCommerceCreateGuestInput())
            }

            result.verifyFailure {
                this.message isEqualTo errorMessage
            }
        }
    }

    private fun createCommerceCreateGuestInput(): CommerceCreateGuestListInput {
        val addressList = listOf(
                CommerceGuestAddressInput(
                        type = AddressType.BUSINESS.rawValue.toOptional(),
                        line1 = "".toOptional(),
                        line2 = "".toOptional(),
                        city = "".toOptional(),
                        countryCode = "".toOptional()
                )
        )

        val emailList = listOf(
                CommerceGuestEmailInput(
                        address = "",
                        format = EmailFormatType.TEXT.toOptional(),
                        isPrimary = true.toOptional()
                )
        )

        return CommerceCreateGuestListInput(
            guests = listOf(
                    defaultData<CommerceCreateGuestInput>().copy(
                            cartId = cashCartId,
                            cartLineItemGroupId = lineItemGroupId.toOptional(),
                            cartLineItemId = lineItemIds.first(),
                            isPrimary = true.toOptional(),
                            rewardsNumber = rewardsNumber.toOptional(),
                            addresses = addressList.toOptional(),
                            emails = emailList.toOptional(),
                            name = CommerceGuestNameInput(
                                    givenName = "",
                                    surname = ""
                            ),
                            phones = listOf(
                                    CommerceGuestPhoneInput(
                                            number = "".toOptional()
                                    )
                            ).toOptional()
                    )
            )
        )
    }

    private fun createCreateGuestListSuccessMockResponse(): AndroidCommerceCreateGuestListMutation.Data {
        val successResponse = AndroidCommerceCreateGuestListSuccessResponse(
            guests = listOf(
                    defaultData<AndroidCommerceCreateGuestListSuccessResponse.Guest>().copy(
                            androidCommerceCreateGuestInfo = defaultData<AndroidCommerceCreateGuestInfo>().copy(
                                    guest = defaultData<AndroidCommerceCreateGuestInfo.Guest>().copy(
                                            id = validGuestId
                                    )
                            )
                    )
            )
        )

        return AndroidCommerceCreateGuestListMutation.Data(
                AndroidCommerceCreateGuestListMutation.Commerce(
                        AndroidCommerceCreateGuestListMutation.GuestList(
                                defaultData<AndroidCommerceCreateGuestListMutation.CreateGuestList>().copy(
                                        androidCommerceCreateGuestListSuccessResponse = successResponse,
                                        androidDttResponseStatus = null
                                )
                        )
                )
        )
    }

    private fun createCreateGuestListSuccessWithNullGuestMockResponse(): AndroidCommerceCreateGuestListMutation.Data {
        val successResponse = AndroidCommerceCreateGuestListSuccessResponse(
                guests = listOf(
                        defaultData<AndroidCommerceCreateGuestListSuccessResponse.Guest>().copy(
                                androidCommerceCreateGuestInfo = defaultData<AndroidCommerceCreateGuestInfo>().copy(
                                        guest = null
                                )
                        )
                )
        )

        return AndroidCommerceCreateGuestListMutation.Data(
                AndroidCommerceCreateGuestListMutation.Commerce(
                        AndroidCommerceCreateGuestListMutation.GuestList(
                                defaultData<AndroidCommerceCreateGuestListMutation.CreateGuestList>().copy(
                                        androidCommerceCreateGuestListSuccessResponse = successResponse,
                                        androidDttResponseStatus = null
                                )
                        )
                )
        )
    }

    private fun createCreateGuestListSuccessWithErrorMockResponse(errorMessage: String): AndroidCommerceCreateGuestListMutation.Data {
        return AndroidCommerceCreateGuestListMutation.Data(
                AndroidCommerceCreateGuestListMutation.Commerce(
                        AndroidCommerceCreateGuestListMutation.GuestList(
                                defaultData<AndroidCommerceCreateGuestListMutation.CreateGuestList>().copy(
                                        androidCommerceCreateGuestListSuccessResponse = null,
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = "",
                                                                message = errorMessage
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }
}
