package com.marriott.mrt.v10.core.persistence.models.member_number

import com.marriott.mrt.v10.core.persistence.models.BaseModel

data class MemberNumberModel(
        val message: String,
        val code: String,
        val httpStatus: Int
) : BaseModel(currentModelVersion = 1)
