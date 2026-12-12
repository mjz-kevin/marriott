package com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view.adapter_model.FreeNightAwardInfoTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FreeNightAwardsInfoViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<FreeNightAwardsInfoState, FreeNightAwardsInfoEvents>() {

    companion object {
        private val TAG: String by lazy { FreeNightAwardsInfoViewModel::class.java.simpleName }
    }

    private var isInitialized: Boolean = false

    init {
        viewModelScope.launch {
            initFNATopOffPoints()
        }
    }

    private suspend fun initFNATopOffPoints() {
        val fnaTopOffPoints = configRepository.config().first().fnaTopOffPoints
        updateState {
            copy(fnaTopOffPoints = fnaTopOffPoints)
        }
    }

    override fun buildInitialState() = FreeNightAwardsInfoState()

    fun onBackClicked() {
        sendEvent(FreeNightAwardsInfoEvents.NavigateBack)
    }

    /**
     * Populate FNAs will attempt to map a list of Eligible FNA's
     * to [FreeNightAwardInfoTileItem] items if available and update
     * the view state otherwise will call the [populateAllFNAs] method.
     *
     * @param eligibleAwardsList - List of [FreeNightAwardModel]
     */
    fun populateFNAs(eligibleAwardsList: List<FreeNightAwardModel>) {
        if (!isInitialized) {
            viewModelScope.launch {
                if (eligibleAwardsList.isNotEmpty()) {
                    val fnaItemList = eligibleAwardsList.toFNAItemList()

                    updateState {
                        copy(infoSections = fnaItemList)
                    }
                } else {
                    populateAllFNAs()
                }
            }
        }
        isInitialized = true
    }

    /**
     * Populate all FNA tiles will fetch all the available FNAs
     * from the user's account, map them to [FreeNightAwardInfoTileItem] items
     * and update the view state otherwise will send an error event.
     *
     */
    private suspend fun populateAllFNAs() {
        val fnaList = userRepository.rewards.observeUser()
                .filterTerminalValues().first().value()?.certificates?.details
        if (fnaList.isNullOrEmpty()) {
            sendEvent(FreeNightAwardsInfoEvents.DisplayErrorMessage)
        } else {
            val fnaItemList = fnaList.toFNAItemList()

            updateState {
                copy(infoSections = fnaItemList)
            }
        }
    }

    private fun List<FreeNightAwardModel>.toFNAItemList() = map { fnaDetail ->
        val expiredDate = dateResolver.dateToString(
                fnaDetail.expirationDate,
                R.string.DATE_MONTH_DAY_YEAR_SHORT
        )
        FreeNightAwardInfoTileItem(
                awardTitle = fnaDetail.awardTypeDescription.getOrDefault(),
                expiry = String.format(
                        contentResolver.getString(R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE),
                        expiredDate
                )
        )
    }
}
