package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.repositories.loyalty_qrv.UserRelationshipBuilder.Companion.CORPORATE_PARTNER_CODE
import kotlin.collections.intersect
import kotlin.collections.isNotEmpty

/**
 * Data class to hold the user's relationship to Marriott for QRV
 * This will indicate whether a user is an associate, hotel owner, QCC member, etc.
 *
 * @property groupCodes List of groups that a user is a part of
 * @property groupDescription Description for the groupCode returned inside qualifiedRateValidation participant object.
 * This description is supported by aem and can be displayed directly on the ui
 * @property rates This is a list of eligible descriptions of the rate codes and manage urls config keys the user is able to use
 * the list we receive is managed through AEM, so translations should be handled by them.
 * We can display these descriptions directly in the ui
 * @property canAddFriendsAndFamily Boolean value used to determine whether to expose the manage cta/link to the user
 */
@Entity
data class UserRelationshipInformationModel(
    @PrimaryKey
    val customerId: String,
    val groupCodes: List<String>,
    val groupDescription: String,
    val rates: List<QualifiedRateDetail>,
    val canAddFriendsAndFamily: Boolean
) : BaseModel(currentModelVersion = 1) {
    fun isResidenceOwner() = groupCodes.contains(RESIDENCE_OWNER)

    fun isAssociate() = groupCodes.intersect(ASSOCIATE_CODES).isNotEmpty()

    fun isHotelOwner() = groupCodes.intersect(HOTEL_OWNER_CODES).isNotEmpty()

    fun isResidenceClubMember() = groupCodes.contains(RESIDENCES_CLUB_MEMBER)

    fun isCorporatePartner() = groupCodes.contains(CORPORATE_PARTNER_CODE)
}

data class QualifiedRateDetail(
    val description: String,
    val manageRateUrlConfigKey: String?
)

private const val ASSOCIATE_GROUP_CODE = "A"
private const val ASSOCIATE_QCC_CODE = "Q"
private const val ASSOCIATE_GOLDEN_ANNIVERSARY = "G"
private const val FRANCHISEE_ASSOCIATE_GROUP_CODE = "F"
private const val FRANCHISE_MVW_ASSOCIATE_GROUP_CODE = "M"
private const val SPG_LEGACY_ALUMNI_GROUP_CODES = "S"
private const val MVW_LEGACY_ALUMNI_GROUP_CODES = "C"
private const val CLUB_LEGACY_ALUMNI_GROUP_CODES = "U"
private const val QCC_LEGACY_ALUMNI_GROUP_CODE = "R"
private const val GOLDEN_ANNIVERSARY_LEGACY_ALUMNI_GROUP_CODE = "N"
private const val HOTEL_OWNER = "O"
private const val TITANIUM_ELITE_HOTEL_OWNER = "T"
private const val MTA_ASSOCIATE_CODE = "L"
private const val MARRIOTT_PARTNER_GROUP_CODE = "P"

const val BOARD_OF_DIRECTORS_GROUP_CODE = "B"
const val MARRIOTT_FAMILY_GROUP_CODE = "J"
const val FRANCHISE_OWNER = "FO"
const val RESIDENCES_CLUB_MEMBER = "RS"
const val RESIDENCE_STATUS_ACTIVE = "ACTIVE"
const val RESIDENCE_STATUS_PENDING = "PENDING"
const val RESIDENCE_STATUS_INACTIVE = "INACTIVE"
const val HOME_ADDRESS_TYPE_CODE = "H"
const val RESIDENCE_OWNER = "RESIDENCE_OWNER"

val QRV_CODES = listOf(
    ASSOCIATE_GROUP_CODE,
    ASSOCIATE_QCC_CODE,
    ASSOCIATE_GOLDEN_ANNIVERSARY,
    FRANCHISEE_ASSOCIATE_GROUP_CODE,
    FRANCHISE_MVW_ASSOCIATE_GROUP_CODE,
    QCC_LEGACY_ALUMNI_GROUP_CODE,
    GOLDEN_ANNIVERSARY_LEGACY_ALUMNI_GROUP_CODE,
    SPG_LEGACY_ALUMNI_GROUP_CODES,
    MVW_LEGACY_ALUMNI_GROUP_CODES,
    CLUB_LEGACY_ALUMNI_GROUP_CODES,
    HOTEL_OWNER,
    TITANIUM_ELITE_HOTEL_OWNER,
    MARRIOTT_PARTNER_GROUP_CODE,
    BOARD_OF_DIRECTORS_GROUP_CODE,
    MARRIOTT_FAMILY_GROUP_CODE,
    MTA_ASSOCIATE_CODE
)

val ASSOCIATE_CODES = listOf(
    ASSOCIATE_GROUP_CODE,
    ASSOCIATE_QCC_CODE,
    ASSOCIATE_GOLDEN_ANNIVERSARY,
)

val FRANCHISEE_CODES = listOf(
    FRANCHISEE_ASSOCIATE_GROUP_CODE,
    FRANCHISE_MVW_ASSOCIATE_GROUP_CODE
)

val LEGACY_ALUMNI_CODES = listOf(
    SPG_LEGACY_ALUMNI_GROUP_CODES,
    MVW_LEGACY_ALUMNI_GROUP_CODES,
    CLUB_LEGACY_ALUMNI_GROUP_CODES,
    QCC_LEGACY_ALUMNI_GROUP_CODE,
    GOLDEN_ANNIVERSARY_LEGACY_ALUMNI_GROUP_CODE
)
val HOTEL_OWNER_CODES = listOf(
    HOTEL_OWNER,
    TITANIUM_ELITE_HOTEL_OWNER,
    FRANCHISE_OWNER
)

val MARRIOTT_PARTNER_CODES = listOf(
    MARRIOTT_PARTNER_GROUP_CODE,
    MTA_ASSOCIATE_CODE
)
