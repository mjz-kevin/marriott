//
//  TripMapping.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/14/25.
//

import Foundation
import CommonData
import Common
import CommonUI
import UXL
import OSLog

enum TripMappingError: Error {
    case missingData(description: String)
}

/// Maps GraphQL fragments to domain models using a fragment-based architecture.
///
/// Each fragment gets its own `update(from:)` method, keeping things clean and reusable.
/// New queries can include the same fragments to get the same mapping logic for free.
///
/// > Note: The mappings use two custom operators for efficient property updates. The
/// `=?` operator only assigns if the new value is non-nil and different, which is good
/// for preserving existing data when the server returns nil. The `=?!` operator assigns
/// if values differ, including nil—use this when nil is meaningful and should clear the
/// existing value. Both operators skip unnecessary assignments to avoid triggering
/// SwiftUI view updates.

extension Trip {

    convenience init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment) throws {
        guard let primaryOrderItem = fragment.primaryOrderItemFragment else {
            throw TripMappingError.missingData(description: "primaryOrderItemFragment is nil")
        }

        guard let basicInfo = primaryOrderItem.basicInformation else {
            throw TripMappingError.missingData(description: "basicInformation is nil")
        }

        guard let confirmationNumber = basicInfo.confirmationNumber else {
            throw TripMappingError.missingData(description: "confirmationNumber is nil")
        }

        guard let startDateString = basicInfo.startDate else {
            throw TripMappingError.missingData(description: "startDate is nil")
        }
        let startDate = try startDateString.asLocalDate()

        guard let endDateString = basicInfo.endDate else {
            throw TripMappingError.missingData(description: "endDate is nil")
        }
        let endDate = try endDateString.asLocalDate()

        self.init(
            id: fragment.id,
            itemId: primaryOrderItem.id,
            confirmationNumber: confirmationNumber,
            cancellationNumber: basicInfo.cancellationNumber,
            arrivalDate: startDate,
            departureDate: endDate
        )

        update(from: fragment)
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment) {
        orderRevisionNumber =?! fragment.orderRevisionNumber
        orderStatus =?! fragment.status?.value.map(OrderStatus.init(from:))
        numberOfRooms =?! fragment.numberOfRooms

        if let primaryItem = fragment.primaryOrderItemFragment {
            update(from: primaryItem)
        }

        // Add ons
        if let addOnsFragment = fragment.ifIncludeAddOns?.fragments.iOSChinaTripsCommerceOrderAddOnsFragment {
            update(from: addOnsFragment)
        }

        // Pricing
        if let pricingFragment = fragment.ifIncludePricing?.fragments.iOSChinaTripsCommerceOrderPricingFragment {
            update(from: pricingFragment)
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderAddOnsFragment) {
        var allAddOns: [AddOn] = []
        for (index, item) in (fragment.items ?? []).enumerated() {
            guard let segments = item?.productType?.asCommerceOrderItemProductTypeHotelRoom?.segments else { continue }
            let fragments = segments.compactMap { $0?.addOns }.flatMap { $0 }
            let itemAddOns = fragments.compactMap { try? AddOn(from: $0.fragments.iOSChinaTripsCommerceOrderAddOnFragment, ordinal: index + 1) }
            allAddOns.append(contentsOf: itemAddOns)
        }
        if !allAddOns.isEmpty {
            addOns = allAddOns
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderPricingFragment) {
        pricing.update(from: fragment)
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemFragment) {
        itemId =?! fragment.id
        requestedBy =?! fragment.requestedBy
        reservation.revisionNumber =?! fragment.reservationRevisionNumber

        // Reservation
        if let basicInfo = fragment.basicInformation {
            reservation.update(from: basicInfo)
        }

        // Awards
        if let awardsFragment = fragment.ifIncludeAwards?.nuaInformation?.fragments.iOSChinaTripsCommerceOrderItemNuaInformationFragment {
            awards.update(from: awardsFragment)
        }

        // GuestInfo
        if let guestInfoFragment = fragment.ifIncludeGuestInfo?.fragments.iOSChinaTripsGuestInfoFragment {
            guestInfo.update(from: guestInfoFragment)
        }

        // Hotel
        if let hotelFragment = fragment.ifIncludeHotel?.property?.asHotel?.fragments.iOSChinaTripsHotelFragment {
            property.update(from: hotelFragment)
        }

        // Payment Method
        if let paymentMethodFragment = fragment.ifIncludePaymentMethod?.paymentMethods?.first??.fragments.iOSChinaTripsCommerceOrderItemPaymentMethodFragment {
            paymentMethod.update(from: paymentMethodFragment)
        }

        // Product type hotel room
        if let productTypeFragment = fragment.ifIncludeProductType?.productType?.asCommerceOrderItemProductTypeHotelRoom?.fragments.iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment {
            update(from: productTypeFragment)
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment) {
        reservation.reservationType =?! fragment.reservationType.flatMap(ReservationType.init(rawValue:))

        // Sleeping room segment
        if let sleepingRoomFragment = fragment.ifIncludeSleepingRoomSegment?.sleepingRoomSegment?.fragments.iOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment {
            room.update(from: sleepingRoomFragment)
        }

        // Hotel ops
        if let hotelOpsFragment = fragment.ifIncludeHotelOperations?.hotelOperations?.fragments.iOSChinaTripsCommerceOrderItemProductHotelOpsFragment {
            update(from: hotelOpsFragment)
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemProductHotelOpsFragment) {
        if let hotelOpsStayFragment = fragment.ifIncludeStay?.stay.asHotelOpsStay?.fragments.iOSChinaTripsHotelOpsStayFragment {
            update(from: hotelOpsStayFragment)
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment) {
        stay.update(from: fragment)

        if let servicesFragment = fragment.ifIncludeServices?.fragments.iOSChinaTripsHotelOpsStayGuestServicesFragment {
            services.update(from: servicesFragment)
        }
    }

    func update(from fragment: TripsUXLGraph.IOSChinaTripsLoyaltyInformationFragment) {
        guard let edges = fragment.accountActivity?.edges else { return }

        let accountActivities: [LoyaltyAccountActivity] = edges
            .compactMap { $0?.node?.asLoyaltyAccountActivity?.fragments.iOSChinaTripsAccountActivityFragment }
            .compactMap { try? LoyaltyAccountActivity(from: $0) }

        matchEarnings(from: accountActivities)
    }

    private func matchEarnings(from accountActivities: [LoyaltyAccountActivity]) {
        // Find matching account activity by:
        // 1. Property ID match
        // 2. Date overlap (activity dates overlap with trip dates)

        let matchingActivity = accountActivities.first { activity in
            // Check property match
            guard let tripPropertyId = property.id,
                  activity.propertyIds.contains(tripPropertyId) else {
                return false
            }

            // Check date overlap
            let tripStart = arrivalDate
            let tripEnd = departureDate
            let activityStart = activity.startDate
            let activityEnd = activity.endDate

            // Dates overlap if: activity starts before trip ends AND activity ends after trip starts
            return activityStart < tripEnd && activityEnd > tripStart
        }

        if let activity = matchingActivity {
            earnings = activity.earnings
        }
    }
}

// MARK: - Reservation

extension Reservation {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemFragment.BasicInformation) {
        confirmationNumber =?! fragment.confirmationNumber
        cancellationNumber =?! fragment.cancellationNumber
        arrivalDate =?! fragment.startDate.flatMap { try? $0.asLocalDate() }
        departureDate =?! fragment.endDate.flatMap { try? $0.asLocalDate() }
        creationDate =?! fragment.creationDate.flatMap { try? $0.asDate() }
        isRedemption =?! fragment.isRedemption
        isCancellable =?! fragment.isCancellable
        isModifiable =?! fragment.isModifiable
        isOnlineTravelAgent =?! fragment.isOta
        lengthOfStay =?! fragment.lengthOfStay
        isCertificateAttached =?! fragment.isCertificateAttached
        isInHouse =?! fragment.isInHouse
        isPlatinumOverride =?! fragment.isPlatinumOverride
        isVistanaOwnerWeek =?! fragment.isSvoOwner
        rateSource =?! fragment.sourceOfRate?.value.map(RateSource.init(from:))
        creator =?! fragment.creatorChannelId.flatMap(Creator.init(rawValue:))
        bookingLanguage =?! fragment.bookingLanguage
    }
}

// MARK: - Property

extension Property {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelFragment) {
        self.id =? fragment.id
        self.timeZoneName =? fragment.basicInformation?.asHotelBasicInformation?.timeZone?.code
    }
}

// MARK: - Guest Info

extension GuestInfo {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsGuestInfoFragment) {
        // GuestList
        if let guestListFragment = fragment.guestList?.fragments.iOSChinaTripsCommerceOrderGuestListFragment {
            if let primaryGuestFragment = guestListFragment.primaryGuest?.fragments.iOSChinaTripsCommerceGuestInfoFragment {
                self.primaryGuest.update(from: primaryGuestFragment)
            }
            self.additionalGuests =? guestListFragment.additionalGuests?.compactMap {
                ($0?.fragments.iOSChinaTripsCommerceGuestInfoFragment).map(AdditionalGuest.init(from:))
            } ?? []
            self.rewardsNumber =? guestListFragment.rewardsNumber
        }

        // GuestCount
        if let guestCountFragment = fragment.guestCount?.fragments.iOSChinaTripsCommerceGuestCountFragment {
            self.numberInParty =?! guestCountFragment.numberInParty
            self.numberOfAdults =?! guestCountFragment.numberOfAdults
            self.numberOfChildren =?! guestCountFragment.numberOfChildren
            self.childAges =?! guestCountFragment.childAges?.compactMap { $0 } ?? []
        }
    }
}

extension PrimaryGuest {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceGuestInfoFragment) {
        self.givenName =?! fragment.name?.givenName
        self.surname =?! fragment.name?.surname
        self.rewardsNumber =?! fragment.rewardsNumber
        // Find primary address
        if let primaryAddressFragment = fragment.addresses?.compactMap({ $0 })
            .first(where: { $0.isPrimary == true })?
            .fragments.iOSChinaTripsCommerceGuestAddressFragment {
            self.address.update(from: primaryAddressFragment)
        }
        // Find primary email
        self.email =?! fragment.emails?.compactMap({ $0 })
            .first(where: { $0.isPrimary == true })?.address
        // Get first phone number
        self.phoneNumber =?! fragment.phones?.compactMap({ $0 }).first?.number?.original
    }
}

