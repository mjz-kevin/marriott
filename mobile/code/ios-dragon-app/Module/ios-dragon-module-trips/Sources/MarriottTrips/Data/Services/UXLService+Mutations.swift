//
//  UXLService+Mutations.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/19/25.
//

import Foundation
import Combine
import Common
import UXL
@preconcurrency import Apollo

// MARK: - ResponseStatus Helper

extension TripsUXLGraph.IOSChinaTripsResponseStatusFragment {
    var isSuccess: Bool {
        code == "SUCCESS" || httpStatus == 200
    }

    var firstErrorMessage: String? {
        errors?.first?.fragments.iOSChinaTripsResponseStatusErrorFragment.message
    }

    var firstErrorCode: String? {
        errors?.first?.fragments.iOSChinaTripsResponseStatusErrorFragment.code
    }

    func throwIfError() throws {
        guard !isSuccess else { return }
        throw UXLServiceError.responseError(code: firstErrorCode ?? code, message: firstErrorMessage)
    }

    func throwIfError<E: Error>(using errorBuilder: (_ code: String?, _ message: String?) -> E) throws {
        guard !isSuccess else { return }
        throw errorBuilder(firstErrorCode ?? code, firstErrorMessage)
    }
}

extension UXLService {

    private func makeCancelOrderItemInput(
        orderId: String,
        confirmationNumber: String,
        givenName: String?,
        surname: String?,
        requestedBy: String?,
        email: String?
    ) -> TripsUXLGraph.CommerceCancelOrderItemInput {
        let defaultLocale = Locale(languageCode: .init("zh"), script: .init("Hans"), languageRegion: .init("CN"))

        return TripsUXLGraph.CommerceCancelOrderItemInput(
            orderId: .some(orderId),
            cancellationReason: .none,
            clarescoTravelAgent: .none,
            confirmationNumber: confirmationNumber,
            isWaiveFees: .some(false),
            notifications: email.map { .some(.init(
                deliveryMethods: .some([.init(
                    deliveryMethod: .some(.case(.email)),
                    locale: .some(.init(
                        countryCode: .some(Locale.current.region?.identifier ?? defaultLocale.region?.identifier ?? "CN"),
                        languageCode: Locale.current.language.languageCode?.identifier ?? defaultLocale.language.languageCode?.identifier ?? "zh"
                    )),
                    recipients: .some([$0]))
                ]),
                sendEmailNotifications: .some(true),
                sendSMSNotifications: .some(false)
            ))} ?? .none,
            requestedBy: requestedBy.map { .some($0) } ?? .none,
            requester: .init(
                givenName: givenName ?? "",
                surname: surname.map { .some($0) } ?? .none,
                title: .none
            )
        )
    }
    
