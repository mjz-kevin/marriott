package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_REWARDS_INFO_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.MessageScenario
import com.marriott.mrt.v10.features.booking.common.RewardsMessageActions
import com.marriott.mrt.v10.features.booking.common.RewardsMessageUtils
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.PointsRewardsDisplayItem.PointsMessageStyleType
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import java.text.DecimalFormat

/**
 * Used to display information about a signed in user's rewards balance on Review Reservation.
 */
class ReviewReservationPointsRewardsItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationPointsRewardsState>(),
    ReviewReservationDependencyProvider by dependencies,
    RewardsMessageActions by RewardsMessageUtils(
        dependencies.authManager,
        dependencies.userRepository,
        dependencies.bookingRepository,
        dependencies.featureFlagRepository,
        dependencies.configRepository,
    ) {

    private val rewardsFlow = userRepository.rewards.observeUser().filterTerminalValues().apply {
        CrashReporter.startTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_REWARDS_INFO_CONTENT,
        )
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    var rewardsMessageScenario: MessageScenario = MessageScenario.NOT_BOOKING_WITH_POINTS
        private set

    private var totalPointsCostWithCerts: Int? = null

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationPointsRewardsContent(
            viewState = viewState,
            onMessageTileClicked = ::onMessageTileClicked,
            onActionTileClicked = { processIntent(ReviewReservationIntent.OnAppliedAwardsClicked) },
            onAppliedAwardsClicked = { processIntent(ReviewReservationIntent.OnAppliedAwardsClicked) },
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                cartsRepository.cartFlow.distinctUntilChangedBy {
                    it?.totalPointsCostWithCertsRate.hashCode().toString() +
                        it?.grandTotalPointsRate.hashCode().toString() +
                        it?.eligibleFNAs.hashCode().toString()
                },
                bookingRepository.booking().distinctUntilChangedBy {
                    it.isBookingWithPoints().hashCode().toString() +
                        it.reservation.appliedCertificates.hashCode().toString()
                },
                rewardsFlow.distinctUntilChangedBy { it.value()?.availablePoints },
            ) { cart, booking, rewards ->
                Triple(cart, booking, rewards)
            }.collectLatest {
                val cart = it.first ?: run {
                    showSkeletonLoader(it.second)
                    return@collectLatest
                }
                updatePointsAndRewardsMessaging(cart, it.second, it.third)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationPointsRewardsState()

    fun onMessageTileClicked(isRewards: Boolean) {
        lifecycleScope?.launch {
            if (isRewards) {
                dispatchEvent(
                    ReviewReservationEvents.NavigateToFreeNightAwardsInfo(
                        cartsRepository.getExistingCart()?.eligibleFNAs.orEmpty(),
                    ),
                )
            } else {
                dispatchEvent(ReviewReservationEvents.NavigateToPurchasePoints)
            }
        }
    }

    private suspend fun updatePointsAndRewardsMessaging(
        cart: CartModel,
        booking: BookingModel,
        rewardsLoadingState: LoadingState<UserRewardsModel>,
    ) {
        val displayItems = mutableListOf<PointsRewardsDisplayItem>()

        if (booking.isBookingWithPoints()) {
            val totalRewardPoints = resolveTotalRewardPoints(rewardsLoadingState) ?: return
            displayItems.addAll(buildPointsBookingDisplayItems(cart, booking, totalRewardPoints))
            logInfo(
                methodName = "updatePointsAndRewardsMessaging",
                message = "Points & Rewards Messaging Updated",
                booking = booking,
            )
        }

        updateState { copy(displayItems = displayItems) }
    }

    private suspend fun resolveTotalRewardPoints(
        rewardsLoadingState: LoadingState<UserRewardsModel>,
    ): Int? {
        val totalRewardPoints = rewardsLoadingState.value()?.availablePoints ?: run {
            CrashReporter.endTransactionTimerProperty(
                transactionTag = TRANSACTION_REVIEW_RES_TIMER,
                timePropertyKey = PROPERTY_TIMER_REWARDS_INFO_CONTENT,
            )
            logContentErrorApiError(
                methodName = "updatePointsAndRewardsMessaging",
                message = "User Rewards failed to load",
                apiError = rewardsLoadingState.getApiError(),
            )
            dispatchEvent(
                ReviewReservationEvents.DisplayErrorMessage(
                    errorMsg = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                    navigateBack = true,
                ),
            )
            return null
        }

        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_REWARDS_INFO_CONTENT,
        )
        return totalRewardPoints
    }

    private suspend fun buildPointsBookingDisplayItems(
        cart: CartModel,
        booking: BookingModel,
        totalRewardPoints: Int,
    ): List<PointsRewardsDisplayItem> {
        val displayItems = mutableListOf<PointsRewardsDisplayItem>()
        val totalStayPoints = cart.grandTotalPointsRate?.points.getOrDefault()

        if (totalPointsCostWithCerts == null) {
            totalPointsCostWithCerts = cart.totalPointsCostWithCertsRate?.points
        }

        rewardsMessageScenario = getReviewResMessages(
            grandTotalPoints = totalStayPoints,
            eligibleFNAs = cart.eligibleFNAs.size,
            totalPointsCostWithCerts = totalPointsCostWithCerts.getOrDefault(Int.MAX_VALUE),
        )

        buildPointsMessageItem(totalRewardPoints)?.let { displayItems += it }

        rewardsMessageScenario.getFNAMessage(cart.eligibleFNAs.size, contentResolver)?.let { fnaMessage ->
            displayItems += PointsRewardsDisplayItem.FnaMessage(messageText = fnaMessage)
        }

        buildAwardsDisplayItem(booking)?.let { displayItems += it }

        return displayItems
    }

    private fun buildPointsMessageItem(totalRewardPoints: Int): PointsRewardsDisplayItem.PointsMessage? {
        val messageResId = rewardsMessageScenario.pointsMessageResId ?: return null
        val pointsMessage = contentResolver.getString(
            messageResId,
            decimalFormatterBigNumber.format(totalRewardPoints),
        )
        return PointsRewardsDisplayItem.PointsMessage(
            messageText = pointsMessage,
            styleType = rewardsMessageScenario.toPointsMessageStyleType(),
            buttonText = if (rewardsMessageScenario.purchasePoints) {
                contentResolver.getString(R.string.RESERVATION_REVIEW_BUY_POINTS)
            } else {
                null
            },
            isClickable = rewardsMessageScenario.purchasePoints,
        )
    }

    private fun buildAwardsDisplayItem(booking: BookingModel): PointsRewardsDisplayItem? = when {
        booking.reservation.appliedCertificates.isNotEmpty() -> {
            PointsRewardsDisplayItem.AppliedAwards(
                bodyText = contentResolver.getQuantityString(
                    R.plurals.RESERVATION_REVIEW_APPLIED_AWARDS_BODY_TEXT,
                    booking.reservation.appliedCertificates.size,
                    booking.reservation.appliedCertificates.size,
                ),
            )
        }

        rewardsMessageScenario.hasEnoughEligibleFNAs -> PointsRewardsDisplayItem.RedeemFnaButton

        else -> null
    }

    private fun showSkeletonLoader(booking: BookingModel) = updateState {
        copy(
            displayItems = if (booking.isBookingWithPoints()) {
                listOf(PointsRewardsDisplayItem.Skeleton)
            } else {
                emptyList()
            },
        )
    }

    private fun MessageScenario.toPointsMessageStyleType(): PointsRewardsDisplayItem.PointsMessageStyleType {
        val isAlertColor = !hasEnoughPoints
        return when {
            !canBook -> PointsRewardsDisplayItem.PointsMessageStyleType.ERROR
            isAlertColor -> PointsRewardsDisplayItem.PointsMessageStyleType.ATTENTION
            else -> PointsRewardsDisplayItem.PointsMessageStyleType.DEFAULT
        }
    }
}

