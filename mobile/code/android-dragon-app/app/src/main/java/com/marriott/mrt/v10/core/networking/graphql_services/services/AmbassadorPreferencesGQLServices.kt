package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmbassadorConciergeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPreferenceExperienceQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPreferencesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorServicePreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetPersonalInfoPreferncesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveAmbassadorServicePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveCustomerPersonalInfoPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateAmbassadorExperiencePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferenceAmbassadorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferenceExperienceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferencePersonalInfoInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * GQL service class to handle all AmbassadorPreferences related GQL queries and mutations
 */
class AmbassadorPreferencesGQLServices @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * This function to fetch the Ambassador Services Preferences
     * @param customerId
     */
    suspend fun fetchAmbassadorServicesPreferences(
            customerId: String
    ): Either<GQLResponse<AndroidGetAmbassadorPreferencesQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGetAmbassadorPreferencesQuery(customerId = customerId))

    /**
     * This function to fetch the Ambassador Service LookUps
     */
    suspend fun fetchAmbassadorServiceLookUps(): Either<GQLResponse<AndroidGetAmbassadorServicePreferencesLookUpsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidGetAmbassadorServicePreferencesLookUpsQuery(
                            contactMethod = LookupType.CONTACT_OPTIONS,
                            contactTimes = LookupType.CONTACT_TIME_OPTIONS
                    )
            )

    suspend fun fetchAmbassadorExperienceLookUp(type: LookupType, typeTwo: LookupType, typeThree: LookupType): Either<GQLResponse<AndroidCustomerQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidCustomerQuery(type = type, lookupsByTypeType2 = typeTwo, lookupsByTypeType3 = typeThree)
            )

    suspend fun fetchAmbassadorUserSelectedExperience(customerId: String): Either<GQLResponse<AndroidCustomerPreferenceExperienceQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidCustomerPreferenceExperienceQuery(customerId = customerId))

    /**
     * This function helps to update Ambassador Personal Info
     */
    suspend fun saveAmbassadorPersonalInfoPreferences(
            saveCustomerPreferencePersonalInfoInput: SaveCustomerPreferencePersonalInfoInput
    ): Either<GQLResponse<AndroidSaveCustomerPersonalInfoPreferencesMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidSaveCustomerPersonalInfoPreferencesMutation(saveCustomerPreferencePersonalInfoInput)
            )

    /**
     * This function is for fetching the Ambassador PersonalInfo LookUps
     */
    suspend fun fetchAmbassadorPersonalInfoLookUps(): Either<GQLResponse<AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery(
                            industryOccupationType = LookupType.INDUSTRY_OCCUPATION_LIST,
                            petsType = LookupType.PET_TYPE_LIST,
                            petsOptionsType = LookupType.PET_OPTIONS_LIST
                    )
            )

    /**
     * This function is for fetching the Ambassador PersonalInfo Preferences
     */
    suspend fun fetchPersonalInfoPreferences(
            customerId: String
    ): Either<GQLResponse<AndroidGetPersonalInfoPreferncesQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGetPersonalInfoPreferncesQuery(customerId))

    /**
     * This Function is responsible to get Agent contact information.
     */
    suspend fun fetchAgentInfo(
            customerId: String
    ): Either<GQLResponse<AndroidAmbassadorConciergeQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidAmbassadorConciergeQuery(customerId))

    /**
     * This function is responsible to save the Ambassador Service Preferences
     */
    suspend fun saveAmbassadorServicePreferences(
            input: SaveCustomerPreferenceAmbassadorInput
    ): Either<GQLResponse<AndroidSaveAmbassadorServicePreferencesMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidSaveAmbassadorServicePreferencesMutation(input))

    /**
     * This function is responsible to save the Ambassador Experience Preferences
     */
    suspend fun saveAmbassadorExperiencePreferences(
            input: SaveCustomerPreferenceExperienceInput
    ): Either<GQLResponse<AndroidUpdateAmbassadorExperiencePreferencesMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidUpdateAmbassadorExperiencePreferencesMutation(input))
}
