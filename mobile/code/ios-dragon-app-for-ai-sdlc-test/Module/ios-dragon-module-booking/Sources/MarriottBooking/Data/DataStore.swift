//
//  File.swift
//  MarriottBooking
//
//  Created by Alan Downs on 9/3/25.
//

import SwiftUI
import CommonData
import Common
import CommonUI
import UXL

enum BookingStorageKey: String {
    case shouldIncludeTaxesAndFees = "shouldIncludeTaxesAndFees"
}

enum DataStoreError: Error {
    case propertyStoreNotInitialized
    case createCartMissingRequiredData
    case createCartBookingRequirementsNotMet
    case deleteCartMissingRequiredData
    case fetchDefaultPaymentMethodsMissingRequiredData
    case createOrderMissindRequiredData
    case createGuestCartMissingRequiredData
    case updateOrderMissindRequiredData
    case updateCartAddOnsMissingRequiredData
}

@MainActor
@Observable
final class DataStore {
    let configuration: BookingModuleConfiguration?
    
    let navigationTag = "bookingNavPath"
    
    // Services
    @ObservationIgnored fileprivate let searchProductService: SearchProductService?
    @ObservationIgnored fileprivate let propertyMediaService: PropertyMediaService?
    @ObservationIgnored fileprivate let roomDetailService: RoomDetailService?
    @ObservationIgnored fileprivate let propertyStore: PropertyStore?
    @ObservationIgnored fileprivate var commerceCartService: CommerceCartService?
    @ObservationIgnored fileprivate var paymentMethodService: EAPIPaymentMethodService?
    @ObservationIgnored fileprivate var roomPreferencesService: RoomPreferencesService?
    
    // Data
    fileprivate(set) var rooms: [Room] = []

    fileprivate(set) var isLoadingRooms: Bool? = nil
    fileprivate(set) var propertyMedia: PropertyMedia? = nil
    fileprivate(set) var propertyTransportations: [PropertyTransportation]? = nil
    fileprivate(set) var guestCustomerId: String? = nil
    fileprivate(set) var cart: CommerceCart? = nil
    fileprivate(set) var order: CommerceOrder? = nil
    fileprivate(set) var paymentMethods: [PaymentMethodInfo] = []
    var loyaltyInfo: SharedLoyaltyInfo? = nil
    fileprivate(set) var availableAddOnsByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]] = [:]
    var propertyId: String = ""
    
    var isLoggedIn: Bool {
        return guestCustomerId != nil
    }

    var chinaAppAddOn: CommerceCart.RoomAddOn? {
        guard let specialRequestCode = MobileConfigManager.shared.configuration.chinaAppIdentifier,
              !specialRequestCode.isEmpty else {
            return nil
        }

        return CommerceCart.RoomAddOn(
            id: specialRequestCode,
            description: specialRequestCode,
            statusCode: nil,
            ordinal: nil
        )
    }

    init(configuration: BookingModuleConfiguration) {
        self.configuration = configuration
        
        searchProductService = SearchProductService(uxl: configuration.uxlClient)
        propertyMediaService = PropertyMediaService(uxl: configuration.uxlClient)
        roomDetailService = RoomDetailService(uxl: configuration.uxlClient)
        propertyStore = configuration.propertyStore
        commerceCartService = CommerceCartService(uxl: configuration.uxlClient)
        paymentMethodService = EAPIPaymentMethodService(restAsync: configuration.uxlClient)
        roomPreferencesService = RoomPreferencesService(restAsync: configuration.uxlClient)
        
        Task {
            let authStream = configuration.authEnvironment.authStateStream
            for await authState in authStream {
                switch authState {
                case .loggedIn(let guestData):
                    self.guestCustomerId = guestData.altCustomerId
                default:
                    self.guestCustomerId = nil
                }
            }
        }
    }
    
    // for mocks/previews
    fileprivate init() {
        configuration = nil
        searchProductService = nil
        propertyMediaService = nil
        roomDetailService = nil
        propertyStore = nil
        commerceCartService = nil
        paymentMethodService = nil
        roomPreferencesService = nil
        
        self.propertyMedia = .init(
            guestRooms: [
                .init(contentUri: "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/a/atlpl/en_us/photo/unlimited/assets/wi-atlpl-heavenly-beds-double-room-47951-classic-hor.jpg", caption: "living room", roomType: ["king"]),
                .init(contentUri: "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/l/laxbw/en_us/photo/unlimited/assets/wi-laxbw-laxbw-kingroom-01-18760-classic-hor.jpg", caption: "bed room", roomType: ["king"]),
                .init(contentUri: "/content/dam/marriott-renditions/LAXBW/laxbw-queen-guestroom-8617-hor-clsc.jpg", caption: "kitchen", roomType: ["king"]),
            ],
            suites: [],
            hotelView: [],
            services: [],
            villas: []
        )
        
        self.cart = .init(
            id: "",
            totalAmount: .mixed(price: .init(amount: 123.45, currency: "CNY"), points: 3000),
            subTotal: nil,
            taxes: nil,
            fees: nil,
            itemGroups: [.init(id: "", items: [.init(id: "", feeDetails: [], rateDetails: [.init(startDate: "2025-01-01", isFreeNight: true, amount: .points(123), isFNA: false, fnaTopOffPoints: nil, freeNightsPoints: nil)], totalAmount: nil, creditCards: [])])],
            roomAddOns: [],
            eligibleFNAs: [],
            acceptedPaymentMethods: [.init(asPayment: false, typeCode: "5.PMT")],
            pointsRequiredToRedeem: 0
        )
    }

    func resetStore() {
        isLoadingRooms = nil
        rooms = []
        propertyMedia = nil
        propertyTransportations = nil
        cart = nil
        order = nil
    }
}

