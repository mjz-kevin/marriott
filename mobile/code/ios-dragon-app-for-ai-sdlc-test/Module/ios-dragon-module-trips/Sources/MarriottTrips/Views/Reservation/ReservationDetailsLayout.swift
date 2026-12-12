//
//  ReservationDetailsLayout.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/19/25.
//

import Foundation
import Common

extension Trip {
    var reservationDetailsLayout: ReservationDetailsLayout {
        ReservationDetailsLayout(trip: self)
    }

    struct ReservationDetailsLayout {
        let trip: Trip
    }
}

extension Trip.ReservationDetailsLayout {
    // MARK: - Rule Types

    
    /// HAC - Hotel Attribute Code
    /// - in the global app, these only appear in relation to transportation
    enum HACCode: String {
        case offSiteParking = "HAC.63" /// Off-site parking / Off-site parking, fee: 44.00 USD daily
        case valet = "HAC.97" /// Valet Parking /  Valet parking, fee: 95.00 USD daily
        case parkingInfo = "HAC.68" /// Parking / Additional Parking Information Details
        case onSiteParking = "HAC.64" /// On-site parking / Complimentary on-site parking
//        case nearbyCarRental = "HAC.15" /// Car Rental, Nearby / Enterprise Rent-A-Car, 1-617-262-8222
//        case evChargingStations = "HAC.316" /// Electric car charging stations /Complimentary EV Charging
    }
    
    // TODO: does order matter here?
    var transportationCodesToDisplay: [HACCode] {
        [.offSiteParking, .valet, .parkingInfo, .onSiteParking]
    }
    
    var cancellationRuleCategoriesToDisplay: [TermsAndConditions.RuleCategory] {
        [.cancellationPolicy, .cancellationFee, .cancellationPolicyCompact, .advanceDeposit]
    }
    
    /*
     /// seems like HAC.97 has the name strings that go into the details
     {
       "__typename": "PropertyTransportation",
       "id": "SEFDLjk3fFZhbGV0IHBhcmtpbmcsIGZlZTogOTUuMDAgVVNEIGRhaWx5",
       "attribute": "HAC.97",
       "name": "Valet parking, fee: 95.00 USD daily",
       "description": null,
       "fees": [],
       "type": {
         "__typename": "Lookup",
         "code": "Valet Parking",
         "label": null,
         "description": "Valet Parking",
         "enumCode": null
       }
     },
     {
               "__typename": "PropertyTransportation",
               "id": "SEFDLjE1fEVudGVycHJpc2UgUmVudC1BLUNhciwgMS02MTctMjYyLTgyMjI",
               "attribute": "HAC.15",
               "name": "Enterprise Rent-A-Car, 1-617-262-8222",
               "description": null,
               "fees": [],
               "type": {
                 "__typename": "Lookup",
                 "code": "Car Rental, Nearby",
                 "label": null,
                 "description": null,
                 "enumCode": null
               }
             },
     
     {
       "__typename": "PropertyTransportation",
       "id": "SEFDLjMxNnxDb21wbGltZW50YXJ5IEVWIENoYXJnaW5n",
       "attribute": "HAC.316",
       "name": "Complimentary EV Charging",
       "description": null,
       "fees": [],
       "type": {
         "__typename": "Lookup",
         "code": "Electric car charging stations",
         "label": null,
         "description": "Electric car charging stations",
         "enumCode": null
       }
     },
     */
    