extension Address {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceGuestAddressFragment) {
        self.line1 =?! fragment.line1
        self.line2 =?! fragment.line2
        self.city =?! fragment.city
        if let countryCode = fragment.countryCode {
            self.country = Lookup(code: countryCode, description: countryCode)
        }
        self.postalCode =?! fragment.postalCode
        if let stateProvinceCode = fragment.stateProvinceCode {
            self.stateProvince =?! Lookup(code: stateProvinceCode, description: stateProvinceCode)
        }
        if let typeEnum = fragment.typeEnum?.value {
            self.type =?! Lookup(code: AddressType(from: typeEnum), description: fragment.typeCode)
        }
    }
}

// MARK: - Room

extension Room {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment) {
        self.id = fragment.id
        self.productId = fragment.product?.id

        if let basicInfoFragment = fragment.product?.basicInformation?.fragments.iOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment {
            update(from: basicInfoFragment)
        }

        if let photoGalleryFragment = fragment.product?.media?.photoGallery?.fragments.iOSChinaTripsCommerceProductImageConnectionFragment {
            update(from: photoGalleryFragment)
        }

        if let termsAndConditionsFragment = fragment.product?.termsAndConditions?.fragments.iOSChinaTripsHotelRoomTermsAndConditionsFragment {
            termsAndConditions.update(from: termsAndConditionsFragment)
        }

