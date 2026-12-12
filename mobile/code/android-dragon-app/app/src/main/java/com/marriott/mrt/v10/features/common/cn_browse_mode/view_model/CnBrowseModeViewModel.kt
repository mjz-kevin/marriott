package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.BenefitItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.BrandTileItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeBenefitsItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeBrandsItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeFooterItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeHeaderItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeSectionTitleItem
import javax.inject.Inject

class CnBrowseModeViewModel @Inject constructor(val contentResolver: MRTContentResolver) :
    MarriottBaseViewModel<CnBrowseModeState, CnBrowseModeEvent>(),
    BrowseModeAction {

    companion object {
        private val orderedLuxuryBrands = listOf(
            BrandConstants.BRAND_EB,
            BrandConstants.BRAND_JW,
            BrandConstants.BRAND_XR,
            BrandConstants.BRAND_LC,
            BrandConstants.BRAND_RZ,
            BrandConstants.BRAND_WH
        )
        private val orderedPremiumBrands = listOf(
            BrandConstants.BRAND_AK,
            BrandConstants.BRAND_DE,
            BrandConstants.BRAND_DS,
            BrandConstants.BRAND_GE,
            BrandConstants.BRAND_MD,
            BrandConstants.BRAND_MC,
            BrandConstants.BRAND_MB,
            BrandConstants.BRAND_MG,
            BrandConstants.BRAND_BR,
            BrandConstants.BRAND_SI,
            BrandConstants.BRAND_TX,
            BrandConstants.BRAND_WI,
            BrandConstants.BRAND_OC
        )
        private val orderedSelectBrands = listOf(
            BrandConstants.BRAND_AR,
            BrandConstants.BRAND_AL,
            BrandConstants.BRAND_CY,
            BrandConstants.BRAND_FI,
            BrandConstants.BRAND_FP,
            BrandConstants.BRAND_CM,
            BrandConstants.BRAND_OX,
            BrandConstants.BRAND_PR,
            BrandConstants.BRAND_SH
        )
        private val orderedMidscaleBrands = listOf(
            BrandConstants.BRAND_XE,
            BrandConstants.BRAND_XF,
            BrandConstants.BRAND_SE
        )
        private val orderedLongerStaysBrands = listOf(
            BrandConstants.BRAND_BA,
            BrandConstants.BRAND_EL,
            BrandConstants.BRAND_ER,
            BrandConstants.BRAND_RS,
            BrandConstants.BRAND_RI,
            BrandConstants.BRAND_HV,
            BrandConstants.BRAND_TP
        )
    }

    override fun buildInitialState() = CnBrowseModeState(
        listItems = mutableListOf<GenericItem>().apply {
            add(CnBrowseModeHeaderItem(action = this@CnBrowseModeViewModel))
            add(
                CnBrowseModeSectionTitleItem(
                    contentResolver.getString(R.string.BROWSE_MODE_MEMBER_BENEFITS)
                )
            )
            add(buildBenefitsItem())
            add(
                CnBrowseModeSectionTitleItem(
                    contentResolver.getString(R.string.BROWSE_MODE_EXPLORE_OUR_BRANDS)
                )
            )
            buildBrandItem(
                orderedLuxuryBrands,
                R.string.BRANDS_LUXURY_LABEL
            )?.let { add(it) }
            buildBrandItem(
                orderedPremiumBrands,
                R.string.BRANDS_PREMIUM_LABEL
            )?.let { add(it) }
            buildBrandItem(
                orderedSelectBrands,
                R.string.BRANDS_SELECT_LABEL
            )?.let { add(it) }
            buildBrandItem(
                orderedMidscaleBrands,
                R.string.BRANDS_MIDSCALE_LABEL
            )?.let { add(it) }
            buildBrandItem(
                orderedLongerStaysBrands,
                R.string.BRANDS_LONGER_STAYS_LABEL
            )?.let { add(it) }
            add(CnBrowseModeFooterItem(action = this@CnBrowseModeViewModel))
        }
    )

    private fun buildBenefitsItem() = CnBrowseModeBenefitsItem(
        quickActionItems = listOf(
            BenefitItem(
                titleString = R.string.BROWSE_MODE_BENEFITS_WIFI,
                imageRes = R.drawable.ic_wifi_10,
                action = this@CnBrowseModeViewModel
            ),
            BenefitItem(
                titleString = R.string.BROWSE_MODE_BENEFITS_MEMBER_RATES,
                imageRes = R.drawable.ic_member_rates_10,
                action = this@CnBrowseModeViewModel
            ),
            BenefitItem(
                titleString = R.string.BROWSE_MODE_BENEFITS_MOBILE_KEY,
                imageRes = R.drawable.ic_mobile_key_10,
                action = this@CnBrowseModeViewModel
            ),
            BenefitItem(
                titleString = R.string.BROWSE_MODE_BENEFITS_FREE_NIGHTS,
                imageRes = R.drawable.ic_extra_free_nights_10,
                action = this@CnBrowseModeViewModel,
            )
        )
    )

    private fun buildBrandItem(
        brands: List<String>?,
        brandTierResId: Int
    ): CnBrowseModeBrandsItem? {
        val luxuryItem = brands?.map { brand ->
            buildBrand(getBrandLogoWithoutExclusions(brand))
        }

        return luxuryItem?.let {
            CnBrowseModeBrandsItem(
                brandTierId = brandTierResId,
                brandItems = luxuryItem.filterNotNull(),
            )
        }
    }

    @DrawableRes
    private fun getBrandLogoWithoutExclusions(brandCode: String?): Int? {
        return MainApplication.getInstance().brandInfo.getBrandLogoWithoutExclusions(brandCode)
    }

    private fun buildBrand(logoResId: Int?): BrandTileItem? = logoResId?.let {
        BrandTileItem(
            iconResId = it,
            contentResolver = contentResolver,
            action = this@CnBrowseModeViewModel
        )
    }

    /**
     * TO send a navigating back event
     */
    override fun onClicked() {
        sendEvent(CnBrowseModeEvent.NavigateBack)
    }
}

interface BrowseModeAction : GenericItemActionCallback {
    fun onClicked()
}
