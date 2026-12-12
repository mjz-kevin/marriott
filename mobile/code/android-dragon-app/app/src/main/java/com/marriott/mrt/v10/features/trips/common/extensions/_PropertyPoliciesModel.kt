package com.marriott.mrt.v10.features.trips.common.extensions

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Returns [PropertyPoliciesModel.checkOutTime] as Date object.
 */
fun PropertyPoliciesModel.getCheckoutTime(
        contentResolver: MRTContentResolver
): Date? {
    return try {
        // property policies API format is HH:mm
        val timeFormat = contentResolver.getString(R.string.API_PROPERTY_POLICIES_CHECK_IN_TIME)
        val df = SimpleDateFormat(timeFormat, Locale.getDefault())
        df.parse(checkOutTime.orEmpty())
    } catch (_: Exception) {
        null
    }
}

fun PropertyPoliciesModel.standardCheckOutTimeString(
        dateResolver: MRTDateResolver
): String = try {
    dateResolver.timeFormatter(checkOutTime.orEmpty())
} catch (e: ParseException) {
    null
}.orEmpty()