// MARK: - RoomStore
extension DataStore {
    func fetchRooms(searchProductOptions: SearchProductOptions?, forceRefresh: Bool = false) async throws {

        guard forceRefresh || rooms.isEmpty, let searchProductOptions else { return }
        if forceRefresh {
            rooms = []
            isLoadingRooms = true
        }

        try await wrapPropertyCode(propertyId) {
            guard !Task.isCancelled else { return }

            let rooms = try await searchProductService?.getRooms(
                by: propertyId,
                options: .init(
                    startDate: .init(date: searchProductOptions.startDate),
                    endDate: .init(stringLiteral: .init(date: searchProductOptions.endDate)),
                    numberOfDays: .init(integerLiteral: Int32(searchProductOptions.numOfDays)),
                    quantity: .init(
                        integerLiteral: Int32(searchProductOptions.quantity)
                    ),
                    productRoomType: .some(searchProductOptions.productRoomType.map { .init($0) }),
                    rateRequestTypes:
                            .some(searchProductOptions.rateRequestTypes),
                    numberInParty: .init(integerLiteral: Int32(searchProductOptions.numberInParty)),
                    childAges: .some(searchProductOptions.childAges.map { Int32($0) }),
                    customerId: .init(optional: guestCustomerId)
                )
            )
            ?? []
            
            guard !Task.isCancelled else { return }

            await MainActor.run {
                self.rooms = rooms
                self.isLoadingRooms = false
            }
        }
    }
    
    func fetchRoomDetails(roomId: String) async throws -> [RoomDetailModel] {
        try await wrapPropertyCode(propertyId) {
            return try await roomDetailService?.fetchRoomDetails(propertyId: propertyId, roomId: roomId) ?? []
        }
    }
    
    func fetchRoomTerms(roomId: String) async throws -> Room.Terms? {
        try await wrapPropertyCode(propertyId) {
            var room = await rooms.first { $0.id == roomId }
            if let terms = room?.terms {
                return terms
            }

            let terms = try await searchProductService?.getRoomTermsAndConditions(by: roomId)
            room?.terms = terms
            return terms
        }
    }
    
    func fetchImages(forceRefresh: Bool = false) async throws  {
        guard forceRefresh || propertyMedia == nil else { return }

        try await wrapPropertyCode(propertyId) {
            let result = try await propertyMediaService?.getMedia(by: propertyId)
            await MainActor.run {
                propertyMedia = result
            }
        }
    }
    
    func fetchTransportation() async throws  {
        try await wrapPropertyCode(propertyId) {
            let result = try await propertyMediaService?.getTransportation(by: propertyId)
            await MainActor.run {
                propertyTransportations = result
            }
        }
    }
}

// MARK: - Guest
extension DataStore {
    func createGuest(guestProfile: GuestProfile) async throws -> String? {
        guard let cart,
              let itemGroup = cart.itemGroups.first,
              let lineItem = itemGroup.items.first
        else { throw DataStoreError.createGuestCartMissingRequiredData }
        
        let address1 = GraphQLNullable(optional: guestProfile.transliteratedAddress1?.nilIfEmpty() ?? guestProfile.address1?.nilIfEmpty() ?? "Not Entered")
        let address2 = GraphQLNullable(optional: guestProfile.transliteratedAddress2?.nilIfEmpty() ?? guestProfile.address2?.nilIfEmpty())
        let city = GraphQLNullable(optional: guestProfile.transliteratedCity?.nilIfEmpty() ?? guestProfile.city ?? "Not Entered")
        let addresses: GraphQLNullable<[BookingUXLGraph.CommerceGuestAddressInput?]> = [
            .init(type: "HOME",
                  line1: address1,
                  line2: address2,
                  city: city,
                  stateProvinceCode: GraphQLNullable(optional: guestProfile.state?.nilIfEmpty()),
                  postalCode: GraphQLNullable(optional: guestProfile.postalCode?.nilIfEmpty()),
                  countryCode: "CN",
                  local: GraphQLNullable(optional: .init(
                    line1: GraphQLNullable(optional: guestProfile.address1?.nilIfEmpty()),
                    line2: GraphQLNullable(optional: guestProfile.address2?.nilIfEmpty()),
                    city: GraphQLNullable(optional: guestProfile.city)
                  ))
                 )
        ]
        var emails: [BookingUXLGraph.CommerceGuestEmailInput] = [.init(address: guestProfile.email, isPrimary: true, format: .some(.case(.text)))]
        if let alternateEmail = guestProfile.alternateEmail {
            emails.append(.init(address: alternateEmail, isPrimary: false, format: .some(.case(.text))))
        }
        let phones: GraphQLNullable<[BookingUXLGraph.CommerceGuestPhoneInput?]> = [
            .init(number: .some("+86\(guestProfile.phoneNumber.filter(\.isNumber))"))
        ]
        let input: BookingUXLGraph.CommerceCreateGuestListInput = .init(guests: [
            .init(cartId: cart.id,
                  cartLineItemGroupId: .some(itemGroup.id),
                  cartLineItemId: lineItem.id ?? "1",
                  isPrimary: true,
                  name: .init(givenName: guestProfile.transliteratedGivenName?.nilIfEmpty() ?? guestProfile.givenName,
                              surname: guestProfile.transliteratedfamilyName?.nilIfEmpty() ?? guestProfile.familyName,
                              local: GraphQLNullable(optional: .init(givenName: guestProfile.givenName, surname: guestProfile.familyName, localeCode: GraphQLNullable(optional: "86")))),
                  addresses: addresses,
                  emails: GraphQLNullable(optional: emails),
                  phones: phones)
        ])
        return try await wrapPropertyCode(propertyId) {
            try await commerceCartService?.createGuest(input: input)
        }
    }
}

