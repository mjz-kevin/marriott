package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.where_mobile_key_works.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isNotEmptyString
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetails
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class WhereMobileKeyWorksViewModelTest : MarriottBaseViewModelTest<WhereMobileKeyWorksState, WhereMobileKeyWorksEvents, WhereMobileKeyWorksViewModel>() {
    private val userRepo: UserRepository = mockk(relaxed = true)
    private val tripsRepo: TripsRepository = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsDetailsModel: TripDetailsModel = mockk(relaxed = true)
    private val userRewardsModel: UserRewardsModel = mockk(relaxed = true)
    private val recipientSharedKeysModel: RecipientSharedKeysModel = mockk(relaxed = true)
    private val recipientSharedKeyDetailsModel: RecipientSharedKeyDetailsModel = mockk(relaxed = true)

    private val recipientSharedKey = RecipientSharedKey(
            sharedKeyToken = SHARED_KEY_TOKEN,
            tripId = TRIP_ID,
            itemId = ITEM_ID,
            propertyCode = PROPERTY_CODE,
            startDate = START_DATE,
            endDate = END_DATE
    )

    companion object {
        const val TRIP_ID = "0"
        const val REWARDS_NUMBER = "1"
        const val SHARED_KEY_TOKEN = "2"
        const val ITEM_ID = "3"
        const val PROPERTY_CODE = "WALDO"
        const val START_DATE = "1/1/1"
        const val END_DATE = "1/2/2"
        val ROOM_ACCESS_INFO = listOf("FITNESS, MAIN ENTRANCE")
    }

    override fun viewModelProvider() = WhereMobileKeyWorksViewModel(
            userRepo = userRepo,
            tripsRepo = tripsRepo,
            sharedKeyRepository = sharedKeyRepository,
            mrtContentResolver = mrtContentResolver
    )

    @Before
    fun initTests() {
        setupViewModel()

        every {
            mrtContentResolver.getString(R.string.MOBILE_KEY_WHERE_IT_WORKS_DOOR_LIST, any(), any())
        } returns ("FITNESS")

    }

    @Test
    fun `given goBack is called, then a NavigateBack event is sent`() {
        // Actions
        viewModel.goBack()

        // Verify
        verifyEvent(WhereMobileKeyWorksEvents.NavigateBack)
    }

    @Test
    fun `given initWhereMobileKeyWorks and the user is the primary mobile key holder`() {
        // Setup
        every {
            tripsRepo.getTripDetails(TRIP_ID).observeTripDetails()
        } returns flowOf(
                LoadingState.Success(tripsDetailsModel)
        )

        every {
            tripsDetailsModel.nonRoomAccessInformation
        } returns ROOM_ACCESS_INFO

        // Actions
        viewModel.initWhereMobileKeyWorks(
                tripId = TRIP_ID,
                sharedKeyToken = null
        )

        // Verify
        verify {
            tripsRepo.getTripDetails(TRIP_ID)
        }

        verify(atMost = 0, atLeast = 0) {
            userRepo.rewards.observeUser()
        }
        currentState.whereMobileKeyWorks.isNotEmptyString()
    }

    @Test
    fun `given initWhereMobileKeyWorks and the user is a recipient of a shared mobile key`() {
        // Setup
        mockRecipientSharedKeyFlow()

        // Actions
        viewModel.initWhereMobileKeyWorks(
                tripId = TRIP_ID,
                sharedKeyToken = SHARED_KEY_TOKEN
        )

        // Verify
        verify(atMost = 0, atLeast = 0) {
            tripsRepo.getTripDetails(TRIP_ID)
        }

        verify {
            userRepo.rewards.observeUser()
        }
        verify {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber = REWARDS_NUMBER,
                    sharedKey = recipientSharedKey
            )
        }

        verify {
            sharedKeyRepository.getRecipientSharedKeys().observeSharedKeys()
        }
        currentState.whereMobileKeyWorks.isNotEmptyString()
    }

    private fun mockRecipientSharedKeyFlow() {
        every {
            userRepo.rewards.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        userRewardsModel
                )
        )

        every {
            userRewardsModel.rewardsNumber
        } returns REWARDS_NUMBER

        every {
            sharedKeyRepository.getRecipientSharedKeys().observeSharedKeys()
        } returns flowOf(
                LoadingState.Success(
                        recipientSharedKeysModel
                )
        )

        every {
            recipientSharedKeysModel.sharedKeys
        } returns listOf(recipientSharedKey)

        every {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber = REWARDS_NUMBER,
                    sharedKey = recipientSharedKey
            ).observeSharedKeyDetails()
        } returns flowOf(
                LoadingState.Success(recipientSharedKeyDetailsModel)
        )

        every {
            recipientSharedKeyDetailsModel.nonRoomAccessInformation
        } returns ROOM_ACCESS_INFO
    }
}
