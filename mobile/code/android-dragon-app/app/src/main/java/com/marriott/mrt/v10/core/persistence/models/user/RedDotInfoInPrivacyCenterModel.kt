package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class RedDotInfoInPrivacyCenterModel(
        @PrimaryKey val customerId: String,
        val privacyCenterUrlVersion: String,
        val recordTime: Long = System.currentTimeMillis()
) : BaseModel(currentModelVersion = 1)