// MARK: - Reservation
extension DataStore {
    func createCommerceCart(state: BookingState, searchingCriteria: SearchCriteria) async throws {
        guard let rate = state.currentRate
        else { return }
        let quantity = searchingCriteria.roomsAndGuests.roomsCount
        let isRedemptionRate = rate.isRedemptionRate
        let useFNA = isRedemptionRate && loyaltyInfo?.freeNightAwardsCount ?? 0 > 0 && quantity == 1
        let item: BookingUXLGraph.CommerceCreateCartItemGroupInput = .init(
            productId: rate.id,
            isApplyFnaWithTopOff: .some(useFNA),
            isFreeNightAwardRequired: .some(useFNA),
            isFullPointsRequired: {
                if case .points = rate.payment { return true }
                return false
            }(),
            quantity: .some(Int32(quantity))
        )

        try await wrapPropertyCode(propertyId) {
            var cartWithAddOns = try await commerceCartService?
                .createCart(
                    input: .init(
                        customerId: GraphQLNullable(optional: guestCustomerId),
                        itemGroups: [item]
                    )
                )
            if useFNA, let cart = cartWithAddOns?.cart
            {
                try await updateCartWithRedemption(currentCart: cart, awards: [])
                return
            }
            let roomPreferenceAddOns: [CommerceCart.RoomAddOn]? = try? await fetchRoomPreferencesAddOns()
            await MainActor.run {
                cartWithAddOns?.updateRoomAddOns(with: roomPreferenceAddOns ?? [])
                cart = cartWithAddOns?.cart
                availableAddOnsByCategory = cartWithAddOns?.availableAddOnsByCategory ?? [:]
            }
        }
        try await updateCartAddOns()
    }
    
    func createCommerceCartToModifyTrip(state: BookingState, quantity: Int) async throws {
        guard let params = state.modifyReservationParams,
              let rateId = state.currentRate?.id
        else { throw DataStoreError.updateOrderMissindRequiredData }
        
        let isUsingPoints: Bool = {
            guard let payment = state.currentRate?.payment else { return false }
            switch payment {
            case .points, .mixed:
                return true
            default:
                return false
            }
        }()
        let isMultiRoomBooking = quantity > 1

        let enableCertificationOption = guestCustomerId != nil && isUsingPoints && !isMultiRoomBooking

        let input: BookingUXLGraph.CommerceCreateCartToModifyOrderInput = .init(
            customerId: GraphQLNullable(optional: guestCustomerId),
            confirmationNumber: params.confirmationNumber,
            itemGroups: [
                .init(
                    productId: GraphQLNullable(optional: rateId),
                    isApplyFnaWithTopOff: enableCertificationOption,
                    isFreeNightAwardRequired: enableCertificationOption,
                    isFullPointsRequired: isUsingPoints,
                    quantity: .some(Int32(quantity))
                )
            ]
        )
        
        try await wrapPropertyCode(propertyId) {
            let commerceCart = try await commerceCartService?.createCartToModifyOrder(input: input)
            await MainActor.run {
                cart = commerceCart
            }
        }
    }

