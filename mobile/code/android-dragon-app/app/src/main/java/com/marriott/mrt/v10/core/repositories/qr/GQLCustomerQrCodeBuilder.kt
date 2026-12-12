package com.marriott.mrt.v10.core.repositories.qr

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetQrCodeQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLCustomerQrCodeBuilder @Inject constructor(
    private val userGQLService: UserGQLService
) {

    suspend fun build(
        customerId: String
    ): Either<QRModel, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = userGQLService.getCustomerQrCode(
                customerId = customerId,
                deviceId = DeviceUtils.Application.getDeviceId()
            )
        ) {
            is Either.Success -> {
                Either.Success(
                    mapResponseToQRModel(
                        data.value.response?.customer?.qrCode
                    )
                )
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun mapResponseToQRModel(
        qrCodeResponse: AndroidGetQrCodeQuery.QrCode?
    ): QRModel {
        val qrCodeDisplayData = QRCodeDisplayData(
            accountId = qrCodeResponse?.accountId,
            acctStat = qrCodeResponse?.acctStat,
            dateDTM = qrCodeResponse?.dateDTM.toString(),
            eliteLvl = qrCodeResponse?.eliteLvl,
            encryptedPayLoad = qrCodeResponse?.encryptedPayLoad,
            expireDateTime = qrCodeResponse?.expireDateTime.toString(),
            frstn = qrCodeResponse?.frstn,
            lstn = qrCodeResponse?.lstn,
            lvlTypeId = qrCodeResponse?.lvlTypeId,
            refId = qrCodeResponse?.refId
        )

        return QRModel(
            qrCodeResponse = GsonObject.convertObjectToJson(qrCodeDisplayData),
            expirationDateTime = DateUtils.convertFPDateTimeToMilliSeconds(
                qrCodeResponse?.expireDateTime.toString()
            )
        )
    }

    data class QRCodeDisplayData(
        val accountId: String?,
        val acctStat: String?,
        val dateDTM: String?,
        val eliteLvl: String?,
        val encryptedPayLoad: String?,
        val expireDateTime: String?,
        val frstn: String?,
        val lstn: String?,
        val lvlTypeId: String?,
        val refId: String?
    )
}
