//
//  GuestDataService.swift
//  UXL
//
//  Created by Paul Kim on 12/18/24.
//

import Foundation

/// 1. If an internally managed AsyncStream/Continuation pair is used as a never-ending data stream, enclosing Tasks of the AsyncStream will live indefinitely
/// unless the task (or any ancestor task) is cancelled.
/// 2. I usually see AsyncStream used as a result type and this is how I've mostly used them.

//
//public actor ApolloCredential {
//    let customerId: String
//    let alternateCustomerId: String
//    
//    var accessToken: String
//    var refreshToken: String
//    var idToken: String
//    
//    
//}

//
//public extension ApolloGQLService {
//    
//    func guestSignIn(username: String, password: String) -> AsyncThrowingStream<GuestDataState, Error> {
//        AsyncThrowingStream { continuation in
//            Task {
//                do {
//                    // yield signing-in state
//                    
//                    let input = UXLGraph.SignInUserInput(
//                        userName: username,
//                        password: password,
//                        responseType: "code",
//                        scope: "READ_CONSUMERS WRITE_CONSUMERS READ_LOCATIONS WRITE_TRIPS READ_TRIPS READ_STAYS WRITE_STAYS admin:READ_OTP admin:WRITE_OTP admin:AUTHENTICATE_PHONE MANAGE_ACCT_AUTH_E INVOKE_GRAPH_QRY_B",
//                        state: "currently unused by Android client",
//                        grantType: "authorization_code",
//                        deviceInformation: UUID().uuidString
//                    )
//                    
//                    let response = try await fetch(query: UXLGraph.DragonSignInUserQuery(input: input))
//                    print(response)
//                    
//                    guard let userDataResponse = response.data?.signInUser?.asAuthenticatedUser,
//                          let alternateCustomerId = userDataResponse.alternateCustomerId,
//                          let customerId = userDataResponse.customerId,
//                          let accessToken = userDataResponse.accessToken,
//                          let idToken = userDataResponse.accessToken,
//                          let refreshToken = userDataResponse.refreshToken else {
//                        throw GraphQLServiceError.responseDataMissing
//                    }
//                    
//                    _ = try await authManager.storeCredentials(customerId: customerId, alternateCustomerId: alternateCustomerId, accessToken: accessToken, idToken: idToken, refreshToken: refreshToken)
//                    continuation.yield(.authenticated)
//                    
////                    let guestInfo = try await guestInformation(customerId: customerId)
////                    continuation.yield(.signedIn(guest: guestInfo))
//                    
//                    continuation.finish()
//                } catch {
//                    continuation.finish(throwing: error)
//                }
//            }
//        }
//    }
//    
//    func guestSignOut() -> AsyncThrowingStream<GuestDataState, Error> {
//        AsyncThrowingStream { continuation in
//            Task {
//                do {
//                    // yield signing-out state
//                    try await authManager.clearCredentials()
//                    continuation.yield(.signedOut)
//                    continuation.finish()
//                } catch {
//                    continuation.finish(throwing: error)
//                }
//            }
//        }
//    }
//    
//    func guestNewEnrollment(enrollmentInfo: EnrollmentInformation) -> AsyncThrowingStream<GuestDataState, Error> {
//        AsyncThrowingStream { continuation in
//            Task {
//                do {
//                    continuation.yield(.enrolling)
//                    
//                    let input = enrollmentInfo.buildEnrollmentInput()
//                    let response = try await perform(mutation: UXLGraph.DragonEnrollGuestMutation(input: input))
//                    
//                    guard let userDataResponse = response?.data?.enrollCustomerInline?.asEnrollCustomerInlineSuccessResponse,
//                          let alternateCustomerId = userDataResponse.customer?.id,
//                          let customerId = userDataResponse.rewardsNumber,
//                          let accessToken = userDataResponse.accessToken,
//                          let idToken = userDataResponse.idToken,
//                          let refreshToken = userDataResponse.refreshToken else {
//                        throw GraphQLServiceError.responseDataMissing
//                    }
//                    
//                    _ = try await authManager.storeCredentials(customerId: customerId, alternateCustomerId: alternateCustomerId, accessToken: accessToken, idToken: idToken, refreshToken: refreshToken)
//                    continuation.yield(.authenticated)
//                    
//                    let guestInfo = try await guestInformation(with: alternateCustomerId)
//                    continuation.yield(.signedIn(guest: guestInfo))
//                    
//                    continuation.finish()
//                } catch {
//                    continuation.finish(throwing: error)
//                }
//            }
//        }
//    }
//    
//    func guestInformation(with alternateCustomerId: String) async throws -> GuestData {
//        let response = try await fetch(query: UXLGraph.DragonGuestInformationQuery(id: alternateCustomerId))
//        
//        guard let userDataResponse = response.data?.customer,
//              let customerId = userDataResponse.id else {
//            throw GraphQLServiceError.responseDataMissing
//        }
//        
//        // TODO: get current guest information for altcustomerid
//        return UXLGuest(customerId: customerId, altCustomerId: "")
//    }
//    
//}
//
//
///// 3. An alternative implementation if we want actor isolation of related states and separate from networking layer.
///// 4. Also, don't need to deal with the headache of Sendable-ity
//public actor GuestDataService {
//    private let gqlService: GraphQLProvider
//    private let authManager: AuthManager
//    var guestDataState: GuestDataState = .signedOut
////    var guestDataChannel: AsyncChannel<GuestDataState>
//    
//    init(gqlService: GraphQLProvider, authManager: AuthManager) {
//        self.gqlService = gqlService
//        self.authManager = authManager
//    }
//    
//    /// 5.  Returns an AsyncStream that's scoped to the operation.
//    func guestSignIn(userName: String, password: String) -> AsyncThrowingStream<GuestDataState, Error> {
//        AsyncThrowingStream { continuation in
//            Task {
//                do {
//                    // query request
//                    // update creds
//                    // yield states
//                    continuation.finish()
//                } catch {
//                    continuation.finish(throwing: error)
//                }
//            }
//        }
//    }
//    
//    /// 6. Alternative, we can use async functions to prevent concurrent calls to the same method and ensure sequential execution.
//    func guestSignIn(userName: String, password: String) async throws {
//        // for try await state in guestSignIn(userName: userName, password: password) {
//        //     await guestDataChannel.send(state)
//        // }
//    }
//    
//    func guestSignOut() -> AsyncThrowingStream<GuestDataState, Error> {
//        AsyncThrowingStream { continuation in
//            Task {
//                do {
//                    // clear creds
//                    // yield states
//                    continuation.finish()
//                } catch {
//                    continuation.finish(throwing: error)
//                }
//            }
//        }
//    }
//    
//    private func guestInformation(customerId: String) async throws -> GuestData {
//        fatalError()
//        // fetch guest info from gql service
//    }
//    
//}

