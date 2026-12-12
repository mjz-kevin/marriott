package com.marriott.mrt.v10.features.common.splash_screen.consent

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview

/**
 * A Text supports HTML tag <a>. Add underline for tag <a> text
 * and open external browser with link while tap the tag <a> text.
 * @param htmlString a HTML string contains tab <a>
 */
@Composable
fun HtmlTagAText(
        htmlString: String,
        modifier: Modifier = Modifier,
        style: TextStyle,
        color: Color
) {
    // uriHandler used to open url
    val uriHandler = LocalUriHandler.current
    Text(
            text = AnnotatedString.fromHtml(
                    htmlString = htmlString,
                    linkStyles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
                    linkInteractionListener = { linkAnnotation ->
                        if (linkAnnotation is LinkAnnotation.Url) {
                            uriHandler.openUri(linkAnnotation.url)
                        }
                    }
            ),
            modifier = modifier,
            style = style,
            color = color
    )
}

@Preview
@Composable
fun HtmlTagATextPreview() {
    val myHtml =
            """请仔细阅读我们的《<a href="https://example.com/terms">服务条款</a>》和《<a href="https://example.com/privacy">隐私政策</a>》。""".trimIndent()
    HtmlTagAText(htmlString = myHtml, style = TextStyle.Default, color = Color.Black)
}