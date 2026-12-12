package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.MessageToastView
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.extension.reduceHeight
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MemberBenefitItems
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.initSignedOutMemberLevelItems

object MyAccountSignedOutUi : BaseComposeUI<MyAccountSignedOutState, MyAccountSignedOutIntent>() {

    @Composable
    override fun BuildUI(
        state: MyAccountSignedOutState,
        processIntent: (MyAccountSignedOutIntent) -> Unit,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = colors.baseBackground),
        ) {
            val density = LocalDensity.current
            val spaceDemiXlarge = generalDimens.space_demi_xlarge
            val spaceXXlarge = generalDimens.space_xxlarge

            val scrollState = rememberScrollState()
            var contentBottomPadding by remember { mutableStateOf(0.dp) }

            val isShowToolBar by remember {
                derivedStateOf {
                    with(density) {
                        scrollState.value.toDp() >= spaceXXlarge
                    }
                }
            }

            HandleSystemBarTextColor(
                isShowToolBar = isShowToolBar,
                processIntent = processIntent,
            )

            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .reduceHeight(spaceDemiXlarge),
            ) {
                AccountHubSignedOutHeader(
                    modifier = Modifier
                        .offset(
                            y = with(density) {
                                scrollState.value.toDp()
                            },
                        ),
                    processIntent = processIntent,
                )

                AccountHubSignedOutContent(
                    modifier = Modifier
                        .offset(y = -spaceDemiXlarge)
                        .padding(
                            bottom = if (isShowToolBar) {
                                contentBottomPadding
                            } else {
                                0.dp
                            }
                        )
                        .noRippleClickable { /* avoid header clicking */ },
                    state = state,
                    processIntent = processIntent,
                )
            }

            AnimatedVisibility(
                visible = isShowToolBar,
                enter = slideInVertically { -it },
                exit = slideOutVertically { -it },
            ) {
                Text(
                    modifier = Modifier
                        .background(colors.contentBackground)
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(
                            top = 10.dp,
                            bottom = 14.dp,
                        ),
                    text = stringResource(R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    colorType = Text.ColorType.DEFAULT,
                    textAlign = TextAlign.Center,
                )
            }

            AnimatedVisibility(
                modifier = Modifier.align(Alignment.BottomCenter),
                visible = isShowToolBar,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                MessageToastView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged {
                            contentBottomPadding = with(density) {
                                it.height.toDp()
                            }
                        }
                        .padding(all = generalDimens.space_large),
                    iconResId = R.drawable.ic_login,
                    message = stringResource(R.string.SIGNED_OUT_ACCOUNT_SNACK_BAR_TITLE),
                    primaryButtonText = stringResource(R.string.LOGIN_PAGE_SIGNIN_BUTTON_TITLE),
                    secondaryButtonText = stringResource(R.string.DISCOVER_LOGIN_MESSAGE_REGISTER),
                    onPrimaryButtonClick = { processIntent(MyAccountSignedOutIntent.NavigateToSignIn) },
                    onSecondaryButtonClick = { processIntent(MyAccountSignedOutIntent.NavigateToJoin) },
                )
            }
        }
    }

    @Composable
    fun HandleSystemBarTextColor(
        isShowToolBar: Boolean,
        processIntent: (MyAccountSignedOutIntent) -> Unit,
    ) {
        val isDarkMode = isSystemInDarkTheme()
        val isAppearanceLightStatusBars by remember(isShowToolBar) {
            derivedStateOf {
                isDarkMode.not() && isShowToolBar
            }
        }
        LaunchedEffect(isAppearanceLightStatusBars) {
            processIntent(MyAccountSignedOutIntent.SwitchAppearanceLightStatusBars(isAppearanceLightStatusBars))
        }
    }
}

@MrtPreview
@Composable
private fun AccountSignedOutViewPreview() {
    BonvoyTheme {
        MyAccountSignedOutUi.BuildUI(
            state = MyAccountSignedOutState(
                memberBenefitItems = MemberBenefitItems(
                    benefitsCardItems = initSignedOutMemberLevelItems(),
                ),
            ),
            processIntent = { },
        )
    }
}
