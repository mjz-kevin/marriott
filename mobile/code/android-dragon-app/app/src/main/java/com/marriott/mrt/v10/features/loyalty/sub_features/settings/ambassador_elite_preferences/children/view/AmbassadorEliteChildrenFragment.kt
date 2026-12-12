package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.view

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
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains the UI for [AmbassadorEliteChildrenFragment] screen
 * Invision Link : @see [this](https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/clb5mngs8002701zce62t7g8l/play)
 *
 */
@AndroidEntryPoint
class AmbassadorEliteChildrenFragment :
        MarriottBaseComposeFragment<AmbassadorEliteChildrenViewModel>() {

    override val viewModel: AmbassadorEliteChildrenViewModel by viewModels()

    private val args by navArgs<AmbassadorEliteChildrenFragmentArgs>()

    companion object {
        const val KEY_SAVE_CHILDREN_RESULT = "saveChildrenResult"
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AmbassadorEliteChildrenView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AmbassadorEliteChildrenEvent.NavigateBack -> navigateBack()
                is AmbassadorEliteChildrenEvent.ApiFailureEvent -> displayErrorMessage(it.errorMessage)
                is AmbassadorEliteChildrenEvent.SavedChildrenEvent -> onSaveResult(it.ambassadorChildren)
            }
        }
        viewModel.initChildren(args.children?.toList())
    }

    private fun onSaveResult(ambassadorChildren: List<AmbassadorPersonalInfoModel.Children>) {
        with(findNavController()) {
            setNavigationResult(KEY_SAVE_CHILDREN_RESULT, ambassadorChildren)
            navigateBack()
        }
    }
}
