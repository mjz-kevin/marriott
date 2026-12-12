package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_ROOM_PREFERENCE_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceListItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private const val SKELETON_WIDTH_FRACTION_WIDE = 0.85f
private const val SKELETON_WIDTH_FRACTION_MEDIUM = 0.5f
private const val SKELETON_WIDTH_FRACTION_NARROW = 0.7f

/**
 * Used to display the user's Room Preferences and Accessibility selections, if any,
 * for each of the rooms in their booking.
 *
 * This is the Compose version, migrated from the XML-based [ReviewReservationRoomPreferencesItem].
 */
class ReviewReservationRoomPreferencesItem(
    private val housekeepingUtils: HousekeepingUtils,
    private val dependencies: ReviewReservationDependencyProvider
) : ReviewReservationContentBaseItem<ReviewReservationRoomPreferencesState>(),
    ReviewReservationDependencyProvider by dependencies {

    private val dateFormatter by lazy {
        SimpleDateFormat(MRTDateResolverImpl.API_DATE_FORMAT, Locale.getDefault())
    }

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationRoomPreferencesContent(
            viewState = viewState,
            processIntent = processIntent
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                cartsRepository.cartFlow.distinctUntilChangedBy { it?.roomAddons },
                bookingRepository.booking().distinctUntilChangedBy {
                    it.search.numberOfRooms.toString() +
                        it.reservation.roomAddOns.hashCode().toString() +
                        it.reservation.housekeeping.hashCode().toString()
                }
            ) { cart, booking ->
                Pair(cart, booking)
            }.collectLatest {
                val cart = it.first ?: run {
                    showSkeletonLoader()
                    return@collectLatest
                }
                updateRoomPreferences(cart, it.second)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationRoomPreferencesState()

    fun getPreferencesListItems(): List<RoomPreferenceUiItem> = viewState.preferencesListItems

    fun getPreferenceHeading(): Int = viewState.title

    private fun showSkeletonLoader() = updateState {
        copy(
            preferencesListItems = emptyList(),
            isLoading = true
        )
    }

    private suspend fun updateRoomPreferences(cart: CartModel, booking: BookingModel) {
        CrashReporter.startTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_ROOM_PREFERENCE_CONTENT,
        )
        val config = configRepository.config().first()
        val excludedPreferencesList = config.excludedPreferences + listOfNotNull(config.chinaAppIdentifier)
        val roomAddOns = cart.roomAddons.flatMap { it.value }.filter { !excludedPreferencesList.contains(it.id) }
        val roomPreferences = buildRoomPreferencesTile(booking, roomAddOns)

        val isMaxHotel = booking.search.area.property?.propertyCode?.uppercase(Locale.ROOT)
            ?.let { propertyCode ->
                propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty().filterTerminalValues().firstOrNull()
                    ?.value()?.isMaxHotel.getOrFalse()
            } ?: false

        val titleResId = if (isMaxHotel) {
            R.string.PROFILE_HEADER_PREFERENCE
        } else {
            R.string.RESERVATION_PREFERENCES_AND_ACCESSIBILITY_TITLE_TEXT
        }

        updateState {
            copy(
                title = titleResId,
                preferencesListItems = roomPreferences,
                isLoading = false
            )
        }
        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_ROOM_PREFERENCE_CONTENT,
        )
        logInfo(
            methodName = "updateBalancesPricingSummaryAndRoomPreferences",
            message = "Room Preferences Updated",
            booking = booking
        )
    }

    private fun buildRoomPreferencesTile(
        booking: BookingModel,
        cartAddOns: List<RoomAddOn>
    ): List<RoomPreferenceUiItem> {
        val roomAddons = housekeepingUtils.adjustHousekeepingAddOnsForDisplay(
            addOns = cartAddOns,
            housekeepingType = booking.reservation.housekeeping?.type,
            numberOfRooms = booking.search.numberOfRooms,
            startDate = dateFormatter.formatMs(booking.search.startDate),
            endDate = dateFormatter.formatMs(booking.search.endDate),
            isACRS = DTTUtils.isPropertyACRS(booking.roomRate.uxlMigrationStatusHeader.getOrDefault()),
        )
        val content = mutableListOf<RoomPreferenceUiItem>().apply {
            when {
                booking.search.isSingleRoom() -> {
                    this += roomAddons.toRoomPreferenceTiles()
                }

                booking.isPreferenceAllRooms() -> {
                    this += RoomPreferenceUiItem.SubHeader(
                        text = contentResolver.getString(R.string.PREFERENCES_ALL_ROOMS_TITLE)
                    )
                    this += roomAddons.filter { it.applyToAllRooms }.toRoomPreferenceTiles()
                }

                else -> {
                    this += roomAddons.buildMultiRoomVaryingSelectionsUI()
                }
            }
        }
        return content
    }

    private fun List<RoomAddOn>.buildMultiRoomVaryingSelectionsUI(): List<RoomPreferenceUiItem> {
        val result = mutableListOf<RoomPreferenceUiItem>()
        var room = ""
        this.sortedWith(compareBy({ it.ordinal }, { !it.isGuaranteed })).forEach {
            if (!it.ordinal.isNullOrEmpty() && room != it.ordinal) {
                room = it.ordinal
                result += it.toSubHeaderUiItem()
            }
            result += it.toRoomPreferenceUiItem()
        }
        return result
    }

    private fun List<RoomAddOn>.toRoomPreferenceTiles(): List<RoomPreferenceUiItem.Preference> =
        this.sortedBy { !it.isGuaranteed }.map { it.toRoomPreferenceUiItem() }

    private fun RoomAddOn.toRoomPreferenceUiItem() = RoomPreferenceUiItem.Preference(
        text = this.getAppropriateDescription(contentResolver),
        subheading = if (this.isGuaranteed) {
            contentResolver.getString(R.string.RESERVATION_REVIEW_GUARANTEED_TEXT)
        } else {
            contentResolver.getString(R.string.RESERVATION_REVIEW_NOT_GUARANTEED_PREFERENCES)
        }
    )

    private fun RoomAddOn.toSubHeaderUiItem() = RoomPreferenceUiItem.SubHeader(
        text = "${contentResolver.getString(R.string.MOBILE_KEY_ROOM)} $ordinal"
    )
}

