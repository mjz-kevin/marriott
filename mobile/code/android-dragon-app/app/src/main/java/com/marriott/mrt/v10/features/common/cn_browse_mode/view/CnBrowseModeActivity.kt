package com.marriott.mrt.v10.features.common.cn_browse_mode.view

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformActivityBrowseModeCn10Binding
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.CnBrowseModeEvent
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.CnBrowseModeViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar

class CnBrowseModeActivity : AppCompatActivity() {

    private lateinit var binding: PlatformActivityBrowseModeCn10Binding
    private val viewModel: CnBrowseModeViewModel by viewModels {
        CnBrowseModeViewModelFactory(MRTContentResolverImpl(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.platform_activity_browse_mode_cn_10)
        binding.viewModel = viewModel
        enableFullScreen(binding.root)
        displayAlert()

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                CnBrowseModeEvent.NavigateBack -> finish()
            }
        }
    }

    private fun enableFullScreen(rootView: View) {
        WindowCompat.setDecorFitsSystemWindows(window, false) // Required on Android R and below.

        val controller = WindowCompat.getInsetsController(window, rootView)

        // Configure the behavior of the hidden system bars
        controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun displayAlert() {
        MRTSnackbar.makeMessageAutoDismiss(
                binding.root,
                R.string.BROWSE_MODE_PRIVACY_POLICY_DESCRIPTION,
                Snackbar.LENGTH_INDEFINITE
        ).addAction(R.string.BROWSE_MODE_AGREE, listener = {
            finish()
        }).show()
    }
}

private class CnBrowseModeViewModelFactory(
        val contentResolver: MRTContentResolver
) : ViewModelProvider.NewInstanceFactory() {

    @SuppressWarnings("kotlin:S6530") //we are unable to remove this unchecked cast.
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CnBrowseModeViewModel(contentResolver) as T
    }
}
