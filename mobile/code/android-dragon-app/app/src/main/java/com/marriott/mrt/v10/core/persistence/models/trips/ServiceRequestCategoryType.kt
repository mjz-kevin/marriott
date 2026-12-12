package com.marriott.mrt.v10.core.persistence.models.trips

import android.content.res.Resources
import androidx.annotation.DrawableRes
import com.marriott.mrt.R

/**
 * Enum class defining the service request categories and sub categories
 */
enum class ServiceRequestCategoryType(
        val code: String,
        @DrawableRes val iconResourceId: Int
) {
    //Request Additional

    //Towels
    TOWELS_CATEGORY("1.TOW", R.drawable.ic_extra_towels_10),
    BATH_TOWEL_SUB_CATEGORY("2.BAT", R.drawable.ic_bath_towel_10),
    HAND_TOWEL_SUB_CATEGORY("2.HAT", R.drawable.ic_hand_towels_10),
    WASH_CLOTH_TOWEL_SUB_CATEGORY("2.WAC", R.drawable.ic_washcloth_10),
    BATH_MAT_TOWEL_SUB_CATEGORY("2.BAM", R.drawable.ic_bath_mat_10),
    ROBE_TOWEL_SUB_CATEGORY("2.ROB", R.drawable.ic_robe_10),

    //Bedding and Pillow
    BEDDING_AND_PILLOW_CATEGORY("1.BAP", R.drawable.ic_blanket_10),
    FEATHER_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY("2.FEP", R.drawable.ic_feather_pillow_10),
    FOAM_PILLOW_BEDDING_AND_PILLOW_SUB_CATEGORY("2.FOP", R.drawable.ic_foam_pillow_10),
    BLANKET_BEDDING_AND_PILLOW_SUB_CATEGORY("2.BLA", R.drawable.ic_blanket_10),
    SHEET_SET_BEDDING_AND_PILLOW_SUB_CATEGORY("2.SHS", R.drawable.ic_sheet_set_10),

    //Bath Amenities
    BATH_AMENITIES_CATEGORY("1.BAA", R.drawable.ic_body_wash_10),
    BATH_SALT_BATH_AMENITIES_SUB_CATEGORY("2.BSA", R.drawable.ic_bath_salt_10),
    BODY_LOTION_BATH_AMENITIES_SUB_CATEGORY("2.BOL", R.drawable.ic_body_lotion_10),
    BODY_WASH_BATH_AMENITIES_SUB_CATEGORY("2.BOW", R.drawable.ic_body_wash_10),
    COMB_BATH_AMENITIES_SUB_CATEGORY("2.COM", R.drawable.ic_comb_10),
    CONDITIONER_BATH_AMENITIES_SUB_CATEGORY("2.CON", R.drawable.ic_conditioner_10),
    COTTON_ROUNDS_BATH_AMENITIES_SUB_CATEGORY("2.CRO", R.drawable.ic_cotton_rounds_10),
    COTTON_SWABS_BATH_AMENITIES_SUB_CATEGORY("2.CSW", R.drawable.ic_cotton_swabs_10),
    DENTAL_KIT_BATH_AMENITIES_SUB_CATEGORY("2.DEK", R.drawable.ic_dental_kit_10),
    EMERY_BOARD_BATH_AMENITIES_SUB_CATEGORY("2.EBO", R.drawable.ic_emery_board_10),
    FACE_WASH_BATH_AMENITIES_SUB_CATEGORY("2.FCL", R.drawable.ic_face_wash_10),
    HAIR_GEL_BATH_AMENITIES_SUB_CATEGORY("2.HGE", R.drawable.ic_hair_gel_10),
    HAIRBRUSH_BATH_AMENITIES_SUB_CATEGORY("2.HBR", R.drawable.ic_hairbrush_10),
    LOOFAH_BATH_AMENITIES_SUB_CATEGORY("2.LFH", R.drawable.ic_loofah_10),
    MAKEUP_REMOVER_BATH_AMENITIES_SUB_CATEGORY("2.MRW", R.drawable.ic_makeup_remover_10),
    MOUTHWASH_BATH_AMENITIES_SUB_CATEGORY("2.MWA", R.drawable.ic_mouthwash_10),
    NAIL_POLISH_REMOVER_BATH_AMENITIES_SUB_CATEGORY("2.NPR", R.drawable.ic_nail_polish_remover_10),
    RAZOR_BATH_AMENITIES_SUB_CATEGORY("2.RAZ", R.drawable.ic_razor_10),
    SEWING_KIT_BATH_AMENITIES_SUB_CATEGORY("2.SKI", R.drawable.ic_sewing_kit_10),
    SHAMPOO_BATH_AMENITIES_SUB_CATEGORY("2.SHA", R.drawable.ic_shampoo_10),
    SHAVING_CREAM_BATH_AMENITIES_SUB_CATEGORY("2.SCR", R.drawable.ic_shaving_cream_10),
    SHAVING_KIT_BATH_AMENITIES_SUB_CATEGORY("2.SHK", R.drawable.ic_shaving_kit_10),
    SHOE_SHINE_BATH_AMENITIES_SUB_CATEGORY("2.SPO", R.drawable.ic_shoe_shine_10),
    SHOWER_CAP_BATH_AMENITIES_SUB_CATEGORY("2.SHC", R.drawable.ic_shower_cap_10),
    SOAP_BATH_AMENITIES_SUB_CATEGORY("2.SOA", R.drawable.ic_soap_10),
    STAIN_REMOVER_BATH_AMENITIES_SUB_CATEGORY("2.SRE", R.drawable.ic_stain_remover_10),
    TOOTHBRUSH_BATH_AMENITIES_SUB_CATEGORY("2.TBR", R.drawable.ic_toothbrush_10),
    TOOTHPASTE_BATH_AMENITIES_SUB_CATEGORY("2.TPA", R.drawable.ic_toothpaste_10),
    VANITY_BATH_AMENITIES_SUB_CATEGORY("2.VAN", R.drawable.ic_vanity_kit_10),

    //Room Amenities
    ROOM_AMENITIES_CATEGORY("1.ROA", R.drawable.ic_hangers_10),
    POWER_ADAPTER_SET_ROOM_AMENITIES_SUB_CATEGORY("2.POA", R.drawable.ic_power_supply_10),
    MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY("2.MIR", R.drawable.ic_mini_bar_10),
    TEA_COFFEE_REPLENISHMENT_ROOM_AMENITIES_SUB_CATEGORY("2.TCA", R.drawable.ic_breakfast_10),
    HANGERS_ROOM_AMENITIES_SUB_CATEGORY("2.HAA", R.drawable.ic_hangers_10),
    SLIPPERS_ROOM_AMENITIES_SUB_CATEGORY("2.SLA", R.drawable.ic_slippers_10),
    BATHROBE_ROOM_AMENITIES_SUB_CATEGORY("2.BTA", R.drawable.ic_robe_10),
    HYPERICE_KIT_ROOM_AMENITIES_SUB_CATEGORY("2.HYK", R.drawable.ic_hyperice_kit_10),
    BALA_KIT_ROOM_AMENITIES_SUB_CATEGORY("2.BAK", R.drawable.ic_bala_kit_10),

    //Request Services
    HOUSEKEEPING_CATEGORY("1.HOU", R.drawable.ic_house_keeping_10),
    VALET_CATEGORY("1.VAL", R.drawable.ic_valet_10),
    LUGGAGE_CATEGORY("1.LUA", R.drawable.ic_luggage_10),

    //Wake-Up Call
    WAKEUP_CALL_CATEGORY("1.WUC", R.drawable.ic_wake_up_call_10),
    SET_TIME_SUB_CATEGORY("2.WAU", R.drawable.ic_wake_up_call_10),

    //Laundry/Dry Cleaning
    LAUNDRY_DRY_CLEANING_CATEGORY("1.LDC", R.drawable.ic_laundry_services_10),
    LAUNDRY_DRY_CLEANING_SUB_CATEGORY("2.LAP", R.drawable.ic_laundry_services_10),

    //Crib Delivery
    CRIB_DELIVERY_CATEGORY("1.CRB", R.drawable.ic_crib_10),
    CRIB_DELIVERY_SUB_CATEGORY("2.CRD", R.drawable.ic_crib_10),

    //Show Shine
    SHOE_SHINE_CATEGORY("1.SHS", R.drawable.ic_shoe_shine_10),
    SHOE_SHINE_SUB_CATEGORY("2.SSS", R.drawable.ic_shoe_shine_10),

    //Chat Category
    //Added this here to avoid chat service type getting filtered out in the builder
    GUEST_CHAT_SERVICE_CATEGORY("1.AES", R.drawable.ic_chat_with_us_10);

    companion object {
        /**
         * Returns the category type with a matching code else null
         */
        internal fun getServiceCategoryType(code: String): ServiceRequestCategoryType? =
                entries.firstOrNull { it.code == code }

        /**
         * Returns the category icon with a matching code else 0
         */
        internal fun getServiceCategoryTypeIconResource(code: String): Int =
                entries.firstOrNull { it.code == code }?.iconResourceId ?: Resources.ID_NULL
    }
}