    /*
     "policies": {
       "__typename": "PropertyPolicies",
       "checkInTime": "16:00",
       "checkOutTime": "11:00",
       "petPolicy": null,
       "petsAllowed": true,
       "smokefree": true,
       "petsPolicyDescription": "2 pets per room with USD 150 per room per stay fee and signed pet agreement.",
       "petsPolicyDetails": [
         {
           "__typename": "PropertyPetsPolicyDetails",
           "refundableFee": null,
           "refundableFeeType": null,
           "nonRefundableFee": 150,
           "nonRefundableFeeType": "Per Stay",
           "numberAllowed": 2,
           "additionalPetFee": null,
           "additionalPetFeeType": null,
           "weightRestricted": null,
           "maxWeight": null
         }
       ]
     }
     */
    
    
    /*
     "termsAndConditions": {
       "__typename": "HotelRoomTermsAndConditions",
       "cancelFee": null,
       "cancellationPolicy": null,
       "certificationRequired": false,
       "depositPolicy": null,
       "freeCancellationUntil": null,
       "guaranteePolicy": null,
       "maximumOccupancy": 4,
       "mustAcceptTermsAndConditions": false,
       "rewardBenefit": {
         "__typename": "HotelRoomTermsAndConditionsRewardBenefit",
         "descriptions": null,
         "invoked": null
       },
       "rules": [
         {
           "__typename": "HotelRoomRule",
           "dateTime": null,
           "descriptions": [
             "Please note that we will assess a fee of 1032.81 USD if you must cancel after this deadline.  If you have made a prepayment, we will retain all or part of your prepayment. If not, we will charge your credit card."
           ],
           "isModifiable": null,
           "nonRefundable": false,
           "ordinal": null,
           "type": {
             "__typename": "Lookup",
             "code": "CF",
             "label": null,
             "description": "Cancellation fee",
             "enumCode": null
           },
           "feeBasis": {
             "__typename": "HotelRoomFeeBasis",
             "type": {
               "__typename": "Lookup",
               "code": "by-night",
               "label": null,
               "description": "Fee based on number of nights",
               "enumCode": null
             },
             "value": "1"
           },
           "includesTax": true,
           "depositMethod": null,
           "mailPaymentTo": null,
           "stayPortion": {
             "__typename": "Lookup",
             "code": "first-night",
             "label": null,
             "description": "first night",
             "enumCode": null
           },
           "mustStay": {
             "__typename": "HotelRoomMustStay",
             "type": null,
             "value": null
           },
           "mustArriveOnDaysOfWeek": null,
           "mustStayOverDaysOfWeek": null,
           "timeOffset": {
             "__typename": "HotelRoomTimeOffset",
             "offset": null,
             "time": null,
             "days": null
           },
           "autocancel": null
         },
         {
           "__typename": "HotelRoomRule",
           "dateTime": null,
           "descriptions": [
             "Marriott Rewards Member Only Retail Rates",
             "- 2 percent off Weekdays",
             "- 5 percent off Weekends"
           ],
           "isModifiable": null,
           "nonRefundable": null,
           "ordinal": null,
           "type": {
             "__typename": "Lookup",
             "code": "RF",
             "label": null,
             "description": "Rate facts",
             "enumCode": null
           },
           "feeBasis": {
             "__typename": "HotelRoomFeeBasis",
             "type": null,
             "value": null
           },
           "includesTax": null,
           "depositMethod": null,
           "mailPaymentTo": null,
           "stayPortion": null,
           "mustStay": {
             "__typename": "HotelRoomMustStay",
             "type": null,
             "value": null
           },
           "mustArriveOnDaysOfWeek": null,
           "mustStayOverDaysOfWeek": null,
           "timeOffset": {
             "__typename": "HotelRoomTimeOffset",
             "offset": null,
             "time": null,
             "days": null
           },
           "autocancel": null
         },
         {
           "__typename": "HotelRoomRule",
           "dateTime": "2025-09-22T12:19:00Z",
           "descriptions": [
             "We will need a credit card number to reserve your room."
           ],
           "isModifiable": null,
           "nonRefundable": null,
           "ordinal": null,
           "type": {
             "__typename": "Lookup",
             "code": "GP",
             "label": null,
             "description": "Guarantee policy",
             "enumCode": null
           },
           "feeBasis": {
             "__typename": "HotelRoomFeeBasis",
             "type": null,
             "value": null
           },
           "includesTax": null,
           "depositMethod": null,
           "mailPaymentTo": null,
           "stayPortion": null,
           "mustStay": {
             "__typename": "HotelRoomMustStay",
             "type": null,
             "value": null
           },
           "mustArriveOnDaysOfWeek": null,
           "mustStayOverDaysOfWeek": null,
           "timeOffset": {
             "__typename": "HotelRoomTimeOffset",
             "offset": {
               "__typename": "Lookup",
               "code": "at-time-of-booking",
               "label": null,
               "description": "at time of booking",
               "enumCode": null
             },
             "time": "12:19:00",
             "days": 0
           },
           "autocancel": false
         },
         {
           "__typename": "HotelRoomRule",
           "dateTime": "2025-09-23T23:59:00Z",
           "descriptions": [
             "You may cancel your reservation for no charge before 11:59 PM local hotel time on 2025-09-23 (3 day[s] before arrival)."
           ],
           "isModifiable": true,
           "nonRefundable": null,
           "ordinal": null,
           "type": {
             "__typename": "Lookup",
             "code": "CP",
             "label": null,
             "description": "Cancellation policy",
             "enumCode": null
           },
           "feeBasis": {
             "__typename": "HotelRoomFeeBasis",
             "type": null,
             "value": null
           },
           "includesTax": null,
           "depositMethod": null,
           "mailPaymentTo": null,
           "stayPortion": null,
           "mustStay": {
             "__typename": "HotelRoomMustStay",
             "type": null,
             "value": null
           },
           "mustArriveOnDaysOfWeek": null,
           "mustStayOverDaysOfWeek": null,
           "timeOffset": {
             "__typename": "HotelRoomTimeOffset",
             "offset": {
               "__typename": "Lookup",
               "code": "days-before-arrival",
               "label": null,
               "description": "days before arrival",
               "enumCode": null
             },
             "time": null,
             "days": 3
           },
           "autocancel": null
         }
       ],
       "verificationRequired": false
     },
     */