        self.rate.update(from: fragment)
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment) {
        self.type = fragment.type
        self.name = fragment.name
        self.description = fragment.description
        self.longDescription = fragment.longDescription
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceProductImageConnectionFragment) {
        self.images = fragment.edges?
            .compactMap { $0?.node?.fragments.iOSChinaTripsCommerceProductImageFragment }
            .map(MarriottImageSource.init) ?? []
    }
}

extension Room.Rate {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment) {
        // Rate name and description
        if let rateFragment = fragment.product?.rate?.fragments.iOSChinaTripsCommerceOrderProductHotelRoomRateFragment {
            self.name =?! rateFragment.name
            self.description =?! rateFragment.description
        }

        // Average nightly rate from totalRate
        if let subtotalFragment = fragment.product?.totalRate?.rateAmountsByMode?.average?.subtotal?.fragments.iOSChinaTripsMonetaryAmountFragment {
            self.averageNightlyRate =?! try? MonetaryAmount(from: subtotalFragment)
        }

        // Per-night rate breakdown
        if let rateDetailFragments = fragment.product?.rateDetails {
            let details = rateDetailFragments.compactMap { rateDetail -> Room.RateDetail? in
                guard let fragment = rateDetail?.fragments.iOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment else { return nil }
                return try? Room.RateDetail(from: fragment)
            }
            if !details.isEmpty {
                self.details =?! details
            }
        }
    }
}

extension Room.RateDetail {
    fileprivate init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment) throws {
        guard let rateId = fragment.id else {
            throw TripMappingError.missingData(description: "RateDetail.id is nil")
        }
        guard let startDateString = fragment.startDate else {
            throw TripMappingError.missingData(description: "RateDetail.startDate is nil")
        }
        let date = try startDateString.asLocalDate()
        let amount = try Room.RateAmount(from: fragment)

        var planType: Lookup<String>?
        if let ratePlanType = fragment.ratePlanType {
            planType = Lookup(code: ratePlanType, description: fragment.ratePlanTypeDescription)
        }

        self.init(
            rateId: rateId,
            planType: planType,
            amount: amount,
            date: date,
            isFreeNight: fragment.isFreeNight ?? false,
            isRedemption: fragment.isRedemption ?? false,
            isFna: fragment.isFna ?? false,
            fnaTopOffPoints: try? fragment.fnaTopOffPoints?.asInt()
        )
    }
}

