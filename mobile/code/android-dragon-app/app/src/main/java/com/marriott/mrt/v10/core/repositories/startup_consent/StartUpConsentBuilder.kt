package com.marriott.mrt.v10.core.repositories.startup_consent

import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.optionalCast
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.ResourceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.regex.Pattern
import javax.inject.Inject

/**
 * Class used to get consent data from local json file
 */
class StartUpConsentBuilder @Inject constructor(
        private val contentResolver: MRTContentResolver
) {

    companion object {
        const val KEY_CONSENT_GROUPS = "CONSENTGROUPS"
        const val KEY_URL = "url"
        const val KEY_SECTIONS = "sections"
        const val KEY_ITEMS = "items"
        const val KEY_LOCALE = "locale"
    }

    suspend fun build(): Pair<String, List<StartUpConsentModel>> =
            withContext(Dispatchers.IO) {
                val currentDeviceLanguage = Locale.SIMPLIFIED_CHINESE.language
                val consentBaseUrl = contentResolver.getString(R.string.base_url_mi_prod, "")
                var consentHeader = ""
                var consentBody = ""
                val keyTitleCurrentLocale = "title_$currentDeviceLanguage"

                ResourceUtils.readJsonResourceFile(
                        // FSD-25357 Manually edited the content in JSON.
                        // The JSON content is different for iOS and Android, based on the permissions needed.
                        MainApplication.getInstance().applicationContext,
                        R.raw.startup_consent_config,
                        HashMap::class.java
                )?.let { responseMap ->
                    getListOfLinkedTreeMap(
                            responseMap[KEY_CONSENT_GROUPS]
                    )?.let { consentGroupList ->
                        for (map in consentGroupList) {
                            //get the consentgroup for current locale
                            if (map[KEY_LOCALE].equals(currentDeviceLanguage, ignoreCase = true)) {
                                consentHeader = map[keyTitleCurrentLocale].orEmpty()
                                val sectionList = getListOfLinkedTreeMap(map[KEY_SECTIONS])
                                if (sectionList != null) {
                                    val privacyItemList = getListOfLinkedTreeMap(
                                            sectionList[0][KEY_ITEMS]
                                    )
                                    val termsItemList = getListOfLinkedTreeMap(
                                            sectionList[1][KEY_ITEMS]
                                    )
                                    if (privacyItemList != null && termsItemList != null) {
                                        //Main consent body
                                        consentBody = privacyItemList[0][keyTitleCurrentLocale].toString()
                                        for (termMap in termsItemList) {
                                            val termSegment = termMap[keyTitleCurrentLocale].toString()
                                            val termURL: String = consentBaseUrl + termMap[KEY_URL].toString()
                                            //Add href url to different terms section in the body
                                            consentBody = consentBody.replace(
                                                    termSegment,
                                                    "<a href=\"$termURL\">$termSegment</a>"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                val startUpConsentModelList = mutableListOf<StartUpConsentModel>()
                //checking if bodyTitle contains any number
                if (Pattern.compile("\\d+").matcher(consentBody).find()) {
                    val startUpConsentBodyList: List<String> = consentBody.split("\n")
                    for (startUpConsentBodyTextItem: String in startUpConsentBodyList) {
                        // Extracting Index of the list inside the bodyTitle
                        val listItemIndex = startUpConsentBodyTextItem.replace(
                                "[^0-9]".toRegex(),
                            ""
                        )
                        //Checking if listItemIndex is not empty and the sentence starts with digit
                        if (listItemIndex.isNotEmpty() &&
                                startUpConsentBodyTextItem.matches("^[0-9].*$".toRegex())
                                ) {
                            // separating the sentence by digit and dot (1.)
                            val startUpConsentBodyTextItemList = startUpConsentBodyTextItem.split(
                                    "$listItemIndex."
                            )
                            if (startUpConsentBodyTextItemList.size > 1) {
                                //Add tile item with number or bullet.
                                startUpConsentModelList += StartUpConsentModel(
                                        bulletPoint = "$listItemIndex. ",
                                        content = startUpConsentBodyTextItemList[1]
                                )
                            }
                        } else {
                            //Add tile item without numbering.
                            startUpConsentModelList += StartUpConsentModel(
                                    bulletPoint = "",
                                    content = startUpConsentBodyTextItem
                            )
                        }
                    }
                } else {
                    //if bodyTitle only contains string then add only one tile item.
                    startUpConsentModelList += StartUpConsentModel(
                            bulletPoint = "",
                            content = consentBody
                    )
                }
                Pair(consentHeader, startUpConsentModelList.toList())
            }

    /**
     * utility method to cast the list
     * Returns ArrayList<LinkedTreeMap<String, String>> from the given json string.
     *
     */
    private fun getListOfLinkedTreeMap(
            list: Any?
    ): ArrayList<LinkedTreeMap<String, String>>? = list.optionalCast()
}
