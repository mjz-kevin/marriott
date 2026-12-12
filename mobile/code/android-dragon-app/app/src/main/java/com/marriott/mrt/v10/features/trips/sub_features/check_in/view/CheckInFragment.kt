package com.marriott.mrt.v10.features.trips.sub_features.check_in.view

import android.os.Bundle
import android.view.View
import androidx.core.view.doOnLayout
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentCheckIn10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.CheckInEvents
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.CheckInViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckInFragment :
    MarriottBaseViewDataBindingFragment<NomadFragmentCheckIn10Binding, CheckInViewModel>() {

    private var currentBottomSheetState = BottomSheetBehavior.STATE_HALF_EXPANDED
    private val args: CheckInFragmentArgs by navArgs()

    companion object {
        private const val PEEK_HEIGHT_PERCENT = 0.80
        const val CHECK_IN_CONFIRMATION_NUMBER = "confirmationNumber"
        const val CHECK_IN_SOURCE_PAGE_NAME = "originPageName"
    }

    override fun bindingInflater(): Inflater<NomadFragmentCheckIn10Binding> =
            NomadFragmentCheckIn10Binding::inflate

    override val viewModel: CheckInViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                confirmationNumber = args.confirmationNumber,
                sourcePageName = args.originPageName,
                isFromPush = args.isFromPush
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomSheet()
        setupHero()
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                CheckInEvents.NavigateBack -> {
                    navigateBack()
                }
            }
        }
    }

    private fun setupBottomSheet() {
        val bottomBehavior = BottomSheetBehavior.from(binding.checkInBottomSheetLayout)
        bottomBehavior.state = currentBottomSheetState

        binding.checkInCoordinatorLayout.doOnLayout {
            bottomBehavior.setPeekHeight(
                    (binding.checkInCoordinatorLayout.height * PEEK_HEIGHT_PERCENT).toInt()
            )
        }
    }

    private fun setupHero() {
        val pixelHeight = DeviceUtils.pxHeightForDevice(
                binding.checkInHeaderLayout.checkInHeaderConstraintLayout.context,
                R.dimen.hero_height_thirty_five_percent
        )
        binding.checkInHeaderLayout.checkInHeaderConstraintLayout.updateLayoutParams {
            height = pixelHeight
        }
    }
}
