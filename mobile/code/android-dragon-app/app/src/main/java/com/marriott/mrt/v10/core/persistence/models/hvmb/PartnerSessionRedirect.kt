package com.marriott.mrt.v10.core.persistence.models.hvmb

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class PartnerSessionRedirect(
        @PrimaryKey
        val xTraceId: String,
        val redirectUrl: String
) : BaseModel(currentModelVersion = 1)
