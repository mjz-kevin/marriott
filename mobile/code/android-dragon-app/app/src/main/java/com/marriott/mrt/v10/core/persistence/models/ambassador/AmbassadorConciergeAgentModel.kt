package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class AmbassadorConciergeAgentModel(
        @PrimaryKey val customerId: String,
        //Agent detail
        val agentName: String,
        val agentEmail: String,
        val agentNumber: String,
        val agentSupportTime: String,
) : BaseModel(currentModelVersion = 1)
