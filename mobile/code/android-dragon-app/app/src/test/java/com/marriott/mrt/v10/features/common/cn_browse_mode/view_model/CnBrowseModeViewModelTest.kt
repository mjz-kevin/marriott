package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeBenefitsItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeBrandsItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeFooterItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeHeaderItem
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter.CnBrowseModeSectionTitleItem
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.Test

class CnBrowseModeViewModelTest :
    MarriottBaseViewModelTest<CnBrowseModeState, CnBrowseModeEvent, CnBrowseModeViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)

    override fun viewModelProvider(): CnBrowseModeViewModel = CnBrowseModeViewModel(contentResolver)

    @Test
    fun `Given Cn browse mode page is loaded when building initial state then the list items will be built`() {
        //Given
        mockkObject(MainApplication)
        every { MainApplication.getInstance() } returns mainApplication
        every { mainApplication.brandInfo } returns brandInfo
        every { brandInfo.getBrandName("EB") } returns "EDITION"
        every { brandInfo.getBrandTierResId("EB") } returns R.string.BRANDS_LUXURY_LABEL
        every { brandInfo.getBrandName("GE") } returns "Gaylord Hotels"
        every { brandInfo.getBrandTierResId("GE") } returns R.string.BRANDS_PREMIUM_LABEL
        every { brandInfo.getBrandName("OX") } returns "MOXY Hotels"
        every { brandInfo.getBrandTierResId("OX") } returns R.string.BRANDS_SELECT_LABEL
        every { brandInfo.getBrandName("RI") } returns "Residence Inn"
        every { brandInfo.getBrandTierResId("RI") } returns R.string.BRANDS_LONGER_STAYS_LABEL
        setupViewModel()
        //When

        val viewState = viewModel.buildInitialState()

        //Then
        viewState.listItems[0] is CnBrowseModeHeaderItem
        viewState.listItems[1] is CnBrowseModeSectionTitleItem
        viewState.listItems[2] is CnBrowseModeBenefitsItem
        viewState.listItems[3] is CnBrowseModeSectionTitleItem
        viewState.listItems[4] is CnBrowseModeBrandsItem
        viewState.listItems[5] is CnBrowseModeBrandsItem
        viewState.listItems[6] is CnBrowseModeBrandsItem
        viewState.listItems[7] is CnBrowseModeBrandsItem
        viewState.listItems[8] is CnBrowseModeFooterItem

        unmockkObject(MainApplication)
    }
}
