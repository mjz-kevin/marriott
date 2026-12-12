package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerFeatureDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import javax.inject.Inject

class GQLCustomerFeaturesBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {
    suspend fun updateCustomerFeatures(
            customerId: String,
            customerFeaturesList: List<CustomerFeatureInput>?
    ): Either<FeaturesByGroupModel, ApiError> {
        return userGQLService.updateCustomerFeatures(
                customerId,
                customerFeaturesList
        ).mapToEither("Failed to update Customer Features") {
            val featuresByGroup = it?.addCustomerFeatures?.customer?.featuresByGroup?.featuresByGroupFields
            FeaturesByGroupModel(
                    privacyConsentFeatures =
                    featuresByGroup?.privacyConsentFeatures?.toPrivacyConcernFeatureModel(),
                    ancillaryFeatures =
                    featuresByGroup?.ancillaryFeatures?.toAncillaryFeatureModel(),
                    preferencesFeatures =
                    featuresByGroup?.preferencesFeatures?.toPreferencesFeatureModel()
            )
        }
    }

    private fun List<FeaturesByGroupFields.PrivacyConsentFeature?>?.toPrivacyConcernFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun List<FeaturesByGroupFields.AncillaryFeature?>?.toAncillaryFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun List<FeaturesByGroupFields.PreferencesFeature?>?.toPreferencesFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun CustomerFeatureDetails.toFeatureModel(): FeatureModel {
        return FeatureModel(
                feature = this.feature?.code?.let {
                    FeatureDetailModel(
                            code = it,
                            enumCode = this.feature?.enumCode?.rawValue.toString(),
                            description = this.feature?.description,
                    )
                },
                value = this.value
        )
    }
}

data class CustomerFeatureInput(
        val value: String,
        val code: String
)
