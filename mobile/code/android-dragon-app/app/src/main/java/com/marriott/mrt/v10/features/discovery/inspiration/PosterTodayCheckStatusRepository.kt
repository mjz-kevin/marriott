package com.marriott.mrt.v10.features.discovery.inspiration

import android.content.SharedPreferences
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class PosterTodayCheckStatusRepository @Inject constructor(
        @Named(SharedPreferenceConstants.DailyPosterCheckStatusPrefs.NAME) private val sharedPrefs: SharedPreferences
) {
    fun setPosterCheckedForToday() {
        if(isPosterTodayChecked()) return
        sharedPrefs.edit().putLong(
                SharedPreferenceConstants.DailyPosterCheckStatusPrefs.Keys.TODAY_POSTER_CHECKED_ALREADY,
                epochDayForToday()
        )?.apply()
    }

    fun isPosterTodayChecked(): Boolean {
        return sharedPrefs.getLong(
                SharedPreferenceConstants.DailyPosterCheckStatusPrefs.Keys.TODAY_POSTER_CHECKED_ALREADY, 0
        ) == epochDayForToday()
    }
}

 private fun epochDayForToday(): Long {
    return LocalDate.now(ZoneId.systemDefault()).toEpochDay()
}