    func checkIn(orderId: String, lineItemId: String, confirmationNumber: String, propertyId: String, arrivalTime: LocalTime, arrivalDate: LocalDate, departureTime: LocalTime?, departureDate: LocalDate?, digitalKeyRequested: Bool, housekeepingOption: Stay.HousekeepingInfo.Option, parkingOption: Stay.ParkingInfo.Option?, currencyOption: Stay.CurrencyInfo.Option, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment {
        try await wrapPropertyCode(propertyId) {
            let hotelOpsInput = TripsUXLGraph.HotelOpsCreateDigitalCheckInInput(
                orderId: .some(orderId),
                reservations: [.init(
                    confirmationNumber: confirmationNumber,
                    propertyCode: propertyId,
                    arrivalDate: arrivalDate.toUXL(),
                    creationDate: .none,
                    departureDate: departureDate.map { $0.toUXL() } ?? .none
                )],
                guestDeviceId: .some(deviceId),
                isDigitalKeyRequested: .some(digitalKeyRequested),
                currencyOption: .some(.init(code: .none, displayName: .none)),
                estimatedArrivalTime: arrivalTime.toUXL(),
                departureTime: departureTime.map { $0.toUXL() } ?? .none,
                isHouseKeepingServiceRequested: .some(housekeepingOption == .accepted),
                parkingOption: parkingOption.map { .some(.init(code: .some($0.code))) } ?? .none,
                notificationPreferenceType: .none,
                communication: .none,
                source: .case(.mobile)
            )
            let mutation = TripsUXLGraph.IOSChinaTripsCreateDigitalCheckInMutation(hotelOpsInput: hotelOpsInput)
            let response = try await uxl.perform(mutation: mutation, requestConfiguration: nil)
            
            guard let data = response.data else {
                throw UXLServiceError.missingData
            }

            // Check for errors
            if let errorResponse = data.hotelOperations.guestServices.createDigitalCheckIn.asHotelOpsCreateDigitalCheckInResponseErrors {
                if let error = errorResponse.errors.first?.asResponseError {
                    throw UXLServiceError.responseError(code: error.code, message: error.errors?.first?.message)
                }
                throw UXLServiceError.unknown
            }

            // Get success response with stay fragment
            guard let stayFragment = data.hotelOperations.guestServices.createDigitalCheckIn.asHotelOpsCreateDigitalCheckIn?.stay.asHotelOpsStay?.fragments.iOSChinaTripsHotelOpsStayFragment else {
                throw UXLServiceError.missingData
            }

            return stayFragment
        }
    }
    
    func checkOut(orderId: String, lineItemId: String, email: String, phone: String, propertyId: String, arrivalDate: LocalDate, departureTime: LocalTime?, currencyOption: String?, requestedBy: String?) async throws -> TripsUXLGraph.IOSChinaTripsHotelOpsStayFragment {
        try await wrapPropertyCode(propertyId) {
            let hotelOpsInput = TripsUXLGraph.HotelOpsCreateDigitalCheckOutInput(
                orderId: .some(orderId),
                reservations: [.init(
                    confirmationNumber: orderId,
                    propertyCode: propertyId,
                    arrivalDate: arrivalDate.toUXL()
                )],
                guestDeviceId: .some(deviceId),
                currencyOption: currencyOption.map { .some(.init(code: .some($0), displayName: .none)) } ?? .none,
                departureTime: departureTime.map { .some($0.toUXL()) } ?? .none,
                notificationType: .some(.case(.folio)),
                notificationPreferenceType: .some(.case(.email)),
                communication: .some(.init(
                    emails: .some([.init(
                        address: .some(email)
                    )]),
                    
                    phones: .some([.init(
                        number: .some(phone),
                        countryCode: .none
                    )])
                )),
                source: .case(.mobile)
            )
            let mutation = TripsUXLGraph.IOSChinaTripsCreateDigitalCheckOutMutation(hotelOpsInput: hotelOpsInput)
            
            let response = try await uxl.perform(mutation: mutation, requestConfiguration: nil)
            
            guard let data = response.data else {
                throw UXLServiceError.missingData
            }

            // Check for errors
            if let errorResponse = data.hotelOperations.guestServices.createDigitalCheckOut.asHotelOpsCreateDigitalCheckOutResponseErrors {
                if let error = errorResponse.errors.first?.asResponseError {
                    throw UXLServiceError.responseError(code: error.code, message: error.errors?.first?.message)
                }
                throw UXLServiceError.unknown
            }

            // Get success response with stay fragment
            guard let stayFragment = data.hotelOperations.guestServices.createDigitalCheckOut.asHotelOpsCreateDigitalCheckOut?.stay.asHotelOpsStay?.fragments.iOSChinaTripsHotelOpsStayFragment else {
                throw UXLServiceError.missingData
            }

            return stayFragment
        }
    }

    func requestServices(inputs: [ServiceRequestInput], orderId: String, propertyId: String?, arrivalDate: LocalDate, departureDate: LocalDate) async throws -> RequestServicesResponse {
        try await wrapPropertyCode(propertyId) {
            let input = TripsUXLGraph.HotelOpsCreateStayServiceRequestInput(
                orderId: .some(orderId),
                reservation: .init(
                    confirmationNumber: orderId,
                    propertyCode: propertyId ?? "",
                    arrivalDate: arrivalDate.toUXL(),
                    creationDate: .none,
                    departureDate: .some(departureDate.toUXL())
                ),
                serviceRequests: inputs.map { $0.toHotelOpsCreateServiceRequestInput() },
                source: .case(.mobile)
            )
            let mutation = TripsUXLGraph.IOSChinaTripsCreateStayServiceRequestMutation(input: input)
            let response = try await uxl.perform(mutation: mutation)

            guard let createServiceRequest = response.data?.hotelOperations.guestServices.createStayServiceRequest.asHotelOpsCreateStayServiceRequest else {
                throw ParseError.missingValue("IOSChinaTripsCreateStayServiceRequestMutation.data.hotelOperations.guestServices.createStayServiceRequest")
            }
            return try RequestServicesResponse(from: createServiceRequest.fragments.iOSChinaTripsHotelOpsCreateStayServiceRequestFragment)
        }
    }
    
    func addOrderToProfile(orderId: String, lineItemId: String, rewardsNumber: String, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int, requestedBy: String?, customerId: String?, givenName: String, surname: String) async throws -> sending TripsUXLGraph.IOSChinaTripsCommerceOrderFragment {
        try await wrapPropertyCode(propertyId) {
            let commerceInput = TripsUXLGraph.CommerceAddOrderToProfileInput(
                customerId: customerId.map { .some($0) } ?? .none,
                orderId: orderId,
                confirmationNumber: orderId,
                propertyId: propertyId,
                orderRevisionNumber: Int32(orderRevisionNumber),
                reservationRevisionNumber: Int32(reservationRevisionNumber),
                requestedBy: requestedBy.map { .some($0) } ?? .none,
                rewardsNumber: .some(rewardsNumber),
                isApplyRewardsNumberToAllSiblings: .none,
                givenName: givenName,
                surname: surname
            )
            let mutation = TripsUXLGraph.IOSChinaTripsAddOrderToProfileMutation(
                commerceInput: commerceInput,
                includeAwards: true,
                includeCheckIn: true,
                includeDigitalKey: true,
                includeDigitalRoom: true,
                includeHotel: true,
                includeHotelOperations: true,
                includeProductType: true,
                includeServices: true,
                includeSleepingRoomSegment: true,
                includeStay: true,
                includeStayStatus: true
            )

            let response = try await uxl.perform(mutation: mutation, requestConfiguration: nil)

            guard let data = response.data else {
                throw UXLServiceError.missingData
            }

            // Check for errors using the generic ResponseStatus interface
            if let responseStatus = data.commerce.order.addOrderToProfile.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                try responseStatus.throwIfError()
            }

            guard let fragment = data.commerce.order.addOrderToProfile.asCommerceOrder?.fragments.iOSChinaTripsCommerceOrderFragment else {
                throw UXLServiceError.missingData
            }
            return fragment
        }
    }
    
