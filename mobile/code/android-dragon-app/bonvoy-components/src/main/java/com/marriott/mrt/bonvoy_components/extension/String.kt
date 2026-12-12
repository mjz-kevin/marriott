package com.marriott.mrt.bonvoy_components.extension

import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale


fun String.linkifyPhoneNumbers(context: Context): AnnotatedString {
    val phoneUtil = PhoneNumberUtil.getInstance()
    val regionCode: String =
            context.getSystemService(TelephonyManager::class.java).simCountryIso.uppercase()
                    .ifEmpty { null } ?: Locale.getDefault().country
    val matches = phoneUtil.findNumbers(
            this,
            regionCode, PhoneNumberUtil.Leniency.POSSIBLE, Long.MAX_VALUE
    ).toList()

    return if (matches.isEmpty()) {
        AnnotatedString(this)
    } else {
        buildAnnotatedString {
            append(this@linkifyPhoneNumbers.substring(0, matches.first().start()))
            matches.forEachIndexed { index, match ->
                withLink(
                        LinkAnnotation.Url(
                                url = "tel:${PhoneNumberUtils.normalizeNumber(match.rawString())}"
                        )
                ) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                        append(match.rawString())
                    }
                }
                if (match.end() < this@linkifyPhoneNumbers.lastIndex) {
                    val endIndex = if (index < matches.lastIndex) {
                        matches[index + 1].start()
                    } else {
                        this@linkifyPhoneNumbers.length
                    }
                    append(this@linkifyPhoneNumbers.substring(match.end(), endIndex))
                } else {
                    append(this@linkifyPhoneNumbers.substring(match.end()))
                }
            }
        }
    }
}