    func updateCartWithRedemption(currentCart: CommerceCart, awards: [FreeNightAwardDetail]) async throws {
        guard let cartLineItemGroupId = currentCart.itemGroups.first?.id else { return }
        let useFNA = !awards.isEmpty
        let awardRecommendations = awards.map { award in
            BookingUXLGraph.CommerceUpdateCartAwardRecommendationsInput(awardNumber: award.certificateNumber, awardTypeCode: award.code, redeemCurrencyType: .case(.certificates))
        }

        var redemptionOptionsSelection: [GraphQLEnum<BookingUXLGraph.CommerceCartRedemptionOptionsSelection>] = [.case(.points)]

        if useFNA {
            redemptionOptionsSelection.append(.case(.certificates))
        }

        let input = BookingUXLGraph.CommerceUpdateCartRedemptionRecommendationsInput(
            cartLineItemGroupId: cartLineItemGroupId,
            awardRecommendations: useFNA ? .some(awardRecommendations) : nil,
            isApplyFnaWithTopOff: true,
            isFreeNightAwardRequired: true,
            isFullPointsRequired: true,
            redemptionOptionsSelection: .some(redemptionOptionsSelection)
        )

        try await wrapPropertyCode(propertyId) {
            var commerceCart = try await commerceCartService?.updateCartWithRedemption(cartId: currentCart.id, input: input)
            await MainActor.run {
                commerceCart?.eligibleFNAs = currentCart.eligibleFNAs
                commerceCart?.pointsRequiredToRedeem = currentCart.pointsRequiredToRedeem
                cart = commerceCart
            }
        }
    }

    func deleteCart() async throws {
        guard let cartId = cart?.id else { throw DataStoreError.deleteCartMissingRequiredData }

        try await wrapPropertyCode(propertyId) {
            try await commerceCartService?.deleteCart(for: cartId)
            await MainActor.run {
                cart = nil
            }
        }

    }

    func updateRoomPreferences(
        selection: RoomPreferenceSelection,
        numberOfRooms: Int,
        searchCriteria: SearchCriteria,
        property: PropertyData?
    ) async throws {
        var roomAddOns = selection.toRoomAddOns(numberOfRooms: numberOfRooms)

        // Handle housekeeping add-ons
        if let housekeepingType = property?.additionalInformation.extractHousekeeping()?.getHousekeepingType(),
           let startDate = searchCriteria.checkInDate,
           let endDate = searchCriteria.checkOutDate {
            let housekeepingAddOns = buildHousekeepingAddOns(
                selection: selection,
                housekeepingType: housekeepingType,
                numberOfRooms: numberOfRooms,
                startDate: startDate,
                endDate: endDate
            )
            roomAddOns.append(contentsOf: housekeepingAddOns)
        }
        
        try await updateCartAddOns(roomAddOns)
    }
    
    private func updateCartAddOns(_ roomAddOns: [CommerceCart.RoomAddOn]? = nil) async throws {
        guard let cart else { throw DataStoreError.updateCartAddOnsMissingRequiredData }
        guard let itemGroup = cart.itemGroups.first else { throw DataStoreError.updateCartAddOnsMissingRequiredData }
        
        var roomAddOns = roomAddOns ?? cart.roomAddOns
        if let chinaAppAddOn,
           !roomAddOns.contains(where: { $0.id == chinaAppAddOn.id }) {
            roomAddOns.append(chinaAppAddOn)
        }
        
        let itemGroups = buildItemGroupsInput(
            from: roomAddOns,
            cart: cart,
            itemGroup: itemGroup
        )

        try await wrapPropertyCode(propertyId) {
            let cartWithAddOns = try await commerceCartService?.updateCartAddOns(
                cartId: cart.id,
                itemGroups: itemGroups
            )

            if let cartWithAddOns {
                await MainActor.run {
                    self.cart = cartWithAddOns.cart
                    self.availableAddOnsByCategory = cartWithAddOns.availableAddOnsByCategory
                }
            }
        }
    }

    private func buildHousekeepingAddOns(
        selection: RoomPreferenceSelection,
        housekeepingType: HousekeepingType,
        numberOfRooms: Int,
        startDate: Date,
        endDate: Date
    ) -> [CommerceCart.RoomAddOn] {
        var housekeepingAddOns: [CommerceCart.RoomAddOn] = []

        for roomNumber in 1...numberOfRooms {
            if let accept = selection.getHousekeeping(for: roomNumber) {
                let addOnId = accept ? housekeepingType.optInId : housekeepingType.optOutId
                let description = accept
                    ? "Accept Housekeeping Service".localized
                    : "Decline Housekeeping Service".localized

                let ordinal = String(roomNumber)

                housekeepingAddOns.append(CommerceCart.RoomAddOn(
                    id: addOnId,
                    description: description,
                    statusCode: nil,
                    ordinal: ordinal
                ))
            }
        }

        return housekeepingAddOns
    }

