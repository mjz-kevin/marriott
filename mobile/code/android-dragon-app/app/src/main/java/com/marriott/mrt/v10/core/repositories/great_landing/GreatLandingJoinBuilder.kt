package com.marriott.mrt.v10.core.repositories.great_landing

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.v3.services.first_copy.FirstCopyService
import com.marriott.mrt.core.network.v3.services.first_copy.request.FirstCopyConsumerRequest
import com.marriott.mrt.core.network.v3.services.first_copy.response.FirstCopyResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.features.booking.common.FirstCopyAnalytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

/**
 * Class used to Post First Copy Request for Join Flow - Great Landing
 */
class GreatLandingJoinBuilder @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val firstCopyAnalytics: FirstCopyAnalytics,
        @Named(NetworkEndpointModule.GREAT_LANDING_ENDPOINT)
        val glEndpoint: RetrofitEndpoint
) {

    companion object {
        private const val PAGE_NAME = "Join"
    }

    /**
     * Perform the Great Landing Enrollment request if the locale is of Chinese Mainland, otherwise
     * return immediate success
     */
    suspend fun build(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            emailAddress: String,
            givenName: String,
            phone: String,
            postalCode: String,
            surname: String,
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val greatLandingEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CHINA_FIRST_COPY_JOIN)

        //Great Landing:-Call First Copy Join flow API, if device locale is CN and if FF is ON.
        //Call Enrollment once First Copy API call is success else return error.
        if (LocaleUtils.isMainlandChinaLocale() && greatLandingEnabled) {
            val firstCopyResponse = postFirstCopyConsumer(
                    communicationPreferences,
                    countryCode,
                    emailAddress,
                    givenName,
                    phone,
                    postalCode,
                    surname
            )

            if (firstCopyResponse.isSuccess) {
                //Call Analytics for API Success
                firstCopyAnalytics.trackFirstCopyAPISuccess(PAGE_NAME)
            } else {
                (firstCopyResponse as? Either.Failure)?.reason?.let {
                    firstCopyAnalytics.trackFirstCopyAPIError(
                            PAGE_NAME,
                            AppConfig.FIRST_COPY_BASE_URL,
                            it.code.orEmpty(),
                            it.apiErrorMessage?.messages?.firstOrNull()?.message
                                    ?: it.message.orEmpty()
                    )
                }
                return@withContext Either.Failure(
                        ApiError(
                                mrtContentResolver.getString(
                                        R.string.CHINA_FIRST_ERROR_MAIN_LABEL_TEXT
                                )
                        )
                )
            }
        }

        return@withContext Either.Success(Unit)
    }

    /**
     * Makes the First Copy Post request for Join flow.
     */
    private suspend fun postFirstCopyConsumer(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            emailAddress: String,
            givenName: String,
            phone: String,
            postalCode: String,
            surname: String
    ): Either<FirstCopyResponse, ApiError> {
        //get communicationPrefs in a comma separated string.
        val communicationPrefs = communicationPreferences.filter { it?.optIn?.getOrNull() == true }
                .map { it?.type?.getOrNull()?.code }.joinToString()
        val timeStamp = DateUtils.getCurrentDateTimeInChineseTimezone().orEmpty()

        val body = FirstCopyConsumerRequest(
                firstName = givenName,
                lastName = surname,
                phone = phone,
                email = emailAddress,
                postalCode = postalCode,
                country = countryCode,
                communicationPreferences = communicationPrefs,
                addressLine1 = StringConstants.EMPTY_STRING,
                addressLine2 = StringConstants.EMPTY_STRING,
                city = StringConstants.EMPTY_STRING,
                stateProvince = StringConstants.EMPTY_STRING,
                other = StringConstants.EMPTY_STRING,
                termConditionTimestamp = timeStamp,
                enrollmentTimestamp = timeStamp,
                crossBorderTimestamp = timeStamp
        )

        return executeModelProviderRequest {
            glEndpoint.service<FirstCopyService>().postFirstCopyConsumer(body)
        }
    }
}