extension Room.RateAmount {
    fileprivate init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment) throws {
        guard let rate = fragment.rate else {
            throw TripMappingError.missingData(description: "RateAmount rate is nil")
        }

        if let cashFragment = rate.asRateAmountCash {
            guard let amountFragment = cashFragment.amount?.fragments.iOSChinaTripsMonetaryAmountFragment else {
                throw TripMappingError.missingData(description: "RateAmount.cash.amount is nil")
            }
            self = .cash(Room.CashRate(amount: try MonetaryAmount(from: amountFragment)))
        } else if let pointsFragment = rate.asRateAmountPoints {
            self = .points(Room.PointsRate(
                points: pointsFragment.points ?? 0,
                freeNightsPoints: pointsFragment.freeNightsPoints
            ))
        } else if let cashAndPointsFragment = rate.asRateAmountCashAndPoints {
            guard let amountFragment = cashAndPointsFragment.amount?.fragments.iOSChinaTripsMonetaryAmountFragment else {
                throw TripMappingError.missingData(description: "RateAmount.cashAndPoints.amount is nil")
            }
            self = .cashAndPoints(Room.CashAndPointsRate(
                amount: try MonetaryAmount(from: amountFragment),
                points: cashAndPointsFragment.points ?? 0,
                freeNightsPoints: cashAndPointsFragment.freeNightsPoints
            ))
        } else {
            throw TripMappingError.missingData(description: "No matching RateAmount type found in fragment")
        }
    }
}

// MARK: - Pricing

extension Pricing {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderPricingFragment) {
        grandTotal =?! (fragment.totalPricing?.grandTotal?.fragments.iOSChinaTripsMonetaryAmountFragment).map { try? MonetaryAmount(from: $0) }
        subTotal =?! (fragment.totalPricing?.subtotal?.fragments.iOSChinaTripsMonetaryAmountFragment).map { try? MonetaryAmount(from: $0) }
        totalTaxes =?! (fragment.totalPricing?.taxes?.fragments.iOSChinaTripsMonetaryAmountFragment).map { try? MonetaryAmount(from: $0) }
        
        roomPricings =?! fragment.items?
            .compactMap { $0?.fragments.iOSChinaTripsCommerceOrderItemPricingFragment }
            .map { RoomPricing(from: $0) }
    }
}

extension RoomPricing {
    
    fileprivate init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemPricingFragment) {
        self.grandTotal = (fragment.totalPricing?.grandTotal?.fragments.iOSChinaTripsMonetaryAmountFragment).flatMap { try? MonetaryAmount(from: $0) }
        self.subTotal = (fragment.totalPricing?.subtotal?.fragments.iOSChinaTripsMonetaryAmountFragment).flatMap { try? MonetaryAmount(from: $0) }
        self.totalTaxes = (fragment.totalPricing?.taxes?.fragments.iOSChinaTripsMonetaryAmountFragment).flatMap { try? MonetaryAmount(from: $0) }
        self.points = try? fragment.totalPricing?.points?.asInt()
        
        self.fees = fragment.productType?.asCommerceOrderItemProductTypeHotelRoom?.sleepingRoomSegment?.product?.totalPricing?.feeDetails?
            .compactMap { $0?.fragments.iOSChinaTripsCommerceTaxAndFeeDetailFragment }
            .compactMap { try? Fee(from: $0) } ?? []
        
        self.taxes = fragment.productType?.asCommerceOrderItemProductTypeHotelRoom?.sleepingRoomSegment?.product?.totalPricing?.taxDetails?
            .compactMap { $0?.fragments.iOSChinaTripsCommerceTaxAndFeeDetailFragment }
            .compactMap { try? Tax(from: $0) } ?? []
    }

}

// MARK: - Payment Method

extension PaymentMethod {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemPaymentMethodFragment) {
        if let paymentTypeCode = fragment.typeCode {
            self.paymentType =?! Lookup(code: paymentTypeCode, description: fragment.type?.description)
        }
        self.asPayment =?! fragment.asPayment ?? true
        self.description =?! fragment.description

        if let creditCardData = fragment.creditCards?.first.flatMap({ $0 }) {
            creditCard.update(from: creditCardData)
        }
    }
}

extension CreditCard {
    fileprivate mutating func update(from creditCardData: TripsUXLGraph.IOSChinaTripsCommerceOrderItemPaymentMethodFragment.CreditCard) {
        cardholderName =?! creditCardData.cardHolderName
        description =?! creditCardData.creditCardDescription
        lastFourDigits =?! creditCardData.lastFourDigits
        expirationDate.month =?! creditCardData.expirationDate?.month
        expirationDate.year =?! creditCardData.expirationDate?.year
        if let typeCode = creditCardData.type?.typeCode {
            type =?! Lookup(code: typeCode, description: creditCardData.type?.description)
        }
    }
}

