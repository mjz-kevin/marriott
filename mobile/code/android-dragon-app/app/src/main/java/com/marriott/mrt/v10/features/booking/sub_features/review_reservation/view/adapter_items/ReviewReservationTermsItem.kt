package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Used to display the terms & conditions for this booking on Review Res.
 *
 * Shows a disclaimer regarding modifying reservations, this selected rate's cancellation policy,
 * and a link out to web for "Plan Your Stay".
 *
 * This is the Compose version, migrated from the XML-based [ReviewReservationTermsItem].
 */
class ReviewReservationTermsItem(
    private val dependencies: ReviewReservationDependencyProvider
) : ReviewReservationContentBaseItem<ReviewReservationTermsState>(),
    ReviewReservationDependencyProvider by dependencies {

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
    }

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationTermsContent(
            viewState = viewState,
            processIntent = processIntent
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            bookingRepository.booking().distinctUntilChangedBy {
                it.roomRate.getRateProductId()
            }.collectLatest { booking ->
                val productId = booking.roomRate.getRateProductId() ?: return@collectLatest
                val productDetails = productsRepository.getProductTerms(
                    productId = productId
                ).observeProducts().filterTerminalValues().first().value()
                val isGroupReservation = booking.search.isGroupEventSearch

                updateTermsAndConditions(productDetails, isGroupReservation)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationTermsState()

    private fun updateTermsAndConditions(productTerms: ProductTermsModel?, isGroupReservation: Boolean) = updateState {
        copy(
            cancellationPolicy = if (isGroupReservation) null else productTerms?.buildCancellationPolicy(dateFormatter)
        )
    }
}

@Composable
internal fun ReviewReservationTermsContent(
    viewState: ReviewReservationTermsState,
    processIntent: ReviewReservationIntentLambda
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
    ) {
        // Modify Reservation
        ListLink(
            header1 = stringResource(R.string.MODIFY_RESERVATION_LABEL),
            body = stringResource(R.string.MODIFY_RESERVATION_TEXT),
            autosizeText = false,
            horizontalDivider = true,
            innerPadding = PaddingValues()
        )

        // Cancellation Policy
        if (!viewState.cancellationPolicy.isNullOrEmpty()) {
            ListLink(
                header1 = stringResource(R.string.CANCEL_RESERVATION_LABEL),
                body = viewState.cancellationPolicy,
                autosizeText = false,
                horizontalDivider = true,
                innerPadding = PaddingValues()
            )
        }

        // What to Expect
        ListLink(
            header1 = stringResource(R.string.PLAN_YOUR_STAY_TITLE),
            body = stringResource(R.string.PLAN_YOUR_STAY_DESCRIPTION),
            autosizeText = false,
            innerPadding = PaddingValues(bottom = generalDimens.space_demi_xlarge),
            onClick = {
                processIntent(ReviewReservationIntent.OnWhatToExpectClicked)
            }
        )
    }
}

data class ReviewReservationTermsState(
    val cancellationPolicy: String? = null
)

@MrtPreview
@Composable
private fun ReviewReservationTermsContentPreview() {
    BonvoyTheme {
        ReviewReservationTermsContent(
            viewState = ReviewReservationTermsState(
                cancellationPolicy = "您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 2025-07-11。" +
                    "请注意，如果您需在该期限后取消预订，我们将收取 198.42 USD的费用。" +
                    "如果您已经支付预付款，我们将扣留全部或部分预付款。如果您尚未支付预付款，我们将从您的信用卡中扣除。"
            ),
            processIntent = {}
        )
    }
}
