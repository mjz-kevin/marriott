//
//  TripBuilder.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/15/25.
//

import Foundation
import Common
import CommonUI
import CommonData

/// A simple builder for creating Trip objects with various configurations
/// Useful for testing and preview purposes
struct TripBuilder {
    private var trip: Trip

    private static func generateConfirmationNumber() -> String {
        let randomDigits = String(format: "%07d", Int.random(in: 0...9999999))
        return "8\(randomDigits)"
    }

    init(
        id: String = UUID().uuidString,
        itemId: String = UUID().uuidString,
        confirmationNumber: String = Self.generateConfirmationNumber(),
        daysFromToday: Int = 0,
        lengthOfStay: Int = 3
    ) {
        let today = LocalDate.today()
        let arrivalDate = today.adding(days: daysFromToday)
        let departureDate = arrivalDate.adding(days: lengthOfStay)

        self.trip = Trip(
            id: id,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            cancellationNumber: nil,
            arrivalDate: arrivalDate,
            departureDate: departureDate
        )

        trip.orderStatus = .active

        trip.property = Self.defaultProperty
        trip.room = Self.defaultRoom
        trip.guestInfo = Self.defaultGuestInfo
        trip.reservation = Self.defaultReservation
        trip.paymentMethod = Self.defaultPaymentMethod
        trip.pricing = Self.defaultPricing
        trip.services = Self.defaultGuestServices
        trip.awards = Self.defaultAwards
        trip.addOns = Self.defaultAddOns
        trip.stay = Self.defaultStay(for: trip.phase)
        trip.room.termsAndConditions = Self.defaultTermsAndConditions(arrivalDate: trip.arrivalDate)
    }

    // MARK: - Property Configuration

//    func withProperty(name: String, brand: Property.Brand) -> TripBuilder {
//        trip.property.name = name
//        trip.property.brand = brand
//        return self
//    }
//
//    func withPhoneNumber(_ phoneNumber: String) -> TripBuilder {
//        trip.property.phoneNumber = phoneNumber
//        return self
//    }

    // MARK: - Date Configuration

    func withDates(arrival: LocalDate, departure: LocalDate) -> TripBuilder {
        trip.reservation.arrivalDate = arrival
        trip.reservation.departureDate = departure
        return self
    }

    func withFutureDates(daysFromNow: Int = 30) -> TripBuilder {
        let today = LocalDate.today()
        return withDates(
            arrival: today.adding(days: daysFromNow),
            departure: today.adding(days: daysFromNow + 3)
        )
    }

    func withPastDates(daysAgo: Int = 30) -> TripBuilder {
        let today = LocalDate.today()
        return withDates(
            arrival: today.adding(days: -daysAgo),
            departure: today.adding(days: -daysAgo + 3)
        )
    }

    func withCurrentStayDates() -> TripBuilder {
        let today = LocalDate.today()
        return withDates(
            arrival: today.adding(days: -1),
            departure: today.adding(days: 2)
        )
    }

    // MARK: - Room Configuration

    func withRoom(name: String, description: String? = nil, number: String? = nil) -> TripBuilder {
        trip.room.name = name
        trip.room.description = description

        if let number = number {
            trip.stay.rooms = [.init(number: number, friendlyRoomName: nil, directions: nil, isPrimary: true)]
        }

        return self
    }

    func withRoomNumber(_ number: String) -> TripBuilder {
        trip.stay.rooms = [.init(number: number, friendlyRoomName: nil, directions: nil, isPrimary: true)]
        return self
    }

    // MARK: - Stay Status Configuration

    func withCheckInStatus(_ status: CheckInStatus) -> TripBuilder {
        trip.stay.checkInStatus = status
        return self
    }

    func withCheckOutStatus(_ status: CheckOutStatus) -> TripBuilder {
        trip.stay.checkOutStatus = status
        return self
    }

    // MARK: - Upsells Configuration

//    func withUpsellOptions(_ options: [UpsellOption]) -> TripBuilder {
//        trip.upsells.options = options
//        return self
//    }

    // MARK: - Awards Configuration

    func withAwardsEligibility(_ isEligible: Bool, tokensRequired: Int? = nil) -> TripBuilder {
        trip.awards.isEligible = isEligible
        trip.awards.tokensRequired = tokensRequired
        return self
    }

//    func withAwardOptions(_ options: [AwardOption]) -> TripBuilder {
//        trip.awards.options = options
//        return self
//    }

    func withAwardRequest(_ request: AwardRequest) -> TripBuilder {
        trip.awards.request = request
        return self
    }

    // MARK: - Phase Presets

    func forPhase(_ phase: TripPhase) -> TripBuilder {
        let today = LocalDate.today()

        switch phase {
        case .future:
            trip.reservation.arrivalDate = today.adding(days: 60)
            trip.reservation.departureDate = today.adding(days: 63)
            trip.stay = Self.defaultStay(for: .future)
            return self

        case .preArrival:
            trip.reservation.arrivalDate = today.adding(days: 3)
            trip.reservation.departureDate = today.adding(days: 6)
            trip.stay = Self.defaultStay(for: .preArrival)
//            trip.upsells.options = Self.defaultUpsellOptions
            trip.awards.isEligible = true
            trip.awards.tokensRequired = 3
//            trip.awards.options = Self.defaultAwardOptions
            return self

        case .checkInEligible:
            trip.reservation.arrivalDate = today.adding(days: 1)
            trip.reservation.departureDate = today.adding(days: 4)
            trip.stay = Self.defaultStay(for: .checkInEligible)
//            trip.upsells.options = Self.defaultUpsellOptions
            trip.awards.isEligible = true
            trip.awards.tokensRequired = 2
//            trip.awards.options = Self.defaultAwardOptions
            return self

        case .checkInModifiable:
            trip.reservation.arrivalDate = today.adding(days: 1)
            trip.reservation.departureDate = today.adding(days: 4)
            trip.stay = Self.defaultStay(for: .checkInModifiable)
//            trip.upsells.options = Self.defaultUpsellOptions
            trip.awards.isEligible = true
            trip.awards.tokensRequired = 2
//            trip.awards.options = Self.defaultAwardOptions
            return self

        case .dayOfArrival:
            trip.reservation.arrivalDate = today
            trip.reservation.departureDate = today.adding(days: 3)
            trip.stay = Self.defaultStay(for: .dayOfArrival)
//            trip.upsells.options = Self.defaultUpsellOptions
            return self

        case .inStay:
            trip.reservation.arrivalDate = today.adding(days: -1)
            trip.reservation.departureDate = today.adding(days: 2)
            trip.stay = Self.defaultStay(for: .inStay)
            return self

        case .checkOutEligible:
            trip.reservation.arrivalDate = today.adding(days: -2)
            trip.reservation.departureDate = today
            trip.stay = Self.defaultStay(for: .checkOutEligible)
            return self

        case .checkedOut:
            trip.reservation.arrivalDate = today.adding(days: -2)
            trip.reservation.departureDate = today
            trip.stay = Self.defaultStay(for: .checkedOut)
            return self

        case .past:
            trip.reservation.arrivalDate = today.adding(days: -60)
            trip.reservation.departureDate = today.adding(days: -57)
            trip.orderStatus = .fulfilled
            trip.stay = Self.defaultStay(for: .past)
            return self

        case .cancelled:
            let cancellationNumber = "1" + String(format: "%07d", Int.random(in: 0...9999999))
            trip.reservation.arrivalDate = today.adding(days: 30)
            trip.reservation.departureDate = today.adding(days: 33)
            trip.orderStatus = .cancelled
            trip.reservation.cancellationNumber = cancellationNumber
            trip.stay = Self.defaultStay(for: .cancelled)
            return self

        case .unknown:
            trip.reservation.arrivalDate = today.adding(days: 10)
            trip.reservation.departureDate = today.adding(days: 13)
            trip.orderStatus = .active
            trip.stay = Self.defaultStay(for: .unknown)
            return self
        }
    }

