//
//  ReservationFirstCopyService.swift
//  UXL
//
//  Created by iwang632 on 2025/12/29.
//

import Common
import Foundation

public struct ReservationInputForm: Sendable, Codable {
    let isRedemption: String
    let addressLine1: String
    let departureDate: String
    let country: String
    let termConditionTimestamp: String
    let cardHolderName: String
    let crossBorderTimestamp: String
    let arrivalDate: String
    let paymentIssuerType: String
    let city: String
    let propertyCode: String
    let marketCode: String
    let altCustID: String
    let roomPoolCode: String
    let currencyCode: String
    let email: String
    let totalPointUsed: String
    let phone: String
    let ratePlanCode: String
    let firstName: String
    let postalCode: String
    let bookingChannel: String
    let stateProvince: String
    let certificateUsed: String
    let totalCashUsed: String
    let grossRevenue: String
    let bookingTimestamp: String
    let addressLine2: String
    let lastName: String
    let lastFourDigitsCC: String
    
    public init(userInfo: CachedGuestData,
                isRedemption: String,
                departureDate: String,
                termConditionTimestamp: String,
                cardHolderName: String,
                crossBorderTimestamp: String,
                arrivalDate: String,
                paymentIssuerType: String,
                propertyCode: String,
                marketCode: String,
                roomPoolCode: String,
                currencyCode: String,
                totalPointUsed: String,
                ratePlanCode: String,
                bookingChannel: String,
                certificateUsed: String,
                totalCashUsed: String,
                grossRevenue: String,
                bookingTimestamp: String,
                lastFourDigitsCC: String) {
        self.altCustID = userInfo.altCustomerId
        self.firstName = userInfo.firstName
        self.lastName = userInfo.lastName
        self.email = userInfo.email
        self.phone = userInfo.phone
        self.country = userInfo.country
        self.stateProvince = userInfo.stateProvince
        self.city = userInfo.city
        self.addressLine1 = userInfo.addressLine1
        self.addressLine2 = userInfo.addressLine2
        self.postalCode = userInfo.postalCode

        self.isRedemption = isRedemption
        self.departureDate = departureDate
        self.termConditionTimestamp = termConditionTimestamp
        self.cardHolderName = cardHolderName
        self.crossBorderTimestamp = crossBorderTimestamp
        self.arrivalDate = arrivalDate
        self.paymentIssuerType = paymentIssuerType
        self.propertyCode = propertyCode
        self.marketCode = marketCode
        self.roomPoolCode = roomPoolCode
        self.currencyCode = currencyCode
        self.totalPointUsed = totalPointUsed
        self.ratePlanCode = ratePlanCode
        self.bookingChannel = bookingChannel
        self.certificateUsed = certificateUsed
        self.totalCashUsed = totalCashUsed
        self.grossRevenue = grossRevenue
        self.bookingTimestamp = bookingTimestamp
        self.lastFourDigitsCC = lastFourDigitsCC
    }
    
    var firstCopyPostBody: [String: String] {
        if let jsonData = try? JSONEncoder().encode(self),
           let dictionary = try? JSONSerialization.jsonObject(with: jsonData) as? [String: String] {
            return dictionary
        }
        return [:]
    }
}

public protocol ReservationFirstCopyService: Sendable {
    func firstCopyReservation(with input: ReservationInputForm) -> AsyncThrowingStream<FirstCopyResponseModel, Error>
}

public enum ReservationFirstCopyError: Error {
    case firstCopyError(String?)
}

public struct ReservationFirstCopyImplService: ReservationFirstCopyService {
    let restSync: RestAsync
    var apiPath: String {
        "/firstcopy/resv"
    }
    
    public init(restSync: RestAsync) {
        self.restSync = restSync
    }

    public func firstCopyReservation(with input: ReservationInputForm) -> AsyncThrowingStream<FirstCopyResponseModel, Error> {
        AsyncThrowingStream { continuation in
            Task {
                let result: Result<FirstCopyResponseModel, EAPIError> = await restSync.requestSecurity(method: .POST, path: apiPath, params: nil, body: input.firstCopyPostBody)

                switch result {
                case .success(let copyModel):
                    continuation.yield(copyModel)

                case .failure(let apiError):
                    if case let .httpError(_, data) = apiError,
                       let errorData: Data = data {
                        do {
                            let response = try JSONDecoder().decode(FirstCopyResponseModel.self, from: errorData)
                            continuation.finish(throwing: ReservationFirstCopyError.firstCopyError(""))
                        } catch let error {
                            continuation.finish(throwing: EAPIError.decodingFailed(error))
                        }
                    } else {
                        continuation.finish(throwing: apiError)
                    }
                }
                continuation.finish()
            }
        }
    }
}
