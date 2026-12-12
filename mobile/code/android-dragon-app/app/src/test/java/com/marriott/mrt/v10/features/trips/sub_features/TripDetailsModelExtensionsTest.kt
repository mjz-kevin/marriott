package com.marriott.mrt.v10.features.trips.sub_features

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.extensions.isCancelPolicyEligible
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.extensions.isFliggyOrWmpReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isRateSuppressed
import com.marriott.mrt.v10.features.trips.common.extensions.isSMBReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.extensions.isTripCancellable
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.features.trips.common.extensions.isWmpReservation
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TripDetailsModelExtensionsTest : MarriottBaseTest() {
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        registerDefaultValue()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given isTripModifiable is called when isVistana is true then validate isTripModifiable is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isVistana = true,
                isModifiable = true,
                isFliggyReservation = false,
                isRedemption = true,
                isOTA = false
        )

        val result = tripDetails.isTripModifiable(
                "01-01-2024",
                "1-01-2024",
                mrtDateResolver
        )
        result isEqualTo true
    }

    @Test
    fun `given isTripModifiable is called when isVistana is false then validate isTripModifiable is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isVistana = false
        )

        val result = tripDetails.isTripModifiable(
                "01-01-2024",
                "1-01-2024",
                mrtDateResolver
        )
        result isEqualTo false

    }

    @Test
    fun `given isRateSuppressed is called when isFliggyReservation is true then validate isRateSuppressed is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isFliggyReservation = true,
                isOTA = true
        )

        val result = tripDetails.isRateSuppressed()
        result isEqualTo true

    }

    @Test
    fun `given isRateSuppressed is called when isFliggyReservation is false then validate isRateSuppressed is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isFliggyReservation = false,
                isOTA = false,
                isRedemption = true
        )

        val result = tripDetails.isRateSuppressed()
        result isEqualTo false

    }

    @Test
    fun `given isTripCancellable is called when isCancellable is true then validate isTripCancellable is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isCancellable = true,
                isFliggyReservation = false,
                isOTA = false,
                creatorChannelId = "xyz",
                isVistana = true
        )

        val result = tripDetails.isTripCancellable(true)
        result isEqualTo true

    }

    @Test
    fun `given isTripCancellable is called when isCancellable is false then validate isTripCancellable is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isCancellable = false,
                isOTA = true,
                creatorChannelId = "WWWSP"
        )

        val result = tripDetails.isTripCancellable(true)
        result isEqualTo false

    }

    @Test
    fun `given isTripCancellable is called for redemption booking and SignedOut user then validate isTripCancellable is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isCancellable = true,
                isFliggyReservation = false,
                isOTA = false,
                creatorChannelId = "xyz",
                isRedemption = true
        )

        val result = tripDetails.isTripCancellable(false)
        result isEqualTo false
    }

    @Test
    fun `given isTripCancellable is called for redemption booking and SignedIn user then validate isTripCancellable is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isCancellable = true,
                isFliggyReservation = false,
                isOTA = false,
                creatorChannelId = "xyz",
                isRedemption = true
        )

        val result = tripDetails.isTripCancellable(true)
        result isEqualTo true
    }

    @Test
    fun `given isSMBReservation is called when creatorChannelId is WWWSP then validate isSMBReservation is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorChannelId = "WWWSP"
        )

        val result = tripDetails.isSMBReservation()
        result isEqualTo true

    }

    @Test
    fun `given isSMBReservation is called when creatorChannelId is XYZ then validate isSMBReservation is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorChannelId = "XYZ"
        )

        val result = tripDetails.isSMBReservation()
        result isEqualTo false

    }

    @Test
    fun `given isWmpReservation is called when creatorId is WWWDS then validate isWmpReservation is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorId = "WWWDS"
        )

        val result = tripDetails.isWmpReservation()
        result isEqualTo true
    }

    @Test
    fun `given isWmpReservation is called when creatorChannelId is WWWDS then validate isWmpReservation is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorChannelId = "WWWDS"
        )

        val result = tripDetails.isWmpReservation()
        result isEqualTo true
    }

    @Test
    fun `given isWmpReservation is called when creatorId is XYZ then validate isWmpReservation is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorId = "XYZ",
                creatorChannelId = "XYZ"
        )

        val result = tripDetails.isWmpReservation()
        result isEqualTo false
    }

    @Test
    fun `given isFliggyOrWmpReservation is called when isFliggyReservation is true then validate isFliggyOrWmpReservation is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isFliggyReservation = true
        )

        val result = tripDetails.isFliggyOrWmpReservation()
        result isEqualTo true
    }

    @Test
    fun `given isFliggyOrWmpReservation is called when creatorId is WWWDS then validate isFliggyOrWmpReservation is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorId = "WWWDS"
        )

        val result = tripDetails.isFliggyOrWmpReservation()
        result isEqualTo true
    }

    @Test
    fun `given isTripCancellable is called when creatorId is WWWDS then validate isTripCancellable is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                isCancellable = true,
                isFliggyReservation = false,
                isOTA = false,
                creatorId = "WWWDS",
                isVistana = false
        )

        val result = tripDetails.isTripCancellable(true)
        result isEqualTo false
    }

    @Test
    fun `given isCancelPolicyEligible is called when creatorId is WWWDS then validate isCancelPolicyEligible is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                creatorId = "WWWDS",
                isFliggyReservation = false,
                isVistana = false,
                isOTA = false
        )

        val result = tripDetails.isCancelPolicyEligible()
        result isEqualTo false
    }

    @Test
    fun `given isStandardCheckoutTimeSelected is called when estimatedTimeOfDeparture and checkOutTime is same then validate isStandardCheckoutTimeSelected is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                estimatedTimeOfDeparture = "12:00:00"
        )
        val propertyPolicies = defaultData<PropertyPoliciesModel>().copy(
                checkOutTime = "12:00:00"
        )
        registerDefaultValue(Date::class, Date())
        every {
            mrtContentResolver.getString(R.string.API_PROPERTY_POLICIES_CHECK_IN_TIME)
        } returns "HH:mm"

        val checkoutTime = SimpleDateFormat("HH:mm", Locale.getDefault()).parse("12:00:00")
        every {
            mrtDateResolver.genericTimeParse("12:00:00")
        } returns checkoutTime

        val result = tripDetails.isStandardCheckoutTimeSelected(
                propertyPolicies = propertyPolicies,
                dateResolver = mrtDateResolver,
                contentResolver = mrtContentResolver
        )
        result isEqualTo true
    }

    @Test
    fun `given isStandardCheckoutTimeSelected is called when estimatedTimeOfDeparture and checkOutTime is not same then validate isStandardCheckoutTimeSelected is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                estimatedTimeOfDeparture = "12:00:00"
        )
        val propertyPolicies = defaultData<PropertyPoliciesModel>().copy(
                checkOutTime = "11:00:00"
        )
        registerDefaultValue(Date::class, Date())
        every {
            mrtContentResolver.getString(R.string.API_PROPERTY_POLICIES_CHECK_IN_TIME)
        } returns "HH:mm"

        val checkoutTime = SimpleDateFormat("HH:mm", Locale.getDefault()).parse("12:00:00")
        every {
            mrtDateResolver.genericTimeParse("12:00:00")
        } returns checkoutTime

        val result = tripDetails.isStandardCheckoutTimeSelected(
                propertyPolicies = propertyPolicies,
                dateResolver = mrtDateResolver,
                contentResolver = mrtContentResolver
        )
        result isEqualTo false
    }

    @Test
    fun `given isCheckoutEligibleOrLater is called when status is CHECK_OUT_ELIGIBLE then validate isCheckoutEligibleOrLater is true`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                status = Status.CHECK_OUT_ELIGIBLE,
                stayStatus = StayStatus.MOBILE_CHECKED_OUT
        )

        val result = tripDetails.isCheckoutEligibleOrLater()
        result isEqualTo true

    }

    @Test
    fun `given isCheckoutEligibleOrLater is called when status is NONE then validate isCheckoutEligibleOrLater is false`() {
        val tripDetails = defaultData<TripDetailsModel>().copy(
                status = Status.NONE,
                stayStatus = StayStatus.NONE
        )

        val result = tripDetails.isCheckoutEligibleOrLater()
        result isEqualTo false

    }

    private fun registerDefaultValue() {
        registerDefaultValue(
                Status::class,
                Status.BOOKED
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
    }

}
