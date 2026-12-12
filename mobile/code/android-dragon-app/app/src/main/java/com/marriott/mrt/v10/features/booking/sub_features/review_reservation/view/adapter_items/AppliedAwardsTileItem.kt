package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

/**
 * Displays an actionable message regarding the number of applied awards to the current cart
 * on the Review Reservation screen.
 */
class AppliedAwardsTileItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<AppliedAwardsTileState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        AppliedAwardsTileContent(
            viewState = viewState,
            processIntent = processIntent,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            bookingRepository.booking()
                .distinctUntilChangedBy { it.reservation.appliedCertificates.hashCode().toString() }
                .collectLatest { booking ->
                    val appliedCertificates = booking.reservation.appliedCertificates
                    if (appliedCertificates.isNotEmpty()) {
                        val bodyText = contentResolver.getQuantityString(
                            R.plurals.RESERVATION_REVIEW_APPLIED_AWARDS_BODY_TEXT,
                            appliedCertificates.size,
                            appliedCertificates.size
                        )
                        updateState {
                            copy(
                                bodyText = bodyText,
                                visible = true
                            )
                        }
                    } else {
                        updateState { copy(visible = false) }
                    }
                    setInitialized(true)
                }
        }
    }

    override fun buildInitialState() = AppliedAwardsTileState()
}

@Composable
internal fun AppliedAwardsTileContent(
    viewState: AppliedAwardsTileState,
    processIntent: ReviewReservationIntentLambda,
) {
    if (!viewState.visible) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .semantics { role = Role.Button }
            .clickable {
                processIntent(ReviewReservationIntent.OnAppliedAwardsClicked)
            }
            .padding(vertical = generalDimens.space_large),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.RESERVATION_REVIEW_APPLIED_AWARDS_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            modifier = Modifier.weight(1f),
            inlineEndIcon = {
                Image(
                    painter = painterResource(R.drawable.ic_arrow_right_10),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.iconDefault),
                )
            },
        )
    }

    viewState.bodyText?.let { bodyText ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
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
                modifier = Modifier
                    .weight(1f)
                    .padding(start = generalDimens.space_medium),
            )
        }
    }

    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_demi_xlarge),
        thickness = generalDimens.border_width_thin,
        color = colors.divider,
    )
}

data class AppliedAwardsTileState(
    val bodyText: String? = null,
    val visible: Boolean = false,
)

@MrtPreview
@Composable
private fun AppliedAwardsTileContentPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            AppliedAwardsTileContent(
                viewState = AppliedAwardsTileState(
                    bodyText = "2 Free Night Awards Applied",
                    visible = true,
                ),
                processIntent = {},
            )
        }
    }
}
