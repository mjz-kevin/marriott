package com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentCustomizeYourStayDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.ADAUtils
import com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model.CustomizeYourStayEvents
import com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model.CustomizeYourStayViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Page used to display the Non Room Products available for the reservation
 *
 * https://www.figma.com/design/d2I6uuxAkOe5ubFx8j04V0/Trips-NRP?node-id=2023-10361&p=f&t=ohhtEakHKwCjQQZY-0
 */
@AndroidEntryPoint
class CustomizeYourStayDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<TripsFragmentCustomizeYourStayDialog10Binding, CustomizeYourStayViewModel>() {

    override fun bindingInflater(): Inflater<TripsFragmentCustomizeYourStayDialog10Binding> {
        return TripsFragmentCustomizeYourStayDialog10Binding::inflate
    }

    override val viewModel: CustomizeYourStayViewModel by viewModels()
    private val args: CustomizeYourStayDialogFragmentArgs by navArgs()

    @Inject
    lateinit var webController: WebController

    companion object {
        private const val ADA_DELAY: Long = 1000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                confirmationNumber = args.tripId,
                propertyCode = args.propertyCode,
                brandCode = args.brandCode
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                CustomizeYourStayEvents.NavigateUp -> navigateUp()
                is CustomizeYourStayEvents.NavigateToWebView -> startWebView(event.url)
                is CustomizeYourStayEvents.DisplayToast -> displayToast(
                        event.message,
                        event.isError,
                        event.persistToast
                )
            }
        }

        /**
         * This enforces the Talk Back to read out the NRP Screen Title first
         * ADA_DELAY is need for it to work properly
         */
        ADAUtils.tryAccessibilityFocusWithDelay(
                binding.customizeYourStayHeaderText,
                ADA_DELAY
        )

        /**
         * Used to add header for RV
         */
        binding.customizeYourStayRecyclerView.addItemDecoration(
                GenericSectionDecorator(isSticky = true)
        )
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    CustomizeYourStayDialogFragmentDirections.actionLaunchWeb(url)
            )
        }
    }

    /**
     * Displays a toast message with an action button to dismiss.
     *
     * @param message the message.
     * @param isError if the message should be shown in the style of an error
     * @param persistToast if the message should persist after navigation
     */
    private fun displayToast(message: String, isError: Boolean, persistToast: Boolean) =
            with(MRTSnackbar) {
                val view = if (persistToast) {
                    requireActivity()
                            .window
                            .decorView
                            .rootView
                } else {
                    requireView()
                }
                if (isError) {
                    makeAlertWithUserDismiss(view, message)
                } else {
                    makeMessageWithUserDismiss(view, message)
                }.show()
            }
}
