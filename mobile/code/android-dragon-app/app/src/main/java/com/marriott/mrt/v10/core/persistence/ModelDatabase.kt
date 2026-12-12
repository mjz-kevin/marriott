package com.marriott.mrt.v10.core.persistence

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAirportDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAmenitiesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAttractionsDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyDiningDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyFitnessDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyHousekeepingDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMediaDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMessagesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertySpaDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertySwimmingDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyTransportationDao
import com.marriott.mrt.v10.core.networking.bright_cove.BCVideoModel
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorConciergeAgentDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorExperienceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoLookupDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceLookupsDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorUserSelectedExperienceDao
import com.marriott.mrt.v10.core.persistence.daos.booking.BookingDao
import com.marriott.mrt.v10.core.persistence.daos.booking.DTTPropertyReservationSystemDao
import com.marriott.mrt.v10.core.persistence.daos.booking.DefaultRateTypesDao
import com.marriott.mrt.v10.core.persistence.daos.booking.RateTypeDao
import com.marriott.mrt.v10.core.persistence.daos.brand.BrandDao
import com.marriott.mrt.v10.core.persistence.daos.bright_cove.BCVideoDao
import com.marriott.mrt.v10.core.persistence.daos.chat.ChatDao
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.dem.DEMContentDao
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateDao
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateSetDao
import com.marriott.mrt.v10.core.persistence.daos.filter.FilterDao
import com.marriott.mrt.v10.core.persistence.daos.flexible_lineup.FlexibleLineupDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardAemFaqsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardTransactionsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.NewGiftCardsDao
import com.marriott.mrt.v10.core.persistence.daos.gpc_lookup.GPCLookupsDao
import com.marriott.mrt.v10.core.persistence.daos.group_reservations.GroupReservationsDao
import com.marriott.mrt.v10.core.persistence.daos.group_reservations.RecentlyViewedGroupEventsDao
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionDao
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionRedirectDao
import com.marriott.mrt.v10.core.persistence.daos.iata.IATADao
import com.marriott.mrt.v10.core.persistence.daos.kill_switch.KillSwitchDao
import com.marriott.mrt.v10.core.persistence.daos.lookup.LookupsDao
import com.marriott.mrt.v10.core.persistence.daos.loyalty_compass.LoyaltyCompassDao
import com.marriott.mrt.v10.core.persistence.daos.offer.OfferDao
import com.marriott.mrt.v10.core.persistence.daos.offer.PropertyOfferDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductExtrasDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductRateDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductTermsDao
import com.marriott.mrt.v10.core.persistence.daos.qr.QRDao
import com.marriott.mrt.v10.core.persistence.daos.quick_login.QuickLoginDao
import com.marriott.mrt.v10.core.persistence.daos.room_details.RoomProductDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.room_details.RoomTypeDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.room_upgrade.RoomUpgradeDao
import com.marriott.mrt.v10.core.persistence.daos.rooms_rates.AvailableRoomsDao
import com.marriott.mrt.v10.core.persistence.daos.search.LocationDao
import com.marriott.mrt.v10.core.persistence.daos.search.PickUpWhereYouLeftOffDao
import com.marriott.mrt.v10.core.persistence.daos.search.SearchLocationDao
import com.marriott.mrt.v10.core.persistence.daos.shared_key.RecipientSharedKeyDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.shared_key.RecipientSharedKeysDao
import com.marriott.mrt.v10.core.persistence.daos.shared_key.SharedKeyInvitesDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.traveler_content.TravelerContentDao
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderBasicInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderDao
import com.marriott.mrt.v10.core.persistence.daos.trips.OrderDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationBasicInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationMobileKeyInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.ReservationStayInfoDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.AccountActivityDao
import com.marriott.mrt.v10.core.persistence.daos.user.CommunicationPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.user.PaymentMethodDao
import com.marriott.mrt.v10.core.persistence.daos.user.ProgramPartnerDao
import com.marriott.mrt.v10.core.persistence.daos.user.PromotionDao
import com.marriott.mrt.v10.core.persistence.daos.user.RedDotInfoInPrivacyCenterDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.daos.user.UserInfoDao
import com.marriott.mrt.v10.core.persistence.daos.user.UserRelationshipDao
import com.marriott.mrt.v10.core.persistence.daos.user.UserTempPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.user.UserWishlistDao
import com.marriott.mrt.v10.core.persistence.daos.wishlist.WishlistMapViewFilterAmenityDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.PropertyReservationSystemModel
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.brand.BrandModel
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateSetModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqItemModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardsModel
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.RecentlyViewedGroupEventModel
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import com.marriott.mrt.v10.core.persistence.models.iata.IATAModel
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel
import com.marriott.mrt.v10.core.persistence.models.quick_login.QuickLoginCredentialModel
import com.marriott.mrt.v10.core.persistence.models.rate_type.DefaultRateTypesModel
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyInvitesModel
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsLineupModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.RedDotInfoInPrivacyCenterModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationshipInformationModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserTempPreferencesModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import com.marriott.mrt.v10.model.property.PropertyAirportModel
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyFitnessModel
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyOfferModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.model.property.PropertySpaModel
import com.marriott.mrt.v10.model.property.PropertySwimmingModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel

