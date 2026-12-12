import Testing
import Foundation
@testable import MarriottMobileKey
import UXL 
import Apollo
import Common
@preconcurrency import TRFramework

enum KeyError: Error {
    case notInitialized
    case authCodeBad
    case noLSN
}

@Suite("Playground")
struct MobileKeyServiceTests {
    
    let apolloService: ApolloGQLService
    
    init() throws {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = UXLCredentialManager()
        apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
    }

    @Test("Service Playground")
    func servicePlaygroundTests() async throws {
        print("Sample")
        let credentialCodable = try  #require(await TestAccounts.gamifu.login(with: apolloService))
        let customerId = credentialCodable.alternateCustomerId
        
        let deviceId = BaseFoundation.deviceIdentifier
        let propertyCode = "CAEFN"
        let arrivalDate = "2025-12-10".parsedDate
        
        let registrationStatus = "Registered"
        let confirmationNumber = "80008584"
//        let propertyCode = "WASSV"
        
        let input = MobileKeyUXLGraph.HotelOpsDeviceRegistrationTokenInput(
            deviceId: deviceId,
            vendors: [ .case(.onity) ],
            propertyCode: propertyCode,
            source: .case(.mobile)
        )
        
        let query = MobileKeyUXLGraph.IOSChinaMobileKeyDeviceRegistrationTokenQuery(input: input)
        let result = try await apolloService.fetch(query: query, cachePolicy: .networkOnly)
        let token = try #require(result.data?.hotelOperations.guestServices.deviceRegistrationToken.asHotelOpsDeviceRegistrationToken?.vendorRegistrationTokens?.first)
        print("Result: \(token)")
        
        let tokenString = try #require(token.token)
        
        let error = await MainActor.run {
            return TRFramework.initWithPassword(OnityConstants.kOnityGlobalDevicePin, options: [:])
        }
        
        #expect(error == nil, "Failed to initialize TRFramework")
        
        
        let lsn: String = try await withUnsafeThrowingContinuation { continuation in
            guard let framework = TRFramework.shared() else {
                continuation.resume(throwing: KeyError.notInitialized)
                return
            }
            framework.setAuthorizationCode(tokenString,
                                           syncUrl: OnityConstants.kOnitySyncDnsUrl,
                                           pinCode: OnityConstants.kOnityGlobalDevicePin) { error in
                guard error == nil else {
                    print("Error: \(error?.localizedDescription)")
                    continuation.resume(throwing: KeyError.authCodeBad)
                    return
                }
                
                guard let lsn = framework.localDeviceSerialNumber() else {
                    continuation.resume(throwing: KeyError.noLSN)
                    return
                }
                
                continuation.resume(returning: lsn)
            }
        }
        
        
        print("Got Here: \(lsn)")
        
//        let activeStayInput = MobileKeyUXLGraph.HotelOpsActiveStayReservationInput.init(
//            confirmationNumber: confirmationNumber,
//            propertyCode: propertyCode,
//            arrivalDate: arrivalDate)
//        
//        let vendorType = GraphQLEnum<HotelOpsDigitalKeyVendorType>.case(.onity)
//        let vendorVersion = ""
//        
//        let vendorInput = MobileKeyUXLGraph.HotelOpsDigitalAccessVendorInput.init(name: vendorType, sdkVersion: vendorVersion)
//        
//        let deviceInput = MobileKeyUXLGraph.HotelOpsDeviceInput.init(
//            id: deviceId,
//            detail: .systemDetails,
//            app: .appDetails)
//        
//        
//        let profileInput = MobileKeyUXLGraph.HotelOpsProfileInput.init(id: customerId)
//        
//        let registrationInput = MobileKeyUXLGraph.HotelOpsConfirmRegistrationStatusInput.init(isDeviceRegistered: true, type: .case(.is), status: .init(status: registrationStatus))
//        
//            
//        
//            
//        let confirmDeviceInput = MobileKeyUXLGraph.HotelOpsConfirmDeviceRegistrationInput(
//            reservation: activeStayInput,
//            vendor: vendorInput,
//            device: deviceInput,
//            customer: profileInput,
//            registration: registrationInput,
//            source: .case(.mobile)
//        )
//        
//        let confirmDeviceRegistration = MobileKeyUXLGraph.IOSChinaMobileKeyConfirmDeviceRegistrationMutation(input: confirmInput)
//        
        
        
    }

}

enum TestAccounts: String {
    case member
    case gamifu
    case silverElite
    case goldElite
    case platinumElite
    case titaniumElite
    case ambassadorElite
    
    
    var user: String {
        switch self {
        case .member: return "jmken093@marriott.com"
        case .gamifu: return "john15@gamifu.com"
        case .silverElite: return "522021080"
        case .goldElite: return "525860336"
        case .platinumElite: return "523301614"
        case .titaniumElite: return "525235638"
        case .ambassadorElite: return "526964228"
        }
    }
    
    var pass: String {
        switch self {
        case .member: return "Secret1###"
        case .gamifu: return "TestPass1!"
        case .silverElite: return "Marriott#1"
        case .goldElite: return "Marriott#1"
        case .platinumElite: return "Marriott#1"
        case .titaniumElite: return "Marriott#1"
        case .ambassadorElite: return "Marriott@123"
        }
    }
    
    func login(with apolloService: ApolloGQLService) async throws -> CredentialCodable? {
        let signInResult = try await apolloService.guestSignIn(userName: user, password: pass)
        if case .authenticatedUser(let credentialCodable) = signInResult {
            return credentialCodable
        }
        
        return nil
    }
}

extension MobileKeyUXLGraph.HotelOpsDeviceDetailInput {
    static var systemDetails: Self {
        .init(
            type: "iOS",
            operatingSystem: .some(.case(.ios)),
            osVersion: .some(UIDevice.current.systemVersion)
        )
    }
}

extension MobileKeyUXLGraph.HotelOpsApplicationInput {
    static var appDetails: Self {
        .init(
            name: .some("Mobile Key China"),
            version: .some("1.0"),
//            status: .case()
        )
    }
}

//public init(
//  name: GraphQLNullable<String> = nil,
//  version: GraphQLNullable<String> = nil,
//  status: GraphQLNullable<GraphQLEnum<HotelOpsApplicationStatus>> = nil
//)

//public init(
//  type: GraphQLNullable<String> = nil,
//  operatingSystem: GraphQLNullable<GraphQLEnum<HotelOpsDeviceOsType>> = nil,
//  osVersion: GraphQLNullable<String> = nil
//) {
