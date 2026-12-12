package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model class to hold user edited temporary room preferences
 */
@Entity
data class UserTempPreferencesModel(
        @PrimaryKey
        val customerId: String = "", // Alternate customer id , needed by some APIs
        val tempRoomPreferencesModel: List<UserPreferenceModel> = emptyList()
) : BaseModel(currentModelVersion = 1)
