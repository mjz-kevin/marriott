package com.marriott.mrt.v10.core.dependency_injection

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/**
 * SharedPreference Dependencies to be injected where they are needed in the app.
 *
 * Scoped as SingletonComponent which ensures that instances can be shared across ViewModels/Activities.
 * Dependencies must still declare @Singleton on the providerFunction.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */
@Module
@InstallIn(SingletonComponent::class)
object PreferenceModule {

    @Singleton
    @Named(SharedPreferenceConstants.AuthPrefs.NAME)
    @Provides
    fun provideAuthSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                SharedPreferenceConstants.AuthPrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(SharedPreferenceConstants.CelebrationConfettiPrefs.NAME)
    @Provides
    fun provideCelebrationConfettiSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.CelebrationConfettiPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.BiometricPrefs.NAME)
    @Provides
    fun provideBiometricSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.BiometricPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.OnboardPrefs.NAME)
    @Provides
    fun provideOnboardSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.OnboardPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME)
    @Provides
    fun provideKoreanConsentSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.KoreanConsentPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.StartUpConsentPrefs.NAME)
    @Provides
    fun provideStartUpConsentPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.StartUpConsentPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.HomeSearchHubCoachPrefs.NAME)
    @Provides
    fun provideHomeSearchHubCoachPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(
            SharedPreferenceConstants.HomeSearchHubCoachPrefs.NAME,
            Context.MODE_PRIVATE
        )

    @Singleton
    @Named(SharedPreferenceConstants.DailyPosterCheckStatusPrefs.NAME)
    @Provides
    fun providePosterTodayCheckStatusPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.DailyPosterCheckStatusPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.InAppNoticeBannerStatusPrefs.NAME)
    @Provides
    fun provideInAppNoticeBannerStatusPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(
            SharedPreferenceConstants.InAppNoticeBannerStatusPrefs.NAME,
            Context.MODE_PRIVATE
        )

    @Singleton
    @Named(SharedPreferenceConstants.NotificationPrefs.NAME)
    @Provides
    fun provideNotificationPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.NotificationPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.DebugPrefs.NAME)
    @Provides
    fun provideDebugPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.DebugPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.ApplicationStatePrefs.NAME)
    @Provides
    fun provideApplicationStatePreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.ApplicationStatePrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.FeatureHighlightsPrefs.NAME)
    @Provides
    fun provideFeatureHighlightsPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.FeatureHighlightsPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.CnPersonalizedRecommendationPrefs.NAME)
    @Provides
    fun provideCnPersonalizedRecommendationPrefs(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.CnPersonalizedRecommendationPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.PromotionNudgePrefs.NAME)
    @Provides
    fun providePromotionNudgePreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.PromotionNudgePrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.WelcomeToTheProgramPrefs.NAME)
    @Provides
    fun provideWelcomeToTheProgramPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.WelcomeToTheProgramPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.BookingPrefs.NAME)
    @Provides
    fun provideBookingPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.BookingPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.AnnualEliteProgramPrefs.NAME)
    @Provides
    fun provideAnnualEliteProgramPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.AnnualEliteProgramPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    @Provides
    fun providePromotionPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                SharedPreferenceConstants.LoyaltyPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.TripsStayPrefs.NAME)
    @Provides
    fun provideTripsStayPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.TripsStayPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.LaunchAdsPrefs.NAME)
    @Provides
    fun provideLaunchAdsPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.LaunchAdsPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.DiscoveryPrefs.NAME)
    @Provides
    fun provideDiscoveryPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.DiscoveryPrefs.NAME,
                    Context.MODE_PRIVATE
            )

    @Singleton
    @Named(SharedPreferenceConstants.GiftCardPrefs.NAME)
    @Provides
    fun provideGiftCardPreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(
                    SharedPreferenceConstants.GiftCardPrefs.NAME,
                    Context.MODE_PRIVATE
            )
}
