package com.marriott.mrt.v10.features.web.standard.view

import androidx.navigation.fragment.findNavController

/**
 * A Fragment that extends [StandardWebViewFragment] to customize the behavior of the close action.
 */
class ViewTermsWebViewFragment : StandardWebViewFragment() {

    /**
     * Overrides the default close behavior of [StandardWebViewFragment].
     * This method navigates up in the navigation stack using the [findNavController] method.
     */
    override fun close() {
        findNavController().navigateUp()
    }
}