    private func buildItemGroupsInput(
        from roomAddOns: [CommerceCart.RoomAddOn],
        cart: CommerceCart,
        itemGroup: CommerceCart.ItemGroup
    ) -> [BookingUXLGraph.CommerceUpdateCartAddOnsItemGroupInput] {
        // Group add-ons by ordinal (which represents room number)
        let addOnsByOrdinal = Dictionary(grouping: roomAddOns, by: { $0.ordinal ?? "1" })

        // Map ordinals to cart line items
        // ordinal "1" could mean "all rooms" OR "first room" depending on applyToAllRooms
        // ordinal "2", "3", etc. means specific room numbers
        let itemAddOns: [BookingUXLGraph.CommerceUpdateCartAddOnsItemInput] = addOnsByOrdinal.compactMap { ordinal, addOns in
            // Determine which cart line item this ordinal maps to
            let cartLineItemId: String?

            if ordinal == "1" && addOns.first?.applyToAllRooms == true {
                // "All rooms" mode - use first item's ID
                cartLineItemId = itemGroup.items.first?.id
            } else {
                // Per-room mode - map ordinal to item index
                let roomIndex = (Int(ordinal) ?? 1) - 1
                guard roomIndex >= 0 && roomIndex < itemGroup.items.count else {
                    return nil
                }
                cartLineItemId = itemGroup.items[roomIndex].id
            }

            guard let lineItemId = cartLineItemId else {
                return nil
            }

            // Convert add-ons to GraphQL input format
            let addOnsInput: [BookingUXLGraph.CommerceCartAddOnsInput] = addOns.map { addOn in
                BookingUXLGraph.CommerceCartAddOnsInput(requestCode: addOn.id)
            }

            return BookingUXLGraph.CommerceUpdateCartAddOnsItemInput(
                cartLineItemId: lineItemId,
                addOns: .some(addOnsInput)
            )
        }

        return [
            BookingUXLGraph.CommerceUpdateCartAddOnsItemGroupInput(
                cartLineItemGroupId: itemGroup.id,
                itemAddOns: itemAddOns
            )
        ]
    }

    @discardableResult
    func fetchDefaultPaymentMethod(state: BookingState) async throws -> PaymentMethodInfo? {
        guard let configuration else {
            return nil
        }
        var paymentMethod: PaymentMethodInfo? = nil
        for try await paymentMethods in configuration.delegate.loadPaymentMethods(true) {
            self.paymentMethods = paymentMethods
            paymentMethod = paymentMethods.first(where: { $0.primaryCard })
        }
        if state.payment == nil {
            state.payment = paymentMethod
        }
        return paymentMethod
    }
    
    func proceedOrder(state: BookingState, searchCriteria: SearchCriteria) async throws {
        if let _ = state.modifyReservationParams {
            try await updateOrder(state: state, searchCriteria: searchCriteria)
        } else {
            try await createOrder(state: state, searchCriteria: searchCriteria)
        }
    }

    func createOrder(state: BookingState, searchCriteria: SearchCriteria) async throws {
        guard let cart,
              let itemGroup = cart.itemGroups.first,
              let payment = state.payment,
              let checkInDate = searchCriteria.checkInDate
        else { throw DataStoreError.createOrderMissindRequiredData }

        guard let resolvedPropertyId = (state.currentProperty?.id ?? propertyId).nilIfEmpty() else {
            throw DataStoreError.createOrderMissindRequiredData
        }
        let paymentTrackingId = AccertifyReservationTransactionID.make(
            propertyId: resolvedPropertyId,
            startDate: checkInDate,
            orderRevisionNumber: 0
        )

        typealias CommerceCreateOrderLineItemInput = BookingUXLGraph.CommerceCreateOrderLineItemInput
        let isDeductPoints: Bool = {
            guard let payment = state.currentRate?.payment else { return false }
            switch payment {
            case .points, .mixed:
                return true
            default:
                return false
            }
        }()

        let certificateIds = state.redeemedFNAs.isEmpty ? nil : GraphQLNullable(optional: state.redeemedFNAs.map { $0.certificateNumber })

        let cartLineItemGroups: [BookingUXLGraph.CommerceCreateOrderLineItemGroupInput] = [
            .init(cartLineItemGroupId: .some(itemGroup.id), cartLineItems: itemGroup.items.map({ item in
                CommerceCreateOrderLineItemInput(cartLineItemId: item.id ?? "1",
                                                 certificateIds: certificateIds,
                                                 guestsIds: state.effectiveGuestProfile.id.map { [$0] } ?? .null,
                                                 isAcceptedTermsAndConditions: true,
                                                 paymentMethods: [
                                                    .init(id: payment.encodedPaymentMethod ?? payment.id, asPayment: .some(cart.asPayment)),
                                                 ]
                )
            }), isDeductPoints: GraphQLNullable(optional: isDeductPoints))
          ]

        let notifications: GraphQLNullable<BookingUXLGraph.CommerceOrderNotificationInput> = .some(.init(deliveryMethods: .some([
            .init(deliveryMethod: .init(.email),
                  locale: .some(.init(languageCode: "zh")),
                  recipients: [state.effectiveGuestProfile.email])
          ]), sendEmailNotifications: true))

        let input: BookingUXLGraph.CommerceCreateOrderInput = .init(cartId: cart.id,
                                                                    paymentTrackingId: paymentTrackingId,
                                                                    cartLineItemGroups: cartLineItemGroups,
                                                                    notifications: notifications)
        try await wrapPropertyCode(propertyId) {
            let order = try await commerceCartService?.createOrder(input: input)
            await MainActor.run {
                self.order = order

                guard let order,
                      let item = order.items?.first,
                      let arrivalDate = searchCriteria.checkInDate,
                      let departureDate = searchCriteria.checkOutDate
                else { return }

                bookingOrderCreated(
                    orderId: order.id,
                    itemId: item.id,
                    confirmationNumber: item.confirmationId ?? "",
                    arrivalDate: arrivalDate,
                    departureDate: departureDate,
                    propertyData: state.currentProperty,
                    orderRevisionNumber: order.orderRevisionNumber ?? 1
                )
            }
        }
    }
    
