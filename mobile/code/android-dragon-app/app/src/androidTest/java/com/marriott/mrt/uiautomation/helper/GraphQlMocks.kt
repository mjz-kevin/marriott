package com.marriott.mrt.uiautomation.helper

open class GraphQlMocks : GraphQlMockHelper() {

    fun stubEssentialCalls() {
        stubGetMobFile("common-mobfile.json", 200)
        stubFeatureFlags("featureFlags/featureFlagsDefault.json", 200)
        stubGetMobileConfig("common-mobileConfig.json", 200)
        stubGetDtt("common-dtt.json", 200)
        stubGetMobileContent("common-mobileContent.json", 200)
        stubGetNoLateCheckOutProperties("noLateCheckoutProp.json", 200)
        stubGetLookupsCommunicationOptionTypes("common-lookupsCommunications.json", 200)
        stubAndroidBrands("common-androidBrands.json", 200)
        stubGetRateTypes("common-RateTypes.json", 200)
        stubGetPromotionsForAnyConsumer("common-consumerPromotions.json", 200)
        stubCoBrandPreEqual("common-CoBrandPreEqual.json", 200)
    }

    fun accessPlatinumUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("platinumUserBasicInfo.json", 200)
        stubUserAccountProgramPartners("platinumAccountProgramPartner.json", 200)
        stubUserRewardsInformation("platinumUserRewards.json", 200)
        stubCustomerWishlist("empty-customerWishlist.json", 200)
        stubAndroidTrips("platinumAndroidTrips.json", 200)
        stubUserAccountActivity("platinumAccountActivity.json", 200)
        stubGetQrCodeQuery("platinumQrCodeQuery.json", 200)
        stubAndroidTripsDetails("platinumAndroidTrips.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)
    }

