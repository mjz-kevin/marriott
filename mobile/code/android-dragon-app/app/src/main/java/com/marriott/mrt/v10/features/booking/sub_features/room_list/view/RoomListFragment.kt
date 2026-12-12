package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commitNow
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.RoomListOnePageFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

const val ROOM_LIST_FRAGMENT_TAG = "RoomListFragment"

/**
 * Proxy fragment that routes to either [LegacyRoomListFragment] (two-page RLM)
 * or [RoomListOnePageFragment] (one-page RLM) based on [FeatureFlagEntry.MRT_ONE_PAGE_RLM].
 */
@AndroidEntryPoint
class RoomListFragment : Fragment() {

    @Inject
    lateinit var featureFlagRepository: FeatureFlagRepository

    private var childFragmentJob: Deferred<Fragment>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            return
        }

        childFragmentJob = lifecycleScope.async {
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_ONE_PAGE_RLM)) {
                RoomListOnePageFragment()
            } else {
                LegacyRoomListFragment()
            }.apply { arguments = this@RoomListFragment.arguments }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_room_list_host, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            childFragmentJob?.await()?.let { childFragment ->
                if (childFragmentManager.findFragmentById(R.id.room_list_host) != null) {
                    return@launch
                }
                childFragmentManager.commitNow {
                    replace(R.id.room_list_host, childFragment)
                }
            }
        }
    }
}
