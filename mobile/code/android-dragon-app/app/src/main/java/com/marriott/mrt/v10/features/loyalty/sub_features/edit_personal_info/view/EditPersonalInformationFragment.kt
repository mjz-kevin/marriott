package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateListUtils
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateSelectionData
import com.marriott.mrt.v10.features.common.country_state.view.CountryOrStateListFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

@AndroidEntryPoint
class EditPersonalInformationFragment :
    MarriottBaseComposeFragment<EditPersonalInformationViewModel>() {

    companion object {
        const val SET_RESULT_PROFILE_SAVED = "SET_RESULT_PROFILE_SAVED"
    }

     val args: EditPersonalInformationFragmentArgs by navArgs()

    override val viewModel: EditPersonalInformationViewModel by viewModels()

    @Composable
    override fun Content() {
        EditPersonalInformationView(viewModel)
    }

    @Inject
    lateinit var webController: WebController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setArgs(args)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            handleEvents(event)
        }
        findNavController().getNavigationResult<CountryOrStateSelectionData>(
                CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
        )
                ?.observe(viewLifecycleOwner) { selectedCountryOrState ->
                    viewModel.setCountrySelection(
                            selectedCountryOrState.countryOrStateCode,
                            selectedCountryOrState.countryOrStateName,
                            selectedCountryOrState.regionCode
                    )
                    findNavController().removeNavigationResult<CountryOrStateSelectionData>(
                            CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
                    )
                }

        findNavController().getNavigationResult<CountryOrStateSelectionData>(
                CountryOrStateListUtils.KEY_STATE_SELECT_RESULT
        )
                ?.observe(viewLifecycleOwner) { selectedState ->
                    viewModel.setStateSelection(selectedState.countryOrStateCode, selectedState.countryOrStateName)
                }

    }

    override fun onDestroyView() {
        findNavController().removeNavigationResult<CountryOrStateSelectionData>(
                CountryOrStateListUtils.KEY_STATE_SELECT_RESULT
        )
        super.onDestroyView()
    }

    private fun handleEvents(event: EditPersonalInformationEvents) {
        when (event) {
            EditPersonalInformationEvents.DisplayDatePickerEvent -> {
                showDatePicker()
            }

            is EditPersonalInformationEvents.NavigateBackEvent -> setResultAndNavigateUp(
                    event.hasProfileSaved
            )

            EditPersonalInformationEvents.DisplayWeddingDate -> {
                showWeddingDatePicker()
            }

            EditPersonalInformationEvents.NavigateToRequestToDelete -> findNavController().navigateSafe(
                    R.id.action_editPersonalInformationFragment_to_cancelAndDeleteFragment
            )

            is EditPersonalInformationEvents.ShowErrorEvent -> showErrorMsg(event.errorMessage)

            is EditPersonalInformationEvents.NavigateToVisitHelpCenter -> openLinkInWebView(
                    event.url
            )

            is EditPersonalInformationEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)

            is EditPersonalInformationEvents.NavigateToCountryList -> navigateToCountryOrStateList(
                    selectedCountryCode = event.selectedCountryCode,
                    isRegionCodeSelect = event.isRegionCodeSelect,
                    isStateList = false
            )

            is EditPersonalInformationEvents.NavigateToStateList -> navigateToCountryOrStateList(
                    selectedCountryCode = event.selectedCountryCode,
                    isRegionCodeSelect = false,
                    isStateList = true
            )

            is EditPersonalInformationEvents.ShowVerifiedToastMessage -> {
                showMessageSnackbarWithUserDismiss(getString(R.string.EDIT_PERSONAL_INFORMATION_PROFILE))
            }
        }
    }

    private fun setResultAndNavigateUp(hasProfileSaved: Boolean) {
        if (hasProfileSaved) {
            findNavController().setNavigationResult(SET_RESULT_PROFILE_SAVED, hasProfileSaved)
        }
        findNavController().navigateUp()
    }

    private fun navigateToCountryOrStateList(
            selectedCountryCode: String,
            isRegionCodeSelect: Boolean,
            isStateList: Boolean
    ) {
        findNavController().navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.countryListFragment,
                args = CountryOrStateListFragmentArgs(
                        countryCode = selectedCountryCode,
                        isRegionCodeSelect = isRegionCodeSelect,
                        isStateList = isStateList
                ).toBundle()
        )
    }

    private fun showErrorMsg(errorMessage: String?) {
        val message = if (errorMessage.isNullOrBlank()) {
            getString(R.string.OOPS_SOMETHING_WENT_WRONG)
        } else {
            errorMessage
        }
        showAlertSnackbarWithUserDismiss(message)
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun showDatePicker() {
        MaterialDatePicker.Builder.datePicker()
                .setTitleText(resources.getString(R.string.EDIT_PROFILE_BIRTH_DATE_TITLE))
                .build().apply {
                    addOnPositiveButtonClickListener {
                        // Set Calendar in UTC timezone
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = it
                        viewModel.setDOB(calendar.time)
                    }
                }.show(
                        requireActivity().supportFragmentManager,
                        EditPersonalInformationFragment::class.java.toString()
                )
    }

    private fun showWeddingDatePicker() {
        activity?.let {
            val constraintsBuilder =
                    CalendarConstraints.Builder()
                            .setValidator(DateValidatorPointBackward.now())
            MaterialDatePicker.Builder.datePicker()
                    .setTitleText(
                            resources.getString(R.string.EDIT_PROFILE_WEDDING_ANNIVERSARY_TITLE)
                    )
                    .setCalendarConstraints(constraintsBuilder.build())
                    .build().apply {
                        addOnPositiveButtonClickListener {
                            // Set Calendar in UTC timezone
                            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            calendar.timeInMillis = it
                            viewModel.setWeddingDate(calendar.time)
                        }
                    }.show(
                            it.supportFragmentManager,
                            EditPersonalInformationFragment::class.java.toString()
                    )
        }
    }

    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EditPersonalInformationFragmentDirections.actionEditPersonalInformationFragmentToWebViewFragment(
                            destinationUrl
                    )
            )
        }
    }

}