// MARK: - Awards

extension Awards {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemNuaInformationFragment) {
        self.isEligible = fragment.nuaEligibilityStatus?.eligibleForNuaUpgrade ?? false
        self.tokensRequired = fragment.nuaEligibilityStatus?.nuaTokensRequired

        let optionFragments = fragment.nuaEligibilityStatus?.edges.compactMap { edge in
            edge?.node?.roomInformation?.fragments.iOSChinaTripsNUAPropertyRoomTypeFragment
        } ?? []
        self.options = optionFragments.compactMap { try? AwardOption(from: $0) }

        if let requestStatus = fragment.nuaRequestStatus {
            self.request = try? AwardRequest(from: requestStatus)
        }
    }
}

// MARK: - Stay

extension Stay {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment) {
        if let stayStatusFragment = fragment.ifIncludeStayStatus?.stayStatus?.fragments.iOSChinaTripsHotelOpsStayStatusFragment {
            update(from: stayStatusFragment)
        }

        if let checkInFragment = fragment.ifIncludeCheckIn?.fragments.iOSChinaTripsHotelOpsStayCheckInFragment {
            update(from: checkInFragment)
        }

        if let checkOutFragment = fragment.ifIncludeCheckOut?.fragments.iOSChinaTripsHotelOpsStayCheckOutFragment {
            update(from: checkOutFragment)
        }

        if let housekeepingFragment = fragment.ifIncludeHousekeeping?.fragments.iOSChinaTripsHotelOpsStayHousekeepingFragment {
            isHouseKeepingServiceOffered =? housekeepingFragment.eligibilityInfo?.isHouseKeepingServiceOffered
            update(from: housekeepingFragment)
        }

        if let parkingFragment = fragment.ifIncludeParking?.fragments.iOSChinaTripsHotelOpsStayParkingFragment {
            update(from: parkingFragment)
        }

        if let currencyFragment = fragment.ifIncludeCurrency?.fragments.iOSChinaTripsHotelOpsStayCurrencyFragment {
            update(from: currencyFragment)
        }

        if let digitalKeyFragment = fragment.ifIncludeDigitalKey?.fragments.iOSChinaTripsHotelOpsStayDigitalKeyFragment {
            isDeviceRegistered =? digitalKeyFragment.eligibilityInfo?.isDeviceRegistered
            update(from: digitalKeyFragment)
        }

        if let digitalRoomFragment = fragment.ifIncludeDigitalRoom?.fragments.iOSChinaTripsHotelOpsStayDigitalRoomFragment {
            update(from: digitalRoomFragment)
        }

        if let eligibilityFragment = fragment.ifIncludeEligibilityInfo?.fragments.iOSChinaTripsHotelOpsStayEligibilityInfoFragment {
            update(from: eligibilityFragment)
        }
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayStatusFragment) {
        let statusType = fragment.status?.value
        let reservationStatus = fragment.reservationStatus?.value
        /// Check in status
        self.checkInStatus = switch (statusType, reservationStatus) {
        case (_, .checkedInHouse): .checkedInHouse
        case (.checkInEligible, _): .eligible
        case (.checkInModifiable, _): .checkedInMobile
        default: .none
        }
        /// Check out status
        self.checkOutStatus = switch (statusType, reservationStatus) {
        case (.checkOutEligible, _): .eligible
        case (_, .checkedOut): .checkedOut
        default: .none
        }
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayCheckInFragment) {
        self.checkIn.estimatedArrivalTime =? fragment.checkIn?.estimatedArrivalTime.flatMap { try? $0.asLocalTime() }

        let hasUserSetCheckOutTime = fragment.checkIn?.isLateCheckOutRequested ?? false
        let isLateCheckoutConfirmed = fragment.checkIn?.isLateCheckOutConfirmed ?? false
        let lateCheckoutTime = try? fragment.checkIn?.lateCheckOutTime?.asLocalTime()

        if hasUserSetCheckOutTime || isLateCheckoutConfirmed {
            guard let lateCheckoutTime else {
                self.checkOut.lateCheckOutRequestStatus = .none
                return
            }

            self.checkOut.lateCheckOutRequestStatus = isLateCheckoutConfirmed
                ? .confirmed(lateCheckoutTime: lateCheckoutTime)
                : .requested(lateCheckoutTime: lateCheckoutTime)
        } else {
            self.checkOut.lateCheckOutRequestStatus = .none
        }
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayCheckOutFragment) {
        self.checkOut.estimatedDepartureTime =? fragment.checkOut?.departureTime.flatMap { try? $0.asLocalTime() }
        if fragment.eligibilityInfo?.isCheckOutEligible == true {
            self.checkOutStatus =? .eligible
        }
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayHousekeepingFragment) {
        housekeeping.update(from: fragment)
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayParkingFragment) {
        parking.update(from: fragment)
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayCurrencyFragment) {
        currency.update(from: fragment)
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayDigitalKeyFragment) {
        mobileKeyService.update(from: fragment)
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayDigitalRoomFragment) {
        let roomFragments = fragment.digitalRooms?.compactMap { $0?.fragments.iOSChinaTripsHotelOpsDigitalRoomFragment } ?? []
        self.rooms = roomFragments.compactMap { try? AssignedRoom(from: $0) }
    }

    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayEligibilityInfoFragment) {
        self.mobileKeyService.isEligible =? fragment.eligibilityInfo?.canRequestDigitalKey ?? false
        self.isMobileDiningEnabled =? fragment.eligibilityInfo?.isMobileDiningEnabled
        self.isDeviceRegistered =? fragment.eligibilityInfo?.isDeviceRegistered
        self.isHouseKeepingServiceOffered =? fragment.eligibilityInfo?.isHouseKeepingServiceOffered
        if fragment.eligibilityInfo?.isCheckOutEligible == true {
            self.checkOutStatus =? .eligible
        }
    }
}

