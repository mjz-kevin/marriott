package com.marriott.mrt.v10.core.persistence

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.network.services.rate_types.response.DefaultRateTypesResponse
import com.marriott.mrt.v10.core.networking.bright_cove.BCVideoModel
import com.marriott.mrt.v10.core.persistence.models.ModelUpdateTime
import com.marriott.mrt.v10.core.persistence.models.ModelVersion
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.config.CitySuggestionMapping
import com.marriott.mrt.v10.core.persistence.models.config.EarnRedeemConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.config.EarningSummaryBrandShops
import com.marriott.mrt.v10.core.persistence.models.config.EnhancedUrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.GiftCardTtlConfig
import com.marriott.mrt.v10.core.persistence.models.config.LateCheckoutDisabledPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.NotificationModel
import com.marriott.mrt.v10.core.persistence.models.config.SoftUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.UrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.WelcomeGiftMessages
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateUsdModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.DistanceFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.PointsFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.PriceFilterModel
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventLink
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationMiniHotelInfo
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRate
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRateAmount
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassModel
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassUrlAndLogoAsset
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.offer.OfferInfoModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductReward
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationSuggestionModel
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.PendingInvite
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.AvailableOrExpired
import com.marriott.mrt.v10.core.persistence.models.user.CoBrandPartner
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.EliteTenure
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.FreeNightsCertificates
import com.marriott.mrt.v10.core.persistence.models.user.MonthlyBalance
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.QualifiedRateDetail
import com.marriott.mrt.v10.core.persistence.models.user.Relationship
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationTypes
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserGenderModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationShipModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.QuickLoginItem
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyAcceptedPaymentMethodsModel
import com.marriott.mrt.v10.model.property.PropertyAirport
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyCreditCardsModel
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyFitness
import com.marriott.mrt.v10.model.property.PropertyHousekeeping
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.model.property.PropertyMessage
import com.marriott.mrt.v10.model.property.PropertySpa
import com.marriott.mrt.v10.model.property.PropertySwimming
import com.marriott.mrt.v10.model.property.PropertyTransportation
import java.lang.reflect.Type
import java.util.Date
import java.util.TimeZone

/**
 * Common [TypeConverter] for Room database.
 *
 * Used for converting custom objects, especially lists of custom objects, to something that can be stored in Room DB.
 *
 * When and [@Entity] (subclass of [BaseModel]) contains a property of a custom class type, it can
 * be saved to Room using [@Embedded]. In this case Room just stores all the properties of the embedded
 * object as columns in the table of the [@Entity].
 *
 * For lists, or for cases where this is not wanted, we need to use [TypeConverter]s. They converter
 * the custom type or list of objects to something that Room can store. In our case, we've chosen to
 * convert these types to JSON string, in most cases, which is easy to store in Room. Some values
 * are persisted as Longs or Ints.
 *
 * See [Referencing complex data using Room](https://developer.android.com/training/data-storage/room/referencing-data)
 */
object Converters {
    @TypeConverter
    fun restoreStringList(listOfString: String?): List<String> {
        return if (listOfString.isNullOrEmpty() || listOfString == "null") {
            emptyList()
        } else {
            Gson().fromJson(listOfString, object : TypeToken<List<String?>?>() {}.type)
        }
    }

    @TypeConverter
    fun saveStringList(listOfString: List<String?>?): String {
        return Gson().toJson(listOfString)
    }

    @TypeConverter
    fun restoreIntList(listOfInt: String): List<Int>? {
        return Gson().fromJson(
                listOfInt,
                object : TypeToken<List<Int>?>() {}.type
        )
    }

    @TypeConverter
    fun saveIntList(listOfInt: List<Int>?): String {
        return Gson().toJson(listOfInt)
    }

    @TypeConverter
    fun saveMapOfStrings(map: Map<String, String>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfStrings(value: String): Map<String, String>? = fromJson(value, type())

    @TypeConverter
    fun saveMapOfStringList(map: Map<String, List<String>>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfStringList(value: String): Map<String, List<String>>? = fromJson(value, type())

    @TypeConverter
    fun saveCitySuggestionMappings(map: Map<String, CitySuggestionMapping>?): String = toJson(map)

    @TypeConverter
    fun restoreCitySuggestionMappings(value: String): Map<String, CitySuggestionMapping>? =
            fromJson(value, type())

    @TypeConverter
    fun saveMapOfBooleans(map: Map<String, Boolean>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfBooleans(value: String): Map<String, Boolean>? = fromJson(value, type())

    @TypeConverter
    fun saveMapOfRules(map: Map<String, Rules>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfRules(value: String): Map<String, Rules>? = fromJson(value, type())

    @TypeConverter
    fun saveMapOfAny(map: Map<String?, Any?>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfAny(value: String): Map<String?, Any?>? = fromJson(value, type())

    @TypeConverter
    fun saveStringPair(pair: Pair<String, String>): String = toJson(pair)

    @TypeConverter
    fun restoreStringPair(value: String) = fromJson(value, type<Pair<String, String>>())

    @TypeConverter
    fun saveListOfStringPairs(pair: List<Pair<String, String>>): String = toJson(pair)

    @TypeConverter
    fun restoreListOfStringPairs(value: String) =
            fromJson(value, type<List<Pair<String, String>>>())

    @TypeConverter
    fun saveUserAddressModelList(list: List<UserAddressModel>) = toJson(list)

    @TypeConverter
    fun restoreUserAddressModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserAddressModel>>())

    @TypeConverter
    fun saveUserPhoneModelList(list: List<UserPhoneModel>) = toJson(list)

    @TypeConverter
    fun restoreUserPhoneModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserPhoneModel>>())

    @TypeConverter
    fun saveUserEmailModelList(list: List<UserEmailModel>) = toJson(list)

    @TypeConverter
    fun restoreUserEmailModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserEmailModel>>())

    @TypeConverter
    fun saveUserPreferenceModelList(list: List<UserPreferenceModel>) = toJson(list)

    @TypeConverter
    fun restoreUserPreferenceModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserPreferenceModel>>())

    @TypeConverter
    fun saveCommunicationOptionsModelList(list: List<CommunicationOptionsModel>) = toJson(list)

    @TypeConverter
    fun restoreCommunicationOptionsModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<CommunicationOptionsModel>>())

