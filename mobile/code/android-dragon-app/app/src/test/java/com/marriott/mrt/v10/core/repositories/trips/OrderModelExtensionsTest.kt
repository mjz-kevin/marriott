package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.GuestStayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationProduct
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCurrencyModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.features.trips.common.extensions.isMultiRoom
import com.marriott.mrt.v10.features.trips.common.extensions.primaryReservationDetails
import com.marriott.mrt.v10.features.trips.common.extensions.toTripDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OrderModelExtensionsTest {

    @Before
    fun setup() {
        registerDefaultValues()
    }

    @Suppress("LongMethod")
    @Test
    fun `given there is a valid OrderModel when calling toTripDetails then verify mapping`() {
        val orderModel = buildOrderModel()
        val tripDetails = orderModel.toTripDetails()
        assertNotNull(tripDetails)
        with(tripDetails!!) {
            assertEquals(orderModel.basicInfo.primaryTripId, confirmationNumber)
            assertEquals(
                orderModel.reservations.associate { it.basicInfo.tripId to it.basicInfo.migratedTripId },
                migratedTripIdByTripId
            )
            assertEquals(orderModel.details.customerId, customerId)
            assertEquals(orderModel.primaryReservationDetails()?.tripStatus, status)
            assertEquals(orderModel.primaryReservationDetails()?.stayInfo?.stayStatus, stayStatus)
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.lengthOfStay,
                lengthOfStay
            )
            assertEquals(orderModel.details.numberOfRooms, numberOfRooms)
            assertEquals(1, orderRevisionNumber)
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.reservationRevisionNumber,
                reservationRevisionNumber
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.sourceOfRate,
                sourceOfRate
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.product?.productId,
                productId
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.primaryGuestInfo,
                primaryGuestInfo
            )
            assertEquals(orderModel.basicInfo.primaryCancellationNumber, cancellationNumber)
            assertEquals(orderModel.primaryReservationDetails()?.basicInfo?.creatorId, creatorId)
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.creatorChannelId,
                creatorChannelId
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.isRedemption,
                isRedemption
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.isCancellable,
                isCancellable
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.isModifiable,
                isModifiable
            )
            assertEquals(orderModel.primaryReservationDetails()?.basicInfo?.isVistana, isVistana)
            assertEquals(orderModel.primaryReservationDetails()?.basicInfo?.isOTA, isOTA)
            assertEquals(orderModel.primaryReservationDetails()?.basicInfo?.agentId, agentId)
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.isFliggyReservation,
                isFliggyReservation
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isMobileDiningEnabled,
                isMobileDiningEnabled
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.hasUserSetCheckOutTime,
                hasUserSetCheckOutTime
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isLateCheckoutConfirmed,
                isLateCheckoutConfirmed
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.estimatedTimeOfArrival,
                estimatedTimeOfArrival
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.estimatedTimeOfDeparture,
                estimatedTimeOfDeparture
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.accertifyTransactionId,
                accertifyTransactionId
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.paymentMethods,
                paymentMethods
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.serviceRequests,
                serviceRequests
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.guestServices,
                guestServices
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.parkingOptions,
                parkingOptions
            )
            assertEquals(orderModel.primaryReservationDetails()?.stayInfo?.currency, currency)
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.isKeyLinkedToMPG,
                isTripMPGLinked
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.housekeeping,
                housekeeping
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isMobileKeySupported,
                mobileKeySupported
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.mobileKeyRegistrationStatus,
                mobileKeyRegistrationStatus
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isInStayMobileKeyEligible,
                isInStayMobileKeyEligible
            )
            assertEquals(orderModel.details.fees, fees)
            assertEquals(orderModel.primaryReservationDetails()?.basicInfo?.updates, updates)
            assertEquals(orderModel.details.pointsGrandTotal, pointsGrandTotal)
            assertEquals(orderModel.details.grandTotal, grandTotal)
            assertEquals(orderModel.details.totalTaxes, totalTaxes)
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isNewServiceRequestAvailable,
                isNewServiceRequestAvailable
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.nonRoomAccessInformation,
                nonRoomAccessInformation
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.isKeyShareEligible,
                isKeyShareEligible
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.maxKeyShareLimit,
                maxKeyShareLimit
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.sharedKeyTokenExpirationPeriod,
                sharedKeyTokenExpirationPeriod
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.mobileKeyInfo?.sharedKeys,
                sharedKeys
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.stayInfo?.isPropertyMigrated,
                isPropertyMigrated
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.requestedBy,
                requestedBy
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.product?.nonRoomProductsSelected,
                nonRoomProductsSelected
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.product?.nonRoomProductsAvailable,
                nonRoomProductsAvailable
            )
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.product?.reservationType,
                reservationType
            )
            assertEquals(orderModel.details.uxlMigrationStatus, uxlMigrationStatus)
            assertEquals(
                orderModel.primaryReservationDetails()?.basicInfo?.product?.productDetails,
                productDetails
            )
            assertNull(miniHotelCode)
        }
    }

    @Test
    fun `given there is a valid OrderModel when calling primaryReservationDetails then verify primary trip`() {
        registerDefaultValues()
        val orderModel = defaultData<OrderModel>().copy(
            basicInfo = defaultData<OrderBasicInfo>().copy(primaryTripId = "primaryTripId"),
            reservations = listOf(
                defaultData<ReservationDetails>().copy(
                    basicInfo = defaultData<ReservationBasicInfo>().copy(
                        tripId = "other"
                    )
                ),
                defaultData<ReservationDetails>().copy(
                    basicInfo = defaultData<ReservationBasicInfo>().copy(
                        tripId = "primaryTripId"
                    )
                )
            )
        )
        val primary = orderModel.primaryReservationDetails()
        assertNotNull(primary)
        assertEquals("primaryTripId", primary?.basicInfo?.tripId)
    }

    @Test
    fun `given there is a valid OrderModel with missing primary trip when calling primaryReservationDetails then verify missing trip`() {
        val orderModel = defaultData<OrderModel>().copy(
            basicInfo = defaultData<OrderBasicInfo>().copy(primaryTripId = "primaryTripId"),
            reservations = listOf(
                defaultData<ReservationDetails>().copy(
                    basicInfo = defaultData<ReservationBasicInfo>().copy(
                        tripId = "other"
                    )
                )
            )
        )
        val primary = orderModel.primaryReservationDetails()
        assertNull(primary)
    }

    @Test
    fun `given the OrderModel has multiple rooms when calling isMultiRoom then verify isMultiRoom returns true`() {
        val orderModel = defaultData<OrderModel>().copy(
            details = defaultData<OrderDetails>().copy(numberOfRooms = 2)
        )
        assertTrue(orderModel.isMultiRoom())
    }

    @Test
    fun `given the OrderModel has one  room when calling isMultiRoom then verify isMultiRoom returns false`() {
        val orderModel = defaultData<OrderModel>().copy(
            details = defaultData<OrderDetails>().copy(numberOfRooms = 1)
        )
        assertFalse(orderModel.isMultiRoom())
    }

    @Test
    fun `given the OrderModel has no rooms when calling isMultiRoom then verify isMultiRoom returns false`() {
        val orderModel = defaultData<OrderModel>().copy(
            details = defaultData<OrderDetails>().copy(numberOfRooms = null)
        )
        assertFalse(orderModel.isMultiRoom())
    }

    @Suppress("LongMethod")
    private fun buildOrderModel(): OrderModel {
        val housekeepingDetails = TripsHousekeepingDetails(
            serviceLevelCode = "A",
            serviceSource = "booking",
            optionSelected = HousekeepingSelection.ACCEPTED,
            frequencyCode = "daily",
            isModifiable = true,
            propertyPlan = null,
            isHousekeepingOffered = true
        )
        val currencyModel = TripsCurrencyModel(
            isCurrencyChangeAllowed = true,
            currencyCode = "USD",
            altCurrencyCode = "EUR"
        )
        val stayInfo = ReservationStayInfo(
            tripId = "CONFIRM123",
            stayStatus = StayStatus.MOBILE_CHECKED_IN,
            guestStayStatus = GuestStayStatus.CHECK_IN_ELIGIBLE,
            reservationStatus = ReservationStatus.PRE_ARRIVAL,
            isMobileDiningEnabled = true,
            isMobileKeySupported = true,
            isInStayMobileKeyEligible = true,
            isNewServiceRequestAvailable = true,
            isPropertyMigrated = true,
            isLateCheckoutConfirmed = true,
            hasUserSetCheckOutTime = true,
            mobileKeyRegistrationStatus = DeviceRegistrationStatus.REGISTERED,
            estimatedTimeOfArrival = "2025-06-01T15:00:00",
            estimatedTimeOfDeparture = "2025-08-05T11:00:00",
            roomDetails = ReservationRoomDetailsModel(
                roomNumber = "101",
                roomDirections = "Left from elevator",
                lockVendor = null,
                isRoomNumberHidden = false
            ),
            serviceRequests = listOf(defaultData<ServiceRequestModel>()),
            guestServices = listOf(defaultData<GuestServiceModel>()),
            parkingOptions = listOf(TripsParkingModel("P1", "Valet", "Front", "$20", true)),
            currency = currencyModel,
            housekeeping = housekeepingDetails,
            hasGuestSkippedTheDesk = false
        )
        val mobileKeyInfo = ReservationMobileKeyInfo(
            tripId = "CONFIRM123",
            keyTimeIssued = "2025-06-01T14:00:00",
            mobileKeyStatus = MobileKeyStatus.KEY_READY,
            nonRoomAccessInformation = listOf("Pool", "Gym"),
            isKeyShareEligible = true,
            isKeyLinkedToMPG = true,
            maxKeyShareLimit = 5,
            sharedKeyTokenExpirationPeriod = "48h",
            sharedKeys = listOf(
                SharedKeyInfoModel(
                    recipientNickName = "Nick",
                    recipientGivenName = "Given",
                    recipientSurname = "Surname",
                    sharedKeyToken = "token",
                    sharedKeyStatus = SharedKeyStatus.ACCEPTED,
                    sharedKeyDownloaded = true
                )
            )
        )
        val reservationProduct = ReservationProduct(
            productId = "ROOM001",
            roomType = "Deluxe",
            roomName = "Deluxe Room",
            roomDescription = "Spacious room with sea view",
            productDetails = listOf(
                TripsProductDetailsModel(
                    rateName = "Member Exclusive",
                    rateDescription = "Special rate for members",
                    productTerms = null,
                    rateSegment = defaultData<RateSegment>()
                )
            ),
            nonRoomProductsSelected = listOf(defaultData<NonRoomProduct>()),
            nonRoomProductsAvailable = listOf(defaultData<NonRoomProduct>()),
            reservationType = ReservationType.INDIVIDUAL
        )
        val reservationBasicInfo = ReservationBasicInfo(
            tripId = "CONFIRM123",
            parentOrderId = "ORDER123",
            migratedTripId = "MIG123",
            propertyCode = "WASSV",
            cancellationNumber = "CANCEL123",
            startDate = "2030-01-01",
            endDate = "2030-01-02",
            lengthOfStay = 4,
            isRedemption = true,
            isCancellable = true,
            isModifiable = true,
            isVistana = false,
            isOTA = false,
            isFliggyReservation = true,
            agentId = "agentId",
            creatorId = "WWWAP",
            creatorChannelId = "creatorChannelId",
            accertifyTransactionId = "ACCERTIFY123",
            primaryGuestInfo = TripsPrimaryGuestInfo(
                emailAddress = "test@example.com",
                firstName = "Test",
                lastName = "Name",
                phoneNumber = "9876543210",
                numberInParty = 2,
                countryCode = "IN",
                addressLine1 = "123 Main St",
                addressLine2 = "Apt 4B",
                city = "Mumbai",
                stateProvince = "MH",
                postalCode = "400076",
                addressTypeCode = "H",
                childAges = listOf(5, 8)
            ),
            roomAddOns = listOf(defaultData<RoomAddOn>()),
            product = reservationProduct,
            paymentMethods = listOf(
                TripsPaymentMethodModel(
                    "PM1",
                    listOf(
                        TripsCreditCardModel(
                            cardHolderName = "Test Name",
                            number = "1234567890123456",
                            lastFourDigits = "3456",
                            creditCardTypeCode = "V",
                            creditCardTypeDescription = "Visa",
                            expirationMonth = 4,
                            expirationYear = 25
                        )
                    )
                )
            ),
            requestedBy = "requester",
            updates = mapOf(),
            sourceOfRate = null,
            reservationRevisionNumber = 2
        )
        val reservationDetails = ReservationDetails(
            basicInfo = reservationBasicInfo,
            stayInfo = stayInfo,
            mobileKeyInfo = mobileKeyInfo
        )
        val orderDetails = OrderDetails(
            orderId = "ORDER123",
            primaryTripId = "CONFIRM123",
            customerId = "CUST123",
            numberOfRooms = 2,
            fees = listOf(defaultData<RatePrice>()),
            pointsGrandTotal = defaultData<RatePointsPrice>(),
            grandTotal = defaultData<RatePrice>(),
            totalTaxes = defaultData<RatePrice>(),
            uxlMigrationStatus = "MIG_STATUS"
        )
        val orderBasicInfo = OrderBasicInfo(
            orderId = "ORDER123",
            primaryTripId = "CONFIRM123",
            itemId = "ITEM001",
            propertyCode = "PROP123",
            startDate = "2025-06-01",
            endDate = "2025-08-05",
            primaryCancellationNumber = "CANCEL123"
        )
        return OrderModel(
            details = orderDetails,
            basicInfo = orderBasicInfo,
            reservations = listOf(reservationDetails)
        )
    }

    private fun registerDefaultValues() {
        registerDefaultValue(ServiceRequestStatus.OPEN)
        registerDefaultValue(StayStatus.MOBILE_CHECKED_IN)
        registerDefaultValue(GuestStayStatus.CHECK_IN_ELIGIBLE)
        registerDefaultValue(ReservationStatus.PRE_ARRIVAL)
        registerDefaultValue(DeviceRegistrationStatus.REGISTERED)
        registerDefaultValue(MobileKeyStatus.KEY_READY)
        registerDefaultValue(SharedKeyStatus.ACCEPTED)
        registerDefaultValue(ReservationType.INDIVIDUAL)
        registerDefaultValue(HousekeepingSelection.ACCEPTED)
    }
}