    // MARK: - Section Types

    enum Section: Identifiable {
        var id: Self { self }
        case room
        case payment
        case modify
        case additional
    }

    // MARK: - Room Section

    enum RoomLinkListItem: Identifiable {
        var id: Self { self }
        case awards
        case upsells
        case customize
    }

    // MARK: - Payment Section

    enum PaymentSectionItem: Identifiable {
        var id: Self { self }
        case totalCost
        case creditCardPromo
        case linkList
        case otaDisclaimer
    }

    enum PaymentLinkListItem: Identifiable {
        var id: Self { self }
        case summary
        case paymentMethod
    }

    // MARK: - Modify Section

    enum ModifySectionMode: Equatable {
        case actions, platformNotice
    }

    enum ModifyLinkListItem: Identifiable {
        var id: Self { self }
        case bookAnother
        case modifyDates
        case cancel
    }

    // MARK: - Additional Section

    enum AdditionalSectionItem: Identifiable {
        var id: Self { self }
        case additionalRateDetails
        case hotelMessages
        case preferencesAndAccessibility
        case additionalCharges
        // case importantInformation  // e.g. check-in time, check-out time, pet policies, smoking policies, parking information etc.
    }

    enum AdditionalInfoItem: Identifiable {
        var id: Self { self }
        case propertyMessages
        case cancellationPolicy
        case depositPolicy
        case additionalCharges
        
    }

    // MARK: - Booking Type Properties

    var isOnlineTravelAgent: Bool {
        trip.reservation.isOnlineTravelAgent
    }

    var isBusiness: Bool {
        trip.reservation.creator == .smb
    }

    var isFliggy: Bool {
        trip.reservation.isFliggy
    }

    var isPlatformManaged: Bool {
        trip.reservation.isPlatformManaged
    }

    var blocksReservationChanges: Bool {
        trip.reservation.blocksReservationChanges
    }

