package com.marriott.mrt.v10.core.freedompay

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.persistence.daos.qr.QRDao
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel
import com.marriott.mrt.v10.core.repositories.qr.GQLCustomerQrCodeBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

// suppressing kotlin:s6310 - Avoid hardcoded dispatchers
@SuppressWarnings("kotlin:S6310")
@Singleton
class QRPoolRepository @Inject constructor(
    private val qrDao: QRDao,
    private val qrBuilder: GQLCustomerQrCodeBuilder
) {
    /**
     * This method checks for the valid QRCodes in the Database and then call builder method to
     * get the QRCodes in a loop. QRCodeModel is inserted to DB. Later return the valid QRCode
     */
    suspend fun fetchQRCode(
        customerId: String,
        maxQRCount: Int
    ): QRModel? = withContext(
        Dispatchers.IO
    ) {
        val qrCodesCount = qrDao.getCount(System.currentTimeMillis())
        var index = 0
        while (index < maxQRCount - qrCodesCount) {
            val qrCodeResult = qrBuilder.build(customerId)
            if (qrCodeResult is Either.Success) {
                populateDefaultModelData(qrCodeResult.value)
                qrDao.insert(qrCodeResult.value)
            }
            index++
        }
        qrDao.deleteExpiredNUsedQR(System.currentTimeMillis())
        return@withContext qrDao.getQRCode(System.currentTimeMillis())
    }

    /**
     * This method marks the QRCode as used and update the Database Table
     */
    suspend fun markAsUsed(qrModel: QRModel) = withContext(Dispatchers.IO) {
        qrModel.isUsed = true
        qrDao.update(qrModel)
    }
}
