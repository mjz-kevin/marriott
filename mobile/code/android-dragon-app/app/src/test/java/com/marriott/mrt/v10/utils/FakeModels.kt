package com.marriott.mrt.v10.utils

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.CertificateMatchType
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyRateModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnRedeemConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.config.EnhancedUrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.LateCheckoutDisabledPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.NotificationModel
import com.marriott.mrt.v10.core.persistence.models.config.SoftUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.UrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.WelcomeGiftMessages
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.PriceFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.HotelRatingModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus.NOT_REGISTERED
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.AvailableOrExpired
import com.marriott.mrt.v10.core.persistence.models.user.CoBrandPartner
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.Details
import com.marriott.mrt.v10.core.persistence.models.user.EliteTenure
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.FreeNightsCertificates
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.Relationship
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserGenderModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationShipModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.adapter_model.SearchLocationChip
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyAcceptedPaymentMethodsModel
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyCreditCardsModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import org.apache.commons.lang3.RandomStringUtils
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.random.Random

/**
 * Utility class to provide pre-populated model data for unit testing.
 */
@Suppress("LongParameterList")
object FakeModels {

    fun userFiltersModel(
            customerId: String = "testId",
            sortOrder: FilterSortOrder = FilterSortOrder.DISTANCE,
            showAvailableOnly: Boolean = true,
            currencyType: CurrencyType = CurrencyType.USD,
            priceMin: Double? = null, // unconverted
            priceMax: Double? = null, // unconverted
            amenities: List<Amenity> = emptyList(),
            brands: List<FilterBrand> = emptyList(),
            propertyTypes: List<Amenity> = emptyList(),
    ): UserFiltersModel = UserFiltersModel(
            customerId = customerId,
            sortOrder = sortOrder,
            showAvailableOnly = showAvailableOnly,
            priceFilters = PriceFilterModel(
                    priceMin = priceMin,
                    priceMax = priceMax,
                    filterCurrency = currencyType
            ),
            amenities = amenities,
            brands = brands,
            propertyTypes = propertyTypes,
    )

    fun roomKey(
            confirmationNumber: String = "",
            mobileKeyVendor: MobileKeyVendor = MobileKeyVendor.VING,
            dateIssued: Date = Calendar.getInstance().time,
            expiredDate: Date = Calendar.getInstance().time,
            roomNumber: String = "105",
            extras: Map<String, String> = emptyMap(),
    ): RoomKey = RoomKey(
            confirmationNumber = confirmationNumber,
            vendor = mobileKeyVendor,
            dateIssued = dateIssued,
            expirationDate = expiredDate,
            roomNumber = roomNumber,
            extras = extras,
    )

    fun roomAddOn(): RoomAddOn = RoomAddOn(
            id = "V9",
            categoryCode = "",
            description = "",
            ordinal = "",
            statusCode = "",
            startDate = "",
            endDate = ""
    )

    fun roomProductDetailsModel(): RoomProductDetailsModel = RoomProductDetailsModel(
            productId = "",
            roomDescriptionList = listOf(roomFeature(), roomFeature(), roomFeature())
    )

    fun roomFeature(): RoomFeature = RoomFeature(
            featureTitle = "feature title",
            featureDetailList = listOf("feature detail")
    )

    fun propertyInfoModel(
            propertyCode: String = "",
            propertyName: String = "",
            bookable: Boolean = true,
            isResort: Boolean = false,
            hasGolf: Boolean = false,
            hasSpa: Boolean = false,
            hasFitness: Boolean = false,
            brandCode: String? = "",
            brandName: String? = "",
            openingDate: String? = "",
            latitude: Double? = 0.0,
            longitude: Double? = 0.0,
            timeZone: TimeZone? = null,
            gmtOffset: String = "",
            currency: String? = "",
            participatesInRewardsProgram: Boolean = false,
            category: Int? = 1,
            countryCode: String? = "",
            phones: List<String> = emptyList(),
            addressLine1: String? = "",
            addressCity: String? = "",
            addressStateProvinceCode: String? = "",
            addressStateProvince: String? = "",
            addressPostalCode: String? = "",
            addressCountryDescription: String? = "",
            description: String = "",
            shortDescription: String = "",
            longDescription: String = "",
            descriptionHeaderMessage: String = "",
            creditCards: List<PropertyCreditCardsModel> = emptyList(),
            acceptedPaymentMethods: List<PropertyAcceptedPaymentMethodsModel> = emptyList(),
            averageOverallRating: Float? = 0F,
            totalReviewCount: Int? = 0,
            primaryImageModel: ImageModel? = imageModel(),
            amenitiesFlags: Long = 0,
            localizedPropertyName: String? = null,
            localizedCityName: String? = null,
            defaultImageUrl: String? = null,
            imageFocalPoint: Map<String, String>? = null,
            imageSize: Map<String, String>? = null,
            destinationFeeText: String? = null,
            resortFeeText: String? = null,
            surchargeOrdinanceCostText: String? = null,
            hasUniqueLogo: Boolean = false,
            maxNumberInRooms: Int = 10,
            isMaxHotel: Boolean = false
    ): PropertyInfoModel = PropertyInfoModel(
            propertyCode = propertyCode,
            propertyName = propertyName,
            bookable = bookable,
            isResort = isResort,
            hasGolf = hasGolf,
            hasSpa = hasSpa,
            hasFitness = hasFitness,
            brandCode = brandCode,
            brandName = brandName,
            openingDate = openingDate,
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone,
            gmtOffset = gmtOffset,
            currency = currency,
            participatesInRewardsProgram = participatesInRewardsProgram,
            category = category,
            countryCode = countryCode,
            phones = phones,
            addressLine1 = addressLine1,
            addressCity = addressCity,
            addressStateProvinceCode = addressStateProvinceCode,
            addressStateProvince = addressStateProvince,
            addressPostalCode = addressPostalCode,
            addressCountryDescription = addressCountryDescription,
            description = description,
            shortDescription = shortDescription,
            longDescription = longDescription,
            descriptionHeaderMessage = descriptionHeaderMessage,
            creditCards = creditCards,
            acceptedPaymentMethods = acceptedPaymentMethods,
            averageOverallRating = averageOverallRating,
            totalReviewCount = totalReviewCount,
            primaryImageModel = primaryImageModel,
            amenitiesFlags = amenitiesFlags,
            localizedPropertyName = localizedPropertyName,
            localizedCityName = localizedCityName,
            fallbackPrimaryImageUrl = defaultImageUrl,
            imageFocalPoint = imageFocalPoint,
            imageSize = imageSize,
            destinationFeeText = destinationFeeText,
            resortFeeText = resortFeeText,
            surchargeOrdinanceCostText = surchargeOrdinanceCostText,
            hasUniqueLogo = hasUniqueLogo,
            maxNumberInRooms = maxNumberInRooms,
            isMaxHotel = isMaxHotel
    ).apply { populateDefaultModelData(this) }