    var isRedemption: Bool {
        trip.reservation.isRedemption
    }

    var isGroupReservation: Bool {
        trip.reservation.reservationType == .group
    }

    // MARK: - Feature Availability

//    var hasUpsells: Bool {
//        !trip.upsells.options.isEmpty
//    }

    var hasAwards: Bool {
        trip.awards.isEligible
    }

    var hasCreditCardPromo: Bool {
        // TODO: Requires external content API call
        false
    }

    var isCustomizable: Bool {
        isModifiable
    }

    // MARK: - Modification Properties

    var isModifiable: Bool {
        trip.reservation.isModifiable && !blocksReservationChanges
    }

    var isCancellable: Bool {
        trip.reservation.isCancellable && !blocksReservationChanges
    }

    var modifySectionMode: ModifySectionMode {
        isPlatformManaged ? .platformNotice : .actions
    }

    var showsModifyOrCancelEntry: Bool {
        isModifiable || isCancellable || isPlatformManaged
    }

    var channelSourceLabel: LocalizedStringResource? {
        switch trip.reservation.creator {
        case .fliggy, .alibaba:
            .ReservationDetails.reservationDetailChannelSourceFliggy
        case .wmp:
            .ReservationDetails.reservationDetailChannelSourceWmp
        default:
            nil
        }
    }

    var platformRestrictionText: LocalizedStringResource? {
        switch trip.reservation.creator {
        case .fliggy, .alibaba:
            .ReservationDetails.reservationDetailPlatformRestrictionFliggy
        case .wmp:
            .ReservationDetails.reservationDetailPlatformRestrictionWmp
        default:
            nil
        }
    }

    var freeCancellationDeadlineText: LocalizedStringResource? {
        guard let date = freeCancellationDeadline,
              let formattedDate = try? MarriottDate.instant(date).formatted(
                .custom(.medium(.hyphen)),
                timeZone: .gmt
              ) else { return nil }
        return .ReservationDetails.reservationDetailFreeCancellationDeadline(formattedDate)
    }

    // GraphQL often leaves freeCancellationUntil null. CP/CF/CPC rule deadlines still display.
    private var freeCancellationDeadline: Date? {
        if let until = trip.room.termsAndConditions.freeCancellationUntil {
            return until
        }
        return trip.room.termsAndConditions.rules.first { rule in
            switch rule.category.code {
            case .cancellationPolicy, .cancellationFee, .cancellationPolicyCompact:
                return rule.deadline != nil
            default:
                return false
            }
        }?.deadline
    }

    // MARK: - Payment Properties

//    var hasTotalCost: Bool {
//        trip.pricing.grandTotal != nil
//    }

    var hasPaymentMethod: Bool {
        // Check if we have either credit card info or points payment
        (trip.paymentMethod.creditCard.lastFourDigits != nil) ||
        (trip.paymentMethod.totalPoints != nil && trip.paymentMethod.totalPoints! > 0)
    }

    var isPointsRedemption: Bool {
        trip.reservation.isRedemption
    }

    // MARK: - Status Properties

//    var isPastStay: Bool {
//        trip.category == .past
//    }
//
//    var isCancelled: Bool {
//        trip.orderStatus == .cancelled
//    }

    // MARK: - Additional Section Properties

    var hasPropertyMessages: Bool {
        !trip.property.messages.isEmpty
    }

    var rateFactRules: [TermsAndConditions.Rule] {
        trip.room.termsAndConditions.rules
    }

    var hasCancellationPolicy: Bool {
        trip.room.termsAndConditions.rules.contains { policy in
            let code = policy.category.code
            return code == .cancellationPolicy ||
                   code == .cancellationFee ||
                   code == .cancellationPolicyCompact
        }
    }

    var hasDepositPolicy: Bool {
        trip.room.termsAndConditions.rules.contains { policy in
            policy.category.code == .advanceDeposit
        }
    }

