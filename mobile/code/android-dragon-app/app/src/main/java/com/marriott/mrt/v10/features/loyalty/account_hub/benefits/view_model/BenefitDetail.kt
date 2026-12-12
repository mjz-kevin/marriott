package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

/**
 * This class is responsible for building a member benefit's tier detail item.
 *
 * Each benefit detail represents an unlockable benefit for a specific member tier.
 *
 * @param title the member tier
 * @param subtitle the unlockable benefit
 * @param isCompleted true if benefit is unlocked, else false
 */
@Parcelize
data class BenefitDetail(
        @StringRes val title: Int,
        @StringRes val subtitle: Int,
        var isCompleted: Boolean = false
) : Parcelable