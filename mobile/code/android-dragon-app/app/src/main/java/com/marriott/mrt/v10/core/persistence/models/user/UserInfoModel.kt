package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.util.LocaleUtils
import java.util.Locale

/**
 * Data model to hold user's basic information like his first name, last name , address , phone etc..
 *
 * @property customerId Alternate customer id, needed by some APIs
 * @property roomPreferences List of user's room preference descriptions
 * @property preferredLanguageCode For example "en" for English, or "zh" for Simplified Chinese
 */
@Entity
data class UserInfoModel(
        @PrimaryKey
        val customerId: String = "", // Alternate customer id , needed by some APIs
        val givenName: String, // User first name
        val lastName: String, // last name
        val localizedGivenName: String?, // User localized first name
        val localizedLastName: String?, // localized last name
        val isEmailSubscribed: Boolean = false, // Flag to indicate is user has subscribed for email notifications
        val isNotificationSubscribed: Boolean, // Flag to indicate if user has subscribed for stay notification
        val savedPropertyIds: List<String>, // List of user's saved properties MARSHA codes
        val addresses: List<UserAddressModel>, // List of user's address
        val phones: List<UserPhoneModel>, // List of users' phone numbers
        val emails: List<UserEmailModel>, // List of user's email
        val isSubscribedForOffer: Boolean, // A flag to indicate if user has subscribed to receive offers/promotions
        val communicationOptions: List<CommunicationOptionsModel>?, //List of user's communication Options
        val featuresByGroup: FeaturesByGroupModel?, // Customer Features for Privacy Consent, Preferences Features, etc
        val roomPreferences: List<UserPreferenceModel>, // List of user's room preference descriptions
        val userRelationships: List<UserRelationShipModel>?,
        val preferredLanguageCode: String,
        val birthday: String,
        val gender: UserGenderModel?,
        val mfaOptIn: Boolean
) : BaseModel(currentModelVersion = 1) {

    /**
     * Returns a list of saved property IDs with a max count of [size].
     */
    fun getSavedPropertyIdsList(size: Int = savedPropertyIds.size): List<String> =
            if (savedPropertyIds.size > size) {
                savedPropertyIds.subList(0, size)
            } else {
                savedPropertyIds
            }

    /**
     * If there is a localizedName then return localizedName or else return name
     * @return - Name enrolled by User
     */
    fun getUserFirstName(): String {
        return localizedGivenName ?: givenName
    }

    /**
     * If there is a localizedGivenName then return localizedGivenName or else return lastName
     * @return - lastName enrolled by User
     */
    fun getUserLastName(): String {
        return localizedLastName ?: lastName.titleCase()
    }

    /**
     * if there is localized name return full localized name(given name and lastname)
     * @return - Full Name as enrolled by User
     */
    fun getUserName(): String {
        return "${getUserFirstName()} ${getUserLastName()}"
    }

    /**
     * @return TRUE if ALL of the required fields for guest contact information
     * in order to make a reservation are non-empty.
     * Logically the same as !TemporaryGuestInfo.isGuestInfoIncomplete() (OPPOSITE)
     *
     * Required fields:
     * (A) first + last name
     * (B) email
     * (C) phone
     * (D) address - required fields vary based on locale, see [isAddressComplete()]
     */
    fun isUserInfoComplete(): Boolean = addresses.primaryOrFirst()?.isAddressComplete() == true &&
            areAnyEmpty(
                    getUserFirstName(),
                    getUserLastName(),
                    emails.primaryOrFirst()?.emailAddress,
                    phones.firstOrNull()?.phoneNumber
            ).not()

    /**
     * Returns ture if the country code is CN and the the locale is Chinese Mainland
     * Else return false
     */
    fun isChineseUser() = addresses.firstOrNull()?.countryCode == Locale.CHINA.country &&
            LocaleUtils.isMainlandChinaLocale()
}

/**
 * Data Class to hold Email addresses
 */
data class UserEmailModel(
        val emailAddress: String,
        val isPrimary: Boolean
)

/**
 * Data Class to hold user's preferences
 */
data class UserPreferenceModel(
        val id: String,
        val description: String,
        val categoryCode: String
)

/**
 * Data Class to hold user's preferences
 */
data class UserRoomPreferencePriorityModel(
        val description: String?,
        val code: String?
)

/**
 * Data class to hold user's addresses
 *
 * @property addressType For example Home, Work
 * @property country Country name
 */
