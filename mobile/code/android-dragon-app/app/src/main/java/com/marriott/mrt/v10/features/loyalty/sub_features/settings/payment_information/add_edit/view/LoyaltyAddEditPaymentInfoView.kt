package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileActions
import com.marriott.mrt.v10.features.booking.adapter_model.CardActionTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoViewModel

@Composable
fun LoyaltyAddEditPaymentInfoView(viewModel: LoyaltyAddEditPaymentInfoViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    LoyaltyAddEditPaymentInfoViewContent(
            toolbarTitle = state.toolbarTitle?.let { stringResource(it) } ?: "",
            showSkeleton = state.showSkeletonView,
            skeletonListItemCount = state.skeletonListItems.count(),
            editMode = state.isEditMode,
            showScanCta = state.showScanCardButton,
            scanCardItem = viewModel.scanCardItem,
            creditCardNumberErrorsResId = state.creditCardNumberError,
            creditCardNumber = state.creditCardNumber,
            cardTypeErrorResId = state.cardTypeError,
            cardTypeOptions = state.cardTypeOptions,
            cardTypeIndex = viewModel.cardTypeIndex.value ?: -1,
            onCardTypeSelected = { index -> viewModel.cardTypeIndex.postValue(index) },
            expirationDateErrorResId = state.expirationDateError,
            expirationDate = state.expirationDate,
            zipCodeErrorResId = state.zipCodeError,
            zipCode = state.zipCode,
            cardPurposeErrorResId = state.cardPurposeError,
            cardPurposeOptions = state.cardPurposeOptions,
            cardPurposeIndex = viewModel.cardPurposeIndex.value ?: -1,
            onCardPurposeSelected = { index -> viewModel.cardPurposeIndex.postValue(index) },
            cardNickname = state.cardNickname,
            showPrimaryCardToggle = state.shouldDisplayPrimaryCardToggle,
            isPrimaryCard = state.isPreferred,
            inputsValid = state.areInputsValid,
            loading = state.isSaveButtonLoading,
            onBackClicked = viewModel::onBackClicked,
            onCreditCardNumberChanged = viewModel.onCreditCardNumberChanged,
            onExpirationDateChanged = viewModel.onExpirationDateChanged,
            onZipCodeChanged = viewModel.onZipCodeChanged,
            onCardNicknameChanged = viewModel.onCardNicknameChanged,
            onPrimaryCardChanged = viewModel::onPrimaryCardChanged,
            onDeleteCardClicked = viewModel::onDeleteCardClicked,
            onSaveClicked = viewModel::onDoneClicked
    )
}

