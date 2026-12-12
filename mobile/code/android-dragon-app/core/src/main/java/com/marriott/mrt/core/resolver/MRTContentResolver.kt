package com.marriott.mrt.core.resolver

import androidx.annotation.ArrayRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import java.util.Locale

interface MRTContentResolver {
    fun getString(@StringRes id: Int): String
    fun getString(@StringRes id: Int, locale: Locale): String
    fun getString(@StringRes id: Int, vararg formatArgs: Any): String
    fun getQuantityString(@PluralsRes id: Int, quantity: Int): String
    fun getQuantityString(@PluralsRes id: Int, quantity: Int, vararg formatArgs: Any): String
    fun getStringArray(@ArrayRes resourceId: Int): Array<String>
}
