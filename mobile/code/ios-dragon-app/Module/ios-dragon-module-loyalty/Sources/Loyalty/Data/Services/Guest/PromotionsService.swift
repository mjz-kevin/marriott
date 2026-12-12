//
//  PromotionsService.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/29.
//

import Common
import UXL
import Foundation

// MARK: - Promotions Service
protocol PromotionsService: Sendable {
    func retrievePromotions() -> AsyncThrowingStream<[GuestPromotion], Error>
    func registerPromotions(for promotion: GuestPromotion) -> AsyncThrowingStream<Data, Error>
}

enum PromotionsError: Error {
    case registerMessageError(String?)
}

struct GuestPromotionsService: PromotionsService {
    let restSync: RestAsync
    let altCustomerId: String
    var apiPath: String {
        "/v2/consumers/\(altCustomerId)/promotions"
    }

    func retrievePromotions() -> AsyncThrowingStream<[GuestPromotion], Error> {
        AsyncThrowingStream { continuation in
            Task {
                let queryParams = [
                    "include": "promotions.descriptions,promotions.media,promotions.offers.descriptions"
                ]

                let result: Result<GuestPromotionsResponse, EAPIError> = await restSync.request(method: .GET, path: apiPath, params: queryParams)

                switch result {
                case .success(let paymentResponse):
                    continuation.yield(paymentResponse.guestPromotions ?? [])

                case .failure(let apiError):
                    continuation.finish(throwing: apiError)
                }
                continuation.finish()
            }
        }
    }

    func registerPromotions(for promotion: GuestPromotion) -> AsyncThrowingStream<Data, any Error> {
        AsyncThrowingStream { continuation in
            Task {
                let bodyParams = [
                    "promotions": [["id": promotion.id]]
                ]
                let result: Result<Data, EAPIError> = await restSync.request(method: .POST, path: apiPath, params: nil, body: bodyParams)

                switch result {
                case .success(let paymentResponseData):
                    continuation.yield(paymentResponseData)

                case .failure(let apiError):
                    if case let .httpError(_, data) = apiError,
                       let errorData: Data = data {
                        do {
                            let response = try JSONDecoder().decode(GuestPromotionsResponse.self, from: errorData)
                            continuation.finish(throwing: PromotionsError.registerMessageError(response.displayedMessage))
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