@Composable
fun LoyaltyAddEditPaymentInfoViewContent(
        toolbarTitle: String, showSkeleton: Boolean, skeletonListItemCount: Int, editMode: Boolean,
        showScanCta: Boolean,
        scanCardItem: CardActionTileItem,
        @StringRes creditCardNumberErrorsResId: Int? = null,
        creditCardNumber: String? = null,
        @StringRes cardTypeErrorResId: Int? = null,
        cardTypeOptions: List<String>,
        cardTypeIndex: Int,
        onCardTypeSelected: (Int) -> Unit,
        @StringRes expirationDateErrorResId: Int? = null,
        expirationDate: String? = null,
        @StringRes zipCodeErrorResId: Int? = null,
        zipCode: String? = null,
        @StringRes cardPurposeErrorResId: Int? = null,
        cardPurposeOptions: List<String>,
        cardPurposeIndex: Int,
        onCardPurposeSelected: (Int) -> Unit,
        cardNickname: String? = null,
        showPrimaryCardToggle: Boolean,
        isPrimaryCard: Boolean,
        inputsValid: Boolean,
        loading: Boolean, onBackClicked: () -> Unit,
        onCreditCardNumberChanged: (String) -> Unit,
        onExpirationDateChanged: (String) -> Unit,
        onZipCodeChanged: (String) -> Unit,
        onCardNicknameChanged: (String) -> Unit,
        onPrimaryCardChanged: () -> Unit,
        onDeleteCardClicked: () -> Unit,
        onSaveClicked: () -> Unit
) {
    var typeIndex by remember { mutableIntStateOf(cardTypeIndex) }
    var purposeIndex by remember { mutableIntStateOf(cardPurposeIndex) }
    val MAX_NUMBER_LENGTH = 19
    val MAX_EXP_LENGTH = 5

    LaunchedEffect(cardTypeIndex) {
        typeIndex = cardTypeIndex
    }

    LaunchedEffect(cardPurposeIndex) {
        purposeIndex = cardPurposeIndex
    }

    CollapsibleHeaderLayout(
            title = toolbarTitle, onLeftIconClicked = onBackClicked,
            leftIcon = R.drawable.ic_close_10
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
                        .padding(horizontal = generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
        ) {
            if (!showSkeleton) {
                Column(
                        Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .testTag("pageScroll"),
                        verticalArrangement = Arrangement.Top
                ) {
                    if (editMode) {
                        Text(
                                text = stringResource(
                                        id = R.string.EDIT_PROFILE_NOTICE_PART_ONE_LABEL_TEXT
                                ), type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                                modifier = Modifier.padding(top = generalDimens.space_medium)
                        )
                        Divider(modifier = Modifier.padding(top = generalDimens.space_large))
                    }
                    if (showScanCta) {
                        Card(
                                type = Card.Type.TYPE_2,
                                onClick = { (scanCardItem.getItemActionCallback() as CardActionTileActions).onActionTileClicked() },
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 20.dp)
                        ) {
                            Row(
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                    horizontal = generalDimens.space_xlarge,
                                                    vertical = generalDimens.space_demi_xlarge
                                            ), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                            ) {
                                Image(
                                        painter = painterResource(
                                                id = scanCardItem.startIconResId
                                        ), contentDescription = "",
                                        colorFilter = ColorFilter.tint(
                                                colorResource(
                                                        id = scanCardItem.startIconColorResId
                                                )
                                        ), modifier = Modifier.padding(end = 20.dp).testTag("scanCardIcon")
                                )
                                Text(
                                        text = stringResource(id = scanCardItem.labelResId),
                                        type = Text.Type.SUB_TITLE, textSize = Text.Size.LARGE
                                )
                            }
                        }
                    }
                    TextField(
                            type = TextField.Type.CLEAR,
                            text = TextFieldValue(
                                creditCardNumber ?: "",
                                TextRange(creditCardNumber?.length.getOrDefault())
                            ),
                            onValueChange = {
                                onCreditCardNumberChanged(
                                        it.text.take(MAX_NUMBER_LENGTH)
                                )
                            },
                            inputType = TextField.InputType.NUMBER_PASSWORD,
                            hint = stringResource(
                                    id = R.string.CREDIT_CARD_GUEST_INFO_CREDIT_CARD_NUMBER_TITLE
                            ),
                            error = creditCardNumberErrorsResId?.let { stringResource(id = it) },
                            onFocusChanged = { focusState ->
                                if (focusState.hasFocus && editMode &&
                                    creditCardNumber?.removeWhitespace()?.isDigitsOnly() == false
                                ) {
                                    onCreditCardNumberChanged("")
                                }
                            },
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .testTag("creditCardNumberField")
                    )
                    TextField(
                            type = TextField.Type.DROPDOWN,
                            text = if (typeIndex >= 0 && typeIndex < cardTypeOptions.size) cardTypeOptions.get(
                                    typeIndex
                            ) else "",
                            dropdownItems = cardTypeOptions,
                            onValueChange = {},
                            onDropdownItemSelected = { index, _ ->
                                typeIndex = index
                                onCardTypeSelected(index)
                            },
                            hint = stringResource(R.string.CREDIT_CARD_PROFILE_TYPE),
                            error = cardTypeErrorResId?.let { stringResource(id = it) },
                            modifier = Modifier.padding(top = generalDimens.space_large).testTag("cardTypeField")
                    )
                    TextField(
                            text = TextFieldValue(
                                expirationDate ?: "",
                                TextRange(expirationDate?.length.getOrDefault())
                            ),
                            onValueChange = { onExpirationDateChanged(it.text.take(MAX_EXP_LENGTH)) },
                            inputType = TextField.InputType.NUMBER_PASSWORD,
                            hint = stringResource(
                                    id = R.string.CREDIT_CARD_GUEST_INFO_CREDIT_CARD_EXPIRATION_TITLE
                            ),
                            error = expirationDateErrorResId?.let { stringResource(id = it) },
                            modifier = Modifier.padding(top = generalDimens.space_large).testTag("cardExpField")
                    )
                    TextField(
                            text = zipCode ?: "",
                            onValueChange = onZipCodeChanged,
                            inputType = TextField.InputType.TEXT,
                            hint = stringResource(id = R.string.CREDIT_CARD_POSTAL_CODE),
                            error = zipCodeErrorResId?.let { stringResource(id = it) },
                            modifier = Modifier.padding(top = generalDimens.space_large).testTag("zipCodeField")
                    )
                    TextField(
                            type = TextField.Type.DROPDOWN,
                            text = if (purposeIndex >= 0 && purposeIndex < cardPurposeOptions.size) cardPurposeOptions.get(
                                    purposeIndex
                            ) else "",
                            dropdownItems = cardPurposeOptions,
                            onValueChange = {},
                            onDropdownItemSelected = { index, _ ->
                                purposeIndex = index
                                onCardPurposeSelected(index)
                            },
                            hint = stringResource(R.string.CREDIT_CARD_PURPOSE),
                            error = cardPurposeErrorResId?.let { stringResource(id = it) },
                            modifier = Modifier.padding(top = generalDimens.space_large).testTag("purposeField")
                    )
                    TextField(
                            text = cardNickname ?: "",
                            onValueChange = onCardNicknameChanged,
                            inputType = TextField.InputType.TEXT,
                            hint = stringResource(id = R.string.CREDIT_CARD_NICK_NAME),
                            modifier = Modifier.padding(top = generalDimens.space_large).testTag("nickNameField")
                    )
                    if (showPrimaryCardToggle) {
                        ListSwitch(
                                checked = isPrimaryCard, title = stringResource(
                                id = R.string.MANAGE_PAYMENT_PREFERRED_CARD_TITLE
                        ), modifier = Modifier.padding(vertical = generalDimens.space_demi_xlarge)
                                .testTag("primaryCardSwitch")
                        ) { _ ->
                            onPrimaryCardChanged()
                        }
                    }
                    if (editMode) {
                        Divider()
                        SecondaryButton(
                                type = SecondaryButton.Type.SMALL,
                                label = stringResource(
                                        id = R.string.CREDIT_CARD_REMOVE_ALERT_TITLE
                                ),
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge)
                                        .testTag("removeCardButton")
                        ) {
                            onDeleteCardClicked()
                        }
                    }
                    Text(
                            text = stringResource(id = R.string.CREDIT_CARD_INFORMATION_TITLE),
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(top = generalDimens.space_xlarge)
                    )
                    Text(
                            text = stringResource(id = R.string.CREDIT_CARD_INFORMATION_SUMMARY),
                            type = Text.Type.BODY,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier.padding(
                                    top = generalDimens.space_medium,
                                    bottom = generalDimens.space_xlarge
                            ).testTag("agreementNote")
                    )
                }
            } else {
                LazyColumn(
                        modifier = Modifier
                                .padding(top = generalDimens.space_demi_xlarge)
                                .weight(1f)
                ) {
                    item {
                        PaymentInfoSkeletonLoader()
                        Spacer(Modifier.padding(top = generalDimens.space_demi_xlarge))
                    }
                    items(skeletonListItemCount) {
                        Column {
                            PaymentInfoSkeletonLoader()
                            Divider(Modifier.padding(top = 21.dp))
                        }
                    }
                }
            }
            Divider(
                    Modifier
                            .padding(bottom = 16.dp)
            )
            PrimaryButton(
                    modifier = Modifier
                            .padding(bottom = generalDimens.space_demi_xlarge)
                            .testTag("doneButton"),
                    enabled = inputsValid,
                    isLoading = loading,
                    label = stringResource(id = R.string.DONE_BUTTON_TITLE),
                    loadingText = stringResource(id = R.string.GENERAL_SAVING_BUTTON),
                    onClick = onSaveClicked
            )
        }
    }
}

