package com.marriott.mrt.v10.features.trips.sub_features.service_options.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Stepper
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsState
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsCommentBoxListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsSectionHeaderItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsStepperListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsWakeUpCallListItem

@Composable
fun ServiceOptionsView(viewModel: ServiceOptionsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ServiceOptionsViewContent(
            state = state, viewModel::navigateBack, viewModel::onSubmitButtonClick
    )
}

@Composable
fun ServiceOptionsViewContent(
        state: ServiceOptionsState, onBackClicked: () -> Unit, onSubmitClicked: () -> Unit
) {
    CollapsibleHeaderLayout(title = state.pageTitle, onLeftIconClicked = onBackClicked) {
        Column(
                Modifier
                        .fillMaxSize()
                        ) {
            LazyColumn(
                    Modifier
                            .weight(1f)
                            .background(colors.contentBackground)
                            .padding(
                                    bottom = generalDimens.space_xlarge
                            )
            ) {
                if (state.isRequestAdditional) {
                    item {
                        Spacer(Modifier.height(14.dp))
                    }
                }
                items(state.serviceOptionItems) { item ->
                    when (item) {
                        is ServiceOptionsStepperListItem -> ServiceOptionStepperListView(item)
                        is ServiceOptionsCommentBoxListItem -> ServiceOptionCommentBoxView(item)
                        is ServiceOptionsSectionHeaderItem -> Text(
                                text = item.description,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.MEDIUM,
                                modifier = Modifier
                                        .padding(horizontal = generalDimens.space_xlarge)
                                        .padding(bottom = generalDimens.space_medium)
                        )

                        is ServiceOptionsWakeUpCallListItem -> ServiceOptionWakeUpCallView(item)
                    }

                }
            }
            Divider(Modifier.padding(bottom = generalDimens.space_large))
            PrimaryButton(
                    modifier = Modifier
                            .padding(horizontal = generalDimens.space_xlarge)
                            .padding(bottom = generalDimens.space_demi_xlarge),
                    label = stringResource(id = state.submitRequestButtonTextResourceId),
                    loadingText = stringResource(id = state.loadingButtonTextResourceId),
                    isLoading = state.isSubmitButtonLoading
            ) {
                onSubmitClicked()
            }
        }
    }
}

@Composable
private fun ServiceOptionWakeUpCallView(item: ServiceOptionsWakeUpCallListItem) {
    ListLink(
            type = ListLink.Type.LARGE,
            modifier = Modifier.padding(
                    horizontal = generalDimens.space_xlarge
            ).padding(bottom = generalDimens.space_large),
            body = item.wakeUpCallTime ?: item.hintText,
            bodyStyle = item.wakeUpCallTime?.let { textStyles.textBodySmall } ?: textStyles.textBodySmall.copy(color = BonvoyTheme.colors.alternateText),
            header1 = stringResource(id = R.string.STAY_SERVICES_WAKE_UP_CALL_TITLE),
            horizontalDivider = true
    ) {
        item.getItemActionCallback().onWakeUpCallClicked()
    }
}

@Composable
private fun ServiceOptionStepperListView(item: ServiceOptionsStepperListItem) {
    // TODO - Refactor ServiceOptionsStepperListItem
    val itemCount by item.itemCountLD.observeAsState()
    Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge, vertical = generalDimens.space_medium),
            verticalAlignment = Alignment.CenterVertically
    ) {
        item.categoryType?.iconResourceId?.let {
            val iconTint = item.brandCodeForIcon?.let {
                BonvoyTheme.brandColor(
                        item.brandCodeForIcon
                ).icon
            } ?: colors.iconDefault

            Icon(
                    painter = painterResource(id = item.categoryType.iconResourceId),
                    contentDescription = null,
                    tint = iconTint
            )
        }
        Text(
                text = item.title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.padding(start = generalDimens.space_large)
        )
        Spacer(Modifier.weight(1f))
        Stepper(itemCount = itemCount.getOrDefault(),
                minusEnabled = itemCount.getOrDefault() != 0,
                plusEnabled = itemCount.getOrDefault() < item.maxItemCount,
                onMinusClick = { item.onMinusClick() },
                onPlusClick = { item.onPlusClick() }
        )
    }
    if (item.showDividerLD.value == true) {
        Divider(Modifier.padding(horizontal = generalDimens.space_xlarge))
    }
}

@Composable
private fun ServiceOptionCommentBoxView(item: ServiceOptionsCommentBoxListItem) {
    val commentText by item.commentBoxText.observeAsState()
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(top = generalDimens.space_medium)
    ) {

        TextField(
                type = TextField.Type.CLEAR,
                text = commentText.getOrDefault(),
                hint = stringResource(
                        if (item.isValetServiceRequestCategory) R.string.STAY_SERVICES_VALET_TICKET_NUMBER_TEXTFIELD else R.string.STAY_SERVICES_COMMENT_TEXTFIELD
                ),
                imeAction = ImeAction.Done,
                onValueChange = { item.commentBoxText.value = it })
    }
}

@Preview
@Composable
fun ServiceOptionsViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            ServiceOptionsViewContent(state = ServiceOptionsState(serviceOptionItems = listOf(
                    ServiceOptionsStepperListItem(
                            categoryType = ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY,
                            title = "Wake-Up Call",
                            brandCodeForIcon = null,
                            maxItemCount = 5
                    ))), {}, {})
        }
    }
}