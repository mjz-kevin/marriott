package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository

/**
 * DebugMenuEasterEgg is a generic item holding blank space that can be added to the end of any RV.
 * Tapping on this in the correct way will enable the hidden debug menu LC,RC, LC, LC, RC, RC, LLC, LRC.
 */
class DebugMenuEasterEgg(
        private val debugRepo: DebugRepository
) : GenericItem() {

    override fun getLayoutId() = R.layout.platform_item_debug_easter_egg_10

    /**
     * Called by view once the sequence is completed.
     */
    fun onClickSequenceCompleted() {
        debugRepo.setDebugMenuEnabled(true)
    }
}
