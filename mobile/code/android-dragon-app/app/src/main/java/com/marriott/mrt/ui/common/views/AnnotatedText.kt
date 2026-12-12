package com.marriott.mrt.ui.common.views

import android.text.Html
import android.text.SpannableString
import android.text.TextUtils
import android.util.TypedValue
import android.widget.TextView
import androidx.annotation.StyleRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.widget.TextViewCompat
import com.marriott.components.html.HtmlImageGetter
import com.marriott.components.spannable.replaceImageSpanWithCenterAlignedImageSpan
import com.marriott.components.view_extensions.enableAccessibleClickableSpanSupport
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.convertHtmlString
import kotlin.math.roundToInt

@Composable
fun AnnotatedText(
        html: String, modifier: Modifier = Modifier, htmlFlag: Int? = null,
        htmlBaseUrl: String? = null,
        @StyleRes style: Int? = null,
        ellipsize: TextUtils.TruncateAt? = null,
        maxLines: Int? = null,
        autoSizeMin: TextUnit? = null,
        autoSizeMax: TextUnit? = null,
        autoSizeStep: TextUnit? = null
) {
    AndroidView({
                    TextView(it).apply {
                        this.contentDescription = "androidTextView"
                        val spanned = html.convertHtmlString(
                                htmlFlag = htmlFlag ?: Html.FROM_HTML_MODE_COMPACT,
                                htmlBaseUrl = htmlBaseUrl.orEmpty(),
                                HtmlImageGetter(this.resources, this)
                        )
                        text = SpannableString(spanned).replaceImageSpanWithCenterAlignedImageSpan()
                        style?.let {
                            TextViewCompat.setTextAppearance(this, it)
                            val attrs = intArrayOf(R.attr.lineHeight) // Attribute for line height
                            val typedArray = context.obtainStyledAttributes(style, attrs)
                            val lineHeight = typedArray.getDimension(0, -1f)
                            typedArray.recycle()
                            if (lineHeight > 0) this.lineHeight = lineHeight.toInt()
                        }
                        ellipsize?.let {
                            this.ellipsize = ellipsize
                        }
                        maxLines?.let {
                            this.maxLines = maxLines
                        }
                        if (autoSizeMin != null && autoSizeMax != null && autoSizeStep != null) {
                            setAutoSizeTextTypeUniformWithConfiguration(
                                    autoSizeMin.value.roundToInt(), autoSizeMax.value.roundToInt(),
                                    autoSizeStep.value.roundToInt(), TypedValue.COMPLEX_UNIT_SP
                            )
                        }
                        setLinkTextColor(it.getColor(R.color.neutral_40))
                        this.enableAccessibleClickableSpanSupport()
                    }
                }, modifier,
                update = {
                    val spanned = html.convertHtmlString(
                            htmlFlag = htmlFlag ?: Html.FROM_HTML_MODE_COMPACT,
                            htmlBaseUrl = htmlBaseUrl.orEmpty(),
                            HtmlImageGetter(it.resources, it)
                    )
                    it.text = SpannableString(spanned).replaceImageSpanWithCenterAlignedImageSpan()
                })
}