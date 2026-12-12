package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model

import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.optionalCast
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view.CnPrivacySummaryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Class used to get consent data from local json file
 */
class CnPrivacySummaryConsentLoadHelper(
        private val contentResolver: MRTContentResolver,
        private val onWebLinkClick: (webUrl: String) -> Unit,
        private val onEmailLinkClick: (email: String) -> Unit,
) {

    companion object {
        private const val KEY_SECTIONS = "sections"
        private const val KEY_CONTENT = "content"
        private const val KEY_LINKS = "links"
        private const val KEY_LINKTEXT = "linkText"
        private const val KEY_LINKTYPE = "linkType"
        private const val KEY_LINKURL = "linkUrl"
        private const val KEY_OPEN_WEB = "OPEN_WEB"
        private const val KEY_OPEN_EMAIL = "OPEN_EMAIL"
    }

    suspend fun build(): List<CnPrivacySummaryItem> =
            withContext(Dispatchers.IO) {
                val baseUrl = getBaseUrl()
                val result = mutableListOf<CnPrivacySummaryItem>()

                ResourceUtils.readJsonResourceFile(
                        MainApplication.getInstance().applicationContext,
                        R.raw.cn_settings_privacy_statement_summary_consent_config_10,
                        HashMap::class.java
                )?.let { responseMap ->
                    getListOfLinkedTreeMap(responseMap[KEY_SECTIONS])?.let { list ->
                        for (map in list) {
                            val content = map[KEY_CONTENT].orEmpty()
                            val links = getListOfLinkedTreeMap(map[KEY_LINKS])
                            var spannableString = SpannableString(content)
                            links?.forEach {
                                val linkText = it[KEY_LINKTEXT]
                                val linkType = it[KEY_LINKTYPE]
                                val linkUrl = it[KEY_LINKURL].orEmpty()
                                linkText?.let { text ->
                                    spannableString = buildLinkSpannableString(
                                            spannableString,
                                            text
                                    ) {
                                        if (KEY_OPEN_WEB == linkType) {
                                            val url = if (linkUrl.startsWith("http")) {
                                                linkUrl
                                            } else {
                                                baseUrl + linkUrl
                                            }
                                            onWebLinkClick(url)
                                        } else if (KEY_OPEN_EMAIL == linkType) {
                                            onEmailLinkClick(text)
                                        }
                                    }
                                }
                            }
                            result.add(CnPrivacySummaryItem(spannableString))
                        }
                    }
                }
                result
            }

    private fun getBaseUrl(): String {
        return if (BuildConfig.IS_PROD) {
            contentResolver.getString(R.string.base_url_mi_prod, "")
        } else {
            contentResolver.getString(R.string.base_url_mi_test, "")
        }
    }

    /**
     * utility method to cast the list
     * Returns ArrayList<LinkedTreeMap<String, String>> from the given json string.
     *
     */
    private fun getListOfLinkedTreeMap(
            list: Any?
    ): ArrayList<LinkedTreeMap<String, String>>? = list.optionalCast()

    private fun buildLinkSpannableString(
            content: SpannableString,
            linkText: String,
            @ColorRes color: Int = R.color.accent_20,
            click: () -> Unit
    ): SpannableString {
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                click.invoke()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
            }
        }
        val start = content.lastIndexOf(linkText)
        val end = start + linkText.length
        content.setSpan(
                clickableSpan,
                start,
                end,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
        )
        content.setSpan(
                ForegroundColorSpan(
                        ContextCompat.getColor(
                                MainApplication.getInstance().applicationContext,
                                color
                        )
                ),
                start,
                end,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
        )
        return content
    }
}
