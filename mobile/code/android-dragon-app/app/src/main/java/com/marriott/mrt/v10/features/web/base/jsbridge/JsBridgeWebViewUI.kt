package com.marriott.mrt.v10.features.web.base.jsbridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.MessageToastView
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.features.web.base.view.ComposeWebView

private const val ACTION_ICON_SIZE = 60

object JsBridgeWebViewUI : BaseComposeUI<JsBridgeWebViewState, JsBridgeWebViewIntent>() {

    @Composable
    override fun BuildUI(
        state: JsBridgeWebViewState,
        processIntent: (JsBridgeWebViewIntent) -> Unit,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.contentBackground)
                .statusBarsPadding(),
        ) {
            WebViewTopBar(
                modifier = Modifier.zIndex(1f),
                title = state.title.orEmpty(),
                onCloseClick = { processIntent(JsBridgeWebViewIntent.CloseIntent) },
            )
            HorizontalDivider(color = colors.divider)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clipToBounds(),
            ) {
                ComposeWebView(
                    url = state.url.orEmpty(),
                    headers = state.headers,
                    reloadKey = state.reloadKey,
                    navigationCommand = state.navigationCommand,
                    navigationCommandId = state.navigationCommandId,
                    shouldOverrideUrlLoading = { uri ->
                        val url = uri.toString()
                        if (DeepLinkUtils.isThirdPartyAppDeepLink(url)) {
                            processIntent(JsBridgeWebViewIntent.OpenThirdPartyAppIntent(url))
                            true
                        } else {
                            false
                        }
                    },
                    processIntent = processIntent,
                )
                if (state.showPartnerLoadingAnimation && state.partnerLoadingAnimationRes != null) {
                    PartnerLoadingOverlay(
                        animationRes = state.partnerLoadingAnimationRes,
                    )
                }
                if (state.showGeneralError) {
                    GeneralErrorOverlay(
                        onRetryClick = { processIntent(JsBridgeWebViewIntent.RetryLoadIntent) },
                    )
                }
                if (state.showLoadingProgress) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        progress = { state.loadingProgress / 100f },
                        color = colorResource(R.color.web_loading_progress),
                        trackColor = colorResource(R.color.web_loading_progress_track),
                        strokeCap = StrokeCap.Butt,
                    )
                }
            }
            HorizontalDivider(color = colors.divider)
            WebViewBottomBar(
                canGoBack = state.canGoBack,
                canGoForward = state.canGoForward,
                showShareButton = state.showShareButton,
                onGoBackClick = { processIntent(JsBridgeWebViewIntent.GoBackIntent) },
                onGoForwardClick = { processIntent(JsBridgeWebViewIntent.GoForwardIntent) },
                onShareClick = { processIntent(JsBridgeWebViewIntent.ShareIntent) },
                onRefreshClick = { processIntent(JsBridgeWebViewIntent.RefreshIntent) },
            )
        }
    }
}

@Composable
private fun WebViewTopBar(
    title: String,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(generalDimens.space_xxlarge)
            .background(colors.contentBackground)
            .padding(
                start = generalDimens.space_small,
                top = generalDimens.space_medium,
                bottom = generalDimens.space_medium,
                end = 56.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close_10),
            contentDescription = stringResource(R.string.CLOSE_ADA),
            tint = colors.iconDefault,
            modifier = Modifier
                .clickable(onClick = onCloseClick)
                .size(generalDimens.space_demi_xxlarge)
                .padding(generalDimens.space_demi_large),
        )
        Text(
            text = title,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_medium),
        )
    }
}

@Composable
private fun WebViewBottomBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    showShareButton: Boolean,
    onGoBackClick: () -> Unit,
    onGoForwardClick: () -> Unit,
    onShareClick: () -> Unit,
    onRefreshClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(generalDimens.space_xxlarge)
            .background(colors.contentBackground),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ActionIcon(iconResId = R.drawable.ic_back, enabled = canGoBack, onClick = onGoBackClick)
        ActionIcon(iconResId = R.drawable.ic_forward, enabled = canGoForward, onClick = onGoForwardClick)
        Box(modifier = Modifier.size(ACTION_ICON_SIZE.dp))
        if (showShareButton) {
            ActionIcon(iconResId = R.drawable.ic_share_10, onClick = onShareClick)
        } else {
            Box(modifier = Modifier.size(ACTION_ICON_SIZE.dp))
        }
        ActionIcon(iconResId = R.drawable.ic_renew_icon, onClick = onRefreshClick)
    }
}

@Composable
private fun ActionIcon(iconResId: Int, enabled: Boolean = true, onClick: () -> Unit) {
    val navigationIconButtonColors = IconButtonDefaults.iconButtonColors(
        contentColor = colors.iconDefault,
        disabledContentColor = colors.actionDisabled,
    )
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = navigationIconButtonColors,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            modifier = Modifier
                .size(ACTION_ICON_SIZE.dp)
                .padding(generalDimens.space_medium),
        )
    }
}

@Composable
private fun GeneralErrorOverlay(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.contentBackground),
        )
        MessageToastView(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(generalDimens.space_large),
            message = stringResource(R.string.WEBVIEW_LOAD_FAILED_HINT),
            primaryButtonText = stringResource(R.string.WEBVIEW_RETRY),
            onPrimaryButtonClick = onRetryClick,
        )
    }
}

@Composable
private fun PartnerLoadingOverlay(
    animationRes: Int,
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animationRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.contentBackground),
        contentAlignment = Alignment.Center,
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            contentScale = ContentScale.Fit,
        )
    }
}

@MrtPreview
@Composable
private fun JsBridgeWebViewPreview() {
    BonvoyTheme {
        JsBridgeWebViewUI.BuildUI(
            state = JsBridgeWebViewState(
                url = "https://www.marriott.com",
                title = "Webpage Title",
                loadingProgress = 40,
                showLoadingProgress = true,
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun JsBridgeWebViewErrorPreview() {
    BonvoyTheme {
        JsBridgeWebViewUI.BuildUI(
            state = JsBridgeWebViewState(
                url = "https://www.marriott.com",
                title = "Webpage Title",
                showGeneralError = true,
            ),
            processIntent = {},
        )
    }
}
