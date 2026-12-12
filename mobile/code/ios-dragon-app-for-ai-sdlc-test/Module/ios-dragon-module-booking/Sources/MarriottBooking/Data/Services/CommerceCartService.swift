//
//  CommerceCartService.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/15.
//

import Foundation
import UXL

struct CommerceCartWithAddOns: Sendable {
    var cart: CommerceCart
    let availableAddOnsByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]]
    
    mutating func updateRoomAddOns(with addOns: [CommerceCart.RoomAddOn]) {
        if !addOns.isEmpty {
            let allCardAddOnIds = Set(cart.roomAddOns.compactMap { $0.id })
            let maxOrdinal: Int = cart.roomAddOns.compactMap { Int($0.ordinal ?? "0") }.sorted().last ?? 1
            let allAvailableCardAddOnIds = Set(addOns.compactMap { $0.id })
            let leftAddOnIds: [String] = Array(allAvailableCardAddOnIds.subtracting(allCardAddOnIds))
            if maxOrdinal > 1 {
                var leftCardAddOns: [CommerceCart.RoomAddOn] = []
                let subtractedAddOns = addOns.filter { !allCardAddOnIds.contains($0.id) }
                for index in 2...maxOrdinal {
                    leftAddOnIds.forEach { id in
                        if var addOnItem = addOns.filter { $0.id == id }.first {
                            addOnItem.ordinal = String(index)
                            leftCardAddOns.append(addOnItem)
                        }
                    }
                }
                cart.roomAddOns += subtractedAddOns + leftCardAddOns
            } else {
                cart.roomAddOns = addOns.compactMap { addOn in
                    if allCardAddOnIds.contains(addOn.id) {
                        return cart.roomAddOns.filter { $0.id == addOn.id }.first
                    }
                    return addOn
                }
            }
        }
    }
}

final class CommerceCartService: Sendable {
    private let uxl: GraphQLProvider
    
    public init(uxl: GraphQLProvider) {
        self.uxl = uxl
    }

