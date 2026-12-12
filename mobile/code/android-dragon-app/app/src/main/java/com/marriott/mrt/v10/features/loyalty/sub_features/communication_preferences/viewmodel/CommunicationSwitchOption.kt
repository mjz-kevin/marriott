package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.AUTHORIZED_LICENSE
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.MARRIOTT_GROUP_OFFERS_MARKETING
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.NO_DESCRIPTION_SWITCH
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.SHARE_YOUR_OPINION
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel.Companion.STAY_NOTIFICATION

const val COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL = "EML"
const val COMMUNICATION_PREFERENCE_METHOD_CODE_SMS = "SMS"
const val COMMUNICATION_PREFERENCE_METHOD_CODE_MR = "ALL"
const val COMMUNICATION_PREFERENCE_METHOD_CODE_PS = "PS"
const val COMMUNICATION_PREFERENCE_METHOD_CODE_POST = "POST"
const val COMMUNICATION_PREFERENCE_METHOD_CODE_PUSH = "PUSH"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_HTLDS = "HTLDS"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM = "PRGRM"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR = "PRTNR"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_SURVEY = "SRVY"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS = "TRNS"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT = "MRKT"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_RSRCH = "RSRCH"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_PSERVICES = "PSERVICES"
const val COMMUNICATION_PREFERENCE_TYPE_CODE_GNRL = "GNRL"

/**
 * Class reflects the title and description for all the communication switches except push ,
 * with checking of type code, method code, and section
 * @param typeCode Communication preference type code
 * @param methodCode Communication preference method code
 * @param title Title of switch
 * @param description Description of switch
 * @param switchSection Section of switch
 */

enum class CommunicationSwitchOption(
        val typeCode: String,
        val methodCode: String,
        val title: Int,
        val description: Int,
        val switchSection: String
) {
    STAY_NOTIFICATION_SMS(
            COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS,
            COMMUNICATION_PREFERENCE_METHOD_CODE_SMS,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_TEXT_MESSAGE_TITLE,
            NO_DESCRIPTION_SWITCH,
            STAY_NOTIFICATION
    ),
    MGOM_EMAIL(
            COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM,
            COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL,
            R.string.COMMUNICATION_PREFERENCES_SECTION_EMAIL,
            NO_DESCRIPTION_SWITCH,
            MARRIOTT_GROUP_OFFERS_MARKETING
    ),
    MGOM_SMS(
            COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT,
            COMMUNICATION_PREFERENCE_METHOD_CODE_SMS,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_TEXT_MESSAGE_TITLE,
            NO_DESCRIPTION_SWITCH,
            MARRIOTT_GROUP_OFFERS_MARKETING
    ),
    MGOM_POSTAL_MAIL(
            COMMUNICATION_PREFERENCE_TYPE_CODE_GNRL,
            COMMUNICATION_PREFERENCE_METHOD_CODE_POST,
            R.string.COMMUNICATION_PREFERENCES_SECTION_POSTAL,
            NO_DESCRIPTION_SWITCH,
            MARRIOTT_GROUP_OFFERS_MARKETING
    ),
    AUTHORIZED_LICENSES_OFFER_MARKETING(
            COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR,
            COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_OFFERS_TITLE,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_OFFERS_SUBTITLE,
            AUTHORIZED_LICENSE
    ),
    OPINION(
            COMMUNICATION_PREFERENCE_TYPE_CODE_RSRCH,
            COMMUNICATION_PREFERENCE_METHOD_CODE_MR,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPINION_TITLE,
            R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPINION_SUBTITLE,
            SHARE_YOUR_OPINION
    );

    companion object {

        fun getTitle(typeCode: String, methodCode: String, switchSection: String): Int? {
            return entries.firstOrNull {
                it.typeCode == typeCode && it.methodCode == methodCode && it.switchSection == switchSection
            }?.title
        }

        fun getDescription(typeCode: String, methodCode: String, switchSection: String): Int? {
            return entries.firstOrNull {
                it.typeCode == typeCode && it.methodCode == methodCode && it.switchSection == switchSection
            }?.description
        }
    }
}
