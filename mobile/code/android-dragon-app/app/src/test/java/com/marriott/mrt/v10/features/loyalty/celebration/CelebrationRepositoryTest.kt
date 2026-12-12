package com.marriott.mrt.v10.features.loyalty.celebration

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.CelebrationConfettiPrefs
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.Test
import javax.inject.Named

class CelebrationRepositoryTest : MarriottBaseTest() {
    @Named(CelebrationConfettiPrefs.NAME)
    val celebrationConfettiPreferences: SharedPreferences = mockk(relaxed = true)

    private val authManager: AuthManager = mockk(relaxed = true)
    private lateinit var repository: CelebrationRepository

    override fun setup() {
        super.setup()
        repository = CelebrationRepository(
                celebrationConfettiPreferences = celebrationConfettiPreferences,
                authManager = authManager
        )
        every { celebrationConfettiPreferences.edit() } returns mockk(relaxed = true)
        every { authManager.customerIdOrEmpty } returns "customerId"
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given sharePrefs IS_JOINING is TRUE when saveIsNewJoiner is called then verify putBoolean operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()
                    .putBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING, true)
        } returns mockk(relaxed = true)

        // when
        repository.saveIsNewJoiner(true)

        // then
        verify {
            celebrationConfettiPreferences.edit().putBoolean(
                    CelebrationConfettiPrefs.Keys.IS_JOINING,
                    true
            )
        }
    }

    @Test
    fun `given sharePrefs IS_JOINING_FROM_TRIPS is TRUE when saveIsNewJoinerFromTrips is called then verify putBoolean operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()
                    .putBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS, true)
        } returns mockk(relaxed = true)

        // when
        repository.saveIsNewJoinerFromTrips(true)
        // then
        verify {
            celebrationConfettiPreferences.edit().putBoolean(
                    CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS,
                    true
            )
        }
    }

    @Test
    fun `given sharePrefs BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE is 1990 when saveBirthdayCelebrationShownYear is called then verify putInt operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()
                    .putInt(
                            CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                            1990
                    )
        } returns mockk(relaxed = true)

        // when
        repository.saveBirthdayCelebrationShownYear(1990)

        // then
        verify {
            celebrationConfettiPreferences.edit().putInt(
                    CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                    1990
            )
        }
    }

    @Test
    fun `given sharePrefs IS_JOINING is TRUE when getIsNewJoiner is called then verify getBoolean operation`() {
        // given
        every {
            celebrationConfettiPreferences
                    .getBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING, false)
        } returns true

        // when
        val result = repository.getIsNewJoiner()

        // then
        verify {
            celebrationConfettiPreferences.getBoolean(
                    CelebrationConfettiPrefs.Keys.IS_JOINING,
                    false
            )
        }
        assert(result)
    }

    @Test
    fun `given sharePrefs IS_JOINING_FROM_TRIPS is TRUE when getIsNewJoinerFromTrips is called then verify getBoolean operation`() {
        // given
        every {
            celebrationConfettiPreferences
                    .getBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS, false)
        } returns true

        // when
        val result = repository.getIsNewJoinerFromTrips()

        // then
        verify {
            celebrationConfettiPreferences.getBoolean(
                    CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS,
                    false
            )
        }
        assert(result)
    }

    @Test
    fun `given sharePrefs BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE is 2025 when getBirthdayCelebrationShownYearValue is called then verify getInt operation`() {
        // given
        every {
            celebrationConfettiPreferences
                    .getInt(
                            CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                            0
                    )
        } returns 2025

        // when
        val result = repository.getBirthdayCelebrationShownYearValue()

        // then
        verify {
            celebrationConfettiPreferences.getInt(
                    CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                    0
            )
        }
        assert(result == 2025)
    }

    @Test
    fun `given sharePrefs LIFETIME_LEVEL_VALUE is Silver when getBirthdayCelebrationShownYearValue is called then verify getString operation`() {
        // given
        every {
            celebrationConfettiPreferences
                    .getInt(
                            CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                            0
                    )
        } returns 2025

        // when
        val result = repository.getBirthdayCelebrationShownYearValue()

        // then
        verify {
            celebrationConfettiPreferences.getInt(
                    CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                    0
            )
        }
        assert(result == 2025)
    }

    @Test
    fun `given sharePrefs LIFETIME_LEVEL_VALUE is Silver when saveLifeTimeLevelValue is called then verify putString operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()?.putString(
                    CelebrationConfettiPrefs.Keys.lifetimeLevelValue("customerId"),
                    "Silver"
            )
        } returns mockk(relaxed = true)

        // when
        repository.saveLifeTimeLevelValue("Silver")

        // then
        verify {
            celebrationConfettiPreferences.edit().putString(
                    CelebrationConfettiPrefs.Keys.lifetimeLevelValue("customerId"),
                    "Silver"
            )
        }
    }

    @Test
    fun `given sharePrefs MEMBER_LEVEL_CODE is PLR when saveMemberLevelCode is called then verify putString operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()?.putString(
                    CelebrationConfettiPrefs.Keys.memberLevelCode("customerId"),
                    "PLR"
            )
        } returns mockk(relaxed = true)

        // when
        repository.saveMemberLevelCode("PLR")

        // then
        verify {
            celebrationConfettiPreferences.edit().putString(
                    CelebrationConfettiPrefs.Keys.memberLevelCode("customerId"),
                    "PLR"
            )
        }
    }

    @Test
    fun `given sharePrefs NIGHTS_DETAIL_MEMBER_LEVEL_CODE is PLR_NIGHT when saveNightsDetailMemberLevelCode is called then verify putString operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()?.putString(
                    CelebrationConfettiPrefs.Keys.nightsDetailMemberLevelCode("customerId"),
                    "PLR_NIGHT"
            )
        } returns mockk(relaxed = true)

        // when
        repository.saveNightsDetailMemberLevelCode("PLR_NIGHT")

        // then
        verify {
            celebrationConfettiPreferences.edit().putString(
                    CelebrationConfettiPrefs.Keys.nightsDetailMemberLevelCode("customerId"),
                    "PLR_NIGHT"
            )
        }
    }

    @Test
    fun `given sharePrefs RENEWAL_YEAR is 2026 when saveRenewalYear is called then verify putInt operation`() {
        // given
        every {
            celebrationConfettiPreferences.edit()?.putInt(
                    CelebrationConfettiPrefs.Keys.RENEWAL_YEAR,
                    2026
            )
        } returns mockk(relaxed = true)

        // when
        repository.saveRenewalYear(2026)

        // then
        verify {
            celebrationConfettiPreferences.edit().putInt(
                    CelebrationConfettiPrefs.Keys.RENEWAL_YEAR,
                    2026
            )
        }
    }

    @Test
    fun `given sharePrefs RENEWAL_YEAR is 2026 when getRenewalYear is called then verify getInt operation`() {
        // given

        every {
            celebrationConfettiPreferences.getInt(
                    CelebrationConfettiPrefs.Keys.RENEWAL_YEAR,
                    0
            )
        } returns 2026

        // when
        val result = repository.getRenewalYear()

        // then
        verify {
            celebrationConfettiPreferences.getInt(
                    CelebrationConfettiPrefs.Keys.RENEWAL_YEAR,
                    0
            )
        }
        assert(result == 2026)
    }

    @Test
    fun `given sharePrefs LIFETIME_LEVEL_VALUE is Silver when getSavedLifeTimeLevelValue is called then verify LifeTimeLevelValue is Silver`() {
        // given

        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE,
                    null
            )
        } returns "Silver"
        every {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE
            )
        } returns mockk(relaxed = true)

        // when
        val result = repository.getSavedLifeTimeLevelValue()

        // then
        verify {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE
            )
        }
        assert(result == "Silver")
    }

    @Test
    fun `given sharePrefs LIFETIME_LEVEL_VALUE is EMPTY when getSavedLifeTimeLevelValue is called then verify LifeTimeLevelValue is EMPTY`() {
        // given
        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE,
                    null
            )
        } returns ""

        // when
        val result = repository.getSavedLifeTimeLevelValue()

        // then
        assert(result == "")
    }

    @Test
    fun `given sharePrefs MEMBER_LEVEL_CODE is PLR when getMemberLevelCode is called then verify MemberLevelCode is PLR`() {
        // given
        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE,
                    null
            )
        } returns "PLR"
        every {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE
            )
        } returns mockk(relaxed = true)

        // when
        val result = repository.getMemberLevelCode()

        // then
        verify {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE
            )
        }
        assert(result == "PLR")
    }

    @Test
    fun `given sharePrefs MEMBER_LEVEL_CODE is null when getMemberLevelCode is called then verify MemberLevelCode is NULL`() {
        // given
        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE,
                    null
            )
        } returns null

        // when
        val result = repository.getMemberLevelCode()

        // then

        (result == null)
    }

    @Test
    fun `given sharePrefs NIGHTS_DETAIL_MEMBER_LEVEL_CODE is SLR when getMemberLevelCode is called then verify NightsDetailMemberLevelCode is SLR`() {
        // given
        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE,
                    null
            )
        } returns "SLR"
        every {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE
            )
        } returns mockk(relaxed = true)

        // when
        val result = repository.getNightsDetailMemberLevelCode()

        // then
        verify {
            celebrationConfettiPreferences.edit().remove(
                    CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE
            )
        }
        assert(result == "SLR")
    }

    @Test
    fun `given sharePrefs NIGHTS_DETAIL_MEMBER_LEVEL_CODE is EMPTY when getNightsDetailMemberLevelCode is called then verify NightsDetailMemberLevelCode is EMPTY`() {
        // given
        every {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE,
                    null
            )
        } returns ""

        // when
        val result = repository.getNightsDetailMemberLevelCode()

        // then
        assert(result == "")
    }

    @Test
    fun `given celebrationConfettiPreferences when signOut is called then verify keys are removed`() {
        // given
        every {
            celebrationConfettiPreferences.edit()
        } returns mockk(relaxed = true)
        val editor = celebrationConfettiPreferences.edit()
        every { editor.remove(CelebrationConfettiPrefs.Keys.IS_JOINING) } returns editor
        every { editor.remove(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS) } returns editor
        every {
            editor.remove(
                    CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE
            )
        } returns editor
        every { editor.remove(CelebrationConfettiPrefs.Keys.RENEWAL_YEAR) } returns editor

        // when
        repository.signOut()

        // then
        verify(exactly = 1) { editor.remove(CelebrationConfettiPrefs.Keys.IS_JOINING) }
        verify(exactly = 1) { editor.remove(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS) }
        verify(exactly = 1) {
            editor.remove(
                    CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE
            )
        }
        verify(exactly = 1) { editor.remove(CelebrationConfettiPrefs.Keys.RENEWAL_YEAR) }
        verify(exactly = 1) { editor.apply() }
    }
}
