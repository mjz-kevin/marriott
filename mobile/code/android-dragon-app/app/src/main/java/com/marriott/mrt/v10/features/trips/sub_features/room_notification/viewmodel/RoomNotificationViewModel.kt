package com.marriott.mrt.v10.features.trips.sub_features.room_notification.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.RoomNumberItem
import com.marriott.mrt.v10.features.trips.sub_features.room_notification.adapter.RoomNotificationActionCallback
import com.marriott.mrt.v10.features.trips.sub_features.room_notification.adapter.RoomNotificationBenefitsUpgradeItem
import com.marriott.mrt.v10.features.trips.sub_features.room_notification.adapter.RoomNotificationItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Constructs view for room notification.
 */
@HiltViewModel
class RoomNotificationViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val tripsRepository: TripsRepository,
        private val userRepository: UserRepository,
        private val applicationScope: CoroutineScope,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<RoomNotificationState, RoomNotificationEvents>(), RoomNotificationActionCallback {

    override fun buildInitialState() = RoomNotificationState(title = R.string.ROOM_READY_NOTIFICATION_TITLE)

    override fun navigateToMobileKeyTutorial() {
        sendEvent(RoomNotificationEvents.HowToUseMobileKey)
    }

    fun onBackPressed() {
        sendEvent(RoomNotificationEvents.OnBackPressed)
    }

    fun initNotification(confirmationNumber: String, actionId: String) =
            NotificationTypes.getNotificationType(actionId)?.let {
                if (requiresReservationData(it)) {
                    //Requires APIs, display skeleton loader and perform API calls to build the tiles.
                    updateState {
                        copy(
                                title = titleForActionId(it),
                                roomNotificationListItems = listOf(
                                        SkeletonLoaderItem(R.layout.list_item_room_notification_skeleton_10)
                                )
                        )
                    }
                    loadReservationInfo(confirmationNumber, it)
                } else {
                    //Does not require APIs to show the screen, but refresh trip details in the background
                    applicationScope.launch {
                        tripsRepository.forceRefreshTripDetails(confirmationNumber)
                    }
                    updateState {
                        copy(
                                title = titleForActionId(it),
                                roomNotificationListItems = buildNotificationTiles(it)
                        )
                    }
                }
            }

    private fun loadReservationInfo(confirmationNumber: String, type: NotificationTypes) = viewModelScope.launch {
        val trips = tripsRepository.getTrips(
                status = TripStatus.ACTIVE
        ).observeTrips().filterTerminalValues().first().value()
        val tripDetailsFlow = tripsRepository.getTripDetails(
                confirmationNumber
        ).observe(cachePolicyNoExpire, cachePolicyNoCache).filterTerminalValues()
        val userRewardsFlow = if (isUpgrade(type)) {
            userRepository.rewards.observeUser().filterTerminalValues()
        } else {
            flow {
                emit(LoadingState.Error(null))
            }
        }

        combine(
                tripDetailsFlow,
                userRewardsFlow
        ) { tripDetails, userRewards ->
            val property = trips?.getTripById(confirmationNumber)?.run {
                propertyRepository.getPropertyInformation(this.propertyCode).observeProperty()
                        .filterTerminalValues().first().value()
            }

            buildNotificationTiles(type, property, userRewards.value(), tripDetails.value())
        }.collect {
            updateState {
                copy(
                        title = titleForActionId(type),
                        roomNotificationListItems = it
                )
            }
        }
    }

    private fun buildNotificationTiles(
            type: NotificationTypes,
            property: PropertyInfoModel? = null,
            userRewards: UserRewardsModel? = null,
            tripDetails: TripDetailsModel? = null
    ): List<GenericItem> {
        val items: MutableList<GenericItem> = mutableListOf()

        userRewards?.let {
            items += RoomNotificationBenefitsUpgradeItem(
                    it.currentLevelType.findRewardLevelColorByCode(),
                    RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver = contentResolver, it.currentLevelType)
            )
        }

        tripDetails?.let {
            if (it.roomDetails.roomNumber.isNotBlank()) {
                items += RoomNumberItem(it.roomDetails.roomNumber, true)
            }
        }

        items += RoomNotificationItem(
                mobileKeyVisibility = showMobileKey(type),
                header = subtitleForActionId(type, property?.propertyName.orEmpty()),
                mobileKeyTitle = mobileKeyTitle(type),
                description = descriptionForActionId(type),
                action = this@RoomNotificationViewModel
        )

        return items
    }

    private fun isUpgrade(type: NotificationTypes): Boolean = when (type) {
        NotificationTypes.RoomUpgradeNotification,
        NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
        NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification -> true

        else -> false
    }

    private fun titleForActionId(type: NotificationTypes): Int =
            when (type) {
                NotificationTypes.RoomUpgradeNotification,
                NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
                NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification -> R.string.ROOM_NOTIFICATION_ROOM_UPGRADED_TITLE

                NotificationTypes.MobileKeyReadySeeFrontDeskNotification,
                NotificationTypes.MobileKeyReadySkipFrontDeskNotification -> R.string.ROOM_NOTIFICATION_MOBILE_KEY_READY_TITLE

                else -> R.string.ROOM_READY_NOTIFICATION_TITLE
            }

    private fun subtitleForActionId(type: NotificationTypes, propertyName: String): String? =
            when (type) {
                NotificationTypes.RoomReadyNotification,
                NotificationTypes.RoomReadySeeFrontDeskNotification,
                NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification,
                NotificationTypes.RoomReadyMobileKeyReadySkipFrontDeskNotification -> contentResolver.getString(
                        R.string.ROOM_NOTIFICATION_TITLE,
                        propertyName
                )

                NotificationTypes.RoomUpgradeNotification,
                NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
                NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification -> contentResolver.getString(
                        R.string.ROOM_NOTIFICATION_UPGRADE_ROOM_TITLE,
                        propertyName
                )

                else -> null
            }

    private fun descriptionForActionId(type: NotificationTypes): Int? =
            when (type) {
                NotificationTypes.RoomReadyNotification,
                NotificationTypes.RoomUpgradeNotification,
                NotificationTypes.RoomReadySeeFrontDeskNotification,
                NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification -> {
                    R.string.STOP_BY_FRONT_DESK_TITLE
                }

                NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification -> {
                    R.string.ROOM_NOTIFICATION_STOP_BY_FRONT_DESK_MESSAGE
                }

                NotificationTypes.MobileKeyReadySeeFrontDeskNotification -> {
                    R.string.ROOM_NOTIFICATION_SECURITY_FRONT_DESK_MOBILE_KEY_ENABLE
                }

                NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
                NotificationTypes.RoomReadyMobileKeyReadySkipFrontDeskNotification -> {
                    R.string.ROOM_NOTIFICATION_SKIP_FRONT_DESK
                }

                else -> null
            }

    private fun mobileKeyTitle(type: NotificationTypes): Int =
            when (type) {
                NotificationTypes.MobileKeyReadySeeFrontDeskNotification,
                NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification -> {
                    R.string.STOP_BY_FRONT_DESK
                }

                NotificationTypes.MobileKeyReadySkipFrontDeskNotification -> {
                    R.string.USE_PHONE_TO_UNLOCK_TITLE
                }

                else -> R.string.MOBILE_KEY_READY_TITLE
            }

    private fun showMobileKey(type: NotificationTypes): Boolean = when (type) {
        NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification,
        NotificationTypes.RoomReadyMobileKeyReadySkipFrontDeskNotification,
        NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification,
        NotificationTypes.MobileKeyReadySeeFrontDeskNotification,
        NotificationTypes.MobileKeyReadySkipFrontDeskNotification -> true

        else -> false
    }

    private fun requiresReservationData(type: NotificationTypes): Boolean = when (type) {
        NotificationTypes.MobileKeyReadySeeFrontDeskNotification,
        NotificationTypes.MobileKeyReadySkipFrontDeskNotification -> false

        else -> true
    }
}
