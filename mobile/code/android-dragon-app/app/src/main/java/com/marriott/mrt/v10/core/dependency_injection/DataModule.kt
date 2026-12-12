package com.marriott.mrt.v10.core.dependency_injection

import android.content.Context
import androidx.room.Room
import com.marriott.mrt.v10.core.persistence.ModelDatabase
import com.marriott.mrt.v10.core.persistence.PersistentModelDatabase
import com.marriott.mrt.v10.core.persistence.PreLoadDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * DAO Dependencies to be injected where they are needed in the app.
 *
 * Scoped as SingletonComponent which ensures that instances can be shared across ViewModels/Activities.
 * Dependencies must still declare @Singleton on the providerFunction.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Singleton
    @Provides
    fun provideModelDatabase(@ApplicationContext context: Context): ModelDatabase {
        val database = Room.databaseBuilder(context, ModelDatabase::class.java, ModelDatabase.NAME)
                .fallbackToDestructiveMigration()
                .build()
        return database
    }

    @Singleton
    @Provides
    fun providePreLoadDatabase(@ApplicationContext context: Context): PreLoadDatabase {
        return Room.databaseBuilder(context, PreLoadDatabase::class.java, PreLoadDatabase.NAME)
                .createFromAsset("database/${PreLoadDatabase.NAME}")
                .fallbackToDestructiveMigration()
                .build()
    }

    @Singleton
    @Provides
    fun providePersistentModelDatabase(
            @ApplicationContext context: Context
    ): PersistentModelDatabase {
        // Don't use fallBackToDestructiveMigration with database.Instead, we want to use Auto migration
        // to preserve the data after app upgrade
        return Room.databaseBuilder(
                context,
                PersistentModelDatabase::class.java,
                PersistentModelDatabase.NAME
        ).build()
    }

    @Singleton
    @Provides
    fun userInfoDao(database: ModelDatabase) = database.userInfoDao()

    @Singleton
    @Provides
    fun redDotInfoInPrivacyCenterDao(
            database: ModelDatabase
    ) = database.redDotInfoInPrivacyCenterDao()

    @Singleton
    @Provides
    fun rewardsDao(database: ModelDatabase) = database.rewardsDao()

    @Singleton
    @Provides
    fun accountActivityDao(database: ModelDatabase) = database.accountActivityDao()

    @Singleton
    @Provides
    fun paymentMethodDao(database: ModelDatabase) = database.paymentMethodDao()

    @Singleton
    @Provides
    fun filterDao(database: ModelDatabase) = database.filterDao()

    @Singleton
    @Provides
    fun featureFlagDao(database: PersistentModelDatabase) = database.featureFlagDao()

    @Singleton
    @Provides
    fun configDao(database: ModelDatabase) = database.configDao()

    @Singleton
    @Provides
    fun killSwitchDao(database: ModelDatabase) = database.killSwitchDao()

    @Singleton
    @Provides
    fun propertyInfoDao(database: ModelDatabase) = database.propertyInfoDao()

    @Singleton
    @Provides
    fun propertyPhotoTourDao(database: ModelDatabase) = database.propertyPhotoTourDao()

    @Singleton
    @Provides
    fun propertyPoliciesDao(database: ModelDatabase) = database.propertyPoliciesDao()

    @Singleton
    @Provides
    fun gpcLookupDao(database: ModelDatabase) = database.gpcLookupDao()

    @Singleton
    @Provides
    fun propertyAmenitiesDao(database: ModelDatabase) = database.propertyAmenitiesDao()

    @Singleton
    @Provides
    fun propertyTransportationDao(database: ModelDatabase) = database.propertyTransportationDao()

    @Singleton
    @Provides
    fun propertySpaDao(database: ModelDatabase) = database.propertySpaDao()

    @Singleton
    @Provides
    fun propertyFitnessDao(database: ModelDatabase) = database.propertyFitnessDao()

    @Singleton
    @Provides
    fun propertySwimmingDao(database: ModelDatabase) = database.propertySwimmingDao()

    @Singleton
    @Provides
    fun propertyMessagesDao(database: ModelDatabase) = database.propertyMessagesDao()

    @Singleton
    @Provides
    fun propertyDiningDao(database: ModelDatabase) = database.propertyDiningDao()

    @Singleton
    @Provides
    fun propertyAttractionsDao(database: ModelDatabase) = database.propertyAttractionsDao()

    @Singleton
    @Provides
    fun propertyAirportDao(database: ModelDatabase) = database.propertyAirportDao()

    @Singleton
    @Provides
    fun propertyOfferDao(database: ModelDatabase) = database.propertyOfferDao()

    @Singleton
    @Provides
    fun propertyHousekeepingDao(database: ModelDatabase) = database.propertyHousekeepingDao()

    @Singleton
    @Provides
    fun propertyReservationSystemDao(database: ModelDatabase) = database.propertyReservationSystemDao()

    @Singleton
    @Provides
    fun offerDao(database: ModelDatabase) = database.offerDao()

    @Singleton
    @Provides
    fun bookingDao(database: ModelDatabase) = database.bookingDao()

    @Singleton
    @Provides
    fun groupReservationsDao(database: ModelDatabase) = database.groupReservationsDao()

    @Singleton
    @Provides
    fun recentlyViewedGroupEventsDao(database: ModelDatabase) = database.recentlyViewedGroupEventsDao()

    @Singleton
    @Provides
    fun iataDao(database: ModelDatabase) = database.iataDao()

    @Singleton
    @Provides
    fun searchLocationDao(database: ModelDatabase) = database.searchLocationDao()

    @Singleton
    @Provides
    fun locationDao(database: ModelDatabase) = database.locationDao()

    @Singleton
    @Provides
    fun dynamicExperienceDao(database: ModelDatabase) = database.dynamicExperienceDao()

    @Singleton
    @Provides
    fun lookupsDao(database: ModelDatabase) = database.lookupsDao()

    @Singleton
    @Provides
    fun rateTypeDao(database: ModelDatabase) = database.rateTypeDao()

    @Singleton
    @Provides
    fun recentBookingSearchesDao(database: PersistentModelDatabase) =
            database.recentBookingSearchDao()

    @Singleton
    @Provides
    fun recentViewedDao(database: PersistentModelDatabase) = database.recentViewedDao()

    @Singleton
    @Provides
    fun tripsDao(database: ModelDatabase) = database.tripsDao()

    @Singleton
    @Provides
    fun communicationPreferencesDao(
            database: ModelDatabase
    ) = database.communicationPreferencesDao()

    @Singleton
    @Provides
    fun tripDetailsDao(database: ModelDatabase) = database.tripDetailsDao()

    @Singleton
    @Provides
    fun orderDao(database: ModelDatabase) = database.orderDao()

    @Singleton
    @Provides
    fun orderDetailsDao(database: ModelDatabase) = database.orderDetailsDao()

    @Singleton
    @Provides
    fun orderBasicInfoDao(database: ModelDatabase) = database.orderBasicInfoDao()

    @Singleton
    @Provides
    fun reservationDetailsDao(database: ModelDatabase) = database.reservationDetailsDao()

    @Singleton
    @Provides
    fun reservationBasicInfoDao(database: ModelDatabase) = database.reservationBasicInfoDao()

    @Singleton
    @Provides
    fun reservationStayInfoDao(database: ModelDatabase) = database.reservationStayInfoDao()

    @Singleton
    @Provides
    fun reservationMobileKeyInfoDao(database: ModelDatabase) =
            database.reservationMobileKeyInfoDao()

    @Singleton
    @Provides
    fun exchangeRateDao(database: ModelDatabase) = database.exchangeRateDao()

    @Singleton
    @Provides
    fun exchangeRateSetDao(database: ModelDatabase) = database.exchangeRateSetDao()

    @Singleton
    @Provides
    fun promotionDao(database: ModelDatabase) = database.promotionDao()

    @Singleton
    @Provides
    fun roomProductDetailsDao(database: ModelDatabase) = database.roomProductDetailsDao()

    @Singleton
    @Provides
    fun preLoadPropertyDao(database: PreLoadDatabase) = database.preLoadPropertyDao()

    @Singleton
    @Provides
    fun qrDao(database: ModelDatabase) = database.qrDao()

    @Singleton
    @Provides
    fun tempPrefDao(database: ModelDatabase) = database.tempRoomPreferences()

    @Singleton
    @Provides
    fun chatDao(database: ModelDatabase) = database.chatDao()

    @Singleton
    @Provides
    fun snaStatusDao(database: ModelDatabase) = database.snaStatusDao()

    @Singleton
    @Provides
    fun roomUpgradeDao(database: ModelDatabase) = database.roomUpgradeDao()

    @Singleton
    @Provides
    fun roomTypeDetailsDao(database: ModelDatabase) = database.roomTypeDetailsDao()

    @Singleton
    @Provides
    fun brandDao(database: ModelDatabase) = database.brandDao()

    @Singleton
    @Provides
    fun wishlistDao(database: ModelDatabase) = database.wishlistDao()

    @Singleton
    @Provides
    fun recipientSharedKeysDao(database: ModelDatabase) = database.recipientSharedKeysDao()

    @Singleton
    @Provides
    fun recipientSharedKeyDetailsDao(
            database: ModelDatabase
    ) = database.recipientSharedKeyDetailsDao()

    @Singleton
    @Provides
    fun ambassadorServiceDao(database: ModelDatabase) = database.ambassadorServiceDao()

    @Singleton
    @Provides
    fun ambassadorServiceLookUpsDao(
            database: ModelDatabase
    ) = database.ambassadorServiceLookUpsDao()

    @Singleton
    @Provides
    fun ambassadorExperienceDao(database: ModelDatabase) = database.ambassadorExperienceDao()

    @Singleton
    @Provides
    fun ambassadorUserSelectedExperienceDao(
            database: ModelDatabase
    ) = database.ambassadorUserSelectedExperienceDao()

    @Singleton
    @Provides
    fun ambassadorPersonalInfoPreferencesDao(
            database: ModelDatabase
    ) = database.ambassadorPersonalInfoPreferencesDao()

    @Singleton
    @Provides
    fun ambassadorPersonalInfoLookUpDao(
            database: ModelDatabase
    ) = database.ambassadorPersonalInfoLookUpDao()

    @Singleton
    @Provides
    fun defaultRateTypeDao(database: ModelDatabase) = database.defaultRateTypeDao()

    @Singleton
    @Provides
    fun ambassadorConciergeAgentModelDao(
            database: ModelDatabase
    ) = database.ambassadorConciergeAgentDao()

    @Singleton
    @Provides
    fun pendingSharedKeyDetailsDao(database: ModelDatabase) = database.pendingSharedKeyLookUpDao()

    @Singleton
    @Provides
    fun flexibleLineupDao(database: ModelDatabase) = database.flexibleLineupDao()

    @Singleton
    @Provides
    fun availableRoomsDao(database: ModelDatabase) = database.availableRoomsDao()

    @Singleton
    @Provides
    fun productExtrasDao(database: ModelDatabase) = database.productExtrasDao()

    @Singleton
    @Provides
    fun productTermsDao(database: ModelDatabase) = database.productTermsDao()

    @Singleton
    @Provides
    fun productRateDetailsDao(database: ModelDatabase) = database.productRateDetailsDao()

    @Singleton
    @Provides
    fun bcVideoDao(database: ModelDatabase) = database.bcVideoDao()

    @Singleton
    @Provides
    fun partnerSessionDao(database: ModelDatabase) = database.partnerSessionDao()

    @Singleton
    @Provides
    fun partnerSessionRedirectDao(database: ModelDatabase) = database.partnerSessionRedirectDao()

    @Singleton
    @Provides
    fun wishlistFilterAmenityDao(database: ModelDatabase) = database.wishListFilterAmenityDao()

    @Singleton
    @Provides
    fun programPartnerDao(database: ModelDatabase) = database.programPartnerDao()

    @Singleton
    @Provides
    fun travelerContentDao(database: ModelDatabase) = database.travelerContentDao()

    @Singleton
    @Provides
    fun quickLoginDao(database: ModelDatabase) = database.quickLoginDao()

    @Singleton
    @Provides
    fun pickUpWhereYouLeftOffDao(database: ModelDatabase) = database.pickUpWhereYouLeftOffDao()

    @Singleton
    @Provides
    fun loyaltyCompassDao(database: ModelDatabase) = database.loyaltyCompassDao()

    @Singleton
    @Provides
    fun userRelationshipDao(database: ModelDatabase) = database.userRelationshipDao()

    @Singleton
    @Provides
    fun giftCardsDao(database: ModelDatabase) = database.giftCardsDao()

    @Singleton
    @Provides
    fun giftCardTransactionsDao(database: ModelDatabase) = database.giftCardTransactionsDao()

    @Singleton
    @Provides
    fun giftCardAemFaqsDao(database: ModelDatabase) = database.giftCardAemFaqsDao()

    @Singleton
    @Provides
    fun newGiftCardsDao(database: ModelDatabase) = database.newGiftCardsDao()
}