    // MARK: - Confirmation Number

    func withConfirmationNumber(_ number: String) -> TripBuilder {
        trip.reservation.confirmationNumber = number
        return self
    }

    // MARK: - Order Status

    func withOrderStatus(_ status: OrderStatus) -> TripBuilder {
        trip.orderStatus = status
        return self
    }

    func withCancellationNumber(_ number: String) -> TripBuilder {
        trip.reservation.cancellationNumber = number
        return self
    }

    // MARK: - Additional Configuration

//    func withAddress(line1: String, city: String = "Test City", state: String = "TS", zip: String = "12345", country: String = "US") -> TripBuilder {
//        trip.property.address.line1 = line1
//        trip.property.address.city = city
//        trip.property.address.stateProvince = Lookup(code: state, description: state)
//        trip.property.address.postalCode = zip
//        trip.property.address.country = Lookup(code: country, description: country)
//        return self
//    }

    func withMobileKeyEligibility(_ eligible: Bool) -> TripBuilder {
        trip.stay.mobileKeyService.isEligible = eligible
        return self
    }

    func withServices(_ serviceOptions: [GuestServiceOption]) -> TripBuilder {
        trip.services.options = serviceOptions
        return self
    }

    func withServiceCodes(_ codes: [GuestServiceCode]) -> TripBuilder {
        let options = codes.map { code in
            GuestServiceOption(
                service: Lookup(code: code, description: code.rawValue),
                category: Lookup(code: .roomService, description: "Room Service"),
                isDueDateAllowed: false,
                isRequestNoteRequired: false,
                minCount: 0,
                maxCount: 10
            )
        }
        trip.services.options = options
        return self
    }

    // Convenience method to add services with just string names
    func withSimpleServices() -> TripBuilder {
        return withServiceCodes([.roomService, .extraHousekeeping])
    }

    func withReservationModifiable(_ modifiable: Bool) -> TripBuilder {
        trip.reservation.isModifiable = modifiable
        return self
    }

    func withMultipleRoomNumbers(_ numbers: [String]) -> TripBuilder {
        trip.stay.rooms = numbers.enumerated().map { .init(number: $1, friendlyRoomName: nil, directions: nil, isPrimary: $0 == 0) }
        return self
    }

    // MARK: - Guest Management

    func addAdultGuest(givenName: String, surname: String) -> TripBuilder {
        let additionalGuest = AdditionalGuest(givenName: givenName, surname: surname)
        trip.guestInfo.additionalGuests.append(additionalGuest)
        trip.guestInfo.numberOfAdults = (trip.guestInfo.numberOfAdults ?? 1) + 1
        trip.guestInfo.numberInParty = (trip.guestInfo.numberInParty ?? 1) + 1
        return self
    }

    func addChildGuest(age: Int) -> TripBuilder {
        trip.guestInfo.childAges.append(age)
        trip.guestInfo.numberOfChildren = (trip.guestInfo.numberOfChildren ?? 0) + 1
        trip.guestInfo.numberInParty = (trip.guestInfo.numberInParty ?? 1) + 1
        return self
    }

    // MARK: - Build

    func build() -> Trip {
        return trip
    }
}

extension TripBuilder {
    static var future: Trip {
        TripBuilder().forPhase(.future).build()
    }

    static var preArrival: Trip {
        TripBuilder().forPhase(.preArrival).build()
    }

    static var checkInEligible: Trip {
        TripBuilder().forPhase(.checkInEligible).build()
    }

    static var checkInModifiable: Trip {
        TripBuilder().forPhase(.checkInModifiable).build()
    }

    static var dayOfArrival: Trip {
        TripBuilder().forPhase(.dayOfArrival).build()
    }

    static var fnaRedemption: Trip {
        let startDate = try! LocalDate(year: 2026, month: 8, day: 1)
        let departureDate = startDate.adding(days: 3)
        var trip = TripBuilder()
            .withDates(arrival: startDate, departure: departureDate)
            .build()
        trip.reservation.isRedemption = true
        trip.room.rate.name = "Redemption"
        trip.room.rate.details = RatesBuilder.fnaPointsRateDetails(startDate: startDate)
        trip.pricing = Pricing(
            grandTotal: nil,
            subTotal: nil,
            totalTaxes: nil,
            roomPricings: [
                RoomPricing(
                    grandTotal: nil,
                    subTotal: nil,
                    totalTaxes: nil,
                    points: 23_500
                )
            ]
        )
        return trip
    }

    static var inStay: Trip {
        TripBuilder().forPhase(.inStay).build()
    }

    static var checkOutEligible: Trip {
        TripBuilder().forPhase(.checkOutEligible).build()
    }

    static var checkedOut: Trip {
        TripBuilder().forPhase(.checkedOut).build()
    }
    
    static var past: Trip {
        TripBuilder().forPhase(.past).build()
    }
    
    static var cancelled: Trip {
        TripBuilder().forPhase(.cancelled).build()
    }