    fun selectedPropertyModel(
            propertyCode: String = "",
            propertyName: String = "",
            brandCode: String? = null,
            displayRate: Int? = null,
            ribbonType: String? = null,
            goToFlexCalendar: Boolean = false,
            goToDialer: Boolean = false,
            larModel: SelectedPropertyModel.PropertyLARModel? = null
    ) = SelectedPropertyModel(
            propertyCode = propertyCode,
            propertyName = propertyName,
            brandCode = brandCode,
            displayRate = displayRate,
            ribbonType = ribbonType,
            goToFlexCalendar = goToFlexCalendar,
            goToDialer = goToDialer,
            larModel = larModel
    )

    fun propertyPhotosModel(
            propertyCode: String = "",
            mediaMap: Map<PropertyMediaType, PropertyFeatureImagesModel> = emptyMap()
    ) = PropertyMediaModel(
            propertyCode = propertyCode,
            mediaMap = mediaMap
    )

    private fun imageModel(
            caption: String? = null,
            alternateText: String? = null,
            title: String? = null,
            marketingCaption: String? = null,
            roomPoolIds: List<String> = emptyList(),
            roomTypeIds: List<String> = emptyList(),
            imageUrl: String = ""
    ) = ImageModel(
            caption = caption,
            alternateText = alternateText,
            title = title,
            marketingCaption = marketingCaption,
            roomPoolIds = roomPoolIds,
            roomTypeIds = roomTypeIds,
            imageUrl = imageUrl
    )

    fun propertyPoliciesModel(
            propertyCode: String = "TestPropertyCode",
            checkInTime: String? = null,
            checkOutTime: String? = null,
            petsAllowed: Boolean = false,
            petsPolicyDescription: String? = null,
            petsPolicyNonRefundableFee: Double? = null,
            petsPolicyNumberAllowed: Int? = null
    ) = PropertyPoliciesModel(
            propertyCode = propertyCode,
            checkInTime = checkInTime,
            checkOutTime = checkOutTime,
            petsAllowed = petsAllowed,
            petsPolicyDescription = petsPolicyDescription,
            petsPolicyNonRefundableFee = petsPolicyNonRefundableFee,
            petsPolicyNumberAllowed = petsPolicyNumberAllowed
    )

    fun userInfoModel(
            customerId: String = "",
            givenName: String = "givenName",
            lastName: String = "lastName",
            localizedGivenName: String? = "localizedGivenName",
            localizedLastName: String? = "localizedLastName",
            isEmailSubscribed: Boolean = false,
            isNotificationSubscribed: Boolean = true,
            savedPropertyIds: List<String> = emptyList(),
            addresses: List<UserAddressModel> = listOf(userAddressModel()),
            phones: List<UserPhoneModel> = listOf(userPhoneModel()),
            emails: List<UserEmailModel> = listOf(userEmailModel()),
            isSubscribedForOffer: Boolean = false,
            communicationOptions: List<CommunicationOptionsModel>? = listOf(
                    communicationOptionsModel()
            ),
            featuresByGroup: FeaturesByGroupModel? = null,
            roomPreferences: List<UserPreferenceModel> = emptyList(),
            preferredLanguageCode: String = "",
            birthday: String = "",
            gender: UserGenderModel? = null,
            mfaOptIn: Boolean = false,
            userRelationships: List<UserRelationShipModel>? = null
    ) = UserInfoModel(
            customerId = customerId,
            givenName = givenName,
            lastName = lastName,
            localizedGivenName = localizedGivenName,
            localizedLastName = localizedLastName,
            isEmailSubscribed = isEmailSubscribed,
            isNotificationSubscribed = isNotificationSubscribed,
            savedPropertyIds = savedPropertyIds,
            addresses = addresses,
            phones = phones,
            emails = emails,
            isSubscribedForOffer = isSubscribedForOffer,
            communicationOptions = communicationOptions,
            featuresByGroup = featuresByGroup,
            roomPreferences = roomPreferences,
            preferredLanguageCode = preferredLanguageCode,
            birthday = birthday,
            gender = gender,
            mfaOptIn = mfaOptIn,
            userRelationships = userRelationships
    )

    fun userAddressModel(
            addressCode: String = "",
            addressType: String = "",
            addressLine1: String = RandomStringUtils.randomAlphanumeric(25),
            addressLine2: String = "",
            city: String = RandomStringUtils.randomAlphabetic(15),
            state: String = RandomStringUtils.randomAlphabetic(2),
            country: String = RandomStringUtils.randomAlphabetic(10),
            countryCode: String = "US",
            postalCode: String = RandomStringUtils.randomNumeric(5),
            isMailingAddress: Boolean = false,
            isPrimaryAddress: Boolean = false
    ) = UserAddressModel(
            addressCode = addressCode,
            addressType = addressType,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            city = city,
            state = state,
            country = country,
            countryCode = countryCode,
            postalCode = postalCode,
            isMailingAddress = isMailingAddress,
            isPrimaryAddress = isPrimaryAddress
    )

    fun userEmailModel(
            emailAddress: String = "unit-test@marriott.com",
            isPrimary: Boolean = false
    ) = UserEmailModel(
            emailAddress = emailAddress,
            isPrimary = isPrimary
    )

    fun userPhoneModel(
            countryCode: String = "US",
            phoneCode: String = "MT",
            phoneNumber: String = "2345678901",
            phoneTypeDescription: String = ""
    ) = UserPhoneModel(
            countryCode = countryCode,
            phoneCode = phoneCode,
            phoneNumber = phoneNumber,
            phoneTypeDescription = phoneTypeDescription
    )

