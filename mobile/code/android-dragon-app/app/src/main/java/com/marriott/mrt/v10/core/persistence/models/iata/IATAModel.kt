package com.marriott.mrt.v10.core.persistence.models.iata

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model to store valid IATA Numbers with association to the user account.
 * Valid, unexpired IATA Numbers will be submitted in the Book Trip request.
 * More info: https://confluence.marriott.com/display/DBU4/Marketing+Campaign+Tracking+with+IATA+Number
 *
 * @param iataNumber submitted with Booking requests to track marketing by Marriott Corporate
 * @param customerId of the account this IATA # should be associated to
 *                   customerId can be empty -- this is a "Free IATA" associated to unauthenticated users
 * @param expiryDate how long the IATA # is valid for, usually 1 week from receipt from a deep link
 */
@Entity
data class IATAModel(
        @PrimaryKey val iataNumber: String,
        val customerId: String,
        val expiryDate: Long
) : BaseModel(currentModelVersion = 1)
