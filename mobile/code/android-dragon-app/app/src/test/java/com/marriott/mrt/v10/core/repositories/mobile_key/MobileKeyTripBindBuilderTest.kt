package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterCustomerDeviceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeviceAttributeInput
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.util.DeviceUtils.BuildInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class MobileKeyTripBindBuilderTest : MarriottBaseBuilderTest<MobileKeyTripBindBuilder>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val keyManager: KeyManager = mockk(relaxed = true)
    private val tripsService: TripsService = mockk(relaxed = true)
    private val successRegisterCustomerDevice: AndroidRegisterCustomerDeviceMutation.Data = mockk(relaxed = true)
    private val lockVendor = MobileKeyVendor.SAFLOK

    companion object {
        private const val TRIP_ID = "0"
        private const val DEVICE_ID = "1"
        private const val PROPERTY_CODE = "2"
        private const val START_DATE = "01/01/2001"
        private const val SHARED_KEY_TOKEN = "4"
        private const val VENDOR_SDK_VERSION = "5"
        private const val CUSTOMER_ID = "6"
        private const val REGISTRATION_STATUS = "Registered"
        private const val OS_VERSION = "7.0"
        private const val MANUFACTURER = "Google"
        private const val MODEL = "Pixel XL"
    }

    override fun builderProvider(): MobileKeyTripBindBuilder = MobileKeyTripBindBuilder(
            authManager = authManager,
            keyManager = keyManager,
            tripsService = tripsService
    )

    @Before
    fun setupTest() {
        setupBuilder()
        coEvery {
            keyManager.vendorSDKVersion(MobileKeyVendor.SAFLOK)
        } returns VENDOR_SDK_VERSION

        mockkObject(BuildInfo)
        every {
            BuildInfo.sdkVersion()
        } returns VENDOR_SDK_VERSION.toInt()

        every {
            BuildInfo.releaseVersion()
        } returns OS_VERSION

        every {
            BuildInfo.manufacturer()
        } returns MANUFACTURER

        every {
            BuildInfo.model()
        } returns MODEL

        every {
            authManager.customerId
        } returns CUSTOMER_ID

        coEvery {
            keyManager.vendorSDKVersion(lockVendor)
        } returns VENDOR_SDK_VERSION
    }

    @Test
    fun `validate happy path for primary key holder binding their reservation to MPG`() {
        // Setup
        val attributesSlot = slot<List<DeviceAttributeInput>>()
        coEvery {
            tripsService.registerCustomerDevice(
                    customerId = CUSTOMER_ID,
                    deviceId = DEVICE_ID,
                    attributes = capture(attributesSlot)
            )
        } returns EitherUtils.buildGQLSuccessEither(successRegisterCustomerDevice)

        every {
            successRegisterCustomerDevice.registerCustomerDevice?.registrationStatus
        } returns REGISTRATION_STATUS

        // Action
        runTest {
            val result = builder.bindWithMPG(
                    tripId = TRIP_ID,
                    deviceId = DEVICE_ID,
                    propertyCode = PROPERTY_CODE,
                    lockVendor = lockVendor,
                    startDate = START_DATE,
                    sharedKeyToken = null
            )

            // Verify
            result.verifySuccess {
                this isEqualTo DeviceRegistrationStatus.REGISTERED
            }

            val attributeMap = attributesSlot.captured.associateBy({ it.key.getOrNull() }, { it.value.getOrNull() })
            attributeMap[MobileKeyTripBindBuilder.LOCK_VENDOR] isEqualTo lockVendor.vendorName
            attributeMap[MobileKeyTripBindBuilder.VENDOR_SDK_VERSION] isEqualTo VENDOR_SDK_VERSION
            attributeMap[MobileKeyTripBindBuilder.SHARE_KEY_TOKEN].isNull()
        }
    }

    @Test
    fun `validate happy path for shared key holder binding their reservation to MPG`() {
        // Setup
        val attributesSlot = slot<List<DeviceAttributeInput>>()
        coEvery {
            tripsService.registerCustomerDevice(
                    customerId = CUSTOMER_ID,
                    deviceId = DEVICE_ID,
                    attributes = capture(attributesSlot)
            )
        } returns EitherUtils.buildGQLSuccessEither(successRegisterCustomerDevice)

        every {
            successRegisterCustomerDevice.registerCustomerDevice?.registrationStatus
        } returns REGISTRATION_STATUS

        // Action
        runTest {
            val result = builder.bindWithMPG(
                    tripId = TRIP_ID,
                    deviceId = DEVICE_ID,
                    propertyCode = PROPERTY_CODE,
                    lockVendor = lockVendor,
                    startDate = START_DATE,
                    sharedKeyToken = SHARED_KEY_TOKEN
            )

            // Verify
            result.verifySuccess {
                this isEqualTo DeviceRegistrationStatus.REGISTERED
            }

            val attributeMap = attributesSlot.captured.associateBy({ it.key.getOrNull() }, { it.value.getOrNull() })
            attributeMap[MobileKeyTripBindBuilder.SHARE_KEY_TOKEN] isEqualTo SHARED_KEY_TOKEN
        }
    }

    @Test
    fun `validate user failure scenario for binding reservation to MPG`() {
        // Setup
        val attributesSlot = slot<List<DeviceAttributeInput>>()
        coEvery {
            tripsService.registerCustomerDevice(
                    customerId = CUSTOMER_ID,
                    deviceId = DEVICE_ID,
                    attributes = capture(attributesSlot)
            )
        } returns EitherUtils.buildGQLFailureError()

        // Action
        runTest {
            val result = builder.bindWithMPG(
                    tripId = TRIP_ID,
                    deviceId = DEVICE_ID,
                    propertyCode = PROPERTY_CODE,
                    lockVendor = lockVendor,
                    startDate = START_DATE,
                    sharedKeyToken = SHARED_KEY_TOKEN
            )

            // Verify
            result.verifyError(message = "stubbed error")
        }
    }

    override fun tearDown() {
        unmockkObject(BuildInfo)
        super.tearDown()
    }
}
