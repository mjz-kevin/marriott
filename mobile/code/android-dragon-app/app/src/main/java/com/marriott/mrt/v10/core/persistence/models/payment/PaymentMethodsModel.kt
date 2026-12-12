package com.marriott.mrt.v10.core.persistence.models.payment

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel

/**
 * This data model holds the list of available payment methods the user has
 */
@Entity
data class PaymentMethodsModel(
        @PrimaryKey val id: String,
        var paymentMethods: List<UserPaymentMethodModel> = emptyList()
) : BaseModel(currentModelVersion = 1)
