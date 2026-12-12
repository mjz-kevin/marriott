package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.util.GuestInfoUtils.NOT_ENTERED
import io.mockk.every
import io.mockk.mockkObject
import org.junit.Test

class GuestInfoUtilsTest : MarriottBaseTest() {

    @Test
    fun `given guest info with address line 1, city, state, country, first and last name return formatted block`() {
        val guestInfo = GuestInfo(
                firstName = "first",
                lastName = "last",
                addressLine1 = "addr1",
                addressLine2 = "addr2",
                city = "city",
                stateProvince = "state",
                postalCode = "22183",
                countryCode = "38",
                emailAddress = "fakeemail@email.com"
        )

        val result = GuestInfoUtils.formatGuestInfo(guestInfo)

        result isEqualTo "first last\n" +
                "addr1 addr2\n" +
                "city, state 22183, 38\n" +
                "fakeemail@email.com"
    }

    @Test
    fun `given guest info mostly empty except first and last name return formatted block`() {
        val guestInfo = GuestInfo(
                firstName = "first",
                lastName = "last",
                addressLine1 = "",
                addressLine2 = "",
                city = "",
                stateProvince = "",
                postalCode = "",
                countryCode = "",
                emailAddress = ""
        )

        val result = GuestInfoUtils.formatGuestInfo(guestInfo)

        result isEqualTo "first last\n"
    }

    @Test
    fun `given guest info mostly null except first and last name return formatted block`() {
        val guestInfo = GuestInfo(
                firstName = "first",
                lastName = "last",
                addressLine1 = null,
                addressLine2 = null,
                city = null,
                stateProvince = null,
                postalCode = null,
                countryCode = null,
                emailAddress = null
        )

        val result = GuestInfoUtils.formatGuestInfo(guestInfo)

        result isEqualTo "first last\n"
    }

    @Test
    fun `given temporary guest info, china locale, and address and city blank, return a modified guest info block`() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns true
        val temporaryGuestInfo = defaultData<TemporaryGuestInfo>()

        val result = GuestInfoUtils.getUpdatedGuestInfo(temporaryGuestInfo)

        result isEqualTo temporaryGuestInfo.copy(city = NOT_ENTERED, addressLine1 = NOT_ENTERED)

    }

    @Test
    fun `given temporary guest info, china locale, and city blank, return a modified guest info block`() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns true
        val temporaryGuestInfo = defaultData<TemporaryGuestInfo>().run {
            copy(addressLine1 = "address line 1")
        }

        val result = GuestInfoUtils.getUpdatedGuestInfo(temporaryGuestInfo)

        result isEqualTo temporaryGuestInfo.copy(city = NOT_ENTERED)
    }

    @Test
    fun `given temporary guest info, china locale, and address blank, return a modified guest info block`() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns true
        val temporaryGuestInfo = defaultData<TemporaryGuestInfo>().run {
            copy(city = "city")
        }

        val result = GuestInfoUtils.getUpdatedGuestInfo(temporaryGuestInfo)

        result isEqualTo temporaryGuestInfo.copy(addressLine1 = NOT_ENTERED)
    }

    @Test
    fun `given temporary guest info and non CN locale return same temp block`() {
        mockkObject(LocaleUtils)
        every { LocaleUtils.isChinaMarketCustomer() } returns false
        val temporaryGuestInfo = defaultData<TemporaryGuestInfo>()
        val result = GuestInfoUtils.getUpdatedGuestInfo(temporaryGuestInfo)

        result isEqualTo temporaryGuestInfo

    }
}
