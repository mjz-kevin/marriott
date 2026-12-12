package com.marriott.mrt.v10.core.repositories.guest

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateGuestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestEmailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestNameInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestNameLocalInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EmailFormatType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GuestAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GuestEmailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GuestNameInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GuestPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PrimaryGuestInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors and modifiers for booking path data
 */
@Singleton
class GuestRepository @Inject constructor(
    private val guestListBuilder: GuestListBuilder,
    private val dttGuestListBuilder: DTTGuestListBuilder,
    private val cartsRepository: CartsRepository,
    private val dttBookingUtils: DTTBookingUtils
) {

    /**
     * Create and persist a BookingModel populated with deep link data.
     */
    suspend fun createGuestInfo(
        guestInfo: TemporaryGuestInfo,
        rewardsNumber: String?,
        bookingModel: BookingModel
    ): LoadingState<String> = if (dttBookingUtils.isDTTEnabled(bookingModel)) {
        val cart = cartsRepository.getExistingCart()
        if (cart != null) {
            dttGuestListBuilder.createCommerceGuestInfo(
                cartId = cart.id,
                cartLineItemGroupId = cart.lineItemGroupId,
                cartLineItemId = cart.lineItemIds.firstOrNull().getOrDefault(),
                guestInfo = guestInfo,
                rewardsNumber = rewardsNumber
            ).mapToLoadingState()
        } else {
            LoadingState.Error(error = ApiError(message = "No Existing Cart"))
        }
    } else {
        guestListBuilder.createGuestInfo(
            guestInfo = guestInfo,
            rewardsNumber = rewardsNumber,
            numberInParty = bookingModel.search.numberOfGuests,
            childAges = bookingModel.search.childAges
        ).mapToLoadingState()
    }
}

/**
 * Below example values would be for a user with address in India, but a US phone number.
 *
 * @param phoneNumberDialCode : phone number country dial code (ex. "+1")
 * @param phoneNumberCountryCode : country code of the phone dial code (ex. "US")
 * @param countryCode : actual country code of the user (ex. "IN")
 */