@Composable
private fun PaymentInfoSkeletonLoader() {
    SkeletonLoader(
            Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .size(width = 76.dp, height = 8.dp)
                    .clip(
                            RoundedCornerShape(6.dp)
                    )
    )
    SkeletonLoader(
            Modifier
                    .padding(top = generalDimens.space_large)
                    .size(width = 211.dp, height = 8.dp)
                    .clip(
                            RoundedCornerShape(6.dp)
                    )

    )
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LoyaltyAddEditPaymentInfoViewPreview() {
    BonvoyTheme {
        LoyaltyAddEditPaymentInfoViewContent(
                toolbarTitle = "Add a Card",
                showSkeleton = false,
                skeletonListItemCount = 5,
                editMode = false,
                showScanCta = true,
                scanCardItem = CardActionTileItem(
                        startIconResId = R.drawable.ic_camera_10,
                        labelResId = R.string.SCAN_CARD_HEADER_LABEL,
                        actions = object : CardActionTileActions {
                            override fun onActionTileClicked() {
                                //
                            }
                        }),
                creditCardNumberErrorsResId = null,
                creditCardNumber = "",
                cardTypeErrorResId = null,
                cardTypeOptions = listOf("Visa", "Mastercard", "Discover"),
                cardTypeIndex = -1,
                onCardTypeSelected = {},
                expirationDateErrorResId = null,
                expirationDate = "",
                zipCodeErrorResId = null,
                zipCode = "",
                cardPurposeErrorResId = null,
                cardPurposeOptions = listOf("Business", "Personal"),
                cardPurposeIndex = -1,
                onCardPurposeSelected = {},
                cardNickname = "",
                showPrimaryCardToggle = true,
                isPrimaryCard = false,
                inputsValid = false,
                loading = false,
                onBackClicked = {},
                onCreditCardNumberChanged = {},
                onExpirationDateChanged = {},
                onZipCodeChanged = {},
                onCardNicknameChanged = {},
                onPrimaryCardChanged = {},
                onDeleteCardClicked = {},
                onSaveClicked = {})
    }
}