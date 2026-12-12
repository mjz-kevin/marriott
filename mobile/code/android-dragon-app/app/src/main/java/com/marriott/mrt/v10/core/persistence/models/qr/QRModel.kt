package com.marriott.mrt.v10.core.persistence.models.qr

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class QRModel(
    val qrCodeResponse: String?,
    val expirationDateTime: Long = 0,
    var isUsed: Boolean = false,
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
) : BaseModel(currentModelVersion = 1) {
    val isExpired
        get() = System.currentTimeMillis() > expirationDateTime
}
