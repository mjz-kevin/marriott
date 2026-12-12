package com.marriott.mrt.v10.core.persistence.models.hvmb

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class PartnerSession(
        @PrimaryKey val requestUri: String,
        val expiresIn: Int
) : BaseModel(currentModelVersion = 1)
