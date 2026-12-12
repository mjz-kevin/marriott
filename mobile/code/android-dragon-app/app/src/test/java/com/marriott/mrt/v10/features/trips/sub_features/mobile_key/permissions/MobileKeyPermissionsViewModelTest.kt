package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions

import android.Manifest
import android.content.Context
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions.isSOrAbove
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import org.junit.Before
import org.junit.Test
import kotlin.reflect.jvm.jvmName

class MobileKeyPermissionsViewModelTest : MarriottBaseViewModelTest<
        MobileKeyPermissionsState,
        MobileKeyPermissionsEvent,
        MobileKeyPermissionsViewModel
        >() {

    private val brandCode = "MC"
    private val mobileKeyCardAnalytics: MobileKeyCardAnalytics = mockk(relaxed = true)
    private val pageName = MobileKeyPermissionsViewModel::class.jvmName
    override fun viewModelProvider(): MobileKeyPermissionsViewModel =
            MobileKeyPermissionsViewModel(mobileKeyCardAnalytics)

    @Before
    fun setUp() {
        setupViewModel()
        mockkObject(DeviceUtils)
        mockkObject(MainApplication)
    }

    @Test
    fun `test mobile key permission State`() {
        viewModel.buildInitialState() isInstanceOf MobileKeyPermissionsState::class.java
    }

    //handle action
    @Test
    fun `test security settings event when screen lock pressed`() {
        viewModel.handleAction(
                R.string.MOBILE_KEY_SET_SCREEN_LOCK_TITLE,
                true,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.NavigateToSecuritySettings)
    }

    @Test
    fun `test mobile key permissions event for location and nearby devices`() {
        viewModel.handleAction(
                R.string.MOBILE_KEY_PERMISSION_TITLE,
                true,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
    }

    @Test
    fun `test mobile key permissions event for nearby devices`() {
        viewModel.handleAction(
                R.string.NEARBY_DEVICES_REQUEST_ACCESS,
                true,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
    }

    @Test
    fun `test no events sent when primary button not pressed from prompts, NEARBY_DEVICES_REQUEST_ACCESS`() {
        viewModel.handleAction(
                R.string.NEARBY_DEVICES_REQUEST_ACCESS,
                false,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.NavigateToSecuritySettings, 0)
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions, 0)
    }

    @Test
    fun `test no events sent when primary button not pressed from prompts, MOBILE_KEY_PERMISSION_TITLE`() {
        viewModel.handleAction(
                R.string.MOBILE_KEY_PERMISSION_TITLE,
                false,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.NavigateToSecuritySettings, 0)
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions, 0)
    }

    @Test
    fun `test no events sent when primary button not pressed from prompts, MOBILE_KEY_SET_SCREEN_LOCK_TITLE`() {
        viewModel.handleAction(
                R.string.MOBILE_KEY_SET_SCREEN_LOCK_TITLE,
                false,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.NavigateToSecuritySettings, 0)
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions, 0)
    }

    // Permissions Received
    @Test
    fun `test bluetooth permission error event when nearby devices previously denied`() {
        val permissionsMap = HashMap<String, Pair<Boolean, Boolean>>()
        permissionsMap.set(Manifest.permission.BLUETOOTH_ADVERTISE, Pair(false, true))
        viewModel.permissionsReceived(permissionsMap) { permissionCallback() }
        verifyEvent(
                MobileKeyPermissionsEvent.PermissionError(
                        R.string.NEARBY_DEVICES_REQUEST_ACCESS,
                        R.string.MOBILE_KEY_REQUEST_NEARBY_DEVICES_ACCESS_BODY,
                        R.string.GO_TO_SETTINGS
                )
        )
    }

    @Test
    fun `test location permission error event when fine location not granted`() {
        val permissionsMap = HashMap<String, Pair<Boolean, Boolean>>()
        permissionsMap.set(Manifest.permission.ACCESS_FINE_LOCATION, Pair(false, false))
        viewModel.permissionsReceived(permissionsMap) { permissionCallback() }
        verifyEvent(
                MobileKeyPermissionsEvent.PermissionError(
                        R.string.SEARCH_LOCATION_REQUEST_ACCESS,
                        R.string.MOBILE_KEY_REQUEST_LOCATION_ACCESS_BODY,
                        R.string.LABEL_ALLOW_OPT_IN
                )
        )
    }

    @Test
    fun `test permissionReceived, no permissions, run callback`() {
        val permissionsMap = HashMap<String, Pair<Boolean, Boolean>>()
        // assert true is in call back
        viewModel.permissionsReceived(permissionsMap) { permissionCallback(true) }
    }

    // Mobile Key access prompts
    @Test
    fun `test MobileKeyAccessPrompts, device not secure, display action dialog`() {
        every { DeviceUtils.isDeviceSecure() } returns false
        viewModel.initiateMobileKeyAccessPrompts(
                brandCode,
                pageName
        )
        verifyEvent(
                sampleShowActionDialog(
                        R.drawable.ic_shield_10,
                        R.string.MOBILE_KEY_SET_SCREEN_LOCK_TITLE,
                        R.string.MOBILE_KEY_SCREEN_LOCK_RATIONALE,
                        R.string.GO_TO_SETTINGS
                )
        )
    }

    @Test
    fun `test request MbKeyPermissions when device is secure and rational is true`() {
        val mainApplication: MainApplication = mockk()
        every { MainApplication.getInstance() } returns mainApplication

        val context: Context = mockk(relaxed = true)
        every { mainApplication.applicationContext } returns context

        // shouldShowRational = true, hasPermission = true
        every { DeviceUtils.isDeviceSecure() } returns true
        every {
            DeviceUtils.hasPermissions(
                    arrayOf(
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_ADVERTISE
                    )
            )
        } returns false
        viewModel.initiateMobileKeyAccessPrompts(
                brandCode,
                pageName
        )
        verifyEvent(MobileKeyPermissionsEvent.RequestMobileKeyPermissions)
    }

    @Test
    fun `test show mobile Key prompt below SDK version s `() {
        val mainApplication: MainApplication = mockk()
        every { MainApplication.getInstance() } returns mainApplication

        val context: Context = mockk(relaxed = true)
        every { mainApplication.applicationContext } returns context

        // shouldShowRational = true, hasPermission = false
        every { DeviceUtils.isDeviceSecure() } returns true
        every {
            DeviceUtils.hasPermissions(
                    arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION
                    )
            )
        } returns false
        viewModel.initiateMobileKeyAccessPrompts(
                brandCode,
                pageName
        )
        verifyEvent(
                sampleShowActionDialog(
                        R.drawable.ic_keyless_entry_10,
                        R.string.MOBILE_KEY_PERMISSION_TITLE,
                        R.string.MOBILE_KEY_PERMISSION_REASON,
                        R.string.LABEL_ALLOW_OPT_IN
                )
        )
    }

    @Test
    fun `test Show Mobile Key prompt when SDKVersion above S`() {
        val mainApplication: MainApplication = mockk()
        every { MainApplication.getInstance() } returns mainApplication

        val context: Context = mockk(relaxed = true)
        every { mainApplication.applicationContext } returns context

        mockkObject(DeviceUtils.Versions)
        coEvery {
            isSOrAbove()
        } returns true

        // shouldShowRational = true, hasPermission = false
        every { DeviceUtils.isDeviceSecure() } returns true
        every {
            DeviceUtils.hasPermissions(
                    arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION
                    )
            )
        } returns false
        viewModel.initiateMobileKeyAccessPrompts(
                brandCode,
                pageName
        )
        verifyEvent(
                sampleShowActionDialog(
                        R.drawable.ic_keyless_entry_10,
                        R.string.NEARBY_DEVICES_REQUEST_ACCESS,
                        R.string.MOBILE_KEY_REQUEST_NEARBY_DEVICES_ACCESS_BODY,
                        R.string.LABEL_ALLOW_OPT_IN
                )
        )
    }

    private fun permissionCallback(calledBack: Boolean = false) {
        assert(calledBack)
    }

    private fun sampleShowActionDialog(icon: Int, title: Int, subTitle: Int, button: Int) =
            MobileKeyPermissionsEvent.ShowActionDialog(
                    icon = icon,
                    title = title,
                    subtitle = subTitle,
                    positiveButton = button,
                    brandCode = brandCode
            )

}
