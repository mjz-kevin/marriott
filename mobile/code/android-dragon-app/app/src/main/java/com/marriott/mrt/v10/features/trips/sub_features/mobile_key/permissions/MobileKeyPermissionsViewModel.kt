package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions

import android.Manifest
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyModalEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * This class handles how we present mobile key permissions through out the app.
 */
@HiltViewModel
class MobileKeyPermissionsViewModel @Inject constructor(
        private val mobileKeyAnalytics: MobileKeyCardAnalytics,
) : MarriottBaseViewModel<MobileKeyPermissionsState, MobileKeyPermissionsEvent>() {

    private var shouldShowRationale: Boolean = true

    override fun buildInitialState(): MobileKeyPermissionsState = MobileKeyPermissionsState()

    /**
     * This function identifies if we have missing permissions and presents them to the user to accept
     */
    fun permissionsReceived(permissions: Map<String, Pair<Boolean, Boolean>>, permissionsCallBack: () -> Unit) {
        var missingPermission: Map.Entry<String, Pair<Boolean, Boolean>>? = null
        run checkPermissions@{
            permissions.forEach {
                if (!it.value.first) {
                    missingPermission = it
                    return@checkPermissions
                }
            }
        }

        missingPermission?.let {
            val titleRes: Int
            val messageRes: Int
            val positiveRes = if (it.value.second) {
                R.string.GO_TO_SETTINGS
            } else {
                R.string.LABEL_ALLOW_OPT_IN
            }

            when (it.key) {
                Manifest.permission.ACCESS_FINE_LOCATION -> {
                    titleRes = R.string.SEARCH_LOCATION_REQUEST_ACCESS
                    messageRes = R.string.MOBILE_KEY_REQUEST_LOCATION_ACCESS_BODY
                }

                else -> {
                    titleRes = R.string.NEARBY_DEVICES_REQUEST_ACCESS
                    messageRes = R.string.MOBILE_KEY_REQUEST_NEARBY_DEVICES_ACCESS_BODY
                }
            }
            sendEvent(MobileKeyPermissionsEvent.PermissionError(titleRes, messageRes, positiveRes))
        } ?: run {
            permissionsCallBack.invoke()
        }
    }

    /**
     * This function creates the the required permissions to use mobile key.
     */
    fun initiateMobileKeyAccessPrompts(brandCode: String, pageName: String, defaultRationale: Boolean = true) {
        if (!defaultRationale) {
            // There could be an instance where the rationale is not shown by default
            shouldShowRationale = false
        }
        if (DeviceUtils.isDeviceSecure()) {
            if (shouldShowRationale && !DeviceUtils.hasPermissions(permissions = DeviceUtils.mobileKeyPermissions)) {
                shouldShowRationale = false

                // APP-19244: For subtitle and title, we can remove the else block and string resources
                // when we move to Build.VERSION_CODES.S.

                val subtitle = if (DeviceUtils.Versions.isSOrAbove()) {
                    R.string.MOBILE_KEY_REQUEST_NEARBY_DEVICES_ACCESS_BODY
                } else {
                    R.string.MOBILE_KEY_PERMISSION_REASON
                }

                val title = if (DeviceUtils.Versions.isSOrAbove()) {
                    R.string.NEARBY_DEVICES_REQUEST_ACCESS
                } else {
                    R.string.MOBILE_KEY_PERMISSION_TITLE
                }

                sendEvent(
                        MobileKeyPermissionsEvent.ShowActionDialog(
                                icon = R.drawable.ic_keyless_entry_10,
                                title = title,
                                subtitle = subtitle,
                                positiveButton = R.string.LABEL_ALLOW_OPT_IN,
                                brandCode = brandCode
                        )
                )

                mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.MobileKeyPermissions, pageName)
            } else {
                sendEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
            }
        } else {
            sendEvent(
                    MobileKeyPermissionsEvent.ShowActionDialog(
                            icon = R.drawable.ic_shield_10,
                            title = R.string.MOBILE_KEY_SET_SCREEN_LOCK_TITLE,
                            subtitle = R.string.MOBILE_KEY_SCREEN_LOCK_RATIONALE,
                            positiveButton = R.string.GO_TO_SETTINGS,
                            brandCode = brandCode
                    )
            )
            mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.SecuritySettings, pageName)
        }
    }

    /**
     * This function captures the callback from action dialog button click, after accepting
     * mobile key permissions
     *
     * @param titleRes the action dialog title res.
     * @param isPositivePress true if positive button was clicked, otherwise false.
     * @return true if the action was handled, otherwise false
     */
    fun handleAction(titleRes: Int?, isPositivePress: Boolean?, pageName: String): Boolean {
        val positivePress = isPositivePress ?: return false
        when (titleRes) {
            R.string.MOBILE_KEY_SET_SCREEN_LOCK_TITLE -> {
                if (positivePress) {
                    sendEvent(MobileKeyPermissionsEvent.NavigateToSecuritySettings)
                    mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.SecuritySettings, pageName, true)
                    return true
                }
            }

            R.string.MOBILE_KEY_PERMISSION_TITLE -> {
                if (positivePress) {
                    sendEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
                    mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.MobileKeyPermissions, pageName, true)
                    return true
                }
            }

            R.string.NEARBY_DEVICES_REQUEST_ACCESS -> {
                if (positivePress) {
                    sendEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
                    mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.MobileKeyPermissions, pageName, true)
                    return true
                }
            }
        }

        return false
    }

    /**
     * Handles action call back from Action Dialog
     *
     * @param actionDialogResult - ActionDialogResult from dialog
     * @param analyticsPageName - Current page-name
     */
    fun handleDialogResultAction(
            actionDialogResult: ActionDialogResult,
            analyticsPageName: String
    ) {
        handleAction(
                titleRes = actionDialogResult.titleRes,
                isPositivePress = actionDialogResult.positivePressed,
                pageName = analyticsPageName
        )
    }
}