    func createAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws -> CreateAwardRequestSuccess {
        try await wrapPropertyCode(propertyId) {
            let commerceInput = TripsUXLGraph.CommerceCreateOrderLineItemAwardRequestInput(
                confirmationNumber: orderId,
                propertyId: propertyId,
                orderRevisionNumber: Int32(orderRevisionNumber),
                reservationRevisionNumber: Int32(reservationRevisionNumber),
                roomTypes: roomTypes,
                nuaSpecialRequestCode: .case(nuaSpecialRequestCode.toUXL())
            )
            let mutation = TripsUXLGraph.IOSChinaTripsCreateAwardRequestMutation(commerceInput: commerceInput)

            let response = try await uxl.perform(mutation: mutation)

            guard let data = response.data else {
                throw CreateAwardRequestError.unknown(code: nil, message: nil)
            }

            let result = data.commerce.order.createOrderLineItemAwardRequest

            // Check for errors using the generic ResponseStatus interface
            if let responseStatus = result?.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                try responseStatus.throwIfError { code, message in
                    CreateAwardRequestError.unknown(code: code, message: message)
                }
            }

            return .needsAwardRequestsRefresh
        }
    }
    
    func updateAwardRequests(roomTypes: [String], orderId: String, lineItemId: String, propertyId: String, requestedBy: String?, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        try await wrapPropertyCode(propertyId) {
            let mutation = TripsUXLGraph.IOSChinaTripsUpdateAwardRequestMutation(
                input: .init(
                    confirmationNumber: orderId,
                    propertyId: propertyId,
                    orderRevisionNumber: Int32(orderRevisionNumber),
                    reservationRevisionNumber: Int32(reservationRevisionNumber),
                    roomTypes: roomTypes
                )
            )
            
            let response = try await uxl.perform(mutation: mutation)

            guard let data = response.data else {
                throw TripsUXLError.updateAwardOrderOperationFailed
            }

            // Check for errors using the generic ResponseStatus interface
            if let responseStatus = data.commerce.order.updateOrderLineItemAwardRequest?.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                try responseStatus.throwIfError()
            }
        }
    }

    func cancelAwardRequest(orderId: String, lineItemId: String, nuaSpecialRequestCode: NuaSpecialRequestCode, propertyId: String, orderRevisionNumber: Int, reservationRevisionNumber: Int) async throws {
        try await wrapPropertyCode(propertyId) {
            let commerceInput = TripsUXLGraph.CommerceCancelOrderLineItemAwardRequestInput(
                confirmationNumber: orderId,
                propertyId: propertyId,
                orderRevisionNumber: Int32(orderRevisionNumber),
                reservationRevisionNumber: Int32(reservationRevisionNumber),
                nuaSpecialRequestCode: .case(nuaSpecialRequestCode.toUXL())
            )
            let mutation = TripsUXLGraph.IOSChinaTripsCancelAwardRequestMutation(commerceInput: commerceInput)

            let response = try await uxl.perform(mutation: mutation)

            guard let data = response.data else {
                throw TripsUXLError.cancelAwardOrderOperationFailed
            }

            // Check for errors using the generic ResponseStatus interface
            if let responseStatus = data.commerce.order.cancelOrderLineItemAwardRequest?.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                try responseStatus.throwIfError()
            }
        }
    }
    
}