    var hasAdditionalCharges: Bool {
        // Check if we have transportation charges to display
        let hacCodes = transportationCodesToDisplay.map { $0.rawValue }
        return trip.property.transportation.contains { item in
            guard let attribute = item.attribute else { return false }
            return hacCodes.contains(attribute)
        }
    }

    var additionalInfoItems: [AdditionalInfoItem] {
        let items: [AdditionalInfoItem?] = [
            hasPropertyMessages ? .propertyMessages : nil,
            hasCancellationPolicy ? .cancellationPolicy : nil,
            hasDepositPolicy ? .depositPolicy : nil,
            hasAdditionalCharges ? .additionalCharges : nil
        ]
        return items.compactMap { $0 }
    }

    // MARK: - Additional Section Data

    var propertyMessages: [Property.Message] {
        trip.property.messages
    }

    var cancellationPolicy: String? {
        let cancellationPolicies = trip.room.termsAndConditions.rules.filter { policy in
            let code = policy.category.code
            return code == .cancellationPolicy ||
                   code == .cancellationFee ||
                   code == .cancellationPolicyCompact
        }

        let descriptions = cancellationPolicies.flatMap { $0.descriptions }
        return descriptions.isEmpty ? nil : descriptions.joined(separator: "\n\n")
    }

    var depositPolicy: String? {
        let depositPolicies = trip.room.termsAndConditions.rules.filter { policy in
            policy.category.code == .advanceDeposit
        }

        let descriptions = depositPolicies.flatMap { $0.descriptions }
        return descriptions.isEmpty ? nil : descriptions.joined(separator: "\n\n")
    }

//    var additionalCharges: [String] {
//        var charges: [String] = []
//
//        // Add fees
//        charges += trip.pricing.fees.compactMap { fee in
//            if let description = fee.costType.description {
//                return "\(description): \(fee.amount.formatted)"
//            }
//            return nil
//        }
//
//        // Add taxes
//        charges += trip.pricing.taxes.compactMap { tax in
//            if let description = tax.costType.description {
//                return "\(description): \(tax.amount.formatted)"
//            }
//            return nil
//        }
//
//        return charges
//    }

//    var formattedAdditionalCharges: String? {
//        let charges = additionalCharges
//        return charges.isEmpty ? nil : charges.joined(separator: "\n")
//    }

    // MARK: - View state

    var sections: [Section] {
        [
            .room,
            isPlatformManaged ? nil : .payment,
            .modify,
            .additional
        ].compactMap { $0 }
    }

    var roomLinkListItems: [RoomLinkListItem] {
        let items: [RoomLinkListItem?] = [
            trip.showAwardUpgradeEntry ? .awards : nil,
            // trip.canRequestUpsells ? .upsells : nil, // CNAPP-3301 hide upsell entrance
            isModifiable ? .customize : nil
        ]
        return items.compactMap { $0 }
    }

    var paymentSectionItems: [PaymentSectionItem] {
        let items: [PaymentSectionItem?] = [
            .totalCost,  // Always show total cost
//            trip.property.hasCreditCardPromo ? .creditCardPromo : nil,
            .linkList,   // Payment method links
            trip.reservation.isOnlineTravelAgent ? .otaDisclaimer : nil
        ]
        return items.compactMap { $0 }
    }

    var paymentLinkListItems: [PaymentLinkListItem] {
        // Both always visible
        [.summary, .paymentMethod]
    }

    var additionalSectionItems: [AdditionalSectionItem] {
        let items: [AdditionalSectionItem?] = [
            !rateFactRules.isEmpty ? .additionalRateDetails : nil,
            hasPropertyMessages ? .hotelMessages : nil,
            (!trip.addOns.isEmpty || trip.property.isSmokeFree) ? .preferencesAndAccessibility : nil,
            hasAdditionalCharges ? .additionalCharges : nil
        ]
        return items.compactMap { $0 }
    }
}
