package com.marriott.mrt.core.resolver

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.ArrayRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import java.util.Locale

/**
 * Allows to get Strings, locale specific Strings, formatted Strings, Plural Strings, and String Arrays from resources in
 * places where Context should not be directly accessible. (e.g. ViewModel, Repository)
 *
 * Example:
 * class FooViewModel @Inject constructor(private val contentResolver: MRTContentResolver)
 * ...
 * contentResolver.getString(R.string.bar)
 */
class MRTContentResolverImpl(val context: Context) : MRTContentResolver {
    override fun getString(@StringRes id: Int) = context.getString(id)

    override fun getString(@StringRes id: Int, locale: Locale): String =
            Configuration(context.resources.configuration).run {
                setLocale(locale)
                context.createConfigurationContext(this).getString(id)
            }

    override fun getString(@StringRes id: Int, vararg formatArgs: Any) =
            context.getString(id, *formatArgs)

    override fun getQuantityString(@PluralsRes id: Int, quantity: Int) =
            context.resources.getQuantityString(id, quantity)

    override fun getQuantityString(@PluralsRes id: Int, quantity: Int, vararg formatArgs: Any) =
            context.resources.getQuantityString(id, quantity, *formatArgs)

    override fun getStringArray(@ArrayRes resourceId: Int): Array<String> =
            context.resources.getStringArray(resourceId)
}
