package com.marriott.mrt.v10.features.booking.sub_features.studio_res

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResEvents
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResState
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResViewModel
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class StudioResViewModelTest : MarriottBaseViewModelTest<StudioResState, StudioResEvents, StudioResViewModel>() {

    private val contentResolver: MRTContentResolver = mockk()
    private val sharedPrefsRepository: BookingSharedPrefsRepository = mockk()

    override fun viewModelProvider(): StudioResViewModel = StudioResViewModel(
            contentResolver = contentResolver,
            sharedPref = sharedPrefsRepository
    )

    @Test
    fun `given VM is start when bulletlist is empty then confirm viewState`() {
        setUpStudioRes()

        super.setupViewModel()
        verifyState(
                StudioResState(
                        headerText = R.string.STUDIO_RES_HEADER,
                        bulletItems = contentResolver.getStringArray(R.array.STUDIO_RES_ARRAY).map {
                            BookingFeatureBulletTileItem(it)
                        },
                        isChecked = false
                ),
        )
    }

    private fun setUpStudioRes() {
        every {
            contentResolver.getStringArray(
                    any()
            )
        } returns emptyArray<String>()

        every {
            sharedPrefsRepository.getStudioResShowDialogFlag()
        } returns false
    }
}
