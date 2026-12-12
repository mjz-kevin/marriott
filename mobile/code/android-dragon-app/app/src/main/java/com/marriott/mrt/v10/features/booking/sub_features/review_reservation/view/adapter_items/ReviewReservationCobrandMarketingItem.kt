package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_COBRAND_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingItemMathUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItemView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

/**
 * Used to display the Cobrand Marketing tile on ReviewRes if the user is eligible.
 */
class ReviewReservationCobrandMarketingItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationCobrandMarketingState>(),
    ReviewReservationDependencyProvider by dependencies {

    init {
        // It doesn't matter whether Cobrand tile is displaying or not to consider this content "initialized".
        // We only care that this section is already set up to detect changes and display Cobrand marketing if it needs to.
        setInitialized(true)
    }

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationCobrandMarketingContent(
            viewState = viewState,
            processIntent = processIntent,
        )
    }

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope?.launch {
            cartsRepository.cartFlow.distinctUntilChangedBy { it?.grandTotalRate.hashCode() }
                .collectLatest { cart ->
                    cart?.grandTotalRate?.let { ratePrice ->
                        initializeMarketingTile(ratePrice)
                    }
                }
        }
    }

    override fun buildInitialState() = ReviewReservationCobrandMarketingState()

    /**
     * Create marketing item and update state.
     */
    private suspend fun initializeMarketingTile(
        grandTotalPrice: RatePrice
    ) {
        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_COBRAND_CONTENT
        )
        CoBrandMarketingItemMathUseCase(
            coBrandRepository = coBrandRepository,
            userRepository = userRepository,
            contentResolver = contentResolver,
            analytics = analytics,
            actions = CoBrandMarketingTileActions.NoOp
        ).apply {
            val tileItem = this.loadCoBrandMarketingTile(
                TargetMbox.Booking.REVIEW_RESERVATION_CREDIT_CARD,
                grandTotalPrice
            ).value()

            updateState { copy(coBrandMarketingTileItem = tileItem) }
            CrashReporter.endTransactionTimerProperty(
                TRANSACTION_REVIEW_RES_TIMER,
                PROPERTY_TIMER_COBRAND_CONTENT
            )
        }
    }
}

@Composable
internal fun ReviewReservationCobrandMarketingContent(
    viewState: ReviewReservationCobrandMarketingState,
    processIntent: ReviewReservationIntentLambda,
) {
    viewState.coBrandMarketingTileItem?.let { tileItem ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        ) {
            CoBrandMarketingTileItemView(
                item = tileItem,
                onClick = {
                    tileItem.trackAnalyticsClick()
                    processIntent(
                        ReviewReservationIntent.OnCoBrandMarketingItemClicked(
                            tileItem.destinationUrl
                        )
                    )
                },
            )
        }
    }
}

data class ReviewReservationCobrandMarketingState(
    val coBrandMarketingTileItem: CoBrandMarketingTileItem? = null
)

@MrtPreview
@Composable
private fun ReviewReservationAdditionalChargesContentPreview() {
    BonvoyTheme {
        ReviewReservationCobrandMarketingContent(
            viewState = ReviewReservationCobrandMarketingState(
                coBrandMarketingTileItem = CoBrandMarketingTileItem(
                    headlineText = "Earn 75,000 Points",
                    bodyText = "With the Bonvoy Brilliant Amex Card. Terms apply.",
                    grandTotalLabel = "513.54 USD",
                    grandTotalString = "Total Price",
                    statementCreditLabel = "Statement credit",
                    statementCreditString = "-250.00 USD",
                    totalAfterStatementCreditLabel = "Total after credit",
                    totalAfterStatementCreditString = "263.54 USD",
                    callToActionText = "Learn More",
                    termsAndConditions = "*Total for stay and statement credit may post on separate statements",
                    adobeTargetKey = "",
                    category = "category",
                    metaTags = "metaTags",
                    destinationUrl = "destinationUrl",
                    event = { _ -> },
                    analytics = null,
                )
            ),
            processIntent = {},
        )
    }
}