    func updateOrder(state: BookingState, searchCriteria: SearchCriteria) async throws {
        guard let cart,
              let payment = state.payment,
              let params = state.modifyReservationParams,
              let checkInDate = searchCriteria.checkInDate ?? params.originalTripInfo.checkInDate
        else { throw DataStoreError.updateOrderMissindRequiredData }

        guard let resolvedPropertyId = (state.currentProperty?.id ?? propertyId).nilIfEmpty() else {
            throw DataStoreError.updateOrderMissindRequiredData
        }
        let paymentTrackingId = AccertifyReservationTransactionID.make(
            propertyId: resolvedPropertyId,
            startDate: checkInDate,
            orderRevisionNumber: params.orderRevisionNumber
        )
        
        let notifications: GraphQLNullable<BookingUXLGraph.CommerceOrderNotificationInput> = .some(.init(deliveryMethods: .some([
            .init(deliveryMethod: .init(.email),
                  recipients: [state.guestProfile.email])
          ]), sendEmailNotifications: true, sendSMSNotifications: false))
        
        let isDeductPoints: Bool = {
            guard let payment = state.currentRate?.payment else { return false }
            switch payment {
            case .points, .mixed:
                return true
            default:
                return false
            }
        }()

        let input = BookingUXLGraph.CommerceUpdateOrderLineItemInput(
            cartId: .some(cart.id),
            paymentTrackingId: .some(paymentTrackingId),
            propertyId: propertyId,
            confirmationNumber: params.confirmationNumber,
            gmtOffset: state.currentProperty?.gmtOffset ?? "",
            isAcceptedTermsAndConditions: true,
            isDeductPoints: GraphQLNullable(optional: isDeductPoints),
            notifications: notifications,
            orderRevisionNumber: Int32(params.orderRevisionNumber),
            paymentMethods: [
                .init(id: payment.encodedPaymentMethod ?? payment.id, asPayment: .some(cart.asPayment)),
            ],
            reservationRevisionNumber: Int32(params.reservationRevisionNumber),
            orderId: .some(params.confirmationNumber)
        )

        try await wrapPropertyCode(propertyId) {
            let order = try await commerceCartService?.updateOrder(input: input)
            await MainActor.run {
                self.order = order

                guard let order,
                      let item = order.items?.first,
                      let arrivalDate = searchCriteria.checkInDate,
                      let departureDate = searchCriteria.checkOutDate
                else { return }

                bookingOrderModified(confirmationId: item.confirmationId ?? "")
            }
        }
    }
    
    func updatePaymentMethod(for confirmationNum: String, paymentId: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        let input = BookingUXLGraph.CommerceUpdateOrderLineItemInput(
            propertyId: propertyId,
            confirmationNumber: confirmationNum,
            orderRevisionNumber: Int32(orderRevisionNumber),
            paymentMethods: [
                .init(id: paymentId, asPayment: false)
            ],
            reservationRevisionNumber: Int32(reservationRevisionNumber),
            orderId: .some(confirmationNum)
        )
        
        let order =  try await commerceCartService?.updateOrder(input: input)
        self.order = order

        bookingOrderModified(confirmationId: order?.items?.first?.confirmationId ?? "")
    }

    func fetchRoomUpgrade(confirmationId: String) async throws -> [RoomUpgrade] {
        try await wrapPropertyCode(propertyId) {
            try await searchProductService?.getRoomUpgrade(orderId: confirmationId, isLogin: guestCustomerId != nil) ?? []
        }
    }
    
    func loadCreditCardTypes() -> any AsyncSequence<[PickerData], any Error> {
        return configuration?.delegate.loadCreditCardTypes() ?? AsyncThrowingStream {
            $0.finish()
        }
    }
    
    func loadCreditCardPurposes() -> any AsyncSequence<[PickerData], any Error> {
        return configuration?.delegate.loadCreditCardPurposes() ?? AsyncThrowingStream {
            $0.finish()
        }
    }
    
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        guard let configuration else { throw NSError() }
        return try await configuration.delegate.addPaymentMethod(for: input)
    }
    
    func editPaymentMethod(for paymentMethodId: String, with input: PaymentMethodInput) async throws {
        guard let configuration else { throw NSError() }
        return try await configuration.delegate.editPaymentMethod(for: paymentMethodId, with: input)
    }
    
    func delete(paymentMethodId: String) async throws {
        guard let configuration else { throw NSError() }
        try await configuration.delegate.delete(paymentMethodId: paymentMethodId)
        for try await paymentMethods in configuration.delegate.loadPaymentMethods(true) {
            self.paymentMethods = paymentMethods
        }
    }
}