    fun userRewardsModel(
            altCustomerId: String = "",
            currentLevelCode: String = "",
            currentLevelDescription: String = "",
            nextLevelCode: String = "",
            nextLevelDescription: String = "",
            nextLifeTimeLevel: Int = 0,
            currentLevelType: String = "",
            nextLevelTypeCode: String = "",
            preferredEarnCurrencyDescription: String = "",
            preferredEarnCurrencyCode: String = "",
            totalRevenue: Int = 0,
            eliteNightsToRenewCurrent: Int = 0,
            programCode: String = "",
            isActive: Boolean = false,
            availablePoints: Int = 0,
            rewardsSummaryYear: Int = 0,
            totalNightsThisYear: Int = 0,
            stayNightsThisYear: Int = 0,
            paidNightsThisYear: Int = 0,
            redemptionNightsThisYear: Int = 0,
            enrollmentDate: String? = null,
            totalNonStayNights: Int = 0,
            promotional: Int = 0,
            creditCardRewards: Int = 0,
            rewardsEvents: Int = 0,
            eliteNightsToAchieveNext: Int = 0,
            nightsRequired: Int = 0,
            currentLevelTypeDescription: String = "",
            nextLevelTypeDescription: String = "",
            eliteLifetimeCode: String = "",
            totalLifeTimeNights: Int? = 0,
            rewardsNumber: String = "",
            totalFNCPoints: Int = 0,
            totalSNAPoints: Int = 0,
            nextLifeTimeLevelNights: Int? = 0,
            eliteTenure: EliteTenure? = null,
            eliteLifeTimeLevelCode: String? = null,
            eliteLifeTimeLevelDescription: String? = null,
            eliteLifeTimeLevel: String? = null,
            nightsForNextLevel: Int = 0,
            availableSNA: AvailableOrExpired = availableOrExpiredModel(),
            expiredSNA: AvailableOrExpired = availableOrExpiredModel(),
            partner: Partner = partnerModel(),
            certificates: FreeNightsCertificates = freeNightCertificates(),
            vistanaPointsExpired: Boolean = true,
            achieveLevelReasonCode: String = "",
            expiredDate: String = "2025-06-19",
            lastQualifyingActivityDate: String = "2025-06-19"
    ) = UserRewardsModel(
            altCustomerId = altCustomerId,
            currentLevelCode = currentLevelCode,
            currentLevelDescription = currentLevelDescription,
            nextLevelCode = nextLevelCode,
            nextLevelDescription = nextLevelDescription,
            nextLifeTimeLevel = nextLifeTimeLevel,
            currentLevelType = currentLevelType,
            nextLevelTypeCode = nextLevelTypeCode,
            preferredEarnCurrencyDescription = preferredEarnCurrencyDescription,
            preferredEarnCurrencyCode = preferredEarnCurrencyCode,
            totalRevenue = totalRevenue,
            eliteNightsToRenewCurrent = eliteNightsToRenewCurrent,
            programCode = programCode,
            isActive = isActive,
            availablePoints = availablePoints,
            rewardsSummaryYear = rewardsSummaryYear,
            totalNightsThisYear = totalNightsThisYear,
            stayNightsThisYear = stayNightsThisYear,
            paidNightsThisYear = paidNightsThisYear,
            redemptionNightsThisYear = redemptionNightsThisYear,
            enrollmentDate = enrollmentDate,
            totalNonStayNights = totalNonStayNights,
            promotional = promotional,
            creditCardRewards = creditCardRewards,
            rewardsEvents = rewardsEvents,
            eliteNightsToAchieveNext = eliteNightsToAchieveNext,
            nightsRequired = nightsRequired,
            currentLevelTypeDescription = currentLevelTypeDescription,
            nextLevelTypeDescription = nextLevelTypeDescription,
            eliteLifetimeCode = eliteLifetimeCode,
            totalLifeTimeNights = totalLifeTimeNights,
            rewardsNumber = rewardsNumber,
            totalSNAPoints = totalSNAPoints,
            totalFNCPoints = totalFNCPoints,
            nextLifeTimeLevelNights = nextLifeTimeLevelNights,
            eliteTenure = eliteTenure,
            eliteLifeTimeLevelCode = eliteLifeTimeLevelCode,
            eliteLifeTimeLevelDescription = eliteLifeTimeLevelDescription,
            eliteLifeTimeLevel = eliteLifeTimeLevel,
            nightsForNextLevel = nightsForNextLevel,
            availableSNA = availableSNA,
            expiredSNA = expiredSNA,
            partner = partner,
            certificates = certificates,
            vistanaPointsExpired = vistanaPointsExpired,
            achieveLevelReasonCode = achieveLevelReasonCode,
            expiredDate = expiredDate,
            lastQualifyingActivityDate = lastQualifyingActivityDate
    )

    private fun availableOrExpiredModel(
            count: Int = 0,
            details: List<Details> = emptyList(),
    ) = AvailableOrExpired(
            count = count,
            details = details
    )

    private fun partnerModel(
            account: String = "",
            code: String? = "",
            preferred: Boolean? = false,
    ) = Partner(account = account, code = code, preferred = preferred)

    fun freeNightCertificates(
            details: List<FreeNightAwardModel> = emptyList()
    ) = FreeNightsCertificates(
            details = details
    )

    fun paymentMethodModel(
            id: String = "",
            paymentMethods: List<UserPaymentMethodModel> = listOf(userPaymentMethodModel())
    ) = PaymentMethodsModel(
            id = id,
            paymentMethods = paymentMethods
    )

    fun userPaymentMethodModel(
            id: String = "",
            customerId: String = "",
            encodedPaymentData: String? = null,
            paymentMethodType: String = "",
            issuerType: String = "A",
            last4DigitCardNumber: String = "",
            cardNickName: String? = null,
            purposeCode: String = "B",
            purposeDescription: String? = null,
            createTimestamp: String = "",
            updateTimestamp: String = "",
            expMonth: Int = 12,
            expYear: Int = 2030,
            isCoBrand: Boolean = false,
            coBrandIssuerCode: String = "PREP",
            coBrandProductCode: String = "",
            isPreferred: Boolean = false,
            freedomPayToken: String = "",
            revisionToken: String = "",
    ) = UserPaymentMethodModel(
            id = id,
            customerId = customerId,
            encodedPaymentData = encodedPaymentData,
            paymentMethodType = paymentMethodType,
            issuerType = issuerType,
            last4DigitCardNumber = last4DigitCardNumber,
            cardNickName = cardNickName,
            purposeCode = purposeCode,
            purposeDescription = purposeDescription,
            createTimestamp = createTimestamp,
            updateTimestamp = updateTimestamp,
            expMonth = expMonth,
            expYear = expYear,
            isCoBrand = isCoBrand,
            coBrandIssuerCode = coBrandIssuerCode,
            coBrandProductCode = coBrandProductCode,
            isPreferred = isPreferred,
            freedomPayToken = freedomPayToken,
            revisionToken = revisionToken
    )

    fun propertyAmenitiesModel(
            propertyCode: String = "",
            attributeCode: String = "FKCD",
            amenityHeader: String = "",
            name: String = "Fake Name",
            typeCode: String = "FKTC",
            typeDescription: String = "Fake Type Description",
            description: String = "Fake Description",
            attributeCategory: String = "Fake Category",
            feeDetailsOriginCurrency: String = "",
            feeDetailsOriginValue: String = "",
            feeDetailsOriginValueDecimalPoint: Int = 0,
            feeDetailsDescription: String = "",
            fee: String = "",
            groupId: String = "",
            groupName: String = ""
    ) = PropertyAmenitiesModel(
            propertyCode = propertyCode,
            attributeCode = attributeCode,
            amenityHeader = amenityHeader,
            name = name,
            typeCode = typeCode,
            typeDescription = typeDescription,
            description = description,
            attributeCategory = attributeCategory,
            feeDetailsOriginCurrency = feeDetailsOriginCurrency,
            feeDetailsOriginValue = feeDetailsOriginValue,
            feeDetailsOriginValueDecimalPoint = feeDetailsOriginValueDecimalPoint,
            feeDetailsDescription = feeDetailsDescription,
            fee = fee,
            groupId = groupId,
            groupName = groupName
    )

    fun larItem(
            property: LARPropertyModel = larPropertyModel(),
            rates: LARRateModel = larRatesModel(),
            distance: Double? = Random.nextDouble(0.1, 100.0),
    ) = LARItem(
            property = property,
            rates = rates,
            distance = distance,
    )