data class UserAddressModel(
        val addressCode: String,
        val state: String, // State
        val country: String = "", // Country name
        val countryCode: String = "", // country code
        val postalCode: String = "", // Zip code
        val isMailingAddress: Boolean, // Flag to indicate if the the address presented by this instance is a mailing address or not
        val isPrimaryAddress: Boolean, // Flag to indicate if the the address presented by this instance is a primary address or not
        val addressType: String, // Ex .. Home, Work
        val addressLine1: String, // Address Line 1
        val addressLine2: String = "", // Address Line 2
        val city: String // City
) {
    /**
     * Whether this address has US or Canada country code.
     */
    val isUSorCanadaAddress: Boolean =
            countryCode == Locale.US.country || countryCode == Locale.CANADA.country

    /**
     * Determines if the address is complete if all the required fields are non-empty.
     * Both US and Canada require state and postal codes.
     * For China, we only check for Country Code (APP-22330).
     * The same logic requirements as TemporaryGuestInfo.isAddressComplete().
     */
    fun isAddressComplete(): Boolean = when {
        LocaleUtils.isChinaMarketCustomer() -> countryCode.isNotEmpty()
        isUSorCanadaAddress -> !areAnyEmpty(addressLine1, city, countryCode, state, postalCode)
        else -> !areAnyEmpty(addressLine1, city, countryCode)
    }
}

/**
 * Data class to hold user's phone numbers
 *
 * @property countryCode country code, "US", "IN"...
 * @property phoneCode M for mobile, H for Home
 * @property phoneTypeDescription "Mobile", "work" or something else.
 */
data class UserPhoneModel(
        val countryCode: String = "",
        val phoneCode: String,
        val phoneTypeDescription: String = "",
        val phoneNumber: String
)

/**
 * Data class to hold user's Gender
 */
data class UserGenderModel(
        val code: String,
        val label: String,
        val description: String
)

/**
 * Data class to hold communication options
 */
data class CommunicationOptionsModel(
        val methodCode: String,
        val methodDescription: String = "",
        val typeCode: String,
        var typeDescription: String = "",
        var label: String = "",
        var subscribed: Boolean
)

/**
 * Data class to hold Features By Group
 */
data class FeaturesByGroupModel(
        val privacyConsentFeatures: List<FeatureModel>?,
        val ancillaryFeatures: List<FeatureModel>?,
        val preferencesFeatures: List<FeatureModel>?
)

data class FeatureModel(
        val feature: FeatureDetailModel?,
        val value: String?
)

data class FeatureDetailModel(
        val code: String,
        val enumCode: String,
        val description: String?
)

data class UserRelationShipModel(
        val relationshipId: String?,
        val associationCode: String?,
        val associationType: String?,
        val type: String?,
        val status: String?
)

data class CustomerSubscriptionsModel(
        val deviceId: String?,
        val deviceInfo: String?,
        val guestServiceDeviceId: String?,
        val methodCode: String,
        val subscribed: Boolean,
        val typeCode: String,
        val typeDescription: String,
        val brandCode: String?
)

fun List<UserAddressModel>.primaryOrFirst() =
        this.firstOrNull { it.isPrimaryAddress } ?: this.firstOrNull()

fun List<UserEmailModel>.primaryOrFirst() =
        this.firstOrNull { it.isPrimary } ?: this.firstOrNull()

/**
 * Returns [UserAddressModel] formatted as:
 *   Address line 1
 *   Address line 2
 *   City, State
 *   Postal code, Country code
 *
 * If any of the lines are empty, they are omitted.
 *
 * Ex. address line 1 + city are OPTIONAL for china
 */
fun UserAddressModel.formattedString() =
        addressLine1.titleCase().appendLineBreakIfNotBlank() +
                addressLine2.titleCase().appendLineBreakIfNotBlank() +
                when {
                    city.isEmpty() and state.isNotEmpty() -> state.appendLineBreakIfNotBlank()
                    city.isNotEmpty() and state.isEmpty() -> city.appendLineBreakIfNotBlank()
                    city.isEmpty() and state.isEmpty() -> ""
                    else -> listOf(city.titleCase(), state).asCommaSeparatedLine()
                } +
                when {
                    postalCode.isEmpty() and countryCode.isNotEmpty() -> countryCode.appendLineBreakIfNotBlank()
                    postalCode.isNotEmpty() and countryCode.isEmpty() -> postalCode.appendLineBreakIfNotBlank()
                    postalCode.isEmpty() and countryCode.isEmpty() -> ""
                    else -> listOf(postalCode, countryCode).asCommaSeparatedLine()
                }

/**
 * Extension function to add communicationOptionsModel to UserInfoModel and return the UserInfoModel
 */
fun UserInfoModel.addCommunicationOptions(
        optionModelList: List<CommunicationOptionsModel>?,
        isSubscribedForOffer: Boolean,
) = this.copy(
        communicationOptions = optionModelList,
        isSubscribedForOffer = isSubscribedForOffer,
).copyModelInfo(this)

/**
 * Joins list of strings into one, with each item separated by ", ". Null values are filtered out.
 * A new line character is appended if the resulting string is not blank.
 */
private fun List<String?>.asCommaSeparatedLine() =
        this.filterNotNull().joinToString(", ").appendLineBreakIfNotBlank()

private fun String?.appendLineBreakIfNotBlank() =
        if (this.isNullOrBlank()) "" else "$this\n"

/**
 * Display the Guest address from the account,
 * Use the address with code "H" to display in the app
 */
fun UserInfoModel.getHomeAddress(): UserAddressModel? =
        addresses.firstOrNull { it.addressCode == HOME_ADDRESS_TYPE_CODE }
                ?: addresses.firstOrNull()