    static var unknown: Trip {
        TripBuilder().forPhase(.unknown).build()
    }
}



extension TripBuilder {
    
    static var defaultRoom: Room {
        Room(
            id: "U0VBV0Z8RDAwMDAwMDAwMnxHRU5SfDIwMjUtMDktMTl8MjAyNS0wOS0yMXxkNDUzZjYwOC00ZjQwLTQyOWItYmRkOS0xYmI4ZTkzOTg4ZWE",
            productId: "U0VBV0Z8RDAwMDAwMDAwMnxHRU5SfDIwMjUtMDktMTl8MjAyNS0wOS0yMXxkNDUzZjYwOC00ZjQwLTQyOWItYmRkOS0xYmI4ZTkzOTg4ZWE",
            type: "dbdb",
            name: "Deluxe",
            description: "Guest room, 2 Double",
            longDescription: "Deluxe, Guest room, 2 Double",
            images: [],
//            images: [
//                MarriottImageSource(
//                    classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Classic-Hor",
//                    classicVertical: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Classic-Ver",
//                    panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Pano-Hor",
//                    panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Pano-Ver",
//                    square: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Square",
//                    wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Wide-Hor",
//                    wideVertical: "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Wide-Ver"
//                ),
//                MarriottImageSource(
//                    classicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Classic-Hor",
//                    classicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Classic-Ver",
//                    featureHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Feature-Hor",
//                    panoramicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Pano-Hor",
//                    panoramicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Pano-Ver",
//                    square: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Square",
//                    wideHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Wide-Hor",
//                    wideVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Wide-Ver"
//                ),
//                MarriottImageSource(
//                    classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                    classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                    featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                    featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                    panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                    panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                    square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                    wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                    wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                ),
//                MarriottImageSource(
//                    classicVertical: "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-clsc.jpg",
//                    featureVertical: "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-feat.jpg",
//                    panoramicVertical: "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-pano.jpg",
//                    square: "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-sq.jpg",
//                    wideVertical: "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-wide.jpg"
//                ),
//                MarriottImageSource(
//                    classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                    classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                    featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                    featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                    panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                    panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                    square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                    wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                    wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                )
//            ],
            rate: defaultRoomRate
        )
    }
    
    static var defaultRoomRate: Room.Rate {
        var rate = Room.Rate()
        rate.name = "Member Flexible Rate"
        rate.description = nil
        rate.details = defaultRoomRateDetails
        rate.averageNightlyRate = MonetaryAmount(
            minorUnits: 42000,
            decimalPlaces: 2,
            currencyCode: "USD"
        )
        return rate
    }

    static var defaultRoomRateDetails: [Room.RateDetail] {
        [
            Room.RateDetail(
                rateId: "XDRZ",
                planType: Lookup<String>(code: "24.RPT", description: "Regular Rates"),
                amount: .cash(
                    Room.CashRate(
                        amount: MonetaryAmount(
                            minorUnits: 42000,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        )
                    )
                ),
                date: try! LocalDate(year: 2025, month: 9, day: 21),
                isFreeNight: false,
                isRedemption: false,
                isFna: false,
                fnaTopOffPoints: 0
            ),
            Room.RateDetail(
                rateId: "XDRZ",
                planType: Lookup<String>(code: "24.RPT", description: "Regular Rates"),
                amount: .cash(
                    Room.CashRate(
                        amount: MonetaryAmount(
                            minorUnits: 42000,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        )
                    )
                ),
                date: try! LocalDate(year: 2025, month: 9, day: 22),
                isFreeNight: false,
                isRedemption: false,
                isFna: false,
                fnaTopOffPoints: 0
            ),
            Room.RateDetail(
                rateId: "XDRZ",
                planType: Lookup<String>(code: "24.RPT", description: "Regular Rates"),
                amount: .cash(
                    Room.CashRate(
                        amount: MonetaryAmount(
                            minorUnits: 42000,
                            decimalPlaces: 2,
                            currencyCode: "USD"
                        )
                    )
                ),
                date: try! LocalDate(year: 2025, month: 9, day: 23),
                isFreeNight: false,
                isRedemption: false,
                isFna: false,
                fnaTopOffPoints: 0
            )
        ]
    }