    private fun larPropertyModel(
            propertyCode: String = RandomStringUtils.randomAlphabetic(5).uppercase(),
            propertyName: String = RandomStringUtils.randomAlphabetic(30),
            brandCode: String = RandomStringUtils.randomAlphabetic(2).uppercase(),
            hasUniqueLogo: Boolean = false,
            city: String? = RandomStringUtils.randomAlphabetic(20),
            imageUrl: String = "https://cache.marriott.com/marriottassets/marriott/AGSNW/agsnw-lobby-0458-hor-clsc.jpg",
            latitude: Double = Random.nextDouble(-90.0, 90.0),
            longitude: Double = Random.nextDouble(-180.0, 180.0),
            openDate: String? = "2027-12-19",
            bookable: Boolean = false,
            amenitiesFlag: Long? = 1789365761585,
            hasDestinationFee: Boolean = false,
            hasResortFee: Boolean = false,
            maxNumberInRooms: Int = 6,
            isMaxHotel: Boolean = false,
            phones: List<String>? = listOf("123-567-8901"),
            countryCode: String? = RandomStringUtils.randomAlphabetic(2).uppercase(),
            region: String? = RandomStringUtils.randomAlphabetic(2).uppercase(),
            hotelRating: HotelRatingModel = hotelRatingModel()
    ) = LARPropertyModel(
            propertyCode = propertyCode, propertyName = propertyName, brandCode = brandCode,
            hasUniqueLogo = hasUniqueLogo, city = city, imageUrl = imageUrl,
            latitude = latitude, longitude = longitude, openDate = openDate,
            bookable = bookable, amenitiesFlag = amenitiesFlag,
            hasDestinationFee = hasDestinationFee, hasResortFee = hasResortFee,
            maxNumberInRooms = maxNumberInRooms, isMaxHotel = isMaxHotel, phones = phones,
            countryCode = countryCode, region = region, hotelRating = hotelRating
    )

    private fun larRatesModel(
            allAvailableFullPriceRates: List<RatePrice>? = listOf(ratePrice(), ratePrice()),
            lowestRate: RatePrice? = ratePrice(),
            lowestRateFullPrice: RatePrice? = ratePrice(),
            points: Int? = Random.nextInt(10, 75) * 1000,
            lowestPointsRateCode: String? = "MW1",
            mandatoryFee: RatePrice? = ratePrice(),
            maxOccupancyMessage: String? = null,
            isRatesUnavailable: Boolean? = false,
            isSpecialRate: Boolean? = false,
            hasNoRates: Boolean = false,
    ) = LARRateModel(
            allAvailableFullPriceRates = allAvailableFullPriceRates, lowestRate = lowestRate,
            lowestRateFullPrice = lowestRateFullPrice, points = points,
            lowestPointsRateCode = lowestPointsRateCode, mandatoryFee = mandatoryFee,
            maxOccupancyMessage = maxOccupancyMessage, isRatesUnavailable = isRatesUnavailable,
            isSpecialRate = isSpecialRate, hasNoRates = hasNoRates
    )

    private fun hotelRatingModel(
            averageRating: Float? = Random.nextDouble(1.0, 5.0).toFloat(),
            reviewCount: Int? = Random.nextInt(0, 10000)
    ) = HotelRatingModel(
            averageRating = averageRating,
            reviewCount = reviewCount
    )

    fun recentBookingSearchModel(
            id: String,
            locationModel: LocationModel,
            startDate: Long? = null,
            endDate: Long? = null,
    ) = RecentBookingSearchModel(
            id = id,
            location = locationModel,
            startDate = startDate,
            endDate = endDate,
    )

    fun locationModel(
            locationPrimaryKey: String = SearchLocationChip.NEARBY.name,
            distance: Double = SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS,
            locationName: String = "",
            latitude: Double = 1.0,
            longitude: Double = 2.0,
            isCurrentLocation: Boolean = true,
            isAutoSuggestion: Boolean = false,
            propertyCode: String = ""
    ) = LocationModel(
            locationPrimaryKey = locationPrimaryKey,
            locationName = locationName,
            latitude = latitude,
            longitude = longitude,
            isCurrentLocation = isCurrentLocation,
            isAutoSuggestion = isAutoSuggestion,
            distance = distance,
            propertyCode = propertyCode
    )

    fun listOfLarItem(size: Int) = MutableList(size) { larItem() }

    fun exchangeRateModel(
            destinationCurrency: String = "",
            originCurrency: String = "",
            exchangeRate: Double = 1.0
    ) = ExchangeRateModel(
            destinationCurrency = destinationCurrency,
            originCurrency = originCurrency,
            exchangeRate = exchangeRate
    )

    fun roomProductModel(
        roomTypeId: String = "king",
        name: String = "King Suite",
        description: String = "King Suite with guest room",
        rates: List<RateProduct> = listOf(rateProduct(), rateProduct(), rateProduct()),
        attributes: List<RoomAttribute> = listOf(
            roomAttribute(),
            roomAttribute(),
            roomAttribute()
        ),
        isERSReservation: Boolean = false,
        isRepresentativeRoom: Boolean = true,
        numberAvailable: Int = 3,
        actualRoomsAvailable: Int = 4,
    ) = RoomProductModel(
        roomTypeId = roomTypeId,
        name = name,
        description = description,
        productRates = rates,
        attributes = attributes,
        isERSReservation = isERSReservation,
        isRepresentativeRoom = isRepresentativeRoom,
        numberAvailable = numberAvailable,
        actualRoomsAvailable = actualRoomsAvailable,
        inventoryTypeNames = emptyMap(),
        primaryAttributeMetadata = null,
        sourceOfRate = null,
        startDate = "",
        endDate = "",
    )

    fun roomAttribute(
            id: String = "",
            name: String = "name",
            category: String = "category",
            categoryId: String = "catId"
    ) = RoomAttribute(
            id = id,
            name = name,
            category = category,
            categoryId = categoryId
    )

    fun rateProduct(
            id: String = "rateId",
            rateName: String = "",
            rateDescription: String = "",
            rateSegments: List<RateSegment> = listOf(rateSegment()),
            isMembersOnly: Boolean = false,
            freeCancellationUntil: String? = null,
    ) = defaultData<RateProduct>().copy(
            id = id,
            rateName = rateName,
            rateDescription = rateDescription,
            rateSegments = rateSegments,
            isMembersOnly = isMembersOnly,
            freeCancellationUntil = freeCancellationUntil,
    )

    fun ratePrice(
            originCurrency: String = "USD",
            localCurrency: String = "CNY",
            originValue: Double = 100.0,
            localValue: Double = 16.0,
            code: String? = null,
            description: String? = null
    ) = RatePrice(
            originCurrency = originCurrency,
            localCurrency = localCurrency,
            originValue = originValue,
            localValue = localValue,
            code = code,
            description = description
    )

    fun ratePointsPrice(
            freeNights: Int? = 0,
            points: Int? = 0
    ) = RatePointsPrice(
            freeNights = freeNights,
            points = points
    )

    fun rateSegment(
            id: String = "",
            startDate: String = "",
            planTypeCode: String = "",
            planTypeDescription: String = "",
            rateProductAmount: RatePrice? = ratePrice(),
            ratePoint: RatePointsPrice? = ratePointsPrice(),
            isFreeNight: Boolean = false,
            isFNAApplied: Boolean = false,
            fnaTopOffPoints: Int? = null,
            marketCode: String? = null
    ) = RateSegment(
        id = id,
        startDate = startDate,
        planTypeCode = planTypeCode,
        planTypeDescription = planTypeDescription,
        rateProductAmount = rateProductAmount,
        ratePoint = ratePoint,
        isFreeNight = isFreeNight,
        isFNAApplied = isFNAApplied,
        fnaTopOffPoints = fnaTopOffPoints,
        marketCode = marketCode
    )

