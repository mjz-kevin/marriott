package com.marriott.mrt.v10.core.dependency_injection

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.core.network.cache.CacheManager
import com.marriott.mrt.core.persistence.SharedPreferencesConstants
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.LocaleManagerSharedPrefs
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.MarriottStatePrefs
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/**
 * STOP. DO NOT ADD MORE TO THIS FILE!
 *
 * No new additions should be added here. This module contains dependencies that
 * are needed for legacy work but should be deleted as they are migrated and removed from the app.
 *
 * Scoped as SingletonComponent which ensures that instances can be shared across ViewModels/Activities.
 * Dependencies must still declare @Singleton on the providerFunction.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */
@SuppressWarnings("kotlin:S1874") // We will soon remove this class so we dont need to modify
// anything here. This suppreses the deprecated code warning
@Module
@InstallIn(SingletonComponent::class)
object LegacyModule {

    @Singleton
    @Provides
    fun provideCacheManager(@ApplicationContext context: Context): CacheManager {
        return CacheManager.getInstance(context)
    }

    @Singleton
    @Named(SharedPreferencesConstants.ConfigPrefs.NAME)
    @Provides
    fun provideConfigSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                SharedPreferencesConstants.ConfigPrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(SharedPreferencesConstants.MarriottDebugStatePrefs.NAME)
    @Provides
    fun provideMarriottDebugStateSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                SharedPreferencesConstants.MarriottDebugStatePrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(SharedPreferencesConstants.MobileKeyPrefs.NAME)
    @Provides
    fun provideMobileKeySharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                SharedPreferencesConstants.MobileKeyPrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(MarriottStatePrefs.NAME)
    @Provides
    fun provideMarriottStateSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                MarriottStatePrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(SharedPreferencesConstants.RewardsNumberPrefs.NAME)
    @Provides
    fun provideRewardsSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                SharedPreferencesConstants.RewardsNumberPrefs.NAME,
                Context.MODE_PRIVATE
        )
    }

    @Singleton
    @Named(LocaleManagerSharedPrefs.NAME)
    @Provides
    fun provideLocaleSharedPrefs(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
                LocaleManagerSharedPrefs.NAME,
                Context.MODE_PRIVATE
        )
    }
}
