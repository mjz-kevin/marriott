package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one

import android.content.SharedPreferences
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.repositories.onboarding.OnboardingRepository
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import javax.inject.Named

class OnboardingPhaseOneRepositoryTest : MarriottBaseTest() {
    @Named(SharedPreferenceConstants.OnboardPrefs.NAME)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)

    @Test
    fun `GIVEN repository initialized WHEN updateLastShownOnboardingPhaseOne function called THEN check boolean saved for onboarding shown status`() {
        //GIVEN
        val repository = OnboardingRepository(sharedPrefs = sharedPrefs)
        //WHEN
        repository.updateLastShownOnboarding()
        //THEN
        verify {
            sharedPrefs.edit().putBoolean(SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, true)
        }
    }
}