    fun offerModel(
            id: String = "",
            title: String = "",
            offerUrl: String = "",
            offerCategory: String? = null,
            offerType: String? = null,
            descriptionTeaser: String? = null,
            imageUrl: String? = null,
            imageCaptionText: String? = null,
            participatingProperties: List<String> = emptyList(),
            brandCode: String? = null,
            termsAndConditions: String? = null,
            additionalTerms: String? = null,
            needToKnow: List<String>? = null,
            description: String? = null,
            minimumStay: Int? = null,
            stayStartDate: Long = 0L,
            stayEndDate: Long = 0L,
            bookingStartDate: Long = 0L,
            bookingEndDate: Long = 0L,
            clusterCode: String = RandomStringUtils.randomAlphanumeric(3),
            applicablePropertiesCount: Int? = null
    ) = OfferModel(
            id = id,
            title = title,
            offerUrl = offerUrl,
            additionalTerms = additionalTerms,
            offerCategory = offerCategory,
            offerType = offerType,
            descriptionTeaser = descriptionTeaser,
            imageCaptionText = imageCaptionText,
            imageUrl = imageUrl,
            participatingProperties = participatingProperties,
            brandCode = brandCode,
            termsAndConditions = termsAndConditions,
            needToKnow = needToKnow,
            description = description,
            minimumStay = minimumStay,
            stayStartDate = stayStartDate,
            stayEndDate = stayEndDate,
            bookingStartDate = bookingStartDate,
            bookingEndDate = bookingEndDate,
            clusterCode = clusterCode,
            applicablePropertiesCount = applicablePropertiesCount
    )

    @Suppress("LongMethod")
    fun configModel(
            primaryKey: String = "",
            enhancedUrgentUpdate: EnhancedUrgentUpdateModel? = null,
            urgentUpdate: UrgentUpdateModel? = null,
            softUpdate: SoftUpdateModel? = null,
            lastShownSoftUpdateVersion: String? = null,
            notification: NotificationModel? = null,
            lastShownNotificationVersion: String? = null,
            noRewardsParticipationProperties: List<String> = emptyList(),
            welcomeGiftMessages: Map<String, String> = emptyMap(),
            welcomeGiftMessagesV2: WelcomeGiftMessages = WelcomeGiftMessages(emptyMap(), emptyMap()),
            brandForfeitingProperties: List<String> = emptyList(),
            luxuryBrandCodes: List<String> = emptyList(),
            numberOfDaysInRedemptionWindow: Int = 0,
            lateCheckoutDisabledProperties: List<LateCheckoutDisabledPropertyModel> = emptyList(),
            flexibleDatesCodes: List<String> = emptyList(),
            qrCodePoolSize: Int = 0,
            baseUrl: String = "",
            baseUrlZh: String = "",
            dynamicHostUrl: String? = null,
            memberCardDiningLinkUrl: String = "",
            ccpaLinkUrl: String = "",
            mNativeAppPhoneNumbers: Map<String, String>? = null,
            mobileNativeAppLinks: Map<String, String> = emptyMap(),
            mobilePasswordRulesHashMap: Map<String, Rules>? = null,
            noComplimentaryUpgradeProperties: List<String> = emptyList(),
            noEliteGiftUpgradeProperties: List<String> = emptyList(),
            summaryOfChargesUrl: String = "",
            onityExclusionListForMobileKey: List<String> = emptyList(),
            excludeExtraNonGuaranteedPreferenceList: List<String> = emptyList(),
            hotelShuttleTrackerProperties: List<String> = emptyList(),
            activeTripDetailsCardForceRefreshThreshold: Long = 0L,
            adultOnlyProperties: List<String> = emptyList(),
            californiaPrivacyActStmtUrl: String = "",
            configLastModified: String = "",
            contentLastModified: String = "",
            dttLastModified: String = "",
            creditCardsUrl: String = "",
            currentTripsTabForceRefreshThreshold: Long = 3L,
            lookUpsExpiry: Long = 60L,
            propertyDetailsExpiry: Long = 60L,
            hiddenUIBrandIdentifiers: List<String> = emptyList(),
            lateCheckoutDisabledPropertiesLastModified: String? = null,
            lateCheckoutDisabledPropertiesUrl: String? = null,
            maxPropertiesAllowedPerWishlist: Int = 35,
            maxWishlistAllowed: Int = 10,
            nightDetailsBearWithUsMessagingDate: String = "message", //mm-dd-yyyy
            nightsDetailBearWithUsMessagingSubTitle: String = "subtitle",
            nightsDetailBearWithUsMessagingTitle: String = "title",
            noComplimentaryUpgradeBrands: List<String> = emptyList(),
            noWelcomeGiftBrands: List<String> = emptyList(),
            eliteNightCreditsLimitedBrands: List<EarnSummaryEncLimitedBrand> = emptyList(),
            rewardsAccountRequiredLevelRevenue: List<String> = emptyList(),
            stayDetailsForceRefreshThreshold: Long = 3L,
            defaultProfileRefreshNudgeAskDays: Int = 45,
            customBrands: List<String> = emptyList(),
            maxSelectableRatesForSearch: Int = 3,
            earnRedeemConfigModel: EarnRedeemConfigModel = EarnRedeemConfigModel(emptyList(), emptyList())
    ) = ConfigModel(
            primaryKey = primaryKey,
            enhancedUrgentUpdate = enhancedUrgentUpdate,
            urgentUpdate = urgentUpdate,
            softUpdate = softUpdate,
            lastShownSoftUpdateVersion = lastShownSoftUpdateVersion,
            notification = notification,
            lastShownNotificationVersion = lastShownNotificationVersion,
            noRewardsParticipationProperties = noRewardsParticipationProperties,
            welcomeGiftMessages = welcomeGiftMessages,
            welcomeGiftMessagesV2 = welcomeGiftMessagesV2,
            brandForfeitingProperties = brandForfeitingProperties,
            luxuryBrandCodes = luxuryBrandCodes,
            numberOfDaysInRedemptionWindow = numberOfDaysInRedemptionWindow,
            lateCheckoutDisabledProperties = lateCheckoutDisabledProperties,
            flexibleDatesCodes = flexibleDatesCodes,
            qrCodePoolSize = qrCodePoolSize,
            baseUrl = baseUrl,
            baseUrlZh = baseUrlZh,
            dynamicHostUrl = dynamicHostUrl,
            memberCardDiningLinkUrl = memberCardDiningLinkUrl,
            ccpaLinkUrl = ccpaLinkUrl,
            mNativeAppPhoneNumbers = mNativeAppPhoneNumbers,
            mobileNativeAppLinks = mobileNativeAppLinks,
            mobilePasswordRulesHashMap = mobilePasswordRulesHashMap,
            noComplimentaryUpgradeProperties = noComplimentaryUpgradeProperties,
            noEliteGiftUpgradeProperties = noEliteGiftUpgradeProperties,
            summaryOfChargesUrl = summaryOfChargesUrl,
            onityExclusionListForMobileKey = onityExclusionListForMobileKey,
            excludedPreferences = excludeExtraNonGuaranteedPreferenceList,
            hotelShuttleTrackerProperties = hotelShuttleTrackerProperties,
            activeTripDetailsCardForceRefreshThreshold = activeTripDetailsCardForceRefreshThreshold,
            adultOnlyProperties = adultOnlyProperties,
            californiaPrivacyActStmtUrl = californiaPrivacyActStmtUrl,
            configLastModified = configLastModified,
            contentLastModified = contentLastModified,
            dttLastModified = dttLastModified,
            creditCardsUrl = creditCardsUrl,
            currentTripsTabForceRefreshThreshold = currentTripsTabForceRefreshThreshold,
            lookUpsExpiry = lookUpsExpiry,
            propertyDetailsExpiry = propertyDetailsExpiry,
            hiddenUIBrandIdentifiers = hiddenUIBrandIdentifiers,
            lateCheckoutDisabledPropertiesLastModified = lateCheckoutDisabledPropertiesLastModified,
            lateCheckoutDisabledPropertiesUrl = lateCheckoutDisabledPropertiesUrl,
            maxPropertiesAllowedPerWishlist = maxPropertiesAllowedPerWishlist,
            maxWishlistAllowed = maxWishlistAllowed,
            nightDetailsBearWithUsMessagingDate_mm_dd_yyyy = nightDetailsBearWithUsMessagingDate,
            nightsDetailBearWithUsMessagingSubTitle = nightsDetailBearWithUsMessagingSubTitle,
            nightsDetailBearWithUsMessagingTitle = nightsDetailBearWithUsMessagingTitle,
            noComplimentaryUpgradeBrands = noComplimentaryUpgradeBrands,
            noWelcomeGiftBrands = noWelcomeGiftBrands,
            eliteNightCreditsLimitedBrands = eliteNightCreditsLimitedBrands,
            rewardsAccountRequiredLevelRevenue = rewardsAccountRequiredLevelRevenue,
            stayDetailsForceRefreshThreshold = stayDetailsForceRefreshThreshold,
            anaheimDisclaimerProperties = emptyList(),
            ignorePreloadDBPropertiesLAR = emptyList(),
            dttProperties = emptyList(),
            allPropertiesUseDTT = false,
            mostLovedProperties = emptyList(),
            privacyCenterUrlVersion = "1.0",
            defaultProfileRefreshNudgeAskDays = defaultProfileRefreshNudgeAskDays,
            customBrands = customBrands,
            earningSummaryBrandShops = emptyList(),
            allInclusiveProperties = emptyList(),
            maxSelectableRatesForSearch = maxSelectableRatesForSearch,
            earnRedeemConfigModel = earnRedeemConfigModel,
            fnaTopOffPoints = ""
    )

