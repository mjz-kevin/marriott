package com.marriott.mrt.v10.core.persistence.models.quick_login

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class QuickLoginCredentialModel(
        @PrimaryKey val username: String,
        val password: String,
        val description: String
) : BaseModel(currentModelVersion = 1)
