package com.marriott.mrt.v10.features.loyalty.account_hub.common

data class EliteSupportPhoneDetails(
        val phoneNumberTollFree: String = "",
        val phoneNumberDirect: String = ""
) {
    fun hasTollFreePhoneNumber(): Boolean = phoneNumberTollFree.isNotBlank()

    /**
     * Returns the phone number to display for Ambassador Support.
     *
     * Toll-free number is prioritized over direct number. If there is no toll-free number,
     * then direct number will be returned.
     *
     * @return the phone number for Ambassador Support
     */
    fun getPhoneNumberToDisplay(): String =
            phoneNumberTollFree.ifBlank {
                phoneNumberDirect
            }
}