    fun accessNewUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("newUserBasicInformation.json", 200)
        stubUserAccountProgramPartners("common-accountProgramPartner.json", 200)
        stubUserRewardsInformation("newUserRewardsInfo.json", 200)
        stubCustomerWishlist("empty-customerWishlist.json", 200)
        stubAndroidTrips("empty-AndroidTrips.json", 200)
        stubUserAccountActivity("newUserAccountActivity.json", 200)
        stubGetQrCodeQuery("newUserGetQrQuery.json", 200)
        stubAndroidTripsDetails("empty-AndroidTrips.json", 200)
        stubUpdateCustomerCommunicationOptions("common-CustomerCommunicationOptions.json", 200)
        stubUpdateCustomerSubscriptions("common-customerSubscription.json", 200)
        stubPropertyBasicInformationList("propertyBasicInformationLA.json", 200)
        stubPropertyMedia("common-propertyMedia.json", 200)
    }

    fun accessSilverUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("silverUserBasicInfo.json", 200)
        stubUserAccountProgramPartners("common-accountProgramPartner.json", 200)
        stubUserRewardsInformation("silverUserRewardsInfo.json", 200)
        stubCustomerWishlist("empty-customerWishlist.json", 200)
        stubAndroidTrips("empty-AndroidTrips.json", 200)
        stubUserAccountActivity("silverUserAccountActivity.json", 200)
        stubGetQrCodeQuery("silverUserGetQrCode.json", 200)
        stubAndroidTripsDetails("empty-AndroidTrips.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)

    }

    fun accessGoldUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("goldUserBasicInfo.json", 200)
        stubUserAccountProgramPartners("common-accountProgramPartner.json", 200)
        stubUserRewardsInformation("goldUserRewards.json", 200)
        stubCustomerWishlist("empty-customerWishlist.json", 200)
        stubAndroidTrips("empty-AndroidTrips.json", 200)
        stubUserAccountActivity("goldUserAccountActivity.json", 200)
        stubGetQrCodeQuery("goldUserQrCode.json", 200)
        stubAndroidTripsDetails("empty-AndroidTrips.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)

    }

    fun accessTitaniumUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("titaniumUserBasicInfo.json", 200)
        stubUserAccountProgramPartners("common-accountProgramPartner.json", 200)
        stubUserRewardsInformation("titaniumUserRewardsInfo.json", 200)
        stubCustomerWishlist("empty-customerWishlist.json", 200)
        stubAndroidTrips("common-AvailableUserTrips.json", 200)
        stubUserAccountActivity("titaniumUserAccountActivity.json", 200)
        stubGetQrCodeQuery("titaniumUserQrCode.json", 200)
        stubAndroidTripsDetails("common-AvailableUserTripDetails.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)

    }

    fun accessAmbassadorUserAccountStub() {
        stubSignInUserWithoutMFA("common-SignInWithoutMfa.json", 200)
        stubUserBasicInformation("ambUserBasicInfo.json", 200)
        stubUserAccountProgramPartners("common-accountProgramPartner.json", 200)
        stubUserRewardsInformation("ambUserRewardsInfo.json", 200)
        stubCustomerWishlist("common-Added-Wishlist.json", 200)
        stubAndroidTrips("ambUserTrips.json", 200)
        stubUserAccountActivity("common-userAccountActivityWithPastTrips.json", 200)
        stubGetQrCodeQuery("ambUserQrCode.json", 200)
        stubAndroidTripsDetails("common-AvailableUserTripDetails.json", 200)
        stubPersonalInfoPreferences("common-personalInfoPref.json", 200)
        stubAmbassadorServicePreferencesLookUps("ambServicePrefLookUps.json", 200)
        stubAmbassadorPreferences("ambPreference.json", 200)
        stubCustomerPreferenceExperience("common-CustomerPreferenceExperience.json", 200)
        stubAmbassadorPersonalInfoPreferencesLookUps("ambPersonalPrefLookUps.json", 200)
        stubAndroidCustomer("common-androidCustomer.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)

    }

    fun accessHotelDetailPageStub() {
        stubGetSuggestionsWithAnyCity("Los Angeles", "common-suggestionsLA.json", 200)
        stubGetSuggestionsWithAnyPlaceId("common-suggestionsPlaceId.json", 200)
        stubGetSuggestionsWithChineseQuery("common-suggestionsLA.json", 200)
        stubLowestAvailableRatesSortByDistance("common-lowestAvailableRatesSortDistance.json", 200)
        stubPropertyBasicInformation("propertyBasicInformationLA.json", 200)
        stubPropertyPhotoTours("common-propertyPhotoTours.json", 200)
        stubPropertyMessages("common-propertyMessage.json", 200)
        stubPropertyTransportation("common-propertyTransportation.json", 200)
        stubPropertyRestaurantsQuery("common-propertyRestaurantsQuery.json", 200)
        stubPropertyAttribute("common-propertyAttribute.json", 200)
        stubAttractions("common-attractions.json", 200)
        stubPropertyOffers("common-propertyOffersEmpty.json", 200)
        stubPropertyFacilitiesAndServices("common-propertyFacilitiesAndServices.json", 200)
        stubPropertyFitness("common-propertyFitness.json", 200)
        stubPropertySwimming("common-propertySwimming.json", 200)
        stubPropertyPolicies("common-propertyPolicies.json", 200)
        stubPropertyBasicInformationList("common-androidPropertyBasicInfoList.json", 200)
    }

    fun accessCartWithItemStub() {
        accessHotelDetailPageStub()
        stubProductQuery("common-productsAvailabilityAttributeBasicInfoRateDetails.json", 200)
        stubGetProductDetailsWithTerms("common-products-id-terms.json", 200)
        stubGetLookupsPurposeTypes("common-lookupsPurposeTypes.json", 200)
        stubGetProductWithAcceptedPaymentMethods(
                "common-products-id-acceptedPaymentMethods.json", 200
        )
        stubCarts("common-carts.json", 201)
        stubGetCartItemTotalPricing("common-cartsItemsTotalPricing.json", 200)
        stubGetProductWithRateDetails("common-products-id-rateDetails.json", 200)
        stubCoBrandPreEqual("common-CoBrandPreEqual.json", 200)
    }

    fun personalInfoPageStub() {
        stubUpdateCustomerSubscriptions("empty.json", 200)
        stubUpdateCustomerCommunicationOptions("empty.json", 200)
        stubAssessCustomerRisks("common-assesRisk.json", 200)
        stubGenerateCustomerOneTimePassword("common-generateAccountOtpSuccess.json", 200)
        stubValidateCustomerOneTimePassword(
                "common-validateCustomerOneTimePasswordSuccess.json", 200
        )
    }

}
