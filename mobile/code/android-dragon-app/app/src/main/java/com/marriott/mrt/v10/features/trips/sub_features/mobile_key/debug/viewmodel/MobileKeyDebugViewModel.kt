package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatDate
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.adapter.MobileKeyVendorStatusItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.adapter.TitleSubtitleTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.TimeZone
import javax.inject.Inject

/**
 * Constructs view for mobile key debug dialog.
 */
@HiltViewModel
class MobileKeyDebugViewModel @Inject constructor(
        private val mobileKeyRepository: MobileKeyRepository,
        private val dateResolver: MRTDateResolver,
) : MarriottBaseViewModel<MobileKeyDebugState, MobileKeyDebugEvents>() {

    private val mpgReportDateTimeFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_TIME_WITH_TIME_ZONE).apply {
            timeZone = TimeZone.getTimeZone("GMT")
        }
    }

    override fun buildInitialState() = MobileKeyDebugState(title = R.string.MOBILE_KEY_DEBUG_TITLE)

    fun onBackPressed() {
        sendEvent(MobileKeyDebugEvents.OnBackPressed)
    }

    init {
        buildMobileKeyTiles()
    }

    private fun buildMobileKeyTiles() = viewModelScope.launch {
        val tiles = mutableListOf<GenericItem>()
        tiles += TitleSubtitleTileItem(title = "Guest Service Device ID", subtitle = DeviceUtils.Application.getGuestServiceDeviceId())
        tiles += TitleSubtitleTileItem(title = "Mobile Key Permissions", subtitle = DeviceUtils.hasPermissions(DeviceUtils.mobileKeyPermissions).toString())
        tiles += TitleSubtitleTileItem(title = "Bluetooth", subtitle = if (DeviceUtils.isBluetoothEnabled()) "On" else "Off")
        tiles += buildVendorStatusTile(MobileKeyVendor.SAFLOK)
        tiles += buildVendorStatusTile(MobileKeyVendor.VING)
        tiles += buildVendorStatusTile(MobileKeyVendor.ONITY)

        updateState {
            copy(tileItems = tiles)
        }
    }

    private suspend fun buildVendorStatusTile(mobileKeyVendor: MobileKeyVendor): MobileKeyVendorStatusItem {
        val registrationStatus = if (mobileKeyRepository.isVendorSDKRegistered(mobileKeyVendor)) {
            "Registered"
        } else {
            "Not Registered"
        }
        val latestKey = mobileKeyRepository.keysForVendor(mobileKeyVendor).maxByOrNull { it.dateIssued.time }
        val keyIssueString = mpgReportDateTimeFormat.formatDate(latestKey?.dateIssued)
        val keyExpirationString = mpgReportDateTimeFormat.formatDate(latestKey?.expirationDate)
        return MobileKeyVendorStatusItem(
                vendorName = mobileKeyVendor.vendorName,
                registrationStatus = registrationStatus,
                keyIssuedDate = keyIssueString,
                keyExpirationDate = keyExpirationString
        )
    }

}
