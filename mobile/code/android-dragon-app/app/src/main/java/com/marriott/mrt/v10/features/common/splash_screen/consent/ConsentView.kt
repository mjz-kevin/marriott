package com.marriott.mrt.v10.features.common.splash_screen.consent

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.v10.features.common.splash_screen.LogoRevealState
import com.marriott.mrt.v10.features.common.splash_screen.MLogoRevealViewContent

@Composable
fun ConsentView(viewModel: StartUpConsentViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    if (state.consentRequired) {
        ConsentViewContent(
            state = state,
            onAgreeButtonClicked = remember { viewModel::onAgreeButtonClicked },
            onRejectButtonClicked = remember { viewModel::onRejectButtonClicked }
        )
    } else {
        MLogoRevealViewContent(LogoRevealState.LOADING)
    }
}

@Composable
fun ConsentViewContent(
    state: StartUpConsentState,
    onAgreeButtonClicked: () -> Unit,
    onRejectButtonClicked: () -> Unit,
) {
    val textStyles = LocalBonvoyTextStyles.current

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.contentBackground)
                .padding(vertical = generalDimens.space_xlarge)
        ) {
            Text(
                text = state.headerString,
                style = textStyles.textSubTitleXLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(generalDimens.space_demi_xlarge)
                    .padding(top = generalDimens.space_large)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = generalDimens.space_demi_xlarge)
            ) {
                items(state.startUpConsentTileItems.size) { item ->
                    ConsentTileItemView(state.startUpConsentTileItems[item])
                }
            }
            Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(generalDimens.space_small))
                PrimaryButton(
                    label = state.agreeButtonText,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    onAgreeButtonClicked()
                }
                Spacer(modifier = Modifier.height(generalDimens.space_small))
                Spacer(modifier = Modifier.height(generalDimens.space_small))
                SecondaryButton(
                    type = SecondaryButton.Type.LARGE,
                    label = state.rejectButtonText,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    onRejectButtonClicked()
                }
                Spacer(modifier = Modifier.height(generalDimens.space_small))
            }
        }
    }
}

@Composable
private fun ConsentTileItemView(item: StartUpConsentTileItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_small)
    ) {
        Text(
            text = item.bulletPoint,
            modifier = Modifier,
            style = textStyles.textBodySmall,
        )
        HtmlTagAText(
            htmlString = item.content,
            modifier = Modifier.padding(start = generalDimens.space_small),
            style = textStyles.textBodySmall,
            color = colors.defaultText
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun StartUpConsentScreenPreview() {
    BonvoyTheme {
        val viewState = StartUpConsentState(
            headerString = "温馨提示",
            agreeButtonText = "我同意",
            rejectButtonText = "我不同意",
            startUpConsentTileItems = listOf(
                StartUpConsentTileItem(
                    "",
                    """欢迎使用万豪旅享家手机应用程序。使用该应用程序需遵守《<a href="">使用条款</a>》、《<a href="">万豪旅享家细则及条款</a>》和《<a href="">万豪国际集团全球隐私声明</a>》》（下称“万豪政策”）。"""
                ),
                StartUpConsentTileItem("", ""),
                StartUpConsentTileItem("", "其中，《万豪国际集团全球隐私声明》当中规定了包括以下在内的重要内容："),
                StartUpConsentTileItem("", ""),
                StartUpConsentTileItem("1", "我们收集的数据"),
                StartUpConsentTileItem("2", "我们为何收集您的数据"),
                StartUpConsentTileItem("3", "我们何时及如何分享您的数据"),
                StartUpConsentTileItem("4", "您的数据由您选择：您的隐私偏好及权利"),
                StartUpConsentTileItem("5", "数据的跨境传输"),
                StartUpConsentTileItem("", ""),
                StartUpConsentTileItem(
                    "", "您可以点击以上万豪政策的链接阅读详细内容。\n" +
                    "如您希望使用应用程序，请点击“我同意\"确认您已经阅读并接受万豪政策。我们感谢您的理解与支持。"
                ),
            )
        )

        ConsentViewContent(state = viewState, {}, {})
    }
}