extension Stay.HousekeepingInfo {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayHousekeepingFragment) {
        if let frequencyString = fragment.houseKeeping?.frequency,
           let frequencyCode = try? Frequency(from: frequencyString) {
            frequency =? Lookup(code: frequencyCode)
        }
        if let optionValue = fragment.houseKeeping?.optionSelected?.value {
            option =? Option(from: optionValue)
        }
        if let serviceLevelValue = fragment.houseKeeping?.serviceLevel?.value {
            serviceLevel =? Lookup(code: ServiceLevel(from: serviceLevelValue))
        }
        if let isModifiable = fragment.houseKeeping?.isModifiable {
            self.isModifiable = isModifiable
        }
    }
}

extension Stay.ParkingInfo {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayParkingFragment) {
        selected =?! fragment.parkingOption.flatMap {
            try? Option(from: $0.fragments.iOSChinaTripsHotelOpsParkingOptionFragment)
        }
        options =?! fragment.stayPropertyFeatures?.first??.parkingOptions?
            .compactMap { $0?.fragments.iOSChinaTripsHotelOpsParkingOptionFragment }
            .compactMap { try? Option(from: $0) }
        isOfferedAtProperty =?! fragment.eligibilityInfo?.isParkingOfferedAtProperty ?? false
    }
}

extension Stay.CurrencyInfo {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayCurrencyFragment) {
        selected =?! fragment.currencyOption?.code.map {
            Lookup(code: $0, description: fragment.currencyOption?.description)
        }
        alternate =?! fragment.stayPropertyFeatures?.first??.currencyOptions?
            .compactMap { $0 }
            .first { $0.code != "LOC" }
            .map { Lookup(code: $0.code ?? "", description: $0.description) }
        isChangeAllowed =?! fragment.eligibilityInfo?.isCurrencyChangeAllowed ?? false
    }
}

extension MobileKeyService {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayDigitalKeyFragment) {
        isEligible =? fragment.eligibilityInfo?.canRequestDigitalKey ?? false
        if let keyStatus = fragment.digitalKeyInfo?.keyStatus {
            self.keyStatus =? MobileKeyStatus(from: keyStatus)
        }
    }
}

// MARK: - Guest Services

extension GuestServices {
    fileprivate mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayGuestServicesFragment) {
        self.isEnabled =?! fragment.eligibilityInfo?.isServiceRequestEnabled ?? false

        let serviceFragments = fragment.stayPropertyFeatures?.first??.guestServices?.edges.compactMap { edge in
            edge?.node?.fragments.iOSChinaTripsHotelOpsServiceFragment
        } ?? []
        self.options =?! serviceFragments.compactMap { try? GuestServiceOption(from: $0) }

        let requestFragments = fragment.serviceRequests?.edges.compactMap { edge in
            edge?.node?.fragments.iOSChinaTripsHotelOpsActiveStayServiceRequestFragment
        } ?? []
        self.requests =?! requestFragments.compactMap { try? GuestServiceRequest(from: $0) }

        self.isChatEnabled =?! fragment.stayPropertyFeatures?.first??.cmsInfo?.isChatEnabled ?? false
        self.cmsVendor =?! fragment.stayPropertyFeatures?.first??.cmsInfo?.cmsVendor
    }
}

