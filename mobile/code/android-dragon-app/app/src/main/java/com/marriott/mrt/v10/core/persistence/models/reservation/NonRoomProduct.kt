package com.marriott.mrt.v10.core.persistence.models.reservation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault

/**
 * This data class is used to capture non room products during the booking flow
 * Non room products can be: Rollaway bed, Crib, Bring a pet.
 */
data class NonRoomProduct(
        val id: String,
        val ordinal: Int,
        val descriptions: List<String>,
        val minimumQuantityAvailable: Int?,
        val name: String?,
        val nonRoomProductType: String,
        val nonRoomProductRate: NonRoomProductRate,
        val endDate: String?,
        val startDate: String?,
        val ratePlanCode: String?,
        val inventoryTypeCode: String
) {

    @DrawableRes
    fun getNonRoomProductIcon(): Int? {
        return NonRoomProductTypeEnum.getByInventoryTypeCode(inventoryTypeCode)?.iconResId
    }

    /**
     * Grabbing the rate that is displayed and calculated
     */
    fun getNrpRate(): RatePrice? = this.nonRoomProductRate.subTotalRate

}

/**
 * Data class to hold the information about non room product rate.
 * TODO APP-32069 revisit this with subgraph to see implications of having null rate prices maybe make an ext function that returns $0 rate price
 */
data class NonRoomProductRate(
        val freeCancellationUntil: String?,
        val cancelFee: RatePrice?,
        val fee: RatePrice?,
        val subTotalRate: RatePrice?,
        val taxes: RatePrice?,
        val grandTotal: RatePrice?
)

/**
 * Returns true of the nrps have at least one that is PET
 */
fun List<NonRoomProduct>.hasPetNRP(): Boolean = this.any {
    NonRoomProductTypeEnum.getByInventoryTypeCode(
            it.inventoryTypeCode
    ) == NonRoomProductTypeEnum.PET
}

/**
 * Returns a list of Pet NonRoomProducts
 */
fun List<NonRoomProduct>.petList(): List<NonRoomProduct> =
        filter {
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    it.inventoryTypeCode
            ) == NonRoomProductTypeEnum.PET ||
                    NonRoomProductTypeEnum.getByInventoryTypeCode(
                            it.inventoryTypeCode
                    ) == NonRoomProductTypeEnum.PET_CLEANING
        }

/**
 * Placeholder PET NRP used for display purposes
 * Note: Only thing that gets changed is the subtotal rate which holds
 * the combined pet subtotal rate
 * @param petNRPs - list of nrps that are of type pet types
 */
fun createCombinedPet(petNRPs: List<NonRoomProduct>): NonRoomProduct? {
    val totalCost = petNRPs.sumOf { it.getNrpRate()?.originValue.getOrDefault() }

    // Get the first pet in the list
    val pet = petNRPs.firstOrNull()

    return pet?.let {
        NonRoomProduct(
                id = pet.id,
                ordinal = pet.ordinal,
                descriptions = petNRPs.flatMap { it.descriptions },
                minimumQuantityAvailable = pet.minimumQuantityAvailable,
                name = pet.name,
                nonRoomProductType = pet.nonRoomProductType,
                nonRoomProductRate = NonRoomProductRate(
                        freeCancellationUntil = null,
                        cancelFee = null,
                        fee = null,
                        subTotalRate = pet.getNrpRate()?.let {
                            RatePrice(
                                    originCurrency = it.originCurrency,
                                    localCurrency = it.localCurrency,
                                    originValue = totalCost,
                                    localValue = totalCost,
                                    code = null,
                                    description = null
                            )
                        },
                        taxes = null,
                        grandTotal = null
                ),
                endDate = pet.endDate,
                startDate = pet.startDate,
                ratePlanCode = pet.ratePlanCode,
                inventoryTypeCode = pet.inventoryTypeCode
        )
    }
}

//TODO APP-32643 This might need to be nonRoomProductType instead of inventoryTypeCode

/**
 * Enum naming for the type of Non Room Products.
 * Current enums: ROLLAWAY, CRIB, PETFEE1, PETFEE2
 * NonRoomProductTypeEnums are used to distinguish NRPs based on type
 *      without referencing the unique id of each NRP
 */
enum class NonRoomProductTypeEnum(
        val inventoryTypeCode: String,
        @DrawableRes val iconResId: Int,
        @StringRes val titleResId: Int
) {
    BED(
            inventoryTypeCode = "ROLLAWAY",
            iconResId = R.drawable.ic_rollaway_bed_or_cot_10,
            titleResId = R.string.EDIT_ROOM_PREFERENCES_ROLLAWAY_BED
    ),
    CRIB(
            inventoryTypeCode = "CRIB",
            iconResId = R.drawable.ic_crib_10,
            titleResId = R.string.NON_ROOM_PRODUCT_CRIB
    ),

    /**
     * There are 2 types of Pet
     * Only one will show on the CYS screen but will be listed separately on RR SOC
     */
    PET(
            inventoryTypeCode = "PETFEE1",
            iconResId = R.drawable.ic_pet_friendly_10,
            titleResId = R.string.NON_ROOM_PRODUCT_PET
    ),
    PET_CLEANING(
            inventoryTypeCode = "PETFEE2",
            iconResId = R.drawable.ic_pet_friendly_10,
            titleResId = R.string.NON_ROOM_PRODUCT_PET
    );

    companion object {
        fun getByInventoryTypeCode(
                inventoryTypeCode: String?
        ): NonRoomProductTypeEnum? = entries.firstOrNull { nonRoomProductType ->
            nonRoomProductType.inventoryTypeCode == inventoryTypeCode
        }

        /**
         * nrpMutualSets is used to contain all the possible mutual exclusions
         */
        private val nrpMutualSets = setOf(setOf(BED, CRIB))

        fun hasIncompatibleNRPs(nrpList: List<NonRoomProduct>): Boolean {
            val selectedNRPs = nrpList.map {
                NonRoomProductTypeEnum.getByInventoryTypeCode(
                        it.inventoryTypeCode
                )
            }.toSet()

            return nrpMutualSets.any { selectedNRPs.containsAll(it) }
        }

        fun getPetNRPs(): List<NonRoomProductTypeEnum> = listOf(PET, PET_CLEANING)
        fun getNonPetNRPs(): List<NonRoomProductTypeEnum> = listOf(CRIB, BED)
    }
}