    fun featureFlagModel(
            flagName: String = "",
            flagBoolean: Boolean? = null,
            flagValue: String?,
            localValue: String? = null,
            remoteSource: FlagRemoteSource = FlagRemoteSource.Artifactory,
            remoteRawValue: String? = null
    ) = FeatureFlagModel(
            flagName = flagName,
            flagBoolean = flagBoolean,
            flagValue = flagValue,
            localValue = localValue,
            remoteSource = remoteSource,
            remoteRawValue = remoteRawValue,
    )

    fun cartModel(
            id: String = "",
            lineItemIds: List<String> = listOf(""),
            lineItemGroupId: String = "",
            fees: List<RatePrice> = emptyList(),
            totalTaxesAndFees: RatePrice? = null,
            totalPointsCostWithCertsRate: RatePointsPrice? = null,
            grandTotalPointsRate: RatePointsPrice? = null,
            grandTotalRate: RatePrice? = null,
            subTotalRate: RatePrice? = null,
            defaultCharge: RatePrice? = null,
            defaultServiceCharge: RatePrice? = null,
            additionalFees: List<String> = emptyList(),
            eligibleFNAs: List<FreeNightAwardModel> = emptyList(),
            nightlyRates: List<NightlyRateModel> = emptyList(),
            roomAddons: Map<String, List<RoomAddOn>> = emptyMap(),
            nonRoomProducts: Map<String, List<NonRoomProduct>> = emptyMap(),
            paymentInfo: PaymentInfoModel? = null
    ) = CartModel(
            id = id,
            lineItemIds = lineItemIds,
            lineItemGroupId = lineItemGroupId,
            fees = fees,
            totalTaxesAndFees = totalTaxesAndFees,
            totalPointsCostWithCertsRate = totalPointsCostWithCertsRate,
            grandTotalPointsRate = grandTotalPointsRate,
            grandTotalRate = grandTotalRate,
            subTotalRate = subTotalRate,
            defaultCharge = defaultCharge,
            defaultServiceCharge = defaultServiceCharge,
            additionalContent = additionalFees,
            eligibleFNAs = eligibleFNAs,
            roomAddons = roomAddons,
            nonRoomProducts = nonRoomProducts,
            nightlyRates = nightlyRates,
            paymentInfo = paymentInfo
    )

    fun freeNightAwardModel(
            matchType: CertificateMatchType? = CertificateMatchType.EXACT,
            certificateKey: Int = 123,
            certificateNumber: Int = 456,
            benefitKey: Int = 789,
            issueDate: Long = Date().time,
            expirationDate: Long = Date().time,
            isCancellable: Boolean = true,
            awardTypeCode: String = "43J",
            awardTypeDescription: String = "Premier Free Night Award - 25K",
            typeCode: String? = null,
            typeDescription: String? = null,
            points: Int = 25000,
            numberOfNights: Int = 1,
    ) = FreeNightAwardModel(
            matchType = matchType,
            certificateKey = certificateKey,
            certificateNumber = certificateNumber,
            benefitKey = benefitKey,
            _issueDate = issueDate,
            _expirationDate = expirationDate,
            isCancellable = isCancellable,
            awardTypeCode = awardTypeCode,
            awardTypeDescription = awardTypeDescription,
            typeCode = typeCode,
            typeDescription = typeDescription,
            points = points,
            numberOfNights = numberOfNights
    )

    fun temporaryGuestInfo(
            emailAddress: String = "john.smith@xyz.com",
            firstName: String = "John",
            lastName: String = "Smith",
            phoneNumber: String = "0123456789",
            phoneNumberDialCode: String = "+1",
            phoneNumberCountryCode: String = "US",
            countryCode: String = "US",
            country: String = "USA",
            addressLine1: String = "Line1",
            addressLine2: String? = "Line2",
            city: String = "Atlanta",
            stateProvince: String = "GA",
            postalCode: String? = "56043",
            alternateEmailAddress: String? = "john@xyz.co.in",
            addressTypeCode: String? = "H"
    ) = TemporaryGuestInfo(
            emailAddress = emailAddress,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            phoneNumberDialCode = phoneNumberDialCode,
            phoneNumberCountryCode = phoneNumberCountryCode,
            countryCode = countryCode,
            country = country,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            city = city,
            stateProvince = stateProvince,
            postalCode = postalCode,
            alternateEmailAddress = alternateEmailAddress,
            addressTypeCode = addressTypeCode,
    )

    fun productTermRules(
            ruleId: String = "",
            ruleTitle: String = "",
            ruleDescriptions: List<String> = emptyList(),
            nonRefundable: Boolean = true,
            mustAccept: Boolean = true,
    ) = ProductTermRules(
            ruleId = ruleId,
            ruleTitle = ruleTitle,
            ruleDescriptions = ruleDescriptions,
            nonRefundable = nonRefundable,
            mustAccept = mustAccept
    )

