package com.marriott.mrt.v10.features.home.inapp_notice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun HomeNoticeView(
    modifier: Modifier = Modifier,
    noticeUIState: HomeNoticeUIState,
    onHyperLickClick: (String) -> Unit,
    onCtaClick: (String) -> Unit,
    onClose: () -> Unit
) {
    Card(
        type = Card.Type.TYPE_4,
        modifier = modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (noticeUIState.isUrgent) {
                Box(
                    Modifier
                        .height(5.dp)
                        .fillMaxWidth()
                        .background(StaticBonvoyColors.alert_10)
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BonvoyTheme.generalDimens.space_large)
            ) {
                NoticeHeader(title = noticeUIState.title, onClose = onClose)
                NoticeBody(
                    modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium),
                    content = noticeUIState.content,
                    onHyperLickClick = onHyperLickClick
                )
                if (noticeUIState.ctaCopy.isNotEmpty() && noticeUIState.ctaDestination.isNotEmpty()) {
                    NoticeTextButtonWithArrow(
                        label = noticeUIState.ctaCopy,
                        destination = noticeUIState.ctaDestination,
                        contentColor = BonvoyTheme.colors.defaultText,
                        modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_large),
                        clickAction = onCtaClick
                    )
                } else {
                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
                }

            }
        }
    }
}

@Composable
private fun NoticeHeader(
    modifier: Modifier = Modifier,
    title: String,
    onClose: () -> Unit
) {
    Box(
        modifier
            .padding(
                top = BonvoyTheme.generalDimens.space_large,
                bottom = BonvoyTheme.generalDimens.space_demi_large
            )
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )

            Spacer(Modifier.weight(1f))

            Icon(
                painter = painterResource(R.drawable.ic_close_10),
                contentDescription = null,
                modifier = Modifier
                    .size(BonvoyTheme.generalDimens.space_large)
                    .clickable(onClick = onClose),
                tint = BonvoyTheme.colors.defaultText
            )
        }
    }
}

@Composable
private fun NoticeBody(
    modifier: Modifier = Modifier,
    content: String,
    onHyperLickClick: (String) -> Unit
) {
    val annoText = AnnotatedString.fromHtml(
        htmlString = content,
        linkStyles = TextLinkStyles(
            style = SpanStyle(
                textDecoration = TextDecoration.Underline
            )
        ),
        linkInteractionListener = { linkAnnotation ->
            val url = (linkAnnotation as LinkAnnotation.Url).url
            onHyperLickClick(url)
        }
    )
    Text(
        text = annoText,
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.ALTERNATE,
        modifier = modifier
    )
}

@Composable
private fun NoticeTextButtonWithArrow(
    label: String,
    destination: String,
    contentColor: Color,
    modifier: Modifier = Modifier,
    clickAction: (String) -> Unit
) {
    Row(
        modifier = modifier.clickable {
            clickAction(destination)
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        val textStyle = textStyles.textButtonSmall.copy(
            color = contentColor
        )
        Text(
            text = label,
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            painter = painterResource(R.drawable.ic_forward_arrow_10),
            contentDescription = null,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(16.dp),
            tint = textStyle.color
        )
    }
}

@MrtPreview
@Composable
private fun HomeNoticeViewPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeNoticeView(
                noticeUIState = HomeNoticeUIState(
                    title = "长通知",
                    content = "我们将于2025年12月5日中午12点至12月5日下午4点进行系统维护。在此期间，您的会员账号将被暂时自动登出。维护结束后，您可尝试重新登录。Hello, visit us <a " +
                        "href=\"https://www.marriott.com\">here the link</a>\"，谢谢。",
                    isUrgent = false,
                    ctaCopy = "查看酒店",
                    ctaDestination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                ),
                onHyperLickClick = {},
                onCtaClick = {},
                onClose = {}
            )

            HomeNoticeView(
                noticeUIState = HomeNoticeUIState(
                    title = "短通知",
                    content = "Hello, visit us <a href=\"https://www.marriott.com\">here the link</a>\"，谢谢。",
                    isUrgent = true,
                    ctaCopy = "查看酒店",
                    ctaDestination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                ),
                onHyperLickClick = {},
                onCtaClick = {},
                onClose = {}
            )

            HomeNoticeView(
                noticeUIState = HomeNoticeUIState(
                    title = "短通知无跳转",
                    content = "Hello, visit us <a href=\"https://www.marriott.com\">here the link</a>\"，谢谢。",
                    isUrgent = true,
                    ctaCopy = "",
                    ctaDestination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                ),
                onHyperLickClick = {},
                onCtaClick = {},
                onClose = {}
            )
        }
    }
}