@Composable
private fun PointsRewardsDisplayItem.PointsMessageStyleType.toColors(): Pair<Color, Color> = when (this) {
    PointsRewardsDisplayItem.PointsMessageStyleType.ERROR -> colors.errorText to colors.messageBorderError
    PointsRewardsDisplayItem.PointsMessageStyleType.ATTENTION -> colors.attentionText to colors.messageBorderWarning
    PointsRewardsDisplayItem.PointsMessageStyleType.DEFAULT -> colors.iconDefault to colors.borderDefault
}

sealed interface PointsRewardsDisplayItem {
    enum class PointsMessageStyleType {
        ERROR,
        ATTENTION,
        DEFAULT,
    }

    data class PointsMessage(
        val messageText: String,
        val styleType: PointsMessageStyleType,
        val buttonText: String?,
        val isClickable: Boolean,
    ) : PointsRewardsDisplayItem

    data class FnaMessage(
        val messageText: String,
    ) : PointsRewardsDisplayItem

    data class AppliedAwards(
        val bodyText: String,
    ) : PointsRewardsDisplayItem

    data object RedeemFnaButton : PointsRewardsDisplayItem

    data object Skeleton : PointsRewardsDisplayItem
}

@Composable
internal fun ReviewReservationPointsRewardsContent(
    viewState: ReviewReservationPointsRewardsState,
    onMessageTileClicked: (isRewards: Boolean) -> Unit,
    onActionTileClicked: () -> Unit,
    onAppliedAwardsClicked: () -> Unit,
) {
    if (viewState.displayItems.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_medium),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
    ) {
        viewState.displayItems.forEach { item ->
            when (item) {
                is PointsRewardsDisplayItem.Skeleton -> {
                    PointsRewardsSkeleton()
                }

                is PointsRewardsDisplayItem.PointsMessage -> {
                    PointsRewardsPointsMessage(
                        item = item,
                        onClick = if (item.isClickable) {
                            { onMessageTileClicked(false) }
                        } else {
                            null
                        },
                        onButtonClick = if (item.isClickable) {
                            { onMessageTileClicked(false) }
                        } else {
                            null
                        },
                    )
                }

                is PointsRewardsDisplayItem.FnaMessage -> {
                    PointsRewardsFnaMessage(
                        messageText = item.messageText,
                        onClick = { onMessageTileClicked(true) },
                    )
                }

                is PointsRewardsDisplayItem.AppliedAwards -> {
                    AppliedAwardsSection(
                        bodyText = item.bodyText,
                        onClick = onAppliedAwardsClicked,
                    )
                }

                PointsRewardsDisplayItem.RedeemFnaButton -> {
                    RedeemFnaButton(onClick = onActionTileClicked)
                }
            }
        }
    }
}

