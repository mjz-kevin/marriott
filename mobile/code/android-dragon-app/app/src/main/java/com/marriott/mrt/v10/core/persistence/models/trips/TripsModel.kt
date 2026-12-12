package com.marriott.mrt.v10.core.persistence.models.trips

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the user's active or cancelled trips.
 *
 * Past trips are stored in the [com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel]
 * which is accessed through [com.marriott.mrt.v10.core.repositories.user.UserRepository.accountActivity].
 *
 * @property status the status of the trips in this model.
 * @property trips the list of trips in this model.
 * @property lastUpdateTime
 */
@Entity
data class TripsModel(
        @PrimaryKey val status: TripStatus,
        val trips: List<Trip>,
        val lastUpdateTime: Long = 0L
) : BaseModel(currentModelVersion = 1)

/**
 * Returns the [Trip] with matching [confirmationNumber] by ignoring case.
 */
fun TripsModel.getTripById(confirmationNumber: String): Trip? = trips.firstOrNull {
    confirmationNumber.equals(other = it.confirmationNumber, ignoreCase = true)
}
