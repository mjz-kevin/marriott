package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.AmbassadorElitePetsViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains the UI for [AmbassadorElitePetsFragment] screen
 * Invision Link : @see [this](https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/cla9qhaug003s01x63zmcfm31/play)
 *
 */
@AndroidEntryPoint
class AmbassadorElitePetsFragment :
        MarriottBaseComposeFragment<AmbassadorElitePetsViewModel>() {

    companion object {
        const val KEY_SAVE_PETS_RESULT = "savePetsResult"
    }

    override val viewModel: AmbassadorElitePetsViewModel by viewModels()

    private val args by navArgs<AmbassadorElitePetsFragmentArgs>()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AmbassadorElitePetsView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AmbassadorElitePetsEvent.NavigateBack -> navigateBack()
                is AmbassadorElitePetsEvent.ApiFailureEvent -> displayErrorMessage(it.errorMessage)
                is AmbassadorElitePetsEvent.SavePetsEvent -> onSaveResult(it.ambassadorPets)
            }
        }
        viewModel.initPets(args.pets?.toList())
    }

    private fun onSaveResult(ambassadorPetsInfo: List<AmbassadorPersonalInfoModel.Pet>) {
        findNavController().setNavigationResult(KEY_SAVE_PETS_RESULT, ambassadorPetsInfo)
        navigateBack()
    }
}