extension GuestServiceOption {
    fileprivate init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsServiceFragment) throws {
        guard let codeString = fragment.code else {
            throw ParseError.missingValue("GuestServiceOption.service.code")
        }
        guard let hotelOpsType = TripsUXLGraph.HotelOpsStayServiceCategoryType(rawValue: codeString) else {
            throw ParseError.invalidEnumValue(codeString, type: String(describing: TripsUXLGraph.HotelOpsStayServiceCategoryType.self))
        }
        let serviceCode = try GuestServiceCode(from: hotelOpsType)
        guard let serviceDescription = fragment.description else {
            throw ParseError.missingValue("GuestServiceOption.service.description")
        }
        self.service = Lookup(code: serviceCode, description: serviceDescription)

        if let categoryCodeString = fragment.category?.code {
            guard let categoryHotelOpsType = TripsUXLGraph.HotelOpsStayServiceCategoryType(rawValue: categoryCodeString) else {
                throw ParseError.invalidEnumValue(categoryCodeString, type: String(describing: TripsUXLGraph.HotelOpsStayServiceCategoryType.self))
            }
            let categoryCode = try GuestServiceCategoryCode(from: categoryHotelOpsType)
            guard let categoryDescription = fragment.category?.description else {
                throw ParseError.missingValue("GuestServiceOption.category.description")
            }
            self.category = Lookup(code: categoryCode, description: categoryDescription)
        } else {
            self.category = nil
        }

        self.isDueDateAllowed = fragment.isDueDateAllowed ?? false
        self.isRequestNoteRequired = fragment.isRequestNoteRequired ?? false
        self.minCount = fragment.minCount ?? 0
        self.maxCount = fragment.maxCount ?? 0
    }
}

extension GuestServiceRequest {
    static func parseServiceRequestDate(_ value: String) -> Date? {
        DateParser.parse(value)
    }

    fileprivate static func parseStatusCode(_ code: String) throws -> GuestServiceRequestStatus {
        switch code.uppercased() {
        case "CLOSED": return .closed
        case "FAILED": return .failed
        case "IN_PROGRESS": return .inProgress
        case "OPEN": return .open
        default: throw ParseError.invalidValue("GuestServiceRequest.status.code: \(code)")
        }
    }

    fileprivate init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsActiveStayServiceRequestFragment) throws {
        guard let id = fragment.id else {
            throw ParseError.missingValue("GuestServiceRequest.id")
        }

        guard let serviceCodeEnum = fragment.service?.code?.value else {
            throw ParseError.missingValue("GuestServiceRequest.service.code")
        }
        let serviceCode = try GuestServiceCode(from: serviceCodeEnum)
        let service = Lookup(code: serviceCode, description: fragment.service?.description)

        let category: Lookup<GuestServiceCategoryCode>?
        if let categoryCodeEnum = fragment.service?.category?.code?.value {
            let categoryCode = try GuestServiceCategoryCode(from: categoryCodeEnum)
            category = Lookup(code: categoryCode, description: fragment.service?.category?.description)
        } else {
            category = nil
        }

        guard let statusCodeString = fragment.status?.code else {
            throw ParseError.missingValue("GuestServiceRequest.status.code")
        }
        let statusCode = try Self.parseStatusCode(statusCodeString)
        let status = Lookup(code: statusCode, description: fragment.status?.description)

        self.id = id
        self.service = service
        self.category = category
        self.status = status
        self.quantity = fragment.quantity
        self.issuedAt = fragment.issueDate.flatMap(Self.parseServiceRequestDate)
        self.dueDate = fragment.dueDate.flatMap(Self.parseServiceRequestDate)
    }
}


// MARK: - GraphQL Helpers

extension TripsUXLGraph.IOSChinaTripsCommerceOrderFragment {
    
    fileprivate var orderItemFragments: [TripsUXLGraph.IOSChinaTripsCommerceOrderItemFragment] {
        let fragments = items?
            .compactMap { item -> TripsUXLGraph.IOSChinaTripsCommerceOrderItemFragment? in
                item?.fragments.iOSChinaTripsCommerceOrderItemFragment
            } ?? []

        let nonCancelled = fragments.filter { $0.basicInformation?.cancellationNumber == nil }
        let cancelled = fragments.filter { $0.basicInformation?.cancellationNumber != nil }

        /// non-cancelled first, while preserving original items order within each group
        return nonCancelled + cancelled
    }

    fileprivate var primaryOrderItemFragment: TripsUXLGraph.IOSChinaTripsCommerceOrderItemFragment? {
        orderItemFragments.first
    }

}

// MARK: - Stay.AssignedRoom

extension Stay.AssignedRoom {
    init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsDigitalRoomFragment) throws {
        guard let roomNumber = fragment.roomNumber else {
            throw ParseError.missingValue("IOSChinaTripsHotelOpsDigitalRoomFragment.roomNumber")
        }
        self.number = roomNumber
        self.directions = fragment.directionsToElevatorsFromFrontEntrance
        self.friendlyRoomName = fragment.friendlyRoom
        self.isPrimary = fragment.isPrimary ?? false
    }
}