// MARK: - Property
extension DataStore {
    func fetchPropertyInfo(propertyId: String) async throws -> PropertyData? {
        try await wrapPropertyCode(propertyId) {
            try await propertyStore?.property(for: propertyId)
        }
    }
    
    /// Fetches property data with specific cache policy.
    /// Used by OpenInMapsModifierWrapper to fetch local language address.
    func fetchProperty(
        for propertyId: String,
        cachePolicy: PropertyCachePolicy = .cacheFirst(refreshStrategy: .background),
        writeResultsToCache: Bool = true
    ) async throws -> PropertyData {
        guard let propertyStore else { throw DataStoreError.propertyStoreNotInitialized }
        return try await wrapPropertyCode(propertyId) {
            try await propertyStore.property(for: propertyId, cachePolicy: cachePolicy, writeResultsToCache: writeResultsToCache)
        }
    }
    
    @discardableResult
    func additionalPropertyInformation(propertyId: String, categories: Set<PropertyData.AdditionalInformationCategory>) async throws -> AdditionalInformation {
        guard let propertyStore else { throw DataStoreError.propertyStoreNotInitialized }

        let propertyCategories = categories
        return try await wrapPropertyCode(propertyId) {
            try await propertyStore.additionalInformation(propertyId: propertyId, categories: propertyCategories)
        }
    }

    func getTransformedRoomAddOns(
        searchCriteria: SearchCriteria,
        property: PropertyData?
    ) -> [CommerceCart.RoomAddOn] {
        guard let addOns = cart?.roomAddOns else { return [] }

        let housekeepingType = property?.additionalInformation.extractHousekeeping()?.getHousekeepingType()

        return HousekeepingUtils.adjustHousekeepingAddOnsForDisplay(
            addOns: addOns,
            housekeepingType: housekeepingType,
            numberOfRooms: searchCriteria.roomsAndGuests.roomsCount,
            startDate: searchCriteria.checkInDate?.ISO8601Format() ?? "",
            endDate: searchCriteria.checkOutDate?.ISO8601Format() ?? "",
            isACRS: false
        )
    }
}

// MARK: - Delegate passthrough
extension DataStore {
    func bookingOrderCreated(
        orderId: String,
        itemId: String,
        confirmationNumber: String,
        arrivalDate: Date,
        departureDate: Date,
        propertyData: PropertyData?,
        orderRevisionNumber: Int
    ) {
        configuration?.delegate.bookingOrderCreated(
            orderId: orderId,
            itemId: itemId,
            confirmationNumber: confirmationNumber,
            arrivalDate: arrivalDate,
            departureDate: departureDate,
            propertyData: propertyData,
            orderRevisionNumber: orderRevisionNumber
        )
    }
    
    func bookingOrderModified(confirmationId: String) {
        configuration?.delegate.bookingOrderModified(confirmationId: confirmationId)
    }
    
    func requestHotelDetail(for property: PropertyData, searchCriteria: SearchCriteria?) -> any View {
        configuration?.delegate.requestHotelDetail(for: property, searchCriteria: searchCriteria) ?? EmptyView()
    }
    
    func privacyConsentFeatures() -> [PrivacyConsentFeature] {
        configuration?.delegate.privacyConsentFeatures() ?? []
    }
    
    var searchCriteriaEditingDelegate: (any CommonData.SearchCriteriaEditingDelegate)? {
        configuration?.delegate.searchCriteriaEditingDelegate
    }
    
    @ViewBuilder
    func requestPropertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View {
        if let delegate: PropertyWishlistManager = configuration?.delegate as? PropertyWishlistManager {
            AnyView(delegate.propertyWishlistSelectionView(for: propertyId, completion: completion))
        }
    }
    
    func requestIsPropertyInWishlist(propertyId: String) async -> Bool {
        if let delegate: PropertyWishlistManager = configuration?.delegate as? PropertyWishlistManager {
            return await delegate.isPropertyInWishlist(propertyId: propertyId)
        }
        return false
    }
}

// register the booking reservation information before booking
extension DataStore {
    func getAltCustomerId(from authEnv: AuthEnvironment) async -> CachedGuestData? {
        if let altCustomerId: String = try? await authEnv.getCredentialMemberName() {
            return CachedGuestData.cachedUser(for: altCustomerId)
        }
        return nil
    }
    
    func firstCopyService() throws -> ReservationFirstCopyService? {
        if let fetcher: FetcherAsync = configuration?.uxlClient {
            return ReservationFirstCopyImplService(restSync: fetcher)
        }
        return nil
    }
    
