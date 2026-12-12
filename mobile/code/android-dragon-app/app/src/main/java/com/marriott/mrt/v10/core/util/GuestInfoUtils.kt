package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo

object GuestInfoUtils {

    /**
     * "Not Entered" added for empty Address 1 and city fields
     * China market requirement https://marriottcloud.atlassian.net/browse/APP-22330
     */
    const val NOT_ENTERED = "Not Entered"

    /**
     * Hard coded value return from UserInfo API (AndroidUserBasicInformationQuery)
     */
    private const val MISSING_ITEM_API_MESSAGE = "please complete"

    /**
     * Used to format the Guest info data into a string to be displayed on the
     * Review Reservation Screen and the Reservation Details Screen. Both
     * display the same info.
     *
     * ex.
     * (Optional addressLine1 or city info for China market (APP-22330)
     * Angel Rodriguez
     * US
     * arr@test.com
     *
     * ex.
     * (all info present)
     * Angel Rodriguez
     * 234 SW 23 ST, Miami, FL 33186, US
     * arr@test.com
     */
    fun formatGuestInfo(
            guestInfo: GuestInfo,
    ): String {
        // format values for UI to show on guest info card add spaces where needed if values are available
        val zipCode =
                if (guestInfo.postalCode?.isNotEmpty() == true) "${guestInfo.postalCode}, " else ""
        val addressLine1Formatted = if (guestInfo.addressLine1?.isNotBlank() == true) {
            "${guestInfo.addressLine1} "
        } else {
            ""
        }

        val addressLine2Formatted = when {
            guestInfo.addressLine2?.isNotBlank() == true -> {
                "${guestInfo.addressLine2}\n"
            }

            addressLine1Formatted.isNotBlank() -> {
                "\n"
            }

            else -> {
                ""
            }
        }

        val cityFormatted = if (guestInfo.city?.isNotBlank() == true) {
            "${guestInfo.city}, "
        } else {
            ""
        }

        val stateProvinceFormatted = if (guestInfo.stateProvince?.isNotBlank() == true) {
            "${guestInfo.stateProvince} "
        } else {
            ""
        }

        val countryCodeFormatted = if (guestInfo.countryCode?.isNotBlank() == true) {
            "${guestInfo.countryCode}\n"
        } else {
            ""
        }

        return "${guestInfo.firstName} ${guestInfo.lastName}\n" +
                "$addressLine1Formatted$addressLine2Formatted" +
                "$cityFormatted$stateProvinceFormatted$zipCode$countryCodeFormatted" +
                guestInfo.emailAddress.orEmpty()
    }

    /**
     * This fun hack is the result of API hard-coding and returning "please complete" in
     * instances where the rewards account does not have a value for address lines 1, 2, and city.
     * Since "please complete" text is not localized from API, we are following what iOS
     * is doing by not displaying this text when it's returned from API.
     *
     * We are also now checking for "Not Entered" as well for address1 and city fields
     * because of a China App requirement.
     *
     * https://marriottcloud.atlassian.net/browse/APP-22330
     *
     * @param guestInfoField - string from guest info to check
     */
    fun checkGuestInfoString(guestInfoField: String): String = if (
        guestInfoField.equals(NOT_ENTERED, true) ||
        (guestInfoField.equals(MISSING_ITEM_API_MESSAGE, true))
    ) {
        ""
    } else {
        guestInfoField
    }

    /**
     * For China users, passes in "not entered" values for a blank city or address1 fields.
     * Those fields are optional as part of a China market App store requirement (APP-22330)
     *
     * @param guestInfo returns a transformed TemporaryGuestInfo
     */
    fun getUpdatedGuestInfo(guestInfo: TemporaryGuestInfo): TemporaryGuestInfo = when {
        !LocaleUtils.isChinaMarketCustomer() -> guestInfo
        guestInfo.addressLine1.isBlank() && guestInfo.city.isBlank() -> {
            guestInfo.copy(addressLine1 = NOT_ENTERED, city = NOT_ENTERED)
        }

        guestInfo.addressLine1.isBlank() -> {
            guestInfo.copy(addressLine1 = NOT_ENTERED)
        }

        guestInfo.city.isBlank() -> {
            guestInfo.copy(city = NOT_ENTERED)
        }

        else -> {
            guestInfo
        }
    }
}

/**
 * Data class used to display User's guest info on the Review Reservation
 * and Reservation Details Screen
 */
data class GuestInfo(
        val firstName: String?,
        val lastName: String?,
        val addressLine1: String?,
        val addressLine2: String?,
        val city: String?,
        val stateProvince: String?,
        val postalCode: String?,
        val countryCode: String?,
        val emailAddress: String?
)

/**
 * Converts a [UserInfoModel] to a [TemporaryGuestInfo] if all the required inputs are valid.
 * Prioritizes the PRIMARY address and emails on the user's profile.
 */
fun UserInfoModel.toTemporaryGuestInfo(): TemporaryGuestInfo? =
        this.takeIf { it.isUserInfoComplete() }?.let {
            val address = addresses.primaryOrFirst()

            TemporaryGuestInfo(
                    emailAddress = emails.primaryOrFirst()?.emailAddress.orEmpty(),
                    firstName = getUserFirstName(),
                    lastName = getUserLastName(),
                    phoneNumber = phones.firstOrNull()?.phoneNumber.orEmpty(),
                    countryCode = address?.countryCode.orEmpty(),
                    addressLine1 = address?.addressLine1.orEmpty(),
                    addressLine2 = address?.addressLine2,
                    city = address?.city.orEmpty(),
                    stateProvince = address?.state.orEmpty(),
                    postalCode = address?.postalCode,
                    addressTypeCode = address?.addressCode
            )
        }
