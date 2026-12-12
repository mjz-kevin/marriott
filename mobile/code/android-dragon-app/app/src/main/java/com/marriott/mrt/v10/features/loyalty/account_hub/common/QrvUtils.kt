package com.marriott.mrt.v10.features.loyalty.account_hub.common

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.user.ASSOCIATE_CODES
import com.marriott.mrt.v10.core.persistence.models.user.BOARD_OF_DIRECTORS_GROUP_CODE
import com.marriott.mrt.v10.core.persistence.models.user.FRANCHISEE_CODES
import com.marriott.mrt.v10.core.persistence.models.user.HOTEL_OWNER_CODES
import com.marriott.mrt.v10.core.persistence.models.user.LEGACY_ALUMNI_CODES
import com.marriott.mrt.v10.core.persistence.models.user.MARRIOTT_FAMILY_GROUP_CODE
import com.marriott.mrt.v10.core.persistence.models.user.MARRIOTT_PARTNER_CODES
import com.marriott.mrt.v10.core.persistence.models.user.QRV_CODES
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCES_CLUB_MEMBER
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_OWNER
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipBuilder.Companion.CORPORATE_PARTNER_CODE

object QrvUtils {

    private const val LIFETIME_DESIGNATION_PRIORITY = 0
    private const val ASSOCIATE_DESIGNATION_PRIORITY = 1
    private const val MARRIOTT_FAMILY_PRIORITY = 2
    private const val BOARD_OF_DIRECTORS_PRIORITY = 3
    private const val FRANCHISEE_ASSOCIATE_PRIORITY = 4
    private const val HOTEL_OWNER_DESIGNATION_PRIORITY = 5
    private const val LEGACY_ALUMNI_PRIORITY = 6
    private const val MARRIOTT_PARTNER_PRIORITY = 7
    private const val CARD_MEMBER_DESIGNATION_PRIORITY = 8
    private const val RESIDENCE_OWNER_DESIGNATION_PRIORITY = 9
    private const val RESIDENCE_CLUB_MEMBER_DESIGNATION_PRIORITY = 10
    private const val CORPORATE_PARTNER_PRIORITY = 11
    private const val NO_DESIGNATION_PRIORITY = -1

    @Keep
    enum class DesignationPriority(val priority: Int) {
        LIFETIME_STATUS(LIFETIME_DESIGNATION_PRIORITY),
        ASSOCIATE(ASSOCIATE_DESIGNATION_PRIORITY), // Includes QCC and Golden Anniversary associates
        MARRIOTT_FAMILY(MARRIOTT_FAMILY_PRIORITY),
        BOARD_OF_DIRECTORS(BOARD_OF_DIRECTORS_PRIORITY),
        FRANCHISE_ASSOCIATE(FRANCHISEE_ASSOCIATE_PRIORITY),
        HOTEL_OWNER(HOTEL_OWNER_DESIGNATION_PRIORITY),
        LEGACY_ALUMNI(LEGACY_ALUMNI_PRIORITY),
        MARRIOTT_PARTNER(MARRIOTT_PARTNER_PRIORITY),
        CARD_MEMBER(CARD_MEMBER_DESIGNATION_PRIORITY),
        RESIDENCE_OWNER(RESIDENCE_OWNER_DESIGNATION_PRIORITY),
        RESIDENCE_CLUB_MEMBER(RESIDENCE_CLUB_MEMBER_DESIGNATION_PRIORITY),
        CORPORATE_PARTNER(CORPORATE_PARTNER_PRIORITY),
        NONE(NO_DESIGNATION_PRIORITY);

        /**
         * @return the string resource ID for the designation title, or [Resources.ID_NULL] if none.
         */
        @StringRes
        fun designationTitleRes(): Int? = when (this) {
            HOTEL_OWNER -> R.string.HOTEL_OWNER_TITLE
            RESIDENCE_OWNER -> R.string.RESIDENCE_OWNER_TITLE
            RESIDENCE_CLUB_MEMBER -> R.string.RESIDENCES_CLUB_MEMBER_TITLE
            CORPORATE_PARTNER -> R.string.QRV_CORPORATE_PARTNER_DESIGNATION
            else -> null
        }

        /**
         * @return the drawable resource ID for the designation icon, or [Resources.ID_NULL] if none.
         */
        @DrawableRes
        fun designationDrawableRes(): Int = when (this) {
            CARD_MEMBER -> R.drawable.ic_digital_wallet_credit_card_10
            LIFETIME_STATUS -> R.drawable.ic_lifetime_small_10
            HOTEL_OWNER -> R.drawable.ic_hotel_owner_10
            RESIDENCE_OWNER -> R.drawable.ic_my_accounts_residence_owner_10
            RESIDENCE_CLUB_MEMBER -> R.drawable.ic_my_accounts_residences_club_member_10
            else -> R.drawable.ic_associate_designation_10
        }
    }

    /**
     * Grabs the designation priority for a given [groupCode]
     *
     * @param groupCode The groupCode being passed
     * @return [DesignationPriority] enum that holds the priority for a display
     */
    fun getDesignationPriority(groupCode: String): DesignationPriority = when {
        ASSOCIATE_CODES.contains(groupCode) -> DesignationPriority.ASSOCIATE
        FRANCHISEE_CODES.contains(groupCode) -> DesignationPriority.FRANCHISE_ASSOCIATE
        HOTEL_OWNER_CODES.contains(groupCode) -> DesignationPriority.HOTEL_OWNER
        LEGACY_ALUMNI_CODES.contains(groupCode) -> DesignationPriority.LEGACY_ALUMNI
        MARRIOTT_PARTNER_CODES.contains(groupCode) -> DesignationPriority.MARRIOTT_PARTNER
        groupCode == BOARD_OF_DIRECTORS_GROUP_CODE -> DesignationPriority.BOARD_OF_DIRECTORS
        groupCode == MARRIOTT_FAMILY_GROUP_CODE -> DesignationPriority.MARRIOTT_FAMILY
        groupCode == RESIDENCE_OWNER -> DesignationPriority.RESIDENCE_OWNER
        groupCode == RESIDENCES_CLUB_MEMBER -> DesignationPriority.RESIDENCE_CLUB_MEMBER
        groupCode == CORPORATE_PARTNER_CODE -> DesignationPriority.CORPORATE_PARTNER
        else -> DesignationPriority.NONE // Card member and lifetime status are handled separately
    }

    fun isQrvGroupCode(groupCode: String) = QRV_CODES.contains(groupCode)
}
