package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.Offer
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.OfferGQLService
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.offers.PropertyOfferBuilder
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PropertyOfferBuilderTest : MarriottBaseBuilderTest<PropertyOfferBuilder>() {

    private val offerService = mockk<OfferGQLService>()
    private val dateResolver = mockk<MRTDateResolver>()
    private val featureFlagRepository = mockk<FeatureFlagRepository>()

    override fun builderProvider(): PropertyOfferBuilder = PropertyOfferBuilder(
            offerGQLService = offerService,
            dateResolver = dateResolver,
            featureFlagRepository = featureFlagRepository
    )

    @Test
    fun `assert correct offer query is executed for feature flag`() {
        val offerId = "OFF-97645"
        val defaultLimit = SearchGQLService.MAX_LAR_QUERY

        // mock data to return
        coEvery {
            offerService.getOffer(offerId, defaultLimit, true)
        } returns EitherUtils.buildGQLSuccessEither(data = buildOfferQueryData(id = "1"))

        coEvery {
            offerService.getOfferById(offerId, defaultLimit, true)
        } returns EitherUtils.buildGQLSuccessEither(data = buildOfferByIdQueryData(id = "2"))

        // test with feature flag set to false (regular offer query)
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_OFFER_BY_ID) } returns false
        coEvery { featureFlagRepository.getFeatureFlagState(FeatureFlagEntry.MRT_MBOP_PROPERTY_MEDIA_DAC) } returns true
        setupBuilder()
        runTest {
            val result = builder.buildOffer("OFF-97645")
            result.verifySuccess {
                this.id isEqualTo "1"
            }
        }

        // test with feature flag set to true (offerById query)
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_OFFER_BY_ID) } returns true
        runTest {
            val result = builder.buildOffer("OFF-97645")
            result.verifySuccess {
                this.id isEqualTo "2"
            }
        }
    }

    private fun buildOfferQueryData(id: String): AndroidOfferQuery.Data {
        return AndroidOfferQuery.Data(
                offer = AndroidOfferQuery.Offer(
                        __typename = "",
                        additionalTerms = null,
                        clusterCode = "TST",
                        description = null,
                        descriptionTeaser = null,
                        minimumStay = null,
                        needToKnow = null,
                        offer = Offer(
                                id = id,
                                title = "Offer",
                                bookingEndDate = null,
                                bookingStartDate = null,
                                numProperties = null,
                                offerCategory = null,
                                media = null,
                                photos = null
                        ),
                        offerType = null,
                        parentOfferType = null,
                        participatingProperties = null,
                        stayEndDate = null,
                        stayStartDate = null,
                        termsAndConditions = null,
                        url = "url"
                )
        )
    }

    private fun buildOfferByIdQueryData(id: String): AndroidOfferByIdQuery.Data {
        return AndroidOfferByIdQuery.Data(
                offerById = AndroidOfferByIdQuery.OfferById(
                        __typename = "",
                        onOffer = AndroidOfferByIdQuery.OnOffer(
                                __typename = "",
                                additionalTerms = null,
                                clusterCode = "TST",
                                description = null,
                                descriptionTeaser = null,
                                minimumStay = null,
                                needToKnow = null,
                                offer = Offer(
                                        id = id,
                                        title = "OfferById",
                                        bookingEndDate = null,
                                        bookingStartDate = null,
                                        numProperties = null,
                                        offerCategory = null,
                                        photos = null,
                                        media = null
                                ),
                                offerType = null,
                                parentOfferType = null,
                                participatingProperties = null,
                                stayEndDate = null,
                                stayStartDate = null,
                                termsAndConditions = null,
                                url = "url"
                        ),
                        onCustomerSignInRequiredError = null,
                        onCustomerNotEligibleError = null
                )
        )
    }
}