// MARK: Digital Key - All digital key operations moved to mobile-key module
// Moved: createDigitalKey, updateDigitalKeyDownload, createDigitalKeyShareToken

extension UXLService {
    
    func cancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderResponse {
        try await wrapPropertyCode(propertyId) {
            let commerceInput = makeCancelOrderItemInput(
                orderId: orderId,
                confirmationNumber: confirmationNumber,
                givenName: givenName,
                surname: surname,
                requestedBy: requestedBy,
                email: email
            )

            let mutation = TripsUXLGraph.IOSChinaTripsCancelOrderItemMutation(commerceInput: commerceInput)

            let response = try await uxl.perform(mutation: mutation, requestConfiguration: nil)

            guard let data = response.data else {
                throw TripsUXLError.cancelOrderOperationFailed
            }

            let result = data.commerce.order.cancelOrderLineItem

            if let cancellationNumber = result.asCommerceCancelOrderItemSuccessResponse?.item?.cancellationNumber {
                return .confirmed(.init(cancellationNumber: cancellationNumber))
            } else if let cancellationCostFragment = result.asCommerceCancelOrderItemConfirmationRequiredResponse?.item?.cost?.fragments.iOSChinaTripsMonetaryAmountFragment {
                return .confirmationRequired(try MonetaryAmount(from: cancellationCostFragment))
            } else if let error = result.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                throw CancelOrderError.unknown(code: error.code, message: error.errors?.first?.message)
            } else {
                throw CancelOrderError.unknown(code: nil, message: nil)
            }
        }
    }

    func confirmCancelOrder(orderId: String, confirmationNumber: String, lineItemId: String, givenName: String?, surname: String?, requestedBy: String?, email: String?, bookingLanguage: String?, propertyId: String?) async throws -> CancelOrderConfirmation {
        try await wrapPropertyCode(propertyId) {
            let commerceInput = makeCancelOrderItemInput(
                orderId: orderId,
                confirmationNumber: confirmationNumber,
                givenName: givenName,
                surname: surname,
                requestedBy: requestedBy,
                email: email
            )

            let mutation = TripsUXLGraph.IOSChinaTripsConfirmCancelOrderItemMutation(commerceInput: commerceInput)

            let response = try await uxl.perform(mutation: mutation, requestConfiguration: nil)

            guard let data = response.data else {
                throw TripsUXLError.confirmCancelOrderOperationFailed
            }

            let result = data.commerce.order.confirmCancelOrderLineItem

            if let cancellationNumber = result.asCommerceCancelOrderItemSuccessResponse?.item?.cancellationNumber {
                return .init(cancellationNumber: cancellationNumber)
            } else if let error = result.asResponseStatus?.fragments.iOSChinaTripsResponseStatusFragment {
                throw CancelOrderError.unknown(code: error.code, message: error.errors?.first?.message)
            } else {
                throw CancelOrderError.unknown(code: nil, message: nil)
            }
        }
    }
}

// MARK: - Token and Operation Conformances

extension TripsUXLGraph.IOSChinaTripsCreateDigitalCheckInMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCreateDigitalCheckOutMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCreateStayServiceRequestMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsAddOrderToProfileMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCreateAwardRequestMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsUpdateAwardRequestMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCancelAwardRequestMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCancelOrderItemMutation: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsConfirmCancelOrderItemMutation: TwoTokenOperation, UXLTripsOperation { }