    fun tripsModel(
            status: TripStatus = TripStatus.ACTIVE,
            trips: List<Trip> = listOf(tripModel())
    ) = TripsModel(
            status = status,
            trips = trips
    )

    fun tripModel(
            itemId: String = "",
            confirmationNumber: String = "",
            propertyCode: String = "",
            startDate: String = "",
            endDate: String = "",
            cancellationNumber: String? = null
    ) = Trip(
            itemId = itemId,
            confirmationNumber = confirmationNumber,
            propertyCode = propertyCode,
            startDate = startDate,
            endDate = endDate,
            cancellationNumber = cancellationNumber
    )

    fun reservationConfirmationModel(
            roomReservationMetadata: List<RoomReservationMetadata>,
            orderId: String? = "",
            orderRevisionNumber: Int? = 1,
            oldStartDate: Long? = null,
            oldEndDate: Long? = null,
            oldNumberOfRooms: Int = 1,
            oldNumberOfGuests: Int = 1,
            oldRoomDescription: String? = null,
            oldRateDescription: String? = null,
            oldTotalPoints: RatePointsPrice? = null,
            oldTotalPrice: RatePrice? = null
    ) = ReservationConfirmationModel(
            _roomReservationMetadata = roomReservationMetadata,
            orderId = orderId,
            orderRevisionNumber = orderRevisionNumber,
            oldStartDate = oldStartDate,
            oldEndDate = oldEndDate,
            oldNumberOfRooms = oldNumberOfRooms,
            oldNumberOfGuests = oldNumberOfGuests,
            oldRoomDescription = oldRoomDescription,
            oldRateDescription = oldRateDescription,
            oldTotalPoints = oldTotalPoints,
            oldTotalPrice = oldTotalPrice
    )

    @Suppress("LongMethod")
    fun tripDetailsMock(
            confirmationNumber: String = "",
            customerId: String = "",
            status: Status = Status.CHECK_IN_ELIGIBLE,
            stayStatus: StayStatus = StayStatus.NONE,
            lengthOfStay: Int = 0,
            numberOfRooms: Int = 0,
            productId: String = "",
            roomDetails: TripsRoomDetailsModel = tripsRoomDetailsModel(),
            productDetails: List<TripsProductDetailsModel> = tripsRateDetailsModel(),
            primaryGuestInfo: TripsPrimaryGuestInfo = tripsPrimaryGuestInfoModel(),
            cancellationNumber: String = "",
            creatorId: String = "",
            creatorChannelId: String = "",
            isRedemption: Boolean = false,
            isCancellable: Boolean = false,
            isModifiable: Boolean = false,
            isVistana: Boolean = false,
            isFliggyReservation: Boolean = false,
            isMobileDiningEnabled: Boolean = false,
            isLateCheckoutConfirmed: Boolean = false,
            hasUserSetCheckOutTime: Boolean = false,
            estimatedTimeOfArrival: String = "",
            estimatedTimeOfDeparture: String = "",
            accertifyTransactionId: String? = null,
            paymentMethods: List<TripsPaymentMethodModel> = emptyList(),
            serviceRequests: List<ServiceRequestModel> = tripsServiceRequestsModels(),
            guestServices: List<GuestServiceModel> = tripsGuestServiceModels(),
            parkingOptions: List<TripsParkingModel> = tripsParkingOptionModels(),
            isCurrencyChangeAllowed: Boolean? = null,
            currencyCode: String = "",
            altCurrencyCode: String = "",
            isOTA: Boolean = false,
            isTripMPGLinked: Boolean = false,
            mobileKeySupported: Boolean = false,
            mobileKeyRegistrationStatus: DeviceRegistrationStatus = NOT_REGISTERED,
            isInStayMobileKeyEligible: Boolean = false,
            fees: List<RatePrice> = emptyList(),
            pointsGrandTotal: RatePointsPrice? = null,
            grandTotal: RatePrice? = null,
            totalTaxes: RatePrice? = null,
            isNewServiceRequestAvailable: Boolean = false,
            nonRoomAccessInformation: List<String> = emptyList(),
            isKeyShareEligible: Boolean = false,
            maxKeyShareLimit: Int = 0,
            sharedKeyTokenExpirationPeriod: String = "",
            sharedKeys: List<SharedKeyInfoModel> = emptyList(),
            miniHotelCode: String? = null,
            reservationType: ReservationType? = null
    ) = TripDetailsModel(
            confirmationNumber = confirmationNumber,
            customerId = customerId,
            status = status,
            stayStatus = stayStatus,
            lengthOfStay = lengthOfStay,
            numberOfRooms = numberOfRooms,
            roomDetails = roomDetails,
            productDetails = productDetails,
            primaryGuestInfo = primaryGuestInfo,
            productId = productId,
            cancellationNumber = cancellationNumber,
            creatorId = creatorId,
            creatorChannelId = creatorChannelId,
            isRedemption = isRedemption,
            isCancellable = isCancellable,
            isModifiable = isModifiable,
            isVistana = isVistana,
            isFliggyReservation = isFliggyReservation,
            isMobileDiningEnabled = isMobileDiningEnabled,
            isLateCheckoutConfirmed = isLateCheckoutConfirmed,
            hasUserSetCheckOutTime = hasUserSetCheckOutTime,
            estimatedTimeOfArrival = estimatedTimeOfArrival,
            estimatedTimeOfDeparture = estimatedTimeOfDeparture,
            accertifyTransactionId = accertifyTransactionId,
            paymentMethods = paymentMethods,
            serviceRequests = serviceRequests,
            guestServices = guestServices,
            parkingOptions = parkingOptions,
            currency = tripsCurrency(
                    isCurrencyChangeAllowed = isCurrencyChangeAllowed,
                    currencyCode = currencyCode,
                    altCurrencyCode = altCurrencyCode
            ),
            isOTA = isOTA,
            isTripMPGLinked = isTripMPGLinked,
            mobileKeySupported = mobileKeySupported,
            mobileKeyRegistrationStatus = mobileKeyRegistrationStatus,
            isInStayMobileKeyEligible = isInStayMobileKeyEligible,
            fees = fees,
            pointsGrandTotal = pointsGrandTotal,
            grandTotal = grandTotal,
            totalTaxes = totalTaxes,
            isNewServiceRequestAvailable = isNewServiceRequestAvailable,
            nonRoomAccessInformation = nonRoomAccessInformation,
            isKeyShareEligible = isKeyShareEligible,
            maxKeyShareLimit = maxKeyShareLimit,
            sharedKeyTokenExpirationPeriod = sharedKeyTokenExpirationPeriod,
            sharedKeys = sharedKeys,
            agentId = "",
            housekeeping = tripsHousekeepingDetails(),
            isPropertyMigrated = null,
            requestedBy = null,
            nonRoomProductsSelected = emptyList(),
            nonRoomProductsAvailable = emptyList(),
            miniHotelCode = miniHotelCode,
            reservationType = reservationType
    )

    fun tripsHousekeepingDetails(
            serviceLevelCode: String = "",
            serviceSource: String = "",
            optionSelected: HousekeepingSelection = HousekeepingSelection.NONE,
            frequencyCode: String = "",
            isModifiable: Boolean = false,
            housekeepingType: HousekeepingType = HousekeepingType.PLAN_A_DAILY,
            isHousekeepingOffered: Boolean = false
    ) = TripsHousekeepingDetails(
            serviceLevelCode = serviceLevelCode,
            serviceSource = serviceSource,
            optionSelected = optionSelected,
            frequencyCode = frequencyCode,
            isModifiable = isModifiable,
            propertyPlan = housekeepingType,
            isHousekeepingOffered = isHousekeepingOffered
    )

