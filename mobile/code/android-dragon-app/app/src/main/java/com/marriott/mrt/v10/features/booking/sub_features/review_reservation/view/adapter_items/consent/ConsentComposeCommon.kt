package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.Text.ColorType
import com.marriott.mrt.bonvoy_components.composables.Text.Size
import com.marriott.mrt.bonvoy_components.composables.Text.Type
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.BaseCnAndVnConsentProvider.Companion.LEFT_BOOK_TITLE_MARKS_IN_CN
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.BaseCnAndVnConsentProvider.Companion.RIGHT_BOOK_TITLE_MARKS_IN_CN
import java.util.regex.Pattern

@Composable
internal fun ConsentAgreementCheckbox(
    isChecked: Boolean,
    showsError: Boolean,
    onClick: () -> Unit,
) {
    val checkboxColors = if (showsError) {
        CheckboxDefaults.colors(
            checkedColor = colors.errorText,
            uncheckedColor = colors.errorText,
            checkmarkColor = colors.baseBackground,
            disabledCheckedColor = colors.errorText,
            disabledUncheckedColor = colors.errorText,
            disabledIndeterminateColor = colors.errorText,
        )
    } else {
        CheckboxDefaults.colors(
            checkedColor = colors.actionBackground,
            uncheckedColor = colors.checkboxUnchecked,
            checkmarkColor = colors.baseBackground,
            disabledCheckedColor = colors.actionBackground,
            disabledUncheckedColor = colors.checkboxUnchecked,
            disabledIndeterminateColor = colors.actionBackground,
        )
    }

    Checkbox(
        checked = isChecked,
        onCheckedChange = null,
        enabled = false,
        colors = checkboxColors,
        modifier = Modifier
            .size(generalDimens.space_demi_xlarge)
            .noRippleClickable(onClick = onClick),
    )
}

@Composable
internal fun ConsentHyperlinkText(
    @StringRes contentResId: Int,
    linkList: List<ConsentHyperlink>,
    onLinkClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = stringResource(contentResId)
    val linkRanges = findLinkRanges(content = content, linkList = linkList)

    val defaultTextColor = colors.defaultText
    val alternateTextColor = colors.alternateText

    val annotatedText = remember(
        content,
        linkRanges,
        defaultTextColor,
        alternateTextColor,
    ) {
        buildHyperlinkAnnotatedString(
            content = content,
            linkRanges = linkRanges,
            defaultTextColor = defaultTextColor,
            alternateTextColor = alternateTextColor,
            onLinkClicked = onLinkClicked,
        )
    }

    Text(
        modifier = modifier,
        text = annotatedText,
        type = Type.BODY,
        textSize = Size.X_SMALL,
        colorType = ColorType.CUSTOM(Color.Unspecified),
    )
}

@Composable
internal fun ConsentHyperlink.linkText(): String =
    resolveConsentLinkText(
        linkTextResId = linkTextResId,
        wrapWithCnBookTitleMarks = wrapWithCnBookTitleMarks,
    )

@Composable
internal fun resolveConsentLinkText(
    @StringRes linkTextResId: Int,
    wrapWithCnBookTitleMarks: Boolean,
): String {
    val text = stringResource(linkTextResId)
    return if (wrapWithCnBookTitleMarks && LocaleUtils.isChineseLocale()) {
        "$LEFT_BOOK_TITLE_MARKS_IN_CN$text$RIGHT_BOOK_TITLE_MARKS_IN_CN"
    } else {
        text
    }
}

internal fun buildHyperlinkAnnotatedString(
    content: String,
    linkRanges: List<ConsentLinkRange>,
    defaultTextColor: Color,
    alternateTextColor: Color,
    onLinkClicked: (String) -> Unit,
): AnnotatedString {
    val bodySpanStyle = BonvoyStaticTextStyles.textBodyXSmall(color = alternateTextColor).toSpanStyle()
    val linkSpanStyle = bodySpanStyle.copy(color = defaultTextColor)

    return buildAnnotatedString {
        var currentIndex = 0
        linkRanges.forEach { range ->
            if (currentIndex < range.start) {
                appendStyledText(
                    text = content.substring(
                        startIndex = currentIndex,
                        endIndex = range.start,
                    ),
                    style = bodySpanStyle,
                )
            }
            appendLinkedText(
                text = content.substring(
                    startIndex = range.start,
                    endIndex = range.end,
                ),
                style = linkSpanStyle,
                linkUrl = range.linkUrl,
                onLinkClicked = onLinkClicked,
            )
            currentIndex = range.end
        }
        if (currentIndex < content.length) {
            appendStyledText(
                text = content.substring(startIndex = currentIndex),
                style = bodySpanStyle,
            )
        }
    }
}

@Composable
internal fun findLinkRanges(
    content: String,
    linkList: List<ConsentHyperlink>,
) = buildList {
    linkList.forEach { item ->
        val matcher = Pattern.compile(item.linkText(), Pattern.CASE_INSENSITIVE).matcher(content)
        var position = 0
        while (matcher.find()) {
            position++
            if (item.linkPosition == -1 || item.linkPosition == position) {
                add(
                    ConsentLinkRange(
                        start = matcher.start(),
                        end = matcher.end(),
                        linkUrl = item.linkUrl,
                    )
                )
            }
        }
    }
}.sortedBy(ConsentLinkRange::start)

private fun AnnotatedString.Builder.appendStyledText(
    text: String,
    style: SpanStyle,
) {
    if (text.isBlank()) return

    withStyle(style) {
        append(text)
    }
}

private fun AnnotatedString.Builder.appendLinkedText(
    text: String,
    style: SpanStyle,
    linkUrl: String,
    onLinkClicked: (String) -> Unit,
) {
    if (text.isBlank()) return

    withLink(
        LinkAnnotation.Clickable(
            tag = linkUrl,
            styles = consentLinkTextLinkStyles(style),
        ) {
            onLinkClicked(linkUrl)
        },
    ) {
        withStyle(style) {
            append(text)
        }
    }
}

private fun consentLinkTextLinkStyles(spanStyle: SpanStyle) =
    TextLinkStyles(
        style = spanStyle,
        pressedStyle = spanStyle,
        focusedStyle = spanStyle,
        hoveredStyle = spanStyle,
    )
