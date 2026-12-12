package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.view.AmbassadorEliteChildrenFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.PersonalInformationEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.view.AmbassadorElitePetsFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.AmbassadorElitePreferencesLandingFragment
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains UI and Click Events for Ambassador Personal Information Fragment
 * Invision Link: https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/cl9ypa7z000e3010sfjhn9r6p/play
 */
@AndroidEntryPoint
class AmbassadorPersonalInfoFragment :
        MarriottBaseComposeFragment<AmbassadorPersonalInfoViewModel>() {

    override val viewModel: AmbassadorPersonalInfoViewModel by viewModels()

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AmbassadorPersonalInfoView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is PersonalInformationEvent.NavigateBackEvent -> confirmAndNavigate()
                is PersonalInformationEvent.NavigateToAmbassadorPetsFragment -> navigateToAmbassadorPetsFragment(
                        it.ambassadorPets
                )

                is PersonalInformationEvent.NavigateToAmbassadorChildrenFragment -> navigateToAmbassadorChildrenFragment(
                        it.ambassadorChildren
                )

                PersonalInformationEvent.ShowSuccessEvent -> {
                    dismissKeyboard()
                    sendSuccessStatus()
                }

                is PersonalInformationEvent.DisplayErrorEvent -> displayErrorMessage(it.errorMessage)
            }
        }

        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : androidx.activity.OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        isEnabled = false
                        viewModel.onBackClicked()
                    }
                }
        )

        getNavigationResult()
    }

    private fun getNavigationResult() {
        // observe nav result to be notified when a pets item is selected
        findNavController().getNavigationResult<List<AmbassadorPersonalInfoModel.Pet>>(
                AmbassadorElitePetsFragment.KEY_SAVE_PETS_RESULT
        )
                ?.observe(viewLifecycleOwner) { petsList ->
                    viewModel.updatePets(petsList)
                    // clear possible item result which could exist if the pets was used already
                    findNavController().removeNavigationResult<List<AmbassadorPersonalInfoModel.Pet>>(
                            AmbassadorElitePetsFragment.KEY_SAVE_PETS_RESULT
                    )
                }

        // observe nav result to be notified when a children item is selected
        findNavController().getNavigationResult<List<AmbassadorPersonalInfoModel.Children>>(
                AmbassadorEliteChildrenFragment.KEY_SAVE_CHILDREN_RESULT
        )
                ?.observe(viewLifecycleOwner) { childrenList ->
                    viewModel.updateChildren(childrenList)
                    // clear possible item result which could exist if the children was used already
                    findNavController().removeNavigationResult<List<AmbassadorPersonalInfoModel.Children>>(
                            AmbassadorEliteChildrenFragment.KEY_SAVE_CHILDREN_RESULT
                    )
                }
    }

    private fun navigateToAmbassadorChildrenFragment(ambassadorChildren: List<AmbassadorPersonalInfoModel.Children>?) {
        findNavController().navigateSafe(
                AmbassadorPersonalInfoFragmentDirections.actionAmbassadorPersonalInfoFragmentToAmbassadorEliteChildrenFragment(
                        ambassadorChildren?.toTypedArray()
                )
        )
    }

    private fun navigateToAmbassadorPetsFragment(ambassadorPets: List<AmbassadorPersonalInfoModel.Pet>?) {
        findNavController().navigateSafe(
                AmbassadorPersonalInfoFragmentDirections.actionAmbassadorPersonalInfoFragmentToAmbassadorPetsFragment(
                        ambassadorPets?.toTypedArray()
                )
        )
    }

    private fun sendSuccessStatus() {
        with(findNavController()) {
            setNavigationResult(AmbassadorElitePreferencesLandingFragment.AMBASSADOR_PREFERENCES_UPDATE_RESULT, true)
            navigateUp()
        }
    }

    private fun showExitConfirmationDialog() {
        context?.simpleDialog(
                title = resources.getString(R.string.SAVE_PREFERENCES_CONFIRMATION_TITLE),
                body = resources.getString(R.string.SAVE_PREFERENCES_CONFIRMATION_BODY),
                positive = resources.getString(R.string.GENERAL_SAVE_BUTTON),
                negative = resources.getString(R.string.BUTTON_ACCESSIBILITY_LABEL_EXIT),
                cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> {
                    viewModel.onSaveClicked()
                }

                DialogSelection.Negative -> {
                    findNavController().navigateUp()
                }

                DialogSelection.Cancel -> {
                }
            }
        }
    }

    private fun confirmAndNavigate() {
        if (!viewModel.hasUIChanges()) {
            findNavController().navigateUp()
        } else {
            showExitConfirmationDialog()
        }
    }
}
