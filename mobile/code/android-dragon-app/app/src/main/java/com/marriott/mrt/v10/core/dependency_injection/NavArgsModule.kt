package com.marriott.mrt.v10.core.dependency_injection

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view.RateVerificationFragmentArgs
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object NavArgsModule {

    @Provides
    fun provideRateVerificationFragmentArgs(savedStateHandle: SavedStateHandle): RateVerificationFragmentArgs {
        return RateVerificationFragmentArgs.fromSavedStateHandle(savedStateHandle)
    }
}

fun SavedStateHandle.getString(key: String) = get<String>(key).orEmpty()
