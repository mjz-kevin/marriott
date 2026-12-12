package com.marriott.mrt.uiautomation.helper

import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.matching
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.loadJsonFromAsset
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.stubDeleteRawGraphQLResponseFromFile
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.stubGetRequest
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.stubGetRequestRegex
import com.marriott.mrt.uiautomation.helper.GraphQLWireMockUtils.stubRawGraphQLResponseFromFile

open class GraphQlMockHelper {

    fun stubAndroidTrips(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidTrips", statusCode)
    }

    fun stubAndroidTripsDetails(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidTripDetails", statusCode)
    }

    fun stubSignInUserWithoutMFA(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidEAASignInUserWithoutMFA", statusCode)
    }

    fun stubTrips(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v3/trips", statusCode)
    }

    fun stubUserBasicInformation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUserBasicInformation", statusCode)
    }

    fun stubUserAccountProgramPartners(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUserAccountProgramPartners", statusCode)
    }

    fun stubUserRewardsInformation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUserRewardsInformation", statusCode)
    }

    fun stubCustomerWishlist(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidCustomerWishlist", statusCode)
    }

    fun stubUserAccountActivity(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUserAccountActivity", statusCode)
    }

    fun stubGetQrCodeQuery(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGetQrCodeQuery", statusCode)
    }

    fun stubPropertyBasicInformationList(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyBasicInformationList", statusCode)
    }

    fun stubRefreshAccessToken(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidEAARefreshAccessToken", statusCode)
    }

    fun stubUpdateCustomerCommunicationOptions(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(
                filename, "/v1/graph/query/androidUpdateCustomerCommunicationOptions", statusCode
        )
    }

    fun stubAssessCustomerRisks(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidAssessCustomerRisks", statusCode)
    }

    fun stubUpdateCustomerSubscriptions(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUpdateCustomerSubscriptions", statusCode)
    }

    fun stubPersonalInfoPreferences(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGetPersonalInfoPrefernces", statusCode)
    }

    fun stubAmbassadorServicePreferencesLookUps(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(
                filename, "/v1/graph/query/AndroidGetAmbassadorServicePreferencesLookUps", statusCode
        )
    }

    fun stubAmbassadorPreferences(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGetAmbassadorPreferences", statusCode)
    }

    fun stubCustomerPreferenceExperience(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidCustomerPreferenceExperience", statusCode)
    }

    fun stubAmbassadorPersonalInfoPreferencesLookUps(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(
                filename, "/v1/graph/query/AndroidGetAmbassadorPersonalInfoPreferencesLookUps", statusCode
        )
    }

    fun stubAndroidCustomer(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidCustomer", statusCode)
    }

    fun stubUpdateContactInfo(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(
                filename, "/v1/graph/query/androidHrtUpdateCustomerContactInformation", statusCode
        )
    }

    fun stubUpdateUserContactInformation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidUpdateUserContactInformation", statusCode)
    }

    fun stubCoBrandPreEqual(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidCobrandPrequal", statusCode)
    }

    fun stubChallengeUserAdaptive(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidChallengeUserAdaptive", statusCode)
    }

    fun stubGetPaymentMethod(filename: String, statusCode: Int) {
        stubGetRequestRegex("/v3/consumers/.*/payment-methods", filename, statusCode)
    }

    fun stubGpcLookUpsByType(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGPCLookupsByTypes", statusCode)
    }

    fun stubLookupCustomerProfiles(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidLookupCustomerProfiles", statusCode)
    }

    fun stubGetMobFile(filename: String, statusCode: Int) {
        stubGetRequest("/mobfile.json", statusCode, filename)
    }

    fun stubGetFeatureFlags(filename: String, statusCode: Int) {
        stubGetRequest("/featureflags_android_cn.json", statusCode, filename)
    }

    fun stubGetMobileConfig(filename: String, statusCode: Int) {
        stubGetRequest("/mobileconfig.json", statusCode, filename)
    }

    fun stubGetDtt(filename: String, statusCode: Int) {
        stubGetRequest("/dtt.json", statusCode, filename)
    }

    fun stubGetMobileContent(filename: String, statusCode: Int) {
        stubGetRequest("/mobilecontent.json", statusCode, filename)
    }

    fun stubGetNoLateCheckOutProperties(filename: String, statusCode: Int) {
        stubGetRequest("/no_late_checkout_properties.json.json", statusCode, filename)
    }

    fun stubGetLookupsCommunicationOptionTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.communication-option-type-types", statusCode, filename)
    }

    fun stubAndroidBrands(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidBrands")
    }

    fun stubGetRateTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/rate-types", statusCode, filename)
    }

    fun stubGetLookUpsCreditCardTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.creditcard-types", statusCode, filename)
    }

    fun stubLowestAvailableRatesSortByDistance(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(
                filename, "/v2/queries/lowest-available-rates?sort=%2Bdistance&offset=0&limit=199"
        )
    }

    fun stubLowestAvailableRateByLocation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidLowestAvailableRateByLocation")
    }

    fun stubLowestAvailableRateByGeoLocation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidLowestAvailableRateByGeolocation")
    }

    fun stubPropertyMedia(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyMedia")
    }

    fun stubPropertyBasicInformation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyBasicInformation")
    }

    fun stubFolio(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidFolio")
    }

    fun stubGeneratedAccountOneTimePassword(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGenerateAccountOneTimePassword")
    }

    fun stubGenerateCustomerOneTimePassword(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidGenerateCustomerOneTimePassword")
    }

    fun stubValidateCustomerOneTimePassword(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidValidateCustomerOneTimePassword")
    }

    fun stubEnrollCustomer(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidEnrollCustomer")
    }

    fun stubAccountActivationReadiness(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidAccountActivationReadiness")
    }

    fun stubFolios(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidFolios")
    }

    fun stubLowestAvailableRatesByPropertyIds(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidLowestAvailableRateByPropertyIds")
    }

    fun stubPropertyPhotoTours(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyPhotoTours")

    }

    fun stubPropertyMessages(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyMessages")

    }

    fun stubPropertyRestaurantsQuery(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyRestaurantsQuery")

    }

    fun stubCreateGuestList(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidCreateGuestList")
    }

    fun stubAttractions(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v2/queries/attractions")

    }

    fun stubPropertyAttribute(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyAttribute")

    }

    fun stubPropertyTransportation(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyTransportation")

    }

    fun stubOfferById(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidOfferById")

    }

    fun stubCarts(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v2/carts")

    }

    fun stubCartsWithId(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                post(urlPathMatching("/v2/carts/[0-9a-fA-F\\-]+")).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubDeleteCarts(filename: String, statusCode: Int) {
        stubDeleteRawGraphQLResponseFromFile(filename, "/v2/carts/.*")

    }

    fun stubPropertyOffers(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyOffers")

    }

    fun stubPropertyFacilitiesAndServices(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyFacilitiesAndServices")
    }

    fun stubPropertyFitness(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyFitness")
    }

    fun stubPropertySwimming(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertySwimming")
    }

    fun stubPropertyPolicies(filename: String, statusCode: Int) {
        stubRawGraphQLResponseFromFile(filename, "/v1/graph/query/androidPropertyPolicies")
    }

    fun stubGetLookupsPurposeTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.purpose-types", statusCode, filename)

    }

    fun stubGetLookupsCountryDialingCodeTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.country-dialing-code-types", statusCode, filename)

    }

    fun stubGetLookupsCountryRegionTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.countryregion-types", statusCode, filename)

    }

    fun stubGetLookupsAddressTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.address-types", statusCode, filename)

    }

    fun stubGetLookupsLanguageTypes(filename: String, statusCode: Int) {
        stubGetRequest("/v2/lookups?include=lookups.language-types", statusCode, filename)

    }


    fun stubProductQuery(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                post(urlPathEqualTo("/v2/queries/products")).withQueryParam(
                        "include", equalTo(
                        "products.availability-attributes,products.basic-information,products.rates,products.rate-details,products.total-pricing,products.attributes"
                )
                ).withQueryParam("offset", equalTo("0")).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetSuggestionsWithAnyCity(
            query: String, responseAssetFile: String, statusCode: Int
    ) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathEqualTo("/v2/suggestions")).withQueryParam("q", equalTo(query))
                        .withQueryParam("sessionid", matching(".+")).willReturn(
                                aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                        .withBody(loadJsonFromAsset(responseAssetFile))
                        )
        )
    }

    fun stubGetSuggestionsWithAnyPlaceId(
            responseAssetFile: String, statusCode: Int
    ) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathEqualTo("/v2/suggestions")).withQueryParam("placeId", matching(".+"))
                        .withQueryParam("sessionid", matching(".+")).willReturn(
                                aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                        .withBody(loadJsonFromAsset(responseAssetFile))
                        )
        )
    }

    fun stubGetPromotionsForAnyConsumer(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/consumers/.*/promotions")).withQueryParam(
                        "include", equalTo("promotions.descriptions,promotions.media,promotions.offers.descriptions")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json").withBody(
                                loadJsonFromAsset(filename)
                        )
                )
        )
    }

    fun stubGetSuggestionsWithChineseQuery(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathEqualTo("/v2/suggestions")).withQueryParam(
                        "q", equalTo("Los Angeles, 加利福尼亚美国")
                ).withQueryParam("sessionid", matching(".+")).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetProductDetailsWithTerms(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/products/.*")).withQueryParam(
                        "include", equalTo("products.terms-and-conditions")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetProductWithProductDescriptions(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/products/.*")).withQueryParam(
                        "include", equalTo("products.descriptions")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetProductWithAcceptedPaymentMethods(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/products/.*")).withQueryParam(
                        "include", equalTo("products.accepted-payment-methods,products.available-add-ons")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetProductWithRateDetails(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/products/.*")).withQueryParam(
                        "include", equalTo("products.rate-details")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetCartItemTotalPricing(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v2/carts/.*/items/.*/total-pricing")).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubGetConsumerPaymentMethods(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching("/v3/consumers/.*/payment-methods")).withQueryParam(
                        "version", equalTo("3.1")
                ).willReturn(
                        aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                .withBody(loadJsonFromAsset(filename))
                )
        )
    }

    fun stubPostAnyConsumerPaymentMethods(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                post(urlPathMatching("/v3/consumers/.*/payment-methods")).withQueryParam("version", equalTo("3.1"))
                        .willReturn(
                                aResponse().withStatus(statusCode).withHeader("Content-Type", "application/json")
                                        .withBody(loadJsonFromAsset(filename))
                        )
        )
    }

    fun stubFeatureFlags(filename: String, statusCode: Int) {
        BaseTest.wireMockServer.stubFor(
                get(urlEqualTo("/featureflags_android_cn.json"))
                        .willReturn(
                                aResponse()
                                        .withStatus(statusCode)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(loadJsonFromAsset(filename))
                        )
        )
    }
}