@Composable
private fun PointsRewardsSkeleton() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .border(
                width = 1.dp,
                color = colors.borderDefault,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            )
            .padding(generalDimens.space_large),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_star_10),
            contentDescription = null,
            modifier = Modifier.size(generalDimens.space_large),
            colorFilter = ColorFilter.tint(colors.iconDefault)
        )
        SkeletonLoaderText(
            size = SkeletonSize.SMALL,
            length = SkeletonLength.FULL,
        )
    }
}

@Composable
private fun PointsRewardsPointsMessage(
    item: PointsRewardsDisplayItem.PointsMessage,
    onClick: (() -> Unit)?,
    onButtonClick: (() -> Unit)?,
) {
    val (contentColor, borderColor) = item.styleType.toColors()

    InlineMessage(
        bodyText = item.messageText,
        modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        contentColor = contentColor,
        borderColor = borderColor,
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_star_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDefault),
                modifier = Modifier.size(generalDimens.space_large),
            )
        },
        button = item.buttonText?.let { buttonText ->
            {
                TextButton(
                    label = buttonText,
                    labelColor = contentColor,
                    rightIcon = R.drawable.ic_forward_arrow_10,
                    padding = PaddingValues(
                        end = generalDimens.space_small,
                        top = generalDimens.space_small,
                        bottom = generalDimens.space_small,
                    ),
                    action = { onButtonClick?.invoke() },
                )
            }
        },
        onClick = onClick,
    )
}

@Composable
private fun PointsRewardsFnaMessage(
    messageText: String,
    onClick: () -> Unit,
) {
    val (contentColor, borderColor) = PointsMessageStyleType.DEFAULT.toColors()

    InlineMessage(
        bodyText = messageText,
        modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        contentColor = contentColor,
        borderColor = borderColor,
        bodyIcon = {
            Image(
                painter = painterResource(R.drawable.ic_alert_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier.size(generalDimens.space_large),
            )
        },
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_free_night_certificates_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier.size(generalDimens.space_large),
            )
        },
        onClick = onClick,
    )
}

@Composable
private fun AppliedAwardsSection(
    bodyText: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_large, bottom = generalDimens.space_large),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.RESERVATION_REVIEW_APPLIED_AWARDS_TITLE),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.weight(1f),
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_free_night_certificates_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDecorative),
                modifier = Modifier.size(generalDimens.space_large),
            )

            Text(
                text = bodyText,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(start = generalDimens.space_medium),
            )
        }
    }
}

@Composable
private fun RedeemFnaButton(onClick: () -> Unit) {
    Card(
        type = Card.Type.TYPE_2,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_large,
                    vertical = generalDimens.space_large,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_free_night_certificates_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDecorative),
                modifier = Modifier.padding(end = 20.dp),
            )

            Text(
                text = stringResource(R.string.RESERVATION_REVIEW_USE_FREE_NIGHT_AWARDS_TEXT),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.weight(1f),
            )

            Image(
                painter = painterResource(R.drawable.ic_button_plus_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDefault),
            )
        }
    }
}

data class ReviewReservationPointsRewardsState(
    val displayItems: List<PointsRewardsDisplayItem> = emptyList(),
)

@MrtPreview
@Composable
private fun ReviewReservationPointsRewardsContentPreview() {
    BonvoyTheme {
        ReviewReservationPointsRewardsContent(
            viewState = ReviewReservationPointsRewardsState(
                displayItems = listOf(
                    PointsRewardsDisplayItem.Skeleton,
                    PointsRewardsDisplayItem.PointsMessage(
                        messageText = stringResource(R.string.POINTS_PURCHASED_POINTS_MESSAGE, "5,625"),
                        styleType = PointsMessageStyleType.ATTENTION,
                        buttonText = stringResource(R.string.RESERVATION_REVIEW_BUY_POINTS),
                        isClickable = false,
                    ),
                    PointsRewardsDisplayItem.FnaMessage(
                        messageText = stringResource(R.string.RESERVATION_REVIEW_FREE_NIGHT_NOT_ELIGIBLE_TEXT)
                    ),
                    PointsRewardsDisplayItem.AppliedAwards(bodyText = "2 Free Night Awards Applied"),
                    PointsRewardsDisplayItem.RedeemFnaButton,
                ),
            ),
            onMessageTileClicked = {},
            onActionTileClicked = {},
            onAppliedAwardsClicked = {},
        )
    }
}