    func createGuest(input: BookingUXLGraph.CommerceCreateGuestListInput) async throws -> String? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaCommerceCreateGuestListMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)
        let responseGuestList = response.data?.commerce.guestList.createGuestList
        if let responseStatus = responseGuestList?.asResponseStatus,
            let httpStatus = responseStatus.httpStatus, httpStatus >= 400 {
            throw UXLError.httpStatus(code: responseStatus.code, message: responseStatus.errors?.first?.message)
        }
        
        if let responseData = responseGuestList?.asCommerceCreateGuestListSuccessResponse,
           let responseStatus = responseData.guests.first?.asResponseStatus,
           let httpStatus = responseStatus.httpStatus, httpStatus >= 400 {
            throw UXLError.httpStatus(code: responseStatus.code, message: responseStatus.errors?.first?.message)
        }
        
        guard let id = responseGuestList?.asCommerceCreateGuestListSuccessResponse?.guests.first?.asCommerceCreateGuestInfo?.guest?.id else {
            throw UXLError.badServer("")
        }
        return id
    }

    func createCart(input: BookingUXLGraph.CommerceCreateCartInput) async throws -> CommerceCartWithAddOns? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaCreateCartMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)
        let createCartResponse = response.data?.commerce.cart.createCart

        try throwCreateCartErrorIfUnauthorized(
            warnings: createCartResponse?.asResponseStatus?.warnings,
            errors: createCartResponse?.asResponseStatus?.errors
        )
        try throwCreateCartErrorIfUnauthorized(
            warnings: createCartResponse?.asCommerceCreateCartResults?.cart?.asResponseStatus?.warnings,
            errors: createCartResponse?.asCommerceCreateCartResults?.cart?.asResponseStatus?.errors
        )

        guard let cartFragment = createCartResponse?.asCommerceCreateCartResults?.cart?.asCommerceCart?.fragments.iOSChinaCommerceCartFragment else {
            throw CommerceCartError.createCartError(
                code: nil,
                error: LocalizedStringResource.createCartErrorMessage.toString()
            )
        }

        guard let cart = cartFragment.toCommerceCart() else {
            throw CommerceCartError.createCartError(
                code: nil,
                error: LocalizedStringResource.createCartErrorMessage.toString()
            )
        }

        let availableAddOns = cartFragment.extractAvailableAddOns()

        return CommerceCartWithAddOns(
            cart: cart,
            availableAddOnsByCategory: availableAddOns
        )
    }
    
    func createCartToModifyOrder(input: BookingUXLGraph.CommerceCreateCartToModifyOrderInput) async throws -> CommerceCart? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaCreateCartToModifyOrderMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)

        let cartResponse = response.data?.commerce.cart.createCartToModifyOrder.cart
        try throwCreateCartErrorIfUnauthorized(
            warnings: cartResponse?.asResponseStatus?.warnings,
            errors: cartResponse?.asResponseStatus?.errors
        )

        if let error = cartResponse?.asResponseStatus?.errors?.first {
            throw CommerceCartError.createCartError(
                code: error.code,
                error: LocalizedStringResource.createCartErrorMessage.toString()
            )
        }

        return cartResponse?.asCommerceCart?.toCommerceCart()
    }
    
    func deleteCart(for id: String) async throws {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaDeleteCartMutation(cartId: id)
        let response = try await uxl.perform(mutation: mutation)
    }

    func updateCartWithRedemption(cartId: String, input: BookingUXLGraph.CommerceUpdateCartRedemptionRecommendationsInput) async throws -> CommerceCart? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaUpdateCartRedemptionRecommendationsMutation(cartId: cartId, input: [input])
        let response = try await uxl.perform(mutation: mutation)
        let redemptionResponse = response.data?.commerce.cart.updateCartRedemptionRecommendations

        try throwCreateCartErrorIfUnauthorized(
            warnings: redemptionResponse?.asResponseStatus?.warnings,
            errors: redemptionResponse?.asResponseStatus?.errors
        )

        if let error = redemptionResponse?.asResponseStatus?.errors?.first {
            throw CommerceCartError.createCartError(
                code: error.code,
                error: LocalizedStringResource.createCartErrorMessage.toString()
            )
        }

        return redemptionResponse?.asCommerceUpdateCartRedemptionRecommendationsResults?.cart.asCommerceCart?.toCommerceCart()
    }

    func createOrder(input: BookingUXLGraph.CommerceCreateOrderInput) async throws -> CommerceOrder? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaCreateOrderMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)
        let createOrderResponse = response.data?.commerce.order.createOrder

        try throwCreateOrderErrorIfUnauthorized(
            warnings: createOrderResponse?.asResponseStatus?.warnings,
            errors: createOrderResponse?.asResponseStatus?.errors
        )

        if let error = createOrderResponse?.asResponseStatus?.errors?.first {
            throw CommerceCartError.createOrderError(
                code: error.code,
                error: LocalizedStringResource.submitOrderErrorMessage.toString()
            )
        }

        return createOrderResponse?.asCommerceOrder?.toCommerceOrder()
    }

    func updateCartAddOns(cartId: String, itemGroups: [BookingUXLGraph.CommerceUpdateCartAddOnsItemGroupInput]) async throws -> CommerceCartWithAddOns? {
        try Task.checkCancellation()
        let input = BookingUXLGraph.CommerceUpdateCartAddOnsInput(
            cartId: cartId,
            itemGroups: itemGroups
        )
        let mutation = BookingUXLGraph.IOSChinaUpdateCartAddOnsMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)

        guard let cartFragment = response.data?.commerce.cart.updateCartAddOns.asCommerceUpdateCartAddOns?.cart?.asCommerceCart?.fragments.iOSChinaCommerceCartFragment else {
            return nil
        }

        guard let cart = cartFragment.toCommerceCart() else {
            return nil
        }

        let availableAddOns = cartFragment.extractAvailableAddOns()

        return CommerceCartWithAddOns(
            cart: cart,
            availableAddOnsByCategory: availableAddOns
        )
    }

    func updateOrder(input: BookingUXLGraph.CommerceUpdateOrderLineItemInput) async throws -> CommerceOrder? {
        try Task.checkCancellation()
        let mutation = BookingUXLGraph.IOSChinaUpdateOrderLineItemMutation(input: input)
        let response = try await uxl.perform(mutation: mutation)
        let updateOrderResponse = response.data?.commerce.order.updateOrderLineItem

        try throwCreateOrderErrorIfUnauthorized(
            warnings: updateOrderResponse?.asResponseStatus?.warnings,
            errors: updateOrderResponse?.asResponseStatus?.errors
        )

        if let error = updateOrderResponse?.asResponseStatus?.errors?.first {
            throw CommerceCartError.createOrderError(
                code: error.code,
                error: LocalizedStringResource.submitOrderErrorMessage.toString()
            )
        }

        return updateOrderResponse?.asCommerceOrder?.toCommerceOrder()
    }

    private func unauthorizedCode(
        warnings: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Warning]?,
        errors: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Error_SelectionSet]?
    ) -> String? {
        if warnings?.contains(where: { $0.code == CommerceCartError.restrictedRateWarningCode }) == true {
            return CommerceCartError.restrictedRateWarningCode
        }

        if errors?.contains(where: { $0.code == CommerceCartError.unauthorizedCode }) == true {
            return CommerceCartError.unauthorizedCode
        }

        return nil
    }

    private func throwCreateCartErrorIfUnauthorized(
        warnings: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Warning]?,
        errors: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Error_SelectionSet]?
    ) throws {
        guard let code = unauthorizedCode(warnings: warnings, errors: errors) else { return }

        throw CommerceCartError.createCartError(
            code: code,
            error: LocalizedStringResource.createCartErrorMessage.toString()
        )
    }

    private func throwCreateOrderErrorIfUnauthorized(
        warnings: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Warning]?,
        errors: [BookingUXLGraph.IOSChinaDttResponseStatusFragment.Error_SelectionSet]?
    ) throws {
        guard let code = unauthorizedCode(warnings: warnings, errors: errors) else { return }

        throw CommerceCartError.createOrderError(
            code: code,
            error: LocalizedStringResource.submitOrderErrorMessage.toString()
        )
    }
}

enum CommerceCartError: Error {
    static let unauthorizedCode = "rrv.rate.user.notAuthorized"
    static let restrictedRateWarningCode = "RCM538"

    case createCartError(code: String?, error: String)
    case createOrderError(code: String?, error: String)

    static func isUnauthorized(code: String?) -> Bool {
        guard let code else { return false }
        return code == unauthorizedCode || code == restrictedRateWarningCode
    }
}

extension BookingUXLGraph.IOSChinaCommerceCreateGuestListMutation: BasicAuthOnlyOperation { }
extension BookingUXLGraph.IOSChinaCreateCartMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaCreateCartToModifyOrderMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaCreateOrderMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaDeleteCartMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaProductByIdRoomDetailsQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaUpdateCartRedemptionRecommendationsMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaPropertyTransportationQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaUpdateCartAddOnsMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaUpdateOrderLineItemMutation: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaPropertyMediaQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaGetRoomUpgradeQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaProductByIdTermsAndConditionsQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaSearchProductsByPropertyQuery: UXLBookingOperation {}
extension BookingUXLGraph.IOSChinaCommerceCreateGuestListMutation: UXLBookingOperation {}

