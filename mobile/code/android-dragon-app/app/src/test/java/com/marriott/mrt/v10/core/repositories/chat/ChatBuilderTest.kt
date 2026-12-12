package com.marriott.mrt.v10.core.repositories.chat

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.networking.salesforce.SalesforceChatApisService
import com.marriott.mrt.v10.core.networking.salesforce.response.ChatRecord
import com.marriott.mrt.v10.core.networking.salesforce.response.Comments
import com.marriott.mrt.v10.core.networking.salesforce.response.SalesforceChatMessagesResponse
import com.marriott.mrt.v10.core.networking.salesforce.response.User
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.persistence.models.chat.SenderType
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ChatBuilderTest : MarriottBaseBuilderTest<ChatBuilder>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val salesforceChatApisService: SalesforceChatApisService = mockk(relaxed = true)
    private val tripsService: TripsService = mockk(relaxed = true)

    companion object {
        private const val CASE_ID = "caseId"
    }

    override fun builderProvider(): ChatBuilder =
            ChatBuilder(
                    authManager = authManager,
                    mrtDateResolver = mrtDateResolver,
                    salesforceChatApisService = salesforceChatApisService,
                    tripsService = tripsService,
            )

    @Before
    fun setupTest() {
        setupBuilder()
        setupDefaultSalesforceCall()
    }

    @Test
    fun `assert success when a new chat is created successfully`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val caseId = "caseId"
        val serviceRequestResponseData: AndroidCreateStayServiceRequestMutation.Data =
                mockk(relaxed = true)

        coEvery {
            tripsService.createServiceRequests(any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceRequestResponseData,
        )

        every {
            serviceRequestResponseData
                    .hotelOperations
                    .guestServices
                    .createStayServiceRequest
                    .onHotelOpsCreateStayServiceRequest
                    ?.items
                    ?.firstOrNull()
        } returns AndroidCreateStayServiceRequestMutation.Item(
                id = caseId,
                status = emptyList()
        )

        every {
            authManager.isSalesforceTokenExpired
        } returns false

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { null }
        )

        result.verifySuccess {
            assert(this.caseId == caseId)
            assert(this.confirmationNumber == confirmationNumber)
        }
    }

    @Test
    fun `assert success when an already existing chat is created successfully`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val caseId = "caseId"
        val chatModel: ChatModel = defaultData<ChatModel>().copy(
                confirmationNumber = confirmationNumber,
                caseId = caseId
        )

        setupDefaultMocksForSuccess(caseId = caseId)

        every {
            authManager.isSalesforceTokenExpired
        } returns false

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess {
            assert(this.confirmationNumber == confirmationNumber)
            assert(this.caseId == caseId)
        }
    }

    @Test
    fun `assert success when authManager salesforce token is expired and is successfully updated`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val chatModel: ChatModel = mockk(relaxed = true)

        every {
            authManager.isSalesforceTokenExpired
        } returns true

        coEvery {
            tripsService.fetchCRMToken(any(), any(), any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = defaultData()
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess()
    }

    @Test
    fun `assert failure when the parameter 'trip' is null`() = runTest {
        val confirmationNumber = "confirmationNumber"

        val result = builder.buildChat(
                trip = null,
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { null }
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when finalChatModelProvider is null after attempting to create a new chat`() = runTest {
        val confirmationNumber = "confirmationNumber"

        coEvery {
            tripsService.createServiceRequests(any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { null }
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when createNewChatModel returns a chatModelProvider that returns null`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val serviceRequestResponseData: AndroidCreateStayServiceRequestMutation.Data =
                mockk(relaxed = true)

        coEvery {
            tripsService.createServiceRequests(any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceRequestResponseData,
        )

        coEvery {
            serviceRequestResponseData
                    .hotelOperations
                    .guestServices
                    .createStayServiceRequest
                    .onHotelOpsCreateStayServiceRequest
                    ?.items
                    ?.firstOrNull()
        } returns null

        every {
            authManager.isSalesforceTokenExpired
        } returns false

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { null }
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when salesforceChatApisService is unable to check new messages`() = runTest {
        val confirmationNumber = "confirmationNumber"

        every {
            authManager.isSalesforceTokenExpired
        } returns false

        coEvery {
            salesforceChatApisService.checkNewMessages(
                    any(),
                    any(),
            )
        } returns Either.Failure(
                reason = ApiError("apiError")
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { defaultData<ChatModel>() }
        )

        result.verifyFailure()
    }

    @Test
    fun `validate lastReadTime is changed when shouldUpdateLastReadTime is set to true`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val lastReadTime = 1000L
        val chatModel = defaultData<ChatModel>().copy(
                confirmationNumber = confirmationNumber,
                lastReadTime = lastReadTime
        )

        setupDefaultMocksForSuccess()

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess {
            assert(this.lastReadTime != lastReadTime)
        }
    }

    @Test
    fun `validate lastReadTime is not changed when shouldUpdateLastReadTime is set to false`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val lastReadTime = 1000L
        val chatModel = defaultData<ChatModel>().copy(
                confirmationNumber = confirmationNumber,
                lastReadTime = lastReadTime
        )

        setupDefaultMocksForSuccess()

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = false,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess {
            assert(this.lastReadTime == lastReadTime)
        }
    }

    @Test
    fun `validate feedId is initialized correctly when checkNewMessages response contains feedId`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val feedId = "feedId"

        setupDefaultMocksForSuccess()

        coEvery {
            salesforceChatApisService.checkNewMessages(
                    any(),
                    any(),
            )
        } returns Either.Success(
                defaultData<SalesforceChatMessagesResponse>().copy(
                        guestId = "userID1",
                        feedId = feedId,
                        comments = Comments(
                                records = emptyList()
                        )
                )
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { defaultData<ChatModel>() }
        )

        result.verifySuccess {
            assert(this.feedId == feedId)
        }
    }

    @Test
    fun `validate feedId is initialized correctly when checkNewMessages response does not contain a feedId`() = runTest {
        val confirmationNumber = "confirmationNumber"
        val feedId = null

        setupDefaultMocksForSuccess()

        coEvery {
            salesforceChatApisService.checkNewMessages(
                    any(),
                    any(),
            )
        } returns Either.Success(
                defaultData<SalesforceChatMessagesResponse>().copy(
                        guestId = "userID1",
                        feedId = feedId,
                        comments = Comments(
                                records = emptyList()
                        )
                )
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { defaultData<ChatModel>() }
        )

        result.verifySuccess {
            assert(this.feedId.isEmpty())
        }
    }

    @Test
    fun `validate old messages are combined with new messages when checkNewMessages has new messages`() = runTest {
        val feedId = "feedId"
        val confirmationNumber = "confirmationNumber"
        val chatModel = defaultData<ChatModel>().copy(
                feedId = feedId,
                messages = listOf(
                        MessageModel(
                                message = "an old message",
                                messageStatus = MessageStatus.Received,
                                senderType = SenderType.Guest,
                                timeStamp = 100L
                        )
                )
        )

        setupDefaultMocksForSuccess()

        coEvery {
            salesforceChatApisService.checkNewMessages(any(), any())
        } returns Either.Success(
                defaultData<SalesforceChatMessagesResponse>().copy(
                        guestId = "userID1",
                        feedId = feedId,
                        comments = Comments(
                                records = listOf(
                                        ChatRecord(
                                                text = "new message 2",
                                                createdDate = "2024-12-12'T'01:00:00.000",
                                                id = "id1",
                                                user = User(
                                                        displayName = "default",
                                                        id = "userID1"
                                                ),
                                                isRichText = false,
                                        ),
                                        ChatRecord(
                                                text = "new message 1",
                                                createdDate = "2024-12-13'T'02:00:00.000",
                                                id = "id2",
                                                user = User(
                                                        displayName = "default",
                                                        id = "userID2"
                                                ),
                                                isRichText = false,
                                        )
                                )
                        )
                )
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess {
            assert(this.messages.size == 3)
            assert(messages[0].message == "new message 2")
            assert(messages[2].message == "an old message")
        }
    }

    @Test
    fun `validate old messages are returned when checkNewMessages has no new messages to append`() = runTest {
        val feedId = "feedId"
        val confirmationNumber = "confirmationNumber"
        val chatModel = defaultData<ChatModel>().copy(
                feedId = feedId,
                messages = listOf(
                        MessageModel(
                                sfMessageId = "",
                                messageStatus = MessageStatus.Received,
                                message = "some message",
                                timeStamp = 1000L,
                                senderType = SenderType.Guest,
                        )
                )
        )

        setupDefaultMocksForSuccess()

        coEvery {
            salesforceChatApisService.checkNewMessages(any(), any())
        } returns Either.Success(
                defaultData<SalesforceChatMessagesResponse>().copy(
                        guestId = "userID1",
                        feedId = feedId,
                        comments = Comments(
                                records = emptyList()
                        )
                )
        )

        val result = builder.buildChat(
                trip = defaultData(),
                confirmationNumber = confirmationNumber,
                shouldUpdateLastReadTime = true,
                previousChatModelProvider = { chatModel }
        )

        result.verifySuccess {
            assert(this.messages.size == 1)
        }
    }

    private fun setupDefaultSalesforceCall() {
        val chatRecord = ChatRecord(
                text = "testData",
                createdDate = "2024-12-12'T'01:00:00.000",
                id = "id1",
                user = User(
                        displayName = "default",
                        id = "userID1"
                ),
                isRichText = false,
        )

        coEvery {
            salesforceChatApisService.checkNewMessages(
                    any(),
                    any(),
            )
        } returns Either.Success(
                defaultData<SalesforceChatMessagesResponse>().copy(
                        guestId = "userID1",
                        comments = Comments(
                                records = listOf(
                                        chatRecord,
                                        chatRecord.copy(
                                                text = "testData2",
                                                id = "id2",
                                        )
                                )
                        )
                )
        )
    }

    private fun setupDefaultMocksForSuccess(
            caseId: String = CASE_ID,
    ) {
        val serviceRequestResponseData: AndroidCreateStayServiceRequestMutation.Data =
                mockk(relaxed = true)

        every {
            serviceRequestResponseData
                    .hotelOperations
                    .guestServices
                    .createStayServiceRequest
                    .onHotelOpsCreateStayServiceRequest
                    ?.items
                    ?.firstOrNull()
        } returns AndroidCreateStayServiceRequestMutation.Item(
                id = caseId,
                status = emptyList()
        )

        every {
            authManager.isSalesforceTokenExpired
        } returns false
    }
}
