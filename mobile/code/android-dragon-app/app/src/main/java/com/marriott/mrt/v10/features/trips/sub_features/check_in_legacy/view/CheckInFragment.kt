package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view

import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.map
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openSecuritySettings
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentCheckInOld10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.common.timepicker.view.TimePickerDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInDialogMessage
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.CheckInErrorSnackBar
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInEvents
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions.MobileKeyPermissionsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

@AndroidEntryPoint
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInFragment :
    MarriottBaseViewDataBindingFragment<NomadFragmentCheckInOld10Binding, CheckInViewModel>(),
        TimePickerDialogFragment.TimePickerCallback {

    override val viewModel: CheckInViewModel by viewModels()

    private val mkPermissionsViewModel: MobileKeyPermissionsViewModel by viewModels()

    val args: CheckInFragmentArgs by navArgs()

    @Inject
    lateinit var webController: WebController

    private val permissions =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionMap ->
                val permissions = permissionMap.mapValues { permission ->
                    val previouslyAttempted = !ActivityCompat.shouldShowRequestPermissionRationale(
                            requireActivity(),
                            permission.key
                    )
                    Pair(permission.value, previouslyAttempted)
                }
                mkPermissionsViewModel.permissionsReceived(permissions) { viewModel.onMobileKeyPermissionsGranted() }
            }

    companion object {
        const val CHECK_IN_CONFIRMATION_NUMBER = "tripId"
        const val CHECK_IN_SOURCE_PAGE_NAME = "originPageName"
    }

    override fun bindingInflater(): Inflater<NomadFragmentCheckInOld10Binding> {
        return NomadFragmentCheckInOld10Binding::inflate
    }

    override fun getSignInDestinationId() = R.id.tripsSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                confirmationNumber = args.tripId,
                sourcePageName = args.originPageName,
                isFromPush = args.isFromPush
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backPressedCallback = object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                viewModel.navigateBack()
            }
        }
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, backPressedCallback)

        observeActionDialogResult()

        mkPermissionsViewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                is MobileKeyPermissionsEvent.PermissionError -> displayPermissionError(
                        event.title,
                        event.message,
                        event.positiveText
                )

                is MobileKeyPermissionsEvent.ShowActionDialog -> navigateToActionDialog(
                        event.icon,
                        event.title,
                        event.subtitle,
                        event.positiveButton,
                        event.negativeButton,
                        event.brandCode
                )

                is MobileKeyPermissionsEvent.RequestMobileKeyPermissions -> permissions.launch(
                        DeviceUtils.mobileKeyPermissions
                )

                is MobileKeyPermissionsEvent.NavigateToSecuritySettings -> context?.openSecuritySettings()
            }
        }

        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                CheckInEvents.NavigateBack -> {
                    backPressedCallback.isEnabled = false
                    navigateBack()
                }

                CheckInEvents.ResetMotionLayoutToExpanded -> binding.checkInMotionLayout.progress = 0f
                CheckInEvents.NavigateToMobileKeyTutorial -> navigateToMobileKeyTutorial()
                CheckInEvents.NavigateToMFAOptIn -> navigateToMultiFactorAuthentication()

                CheckInEvents.ClearStaySelections -> clearStaySelections()
                is CheckInEvents.ScrollToItemPosition -> scrollToRecyclerViewItem(event.itemPosition)
                is CheckInEvents.DisplayDialogMessage -> displayDialogMessage(event.dialogMessage)
                is CheckInEvents.DisplayErrorSnackBar -> displaySnackBarAlert(event.snackBarError)
                is CheckInEvents.NavigateToArrivalTimeDialog -> navigateToArrivalDialog(
                        event.startDate,
                        event.minTime,
                        event.maxTime,
                        event.timeZone,
                        event.default
                )

                is CheckInEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.errorMessage,
                        navigateBack = false
                )

                is CheckInEvents.ShowActionDialog -> navigateToActionDialog(
                        event.icon,
                        event.title,
                        event.subtitle,
                        event.positiveButton,
                        event.negativeButton,
                        event.brandCode
                )
                // CheckInConfirmation
                is CheckInEvents.NavigateToMap ->
                    startMapIntent(event.lat, event.long, event.name, event.address, event.countryCode)

                is CheckInEvents.NavigateToPhoneCall -> startPhoneCallIntent(event.phoneNumber)
                is CheckInEvents.NavigateToGuestExperience -> navigateToGuestExperience(event.tripId)
                is CheckInEvents.NavigateToCoBrandWebView -> startCoBrandWebView(event.url)
                is CheckInEvents.ShowMobileKeyAccessPrompts -> mkPermissionsViewModel.initiateMobileKeyAccessPrompts(
                        event.brandCode.orEmpty(),
                        event.analyticsPageName
                )
            }
        }
        viewModel.viewState
                .map { it.headerIcon }.distinctUntilChanged()
                .observe(viewLifecycleOwner) { headerIcon ->
                    ContextCompat.getDrawable(requireContext(), headerIcon)?.let { drawable ->
                        binding.includedHeaderLayout.collapsableHeaderBackImageView.setImageDrawable(drawable)
                        viewModel.viewState.value?.headerIconContentDescription?.let { contentDescriptionRes ->
                            binding.includedHeaderLayout.collapsableHeaderBackImageView.contentDescription = getString(contentDescriptionRes)
                        }
                    }
                }

        viewModel.viewState
                .map { it.backgroundColor }.distinctUntilChanged()
                .observe(viewLifecycleOwner) { backgroundColor ->
                    ContextCompat.getColor(requireContext(), backgroundColor).let { colorInt ->
                        binding.checkInMotionLayout.setBackgroundColor(colorInt)
                        binding.includedHeaderLayout.collapsableHeaderBackGroundView.setBackgroundColor(colorInt)
                    }
                }

        observeActionDialogResult()
    }

    private fun clearStaySelections() {
        binding.staySelections.anchorView.adapter?.notifyDataSetChanged()
    }

    override fun onTimeSelected(selectedDateTime: Calendar) {
        viewModel.setCheckInArrivalTimeSelections(selectedDateTime = selectedDateTime)
    }

    /**
     * Call this function to display the arrival time picker.
     *
     * @param startDate the trip's start date.
     * @param minTime the earliest time the guest may select.
     * @param maxTime the latest time the guest may select.
     * @param default the default selected time.
     */
    private fun navigateToArrivalDialog(
            startDate: Calendar,
            minTime: Calendar,
            maxTime: Calendar,
            timeZone: TimeZone,
            default: Calendar
    ) {
        val dialogFragment = TimePickerDialogFragment.newInstance(
                startDate = startDate,
                lowerBoundTime = minTime,
                upperBoundTime = maxTime,
                timeZone = timeZone,
                defaultTime = default
        )
        dialogFragment.callback = this
        dialogFragment.show(
                requireActivity().supportFragmentManager,
                TimePickerDialogFragment.TAG
        )
    }

    /**
     * When stay selections have an error auto scroll to that location
     */
    private fun scrollToRecyclerViewItem(itemPosition: Int) {
        (binding.checkIn.anchorView.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(
            itemPosition,
            0
        )
    }

    /**
     * This function displays a native Android dialog
     *
     * @param dialogMessage - Displays a prompt for the user to interact with
     */
    private fun displayDialogMessage(dialogMessage: CheckInDialogMessage) {
        this.context?.simpleDialog(
                title = dialogMessage.title,
                body = dialogMessage.body,
                positive = dialogMessage.positiveButton,
                negative = dialogMessage.negativeButton,
                cancelable = dialogMessage.isCancelable,
                dialogCallback = { dialogSelection ->
                    when (dialogSelection) {
                        DialogSelection.Positive -> dialogMessage.positiveButtonCallback?.invoke()
                        DialogSelection.Negative -> dialogMessage.negativeButtonCallback?.invoke()
                        DialogSelection.Cancel -> {}
                    }
                }
        )
    }

    /**
     * This function displays a customized snackbar message.
     *
     * @param errorSnackBar the error message to display
     */
    private fun displaySnackBarAlert(errorSnackBar: CheckInErrorSnackBar) {
        MRTSnackbar.makeAlertWithUserDismiss(this.requireView(), errorSnackBar.errorMessage).show()
    }

    private fun displayPermissionError(@StringRes title: Int, @StringRes message: Int, @StringRes positiveText: Int) =
            context?.simpleDialog(
                    title = title,
                    body = message,
                    positive = positiveText,
                    negative = R.string.GENERAL_DISMISS_BUTTON
            ) { selection ->
                if (selection == DialogSelection.Positive) {
                    if (positiveText == R.string.LABEL_ALLOW_OPT_IN) {
                        permissions.launch(DeviceUtils.mobileKeyPermissions)
                    } else {
                        // navigate the user to their app settings to grant permission there.
                        context?.openApplicationSettings()
                    }
                }
            }

    private fun navigateToActionDialog(
            @DrawableRes icon: Int,
            @StringRes title: Int,
            @StringRes subtitle: Int,
            @StringRes button: Int,
            @StringRes negativeButton: Int?,
            brandCode: String
    ) = ActionDialogFragmentArgs(
                    brandCode = brandCode,
                    iconRes = icon,
                    titleRes = title,
                    subtitleRes = subtitle,
                    buttonRes = button,
                    negativeButtonRes = negativeButton.getOrDefault()
            ).let {
                findNavController().navigateSafeNestedGraph(
                        nestedGraphId = R.id.shared_components_10,
                        resId = R.id.actionDialogFragment,
                        args = it.toBundle(),
                )
            }

    /**
     * This function navigates to the mobile key screen
     */
    private fun navigateToMobileKeyTutorial() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyTutorialFragment
        )
    }

    private fun navigateToMultiFactorAuthentication() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mfa_10,
                resId = R.id.mfaFragment,
                args = MFAFragmentArgs(
                        navigateTo = CheckInFragment::class.simpleName.orEmpty(),
                        shouldUpdateAuthPref = true,
                        isMFAEnabled = true
                ).toBundle()
        )
    }

    private fun observeActionDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(ActionDialogFragment.ACTION_DIALOG_RESULT)
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            val handled = mkPermissionsViewModel.handleAction(
                                    titleRes = result.titleRes,
                                    isPositivePress = result.positivePressed,
                                    pageName = viewModel.analyticsPageName
                            )
                            if (!handled) {
                                viewModel.handleAction(
                                        titleRes = result.titleRes,
                                        isPositivePress = result.positivePressed
                                )
                            }
                            findNavController().setNavigationResult(ActionDialogFragment.ACTION_DIALOG_RESULT, null)
                        }
                    }

    //Check-In Confirmation
    private fun startMapIntent(lat: Double, long: Double, name: String, address: String, countryCode: String) =
            DeviceUtils.Intents.openMaps(lat, long, name, address, countryCode)?.let {
                startActivity(it)
            }

    private fun startPhoneCallIntent(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun navigateToGuestExperience(confirmationNumber: String) = findNavController().navigateSafe(
            CheckInFragmentDirections.actionLegacyCheckInFragmentToGuestExperienceFragment(confirmationNumber)
    )

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun startCoBrandWebView(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    CheckInFragmentDirections.actionLegacyCheckInFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }

    override fun bindViewModel() {
        super.bindViewModel()
        val recyclerView = binding.checkInConfirmation.checkInConfirmationRecyclerview
        recyclerView.addItemDecoration(
                GenericDividerItemDecoration(
                        binding.root.context,
                        R.drawable.divider_horizontal_thin_10,
                        margin = R.dimen.space_xlarge
                )
        )
    }
}
