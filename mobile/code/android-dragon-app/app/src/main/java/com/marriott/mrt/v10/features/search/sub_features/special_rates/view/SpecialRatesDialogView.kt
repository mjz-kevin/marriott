package com.marriott.mrt.v10.features.search.sub_features.special_rates.view

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesState
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesSubHeaderTileItem
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesTileItem
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesViewModel
import kotlinx.coroutines.delay

@Composable
fun SpecialRatesDialogView(viewModel: SpecialRatesViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SpecialRatesDialogViewContent(
        state = state,
        onDismiss = viewModel::onCancelClicked,
        onRateCodeInputChanged = viewModel::onRateCodeInputChanged,
        onCodeInputDone = viewModel::processRateCode,
        onRateEditClick = viewModel::onEditClicked,
        onSelectRateCode = viewModel::onSpecialRateItemSelected,
        onDeleteRateCode = viewModel::onSpecialRateDeleteClick,
        onRemember = viewModel::onRememberClicked,
        onApply = viewModel::onApplyClicked,
        onEdit = viewModel::onDialogEditButtonClicked
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SpecialRatesDialogViewContent(
    state: SpecialRatesState,
    onDismiss: () -> Unit,
    onRateCodeInputChanged: (String) -> Unit,
    onCodeInputDone: () -> Unit,
    onRateEditClick: () -> Unit,
    onSelectRateCode: (SpecialRatesTileItem) -> Unit,
    onDeleteRateCode: (String) -> Unit,
    onRemember: () -> Unit,
    onApply: () -> Unit,
    onEdit: () -> Unit
) {
    var isEditMode by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.rateCodeProcessed) {
        if (state.rateCodeProcessed) {
            focusManager.clearFocus()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(state.editTextResId) {
        isEditMode = state.editTextResId == R.string.DONE_BUTTON_TITLE
    }

    Column(
        Modifier
            .nestedScroll(rememberNestedScrollInteropConnection())
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                colors.contentBackground,
                RoundedCornerShape(
                    generalDimens.border_radius_demi_xlarge,
                    generalDimens.border_radius_demi_xlarge
                )
            )
            .semantics { testTagsAsResourceId = true },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .padding(top = generalDimens.space_medium)
                    .size(47.dp, 4.dp)
                    .align(Alignment.TopCenter)
                    .background(colors.iconAlt, RoundedCornerShape(50))
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(generalDimens.space_xxlarge)
                    .padding(
                        bottom = generalDimens.space_large
                    )
            ) {
                Icon(
                    painterResource(R.drawable.ic_close_10),
                    stringResource(R.string.CLOSE_ADA),
                    tint = colors.iconDefault,
                    modifier = Modifier
                        .padding(
                            start = generalDimens.space_xlarge,
                        )
                        .clickable { onDismiss() }
                        .align(Alignment.BottomStart)
                        .testTag("close")
                )
                Text(
                    text = stringResource(R.string.SPECIAL_RATES_LABEL),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .testTag("bottomSheetTitle")
                )
                state.editTextResId?.let {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = generalDimens.space_xlarge),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(label = stringResource(it)) {
                            onEdit()
                            isEditMode = !isEditMode
                        }
                    }
                }
            }
        }
        Divider()

        // Content
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(
                    top = generalDimens.space_large,
                    bottom = generalDimens.space_demi_xlarge
                ),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge)
        ) {
            items(state.rateCheckboxItems) { rateCodeItem ->
                key(rateCodeItem.getItemId()) {
                    when (rateCodeItem) {
                        is SpecialRatesTileItem -> RateCodeOptionView(
                            rateCodeItem = rateCodeItem,
                            isEditMode = isEditMode,
                            maxRatesReached = state.selectedCount == state.maxSelectableRates,
                            onSelect = onSelectRateCode,
                            onDelete = onDeleteRateCode
                        )

                        is SpecialRatesSubHeaderTileItem -> RateCodeSubHeaderView(
                            rateCodeItem = rateCodeItem, onEdit = onRateEditClick
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = generalDimens.space_small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            text = state.rateCodeInput,
                            onValueChange = { value ->
                                onRateCodeInputChanged(value)
                            },
                            hint = stringResource(R.string.ADD_SPECIAL_RATES_LABEL),
                            imeAction = ImeAction.Done,
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onCodeInputDone()
                                },
                                onGo = {
                                    onCodeInputDone()
                                },
                                onNext = {
                                    onCodeInputDone()
                                },
                                onSend = {
                                    onCodeInputDone()
                                }
                            ),
                            inputType = TextField.InputType.TEXT_CAP_CHAR,
                            singleLine = true,
                            error = state.errorMessage,
                            modifier = Modifier.weight(1f)
                        )
                        state.errorMessage?.let {
                            Spacer(Modifier.width(generalDimens.space_demi_xlarge))
                        } ?: TextButton(label = stringResource(R.string.GENERAL_ADD_BUTTON)) {
                            onCodeInputDone()
                        }
                    }
                    if (state.isRateCodeLoading) {
                        DotsWaveLoader(Modifier.padding(top = generalDimens.space_medium))
                    }
                }
            }
        }
        Divider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = generalDimens.space_large,
                    horizontal = generalDimens.space_xlarge
                )
                .clickable {
                    onRemember()
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.SEARCH_FILTER_SAVE_FOR_FUTURE_SEARCHES),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.weight(1f)
            )
            Checkbox(
                checked = state.shouldSave,
                modifier = Modifier.size(generalDimens.space_demi_xlarge)
            ) {
                onRemember()
            }
        }
        PrimaryButton(
            label = stringResource(R.string.APPLY_3_0),
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(bottom = generalDimens.space_demi_xlarge)
        ) {
            keyboardController?.hide()
            onApply()
        }
    }
}

