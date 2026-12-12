package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model class for User's preferences.
 */
@Entity
data class UserPreferencesModel(
        @PrimaryKey val preferenceCode: String, //  User preference code
        val customerId: String, // Rewards number
        val preferenceDescription: String, // Preference name -example : King bed, Floor, Room Type
        val preferenceCategoryCode: String, // preference category code
        val preferenceCategoryDesc: String // Preference category name - it can be Bed, Bath, or anythng else
) : BaseModel(1)