/**
 * [RoomDatabase] class for new Kotlin-based architecture.
 * Entities and DAOs are configured in this class.
 */
@Database(
        version = 75,
        exportSchema = true,
        entities = [
            UserInfoModel::class,
            PaymentMethodsModel::class,
            UserRewardsModel::class,
            UserAccountActivityModel::class,
            UserFiltersModel::class,
            ConfigModel::class,
            KillSwitchModel::class,
            BookingModel::class,
            GroupReservationModel::class,
            RecentlyViewedGroupEventModel::class,
            IATAModel::class,
            RateTypeModel::class,
            DefaultRateTypesModel::class,
            SearchLocationsModel::class,
            LocationModel::class,
            LookupModel::class,
            GPCLookupsModel::class,
            DEMModel::class,
            PropertyInfoModel::class,
            PropertyMediaModel::class,
            PropertyAmenitiesModel::class,
            PropertyTransportationModel::class,
            PropertyPoliciesModel::class,
            PropertySpaModel::class,
            PropertyFitnessModel::class,
            PropertySwimmingModel::class,
            PropertyMessagesModel::class,
            PropertyDiningModel::class,
            PropertyAttractionsModel::class,
            PropertyAirportModel::class,
            PropertyOfferModel::class,
            PropertyHousekeepingModel::class,
            PropertyReservationSystemModel::class,
            OfferModel::class,
            TripsModel::class,
            UserCommunicationPreferencesModel::class,
            TripDetailsModel::class,
            OrderDetails::class,
            OrderBasicInfo::class,
            ReservationBasicInfo::class,
            ReservationStayInfo::class,
            ReservationMobileKeyInfo::class,
            TripDetailsLineupModel::class,
            ExchangeRateSetModel::class,
            ExchangeRateModel::class,
            UserPromotionsModel::class,
            RoomProductDetailsModel::class,
            UserTempPreferencesModel::class,
            QRModel::class,
            ChatModel::class,
            NUATripStatusModel::class,
            RoomTypeDetailsModel::class,
            BrandModel::class,
            UserWishlistModel::class,
            RecipientSharedKeysModel::class,
            RecipientSharedKeyDetailsModel::class,
            AmbassadorServiceModel::class,
            AmbassadorServiceLookUpsModel::class,
            AmbassadorExperienceModel::class,
            AmbassadorUserSelectedExperience::class,
            AmbassadorPersonalInfoModel::class,
            AmbassadorPersonalInfoLookUpsModel::class,
            AmbassadorConciergeAgentModel::class,
            SharedKeyInvitesModel::class,
            FlexibleLineupModel::class,
            AvailableRoomsModel::class,
            ProductTermsModel::class,
            ProductExtrasModel::class,
            ProductRateDetailsModel::class,
            BCVideoModel::class,
            PartnerSession::class,
            PartnerSessionRedirect::class,
            UserWishlistFiltersModel::class,
            MyProgramPartners::class,
            RedDotInfoInPrivacyCenterModel::class,
            RoomUpgradeOptionsModel::class,
            TravelerDestinationModel::class,
            QuickLoginCredentialModel::class,
            PickUpWhereYouLeftOffModel::class,
            LoyaltyCompassModel::class,
            UserRelationshipInformationModel::class,
            GiftCardsModel::class,
            GiftCardTransactionModel::class,
            GiftCardAemFaqItemModel::class,
            NewGiftCardsModel::class,
        ]
)
@TypeConverters(
        Converters::class
)
abstract class ModelDatabase : RoomDatabase() {
    abstract fun userInfoDao(): UserInfoDao
    abstract fun redDotInfoInPrivacyCenterDao(): RedDotInfoInPrivacyCenterDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun rewardsDao(): RewardsDao
    abstract fun accountActivityDao(): AccountActivityDao
    abstract fun filterDao(): FilterDao
    abstract fun configDao(): ConfigDao
    abstract fun killSwitchDao(): KillSwitchDao
    abstract fun bookingDao(): BookingDao
    abstract fun groupReservationsDao(): GroupReservationsDao
    abstract fun recentlyViewedGroupEventsDao(): RecentlyViewedGroupEventsDao
    abstract fun iataDao(): IATADao
    abstract fun rateTypeDao(): RateTypeDao
    abstract fun defaultRateTypeDao(): DefaultRateTypesDao
    abstract fun searchLocationDao(): SearchLocationDao
    abstract fun locationDao(): LocationDao
    abstract fun lookupsDao(): LookupsDao
    abstract fun dynamicExperienceDao(): DEMContentDao
    abstract fun propertyInfoDao(): PropertyInfoDao
    abstract fun propertyReservationSystemDao(): DTTPropertyReservationSystemDao
    abstract fun propertyPhotoTourDao(): PropertyMediaDao
    abstract fun propertyAmenitiesDao(): PropertyAmenitiesDao
    abstract fun propertyTransportationDao(): PropertyTransportationDao
    abstract fun propertyPoliciesDao(): PropertyPoliciesDao
    abstract fun propertySpaDao(): PropertySpaDao
    abstract fun gpcLookupDao(): GPCLookupsDao
    abstract fun propertyFitnessDao(): PropertyFitnessDao
    abstract fun propertySwimmingDao(): PropertySwimmingDao
    abstract fun propertyMessagesDao(): PropertyMessagesDao
    abstract fun propertyDiningDao(): PropertyDiningDao
    abstract fun propertyAttractionsDao(): PropertyAttractionsDao
    abstract fun propertyAirportDao(): PropertyAirportDao
    abstract fun propertyOfferDao(): PropertyOfferDao
    abstract fun propertyHousekeepingDao(): PropertyHousekeepingDao
    abstract fun offerDao(): OfferDao
    abstract fun tripsDao(): TripsDao
    abstract fun tripDetailsDao(): TripDetailsDao
    abstract fun orderDao(): OrderDao
    abstract fun orderDetailsDao(): OrderDetailsDao
    abstract fun orderBasicInfoDao(): OrderBasicInfoDao
    abstract fun reservationDetailsDao(): ReservationDetailsDao
    abstract fun reservationBasicInfoDao(): ReservationBasicInfoDao
    abstract fun reservationStayInfoDao(): ReservationStayInfoDao
    abstract fun reservationMobileKeyInfoDao(): ReservationMobileKeyInfoDao
    abstract fun exchangeRateDao(): ExchangeRateDao
    abstract fun exchangeRateSetDao(): ExchangeRateSetDao
    abstract fun communicationPreferencesDao(): CommunicationPreferencesDao
    abstract fun promotionDao(): PromotionDao
    abstract fun roomProductDetailsDao(): RoomProductDetailsDao
    abstract fun qrDao(): QRDao
    abstract fun tempRoomPreferences(): UserTempPreferencesDao
    abstract fun chatDao(): ChatDao
    abstract fun snaStatusDao(): NUAStatusDao
    abstract fun roomUpgradeDao(): RoomUpgradeDao
    abstract fun roomTypeDetailsDao(): RoomTypeDetailsDao
    abstract fun brandDao(): BrandDao
    abstract fun wishlistDao(): UserWishlistDao
    abstract fun recipientSharedKeysDao(): RecipientSharedKeysDao
    abstract fun recipientSharedKeyDetailsDao(): RecipientSharedKeyDetailsDao
    abstract fun ambassadorServiceDao(): AmbassadorServiceDao
    abstract fun ambassadorServiceLookUpsDao(): AmbassadorServiceLookupsDao
    abstract fun ambassadorExperienceDao(): AmbassadorExperienceDao
    abstract fun ambassadorUserSelectedExperienceDao(): AmbassadorUserSelectedExperienceDao
    abstract fun ambassadorPersonalInfoPreferencesDao(): AmbassadorPersonalInfoPreferencesDao
    abstract fun ambassadorPersonalInfoLookUpDao(): AmbassadorPersonalInfoLookupDao
    abstract fun ambassadorConciergeAgentDao(): AmbassadorConciergeAgentDao
    abstract fun pendingSharedKeyLookUpDao(): SharedKeyInvitesDao
    abstract fun flexibleLineupDao(): FlexibleLineupDao
    abstract fun availableRoomsDao(): AvailableRoomsDao
    abstract fun productTermsDao(): ProductTermsDao
    abstract fun productExtrasDao(): ProductExtrasDao
    abstract fun productRateDetailsDao(): ProductRateDetailsDao
    abstract fun bcVideoDao(): BCVideoDao
    abstract fun partnerSessionDao(): PartnerSessionDao
    abstract fun partnerSessionRedirectDao(): PartnerSessionRedirectDao
    abstract fun wishListFilterAmenityDao(): WishlistMapViewFilterAmenityDao
    abstract fun programPartnerDao(): ProgramPartnerDao
    abstract fun travelerContentDao(): TravelerContentDao
    abstract fun quickLoginDao(): QuickLoginDao
    abstract fun pickUpWhereYouLeftOffDao(): PickUpWhereYouLeftOffDao
    abstract fun loyaltyCompassDao(): LoyaltyCompassDao
    abstract fun userRelationshipDao(): UserRelationshipDao
    abstract fun giftCardsDao(): GiftCardsDao
    abstract fun giftCardTransactionsDao(): GiftCardTransactionsDao
    abstract fun giftCardAemFaqsDao(): GiftCardAemFaqsDao
    abstract fun newGiftCardsDao(): NewGiftCardsDao

    companion object {
        const val NAME = "ModelDatabaseV2.db"
    }
}
