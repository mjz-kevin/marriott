//
//  ServicePlaygroundTests.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/13/25.
//

import Testing
@testable import Loyalty
import UXL
import Apollo

@Suite("Playground", .disabled("These tests are used to run against TST1 environment"))
struct ServicePlayground {
    
    let apolloService: ApolloGQLService
    
    init() throws {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = UXLCredentialManager()
        apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
    }
    
    
    @Test("Service Playground")
    func servicePlaygroundTests() async throws {
        let credentialCodable = try  #require(await TestAccounts.ambassadorElite.login(with: apolloService))
        let customerId = credentialCodable.alternateCustomerId
        let query = LoyaltyUXLGraph.DragonGuestBasicInformationQuery(customerId: customerId)
        let result = try await apolloService.fetch(query: query)
        
        print("Result: \(result)")
        
    }
    
    @Test("Service Playground Wishlist Query")
    func servicePlaygroundWishlistTest() async throws {
        let credentialCodable = try #require(await TestAccounts.member.login(with: apolloService))
        let customerId = credentialCodable.alternateCustomerId
        
        let query = LoyaltyUXLGraph.DragonGuestWishlistsQuery(customerId: customerId)
        
        let result = try await apolloService.fetch(query: query)
        
        print("Result: \(result)")
    }
    
    @Test("Service Playground Mutate Guest Profile")
    func servicePlaygroundGuestProfileMutationTest() async throws {
        let credentialCodable = try #require(await TestAccounts.member.login(with: apolloService))
        
        let customerId = credentialCodable.alternateCustomerId
        
        let string = "revision token"
        
        
//        let customerInput = LoyaltyUXLGraph.
//        
//        LoyaltyUXLGraph.CustomerContactInformationInput(addresses: [
//            
//        ], emails: [
//            
//        ], phones: [
//            
//        ])
//        
//        let mutation = LoyaltyUXLGraph.DragonMutateGuestProfileMutation(input: .init(id: customerId, revisionToken: string, contactInformation: .some())))
    }
    
    @Test("Service Playground Wishlist Mutation")
    func servicePlaygroundWishlistMutationTest() async throws {
        let credentialCodable = try #require(await TestAccounts.member.login(with: apolloService))
        let customerId = credentialCodable.alternateCustomerId
        
        let data: [String: GraphQLOperationVariableValue] = [
            "name": "BustedWishlist Updated"
          ]
        
        let wishlistData = InputDict(data)
            
        let wishlists: [LoyaltyUXLGraph.CustomerWishlistInput] = [
            .init(wishlistData)
        ]
        
        
//          {
//            "endDate": "2025-05-08T00:16:47.135+0000",
//            "id": "04A4D6CB-8877-4F96-A6CC-1DC7DCD2EE9F",
//            "numberOfGuests": 1,
//            "startDate": "2025-05-08T00:16:47.135+0000",
//            "numberOfRooms": 1,
//            "properties": [
//              "HNLMC",
//              "MCOGV",
//              "NYCLX"
//            ],
//            "name": "Honolulu, HI"
//          }
        
        let mutation = LoyaltyUXLGraph.DragonMutateGuestWishlistsMutation(input: .init(customerId: customerId, wishlists: wishlists))
        
        let result = try await apolloService.perform(mutation: mutation)
        
        print("Result: \(result)")
    }
    
    
    @Test("Service Playground Activity")
    func servicePlaygroundActivityTests() async throws {
        let credentialCodable = try #require(await TestAccounts.silverElite.login(with: apolloService))
        let customerId = credentialCodable.alternateCustomerId
        
        let query = LoyaltyUXLGraph.DragonGuestAccountActivityQuery(customerId: customerId, sort: "-postDate,-startDate", numberOfMonths: 12)
        
        let result = try await apolloService.fetch(query: query)
        
        guard let data = result.data, let accountActivity = data.customer.loyaltyInformation?.accountActivity else { return }
        
        
        accountActivity.edges.forEach { edge in
            print("Edge: ")
            
            if let accountActivity = edge?.node?.asLoyaltyAccountActivity {
                print("\t - Account Activity: \(accountActivity)")
            } else if let awardActivity = edge?.node?.asLoyaltyAccountAwardActivity {
                print("\t - Award Activity: \(awardActivity)")
            }
        }
        
    }
    
    @Test("Service Playground QR Code")
    func servicePlaygroundQRCodeTestsTests() async throws {
        let credentialCodable = try #require(await TestAccounts.silverElite.login(with: apolloService))
        
        let uxlService = UXLService(apolloService: apolloService)

        let qrCodeString = try await uxlService.guestQRCode(altCustomerId: credentialCodable.alternateCustomerId)
        
        #expect(qrCodeString != nil)
    }
    