    @TypeConverter
    fun saveFeaturesByGroupModel(model: FeaturesByGroupModel?) = toJson(model)

    @TypeConverter
    fun restoreFeaturesByGroupModel(values: String) =
            fromJson(values, type<FeaturesByGroupModel?>())

    @TypeConverter
    fun saveDefaultRateModelList(list: List<DefaultRateTypesResponse.DefaultRateModel>) =
            toJson(list)

    @TypeConverter
    fun restoreDefaultRateModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<DefaultRateTypesResponse.DefaultRateModel>>())

    @TypeConverter
    fun saveRateSegmentList(list: List<RateSegment>) =
            toJson(list)

    @TypeConverter
    fun restoreRateSegmentList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RateSegment>>())

    @TypeConverter
    fun saveLocationSuggestionModelList(list: List<LocationSuggestionModel>) =
            toJson(list)

    @TypeConverter
    fun restoreLocationSuggestionModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<LocationSuggestionModel>>())

    @TypeConverter
    fun saveRecentBookingSearchModelList(list: List<RecentBookingSearchModel>) =
            toJson(list)

    @TypeConverter
    fun restoreRecentBookingSearchModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RecentBookingSearchModel>>())

    @TypeConverter
    fun saveContentModel(list: MutableList<DEMContent>) = toJson(list)

    @TypeConverter
    fun restoreContentModel(listOfValues: String) =
            fromJsonList(listOfValues, type<MutableList<DEMContent>>()) as MutableList

    @TypeConverter
    fun saveExchangeRateItem(list: List<ExchangeRateUsdModel>) = toJson(list)

    @TypeConverter
    fun restoreExchangeRateItem(listOfValues: String) =
            fromJsonList(listOfValues, type<List<ExchangeRateUsdModel>>())

    @TypeConverter
    fun saveHousekeepingDetailsModel(housekeepingDetails: TripsHousekeepingDetails?) =
            toJson(housekeepingDetails)

    @TypeConverter
    fun restoreHousekeepingDetailsModel(housekeepingDetails: String) =
            fromJson(housekeepingDetails, type<TripsHousekeepingDetails?>())

    @TypeConverter
    fun saveEnhancedUrgentUpdateModel(enhancedUrgentUpdateModel: EnhancedUrgentUpdateModel?) =
            toJson(enhancedUrgentUpdateModel)

    @TypeConverter
    fun restoreEnhancedUrgentUpdateModel(enhancedUrgentUpdateValue: String) =
            fromJson(enhancedUrgentUpdateValue, type<EnhancedUrgentUpdateModel?>())

    @TypeConverter
    fun saveUrgentUpdateModel(urgentUpdateModel: UrgentUpdateModel?) = toJson(urgentUpdateModel)

    @TypeConverter
    fun restoreUrgentUpdateModel(urgentUpdateValue: String) =
            fromJson(urgentUpdateValue, type<UrgentUpdateModel?>())

    @TypeConverter
    fun saveSoftUpdateModel(softUpdateModel: SoftUpdateModel?) = toJson(softUpdateModel)

    @TypeConverter
    fun restoreSoftUpdateModel(softUpdateValue: String) =
            fromJson(softUpdateValue, type<SoftUpdateModel?>())

    @TypeConverter
    fun saveNotificationModel(notificationModel: NotificationModel?) = toJson(notificationModel)

    @TypeConverter
    fun restoreNotificationModel(notificationValue: String) =
            fromJson(notificationValue, type<NotificationModel?>())

    @TypeConverter
    fun saveLateCheckoutDisabledPropertyList(list: List<LateCheckoutDisabledPropertyModel>?) =
            toJson(list)

    @TypeConverter
    fun restoreLateCheckoutDisabledPropertyList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<LateCheckoutDisabledPropertyModel>>())

    @TypeConverter
    fun saveKillFlagRulesList(map: Map<String, List<Map<String, Any?>>>) = toJson(map)

    @TypeConverter
    fun restoreKillFlagRulesList(value: String) = fromJson(
            value,
            type<Map<String, List<Map<String, Any?>>>>()
    )

    @TypeConverter
    fun saveDataItemList(list: List<DataItem>) = toJson(list)

    @TypeConverter
    fun restoreDataItemList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<DataItem>>())

    @TypeConverter
    fun saveRoomUpgradeModelList(list: List<RoomUpgradeModel>) = toJson(list)

    @TypeConverter
    fun restoreRoomUpgradeModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RoomUpgradeModel>>())

    @TypeConverter
    fun saveMonthlyBalanceList(list: List<MonthlyBalance>) =
        toJson(
            value = list,
            typeAdapters = arrayOf(Date::class.java to DateConverter),
        )

    @TypeConverter
    fun restoreMonthlyBalanceList(listOfValues: String) =
        fromJsonList(
            listOfValues = listOfValues,
            type = type<List<MonthlyBalance>>(),
            typeAdapters = arrayOf(Date::class.java to DateConverter),
        )

    @TypeConverter
    fun saveAccountActivityDetailsList(list: List<AccountActivityDetails>) =
        toJson(
            value = list,
            typeAdapters = arrayOf(Date::class.java to DateConverter),
        )

    @TypeConverter
    fun restoreAccountActivityDetailsList(listOfValues: String) =
        fromJsonList(
            listOfValues = listOfValues,
            type = type<List<AccountActivityDetails>>(),
            typeAdapters = arrayOf(Date::class.java to DateConverter),
        )

    @TypeConverter
    fun saveLocationModel(location: LocationModel?) = toJson(location)

    @TypeConverter
    fun restoreLocationModel(value: String) = fromJson(value, type<LocationModel?>())

    @TypeConverter
    fun restorePriceFilterModel(value: String) = fromJson(value, type<PriceFilterModel?>())

    @TypeConverter
    fun saveUserPriceFilterModel(model: PriceFilterModel?) = toJson(model)

    @TypeConverter
    fun restorePointsFilterModel(value: String) = fromJson(value, type<PointsFilterModel?>())

    @TypeConverter
    fun saveUserPointsFilterModel(model: PointsFilterModel?) = toJson(model)

    @TypeConverter
    fun restoreDistanceFilterModel(value: String) = fromJson(value, type<DistanceFilterModel?>())

    @TypeConverter
    fun saveUserDistanceFilterModel(model: DistanceFilterModel?) = toJson(model)

    @TypeConverter
    fun saveSearchModel(model: SearchModel) = toJson(model)

    @TypeConverter
    fun restoreSearchModel(value: String) = fromJson(value, type<SearchModel>())

    @TypeConverter
    fun saveProductReward(model: ProductReward) = toJson(model)

    @TypeConverter
    fun restoreProductReward(value: String) = fromJson(value, type<ProductReward>())

    @TypeConverter
    fun saveReservationModel(model: ReservationModel) = toJson(model)

    @TypeConverter
    fun restoreReservationModel(value: String) = fromJson(value, type<ReservationModel>())

    @TypeConverter
    fun saveRoomRateModel(model: RoomRateModel) = toJson(model)

    @TypeConverter
    fun restoreRoomRateModel(value: String) = fromJson(value, type<RoomRateModel>())

    @TypeConverter
    fun saveRoomAddOn(list: List<RoomAddOn>) =
            toJson(list)

    @TypeConverter
    fun restoreRoomAddOn(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RoomAddOn>>())

    @TypeConverter
    fun saveProductTermRulesList(list: List<ProductTermRules>) = toJson(list)

    @TypeConverter
    fun saveNonRoomProductAddOn(list: List<NonRoomProduct>) =
            toJson(list)

    @TypeConverter
    fun restoreNonRoomProductAddOn(listOfValues: String) =
            fromJsonList(listOfValues, type<List<NonRoomProduct>>())

    @TypeConverter
    fun restoreProductTermRulesList(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<ProductTermRules>>()
    )

    @TypeConverter
    fun saveRoomProductModelList(list: List<RoomProductModel>) = toJson(list)

    @TypeConverter
    fun restoreRoomProductModelList(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<RoomProductModel>>()
    )

    @TypeConverter
    fun savePropertyCardsModelList(list: List<PropertyCreditCardsModel>) = toJson(list)

    @TypeConverter
    fun restorePropertyCardsModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyCreditCardsModel>>())

    @TypeConverter
    fun saveUserPaymentMethodModelList(list: List<UserPaymentMethodModel>) = toJson(list)

    @TypeConverter
    fun restoreUserPaymentMethodModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserPaymentMethodModel>>())

    @TypeConverter
    fun savePropertyAcceptedPaymentMethodsModelList(
            list: List<PropertyAcceptedPaymentMethodsModel>
    ) = toJson(list)

    @TypeConverter
    fun restorePropertyAcceptedPaymentMethodsModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyAcceptedPaymentMethodsModel>>())

    @TypeConverter
    fun savePropertyTransportationList(list: List<PropertyTransportation>) = toJson(list)

    @TypeConverter
    fun restorePropertyTransportationList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyTransportation>>())

    @TypeConverter
    fun savePropertySpaList(list: List<PropertySpa>) = toJson(list)

    @TypeConverter
    fun restorePropertySpaList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertySpa>>())

    @TypeConverter
    fun savePropertyFitnessList(list: List<PropertyFitness>) = toJson(list)

    @TypeConverter
    fun restorePropertyFitnessList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyFitness>>())

    @TypeConverter
    fun savePropertySwimmingList(list: List<PropertySwimming>) = toJson(list)

    @TypeConverter
    fun restorePropertySwimmingList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertySwimming>>())

    @TypeConverter
    fun savePropertyDiningList(list: List<PropertyDining>) = toJson(list)

    @TypeConverter
    fun restorePropertyDiningList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyDining>>())

    @TypeConverter
    fun savePropertyAttractionsList(list: List<PropertyAttraction>) = toJson(list)

    @TypeConverter
    fun restorePropertyAttractionsList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyAttraction>>())

    @TypeConverter
    fun savePropertyMessageList(list: List<PropertyMessage>) = toJson(list)

    @TypeConverter
    fun restorePropertyMessageList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyMessage>>())

    @TypeConverter
    fun savePropertyAirportList(list: List<PropertyAirport>) = toJson(list)

    @TypeConverter
    fun restorePropertyAirportList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyAirport>>())

    @TypeConverter
    fun savePropertyMediaMap(
            map: Map<PropertyMediaType, PropertyFeatureImagesModel>
    ): String = toJson(map)

    @TypeConverter
    fun restorePropertyMediaMap(
            value: String
    ): Map<PropertyMediaType, PropertyFeatureImagesModel> = fromJson(
            value,
            type()
    )

    @TypeConverter
    fun savePrimaryImageModel(
            value: ImageModel
    ): String = toJson(value)

    @TypeConverter
    fun restorePrimaryImageModel(
            value: String
    ): ImageModel = fromJson(
            value,
            type()
    )

    @TypeConverter
    fun saveAmenityList(list: List<Amenity>) = toJson(list)

    @TypeConverter
    fun restoreAmenityList(listOfValues: String) = fromJsonList(listOfValues, type<List<Amenity>>())

    @TypeConverter
    fun saveFilterBrandList(list: List<FilterBrand>) = toJson(list)

    @TypeConverter
    fun restoreFilterBrandList(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<FilterBrand>>()
    )

    @TypeConverter
    fun saveEliteTenure(eliteTenure: EliteTenure?) = toJson(eliteTenure)

    @TypeConverter
    fun restoreEliteTenure(eliteTenure: String) =
            fromJson(eliteTenure, type<EliteTenure>())

    @TypeConverter
    fun saveServiceRequestModelList(list: List<ServiceRequestModel>) = toJson(list)

    @TypeConverter
    fun restoreServiceRequestModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<ServiceRequestModel>>())

    @TypeConverter
    fun saveGuestServiceModelList(list: List<GuestServiceModel>) = toJson(list)

    @TypeConverter
    fun restoreGuestServiceModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<GuestServiceModel>>())

    @TypeConverter
    fun saveTripsParkingOptionsList(list: List<TripsParkingModel>) = toJson(list)

    @TypeConverter
    fun restoreTripsParkingOptionsList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<TripsParkingModel>>())

    @TypeConverter
    fun saveTripsCurrencyModel(tripsCurrencyModel: TripsCurrencyModel) =
            toJson(tripsCurrencyModel)

    @TypeConverter
    fun restoreTripsCurrencyModel(tripsCurrencyDetails: String) =
            fromJson(tripsCurrencyDetails, type<TripsCurrencyModel>())

    @TypeConverter
    fun saveTripsPaymentMethodsList(list: List<TripsPaymentMethodModel>) =
            toJson(list)

    @TypeConverter
    fun restoreTripsPaymentMethodsList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<TripsPaymentMethodModel>>())

    @TypeConverter
    fun saveTripsRoomDetails(tripsRoomDetailsModel: TripsRoomDetailsModel) = toJson(
            tripsRoomDetailsModel
    )

    @TypeConverter
    fun restoreTripsRoomDetails(tripsRoomDetails: String) =
            fromJson(tripsRoomDetails, type<TripsRoomDetailsModel>())

    @TypeConverter
    fun saveTripsProductDetails(list: List<TripsProductDetailsModel>) = toJson(list)

    @TypeConverter
    fun restoreTripsProductDetails(tripsProductDetails: String) =
            fromJson(tripsProductDetails, type<List<TripsProductDetailsModel>>())

    @TypeConverter
    fun restoreTripsPrimaryGuestInfo(tripsPrimaryGuestInfo: String) =
            fromJson(tripsPrimaryGuestInfo, type<TripsPrimaryGuestInfo>())

    @TypeConverter
    fun saveTripsPrimaryGuestInfo(tripsPrimaryGuestInfo: TripsPrimaryGuestInfo) = toJson(
            tripsPrimaryGuestInfo
    )

    @TypeConverter
    fun saveSharedKeyInfoModelList(list: List<SharedKeyInfoModel>) = toJson(list)

    @TypeConverter
    fun restoreSharedKeyInfoModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<SharedKeyInfoModel>>())

    @TypeConverter
    fun saveTripList(list: List<Trip>) = toJson(list)

    @TypeConverter
    fun restoreTripList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<Trip>>())

    @TypeConverter
    fun saveTimeZone(timeZone: TimeZone?) = if (timeZone == null) "" else timeZone.id

    @TypeConverter
    fun restoreTimeZone(timeZone: String) =
            timeZone.let { if (it.isEmpty()) null else TimeZone.getTimeZone(it) }

    @TypeConverter
    fun saveJsonElement(element: JsonElement) = toJson(element)

    @TypeConverter
    fun restoreJsonElement(jsonString: String) = fromJson(
            jsonString,
            type<JsonElement?>()
    )

    @TypeConverter
    fun saveImageModels(model: List<ImageModel>) = toJson(model)

    @TypeConverter
    fun restoreImageModels(json: String) = fromJson(json, type = type<List<ImageModel>>())

    @TypeConverter
    fun saveProductTermsModel(productTerms: ProductTermsModel?) = toJson(productTerms)

    @TypeConverter
    fun restoreProductTermsModel(value: String) =
            fromJson(value, type<ProductTermsModel?>())

    @TypeConverter
    fun savePaymentInfoModel(productPaymentInfo: PaymentInfoModel?) =
            toJson(productPaymentInfo)

    @TypeConverter
    fun restorePaymentInfoModel(value: String) =
            fromJson(value, type<PaymentInfoModel?>())

    @TypeConverter
    fun saveUserCommunicationOptionsModelList(list: List<UserCommunicationTypes>?) =
            toJson(list)

    @TypeConverter
    fun restoreUserCommunicationOptionsModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserCommunicationTypes>>())

    @TypeConverter
    fun saveUserCommunicationPreferencesLanguageModelList(
            list: List<UserCommunicationPreferencesLanguageModel>?
    ) =
            toJson(list)

    @TypeConverter
    fun restoreUserCommunicationPreferencesLanguageModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UserCommunicationPreferencesLanguageModel>>())

    @TypeConverter
    fun saveRoomFeatureList(list: List<RoomFeature>) = toJson(list)

    @TypeConverter
    fun restoreRoomFeatureList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RoomFeature>>())

    @TypeConverter
    fun saveUserGenderModel(userGenderModel: UserGenderModel?) =
            toJson(userGenderModel)

    @TypeConverter
    fun restoreUserGenderModel(userGender: String) =
            fromJson(userGender, type<UserGenderModel?>())

    @TypeConverter
    fun savePartner(partner: Partner?) = toJson(partner)

    @TypeConverter
    fun restorePartner(value: String) = fromJson(value, type<Partner?>())

    @TypeConverter
    fun saveAvailableOrExpired(availableOrExpired: AvailableOrExpired?) = toJson(availableOrExpired)

    @TypeConverter
    fun restoreAvailableOrExpired(value: String) =
            fromJson(value, type<AvailableOrExpired?>())

    @TypeConverter
    fun saveFNCertificates(fnCertificates: FreeNightsCertificates?) = toJson(fnCertificates)

    @TypeConverter
    fun restoreFNCertificates(value: String) = fromJson(value, type<FreeNightsCertificates?>())

    @TypeConverter
    fun saveOfferInfoList(list: List<OfferInfoModel>) = toJson(list)

    @TypeConverter
    fun restoreOfferInfoList(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<OfferInfoModel>>()
    )

    @TypeConverter
    fun saveTripFeesList(list: List<RatePrice>) = toJson(list)

    @TypeConverter
    fun saveDataItemsList(list: List<DataItems>) = toJson(list)

    @TypeConverter
    fun restoreDataItemsList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<DataItems>>())

    @TypeConverter
    fun restoreTripFeesList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<RatePrice>>())

    @TypeConverter
    fun saveRatePrice(ratePrice: RatePrice?) = toJson(ratePrice)

    @TypeConverter
    fun restoreRatePrice(value: String) = fromJson(value, type<RatePrice?>())

    @TypeConverter
    fun saveRatePointsPrice(ratePointsPrice: RatePointsPrice?) = toJson(ratePointsPrice)

    @TypeConverter
    fun restoreRatePointsPrice(value: String) = fromJson(value, type<RatePointsPrice?>())

    @TypeConverter
    fun savePartnerRelationship(relationShipModel: List<UserRelationShipModel>) =
            toJson(relationShipModel)

    @TypeConverter
    fun restorePartnerRelationship(partnerRelationshipString: String) =
            fromJson(partnerRelationshipString, type<List<UserRelationShipModel>>())

    /**
     * Converts [ModelUpdateTime] to Long.
     * Causes runtime failure when saving object, if ModelUpdateTime field hasn't been set.
     * This makes sure we always have a valid value in the DB. Field is not nullable in DB,
     * but this will return null if value hasn't been set.
     *
     * @see [BaseModel.copyModelInfo]
     */
    @TypeConverter
    fun saveModelUpdateTime(modelUpdateTime: ModelUpdateTime): Long? {
        return modelUpdateTime.time
    }

    /**
     * Restores ModelUpdateTime from Long.
     */
    @TypeConverter
    fun restoreModelUpdateTime(value: Long): ModelUpdateTime {
        return ModelUpdateTime(value)
    }

    /**
     * Converts [ModelVersion] to Int?.
     * Causes runtime failure when saving object, if ModelVersion field hasn't been set.
     * This makes sure we always have a valid value in the DB. Field is not nullable in DB,
     * but this will return null if value hasn't been set.
     *
     * @see [BaseModel.copyModelInfo]
     */
    @TypeConverter
    fun saveModelVersion(modelVersion: ModelVersion): Int? {
        if (modelVersion.version == 0) {
            return null
        }
        return modelVersion.version
    }

    /**
     * Restores ModelVersion from Int.
     */
    @TypeConverter
    fun restoreModelVersion(version: Int): ModelVersion {
        return ModelVersion(version)
    }

    @TypeConverter
    fun savePromotionsModelList(list: List<PromotionsModel>) = toJson(list)

    @TypeConverter
    fun restorePromotionsModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PromotionsModel>>())

    @TypeConverter
    fun saveChatMessageList(list: List<MessageModel>) = toJson(list)

    @TypeConverter
    fun restoreChatMessageList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<MessageModel>>())

    @TypeConverter
    fun saveSNAUpgradeOptions(list: List<UpgradeOption>) = toJson(list)

    @TypeConverter
    fun restoreSNAUpgradeOptions(listOfValues: String) =
            fromJsonList(listOfValues, type<List<UpgradeOption>>())

    @TypeConverter
    fun saveSNATripStatus(status: NUATripStatus): String {
        return status.name
    }

    @TypeConverter
    fun restoreSNATripStatus(status: String): NUATripStatus {
        return NUATripStatus.valueOf(status)
    }

    @TypeConverter
    fun saveWishlist(list: List<UserWishlist>?) = toJson(list)

    @TypeConverter
    fun restoreWishlist(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<UserWishlist>>()
    )

    @TypeConverter
    fun saveRecipientSharedKeyList(list: List<RecipientSharedKey>?) = toJson(list)

    @TypeConverter
    fun restoreRecipientSharedKeyList(
            listOfValues: String
    ) = fromJsonList(listOfValues, type<List<RecipientSharedKey>>())

    @TypeConverter
    fun savePropertyHousekeepingList(list: List<PropertyHousekeeping>) = toJson(list)

    @TypeConverter
    fun restorePropertyHousekeepingList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<PropertyHousekeeping>>())

    @TypeConverter
    fun saveAmbassadorIndustryOccupationPreference(
            industry: AmbassadorPersonalInfoModel.IndustryOccupation?
    ) = toJson(industry)

    @TypeConverter
    fun restoreAmbassadorIndustryOccupationPreference(industry: String) =
            fromJson(industry, type<AmbassadorPersonalInfoModel.IndustryOccupation>())

    @TypeConverter
    fun saveAmbassadorPetsPreference(pets: List<AmbassadorPersonalInfoModel.Pet>?) = toJson(pets)

    @TypeConverter
    fun restoreAmbassadorPetsPreference(pets: String) = fromJson(
            pets,
            type<List<AmbassadorPersonalInfoModel.Pet>>()
    )

    @TypeConverter
    fun saveAmbassadorChildrenPreference(
            children: List<AmbassadorPersonalInfoModel.Children>?
    ) = toJson(children)

    @TypeConverter
    fun restoreAmbassadorChildrenPreference(
            children: String
    ) = fromJson(children, type<List<AmbassadorPersonalInfoModel.Children>>())

    @TypeConverter
    fun saveAmbassadorIndustryOccupationLookUp(
            industry: List<AmbassadorPersonalInfoLookUpsModel.IndustryOccupationLookup>?
    ) = toJson(industry)

    @TypeConverter
    fun restoreAmbassadorIndustryOccupationLookUp(industry: String) =
            fromJson(
                    industry,
                    type<List<AmbassadorPersonalInfoLookUpsModel.IndustryOccupationLookup>>()
            )

    @TypeConverter
    fun saveAmbassadorPetOptionsLookUp(
            petOptions: List<AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup>?
    ) = toJson(petOptions)

    @TypeConverter
    fun restoreAmbassadorPetOptionsLookUp(
            petOptions: String
    ) = fromJson(petOptions, type<List<AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup>>())

    @TypeConverter
    fun saveAmbassadorPetTypesLookUp(
            petTypeLookup: List<AmbassadorPersonalInfoLookUpsModel.PetTypeLookup>?
    ) = toJson(petTypeLookup)

    @TypeConverter
    fun restoreAmbassadorPetTypesLookUp(
            petTypeLookup: String
    ) = fromJson(petTypeLookup, type<List<AmbassadorPersonalInfoLookUpsModel.PetTypeLookup>>())

    @TypeConverter
    fun saveAmbassadorContactMethod(contactMethod: AmbassadorServiceModel.ContactMethod?) = toJson(
            contactMethod
    )

    @TypeConverter
    fun restoreAmbassadorContactMethod(contactMethod: String) =
            fromJson(contactMethod, type<AmbassadorServiceModel.ContactMethod>())

    @TypeConverter
    fun saveAmbassadorContactTimes(contactTimes: List<AmbassadorServiceModel.ContactTime>) = toJson(
            contactTimes
    )

    @TypeConverter
    fun restoreAmbassadorContactTimes(
            contactTimes: String
    ) = fromJson(contactTimes, type<List<AmbassadorServiceModel.ContactTime>>())

    @TypeConverter
    fun saveAmbassadorFavouriteBusinessBrands(
            favouriteBusinessBrands: List<AmbassadorServiceModel.BusinessBrand>
    ) = toJson(favouriteBusinessBrands)

    @TypeConverter
    fun restoreAmbassadorFavouriteBusinessBrands(favoriteBusinessBrands: String) =
            fromJson(favoriteBusinessBrands, type<List<AmbassadorServiceModel.BusinessBrand>>())

    @TypeConverter
    fun saveAmbassadorFavouriteLeisureBrands(
            favouriteLeisureBrands: List<AmbassadorServiceModel.LeisureBrand>
    ) = toJson(favouriteLeisureBrands)

    @TypeConverter
    fun restoreAmbassadorFavouriteLeisureBrands(favouriteLeisureBrands: String) =
            fromJson(favouriteLeisureBrands, type<List<AmbassadorServiceModel.LeisureBrand>>())

    @TypeConverter
    fun saveAmbassadorServiceContactMethodLookUps(
            contactMethodOptions: List<AmbassadorServiceLookUpsModel.ContactMethodOptions>
    ) = toJson(contactMethodOptions)

    @TypeConverter
    fun restoreAmbassadorServiceContactMethodLookUps(contactMethodOptions: String) =
            fromJson(
                    contactMethodOptions,
                    type<List<AmbassadorServiceLookUpsModel.ContactMethodOptions>>()
            )

    @TypeConverter
    fun saveAmbassadorServiceContactTimesLookUps(
            contactTimeOptions: List<AmbassadorServiceLookUpsModel.ContactTimeOptions>
    ) = toJson(contactTimeOptions)

    @TypeConverter
    fun restoreAmbassadorServiceContactTimesLookUps(contactTimeOptions: String) =
            fromJson(
                    contactTimeOptions,
                    type<List<AmbassadorServiceLookUpsModel.ContactTimeOptions>>()
            )

    @TypeConverter
    fun saveExperienceSelectionModel(model: List<AmbassadorUserSelectedExperience.Events>) = toJson(
            model
    )

    @TypeConverter
    fun restoreExperienceSelectionModel(value: String) =
            fromJson(value, type<List<AmbassadorUserSelectedExperience.Events>>())

    @TypeConverter
    fun savePendingInvite(model: List<PendingInvite>) = toJson(model)

    @TypeConverter
    fun restorePendingInvite(value: String) =
            fromJson(value, type<List<PendingInvite>>())

    @TypeConverter
    fun saveFlexibleLineupModelList(lineupData: List<FlexibleLineupModel.LineupData>) = toJson(
            lineupData
    )

    @TypeConverter
    fun restoreFlexibleLineupModelList(listOfValues: String) =
            fromJsonList(listOfValues, type<List<FlexibleLineupModel.LineupData>>())

    @TypeConverter
    fun saveTripUpdateMap(map: Map<TripUpdateType, TripUpdateModel>): String = toJson(map)

    @TypeConverter
    fun restoreTripUpdateMap(value: String): Map<TripUpdateType, TripUpdateModel> = fromJson(
            value,
            type()
    )

    @TypeConverter
    fun saveBCVideoContent(videoContent: List<BCVideoModel.BCVideoContent>) = toJson(videoContent)

    @TypeConverter
    fun restoreBCVideoContent(listOfValues: String) =
            fromJsonList(listOfValues, type<List<BCVideoModel.BCVideoContent>>())

    @TypeConverter
    fun saveTravelerDetailsModel(travelerDetailsModel: TravelerDetailsModel?) = toJson(
            travelerDetailsModel
    )

    @TypeConverter
    fun restoreTravelerDetailsModel(value: String) = fromJson(value, type<TravelerDetailsModel?>())

    @TypeConverter
    fun saveRelationships(list: List<Relationship>) = toJson(list)

    @TypeConverter
    fun restoreRelationships(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<Relationship>>()
    )

    @TypeConverter
    fun saveCoBrandPartners(list: List<CoBrandPartner>) = toJson(list)

    @TypeConverter
    fun restoreCoBrandPartners(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<CoBrandPartner>>()
    )

    @TypeConverter
    fun saveGroupReservationLinks(list: List<GroupReservationEventLink>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationLinks(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationEventLink>>()
    )

    @TypeConverter
    fun saveGroupReservationImages(list: List<GroupReservationEventImage>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationImages(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationEventImage>>()
    )

    @TypeConverter
    fun saveGroupReservationHotels(list: List<GroupReservationHotel>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationHotel(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationHotel>>()
    )

    @TypeConverter
    fun saveGroupReservationMiniHotelInfo(list: List<GroupReservationMiniHotelInfo>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationMiniHotelInfo(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationMiniHotelInfo>>()
    )

    @TypeConverter
    fun saveGroupReservationRate(list: List<GroupReservationRate>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationRate(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationRate>>()
    )

    @TypeConverter
    fun saveGroupReservationRateAmount(list: List<GroupReservationRateAmount>) = toJson(list)

    @TypeConverter
    fun restoreGroupReservationRateAmount(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<GroupReservationRateAmount>>()
    )

    @TypeConverter
    fun saveEarningSummaryBrandShops(list: List<EarningSummaryBrandShops>) = toJson(list)

    @TypeConverter
    fun restoreEarningSummaryBrandShops(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<EarningSummaryBrandShops>>()
    )

    @TypeConverter
    fun saveEarnSummaryEncLimitedBrands(list: List<EarnSummaryEncLimitedBrand>) = toJson(list)

    @TypeConverter
    fun restoreEarnSummaryEncLimitedBrands(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<EarnSummaryEncLimitedBrand>>()
    )

    @TypeConverter
    fun saveQuickLoginCredential(list: List<QuickLoginItem>) = toJson(list)

    @TypeConverter
    fun restoreQuickLoginCredential(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<QuickLoginItem>>()
    )

    @TypeConverter
    fun saveWelcomeGiftMessages(welcomeGiftMessages: WelcomeGiftMessages) = toJson(welcomeGiftMessages)

    @TypeConverter
    fun restoreWelcomeGiftMessages(welcomeGiftMessages: String) =
            fromJson(welcomeGiftMessages, type<WelcomeGiftMessages>())

    @TypeConverter
    fun saveEarnRedeemConfig(earnRedeemConfigModel: EarnRedeemConfigModel): String = toJson(
            earnRedeemConfigModel
    )

    @TypeConverter
    fun restoreEarnRedeemConfig(earnRedeemConfigModel: String): EarnRedeemConfigModel = fromJson(
            earnRedeemConfigModel,
        type<EarnRedeemConfigModel>()
    )

    @TypeConverter
    fun saveLoyaltyCompassItems(list: List<LoyaltyCompassModel>) = toJson(list)

    @TypeConverter
    fun restoreLoyaltyCompassItems(listOfValues: String) = fromJsonList(
            listOfValues,
            type<List<LoyaltyCompassModel>>()
    )

    @TypeConverter
    fun saveLoyaltyCompassUrlAndLogoAsset(
            loyaltyCompassUrlAndLogoAsset: LoyaltyCompassUrlAndLogoAsset
    ) = toJson(loyaltyCompassUrlAndLogoAsset)

    @TypeConverter
    fun restoreLoyaltyCompassUrlAndLogoAsset(loyaltyCompassUrlAndLogoAsset: String) = fromJson(
            loyaltyCompassUrlAndLogoAsset,
            type<LoyaltyCompassUrlAndLogoAsset>()
    )

    @TypeConverter
    fun saveQualifiedRateDetails(
        list: List<QualifiedRateDetail>
    ) = toJson(list)

    @TypeConverter
    fun restoreQualifiedRateDetails(
        listOfValues: String
    ) = fromJsonList(
        listOfValues,
        type<List<QualifiedRateDetail>>()
    )

    @TypeConverter
    fun saveGiftCardTtlConfig(value: GiftCardTtlConfig?) = value?.let {
        toJson(it)
    }

    @TypeConverter
    fun restoreGiftCardTtlConfig(value: String?): GiftCardTtlConfig? =
        if (value.isNullOrBlank()) {
            null
        } else {
            fromJson(value, type<GiftCardTtlConfig>())
        }

    @TypeConverter
    fun saveGiftCards(
        giftCards: List<GiftCardModel>
    ) = toJson(giftCards)

    @TypeConverter
    fun restoreGiftCards(giftCards: String) =
        fromJsonList(giftCards, type<List<GiftCardModel>>())

    @TypeConverter
    fun saveNewGiftCards(
        giftCards: List<NewGiftCardModel>
    ) = toJson(giftCards)

    @TypeConverter
    fun restoreNewGiftCards(newGiftCards: String) =
        fromJsonList(newGiftCards, type<List<NewGiftCardModel>>())
}

/**
 * Helper class for storing type information of type [T].
 */
private class TypeInformation<T>(
        val type: Type
)

/**
 * Helper function for creating [TypeInformation].
 * Exists solely for compiler to infer types nicely when calling [fromJsonList]
 * so we don't have to repeat types in code.
 */
private inline fun <reified T> type() = TypeInformation<T>(
        object : TypeToken<T>() {}.type
)

/**
 * Parses a string containing JSON list, as it is stored in Room table column,
 * to a [List]> of custom objects of type [U].
 *
 * Type signature needs `T: List<U>` and return type of `List<U>` explicitly, so we can use [emptyList] in the code.
 *
 * For example, `fromJsonList("[…]", type<List<UserAddressModel>>())` parses a string and returns a `List<UserAddressModel>`.
 *
 * @param value String containing JSON list
 * @return parsed list of type `List<U>`
 */
private inline fun <reified T : List<U>, U> fromJsonList(
        listOfValues: String?,
        type: TypeInformation<T>,
        typeAdapters: Array<Pair<Class<*>, Any>>? = null,
): List<U> {
    return if (listOfValues.isNullOrEmpty() || listOfValues.equals("null", true)) {
        emptyList()
    } else {
        fromJson(
            value = listOfValues,
            type = type,
            typeAdapters = typeAdapters,
        )
    }
}

private fun buildGson(
        typeAdapters: Array<Pair<Class<*>, Any>>? = null,
) = if (typeAdapters == null) {
    Gson()
} else {
    GsonBuilder().apply {
        typeAdapters.forEach {
            registerTypeAdapter(it.first, it.second)
        }
    }.create()
}

/**
 * Deserializes a JSON string to a value of [T].
 */
private inline fun <reified T> fromJson(
        value: String,
        type: TypeInformation<T>,
        typeAdapters: Array<Pair<Class<*>, Any>>? = null,
): T {
    return buildGson(typeAdapters).fromJson<T>(value, type.type)
}

/**
 * Serializes a value of [T] to a JSON string.
 */
private inline fun <reified T> toJson(
        value: T,
        typeAdapters: Array<Pair<Class<*>, Any>>? = null,
): String {
    return buildGson(typeAdapters).toJson(value)
}