    static var defaultProperty: Property {
        var property = Property()
        property.id = "NYCMQ"
        var propertyData = PropertyData(id: "NYCMQ", name: "New York Marriott Marquis", contact: nil, brandCode: "MC", brandName: "Marriott Hotels and Resorts", gmtOffset: "America/New_York", currency: "USD", openingDate: "1985-09-03", newProperty: false, latitude: 40.758854999999997, longitude: -73.985868999999994, maxNumberInRooms: 4, mobileKeyEnabled: true, bookable: true, hasSpa: true, hasGolf: false, hasFitness: true, matchingSearchFacets: [], descriptions: [], acceptedPaymentMethods: nil)
        property.data = propertyData
        return property
    }

//    static var defaultProperty: Property {
//        .init(
//            id: "NYCMQ",
//            name: "New York Marriott Marquis",
//            brand: Property.Brand(
//                id: "MC",
//                code: nil,
//                name: "Marriott Hotels & Resorts"
//            ),
//            timeZone: try? TimeZone(gmtOffset: "-05:00"),
//            currency: "USD",
//            checkInTime: try? LocalTime(hour: 16, minute: 0),
//            checkOutTime: try? LocalTime(hour: 11, minute: 0),
//            primaryImage: MarriottImageSource(
//                defaultUrl: "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166.jpg",
//                classicHorizontal: "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Hor",
//                classicVertical: "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Ver",
//                featureHorizontal: "/is/image/marriotts7prod/nycmq-exterior-0166:Feature-Hor",
//                featureVertical: "/is/image/marriotts7prod/nycmq-exterior-0166:Feature-Ver",
//                panoramicHorizontal: "/is/image/marriotts7prod/nycmq-exterior-0166:Pano-Hor",
//                panoramicVertical: "/is/image/marriotts7prod/nycmq-exterior-0166:Pano-Ver",
//                square: "/is/image/marriotts7prod/nycmq-exterior-0166:Square",
//                wideHorizontal: "/is/image/marriotts7prod/nycmq-exterior-0166:Wide-Hor",
//                wideVertical: "/is/image/marriotts7prod/nycmq-exterior-0166:Wide-Ver"
//            ),
//            address: Address(
//                line1: "1535 Broadway",
//                line2: nil,
//                country: Lookup(code: "US", description: "USA"),
//                city: "New York",
//                stateProvince: Lookup(code: "NY", description: "New York"),
//                postalCode: "10036",
//                type: nil
//            ),
//            phoneNumber: "+12123981900",
//            hasSpa: true,
//            hasGolf: true,
//            hasFitness: true,
//            hasAttractions: true,
//            messages: [
//                Property.Message(
//                    title: nil,
//                    text: "Daily destination fee incl. activities etc. Fee will be added to redemption stays, cannot pay with points.",
//                    url: nil,
//                    urlTitle: nil,
//                    categoryTypes: [Lookup(code: "alerts", description: "Property Alerts")],
//                    effectiveDate: try? LocalDate(year: 2024, month: 2, day: 1),
//                    expirationDate: nil,
//                    image: nil,
//                    suggestedSortOrder: nil
//                ),
//                Property.Message(
//                    title: nil,
//                    text: "Upon early departure, an Early Departure Charge of one night room and applicable tax may apply.",
//                    url: nil,
//                    urlTitle: nil,
//                    categoryTypes: [Lookup(code: "alerts", description: "Property Alerts")],
//                    effectiveDate: try? LocalDate(year: 2022, month: 5, day: 9),
//                    expirationDate: nil,
//                    image: nil,
//                    suggestedSortOrder: nil
//                )
//            ],
//            restaurants: [
//                Property.Restaurant(
//                    id: "nycmq.5992851",
//                    name: "Marketplace",
//                    description: nil,
//                    primaryImage: MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-marketplace-0109-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-marketplace-0109-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-marketplace-0109-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/SEAWF/seawf-marketplace-0109-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-marketplace-0109-hor-wide.jpg"
//                    ),
//                    distance: nil,
//                    onProperty: true
//                ),
//                Property.Restaurant(
//                    id: "nycmq.124364",
//                    name: "Hook & Plow",
//                    description: "Fresh seafood and premium steaks in a sophisticated waterfront setting",
//                    primaryImage: MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-exterior-0060-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-exterior-0060-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-exterior-0060-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/SEAWF/seawf-exterior-0060-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/SEAWF/seawf-exterior-0060-hor-wide.jpg"
//                    ),
//                    distance: nil,
//                    onProperty: true
//                ),
//                Property.Restaurant(id: "nycmq.82377", name: "Anthony's Fish Bar at Pier 66", description: nil, primaryImage: nil, distance: nil, onProperty: true),
//                Property.Restaurant(id: "nycmq.66537", name: "AQUA by El Gaucho", description: nil, primaryImage: nil, distance: nil, onProperty: true)
//            ],
//            spa: Property.SpaInfo(name: "Olympus Spa", image: nil),
//            golf: Property.GolfInfo(name: "The Golf Club at New Castle", image: nil),
//            fitness: Property.FitnessInfo(name: "Fitness Center"),
//            transportation: [
//                Property.Transportation(
//                    attribute: "HAC.97",
//                    name: "Valet parking, fee: 75.00 USD daily",
//                    description: nil
//                ),
//                Property.Transportation(
//                    attribute: "HAC.64",
//                    name: "On-site parking, fee: 69.00 USD daily",
//                    description: nil
//                ),
//                Property.Transportation(
//                    attribute: "HAC.63",
//                    name: "Off-site parking, fee: 44.00 USD daily",
//                    description: nil
//                ),
//                Property.Transportation(
//                    attribute: "HAC.68",
//                    name: nil,
//                    description: "On-site valet parking is available with in/out privileges for $69 per night."
//                ),
//                Property.Transportation(
//                    attribute: "HAC.15",
//                    name: "Enterprise Rent-A-Car, 1-617-262-8222",
//                    description: nil
//                ),
//                Property.Transportation(
//                    attribute: "HAC.15",
//                    name: "Avis, 1-617-534-1494",
//                    description: nil
//                ),
//                Property.Transportation(
//                    attribute: "HAC.15",
//                    name: "Hertz, 1-617-338-1500",
//                    description: nil
//                )
//            ],
//            petPolicy: Property.PetPolicy(
//                isAllowed: true,
//                description: "Dogs only.",
//                numberAllowed: 1,
//                nonRefundableFee: 100,
//                nonRefundableFeeType: "Per Stay",
//                refundableFee: nil,
//                refundableFeeType: nil,
//                additionalPetFee: nil,
//                additionalPetFeeType: nil,
//                weightRestricted: true,
//                maxWeight: 50
//            )
//        )
//    }
    
    static func defaultStay(for phase: TripPhase) -> Stay {
        var stay = Stay()

        // Room assignment - same room for in-stay through past phases
        let room = Stay.AssignedRoom(number: "2048", friendlyRoomName: nil, directions: nil, isPrimary: true)

        // Base configuration - same for all phases
        stay.checkIn = .init(
            estimatedArrivalTime: try? LocalTime(hour: 16, minute: 0)
        )
        stay.checkOut = .init(
            estimatedDepartureTime: try? LocalTime(hour: 11, minute: 0),
            lateCheckOutRequestStatus: .none
        )

        // Parking options - available for all phases
        stay.parking = .init(
            options: [
                Stay.ParkingInfo.Option(
                    code: "21",
                    description: "Self Parking",
                    isSelected: false,
                    location: "3rd Floor",
                    price: "5.00"
                ),
                Stay.ParkingInfo.Option(
                    code: "37",
                    description: "Valet Parking",
                    isSelected: false,
                    location: "Valet Parking",
                    price: "10.00"
                )
            ]
        )

        // Currency options
        stay.currency = Stay.CurrencyInfo(
            alternate: Lookup(code: "EUR", description: "EURO Currency"),
            selected: Lookup(code: "LOC", description: "Local Currency")
        )

        // Service flags - base configuration
        stay.isMobileDiningEnabled = true
        stay.housekeeping = Stay.HousekeepingInfo()

        // Phase-specific configuration
        switch phase {
        case .future, .preArrival:
            stay.checkInStatus = .none
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: false,
                keyStatus: .none,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = []

        case .checkInEligible:
            stay.checkInStatus = .eligible
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: true,
                keyStatus: .eligible,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = []

        case .checkInModifiable:
            stay.checkInStatus = .checkedInMobile
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: true,
                keyStatus: .eligible,
                issuedKey: nil
            )
            stay.isDeviceRegistered = true
            stay.rooms = []

        case .dayOfArrival:
            stay.checkInStatus = .checkedInMobile
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: true,
                keyStatus: .eligible,
                issuedKey: nil
            )
            stay.isDeviceRegistered = true
            stay.rooms = []