    @Test("Service Playground Profile")
    func servicePlaygroundGuestProfile() async throws {
        let credentialCodable = try #require(await TestAccounts.silverElite.login(with: apolloService))
        
        let uxlService = UXLService(apolloService: apolloService)
        
        let guestInfo = try await uxlService.guestProfile(altCustomerId: credentialCodable.alternateCustomerId)
        
        #expect(guestInfo?.guestProfile.surname == "CUEVAS")
        #expect(guestInfo?.guestProfile.givenName == "SULLIVAN")
        
        #expect(guestInfo?.contactInformation.addresses.first?.city == "NEW YORK")
        #expect(guestInfo?.contactInformation.emails.first?.address == "SULLIVAN_C@YOPMAIL.COM")
        #expect(guestInfo?.contactInformation.phones.first?.number == "1234567890")
        #expect(guestInfo?.contactInformation.phones.first?.countryCode == "US")
        
        #expect(guestInfo?.loyaltyInformation.rewards.number == "522021080")
        #expect(guestInfo?.loyaltyInformation.rewards.currencyCode == "HP")
        #expect(guestInfo?.loyaltyInformation.rewards.currentPointsBalance == 99930999)
        #expect(guestInfo?.loyaltyInformation.rewards.loyaltyTier == .silver)
        #expect(guestInfo?.loyaltyInformation.rewards.loyaltyTierLevelType == .SILVER_ACHIEVER_MEMBER)
    }

    
    @Test("Service Playground Relationships and Programs")
    func servicePlaygroundRelationshipsAndPartnerships() async throws {
        let credentialCodable = try #require(await TestAccounts.ambassadorElite.login(with: apolloService))
        
        let uxlService = UXLService(apolloService: apolloService)
        
        let programPartners = try #require(await uxlService.guestPartnershipsAndRelationships(altCustomerId: credentialCodable.altCustomerId))
        
        #expect(programPartners != nil)
        
        #expect(programPartners.airlines.isEmpty)
        #expect(programPartners.associations.first?.code == "AM")
        #expect(programPartners.associations.first?.codeDescription == "AMBASSADOR")
        
        #expect(programPartners.coBrands.isEmpty)
        
        
        #expect(programPartners.relationships.first?.relationshipTypeCode == "UBER")
        #expect(programPartners.relationships.first?.relationshipId == "2c73aa44-992d-4ef0-974b-cff21af4b75c.UBER")
    }
    
   @Test("Service Playground Get Stay Features")
    func servicePlaygroundGetStayFeatures() async throws {
        let uxlService = UXLService(apolloService: apolloService)
        
        let lookups = try #require(await uxlService.lookupStayFeatures())
        
        #expect(lookups.first?.id == .activityOptionsGpc8)
        #expect(lookups.count == 24)
        
        print("Lookup Data: \(lookups)") 
    }
    
    
    @Test("Service Playground Get Stay Features By Group")
    func servicePlaygroundGetGuestStayFeatures() async throws {
        let credentialCodable = try #require(await TestAccounts.member.login(with: apolloService))
        
        let uxlService = UXLService(apolloService: apolloService)
        
        let guestStayPreferences = try #require(await uxlService.guestStayPreferences(altCustomerId: credentialCodable.alternateCustomerId))
        
        #expect(guestStayPreferences != nil)
        
        print(guestStayPreferences)
    }
    
    
    @Test("Lookup, then Get, Than Modify")
    func servicePlaygroundForGolf() async throws {
        let credentialCodable = try #require(await TestAccounts.member.login(with: apolloService))
        let altCustomerId = credentialCodable.alternateCustomerId
        let uxlService = UXLService(apolloService: apolloService)
        
        let lookups = try #require(await uxlService.lookupStayFeatures())
        
        let guestStayPreferences = try #require(await uxlService.guestStayPreferences(altCustomerId: altCustomerId))
        
        let featureGroup = PreferenceFeatureGroup.golf
        
        let preference = guestStayPreferences.first { preference in
            preference.code.lowercased() == featureGroup.lovCode.lowercased()
        }
        
        #expect(preference?.value == "ENTHU")
        
        print("Current Featured Group: \(featureGroup.title) - Value: \(preference?.value ?? "None")")
        // Let's check what the feature value for the group golf is...
        
        
        let relatedLookups = lookups.filter { lookup in
            let types = featureGroup.lookupType
            return types.contains { lookup.id == $0 }
        }
        
        let selectOptionEndpoint = featureGroup.lookupLabel
        let lookupOptions = relatedLookups.filter { selectOptionEndpoint.lowercased() == $0.label.lowercased()}
        
        
        
        let options = lookupOptions.flatMap { $0.lookupItems }
        
        print("Options: \(options)")
        
        if let optionSelectedCode = options.first?.code {
            let lovFeature: LoyaltyUXLGraph.CustomerFeaturesInput = .init(value: optionSelectedCode, code: .case(.golfLov))
            let descFeature: LoyaltyUXLGraph.CustomerFeaturesInput = .init(value: optionSelectedCode, code: .case(.golfDesc))
            
            let input: LoyaltyUXLGraph.AddCustomerFeaturesInput = .init(
                customerId: altCustomerId,
                customerFeatures: [
                    lovFeature,
                    descFeature
                ])
            
//            let updateStayPreferences = LoyaltyUXLGraph.
//            
//            let mutationResult = try #require(await apolloService.perform(mutation: updateStayPreferences))
//            
//            #expect(mutationResult != nil)
//            print("Mutation Result: \(mutationResult)")
        }
    }
    
    
     
    
    
    
    
    func signInCodable(from signInResult: SignInResult) -> CredentialCodable? {
        if case .authenticatedUser(let credentialCodable) = signInResult {
            return credentialCodable
        }
        
        return nil
    }
}

struct LookupType {
    var id: UXLGraph.LookupType
    var label: String
    var lookupItems: [LookupItem]
}

struct LookupValue {
    var enumCode: String
    var code: String
    var label: String
}



enum TestAccounts: String {
    case member
    case silverElite
    case goldElite
    case platinumElite
    case titaniumElite
    case ambassadorElite
    
    
    var user: String {
        switch self {
        case .member: return "jmken093@marriott.com"
        case .silverElite: return "522021080"
        case .goldElite: return "525860336"
        case .platinumElite: return "523301614"
        case .titaniumElite: return "525235638"
        case .ambassadorElite: return "526964228"
        }
    }
    
    var pass: String {
        switch self {
        case .member: return "Secret1#"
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