@Composable
internal fun ReviewReservationRoomPreferencesContent(
    viewState: ReviewReservationRoomPreferencesState,
    processIntent: ReviewReservationIntentLambda,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = { processIntent(ReviewReservationIntent.OnRoomPreferencesClicked) }
            )
            .semantics { role = Role.Button }
            .padding(horizontal = generalDimens.space_xlarge)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(viewState.title),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = generalDimens.space_medium)
            )
            Image(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDefault),
            )
        }

        if (viewState.isLoading) {
            RoomPreferenceSkeletonLoader()
        } else {
            viewState.preferencesListItems.forEachIndexed { index, item ->
                RoomPreferenceListItem(
                    index = index,
                    item = item,
                    items = viewState.preferencesListItems
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

@Composable
private fun RoomPreferenceSkeletonLoader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_medium)
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_WIDTH_FRACTION_WIDE)
                .height(generalDimens.space_medium),
            cornerRadius = generalDimens.border_radius_card_default
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_WIDTH_FRACTION_MEDIUM)
                .padding(top = generalDimens.space_medium)
                .height(generalDimens.space_medium),
            cornerRadius = generalDimens.border_radius_card_default
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_WIDTH_FRACTION_NARROW)
                .padding(top = generalDimens.space_medium)
                .height(generalDimens.space_medium),
            cornerRadius = generalDimens.border_radius_card_default
        )
    }
}

data class ReviewReservationRoomPreferencesState(
    @StringRes val title: Int = R.string.RESERVATION_PREFERENCES_AND_ACCESSIBILITY_TITLE_TEXT,
    val preferencesListItems: List<RoomPreferenceUiItem> = emptyList(),
    val isLoading: Boolean = true
)

@MrtPreview
@Composable
private fun ReviewReservationRoomPreferencesContentPreview() {
    BonvoyTheme {
        ReviewReservationRoomPreferencesContent(
            viewState = ReviewReservationRoomPreferencesState(
                preferencesListItems = listOf(
                    RoomPreferenceUiItem.SubHeader("Room 1"),
                    RoomPreferenceUiItem.Preference("Hearing Accessible", "Guaranteed"),
                    RoomPreferenceUiItem.Preference("Feather Free", "Guaranteed"),
                    RoomPreferenceUiItem.SubHeader("Room 2"),
                    RoomPreferenceUiItem.Preference("Near Elevator", "Not Guaranteed")
                ),
                isLoading = false
            ),
            processIntent = {}
        )
    }
}