@Suppress("LongComposableMethod", "CyclomaticComplexMethod")
@Composable
fun RateCodeOptionView(
    rateCodeItem: SpecialRatesTileItem,
    isEditMode: Boolean = false,
    maxRatesReached: Boolean = false,
    onSelect: (SpecialRatesTileItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(showError) {
        if (showError) {
            delay(2000)
            showError = false
        }
    }

    Row(Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (!isEditMode) {
                            if (!maxRatesReached || rateCodeItem.isChecked) {
                                onSelect(rateCodeItem)
                            } else {
                                showError = true
                            }
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditMode && rateCodeItem.isUserAddedRateCode) {
                    Image(
                        painter = painterResource(R.drawable.action_icon_remove),
                        contentDescription = stringResource(R.string.DELETE_ADA),
                        modifier = Modifier
                            .padding(end = generalDimens.space_large)
                            .size(generalDimens.space_large)
                            .clickable {
                                onDelete(rateCodeItem.rateName)
                            }
                    )
                }
                Text(
                    text = rateCodeItem.rateName,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 1,
                    colorType = Text.ColorType.CUSTOM(
                        if (!maxRatesReached || rateCodeItem.isChecked) colors.actionBackground else colors.actionDisabledAlternate
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = generalDimens.space_medium)
                )
                if (!isEditMode || !rateCodeItem.isUserAddedRateCode) {
                    val enabled = !isEditMode &&
                        (rateCodeItem.isUsePoints || !maxRatesReached || rateCodeItem.isChecked)
                    androidx.compose.material3.Checkbox(
                        checked = rateCodeItem.isChecked,
                        colors = CheckboxDefaults.colors(
                            checkedColor = if (enabled) colors.actionBackground else colors.actionDisabled,
                            uncheckedColor = if (enabled) colors.checkboxUnchecked else colors.actionDisabled,
                            checkmarkColor = colors.baseBackground
                        ),
                        modifier = Modifier.size(generalDimens.space_demi_xlarge),
                        onCheckedChange = {
                            if (enabled) {
                                onSelect(rateCodeItem)
                            } else if (!isEditMode) {
                                showError = true
                            }
                        }
                    )
                }
            }
            if (showError) {
                Row(Modifier.padding(top = generalDimens.space_small)) {
                    Icon(
                        painterResource(
                            R.drawable.ic_alert
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = generalDimens.space_small)
                            .size(generalDimens.space_large),
                        tint = colors.errorText
                    )
                    Text(
                        text = stringResource(
                            R.string.SEARCH_OPTIONS_TOO_MANY_RATES_ALERT_MESSAGE_SHORT
                        ),
                        type = Text.Type.ERROR,
                        textSize = Text.Size.XX_SMALL,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (rateCodeItem.isDividerVisible) {
                Divider(
                    Modifier
                        .padding(top = generalDimens.space_demi_xlarge)
                        .height(generalDimens.border_width_hairline)
                )
            }
        }
    }
}

@Composable
fun RateCodeSubHeaderView(
    rateCodeItem: SpecialRatesSubHeaderTileItem,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(
                rateCodeItem.subHeader, rateCodeItem.maxSelectableRates ?: ""
            ),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.LARGE,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            modifier = Modifier.padding(end = generalDimens.space_small)
        )
        rateCodeItem.editTextRes?.let {
            TextButton(
                label = stringResource(it),
                padding = PaddingValues(0.dp),
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_large)
                    .heightIn(min = generalDimens.space_xlarge)
            ) {
                onEdit()
            }
        }
    }
}

@Composable
fun DotsWaveLoader(
    modifier: Modifier = Modifier,
    dotCount: Int = 3,
    dotSize: Dp = 4.dp,
    space: Dp = 8.dp,
    animationDelay: Int = 100
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(space)) {
        for (i in 0 until dotCount) {
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        easing = LinearEasing,
                        delayMillis = i * animationDelay
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_alpha_$i"
            )

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = alpha))
            )
        }
    }
}

@Preview
@Composable
fun SpecialRatesDialogViewPreview() {
    BonvoyTheme {
        SpecialRatesDialogViewContent(
            SpecialRatesState(
                editTextResId = R.string.GENERAL_EDIT,
                rateCheckboxItems = listOf(
                    SpecialRatesTileItem(
                        "Senior Discount",
                        initialIsChecked = false,
                        isChecked = false,
                        isUserAddedRateCode = true,
                        isDividerVisible = true,
                        isUsePoints = false,
                    ),
                    SpecialRatesTileItem(
                        "AAA/AARP",
                        initialIsChecked = false,
                        isChecked = false,
                        isUsePoints = true,
                    )
                )
            ),
            onDismiss = {},
            onRateCodeInputChanged = {},
            onCodeInputDone = {},
            onRateEditClick = {},
            onSelectRateCode = {},
            onDeleteRateCode = {},
            onRemember = {},
            onApply = {},
            onEdit = {})
    }
}