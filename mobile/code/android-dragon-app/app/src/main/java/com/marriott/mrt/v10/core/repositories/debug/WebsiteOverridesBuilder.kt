package com.marriott.mrt.v10.core.repositories.debug

import android.content.SharedPreferences
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder that encapsulates the logic associated with our website overrides.
 */
class WebsiteOverridesBuilder @Inject constructor(
        @Named(SharedPreferenceConstants.DebugPrefs.NAME) val debugSharedPrefs: SharedPreferences
) {

    private val variablePattern = Regex("^\\[p[0-9]+]$")

    /**
     * Get a map of all website overrides that have been set up. The key will be the original url
     * with any parameters (ex. [ p1]) and the value will be the override url with any parameters.
     */
    fun getWebsiteOverrides(): Map<String, String> {
        val urlMapJsonString = debugSharedPrefs.getString(
                SharedPreferenceConstants.DebugPrefs.Keys.WEBSITE_OVERRIDES,
                null
        )
        return try {
            Gson().fromJson(urlMapJsonString, object : TypeToken<Map<String, String>>() {}.type)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    /**
     * Get the override url that can be used to navigate or null if no matching override is found or
     * the debug menu is disabled.
     */
    fun getWebsiteOverride(url: String): String? = getWebsiteOverrideDetails(url)?.first

    /**
     * Get full details of any existing website override for the provided [url]. If a matching
     * override is found, this will return a [Triple] where the first value is the actual override
     * url that can be used to navigate, the second value is the original url with any parameter
     * values (ex. [ p1]), and the third value is the override url with any parameter values. This
     * will return null if no matching override is found or if the debug menu is disabled.
     */
    fun getWebsiteOverrideDetails(url: String): Triple<String, String, String>? {
        val urlMap = getWebsiteOverrides()
        val urlUri = Uri.parse(url)

        urlMap.entries.forEach { entry ->
            val entryUri = Uri.parse(entry.key)
            val variablesMap = mutableMapOf<String, String>()

            // validate host/base url
            if (!validateUrlHosts(urlUri, entryUri, variablesMap)) {
                return@forEach
            }

            // validate path
            if (!validateUrlPaths(urlUri, entryUri, variablesMap)) {
                return@forEach
            }

            // validate query params
            if (!validateUrlParams(urlUri, entryUri, variablesMap)) {
                return@forEach
            }

            // we have a matching override url - replace all params with found values and return
            var overrideUrl = entry.value
            variablesMap.entries.forEach { variableEntry ->
                overrideUrl = overrideUrl.replace(variableEntry.key, variableEntry.value)
            }
            return Triple(overrideUrl, entry.key, entry.value)
        }

        // no override found
        return null
    }

    /**
     * Create or update a website override.
     * @param initialOriginalUrl If an existing override is being updated, this is the original url
     * before the updates were made. This is used to find and update the existing override.
     * @param originalUrl The url an override is being set up for.
     * @param overrideUrl The url that should override the [originalUrl]
     */
    fun createWebsiteOverride(initialOriginalUrl: String?, originalUrl: String, overrideUrl: String) {
        val urlMap = getWebsiteOverrides().toMutableMap()
        // if we're updating an existing override, delete the initial version then add the new one
        initialOriginalUrl?.let { urlMap.remove(initialOriginalUrl) }
        urlMap[originalUrl] = overrideUrl
        setWebsiteOverrides(urlMap)
    }

    /**
     * Delete a website override.
     * @param originalUrl The url you no longer want to override
     */
    fun deleteWebsiteOverride(originalUrl: String) {
        val urlMap = getWebsiteOverrides().toMutableMap()
        urlMap.remove(originalUrl)?.run { setWebsiteOverrides(urlMap) }
    }

    /**
     * Persist the map of website overrides. Shared Preferences are used instead of a Room model so
     * we don't have to worry about the overrides being lost during DB migrations / app updates.
     */
    private fun setWebsiteOverrides(urlMap: Map<String, String>) {
        val urlMapJsonString = Gson().toJson(urlMap, object : TypeToken<Map<String, String>>() {}.type)
        debugSharedPrefs.edit().putString(
                SharedPreferenceConstants.DebugPrefs.Keys.WEBSITE_OVERRIDES,
                urlMapJsonString
        ).apply()
    }

    /**
     * Validate that the hosts for [urlUri] and [entryUri] are the same or are variables. If
     * variables are found, they will be added to [variablesMap] to be used when the override url
     * is created after all validations are done.
     *
     * @return true if the hosts pass validate, false otherwise
     */
    private fun validateUrlHosts(urlUri: Uri, entryUri: Uri, variablesMap: MutableMap<String, String>): Boolean {
        if (entryUri.host != urlUri.host) {
            if (variablePattern.matches(entryUri.host.toString())) {
                // found param value - store value from Url so it can be used
                variablesMap[entryUri.host.toString()] = urlUri.host.toString()
            } else {
                // hosts don't match - return to check next entry
                return false
            }
        }
        return true
    }

    /**
     * Validate that the paths for [urlUri] and [entryUri] are the same or are variables. If
     * variables are found, they will be added to [variablesMap] to be used when the override url
     * is created after all validations are done.
     *
     * @return true if the paths pass validate, false otherwise
     */
    private fun validateUrlPaths(urlUri: Uri, entryUri: Uri, variablesMap: MutableMap<String, String>): Boolean {
        val entryPathSegments = entryUri.pathSegments
        val urlPathSegments = urlUri.pathSegments

        if (entryPathSegments.size != urlPathSegments.size) {
            // number of path segments don't match - return to check next entry
            return false
        }

        entryPathSegments.forEachIndexed { index, entryPathSegment ->
            val urlPathSegment = urlPathSegments[index]
            if (entryPathSegment != urlPathSegment) {
                if (variablePattern.matches(entryPathSegment)) {
                    // found param value - store value from Url so it can be used
                    variablesMap[entryPathSegment] = urlPathSegment
                } else {
                    // path segment doesn't match - return to check next entry
                    return false
                }
            }
        }

        return true
    }

    /**
     * Validate that the query params for [urlUri] and [entryUri] are the same or are variables. If
     * variables are found, they will be added to [variablesMap] to be used when the override url
     * is created after all validations are done.
     *
     * @return true if the query params pass validate, false otherwise
     */
    private fun validateUrlParams(urlUri: Uri, entryUri: Uri, variablesMap: MutableMap<String, String>): Boolean {
        val entryQueryParamNames = entryUri.queryParameterNames
        val urlQueryParamNames = urlUri.queryParameterNames

        if (entryQueryParamNames.size != urlQueryParamNames.size) {
            // number of query params don't match - return to check next entry
            return false
        }

        entryQueryParamNames.forEachIndexed { _, entryQueryParamName ->
            val entryQueryParamValue = entryUri.getQueryParameter(entryQueryParamName)
            val urlQueryParamValue = urlUri.getQueryParameter(entryQueryParamName)
            if (entryQueryParamValue != urlQueryParamValue) {
                if (urlQueryParamValue != null && variablePattern.matches(entryQueryParamValue.toString())) {
                    // found param value - store value from Url so it can be used
                    variablesMap[entryQueryParamValue.toString()] = urlQueryParamValue
                } else {
                    // query parameter doesn't match - return to check next entry
                    return false
                }
            }
        }

        return true
    }
}