    fun tripsCurrency(
            isCurrencyChangeAllowed: Boolean? = null,
            currencyCode: String = "",
            altCurrencyCode: String? = null
    ) = TripsCurrencyModel(
            isCurrencyChangeAllowed = isCurrencyChangeAllowed,
            currencyCode = currencyCode,
            altCurrencyCode = altCurrencyCode
    )

    fun tripsPrimaryGuestInfoModel(
            emailAddress: String = "",
            firstName: String = "",
            lastName: String = "",
            phoneNumber: String = "",
            numberInParty: Int = 0,
            countryCode: String = "",
            country: String = "",
            addressLine1: String = "",
            addressLine2: String = "",
            city: String = "",
            stateProvince: String = "",
            postalCode: String = "",
            addressTypeCode: String = "",
            childAges: List<Int> = emptyList()
    ) = TripsPrimaryGuestInfo(
            emailAddress = emailAddress,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            numberInParty = numberInParty,
            countryCode = countryCode,
            country = country,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            city = city,
            stateProvince = stateProvince,
            postalCode = postalCode,
            addressTypeCode = addressTypeCode,
            childAges = childAges
    )

    fun tripsRateDetailsModel(
            rateName: String = "",
            rateDescription: String = "",
            productTerms: ProductTermsModel = defaultData<ProductTermsModel>().copy(
                    productId = "productId"
            ),
            rateSegment: RateSegment = rateSegment()
    ) = listOf(
            TripsProductDetailsModel(
                    rateName = rateName,
                    rateDescription = rateDescription,
                    productTerms = productTerms,
                    rateSegment = rateSegment
            )
    )

    private fun tripsRoomDetailsModel(
            roomName: String = "",
            roomDescription: String = "",
            roomNumber: String = "",
            roomDirections: String = "",
            roomType: String = "",
            lockVendor: MobileKeyVendor? = null,
            keyTimeIssued: String? = null,
            roomAddOn: List<RoomAddOn> = listOf(roomAddOn()),
            mobileKeyStatus: MobileKeyStatus? = null,
            isRoomNumberHidden: Boolean = true,
    ) = TripsRoomDetailsModel(
            roomName = roomName,
            roomDescription = roomDescription,
            roomNumber = roomNumber,
            roomDirections = roomDirections,
            roomType = roomType,
            roomAddOns = roomAddOn,
            lockVendor = lockVendor,
            keyTimeIssued = keyTimeIssued,
            mobileKeyStatus = mobileKeyStatus,
            isRoomNumberHidden = isRoomNumberHidden
    )

    private fun tripsParkingOptionModels(): List<TripsParkingModel> = listOf(
            TripsParkingModel(
                    code = "556",
                    location = "Self Parking",
                    description = "Register with doorman. Park in the garage on any level except reserved. Take elevator to 11th floor.",
                    price = "$33.00",
                    selected = false
            ),
            TripsParkingModel(
                    code = "557",
                    location = "Valet Parking",
                    description = "Valet will park your car for you and provide you with a ticket",
                    price = "$46.00",
                    selected = false
            )
    )

    private fun tripsGuestServiceModels(): List<GuestServiceModel> = listOf(
            GuestServiceModel(
                    id = "2.BAT",
                    description = "Bath Towel",
                    guestVisible = true,
                    categoryCode = "1.TOW",
                    categoryDescription = "Towels",
                    dueDateAllowed = false,
                    commentRequired = false,
                    minCount = 1,
                    maxCount = 3
            ),
            GuestServiceModel(
                    id = "1.LUA",
                    description = "Luggage",
                    guestVisible = true,
                    categoryCode = "1.LUA",
                    categoryDescription = "Luggage",
                    dueDateAllowed = false,
                    commentRequired = false,
                    minCount = 1,
                    maxCount = 3
            )
    )

    private fun tripsServiceRequestsModels(): List<ServiceRequestModel> = listOf(
            ServiceRequestModel(
                    id = "447187",
                    status = ServiceRequestStatus.OPEN,
                    statusDescription = "Open",
                    issueDate = "2022-03-11T10:03:04Z",
                    dueDate = "",
                    quantity = 0,
                    serviceId = "1.HOU",
                    serviceDescription = "Extra Housekeeping",
                    categoryCode = "1.HOU",
                    categoryDescription = "Extra Housekeeping"
            ),
            ServiceRequestModel(
                    id = "447188",
                    status = ServiceRequestStatus.OPEN,
                    statusDescription = "Open",
                    issueDate = "2022-03-12T10:03:04Z",
                    dueDate = "2022-03-13T10:03:04Z",
                    quantity = 0,
                    serviceId = "2.WAU",
                    serviceDescription = "Set Time",
                    categoryCode = "1.WUC",
                    categoryDescription = "Wake-Up Call"
            ),
            ServiceRequestModel(
                    id = "447189",
                    status = ServiceRequestStatus.CLOSED,
                    statusDescription = "Closed",
                    issueDate = "2022-03-10T10:03:04Z",
                    dueDate = "",
                    quantity = 2,
                    serviceId = "2.BTA",
                    serviceDescription = "Bath Robe",
                    categoryCode = "1.ROA",
                    categoryDescription = "Bath Amenities"
            )
    )

    fun folioModel(): List<FolioModel> = listOf(
            FolioModel(
                    id = "1",
                    rewardsNumber = "1234567",
                    startDate = "",
                    endDate = "",
                    tripsItemBasicInformation = listOf(),
                    accommodations = listOf(),
                    splits = listOf()
            )
    )

    fun snaStatus(
            tripId: String = "1234567",
            status: NUATripStatus = NUATripStatus.ELIGIBLE,
            upgradeOptions: List<UpgradeOption> = emptyList(),
            hideSNAStatus: Boolean = false
    ) =
            NUATripStatusModel(tripId, status, upgradeOptions, hideSNAStatus)

    fun communicationOptionsModel(
            methodCode: String = "",
            methodDescription: String = "",
            typeCode: String = "",
            typeDescription: String = "",
            subscribed: Boolean = false
    ) = CommunicationOptionsModel(
            methodCode = methodCode,
            methodDescription = methodDescription,
            typeCode = typeCode,
            typeDescription = typeDescription,
            subscribed = subscribed
    )

    fun programPartnerModel() = MyProgramPartners(
            altCustomerId = "altCustomerId",
            relationships = listOf(
                    Relationship(
                            relationshipId = "1",
                            relationshipTypeCode = "HO",
                            relatedEntityId = "Test"
                    ),
                    Relationship(
                            relationshipId = "2",
                            relationshipTypeCode = "RO",
                            relatedEntityId = "Test1"
                    )
            ),
            cobrandPartners = listOf(
                    CoBrandPartner(
                            code = "AB",
                            description = "TestDesc",
                            label = "TestLabel"
                    ),
                    CoBrandPartner(
                            code = "CD",
                            description = "TestDesc1",
                            label = "TestLabel1"
                    )
            )
    )
}