        case .inStay:
            stay.checkInStatus = .checkedInMobile
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: true,
                keyStatus: .eligible,
                issuedKey: nil
            )
            stay.isDeviceRegistered = true
            stay.rooms = [room]
            stay.isMobileDiningEnabled = true

        case .checkOutEligible:
            stay.checkInStatus = .checkedInMobile
            stay.checkOutStatus = .eligible
            stay.mobileKeyService = MobileKeyService(
                isEligible: true,
                keyStatus: .eligible,
                issuedKey: nil
            )
            stay.isDeviceRegistered = true
            stay.rooms = [room]

        case .checkedOut:
            stay.checkInStatus = .checkedInMobile
            stay.checkOutStatus = .checkedOut
            stay.mobileKeyService = MobileKeyService(
                isEligible: false,
                keyStatus: .revoked,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = [room]

        case .past:
            stay.checkInStatus = .checkedInHouse  // Was checked in at the desk
            stay.checkOutStatus = .checkedOut
            stay.mobileKeyService = MobileKeyService(
                isEligible: false,
                keyStatus: .none,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = [room]

        case .cancelled:
            stay.checkInStatus = .none
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: false,
                keyStatus: .none,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = []

        case .unknown:
            stay.checkInStatus = .checkedInHouse
            stay.checkOutStatus = .none
            stay.mobileKeyService = MobileKeyService(
                isEligible: false,
                keyStatus: .none,
                issuedKey: nil
            )
            stay.isDeviceRegistered = false
            stay.rooms = []
        }

        return stay
    }

    static var defaultGuestInfo: GuestInfo {
        .init(
            rewardsNumber: "523301614",
            primaryGuest: PrimaryGuest(
                givenName: "LILIANNA",
                surname: "YU",
                address: Address(
                    line1: "12 13TH STREET",
                    line2: nil,
                    country: Lookup(code: "US", description: "USA"),
                    city: "NEW YORK",
                    stateProvince: Lookup(code: "NY", description: "NEW YORK"),
                    postalCode: "12360",
                    type: Lookup(code: .home, description: "HOME")
                ),
                email: "LILIANNA_Y@YOPMAIL.COM",
                phoneNumber: "0001-4535347686",
                rewardsNumber: "523301614"
            ),
            additionalGuests: [],
            numberInParty: 1,
            numberOfAdults: 1,
            numberOfChildren: 0,
            childAges: []
        )
    }

    static var defaultReservation: Reservation {
        .init(
            confirmationNumber: "12345678",
            cancellationNumber: nil,
            arrivalDate: .today(),
            departureDate: .today().adding(days: 3),
            lengthOfStay: 3,
            creationDate: .now,
//            party: Reservation.PartyInfo(size: 1, childAges: []),
            revisionNumber: 0,
            isCancellable: true,
            isModifiable: true,
            isRedemption: false,
            isCertificateAttached: false,
            isInHouse: false,
            isOnlineTravelAgent: false,
            isVistanaOwnerWeek: false,
            isPlatinumOverride: false,
//            creatorID: nil,
//            creatorChannelId: nil,
            creator: .marriott,
            rateSource: .dsp,
            bookingLanguage: "en-US",
//            rewardsNumber: "523301614",
            reservationType: .individual
//            termsAndConditions: Reservation.TermsAndConditions()
        )
    }

    static var defaultPaymentMethod: PaymentMethod {
        .init(
            paymentType: Lookup(code: "5.PMT", description: "Credit Card Guarantee"),
            asPayment: false,
            description: nil,
            creditCard: CreditCard(
                cardholderName: "LILIANNA YU",
                description: nil,
                lastFourDigits: "4111",
                expirationDate: CreditCard.ExpirationDate(
                    month: 12,
                    year: 2030
                ),
                type: Lookup(code: "M", description: "Mastercard")
            ),
            totalPoints: nil
        )
    }

    static var defaultPricing: Pricing {
        let roomPricing = RoomPricing(
            grandTotal: MonetaryAmount(
                minorUnits: 158399,
                decimalPlaces: 2,
                currencyCode: "USD"
            ),
            subTotal: MonetaryAmount(
                minorUnits: 126000,
                decimalPlaces: 2,
                currencyCode: "USD"
            ),
            totalTaxes: MonetaryAmount(
                minorUnits: 21101,
                decimalPlaces: 2,
                currencyCode: "USD"
            ),
            points: nil,
            fees: [
                Fee(
                    costType: Lookup(code: "55.FTT", description: "Destination Fee"),
                    amount: MonetaryAmount(
                        minorUnits: 8400,
                        decimalPlaces: 2,
                        currencyCode: "USD"
                    )
                ),
                Fee(
                    costType: Lookup(code: "59.FTT", description: "Convention / Tourism Fee"),
                    amount: MonetaryAmount(
                        minorUnits: 2898,
                        decimalPlaces: 2,
                        currencyCode: "USD"
                    )
                )
            ],
            taxes: [
                Tax(
                    costType: Lookup(code: "3.FTT", description: "City Tax"),
                    amount: MonetaryAmount(
                        minorUnits: 2957,
                        decimalPlaces: 2,
                        currencyCode: "USD"
                    )
                ),
                Tax(
                    costType: Lookup(code: "18.FTT", description: "Convention tourism Tax"),
                    amount: MonetaryAmount(
                        minorUnits: 9408,
                        decimalPlaces: 2,
                        currencyCode: "USD"
                    )
                ),
                Tax(
                    costType: Lookup(code: "15.FTT", description: "State Province Tax"),
                    amount: MonetaryAmount(
                        minorUnits: 8736,
                        decimalPlaces: 2,
                        currencyCode: "USD"
                    )
                )
            ]
        )

        return Pricing(
            grandTotal: roomPricing.grandTotal,
            subTotal: roomPricing.subTotal,
            totalTaxes: roomPricing.totalTaxes,
            roomPricings: [roomPricing]
        )
    }

    static var defaultGuestServices: GuestServices {
        .init(
            isEnabled: true,
            options: [
                // Towels category
                GuestServiceOption(
                    service: Lookup(code: .handTowel, description: "Hand Towel"),
                    category: Lookup(code: .towels, description: "Towels"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .washCloth, description: "Wash Cloth"),
                    category: Lookup(code: .towels, description: "Towels"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .bathMat, description: "Bathmat"),
                    category: Lookup(code: .towels, description: "Towels"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 1
                ),
                // Bedding and Pillows category
                GuestServiceOption(
                    service: Lookup(code: .featherPillow, description: "Feather Pillow"),
                    category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .foamPillow, description: "Foam Pillow"),
                    category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .blanket, description: "Blanket"),
                    category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .sheetSet, description: "Sheet Set"),
                    category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                // Bath Amenities category
                GuestServiceOption(
                    service: Lookup(code: .soap, description: "Soap"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .shampoo, description: "Shampoo"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .conditioner, description: "Conditioner"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .dentalKit, description: "Dental Kit"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .shavingKit, description: "Shaving Kit"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .bodyWash, description: "Body Wash"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .showerCap, description: "Shower Cap"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .comb, description: "Comb"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .vanityKit, description: "Vanity Kit"),
                    category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                // Extra Housekeeping category
                GuestServiceOption(
                    service: Lookup(code: .extraHousekeeping, description: "Extra Housekeeping"),
                    category: Lookup(code: .extraHousekeeping, description: "Extra Housekeeping"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 1
                ),
                // Valet category
                GuestServiceOption(
                    service: Lookup(code: .valet, description: "Enter valet ticket number:"),
                    category: Lookup(code: .valet, description: "Valet"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: true,
                    minCount: 1,
                    maxCount: 1
                ),
                // Chat with Us category
                GuestServiceOption(
                    service: Lookup(code: .chat, description: "Anything Else"),
                    category: Lookup(code: .chat, description: "Chat with Us"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 1
                ),
                // Room Amenities category
                GuestServiceOption(
                    service: Lookup(code: .hangers, description: "Extra Hangers"),
                    category: Lookup(code: .roomAmenities, description: "Room Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                ),
                GuestServiceOption(
                    service: Lookup(code: .slippers, description: "Slippers"),
                    category: Lookup(code: .roomAmenities, description: "Room Amenities"),
                    isDueDateAllowed: false,
                    isRequestNoteRequired: false,
                    minCount: 1,
                    maxCount: 3
                )
            ],
            requests: [
                GuestServiceRequest(
                    id: "615754591",
                    service: Lookup(code: .chat, description: "Chat with Us"),
                    category: Lookup(code: .chat, description: "Chat with Us"),
                    status: Lookup(code: .closed, description: "Closed"),
                    quantity: 0,
                    issuedAt: try? "2025-01-25T03:18:18Z".asDate(),
                    dueDate: nil
                )
            ],
            isChatEnabled: true,
            cmsVendor: "Salesforce"
        )
    }


    static var defaultAddOns: [AddOn] {
        [
            AddOn(
                id: "E6",
                description: "Extra towels",
                category: Lookup(code: "amenity", description: "Amenity type"),
                requestCode: "E6",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "R1",
                description: "Rollaway bed",
                category: nil,
                requestCode: "R1",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "F2",
                description: "Foam pillows",
                category: Lookup(code: "pillow", description: "Pillow type"),
                requestCode: "F2",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "H1",
                description: "High floor",
                category: Lookup(code: "location", description: "Location type"),
                requestCode: "H1",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "B5",
                description: "Feather free room",
                category: Lookup(code: "amenity", description: "Amenity type"),
                requestCode: "B5",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "B4",
                description: "Hearing Accessible Room",
                category: Lookup(code: "accessibility", description: "Accessibility type"),
                requestCode: "B4",
                requestStatus: .guaranteed,
                startDate: try? LocalDate(year: 2025, month: 9, day: 28),
                endDate: try? LocalDate(year: 2025, month: 9, day: 29),
                ordinal: 1
            ),
            AddOn(
                id: "P8",
                description: "Bringing a pet",
                category: nil,
                requestCode: "P8",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 21),
                endDate: try? LocalDate(year: 2025, month: 9, day: 23),
                ordinal: 1
            ),
            AddOn(
                id: "C2",
                description: "Crib or pack and play",
                category: nil,
                requestCode: "C2",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 23),
                endDate: try? LocalDate(year: 2025, month: 9, day: 24),
                ordinal: 2
            ),
            AddOn(
                id: "A9",
                description: "Mobility Accessible Room with Roll-In Shower",
                category: Lookup(code: "accessibility", description: "Accessibility type"),
                requestCode: "A9",
                requestStatus: .guaranteed,
                startDate: try? LocalDate(year: 2025, month: 9, day: 23),
                endDate: try? LocalDate(year: 2025, month: 9, day: 24),
                ordinal: 2
            ),
            AddOn(
                id: "B4",
                description: "Hearing Accessible Room",
                category: Lookup(code: "accessibility", description: "Accessibility type"),
                requestCode: "B4",
                requestStatus: .guaranteed,
                startDate: try? LocalDate(year: 2025, month: 9, day: 23),
                endDate: try? LocalDate(year: 2025, month: 9, day: 24),
                ordinal: 2
            ),
            AddOn(
                id: "V9",
                description: "Extra feather pillows",
                category: Lookup(code: "pillow", description: "Pillow type"),
                requestCode: "V9",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 23),
                endDate: try? LocalDate(year: 2025, month: 9, day: 24),
                ordinal: 2
            ),
            AddOn(
                id: "N1",
                description: "Near elevator",
                category: Lookup(code: "location", description: "Location type"),
                requestCode: "N1",
                requestStatus: .onRequest,
                startDate: try? LocalDate(year: 2025, month: 9, day: 23),
                endDate: try? LocalDate(year: 2025, month: 9, day: 24),
                ordinal: 2
            )
        ]
    }

    static func defaultTermsAndConditions(arrivalDate: LocalDate) -> TermsAndConditions {
        return .init(
            mustAcceptTermsAndConditions: false,
            verificationRequired: false,
            cancellationFee: MonetaryAmount(
                minorUnits: 42000,
                decimalPlaces: 2,
                currencyCode: "USD"
            ), rules: [
                // Cancellation fee
                .init(
                    category: .init(code: .cancellationFee, description: "Cancellation fee"),
                    descriptions: [
                        "Please note that we will assess a fee of 822.82 USD if you must cancel after this deadline.  If you have made a prepayment, we will retain all or part of your prepayment. If not, we will charge your credit card."
                    ],
                    nonRefundable: false
                ),
                // Rate facts
                .init(
                    category: .init(code: .rateFact, description: "Rate facts"),
                    descriptions: [
                        "Rewards Member Only Stay for Breakfast (2 adults and 2 children",
                        "under 12)",
                        "* 2 percent off regular Stay for Breakfast rates on weekdays",
                        "* 5 percent off regular Stay for Breakfast rates on weekends",
                        "Rate includes Breakfast Buffet at the Marriott Marquis for 2",
                        "adults and 2 children under 12, staying in the same room.",
                        "Additional adults and children over 12 years at buffet are at",
                        "regular prices."
                    ],
                    nonRefundable: false
                ),
                // Guarantee policy
                .init(
                    category: .init(code: .guaranteePolicy, description: "Guarantee policy"),
                    descriptions: [
                        "We will need a credit card number to reserve your room."
                    ],
                    nonRefundable: false,
                    deadline: .now
                ),
                // Cancellation policy
                .init(
                    category: .init(code: .cancellationPolicy, description: "Cancellation policy"),
                    descriptions: {
                        return [
                            "You may cancel your reservation for no charge before 11:59 PM local hotel time on \(arrivalDate.adding(days: -3).asDate().formatted(.uxl.date)) (3 day[s] before arrival)."
                        ]
                    }(),
                    nonRefundable: false,
                    isModifiable: true,
                    deadline: arrivalDate.adding(days: -3).endDate()
                )
            ]
        )
    }

    static var defaultAwards: Awards {
        .init(
            isEligible: true,
            tokensRequired: 3,
//            options: [
//                AwardOption(
//                    id: "exec",
//                    name: "Executive Suite",
//                    description: "M Club lounge access, 1 Bedroom Larger Suite, 1 King, Sofa bed",
//                    categoryCode: nil,
//                    roomTypeCode: "exec",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-clsc.jpg",
//                            featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-feat.jpg",
//                            panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-pano.jpg",
//                            square: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-sq.jpg",
//                            wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-wide.jpg"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-clsc.jpg",
//                            featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-feat.jpg",
//                            panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-pano.jpg",
//                            square: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-sq.jpg",
//                            wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-wide.jpg"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Pano-Ver",
//                            square: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Wide-Ver"
//                        )
//                    ]
//                ),
//                AwardOption(
//                    id: "kste",
//                    name: "King Suite",
//                    description: "1 Bedroom Suite, 1 King, Sofa bed, Floor to Ceiling view, High floor",
//                    categoryCode: nil,
//                    roomTypeCode: "kste",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-clsc.jpg",
//                            featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-feat.jpg",
//                            panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-pano.jpg",
//                            square: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-sq.jpg",
//                            wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-wide.jpg"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-clsc.jpg",
//                            featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-feat.jpg",
//                            panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-pano.jpg",
//                            square: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-sq.jpg",
//                            wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-wide.jpg"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6025:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Ver"
//                        )
//                    ]
//                ),
//                AwardOption(
//                    id: "dste",
//                    name: "Deluxe Suite",
//                    description: "M Club lounge access, 1 Bedroom Suite, 2 Double, Sofa bed, Floor to Ceiling view",
//                    categoryCode: nil,
//                    roomTypeCode: "dste",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-clsc.jpg",
//                            featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-feat.jpg",
//                            panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-pano.jpg",
//                            square: "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-sq.jpg",
//                            wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-wide.jpg"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6025:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Ver"
//                        )
//                    ]
//                ),
//                AwardOption(
//                    id: "dcty",
//                    name: "Floor to Ceiling View",
//                    description: "Guest room, 2 Double, Times Square view",
//                    categoryCode: nil,
//                    roomTypeCode: "dcty",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Pano-Ver",
//                            square: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6025:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Ver"
//                        )
//                    ]
//                ),
//                AwardOption(
//                    id: "city",
//                    name: "Floor to Ceiling View",
//                    description: "Guest room, 1 King, Times Square view",
//                    categoryCode: nil,
//                    roomTypeCode: "city",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Pano-Ver",
//                            square: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Pano-Ver",
//                            square: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        )
//                    ]
//                ),
//                AwardOption(
//                    id: "dlcn",
//                    name: "Premier",
//                    description: "Larger Guest room, 1 King, Sofa bed, Corner room",
//                    categoryCode: nil,
//                    roomTypeCode: "dlcn",
//                    images: [
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-bathroom-6025:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Pano-Ver",
//                            square: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Wide-Ver"
//                        ),
//                        MarriottImageSource(
//                            classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Classic-Hor",
//                            classicVertical: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Classic-Ver",
//                            featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Feature-Hor",
//                            featureVertical: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Feature-Ver",
//                            panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Pano-Hor",
//                            panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Pano-Ver",
//                            square: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Square",
//                            wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Wide-Hor",
//                            wideVertical: "/is/image/marriotts7prod/mc-nycmq-corner-king-20837:Wide-Ver"
//                        )
//                    ]
//                )
//            ],
            request: nil
        )
    }

    static var defaultAwardOptions: [AwardOption] {
        []
//        [
//            AwardOption(
//                id: "dcty",
//                name: "City View Room",
//                description: "Guest room with city views",
//                categoryCode: "SUITE_NIGHT_AWARD",
//                roomTypeCode: "dcty",
//                images: [
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Pano-Ver",
//                        square: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Wide-Ver"
//                    ),
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Pano-Ver",
//                        square: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Wide-Ver"
//                    )
//                ]
//            ),
//            AwardOption(
//                id: "city",
//                name: "Premium City View",
//                description: "Enhanced guest room with premium city views",
//                categoryCode: "SUITE_NIGHT_AWARD",
//                roomTypeCode: "city",
//                images: [
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Ver",
//                        square: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Ver"
//                    ),
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Ver",
//                        square: "/is/image/marriotts7prod/nycmq-bathroom-6000:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Ver"
//                    )
//                ]
//            ),
//            AwardOption(
//                id: "dlcn",
//                name: "Deluxe Room",
//                description: "Spacious deluxe guest room with premium amenities",
//                categoryCode: "SUITE_NIGHT_AWARD",
//                roomTypeCode: "dlcn",
//                images: [
//                    MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-wide.jpg"
//                    ),
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Pano-Ver",
//                        square: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Wide-Ver"
//                    )
//                ]
//            ),
//            AwardOption(
//                id: "exec",
//                name: "Executive Suite",
//                description: "M Club lounge access, 1 Bedroom Suite with premium amenities",
//                categoryCode: "SUITE_NIGHT_AWARD",
//                roomTypeCode: "exec",
//                images: [
//                    MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-wide.jpg"
//                    ),
//                    MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-wide.jpg"
//                    )
//                ]
//            ),
//            AwardOption(
//                id: "kste",
//                name: "King Suite",
//                description: "1 Bedroom Suite, 1 King, Sofa bed, Floor to Ceiling view",
//                categoryCode: "SUITE_NIGHT_AWARD",
//                roomTypeCode: "kste",
//                images: [
//                    MarriottImageSource(
//                        classicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-clsc.jpg",
//                        featureHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-feat.jpg",
//                        panoramicHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-pano.jpg",
//                        square: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-sq.jpg",
//                        wideHorizontal: "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-wide.jpg"
//                    ),
//                    MarriottImageSource(
//                        classicHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Classic-Hor",
//                        classicVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Classic-Ver",
//                        featureHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Feature-Hor",
//                        featureVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Feature-Ver",
//                        panoramicHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Pano-Hor",
//                        panoramicVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Pano-Ver",
//                        square: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Square",
//                        wideHorizontal: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Wide-Hor",
//                        wideVertical: "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Wide-Ver"
//                    )
//                ]
//            )
//        ]
    }

    static var defaultUpsellOptions: [UpsellOption] {
        [
            UpsellOption(
                productId: "NYCMQ-DLXK-001",
                roomTypeCode: "DLXK",
                type: "room_upgrade",
                name: "Deluxe King Room",
                description: "Guest room, 1 King, City view",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 33424, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "MIAMC-CLBK-004",
                roomTypeCode: "CLBK",
                type: "room_upgrade",
                name: "Club Level King",
                description: "Guest room, 1 King, Club lounge access",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 38477, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "SFOXR-JRST-003",
                roomTypeCode: "JRST",
                type: "room_upgrade",
                name: "Junior Suite",
                description: "Suite, 1 King, Panoramic city view",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 42423, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "LAXDT-EXST-002",
                roomTypeCode: "EXST",
                type: "room_upgrade",
                name: "Executive Suite",
                description: "Suite, 1 King, Ocean view, Lounge access",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 47483, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "BOSXR-1BST-005",
                roomTypeCode: "1BST",
                type: "room_upgrade",
                name: "One Bedroom Suite",
                description: "Suite, 1 Bedroom, 1 King, Harbor view",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 54999, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "NYCJW-PRST-006",
                roomTypeCode: "PRST",
                type: "room_upgrade",
                name: "Presidential Suite",
                description: "Suite, 2 Bedroom, City skyline view",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 75068, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "DENWI-SUPK-007",
                roomTypeCode: "SUPK",
                type: "room_upgrade",
                name: "Superior King Room",
                description: "Guest room, 1 King, Mountain view",
                images: [
                    MarriottImageSource(
                        classicHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        square: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg",
                        wideHorizontal: "/content/dam/marriott-renditions/NYCWH/nycwh-king-1199-sq.jpg"
                    )
                ],
                averageNightlyRate: MonetaryAmount(minorUnits: 2512, decimalPlaces: 2, currencyCode: "USD")
            ),
            UpsellOption(
                productId: "ATLRC-CORST-008",
                roomTypeCode: "CORST",
                type: "room_upgrade",
                name: "Corner Suite",
                description: "Suite, 1 King, Wrap-around city view",
                images: [],
                averageNightlyRate: MonetaryAmount(minorUnits: 19574, decimalPlaces: 2, currencyCode: "USD")
            )
        ]
    }

    static var defaultInProgressRequests: [GuestServiceRequest] {
        [
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .dentalKit, description: "Dental Kit"),
                category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                status: Lookup(code: .inProgress, description: "In Progress"),
                quantity: 2,
                issuedAt: Date().addingTimeInterval(-2 * 3600), // 2 hours ago
                dueDate: nil
            ),
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .handTowel, description: "Extra Towels"),
                category: Lookup(code: .towels, description: "Towels"),
                status: Lookup(code: .inProgress, description: "In Progress"),
                quantity: 3,
                issuedAt: Date().addingTimeInterval(-4 * 3600), // 4 hours ago
                dueDate: nil
            ),
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .bodyWash, description: "Body Wash"),
                category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                status: Lookup(code: .inProgress, description: "In Progress"),
                quantity: 1,
                issuedAt: Date().addingTimeInterval(-8 * 3600), // 8 hours ago
                dueDate: nil
            )
        ]
    }

    static var defaultClosedRequests: [GuestServiceRequest] {
        [
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .blanket, description: "Blanket"),
                category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                status: Lookup(code: .closed, description: "Delivered"),
                quantity: 2,
                issuedAt: Date().addingTimeInterval(-24 * 3600), // 24 hours ago
                dueDate: nil
            ),
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .wakeUpCall, description: "Wake-Up Call"),
                category: Lookup(code: .wakeUpCall, description: "Wake-Up Call"),
                status: Lookup(code: .closed, description: "9:00 AM"),
                quantity: nil,
                issuedAt: Date().addingTimeInterval(-12 * 3600), // 12 hours ago
                dueDate: nil
            ),
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .featherPillow, description: "Extra Pillows"),
                category: Lookup(code: .beddingAndPillows, description: "Bedding and Pillows"),
                status: Lookup(code: .closed, description: "Delivered"),
                quantity: 2,
                issuedAt: Date().addingTimeInterval(-20 * 3600), // 20 hours ago
                dueDate: nil
            )
        ]
    }

    static var defaultFailedRequests: [GuestServiceRequest] {
        [
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .shavingKit, description: "Shaving Kit"),
                category: Lookup(code: .bathAmenities, description: "Bath Amenities"),
                status: Lookup(code: .failed, description: "Out of Stock"),
                quantity: 1,
                issuedAt: Date().addingTimeInterval(-30 * 3600), // 30 hours ago
                dueDate: nil
            ),
            GuestServiceRequest(
                id: UUID().uuidString,
                service: Lookup(code: .shoeShine, description: "Shoe Shine"),
                category: Lookup(code: .shoeShine, description: "Shoe Shine"),
                status: Lookup(code: .failed, description: "Service Unavailable"),
                quantity: nil,
                issuedAt: Date().addingTimeInterval(-28 * 3600), // 28 hours ago
                dueDate: nil
            )
        ]
    }

    static var defaultInStayServiceRequests: [GuestServiceRequest] {
        defaultInProgressRequests + defaultClosedRequests + defaultFailedRequests
    }

}