data class TemporaryGuestInfo(
    val emailAddress: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val phoneNumberDialCode: String? = null,
    val phoneNumberCountryCode: String? = null,
    val countryCode: String,
    val country: String? = null,
    val addressLine1: String,
    val addressLine2: String?,
    val city: String,
    val stateProvince: String,
    val postalCode: String?,
    val alternateEmailAddress: String? = null,
    val addressTypeCode: String?,
    val shouldSave: Boolean = false
) {
    companion object {
        const val ADDRESS_TYPE_CODE_HOME = "H"
    }

    /**
     * Whether this address has US or Canada country code.
     */
    private val isUSorCanadaAddress: Boolean =
        countryCode == Locale.US.country || countryCode == Locale.CANADA.country

    /**
     * Determines if the address is complete if all the required fields are non-empty.
     * Both US and Canada require state and postal codes.
     * For China, we only check for Country Code (APP-22330).
     * The same logic requirements as UserInfoModel.isAddressComplete().
     */
    private fun isAddressComplete(): Boolean = when {
        LocaleUtils.isChinaMarketCustomer() -> countryCode.isNotEmpty()
        isUSorCanadaAddress -> !areAnyEmpty(
            addressLine1,
            city,
            countryCode,
            stateProvince,
            postalCode
        )

        else -> !areAnyEmpty(addressLine1, city, countryCode)
    }

    /**
     * @return TRUE if any of the required fields for guest contact information
     * in order to make a reservation are missing.
     * Logically the same as !UserInfoModel.isUserInfoComplete() (OPPOSITE)
     *
     * Required fields:
     * (A) first + last name
     * (B) email
     * (C) phone
     * (D) address - required fields vary based on locale, see [isAddressComplete()]
     */
    fun isGuestInfoIncomplete(): Boolean = !isAddressComplete() || areAnyEmpty(
        firstName,
        lastName,
        phoneNumber,
        alternateEmailAddress?.orNull() ?: emailAddress
    )

    /**
     * Used for passing the guest info values to GQL.
     */
    fun toPrimaryGuestInput(): PrimaryGuestInput {
        val addressList = listOf(
            GuestAddressInput(
                type = if (addressTypeCode == ADDRESS_TYPE_CODE_HOME) {
                    AddressType.HOME
                } else {
                    AddressType.BUSINESS
                }.toOptional(),
                line1 = addressLine1.toOptional(),
                line2 = addressLine2.toOptional(),
                city = city.toOptional(),
                stateProvince = stateProvince.toOptional(), // stateProvince code
                postalCode = postalCode.toOptional(),
                country = countryCode.toOptional() // country code
            )
        )

        val emailList = mutableListOf<GuestEmailInput>().apply {
            if (alternateEmailAddress?.isNotBlank() == true) {
                add(
                    GuestEmailInput(
                        address = alternateEmailAddress,
                        format = EmailFormatType.TEXT.toOptional(),
                        primary = false.toOptional()
                    )
                )
            }
            add(
                GuestEmailInput(
                    address = emailAddress,
                    format = EmailFormatType.TEXT.toOptional(),
                    primary = true.toOptional()
                )
            )
        }

        return PrimaryGuestInput(
            name = GuestNameInput(givenName = firstName, surname = lastName),
            addresses = addressList.toOptional(),
            emails = emailList.toOptional(),
            phones = listOf(
                GuestPhoneInput(
                    number = (phoneNumberDialCode.getOrDefault() + phoneNumber).toOptional()
                )
            ).toOptional(),
        )
    }

    /**
     * Used for passing Guest Info values to the DTT Guest List GQL
     * Note: For stateProvinceCode and postalCode, we are sending null
     * if the values do not exist because the ARCS backend is expecting null
     * and not an empty string.  Example - Chinese builds
     */
    fun toCommerceGuestInput(
        cartId: String,
        cartLineItemGroupId: String,
        cartLineItemId: String,
        rewardsNumber: String?
    ): List<CommerceCreateGuestInput> {
        val addressList = listOf(
            CommerceGuestAddressInput(
                type = if (addressTypeCode == ADDRESS_TYPE_CODE_HOME) {
                    AddressType.HOME.rawValue
                } else {
                    AddressType.BUSINESS.rawValue
                }.toOptional(),
                line1 = addressLine1.toOptional(),
                line2 = addressLine2.toOptional(),
                city = city.toOptional(),
                stateProvinceCode = stateProvince.orNull().toOptional(), // stateProvince code
                postalCode = postalCode?.orNull().toOptional(),
                countryCode = countryCode.toOptional() // country code
            )
        )

        val emailList = mutableListOf<CommerceGuestEmailInput>().apply {
            if (alternateEmailAddress?.isNotBlank() == true) {
                add(
                    CommerceGuestEmailInput(
                        address = alternateEmailAddress,
                        format = EmailFormatType.TEXT.toOptional(),
                        isPrimary = false.toOptional()
                    )
                )
            }
            add(
                CommerceGuestEmailInput(
                    address = emailAddress,
                    format = EmailFormatType.TEXT.toOptional(),
                    isPrimary = true.toOptional()
                )
            )
        }

        return listOf(
            CommerceCreateGuestInput(
                cartId = cartId,
                cartLineItemGroupId = cartLineItemGroupId.toOptional(),
                cartLineItemId = cartLineItemId,
                addresses = addressList.toOptional(),
                emails = emailList.toOptional(),
                isPrimary = true.toOptional(),
                name = CommerceGuestNameInput(
                    givenName = firstName,
                    surname = lastName,
                    // APP-51262: iOS observed issues without local, could not reproduce on
                    // android but adding this to be safe
                    local = createGuestLocale(firstName, lastName).toOptional()
                ),
                phones = listOf(
                    CommerceGuestPhoneInput(number = phoneNumber.toOptional())
                ).toOptional(),
                rewardsNumber = rewardsNumber.toOptional()
            )
        )
    }

    /**
     * Function to check if the user's locale is non-US, and if so adds it to the input
     */
    private fun createGuestLocale(firstName: String, lastName: String) =
        if (!LocaleUtils.isEnglishLocale()) {
            CommerceGuestNameLocalInput(
                givenName = firstName,
                surname = lastName,
                localeCode = LocaleUtils.getDeviceLanguage().toOptional()
            )
        } else {
            null
        }
}