// MARK: - Fee

extension Fee {
    init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceTaxAndFeeDetailFragment) throws {
        guard let code = fragment.code else {
            throw TripMappingError.missingData(description: "Fee code is missing")
        }
        guard let amountFragment = fragment.amount?.fragments.iOSChinaTripsMonetaryAmountFragment else {
            throw TripMappingError.missingData(description: "Fee amount is missing")
        }
        self.costType = Lookup(code: code, description: fragment.description)
        self.amount = try MonetaryAmount(from: amountFragment)
    }
}

// MARK: - Tax

extension Tax {
    init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceTaxAndFeeDetailFragment) throws {
        guard let code = fragment.code else {
            throw TripMappingError.missingData(description: "Tax code is missing")
        }
        guard let amountFragment = fragment.amount?.fragments.iOSChinaTripsMonetaryAmountFragment else {
            throw TripMappingError.missingData(description: "Tax amount is missing")
        }
        self.costType = Lookup(code: code, description: fragment.description)
        self.amount = try MonetaryAmount(from: amountFragment)
    }
}

// MARK: - AdditionalGuest

extension AdditionalGuest {
    init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceGuestInfoFragment) {
        self.givenName = fragment.name?.givenName
        self.surname = fragment.name?.surname
    }
}

// MARK: - AwardOption

extension AwardOption {
    init(from fragment: TripsUXLGraph.IOSChinaTripsNUAPropertyRoomTypeFragment) throws {
        let idString = fragment.id
        guard let lastComponent = idString.split(separator: ".").last else {
            throw ParseError.missingValue("IOSChinaTripsNUAPropertyRoomTypeFragment.id")
        }
        let images = fragment.photoGallery?.asHotelRoomProductImageConnection?.edges?.compactMap {
            ($0?.node?.fragments.iOSChinaTripsProductImageFragment).map(MarriottImageSource.init(from:))
        } ?? []

        let roomTypeDetails: [RoomTypeDetail] = fragment.details?.compactMap { detail in
            guard let detail,
                  let title = detail.type?.description else { return nil }
            let descriptions = detail.descriptions?.compactMap { $0 } ?? []
            return RoomTypeDetail(title: title, descriptions: descriptions)
        } ?? []

        self.init(
            id: String(lastComponent),
            name: fragment.name,
            description: fragment.description,
            categoryCode: fragment.categoryCode,
            roomTypeCode: fragment.roomTypeCode,
            images: images,
            roomTypeDetails: roomTypeDetails
        )
    }
}

// MARK: - AwardRequest

extension AwardRequest {
    init(from nuaRequestStatus: TripsUXLGraph.IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaRequestStatus) throws {
        guard let statusCode = nuaRequestStatus.status else {
            throw ParseError.missingValue("NuaRequestStatus.status")
        }
        let options = nuaRequestStatus.roomTypes?.compactMap {
            ($0?.roomInformation?.fragments.iOSChinaTripsNUAPropertyRoomTypeFragment).flatMap { try? AwardOption(from: $0) }
        } ?? []

        self.init(
            type: "SUITE_NIGHT_AWARD",
            status: AwardRequestStatus(code: statusCode),
            requestDate: try? nuaRequestStatus.requestDate?.asDate(),
            options: options
        )
    }
}

// MARK: - TermsAndConditions

extension TermsAndConditions {
    mutating func update(from fragment: TripsUXLGraph.IOSChinaTripsHotelRoomTermsAndConditionsFragment) {
        self.mustAcceptTermsAndConditions =?! fragment.mustAcceptTermsAndConditions
        self.verificationRequired =?! fragment.verificationRequired
        self.rules =?! fragment.rules?.compactMap {
            ($0?.fragments.iOSChinaTripsHotelRoomRuleFragment).flatMap { try? Rule(from: $0) }
        }
        self.cancellationFee = (fragment.cancelFee?.amount?.fragments.iOSChinaTripsMonetaryAmountFragment).flatMap { try? MonetaryAmount(from: $0) }
        self.freeCancellationUntil = try? fragment.freeCancellationUntil?.asDate()
    }
}

extension TermsAndConditions.Rule {
    init(from fragment: TripsUXLGraph.IOSChinaTripsHotelRoomRuleFragment) throws {
        guard let lookupFragment = fragment.type?.fragments.iOSChinaTripsLookupFragment else {
            throw ParseError.missingValue("type")
        }
        self.category = try Lookup(from: lookupFragment)
        self.descriptions = fragment.descriptions?.compactMap { $0 } ?? []
        self.nonRefundable = fragment.nonRefundable ?? false
        self.isModifiable = fragment.isModifiable ?? false
        self.deadline = try? fragment.dateTime?.asDate()
        self.policyTier = fragment.ordinal
    }
}