    func registerFirstCopy(with state: BookingState,
                           searchCritea: SearchCriteria,
                           and userInfo: CachedGuestData) -> AsyncThrowingStream<FirstCopyResponseModel, any Error>? {
        do {
            let timestamp: String = Date.now.getISO8601DateTime()
            let input = ReservationInputForm(userInfo: userInfo,
                                             isRedemption: (state.currentRate?.isBookingWithPoints ?? false) ? "true" : "false",
                                             departureDate: searchCritea.checkOutDate?.getISO8601FullDate() ?? "",
                                             termConditionTimestamp: timestamp,
                                             cardHolderName: state.payment?.cardNickname ?? "",
                                             crossBorderTimestamp: timestamp,
                                             arrivalDate: searchCritea.checkInDate?.getISO8601FullDate() ?? "",
                                             paymentIssuerType: state.payment?.cardType.rawValue ?? "",
                                             propertyCode: state.currentProperty?.id ?? "",
                                             marketCode: state.currentRate?.marketCode ?? "",
                                             roomPoolCode: state.currentRoom?.type ?? "",
                                             currencyCode: searchCritea.currency ?? "CNY",
                                             totalPointUsed: cart?.totalAmount.totalPointsUsed ?? "",
                                             ratePlanCode: state.currentRate?.ratePlanCode ?? "",
                                             bookingChannel: "mobile",
                                             certificateUsed: loyaltyInfo?.certificates ?? "",
                                             totalCashUsed: cart?.totalAmount.totalCashUsed ?? "",
                                             grossRevenue: cart?.totalAmount.totalCashUsed ?? "",
                                             bookingTimestamp: timestamp,
                                             lastFourDigitsCC: state.last4DigitCardNumber ?? "")
            let service = try firstCopyService()
            return service?.firstCopyReservation(with: input)
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
}

// MARK: - Mock/Preview
extension DataStore {
    static func mockStore(
        paymentMethods: [PaymentMethodInfo] = [],
    ) -> DataStore {
        let dataStore = self.init()
        dataStore.paymentMethods = paymentMethods
        dataStore.propertyMedia = .init(
            guestRooms: [
                .init(
                    contentUri: "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor",
                    caption: "King Room",
                    roomType: ["king"]
                ),
                .init(
                    contentUri: "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor",
                    caption: "King Room View",
                    roomType: ["king"]
                ),
                .init(
                    contentUri: "/marriottassets/marriott/BNAOX/bnaox-queen-room-5377-hor-clsc.jpg",
                    caption: "Queen Room",
                    roomType: ["queen"]
                ),
            ],
            suites: [],
            hotelView: [],
            services: [],
            villas: []
        )
        return dataStore
    }
}

extension DataStore {
    var isCoreRequiredConsentAgreed: Bool {
        agreeWithCoreRequiredConsent && agreeWithCoreRequiredConsentCountry
    }

    var agreeWithCoreRequiredConsent: Bool {
        privacyConsentFeatures()
            .first { $0.feature?.code == "core-required-consent" }
            .map { $0.value == "Y" } == true
    }

    var agreeWithCoreRequiredConsentCountry: Bool {
        privacyConsentFeatures().filter {
            $0.value != nil && $0.feature?.code == "core-required-consent-country"
        }.isEmpty == false
    }
}

extension DataStore {
    func addPaymentMethodForSignedOutUser(
        cardNumber: String,
        cardType: String,
        holderName: String,
        cvv: String,
        postalCode: String?,
        propertyId: String,
        expirationMonth: Int,
        expirationYear: Int
    ) async throws  -> PaymentMethodInfo? {
        try await wrapPropertyCode(propertyId) {
            let request = CreatePaymentMethodRequest(
                type: CreatePaymentMethodRequest.CardType(code: "5.PMT"),
                creditCards: [
                    CreatePaymentMethodRequest.CreditCardRequestBody(
                        number: cardNumber,
                        type: CreatePaymentMethodRequest.CardType(code: cardType),
                        creditCardDescription: "",
                        cardHolderName: holderName,
                        expiration: CreatePaymentMethodRequest.CreditCardRequestBody.Expiration(
                            month: expirationMonth,
                            year: expirationYear
                        ),
                        cvvCode: cvv
                    )
                ],
                billingAddress: CreatePaymentMethodRequest.BillingAddress(postalCode: postalCode),
                paymentProcessingAttributes: []
            )

            if let result = try await paymentMethodService?.addPaymentMethod(request),
               let payment: PaymentMethodInfo = try await paymentMethodService?.fetchPaymentMethod(by: result.id).paymentMethod {
                return payment
            }
            return nil
        }
    }
}

extension DataStore {
    func fetchRoomPreferencesAddOns() async throws -> [CommerceCart.RoomAddOn] {
        if let altCustomerId: String = guestCustomerId,
           let response = try await roomPreferencesService?.fetchPreferences(by: altCustomerId) {
            return response.toRoomAddOns
        }
        return []
    }
}

extension BookingUXLGraph.CommerceCreateOrderInput: @unchecked Sendable {}
extension PropertyData.AdditionalInformationCategory: @unchecked Sendable {}

extension DataStore: BookingStatePaymentAcceptanceDataSource {
    var cartAcceptedCreditCards: [CreditCard] {
        cart?.itemGroups.first?.items.first?.creditCards ?? []
    }
}
