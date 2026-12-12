//
//  UXLGuestService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/29/25.
//


import Foundation
import UXL
import Common
import Apollo
import Common

struct UXLGuestService: GuestService, ApolloWithFetcher {
    var altCustomerId: String?
    let apolloFetcher: ApolloAsync
    
    init(altCustomerId: String?, fetcher: ApolloAsync) {
        self.altCustomerId = altCustomerId
        self.apolloFetcher = fetcher
    }
    
    func guestProfile() -> any AsyncSequence<GuestInformation, any Error> {
        guard let altCustomerId else {
            return AsyncThrowingStream {
                $0.finish(throwing: GuestServiceError.noAltCustomerId)
            }
        }
        
        let currentYear = Calendar.current.component(.year, from: Date())
        let query = LoyaltyUXLGraph.IOSChinaGuestProfileQuery(customerId: altCustomerId, startYear: GraphQLNullable(integerLiteral: Int32(currentYear - 1)), endYear: GraphQLNullable(integerLiteral: Int32(currentYear)))
        
        do {
            return try apolloFetcher.fetchStream(query: query)
                .map {
                    guard let customer = $0.data?.customer,
                          let guestProfile = $0.data?.mapGuestProfile(),
                          let loyaltyInfo = $0.data?.mapLoyaltyInformation(),
                          let contactInformation = customer.mapContactInformation()
                    else {
                        return GuestInformation(altCustomerId: "", loyaltyInformation: .sample, guestProfile: .sample, contactInformation: .sample, subscriptions: [.sample], communicationOptions: [])
                    }
                    
                    return GuestInformation(altCustomerId: altCustomerId,
                                            loyaltyInformation: loyaltyInfo,
                                            guestProfile: guestProfile,
                                            contactInformation: contactInformation,
                                            subscriptions: customer.mapSubscription(),
                                            communicationOptions: customer.mapCommunicationOptions()
                    )

                }
        } catch {
            return AsyncThrowingStream { $0.finish(throwing: error)}
        }
    }
    
    func guestQRCodeStream() -> any AsyncSequence<String, any Error> {
        guard let altCustomerId else {
            return AsyncThrowingStream {
                $0.finish(throwing: GuestServiceError.noAltCustomerId)
            }
        }

        let query = LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery(customerId: altCustomerId,
                                                           deviceId: .some(BaseFoundation.deviceIdentifier))
        
        do {
            return try fetchStream(query: query)
                .compactMap { $0.data?.customer.qrCode }
                .map(\.qrCodeString)
        } catch {
            return AsyncThrowingStream { $0.finish(throwing: error)}
        }
        
    }
    
    func guestAccountActivity() -> any AsyncSequence<AccountActivityResponse, any Error> {
        guard let altCustomerId else {
            return AsyncThrowingStream {
                $0.finish(throwing: GuestServiceError.noAltCustomerId)
            }
        }
        
        let query = LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery(customerId: altCustomerId,
                                                                    sort: "-postDate,-startDate",
                                                                    numberOfMonths: 12)
        
        do {
            return try fetchStream(query: query)
                .compactMap { _ in
                    return AccountActivityResponse(activities: [])
                }
        } catch {
            return AsyncThrowingStream { $0.finish(throwing: error)}
        }
    }
}


