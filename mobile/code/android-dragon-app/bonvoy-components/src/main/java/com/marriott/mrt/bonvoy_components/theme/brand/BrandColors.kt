package com.marriott.mrt.bonvoy_components.theme.brand

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors.base_10

/**
 * Brand Role colors. Only place colors in here if the colors shift
 * when toggling between light and dark mode.
 *
 * Default Data is light mode.
 */
// Light Theme
data class BrandColors(
    val brandAC: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ar_primary_button_light,
        icon = StaticBrandColors.brand_ar_icon_light,
        textLink = StaticBrandColors.brand_ar_text_link_light,
        background = StaticBrandColors.brand_ar_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandAloft: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_al_primary_button_light,
        icon = StaticBrandColors.brand_al_icon_light,
        textLink = StaticBrandColors.brand_al_text_link_light,
        background = StaticBrandColors.brand_al_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandAutograph: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ak_primary_button_light,
        icon = StaticBrandColors.brand_ak_icon_light,
        textLink = StaticBrandColors.brand_ak_text_link_light,
        background = StaticBrandColors.brand_ak_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandBvlgari: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_bg_primary_button_light,
        icon = StaticBrandColors.brand_bg_icon_light,
        textLink = StaticBrandColors.brand_bg_text_link_light,
        background = StaticBrandColors.brand_bg_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandCityExpress: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_xe_primary_button_light,
        icon = StaticBrandColors.brand_xe_icon_light,
        textLink = StaticBrandColors.brand_xe_text_link_light,
        background = StaticBrandColors.brand_xe_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandCourtyard: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_cy_primary_button_light,
        icon = StaticBrandColors.brand_cy_icon_light,
        textLink = StaticBrandColors.brand_cy_text_link_light,
        background = StaticBrandColors.brand_cy_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandDelta: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_de_primary_button_light,
        icon = StaticBrandColors.brand_de_icon_light,
        textLink = StaticBrandColors.brand_de_text_link_light,
        background = StaticBrandColors.brand_de_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandDesignHotels: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ds_primary_button_light,
        icon = StaticBrandColors.brand_ds_icon_light,
        textLink = StaticBrandColors.brand_ds_text_link_light,
        background = StaticBrandColors.brand_ds_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandEdition: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_eb_primary_button_light,
        icon = StaticBrandColors.brand_eb_icon_light,
        textLink = StaticBrandColors.brand_eb_text_link_light,
        background = StaticBrandColors.brand_eb_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandElement: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_el_primary_button_light,
        icon = StaticBrandColors.brand_el_icon_light,
        textLink = StaticBrandColors.brand_el_text_link_light,
        background = StaticBrandColors.brand_el_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandFairfield: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_fi_primary_button_light,
        icon = StaticBrandColors.brand_fi_icon_light,
        textLink = StaticBrandColors.brand_fi_text_link_light,
        background = StaticBrandColors.brand_fi_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandFourPoints: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_fp_primary_button_light,
        icon = StaticBrandColors.brand_fp_icon_light,
        textLink = StaticBrandColors.brand_fp_text_link_light,
        background = StaticBrandColors.brand_fp_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandGaylord: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ge_primary_button_light,
        icon = StaticBrandColors.brand_ge_icon_light,
        textLink = StaticBrandColors.brand_ge_text_link_light,
        background = StaticBrandColors.brand_ge_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandHomesAndVillas: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_hv_primary_button_light,
        icon = StaticBrandColors.brand_hv_icon_light,
        textLink = StaticBrandColors.brand_hv_text_link_light,
        background = StaticBrandColors.brand_hv_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandJw: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_jw_primary_button_light,
        icon = StaticBrandColors.brand_jw_icon_light,
        textLink = StaticBrandColors.brand_jw_text_link_light,
        background = StaticBrandColors.brand_jw_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandLemeridien: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_md_primary_button_light,
        icon = StaticBrandColors.brand_md_icon_light,
        textLink = StaticBrandColors.brand_md_text_link_light,
        background = StaticBrandColors.brand_md_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandMarriottExecutiveApartment: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_er_primary_button_light,
        icon = StaticBrandColors.brand_er_icon_light,
        textLink = StaticBrandColors.brand_er_text_link_light,
        background = StaticBrandColors.brand_er_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandMarriottHotels: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_mc_primary_button_light,
        icon = StaticBrandColors.brand_mc_icon_light,
        textLink = StaticBrandColors.brand_mc_text_link_light,
        background = StaticBrandColors.brand_mc_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandMarriottVacationClub: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_mv_primary_button_light,
        icon = StaticBrandColors.brand_mv_icon_light,
        textLink = StaticBrandColors.brand_mv_text_link_light,
        background = StaticBrandColors.brand_mv_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandMoxy: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ox_primary_button_light,
        icon = StaticBrandColors.brand_ox_icon_light,
        textLink = StaticBrandColors.brand_ox_text_link_light,
        background = StaticBrandColors.brand_ox_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandProtea: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_pr_primary_button_light,
        icon = StaticBrandColors.brand_pr_icon_light,
        textLink = StaticBrandColors.brand_pr_text_link_light,
        background = StaticBrandColors.brand_pr_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandRenaissance: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_rn_primary_button_light,
        icon = StaticBrandColors.brand_rn_icon_light,
        textLink = StaticBrandColors.brand_rn_text_link_light,
        background = StaticBrandColors.brand_rn_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandResidenceInn: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ri_primary_button_light,
        icon = StaticBrandColors.brand_ri_icon_light,
        textLink = StaticBrandColors.brand_ri_text_link_light,
        background = StaticBrandColors.brand_ri_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandSheraton: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_si_primary_button_light,
        icon = StaticBrandColors.brand_si_icon_light,
        textLink = StaticBrandColors.brand_si_text_link_light,
        background = StaticBrandColors.brand_si_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandSheratonVacation: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_sv_primary_button_light,
        icon = StaticBrandColors.brand_sv_icon_light,
        textLink = StaticBrandColors.brand_sv_text_link_light,
        background = StaticBrandColors.brand_sv_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandSpringhillSuites: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_sh_primary_button_light,
        icon = StaticBrandColors.brand_sh_icon_light,
        textLink = StaticBrandColors.brand_sh_text_link_light,
        background = StaticBrandColors.brand_sh_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandStudioRes: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_rs_primary_button_light,
        icon = StaticBrandColors.brand_rs_icon_light,
        textLink = StaticBrandColors.brand_rs_text_link_light,
        background = StaticBrandColors.brand_rs_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
    val brandStRegis: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_xr_primary_button_light,
        icon = StaticBrandColors.brand_xr_icon_light,
        textLink = StaticBrandColors.brand_xr_text_link_light,
        background = StaticBrandColors.brand_xr_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandTheRitzCarlton: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_rz_primary_button_light,
        icon = StaticBrandColors.brand_rz_icon_light,
        textLink = StaticBrandColors.brand_rz_text_link_light,
        background = StaticBrandColors.brand_rz_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandTheLuxuryCollection: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_lc_primary_button_light,
        icon = StaticBrandColors.brand_lc_icon_light,
        textLink = StaticBrandColors.brand_lc_text_link_light,
        background = StaticBrandColors.brand_lc_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandTowneplaceSuites: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ts_primary_button_light,
        icon = StaticBrandColors.brand_ts_icon_light,
        textLink = StaticBrandColors.brand_ts_text_link_light,
        background = StaticBrandColors.brand_ts_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandTributePortfolio: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_tx_primary_button_light,
        icon = StaticBrandColors.brand_tx_icon_light,
        textLink = StaticBrandColors.brand_tx_text_link_light,
        background = StaticBrandColors.brand_tx_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandWHotels: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_wh_primary_button_light,
        icon = StaticBrandColors.brand_wh_icon_light,
        textLink = StaticBrandColors.brand_wh_text_link_light,
        background = StaticBrandColors.brand_wh_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandWestin: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_wi_primary_button_light,
        icon = StaticBrandColors.brand_wi_icon_light,
        textLink = StaticBrandColors.brand_wi_text_link_light,
        background = StaticBrandColors.brand_wi_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandWestinVacation: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_wv_primary_button_light,
        icon = StaticBrandColors.brand_wv_icon_light,
        textLink = StaticBrandColors.brand_wv_text_link_light,
        background = StaticBrandColors.brand_wv_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandMax: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_mg_primary_button_light,
        icon = StaticBrandColors.brand_mg_icon_light,
        textLink = StaticBrandColors.brand_mg_text_link_light,
        background = StaticBrandColors.brand_mg_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandApartmentsMarriottBonvoy: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_ba_primary_button_light,
        icon = StaticBrandColors.brand_ba_icon_light,
        textLink = StaticBrandColors.brand_ba_text_link_light,
        background = StaticBrandColors.brand_ba_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandFourPointsExpressSheraton: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_xf_primary_button_light,
        icon = StaticBrandColors.brand_xf_icon_light,
        textLink = StaticBrandColors.brand_xf_text_link_light,
        background = StaticBrandColors.brand_xf_background_light,
        action = StaticBonvoyColors.brand_action_dark,
    ),
    val brandSonder: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_sn_primary_button_light,
        icon = StaticBrandColors.brand_sn_icon_light,
        textLink = StaticBrandColors.brand_sn_text_link_light,
        background = StaticBrandColors.brand_sn_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
    val brandFallback: BrandColorPack = BrandColorPack(
        primaryButton = StaticBonvoyColors.action_background_light,
        icon = StaticBonvoyColors.icon_default_light,
        textLink = StaticBonvoyColors.icon_decorative_light,
        background = StaticBonvoyColors.content_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
    val brandOutdoorProject: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_oc_primary_button_light,
        icon = StaticBrandColors.brand_oc_icon_light,
        textLink = StaticBrandColors.brand_oc_text_link_light,
        background = StaticBrandColors.brand_oc_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
    val brandSeries: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_se_primary_button_light,
        icon = StaticBrandColors.brand_se_icon_light,
        textLink = StaticBrandColors.brand_se_text_link_light,
        background = StaticBrandColors.brand_se_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
    val brandCitizenM: BrandColorPack = BrandColorPack(
        primaryButton = StaticBrandColors.brand_cm_primary_button_light,
        icon = StaticBrandColors.brand_cm_icon_light,
        textLink = StaticBrandColors.brand_cm_text_link_light,
        background = StaticBrandColors.brand_cm_background_light,
        action = StaticBonvoyColors.brand_action_dark
    ),
)

