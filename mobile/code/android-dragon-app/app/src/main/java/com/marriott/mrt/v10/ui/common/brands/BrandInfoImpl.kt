package com.marriott.mrt.v10.ui.common.brands

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.brand.BrandModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.repositories.brand.BrandRepository
import com.marriott.mrt.v10.core.repositories.brand.observeBrands
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Provides a mapping of brand information. This allows us to look up information such as brand
 * name, logo, and colors based on the brand code.
 *
 * In places where this data needs to be accessed statically (BindingAdapters, enums, etc.) this
 * can be access through [MainApplication].
 */
class BrandInfoImpl(
        private val applicationScope: CoroutineScope,
        private val configRepository: ConfigRepository,
        private val brandRepository: BrandRepository,
        private val propertyInfoDao: PropertyInfoDao,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao
) : BrandInfo {

    private var brandForfeitingProperties: List<String> = emptyList()
    private var luxuryBrandCodes: List<String> = emptyList()
    private var brandlist: List<BrandModel> = emptyList()

    /*
    Used for feature flagging brands to return new values.
    Key - default Brand code.
    Value - Brand Code to be used for feature flagged values.
     */
    private val versionedBrandMap = mutableMapOf<String, String>()

    companion object {
        private var isInitialized: Boolean = false
    }

    override fun initialize() {
        if (isInitialized) {
            return
        }
        isInitialized = true

        applicationScope.launch {
            configRepository.config().collect { configModel ->
                brandForfeitingProperties = configModel.brandForfeitingProperties
                luxuryBrandCodes = configModel.luxuryBrandCodes
            }
        }
        applicationScope.launch {
            brandRepository.brands().observeBrands().filterTerminalValues().collect { brandState ->
                if (brandState.isSuccess) {
                    brandlist = brandState.value().orEmpty()
                }
            }
        }

        applicationScope.launch {
            checkFeatureFlags()
        }
    }

    private suspend fun checkFeatureFlags() {
        /*
        Placeholder function where we will check Feature flags for Brand changes and update the
        versionedBrandMap with alternative local values to get new colors/brand items based on feature flags
         */
    }

    override fun getBrandCodeList(): List<String> =
            if (brandlist.isNotEmpty()) {
                brandlist.distinct().map { it.brandCode }.toList().sorted()
            } else {
                brandInfoMap.keys.toList().sorted()
            }

    override fun getBrandName(brandCode: String?): String? =
            brandlist.firstOrNull { it.brandCode == versionedBrandCode(brandCode) }
                    ?.localizedBrandName
                    ?: getBrandInfo(brandCode)?.brandName

    override fun getBrandLogoWithoutExclusions(brandOrPropertyCode: String?): Int? =
            getBrandInfo(brandOrPropertyCode)?.brandLogoResourceId

    override fun getBrandLogo(
            brandCode: String?,
            propertyCode: String?,
            propertyHasUniqueLogo: Boolean
    ): Int? =
            if (brandForfeitingProperties.contains(propertyCode?.uppercase())) {
                // property forfeits brand - don't use brand logo
                null
            } else {
                val propertyUniqueLogo = getBrandLogoWithoutExclusions(propertyCode?.uppercase())
                if (propertyHasUniqueLogo || propertyUniqueLogo != null) {
                    // property has a unique logo - use it if available
                    propertyUniqueLogo
                } else {
                    // check for a logo mapped to the brand code
                    getBrandLogoWithoutExclusions(brandCode)
                }
            }

    override suspend fun getBrandLogo(brandCode: String?, propertyCode: String?): Int? =
            withContext(Dispatchers.IO) {
                val propertyHasUniqueLogo = propertyCode?.uppercase()?.let {
                    val propInfo = propertyInfoDao.getPropertyInfo(it) // upper case
                            ?: dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfo(it) }

                    return@let when (propInfo) {
                        is PropertyInfoModel -> propInfo.hasUniqueLogo
                        is PreLoadPropertyModel -> {
                            propInfo.amenitiesFlags?.let { amenitiesFlags ->
                                Amenity.UNIQUE_LOGO.isAmenitySupported(amenitiesFlags)
                            } ?: false
                        }

                        else -> false
                    }
                } ?: false

                return@withContext getBrandLogo(brandCode, propertyCode, propertyHasUniqueLogo)
            }

    override fun getBrandPrimaryButtonColor(brandCode: String?): Int =
            getBrandInfo(brandCode)?.primaryButtonColor ?: R.color.action_background

    override fun getBrandActionColor(brandCode: String?): Int =
            getBrandInfo(brandCode)?.brandActionColor ?: R.color.brand_action_reverse

    override fun getBrandIconColor(brandCode: String?): Int =
            getBrandInfo(brandCode)?.iconColor ?: R.color.icon_default

    override fun getBrandTextLinkColor(brandCode: String?): Int =
            getBrandInfo(brandCode)?.textLinkColor ?: R.color.icon_decorative

    override fun getBrandBackgroundColor(brandCode: String?): Int =
            getBrandInfo(brandCode)?.backgroundColor ?: R.color.content_background

    override fun isLuxuryBrand(brandCode: String?): Boolean =
            luxuryBrandCodes.contains(brandCode)

    override fun shouldShowRitzContent(brandCode: String?): Boolean =
            getBrandInfo(brandCode)?.showRitzContent ?: false

    override fun getBrandTierResId(brandCode: String?): Int? =
            getBrandInfo(brandCode)?.brandTierResId

    /*
    Checks to see if the brand code is being mapped to another code that would be used
    in the even of feature flagging.
     */
    override fun versionedBrandCode(brandCode: String?) =
            versionedBrandMap.getOrDefault(brandCode?.uppercase(), brandCode?.uppercase())

    private fun getBrandInfo(brandCode: String?): BrandInfo? =
            brandInfoMap[versionedBrandCode(brandCode)]

    private data class BrandInfo(
            val brandCode: String,
            val brandName: String,
            @param:DrawableRes val brandLogoResourceId: Int,
            @param:ColorRes val primaryButtonColor: Int,
            @param:ColorRes val iconColor: Int,
            @param:ColorRes val textLinkColor: Int,
            @param:ColorRes val backgroundColor: Int,
            @param:ColorRes val brandActionColor: Int,
            @param:StringRes val brandTierResId: Int?,
            val showRitzContent: Boolean
    )

    /**
     * The brand color mappings are based on this documentation:
     * https://marriottonline.sharepoint.com/:x:/r/sites/DigitalResearchandDesign/_layouts/15/guestaccess.aspx?e=h2RMGM&wdLOR=c1D21310D-EE8C-AA4F-9D35-60E992976653&share=ESXjzWOFDc1LnOe9xTFlLKcBjjgFGJsfFzLBBzIDUUvtHA
     */
    private val brandInfoMap: Map<String, BrandInfo> by lazy {
        mapOf(
                BrandConstants.BRAND_AK to BrandInfo(
                        brandCode = BrandConstants.BRAND_AK,
                        brandName = BrandConstants.BRAND_AK_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_autograph_10,
                        primaryButtonColor = R.color.brand_ak_primary_button,
                        iconColor = R.color.brand_ak_icon,
                        textLinkColor = R.color.brand_ak_text_link,
                        backgroundColor = R.color.brand_ak_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_AR to BrandInfo(
                        brandCode = BrandConstants.BRAND_AR,
                        brandName = BrandConstants.BRAND_AR_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ac_10,
                        primaryButtonColor = R.color.brand_ar_primary_button,
                        iconColor = R.color.brand_ar_icon,
                        textLinkColor = R.color.brand_ar_text_link,
                        backgroundColor = R.color.brand_ar_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_BG to BrandInfo(
                        brandCode = BrandConstants.BRAND_BG,
                        brandName = BrandConstants.BRAND_BG_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_bg,
                        primaryButtonColor = R.color.brand_bg_primary_button,
                        iconColor = R.color.brand_bg_icon,
                        textLinkColor = R.color.brand_bg_text_link,
                        backgroundColor = R.color.brand_bg_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = null,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_BR to BrandInfo(
                        brandCode = BrandConstants.BRAND_BR,
                        brandName = BrandConstants.BRAND_BR_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rh_10,
                        primaryButtonColor = R.color.brand_rn_primary_button,
                        iconColor = R.color.brand_rn_icon,
                        textLinkColor = R.color.brand_rn_text_link,
                        backgroundColor = R.color.brand_rn_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_XE to BrandInfo(
                        brandCode = BrandConstants.BRAND_XE,
                        brandName = BrandConstants.BRAND_XE_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_xe_10,
                        primaryButtonColor = R.color.brand_xe_primary_button,
                        iconColor = R.color.brand_xe_icon,
                        textLinkColor = R.color.brand_xe_text_link,
                        backgroundColor = R.color.brand_xe_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_MIDSCALE_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_CY to BrandInfo(
                        brandCode = BrandConstants.BRAND_CY,
                        brandName = BrandConstants.BRAND_CY_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_cy_10,
                        primaryButtonColor = R.color.brand_cy_primary_button,
                        iconColor = R.color.brand_cy_icon,
                        textLinkColor = R.color.brand_cy_text_link,
                        backgroundColor = R.color.brand_cy_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_DE to BrandInfo(
                        brandCode = BrandConstants.BRAND_DE,
                        brandName = BrandConstants.BRAND_DE_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_delta_10,
                        primaryButtonColor = R.color.brand_de_primary_button,
                        iconColor = R.color.brand_de_icon,
                        textLinkColor = R.color.brand_de_text_link,
                        backgroundColor = R.color.brand_de_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_EB to BrandInfo(
                        brandCode = BrandConstants.BRAND_EB,
                        brandName = BrandConstants.BRAND_EB_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_edition_10,
                        primaryButtonColor = R.color.brand_eb_primary_button,
                        iconColor = R.color.brand_eb_icon,
                        textLinkColor = R.color.brand_eb_text_link,
                        backgroundColor = R.color.brand_eb_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.BRAND_ER to BrandInfo(
                        brandCode = BrandConstants.BRAND_ER,
                        brandName = BrandConstants.BRAND_ER_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_mea_10,
                        primaryButtonColor = R.color.brand_er_primary_button,
                        iconColor = R.color.brand_er_icon,
                        textLinkColor = R.color.brand_er_text_link,
                        backgroundColor = R.color.brand_er_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_CC to BrandInfo(
                        brandCode = BrandConstants.BRAND_CC,
                        brandName = BrandConstants.BRAND_CC_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_marriott_10,
                        primaryButtonColor = R.color.brand_mc_primary_button,
                        iconColor = R.color.brand_mc_icon,
                        textLinkColor = R.color.brand_mc_text_link,
                        backgroundColor = R.color.brand_mc_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_ET to BrandInfo(
                        brandCode = BrandConstants.BRAND_ET,
                        brandName = BrandConstants.BRAND_ET_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_marriott_10,
                        primaryButtonColor = R.color.brand_mc_primary_button,
                        iconColor = R.color.brand_mc_icon,
                        textLinkColor = R.color.brand_mc_text_link,
                        backgroundColor = R.color.brand_mc_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_FI to BrandInfo(
                        brandCode = BrandConstants.BRAND_FI,
                        brandName = BrandConstants.BRAND_FI_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ff_10,
                        primaryButtonColor = R.color.brand_fi_primary_button,
                        iconColor = R.color.brand_fi_icon,
                        textLinkColor = R.color.brand_fi_text_link,
                        backgroundColor = R.color.brand_fi_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_FN to BrandInfo(
                        brandCode = BrandConstants.BRAND_FN,
                        brandName = BrandConstants.BRAND_FN_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ff_10,
                        primaryButtonColor = R.color.brand_fi_primary_button,
                        iconColor = R.color.brand_fi_icon,
                        textLinkColor = R.color.brand_fi_text_link,
                        backgroundColor = R.color.brand_fi_background,
                        brandActionColor = R.color.brand_action_dark,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_GE to BrandInfo(
                        brandCode = BrandConstants.BRAND_GE,
                        brandName = BrandConstants.BRAND_GE_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_gl_10,
                        primaryButtonColor = R.color.brand_ge_primary_button,
                        iconColor = R.color.brand_ge_icon,
                        textLinkColor = R.color.brand_ge_text_link,
                        backgroundColor = R.color.brand_ge_background,
                        brandActionColor = R.color.brand_action,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_JW to BrandInfo(
                        brandCode = BrandConstants.BRAND_JW,
                        brandName = BrandConstants.BRAND_JW_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_jw_10,
                        primaryButtonColor = R.color.brand_jw_primary_button,
                        iconColor = R.color.brand_jw_icon,
                        textLinkColor = R.color.brand_jw_text_link,
                        backgroundColor = R.color.brand_jw_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_MV to BrandInfo(
                        brandCode = BrandConstants.BRAND_MV,
                        brandName = BrandConstants.BRAND_MV_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_mvc,
                        primaryButtonColor = R.color.brand_mv_primary_button,
                        iconColor = R.color.brand_mv_icon,
                        textLinkColor = R.color.brand_mv_text_link,
                        backgroundColor = R.color.brand_mv_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_MB to BrandInfo(
                        brandCode = BrandConstants.BRAND_MB,
                        brandName = BrandConstants.BRAND_MB_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_mvc,
                        primaryButtonColor = R.color.brand_mv_primary_button,
                        iconColor = R.color.brand_mv_icon,
                        textLinkColor = R.color.brand_mv_text_link,
                        backgroundColor = R.color.brand_mv_background,
                        brandActionColor = R.color.brand_action_dark,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_OC to BrandInfo(
                    brandCode = BrandConstants.BRAND_OC,
                    brandName = BrandConstants.BRAND_OC_NAME,
                    brandLogoResourceId = R.drawable.ic_brand_oc_10,
                    primaryButtonColor = R.color.brand_oc_primary_button,
                    iconColor = R.color.brand_oc_icon,
                    textLinkColor = R.color.brand_oc_text_link,
                    backgroundColor = R.color.brand_oc_background,
                    brandActionColor = R.color.brand_action_reverse,
                    brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                    showRitzContent = false
                ),
                BrandConstants.BRAND_SE to BrandInfo(
                    brandCode = BrandConstants.BRAND_SE,
                    brandName = BrandConstants.BRAND_SE_NAME,
                    brandLogoResourceId = R.drawable.ic_brand_se_10,
                    primaryButtonColor = R.color.brand_se_primary_button,
                    iconColor = R.color.brand_se_icon,
                    textLinkColor = R.color.brand_se_text_link,
                    backgroundColor = R.color.brand_se_background,
                    brandActionColor = R.color.brand_action_reverse,
                    brandTierResId = R.string.BRANDS_MIDSCALE_LABEL,
                    showRitzContent = false
                ),
                BrandConstants.BRAND_MC to BrandInfo(
                        brandCode = BrandConstants.BRAND_MC,
                        brandName = BrandConstants.BRAND_MC_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_marriott_10,
                        primaryButtonColor = R.color.brand_mc_primary_button,
                        iconColor = R.color.brand_mc_icon,
                        textLinkColor = R.color.brand_mc_text_link,
                        backgroundColor = R.color.brand_mc_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_OX to BrandInfo(
                        brandCode = BrandConstants.BRAND_OX,
                        brandName = BrandConstants.BRAND_OX_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_moxy_10,
                        primaryButtonColor = R.color.brand_ox_primary_button,
                        iconColor = R.color.brand_ox_icon,
                        textLinkColor = R.color.brand_ox_text_link,
                        backgroundColor = R.color.brand_ox_background,
                        brandActionColor = R.color.brand_action_dark,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_PR to BrandInfo(
                        brandCode = BrandConstants.BRAND_PR,
                        brandName = BrandConstants.BRAND_PR_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_protea_10,
                        primaryButtonColor = R.color.brand_pr_primary_button,
                        iconColor = R.color.brand_pr_icon,
                        textLinkColor = R.color.brand_pr_text_link,
                        backgroundColor = R.color.brand_pr_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_RI to BrandInfo(
                        brandCode = BrandConstants.BRAND_RI,
                        brandName = BrandConstants.BRAND_RI_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ri_10,
                        primaryButtonColor = R.color.brand_ri_primary_button,
                        iconColor = R.color.brand_ri_icon,
                        textLinkColor = R.color.brand_ri_text_link,
                        backgroundColor = R.color.brand_ri_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_ZC to BrandInfo(
                        brandCode = BrandConstants.BRAND_ZC,
                        brandName = BrandConstants.BRAND_ZC_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_destination_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.BRAND_RZ to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ritz_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.BRAND_SH to BrandInfo(
                        brandCode = BrandConstants.BRAND_SH,
                        brandName = BrandConstants.BRAND_SH_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_shs_10,
                        primaryButtonColor = R.color.brand_sh_primary_button,
                        iconColor = R.color.brand_sh_icon,
                        textLinkColor = R.color.brand_sh_text_link,
                        backgroundColor = R.color.brand_sh_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_RS to BrandInfo(
                        brandCode = BrandConstants.BRAND_RS,
                        brandName = BrandConstants.BRAND_RS_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rs,
                        primaryButtonColor = R.color.brand_rs_primary_button,
                        iconColor = R.color.brand_rs_icon,
                        textLinkColor = R.color.brand_rs_text_link,
                        backgroundColor = R.color.brand_rs_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_TS to BrandInfo(
                        brandCode = BrandConstants.BRAND_TS,
                        brandName = BrandConstants.BRAND_TS_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_townplace_10,
                        primaryButtonColor = R.color.brand_ts_primary_button,
                        iconColor = R.color.brand_ts_icon,
                        textLinkColor = R.color.brand_ts_text_link,
                        backgroundColor = R.color.brand_ts_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_TP to BrandInfo(
                        brandCode = BrandConstants.BRAND_TP,
                        brandName = BrandConstants.BRAND_TP_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_townplace_10,
                        primaryButtonColor = R.color.brand_ts_primary_button,
                        iconColor = R.color.brand_ts_icon,
                        textLinkColor = R.color.brand_ts_text_link,
                        backgroundColor = R.color.brand_ts_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                // SPG brands
                BrandConstants.BRAND_LC to BrandInfo(
                        brandCode = BrandConstants.BRAND_LC,
                        brandName = BrandConstants.BRAND_LC_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_lc_10,
                        primaryButtonColor = R.color.brand_lc_primary_button,
                        iconColor = R.color.brand_lc_icon,
                        textLinkColor = R.color.brand_lc_text_link,
                        backgroundColor = R.color.brand_lc_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_WH to BrandInfo(
                        brandCode = BrandConstants.BRAND_WH,
                        brandName = BrandConstants.BRAND_WH_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_wh_10,
                        primaryButtonColor = R.color.brand_wh_primary_button,
                        iconColor = R.color.brand_wh_icon,
                        textLinkColor = R.color.brand_wh_text_link,
                        backgroundColor = R.color.brand_wh_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_WI to BrandInfo(
                        brandCode = BrandConstants.BRAND_WI,
                        brandName = BrandConstants.BRAND_WI_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_wi_10,
                        primaryButtonColor = R.color.brand_wi_primary_button,
                        iconColor = R.color.brand_wi_icon,
                        textLinkColor = R.color.brand_wi_text_link,
                        backgroundColor = R.color.brand_wi_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_WV to BrandInfo(
                        brandCode = BrandConstants.BRAND_WV,
                        brandName = BrandConstants.BRAND_WV_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_wv_10,
                        primaryButtonColor = R.color.brand_wv_primary_button,
                        iconColor = R.color.brand_wv_icon,
                        textLinkColor = R.color.brand_wv_text_link,
                        backgroundColor = R.color.brand_wv_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_SI to BrandInfo(
                        brandCode = BrandConstants.BRAND_SI,
                        brandName = BrandConstants.BRAND_SI_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_si_10,
                        primaryButtonColor = R.color.brand_si_primary_button,
                        iconColor = R.color.brand_si_icon,
                        textLinkColor = R.color.brand_si_text_link,
                        backgroundColor = R.color.brand_si_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_SV to BrandInfo(
                        brandCode = BrandConstants.BRAND_SV,
                        brandName = BrandConstants.BRAND_SV_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_sv_10,
                        primaryButtonColor = R.color.brand_sv_primary_button,
                        iconColor = R.color.brand_sv_icon,
                        textLinkColor = R.color.brand_sv_text_link,
                        backgroundColor = R.color.brand_sv_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_MD to BrandInfo(
                        brandCode = BrandConstants.BRAND_MD,
                        brandName = BrandConstants.BRAND_MD_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_md_10,
                        primaryButtonColor = R.color.brand_md_primary_button,
                        iconColor = R.color.brand_md_icon,
                        textLinkColor = R.color.brand_md_text_link,
                        backgroundColor = R.color.brand_md_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_TX to BrandInfo(
                        brandCode = BrandConstants.BRAND_TX,
                        brandName = BrandConstants.BRAND_TX_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_tx_10,
                        primaryButtonColor = R.color.brand_tx_primary_button,
                        iconColor = R.color.brand_tx_icon,
                        textLinkColor = R.color.brand_tx_text_link,
                        backgroundColor = R.color.brand_tx_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_DS to BrandInfo(
                        brandCode = BrandConstants.BRAND_DS,
                        brandName = BrandConstants.BRAND_DS_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ds,
                        primaryButtonColor = R.color.brand_ds_primary_button,
                        iconColor = R.color.brand_ds_icon,
                        textLinkColor = R.color.brand_ds_text_link,
                        backgroundColor = R.color.brand_ds_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_AL to BrandInfo(
                        brandCode = BrandConstants.BRAND_AL,
                        brandName = BrandConstants.BRAND_AL_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_al,
                        primaryButtonColor = R.color.brand_al_primary_button,
                        iconColor = R.color.brand_al_icon,
                        textLinkColor = R.color.brand_al_text_link,
                        backgroundColor = R.color.brand_al_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_EL to BrandInfo(
                        brandCode = BrandConstants.BRAND_EL,
                        brandName = BrandConstants.BRAND_EL_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_el_10,
                        primaryButtonColor = R.color.brand_el_primary_button,
                        iconColor = R.color.brand_el_icon,
                        textLinkColor = R.color.brand_el_text_link,
                        backgroundColor = R.color.brand_el_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_XR to BrandInfo(
                        brandCode = BrandConstants.BRAND_XR,
                        brandName = BrandConstants.BRAND_XR_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_xr_10,
                        primaryButtonColor = R.color.brand_xr_primary_button,
                        iconColor = R.color.brand_xr_icon,
                        textLinkColor = R.color.brand_xr_text_link,
                        backgroundColor = R.color.brand_xr_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_FP to BrandInfo(
                        brandCode = BrandConstants.BRAND_FP,
                        brandName = BrandConstants.BRAND_FP_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_fp_10,
                        primaryButtonColor = R.color.brand_fp_primary_button,
                        iconColor = R.color.brand_fp_icon,
                        textLinkColor = R.color.brand_fp_text_link,
                        backgroundColor = R.color.brand_fp_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_SELECT_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_HV to BrandInfo(
                        brandCode = BrandConstants.BRAND_HV,
                        brandName = BrandConstants.BRAND_HV_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_hv_10,
                        primaryButtonColor = R.color.brand_hv_primary_button,
                        iconColor = R.color.brand_hv_icon,
                        textLinkColor = R.color.brand_hv_text_link,
                        backgroundColor = R.color.brand_hv_background,
                        brandActionColor = R.color.brand_action_dark,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_MG to BrandInfo(
                        brandCode = BrandConstants.BRAND_MG,
                        brandName = BrandConstants.BRAND_MG_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_mg_10,
                        primaryButtonColor = R.color.brand_mg_primary_button,
                        iconColor = R.color.brand_mg_icon,
                        textLinkColor = R.color.brand_mg_text_link,
                        backgroundColor = R.color.brand_mg_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_BA to BrandInfo(
                        brandCode = BrandConstants.BRAND_BA,
                        brandName = BrandConstants.BRAND_BA_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_ba_10,
                        primaryButtonColor = R.color.brand_ba_primary_button,
                        iconColor = R.color.brand_ba_icon,
                        textLinkColor = R.color.brand_ba_text_link,
                        backgroundColor = R.color.brand_ba_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_XF to BrandInfo(
                        brandCode = BrandConstants.BRAND_XF,
                        brandName = BrandConstants.BRAND_XF_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_xf_10,
                        primaryButtonColor = R.color.brand_xf_primary_button,
                        iconColor = R.color.brand_xf_icon,
                        textLinkColor = R.color.brand_xf_text_link,
                        backgroundColor = R.color.brand_xf_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_MIDSCALE_LABEL,
                        showRitzContent = false
                ),
                BrandConstants.BRAND_SN to BrandInfo(
                        brandCode = BrandConstants.BRAND_SN,
                        brandName = BrandConstants.BRAND_SN_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_sn_10,
                        primaryButtonColor = R.color.brand_sn_primary_button,
                        iconColor = R.color.brand_sn_icon,
                        textLinkColor = R.color.brand_sn_text_link,
                        backgroundColor = R.color.brand_sn_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LONGER_STAYS_LABEL,
                        showRitzContent = false
                ),

                // Specific marsha codes
                BrandConstants.PROPERTY_CODE_ARTS_BARCELONA to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_hotel_arts_barcelona_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_AL_BUSTAN_PALACE to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_al_bustan_palace_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_SHARQ_VILLAGE_SPA to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_sharq_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_PEHNA_LONGA to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_penha_longa_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_MONTREAL to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        // Using a webp file for this logo because the SVG generates a path that is too
                        // long for Android and UX was unable to modify it to resolve this
                        brandLogoResourceId = R.drawable.ic_brand_rc_montreal_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_WAIKIKI to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_residences_waikiki_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_SAN_JOSE_DEL_CABO to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_san_jose_del_cabo_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_RESERVE_DORADO_BEACH to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_dorado_beach_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_RESERVE_PHULAY_BAY to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_phulay_bay_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_RESERVE_MANDAPA to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_mandapa_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.PROPERTY_CODE_RC_RESERVE_RISSAI to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rc_rissai_10,
                        primaryButtonColor = R.color.brand_rz_primary_button,
                        iconColor = R.color.brand_rz_icon,
                        textLinkColor = R.color.brand_rz_text_link,
                        backgroundColor = R.color.brand_rz_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_PREMIUM_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.LOCAL_CODE_RZR to BrandInfo(
                        brandCode = BrandConstants.BRAND_RZ,
                        brandName = BrandConstants.BRAND_RZ_NAME,
                        brandLogoResourceId = R.drawable.ic_brand_rzr_10,
                        primaryButtonColor = R.color.brand_rzr_primary_button,
                        iconColor = R.color.brand_rzr_icon,
                        textLinkColor = R.color.brand_rzr_text_link,
                        backgroundColor = R.color.brand_rzr_background,
                        brandActionColor = R.color.brand_action_reverse,
                        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
                        showRitzContent = true
                ),
                BrandConstants.BRAND_CM to BrandInfo(
                    brandCode = BrandConstants.BRAND_CM,
                    brandName = BrandConstants.BRAND_CM_NAME,
                    brandLogoResourceId = R.drawable.ic_brand_cm_10,
                    primaryButtonColor = R.color.brand_cm_primary_button,
                    iconColor = R.color.brand_cm_icon,
                    textLinkColor = R.color.brand_cm_text_link,
                    backgroundColor = R.color.brand_cm_background,
                    brandActionColor = R.color.brand_action_reverse,
                    brandTierResId = R.string.BRANDS_SELECT_LABEL,
                    showRitzContent = false
                ),
        )
    }
}
