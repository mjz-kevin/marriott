package com.marriott.mrt.v10.core.repositories.user

import com.google.android.gms.common.util.CollectionUtils.listOf
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerCommunicationOptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerSubscriptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerCommunicationOptionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerSubscriptionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.CustomerSubscriptionsModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject

class GQLSubscriptionBuilder @Inject constructor(
        private val userAPIService: UserGQLService
) {

    companion object {
        private const val NOTIFICATION_TYPE = "MGRS"
        const val NOTIFICATION_METHOD = "Push"
        private const val NOTIFICATION_BRANDS = "All"
        const val COMM_PREF_TYPE_MARKET = "MRKT"
    }

    suspend fun buildUpdatePushSubscription(
            customerId: String,
            stayPushInd: Boolean,
            deviceId: String,
            guestServiceId: String
    ): Either<CustomerSubscriptionsModel, ApiError> {
        val input = mutableListOf(
                CustomerSubscriptionInput(
                        deviceId = deviceId.toOptional(),
                        deviceInfo = getDeviceInfo().toOptional(),
                        guestServiceDeviceId = guestServiceId.toOptional(),
                        subscribed = stayPushInd.toOptional(),
                        method = LookupInput(NOTIFICATION_METHOD).toOptional(),
                        brand = LookupInput(NOTIFICATION_BRANDS).toOptional(),
                        type = LookupInput(NOTIFICATION_TYPE).toOptional()
                )
        )
        return when (
            val response = userAPIService.updateCustomerSubscriptions(
                    customerId,
                    input
            )
        ) {
            is Either.Success -> {
                Either.Success(
                        mapToCustomerSubscriptions(
                                deviceId,
                                response.value.response?.updateCustomerSubscriptions?.subscriptions
                        )
                )
            }

            is Either.Failure -> {
                Either.Failure(response.reason.toApiError())
            }
        }
    }

    private fun mapToCustomerSubscriptions(deviceId: String, subscriptions: List<AndroidUpdateCustomerSubscriptionsMutation.Subscription?>?): CustomerSubscriptionsModel {
        // TODO: This check is added to handle https://jira.marriott.com/browse/PO-39399, we can remove this check once GQL handles this.
        return subscriptions?.find { it?.deviceId == deviceId }.let {
            CustomerSubscriptionsModel(
                    deviceId = it?.deviceId,
                    deviceInfo = it?.deviceInfo,
                    guestServiceDeviceId = it?.guestServiceDeviceId,
                    methodCode = it?.method?.code.toString(),
                    typeCode = it?.type?.code.toString(),
                    typeDescription = it?.type?.description.toString(),
                    subscribed = it?.subscribed.getOrFalse(),
                    brandCode = it?.brand?.code
            )
        }
    }

    fun buildOffersPromotionsCommOptionModelList(isOfferEnabled: Boolean): List<CommunicationOptionsModel> =
            listOf(
                    CommunicationOptionsModel(
                            methodCode = NOTIFICATION_METHOD,
                            typeCode = COMM_PREF_TYPE_MARKET,
                            subscribed = isOfferEnabled
                    )
            )

    /**
     * Method to update the communicationOptions to Server
     * @param customerId CustomerId
     * @param revisionToken revisionToken
     * @param userChangedOptionsModelList User Changed Option Model List
     * @param remoteOptionModelList remote API returned option Model List
     */
    suspend fun updateCommunicationOptionsSubscription(
            customerId: String,
            revisionToken: String,
            userChangedOptionsModelList: List<CommunicationOptionsModel>,
            remoteOptionModelList: List<CommunicationOptionsModel>?
    ): Either<List<CommunicationOptionsModel>, ApiError> {
        return userAPIService.updateCustomerCommunicationOptionsSubscription(
                customerId,
                revisionToken,
                remoteOptionModelList.toOptionInputListWithUpdateToggle(userChangedOptionsModelList)
        ).mapToEither("Failed to update Communication Options") {
            it?.updateCustomerCommunicationOptions?.options.toOptionModelList()
        }
    }

    private fun List<CommunicationOptionsModel>?.toOptionInputListWithUpdateToggle(
            userChangedOptionsModelList: List<CommunicationOptionsModel>
    ): List<CustomerCommunicationOptionInput> = this.orEmpty().map {
        CustomerCommunicationOptionInput(
                subscribed = getSubscribedToggle(it, userChangedOptionsModelList).toOptional(),
                method = LookupInput(it.methodCode).toOptional(),
                type = LookupInput(it.typeCode).toOptional()
        )
    }

    /**
     * This method returns subscribed value from the [userChangedOptionModelList] if methodCode and typeCode matches
     * or else the default subscribed value in remote Model will be copied.
     */
    private fun getSubscribedToggle(
            remoteOptionModel: CommunicationOptionsModel,
            userChangedOptionModelList: List<CommunicationOptionsModel>
    ) = userChangedOptionModelList.find {
        it.methodCode.equals(remoteOptionModel.methodCode, true) &&
                it.typeCode.equals(remoteOptionModel.typeCode, true)
    }?.subscribed ?: remoteOptionModel.subscribed

    private fun List<AndroidUpdateCustomerCommunicationOptionsMutation.Option?>?.toOptionModelList():
            List<CommunicationOptionsModel> = this.orEmpty().mapNotNull {
        CommunicationOptionsModel(
                methodCode = it?.method?.code.toString(),
                methodDescription = it?.method?.description.toString(),
                typeCode = it?.type?.code.toString(),
                typeDescription = it?.type?.description.toString(),
                subscribed = it?.subscribed.getOrFalse()
        )
    }

    private fun getDeviceInfo(): String {
        val makeAndModel =
                "${DeviceUtils.BuildInfo.manufacturer()} ${DeviceUtils.BuildInfo.model()}"
        val flavorAndVersion = "${BuildConfig.FLAVOR} ${BuildConfig.VERSION_NAME}"
        val densityInfo = "${DeviceUtils.Application.getDevicePixel()} dpi"
        val osInfo =
                "${DeviceUtils.BuildInfo.releaseVersion()} API( ${DeviceUtils.BuildInfo.sdkVersion()})"
        return "$makeAndModel $flavorAndVersion $densityInfo  $osInfo"
    }
}