internal val BRAND_LIGHT_COLORS by lazy {
    BrandColors()
}

internal val BRAND_DARK_COLORS by lazy {
    BrandColors(
        brandAC = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ar_primary_button_dark,
            icon = StaticBrandColors.brand_ar_icon_dark,
            textLink = StaticBrandColors.brand_ar_text_link_dark,
            background = StaticBrandColors.brand_ar_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandAloft = BrandColorPack(
            primaryButton = StaticBrandColors.brand_al_primary_button_dark,
            icon = StaticBrandColors.brand_al_icon_dark,
            textLink = StaticBrandColors.brand_al_text_link_dark,
            background = StaticBrandColors.brand_al_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandAutograph = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ak_primary_button_dark,
            icon = StaticBrandColors.brand_ak_icon_dark,
            textLink = StaticBrandColors.brand_ak_text_link_dark,
            background = StaticBrandColors.brand_ak_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandBvlgari = BrandColorPack(
            primaryButton = StaticBrandColors.brand_bg_primary_button_dark,
            icon = StaticBrandColors.brand_bg_icon_dark,
            textLink = StaticBrandColors.brand_bg_text_link_dark,
            background = StaticBrandColors.brand_bg_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandCityExpress = BrandColorPack(
            primaryButton = StaticBrandColors.brand_xe_primary_button_dark,
            icon = StaticBrandColors.brand_xe_icon_dark,
            textLink = StaticBrandColors.brand_xe_text_link_dark,
            background = StaticBrandColors.brand_xe_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandCourtyard = BrandColorPack(
            primaryButton = StaticBrandColors.brand_cy_primary_button_dark,
            icon = StaticBrandColors.brand_cy_icon_dark,
            textLink = StaticBrandColors.brand_cy_text_link_dark,
            background = StaticBrandColors.brand_cy_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandDelta = BrandColorPack(
            primaryButton = StaticBrandColors.brand_de_primary_button_dark,
            icon = StaticBrandColors.brand_de_icon_dark,
            textLink = StaticBrandColors.brand_de_text_link_dark,
            background = StaticBrandColors.brand_de_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandDesignHotels = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ds_primary_button_dark,
            icon = StaticBrandColors.brand_ds_icon_dark,
            textLink = StaticBrandColors.brand_ds_text_link_dark,
            background = StaticBrandColors.brand_ds_background_dark,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandEdition = BrandColorPack(
            primaryButton = StaticBrandColors.brand_eb_primary_button_dark,
            icon = StaticBrandColors.brand_eb_icon_dark,
            textLink = StaticBrandColors.brand_eb_text_link_dark,
            background = StaticBrandColors.brand_eb_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandElement = BrandColorPack(
            primaryButton = StaticBrandColors.brand_el_primary_button_dark,
            icon = StaticBrandColors.brand_el_icon_dark,
            textLink = StaticBrandColors.brand_el_text_link_dark,
            background = StaticBrandColors.brand_el_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandFairfield = BrandColorPack(
            primaryButton = StaticBrandColors.brand_fi_primary_button_dark,
            icon = StaticBrandColors.brand_fi_icon_dark,
            textLink = StaticBrandColors.brand_fi_text_link_dark,
            background = StaticBrandColors.brand_fi_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandFourPoints = BrandColorPack(
            primaryButton = StaticBrandColors.brand_fp_primary_button_dark,
            icon = StaticBrandColors.brand_fp_icon_dark,
            textLink = StaticBrandColors.brand_fp_text_link_dark,
            background = StaticBrandColors.brand_fp_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandGaylord = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ge_primary_button_dark,
            icon = StaticBrandColors.brand_ge_icon_dark,
            textLink = StaticBrandColors.brand_ge_text_link_dark,
            background = StaticBrandColors.brand_ge_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandHomesAndVillas = BrandColorPack(
            primaryButton = StaticBrandColors.brand_hv_primary_button_dark,
            icon = StaticBrandColors.brand_hv_icon_dark,
            textLink = StaticBrandColors.brand_hv_text_link_dark,
            background = StaticBrandColors.brand_hv_background_dark,
            action = StaticBonvoyColors.brand_action_dark,
        ),
        brandJw = BrandColorPack(
            primaryButton = StaticBrandColors.brand_jw_primary_button_dark,
            icon = StaticBrandColors.brand_jw_icon_dark,
            textLink = StaticBrandColors.brand_jw_text_link_dark,
            background = StaticBrandColors.brand_jw_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandLemeridien = BrandColorPack(
            primaryButton = StaticBrandColors.brand_md_primary_button_dark,
            icon = StaticBrandColors.brand_md_icon_dark,
            textLink = StaticBrandColors.brand_md_text_link_dark,
            background = StaticBrandColors.brand_md_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandMarriottExecutiveApartment = BrandColorPack(
            primaryButton = StaticBrandColors.brand_er_primary_button_dark,
            icon = StaticBrandColors.brand_er_icon_dark,
            textLink = StaticBrandColors.brand_er_text_link_dark,
            background = StaticBrandColors.brand_er_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandMarriottHotels = BrandColorPack(
            primaryButton = StaticBrandColors.brand_mc_primary_button_dark,
            icon = StaticBrandColors.brand_mc_icon_dark,
            textLink = StaticBrandColors.brand_mc_text_link_dark,
            background = StaticBrandColors.brand_mc_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandMarriottVacationClub = BrandColorPack(
            primaryButton = StaticBrandColors.brand_mv_primary_button_dark,
            icon = StaticBrandColors.brand_mv_icon_dark,
            textLink = StaticBrandColors.brand_mv_text_link_dark,
            background = StaticBrandColors.brand_mv_background_dark,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandMoxy = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ox_primary_button_dark,
            icon = StaticBrandColors.brand_ox_icon_dark,
            textLink = StaticBrandColors.brand_ox_text_link_dark,
            background = StaticBrandColors.brand_ox_background_dark,
            action = StaticBonvoyColors.brand_action_dark,
        ),
        brandProtea = BrandColorPack(
            primaryButton = StaticBrandColors.brand_pr_primary_button_dark,
            icon = StaticBrandColors.brand_pr_icon_dark,
            textLink = StaticBrandColors.brand_pr_text_link_dark,
            background = StaticBrandColors.brand_pr_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandRenaissance = BrandColorPack(
            primaryButton = StaticBrandColors.brand_rn_primary_button_dark,
            icon = StaticBrandColors.brand_rn_icon_dark,
            textLink = StaticBrandColors.brand_rn_text_link_dark,
            background = StaticBrandColors.brand_rn_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandResidenceInn = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ri_primary_button_dark,
            icon = StaticBrandColors.brand_ri_icon_dark,
            textLink = StaticBrandColors.brand_ri_text_link_dark,
            background = StaticBrandColors.brand_ri_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandSheraton = BrandColorPack(
            primaryButton = StaticBrandColors.brand_si_primary_button_dark,
            icon = StaticBrandColors.brand_si_icon_dark,
            textLink = StaticBrandColors.brand_si_text_link_dark,
            background = StaticBrandColors.brand_si_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandSpringhillSuites = BrandColorPack(
            primaryButton = StaticBrandColors.brand_sh_primary_button_dark,
            icon = StaticBrandColors.brand_sh_icon_dark,
            textLink = StaticBrandColors.brand_sh_text_link_dark,
            background = StaticBrandColors.brand_sh_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandStudioRes = BrandColorPack(
            primaryButton = StaticBrandColors.brand_rs_primary_button_dark,
            icon = StaticBrandColors.brand_rs_icon_dark,
            textLink = StaticBrandColors.brand_rs_text_link_dark,
            background = StaticBrandColors.brand_rs_background_dark,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandStRegis = BrandColorPack(
            primaryButton = StaticBrandColors.brand_xr_primary_button_dark,
            icon = StaticBrandColors.brand_xr_icon_dark,
            textLink = StaticBrandColors.brand_xr_text_link_dark,
            background = StaticBrandColors.brand_xr_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandTheRitzCarlton = BrandColorPack(
            primaryButton = StaticBrandColors.brand_rz_primary_button_dark,
            icon = StaticBrandColors.brand_rz_icon_dark,
            textLink = StaticBrandColors.brand_rz_text_link_dark,
            background = StaticBrandColors.brand_rz_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandTheLuxuryCollection = BrandColorPack(
            primaryButton = StaticBrandColors.brand_lc_primary_button_dark,
            icon = StaticBrandColors.brand_lc_icon_dark,
            textLink = StaticBrandColors.brand_lc_text_link_dark,
            background = StaticBrandColors.brand_lc_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandTowneplaceSuites = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ts_primary_button_dark,
            icon = StaticBrandColors.brand_ts_icon_dark,
            textLink = StaticBrandColors.brand_ts_text_link_dark,
            background = StaticBrandColors.brand_ts_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandTributePortfolio = BrandColorPack(
            primaryButton = StaticBrandColors.brand_tx_primary_button_dark,
            icon = StaticBrandColors.brand_tx_icon_dark,
            textLink = StaticBrandColors.brand_tx_text_link_dark,
            background = StaticBrandColors.brand_tx_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandWHotels = BrandColorPack(
            primaryButton = StaticBrandColors.brand_wh_primary_button_dark,
            icon = StaticBrandColors.brand_wh_icon_dark,
            textLink = StaticBrandColors.brand_wh_text_link_dark,
            background = StaticBrandColors.brand_wh_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandWestin = BrandColorPack(
            primaryButton = StaticBrandColors.brand_wi_primary_button_dark,
            icon = StaticBrandColors.brand_wi_icon_dark,
            textLink = StaticBrandColors.brand_wi_text_link_dark,
            background = StaticBrandColors.brand_wi_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandMax = BrandColorPack(
            primaryButton = StaticBrandColors.brand_mg_primary_button_dark,
            icon = StaticBrandColors.brand_mg_icon_dark,
            textLink = StaticBrandColors.brand_mg_text_link_dark,
            background = StaticBrandColors.brand_mg_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandApartmentsMarriottBonvoy = BrandColorPack(
            primaryButton = StaticBrandColors.brand_ba_primary_button_dark,
            icon = StaticBrandColors.brand_ba_icon_dark,
            textLink = StaticBrandColors.brand_ba_text_link_dark,
            background = StaticBrandColors.brand_ba_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandFourPointsExpressSheraton = BrandColorPack(
            primaryButton = StaticBrandColors.brand_xf_primary_button_dark,
            icon = StaticBrandColors.brand_xf_icon_dark,
            textLink = StaticBrandColors.brand_xf_text_link_dark,
            background = StaticBrandColors.brand_xf_background_dark,
            action = StaticBonvoyColors.brand_action_light,
        ),
        brandSonder = BrandColorPack(
            primaryButton = StaticBrandColors.brand_sn_primary_button_dark,
            icon = StaticBrandColors.brand_sn_icon_dark,
            textLink = StaticBrandColors.brand_sn_text_link_dark,
            background = StaticBrandColors.brand_sn_background_dark,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandFallback = BrandColorPack(
            primaryButton = StaticBonvoyColors.action_background_dark,
            icon = StaticBonvoyColors.icon_default_dark,
            textLink = StaticBonvoyColors.icon_decorative_dark,
            background = StaticBonvoyColors.content_background_light,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandOutdoorProject = BrandColorPack(
            primaryButton = StaticBrandColors.brand_oc_primary_button_dark,
            icon = StaticBrandColors.brand_oc_icon_dark,
            textLink = StaticBrandColors.brand_oc_text_link_dark,
            background = StaticBrandColors.brand_oc_background_dark,
            action = StaticBonvoyColors.brand_action_light
        ),
        brandSeries = BrandColorPack(
            primaryButton = StaticBrandColors.brand_se_primary_button_dark,
            icon = StaticBrandColors.brand_se_icon_dark,
            textLink = StaticBrandColors.brand_se_text_link_dark,
            background = StaticBrandColors.brand_se_background_dark,
            action = StaticBonvoyColors.brand_action_light
        )

    )
}

/**
 * Bonvoy Loyalty colors that are static. Place colors here when you are
 * defining the raw color resource or don't want the color associate
 * with the definition to shift between light and dark mode.
 *
 * Often times colors placed here are used as references in the data class colors.
 */
@Suppress("unused")
object StaticBrandColors {
    /**
     * ac
     **/
    private val ar_10 = Color(0xFF656B71)
    private val ar_20 = Color(0xFFA1917D)
    private val ar_30 = Color(0xFFC1B6A9)
    private val ar_40 = Color(0xFF80694C)

    val brand_ar_primary_button_light = ar_10
    val brand_ar_primary_button_dark = ar_30
    val brand_ar_icon_light = ar_10
    val brand_ar_icon_dark = ar_30
    val brand_ar_text_link_light = ar_40
    val brand_ar_text_link_dark = ar_30
    val brand_ar_background_light = ar_10
    val brand_ar_background_dark = ar_10

    // ---------- al (Aloft) ----------
    private val al_10 = Color(0xFF123538)
    private val al_20 = Color(0xFF446DEC)
    private val al_30 = Color(0xFF95D4E9)

    val brand_al_primary_button_light = al_10
    val brand_al_primary_button_dark = al_30
    val brand_al_icon_light = al_20
    val brand_al_icon_dark = al_30
    val brand_al_text_link_light = al_10
    val brand_al_text_link_dark = al_30
    val brand_al_background_light = al_10
    val brand_al_background_dark = al_10

    /**
     * autograph
     **/
    private val ak_10 = Color(0xFF37323E)
    private val ak_20 = Color(0xFF726B71)
    private val ak_30 = Color(0xFF8ED3E7)
    private val ak_40 = Color(0xFF3596B1)
    private val ak_50 = Color(0xFF197690)
    private val ak_60 = Color(0xFFFFFFFF)

    val brand_ak_primary_button_light = ak_20
    val brand_ak_primary_button_dark = ak_30
    val brand_ak_icon_light = ak_40
    val brand_ak_icon_dark = ak_30
    val brand_ak_text_link_light = ak_50
    val brand_ak_text_link_dark = ak_60
    val brand_ak_background_light = ak_10
    val brand_ak_background_dark = ak_10

    // ---------- bg (Bvlgari) ----------
    private val bg_10 = Color(0xFF000000)
    private val bg_20 = Color(0xFFE9D7C6)
    private val bg_40 = Color(0xFFF0EDE8)
    private val bg_60 = Color(0xFFFFFFFF)

    val brand_bg_primary_button_light = bg_10
    val brand_bg_primary_button_dark = bg_20
    val brand_bg_icon_light = bg_10
    val brand_bg_icon_dark = bg_20
    val brand_bg_text_link_light = bg_10
    val brand_bg_text_link_dark = bg_20
    val brand_bg_background_light = base_10
    val brand_bg_background_dark = base_10

    // ---------- xe (City Express) ----------
    private val xe_10 = Color(0xFF024DA1)
    private val xe_20 = Color(0xFFFFDD00)
    private val xe_30 = Color(0xFF0072D2)
    private val xe_40 = Color(0xFFF26A44)

    val brand_xe_primary_button_light = xe_10
    val brand_xe_primary_button_dark = xe_20
    val brand_xe_icon_light = xe_40
    val brand_xe_icon_dark = xe_20
    val brand_xe_text_link_light = xe_10
    val brand_xe_text_link_dark = xe_20
    val brand_xe_background_light = xe_10
    val brand_xe_background_dark = xe_10

    // ---------- cy (Courtyard) ----------
    private val cy_10 = Color(0xFF555759)
    private val cy_20 = Color(0xFFA66914)
    private val cy_30 = Color(0xFFDD9C28)

    val brand_cy_primary_button_light = cy_20
    val brand_cy_primary_button_dark = cy_30
    val brand_cy_icon_light = cy_20
    val brand_cy_icon_dark = cy_30
    val brand_cy_text_link_light = cy_20
    val brand_cy_text_link_dark = cy_30
    val brand_cy_background_light = cy_10
    val brand_cy_background_dark = cy_10

    /**
     * delta
     **/
    private val de_10 = Color(0xFF11159C)
    private val de_20 = Color(0xFF141C4C)
    private val de_30 = Color(0xFFB1D9E0)

    val brand_de_primary_button_light = de_20
    val brand_de_primary_button_dark = de_30
    val brand_de_icon_light = de_10
    val brand_de_icon_dark = de_30
    val brand_de_text_link_light = de_10
    val brand_de_text_link_dark = de_30
    val brand_de_background_light = de_20
    val brand_de_background_dark = de_20

    /**
     * design hotels
     **/
    private val ds_30 = Color(0xFFFFFFFF)
    private val ds_50 = Color(0xFF1C1C1C)

    val brand_ds_primary_button_light = ds_50
    val brand_ds_primary_button_dark = ds_30
    val brand_ds_icon_light = ds_50
    val brand_ds_icon_dark = ds_30
    val brand_ds_text_link_light = ds_50
    val brand_ds_text_link_dark = ds_30
    val brand_ds_background_light = ds_50
    val brand_ds_background_dark = ds_50

    /**
     * edition
     **/
    private val eb_10 = Color(0xFF939598)
    private val eb_20 = Color(0xFFBBBCBC)
    private val eb_30 = Color(0xFFFFFFFF)
    private val eb_50 = Color(0xFF1C1C1C)

    val brand_eb_primary_button_light = eb_50
    val brand_eb_primary_button_dark = eb_30
    val brand_eb_icon_light = eb_10
    val brand_eb_icon_dark = eb_20
    val brand_eb_text_link_light = eb_50
    val brand_eb_text_link_dark = eb_30
    val brand_eb_background_light = eb_50
    val brand_eb_background_dark = eb_50

    /**
     * element
     **/
    private val el_20 = Color(0xFF017A93)
    private val el_30 = Color(0xFF3B7E28)
    private val el_40 = Color(0xFF58AA40)
    private val el_60 = Color(0xFFFFFFFF)
    private val el_80 = Color(0xFF1C1C1C)

    val brand_el_primary_button_light = el_20
    val brand_el_primary_button_dark = el_60
    val brand_el_icon_light = el_30
    val brand_el_icon_dark = el_40
    val brand_el_text_link_light = el_20
    val brand_el_text_link_dark = el_60
    val brand_el_background_light = el_80
    val brand_el_background_dark = el_80

    /**
     * fairfield
     **/
    private val fi_10 = Color(0xFF4A3728)
    private val fi_20 = Color(0xFF41677F)
    private val fi_30 = Color(0xFFD5A966)
    private val fi_40 = Color(0xFFFFFFFF)

    val brand_fi_primary_button_light = fi_20
    val brand_fi_primary_button_dark = fi_30
    val brand_fi_icon_light = fi_20
    val brand_fi_icon_dark = fi_30
    val brand_fi_text_link_light = fi_20
    val brand_fi_text_link_dark = fi_30
    val brand_fi_background_light = fi_20
    val brand_fi_background_dark = fi_20

    /**
     * four points
     **/
    private val fp_10 = Color(0xFF10293C)
    private val fp_20 = Color(0xFF2A7686)
    private val fp_30 = Color(0xFF327AA7)
    private val fp_40 = Color(0xFF9CC4C8)
    private val fp_50 = Color(0xFFCDE1E3)

    val brand_fp_primary_button_light = fp_30
    val brand_fp_primary_button_dark = fp_40
    val brand_fp_icon_light = fp_30
    val brand_fp_icon_dark = fp_50
    val brand_fp_text_link_light = fp_20
    val brand_fp_text_link_dark = fp_50
    val brand_fp_background_light = fp_10
    val brand_fp_background_dark = fp_10

    /**
     * gaylord
     **/
    private val ge_10 = Color(0xFF045057)
    private val ge_20 = Color(0xFFE8AA54)

    val brand_ge_primary_button_light = ge_10
    val brand_ge_primary_button_dark = ge_20
    val brand_ge_icon_light = ge_10
    val brand_ge_icon_dark = ge_20
    val brand_ge_text_link_light = ge_10
    val brand_ge_text_link_dark = ge_20
    val brand_ge_background_light = ge_10
    val brand_ge_background_dark = ge_10

    /**
     * homes & villas by marriott
     **/
    private val hv_10 = Color(0xFF8B6741)
    private val hv_20 = Color(0xFF2ABEE3)
    private val hv_30 = Color(0xFF003A7A)

    val brand_hv_primary_button_light = hv_10
    val brand_hv_primary_button_dark = hv_10
    val brand_hv_icon_light = hv_10
    val brand_hv_icon_dark = hv_20
    val brand_hv_text_link_light = hv_10
    val brand_hv_text_link_dark = hv_20
    val brand_hv_background_light = hv_30
    val brand_hv_background_dark = hv_30

    /**
     * jw
     **/
    private val jw_10 = Color(0xFF575F57)
    private val jw_20 = Color(0xFFBA7D7D)
    private val jw_30 = Color(0xFFE4BEB6)

    val brand_jw_primary_button_light = jw_10
    val brand_jw_primary_button_dark = jw_30
    val brand_jw_icon_light = jw_20
    val brand_jw_icon_dark = jw_30
    val brand_jw_text_link_light = jw_10
    val brand_jw_text_link_dark = jw_30
    val brand_jw_background_light = jw_10
    val brand_jw_background_dark = jw_10

    /**
     * lemeridien
     **/
    private val md_10 = Color(0xFF263A50)
    private val md_20 = Color(0xFF2E9996)
    private val md_30 = Color(0xFF54B2B0)

    val brand_md_primary_button_light = md_10
    val brand_md_primary_button_dark = md_30
    val brand_md_icon_light = md_20
    val brand_md_icon_dark = md_30
    val brand_md_text_link_light = md_10
    val brand_md_text_link_dark = md_30
    val brand_md_background_light = md_10
    val brand_md_background_dark = md_10

    /**
     * marriott executive apartment
     **/
    private val er_10 = Color(0xFF413000)
    private val er_20 = Color(0xFF8E5900)
    private val er_30 = Color(0xFFFFB943)
    private val er_40 = Color(0xFFEBE3D8)
    private val er_50 = Color(0xFFFFFFFF)
    private val er_70 = Color(0xFF1C1C1C)

    val brand_er_primary_button_light = er_10
    val brand_er_primary_button_dark = er_40
    val brand_er_icon_light = er_10
    val brand_er_icon_dark = er_30
    val brand_er_text_link_light = er_20
    val brand_er_text_link_dark = er_40
    val brand_er_background_light = er_10
    val brand_er_background_dark = er_10

    /**
     * marriott hotels
     **/
    private val mc_10 = Color(0xFF545457)
    private val mc_20 = Color(0xFFA70023)
    private val mc_30 = Color(0xFFF83540)
    private val mc_40 = Color(0xFFCCCCCC)
    private val mc_50 = Color(0xFFFFFFFF)

    val brand_mc_primary_button_light = mc_20
    val brand_mc_primary_button_dark = mc_30
    val brand_mc_icon_light = mc_20
    val brand_mc_icon_dark = mc_30
    val brand_mc_text_link_light = mc_20
    val brand_mc_text_link_dark = mc_40
    val brand_mc_background_light = mc_10
    val brand_mc_background_dark = mc_10

    /**
     * marriott vacation club
     **/
    private val mv_10 = Color(0xFF5F5F5F)
    private val mv_20 = Color(0xFF006E64)
    private val mv_30 = Color(0xFF078276)
    private val mv_40 = Color(0xFFC9E9E6)

    val brand_mv_primary_button_light = mv_30
    val brand_mv_primary_button_dark = mv_40
    val brand_mv_icon_light = mv_30
    val brand_mv_icon_dark = mv_40
    val brand_mv_text_link_light = mv_20
    val brand_mv_text_link_dark = mv_40
    val brand_mv_background_light = mv_10
    val brand_mv_background_dark = mv_10

    /**
     * moxy
     **/
    private val ox_10 = Color(0xFF1C1C1C)
    private val ox_20 = Color(0xFF9E237D)
    private val ox_30 = Color(0xFFC464AA)
    private val ox_50 = Color(0xFFFFFFFF)

    val brand_ox_primary_button_light = ox_20
    val brand_ox_primary_button_dark = ox_30
    val brand_ox_icon_light = ox_20
    val brand_ox_icon_dark = ox_30
    val brand_ox_text_link_light = ox_20
    val brand_ox_text_link_dark = ox_30
    val brand_ox_background_light = ox_10
    val brand_ox_background_dark = ox_10

    /**
     * protea
     **/
    private val pr_10 = Color(0xFF002D6D)
    private val pr_20 = Color(0xFF009BAD)

    val brand_pr_primary_button_light = pr_10
    val brand_pr_primary_button_dark = pr_20
    val brand_pr_icon_light = pr_10
    val brand_pr_icon_dark = pr_20
    val brand_pr_text_link_light = pr_10
    val brand_pr_text_link_dark = pr_20
    val brand_pr_background_light = pr_10
    val brand_pr_background_dark = pr_10

    /**
     * renaissance
     **/
    private val rn_10 = Color(0xFF2A2E36)
    private val rn_20 = Color(0xFF4F4A06)
    private val rn_30 = Color(0xFF16718D)
    private val rn_40 = Color(0xFFF2B826)
    private val rn_50 = Color(0xFFDFDAD0)

    val brand_rn_primary_button_light = rn_10
    val brand_rn_primary_button_dark = rn_40
    val brand_rn_icon_light = rn_10
    val brand_rn_icon_dark = rn_50
    val brand_rn_text_link_light = rn_30
    val brand_rn_text_link_dark = rn_40
    val brand_rn_background_light = rn_10
    val brand_rn_background_dark = rn_10

    /**
     * residence inn
     **/
    private val ri_10 = Color(0xFF502B3A)
    private val ri_20 = Color(0xFF34657F)
    private val ri_30 = Color(0xFF266F97)
    private val ri_40 = Color(0xFFD2CAC0)
    private val ri_50 = Color(0xFFFFF3E8)

    val brand_ri_primary_button_light = ri_10
    val brand_ri_primary_button_dark = ri_40
    val brand_ri_icon_light = ri_20
    val brand_ri_icon_dark = ri_40
    val brand_ri_text_link_light = ri_30
    val brand_ri_text_link_dark = ri_50
    val brand_ri_background_light = ri_10
    val brand_ri_background_dark = ri_10

    /**
     * sheraton
     **/
    private val si_10 = Color(0xFF3A3A3A)
    private val si_20 = Color(0xFF825FA5)
    private val si_30 = Color(0xFFBEADD1)
    private val si_40 = Color(0xFFF8DEC3)
    private val si_60 = Color(0xFF6F625D)

    val brand_si_primary_button_light = si_60
    val brand_si_primary_button_dark = si_40
    val brand_si_icon_light = si_20
    val brand_si_icon_dark = si_30
    val brand_si_text_link_light = si_20
    val brand_si_text_link_dark = si_30
    val brand_si_background_light = si_10
    val brand_si_background_dark = si_10

    /**
     * sheraton vacation
     **/
    private val sv_10 = Color(0xFF3A3A3A)
    private val sv_20 = Color(0xFF63656A)
    private val sv_30 = Color(0xFFEFEAE4)
    private val sv_40 = Color(0xFFC2C0DB)
    private val sv_50 = Color(0xFF825FA5)
    private val sv_60 = Color(0xFFFFFFFF)

    val brand_sv_primary_button_light = sv_20
    val brand_sv_primary_button_dark = sv_40
    val brand_sv_icon_light = sv_50
    val brand_sv_icon_dark = sv_40
    val brand_sv_text_link_light = sv_50
    val brand_sv_text_link_dark = sv_30
    val brand_sv_background_light = sv_10
    val brand_sv_background_dark = sv_10

    /**
     * springhill suites
     **/
    private val sh_10 = Color(0xFFE2FFFF)
    private val sh_30 = Color(0xFF0F807F)
    private val sh_40 = Color(0xFF007576)
    private val sh_50 = Color(0xFF2F4256)
    private val sh_60 = Color(0xFFFFFFFF)

    val brand_sh_primary_button_light = sh_50
    val brand_sh_primary_button_dark = sh_10
    val brand_sh_icon_light = sh_40
    val brand_sh_icon_dark = sh_60
    val brand_sh_text_link_light = sh_40
    val brand_sh_text_link_dark = sh_10
    val brand_sh_background_light = sh_50
    val brand_sh_background_dark = sh_50

    /**
     * studio res
     */
    private val rs_10 = Color(0xFF185D65)
    private val rs_20 = Color(0xFF12212D)
    private val rs_30 = Color(0xFFF6D013)
    private val rs_50 = Color(0xFFFFFFFF)

    val brand_rs_primary_button_light = rs_10
    val brand_rs_primary_button_dark = StaticBonvoyColors.base_20
    val brand_rs_icon_light = rs_20
    val brand_rs_icon_dark = rs_30
    val brand_rs_text_link_light = rs_10
    val brand_rs_text_link_dark = rs_50
    val brand_rs_background_light = rs_10
    val brand_rs_background_dark = rs_10

    /**
     * st regis
     **/
    private val xr_10 = Color(0xFFFF4338)
    private val xr_20 = Color(0xFF856649)
    private val xr_30 = Color(0xFFFFFFFF)
    private val xr_40 = Color(0xFFA9A9A9)
    private val xr_50 = Color(0xFF1C1C1C)

    val brand_xr_primary_button_light = xr_20
    val brand_xr_primary_button_dark = xr_30
    val brand_xr_icon_light = xr_10
    val brand_xr_icon_dark = xr_10
    val brand_xr_text_link_light = xr_20
    val brand_xr_text_link_dark = xr_30
    val brand_xr_background_light = xr_50
    val brand_xr_background_dark = xr_50

    /**
     * the ritz carlton
     **/
    private val rz_40 = Color(0xFF916E27)
    private val rz_50 = Color(0xFF1C1C1C)
    private val rz_60 = Color(0xFFFFFFFF)

    val brand_rz_primary_button_light = rz_50
    val brand_rz_primary_button_dark = rz_60
    val brand_rz_icon_light = rz_40
    val brand_rz_icon_dark = rz_40
    val brand_rz_text_link_light = rz_50
    val brand_rz_text_link_dark = rz_60
    val brand_rz_background_light = rz_50
    val brand_rz_background_dark = rz_50

    /**
     * the luxury collection
     **/
    private val lc_10 = Color(0xFFF8F7F6)
    private val lc_20 = Color(0xFF414141)
    private val lc_30 = Color(0xFF2C2C2D)
    private val lc_40 = Color(0xFFFFFFFF)
    private val lc_60 = Color(0xFF1C1C1C)

    val brand_lc_primary_button_light = lc_30
    val brand_lc_primary_button_dark = lc_10
    val brand_lc_icon_light = lc_30
    val brand_lc_icon_dark = lc_40
    val brand_lc_text_link_light = lc_20
    val brand_lc_text_link_dark = lc_40
    val brand_lc_background_light = lc_60
    val brand_lc_background_dark = lc_60

    /**
     * towneplace suites
     **/
    private val ts_10 = Color(0xFFD42228)
    private val ts_20 = Color(0xFF666666)
    private val ts_30 = Color(0xFFFFFFFF)
    private val ts_50 = Color(0xFF1C1C1C)

    val brand_ts_primary_button_light = ts_20
    val brand_ts_primary_button_dark = ts_30
    val brand_ts_icon_light = ts_10
    val brand_ts_icon_dark = ts_30
    val brand_ts_text_link_light = ts_10
    val brand_ts_text_link_dark = ts_30
    val brand_ts_background_light = ts_10
    val brand_ts_background_dark = ts_10

    /**
     * tribute portfolio
     **/
    private val tx_20 = Color(0xFFFFF426)
    private val tx_30 = Color(0xFF565656)
    private val tx_40 = Color(0xFFFFFFFF)
    private val tx_60 = Color(0xFF1C1C1C)
    private val tx_80 = Color(0xFF565656)

    val brand_tx_primary_button_light = tx_60
    val brand_tx_primary_button_dark = tx_20
    val brand_tx_icon_light = tx_60
    val brand_tx_icon_dark = tx_20
    val brand_tx_text_link_light = tx_60
    val brand_tx_text_link_dark = tx_20
    val brand_tx_background_light = tx_30
    val brand_tx_background_dark = tx_30

    /**
     * w hotels - refreshed (Jan, 2024)
     **/
    private val wh_60 = Color(0xFF1C1C1C)
    private val wh_70 = Color(0xFFF2F0E4)
    private val wh_80 = Color(0xFFDA5098)
    private val wh_90 = Color(0xFF000000)

    val brand_wh_primary_button_light = wh_90
    val brand_wh_primary_button_dark = wh_70
    val brand_wh_icon_light = wh_80
    val brand_wh_icon_dark = wh_80
    val brand_wh_text_link_light = wh_90
    val brand_wh_text_link_dark = wh_70
    val brand_wh_background_light = wh_60
    val brand_wh_background_dark = wh_60

    /**
     * westin
     **/
    private val wi_10 = Color(0xFFFFFF7D)
    private val wi_20 = Color(0xFFBAD9C9)
    private val wi_30 = Color(0xFF719480)
    private val wi_40 = Color(0xFF51555A)

    val brand_wi_primary_button_light = wi_40
    val brand_wi_primary_button_dark = wi_20
    val brand_wi_icon_light = wi_30
    val brand_wi_icon_dark = wi_10
    val brand_wi_text_link_light = wi_40
    val brand_wi_text_link_dark = wi_20
    val brand_wi_background_light = wi_40
    val brand_wi_background_dark = wi_40

    /**
     * westin vacation club
     **/
    private val wv_10 = Color(0xFFFFFF7D)
    private val wv_20 = Color(0xFFBAD9C9)
    private val wv_30 = Color(0xFF719480)
    private val wv_40 = Color(0xFF51555A)

    val brand_wv_primary_button_light = wv_40
    val brand_wv_primary_button_dark = wv_20
    val brand_wv_icon_light = wv_30
    val brand_wv_icon_dark = wv_10
    val brand_wv_text_link_light = wv_40
    val brand_wv_text_link_dark = wv_20
    val brand_wv_background_light = wv_40
    val brand_wv_background_dark = wv_40

    /**
     * max / mgm collection
     **/
    private val mg_10 = Color(0xFFBDA770)
    private val mg_20 = Color(0xFFA87A2B)
    private val mg_60 = Color(0xFFFFFFFF)
    private val mg_80 = Color(0xFF1C1C1C)

    val brand_mg_primary_button_light = mg_80
    val brand_mg_primary_button_dark = mg_10
    val brand_mg_icon_light = mg_20
    val brand_mg_icon_dark = mg_10
    val brand_mg_text_link_light = mg_80
    val brand_mg_text_link_dark = mg_10
    val brand_mg_background_light = mg_80
    val brand_mg_background_dark = mg_80

    /**
     * apartments by marriott bonvoy
     **/
    private val ba_10 = Color(0xFFF7F4F0)
    private val ba_20 = Color(0xFFC3BDB7)
    private val ba_30 = Color(0xFF476054)
    private val ba_40 = Color(0xFF1C1513)

    val brand_ba_primary_button_light = ba_30
    val brand_ba_primary_button_dark = ba_10
    val brand_ba_icon_light = ba_30
    val brand_ba_icon_dark = ba_10
    val brand_ba_text_link_light = ba_30
    val brand_ba_text_link_dark = ba_20
    val brand_ba_background_light = ba_40
    val brand_ba_background_dark = ba_40

    /**
     * four points express by sheraton
     **/
    private val xf_10 = Color(0xFFFFAD3E)
    private val xf_20 = Color(0xFF003B5C)
    private val xf_30 = Color(0xFFD67D00)

    val brand_xf_primary_button_light = xf_20
    val brand_xf_primary_button_dark = xf_10
    val brand_xf_icon_light = xf_30
    val brand_xf_icon_dark = xf_10
    val brand_xf_text_link_light = xf_20
    val brand_xf_text_link_dark = xf_10
    val brand_xf_background_light = xf_20
    val brand_xf_background_dark = xf_20

    /**
     * sonder
     */
    private val sn_10 = Color(0xFF00464B)
    private val sn_20 = Color(0xFFF09779)
    private val sn_40 = Color(0xFFB46955)

    val brand_sn_primary_button_light = sn_10
    val brand_sn_primary_button_dark = sn_20
    val brand_sn_icon_light = sn_40
    val brand_sn_icon_dark = sn_20
    val brand_sn_text_link_light = sn_10
    val brand_sn_text_link_dark = sn_20
    val brand_sn_background_light = sn_10
    val brand_sn_background_dark = sn_10

    // ---------- oc (Outdoor Collection) ----------
    private val oc_10 = Color(0xFF33362E)
    private val oc_20 = Color(0xFF67724D)
    private val oc_40 = Color(0xFFFCF0DA)

    val brand_oc_primary_button_light = oc_10
    val brand_oc_primary_button_dark = oc_40
    val brand_oc_icon_light = oc_20
    val brand_oc_icon_dark = oc_40
    val brand_oc_text_link_light = oc_20
    val brand_oc_text_link_dark = oc_40
    val brand_oc_background_light = oc_20
    val brand_oc_background_dark = oc_20

    // ---------- se (Series) ----------
    private val se_10 = Color(0xFF53BB9F)
    private val se_40 = Color(0xFFEEEEEE)
    private val se_60 = Color(0xFF303030)

    val brand_se_primary_button_light = se_60
    val brand_se_primary_button_dark = se_10
    val brand_se_icon_light = se_60
    val brand_se_icon_dark = se_10
    val brand_se_text_link_light = se_60
    val brand_se_text_link_dark = se_40
    val brand_se_background_light = se_60
    val brand_se_background_dark = se_60

    // ---------- cm (Citizen M) ----------
    private val cm_10 = Color(0xFFEB0033)
    private val cm_20 = Color(0xFFFF2958)
    private val cm_30 = Color(0xFFEEEEEE)
    private val cm_50 = Color(0xFF1C1C1C)

    val brand_cm_primary_button_light = cm_10
    val brand_cm_primary_button_dark = cm_20
    val brand_cm_icon_light = cm_10
    val brand_cm_icon_dark = cm_20
    val brand_cm_text_link_light = cm_50
    val brand_cm_text_link_dark = cm_30
    val brand_cm_background_light = cm_50
    val brand_cm_background_dark = cm_50
}

/**
 * Colors that each brand has
 */
data class BrandColorPack(
    val primaryButton: Color,
    val icon: Color,
    val textLink: Color,
    val background: Color,
    val action: Color,
)

data class BrandColorOverrides(
    val icon: Color? = null,
    val text: Color? = null,
    val background: Color? = null,
)

@Composable
fun BonvoyTheme.brandColor(brandCode: String): BrandColorPack {
    return brandColors.brandColor(brandCode = brandCode, darkTheme = darkTheme)
}

@Composable
fun BrandColors.brandColor(
    brandCode: String,
    darkTheme: Boolean = isSystemInDarkTheme()
) = remember((brandCode + darkTheme.toString())) {
    when (brandCode) {
        BrandConstants.BRAND_AK -> brandAutograph
        BrandConstants.BRAND_AR -> brandAC
        BrandConstants.BRAND_BG -> brandBvlgari
        BrandConstants.BRAND_BR -> brandRenaissance
        BrandConstants.BRAND_XE -> brandCityExpress
        BrandConstants.BRAND_CY -> brandCourtyard
        BrandConstants.BRAND_DE -> brandDelta
        BrandConstants.BRAND_EB -> brandEdition
        BrandConstants.BRAND_ER -> brandMarriottExecutiveApartment
        BrandConstants.BRAND_CC -> brandMarriottHotels
        BrandConstants.BRAND_ET -> brandMarriottHotels
        BrandConstants.BRAND_FI -> brandFairfield
        BrandConstants.BRAND_FN -> brandFairfield
        BrandConstants.BRAND_GE -> brandGaylord
        BrandConstants.BRAND_JW -> brandJw
        BrandConstants.BRAND_MV -> brandMarriottVacationClub
        BrandConstants.BRAND_MB -> brandMarriottVacationClub
        BrandConstants.BRAND_MC -> brandMarriottHotels
        BrandConstants.BRAND_OX -> brandMoxy
        BrandConstants.BRAND_PR -> brandProtea
        BrandConstants.BRAND_RI -> brandResidenceInn
        BrandConstants.BRAND_ZC -> brandTheRitzCarlton
        BrandConstants.BRAND_RZ -> brandTheRitzCarlton
        BrandConstants.BRAND_SH -> brandSpringhillSuites
        BrandConstants.BRAND_TS -> brandTowneplaceSuites
        BrandConstants.BRAND_TP -> brandTowneplaceSuites
        BrandConstants.BRAND_LC -> brandTheLuxuryCollection
        BrandConstants.BRAND_WH -> brandWHotels
        BrandConstants.BRAND_WI -> brandWestin
        BrandConstants.BRAND_WV -> brandWestinVacation
        BrandConstants.BRAND_SI -> brandSheraton
        BrandConstants.BRAND_SV -> brandSheratonVacation
        BrandConstants.BRAND_MD -> brandLemeridien
        BrandConstants.BRAND_TX -> brandTributePortfolio
        BrandConstants.BRAND_DS -> brandDesignHotels
        BrandConstants.BRAND_AL -> brandAloft
        BrandConstants.BRAND_EL -> brandElement
        BrandConstants.BRAND_RS -> brandStudioRes
        BrandConstants.BRAND_XR -> brandStRegis
        BrandConstants.BRAND_FP -> brandFourPoints
        BrandConstants.BRAND_HV -> brandHomesAndVillas
        BrandConstants.BRAND_MG -> brandMax
        BrandConstants.BRAND_BA -> brandApartmentsMarriottBonvoy
        BrandConstants.BRAND_XF -> brandFourPointsExpressSheraton
        BrandConstants.BRAND_SN -> brandSonder
        BrandConstants.BRAND_SE -> brandSeries
        BrandConstants.BRAND_CM -> brandCitizenM
        else -> brandFallback

    }
}
