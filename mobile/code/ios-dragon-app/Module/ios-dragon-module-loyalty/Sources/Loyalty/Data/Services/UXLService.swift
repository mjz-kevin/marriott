//
//  UXLService.swift
//  Loyalty
//
//  Created by Alan Downs on 11/25/24.
//

import Foundation
import Common
@preconcurrency import UXL
import Apollo
import Common

extension UXLGraph.IOSChinaLookupsByTypeQuery: @retroactive BasicAuthOnlyOperation { }

protocol LoyaltyService: Sendable {
    func countriesLookup() async throws -> [String]
    func lookups(by lookupTypes: [UXLGraph.LookupType]) async throws -> [LookupGroup]
}

protocol GuestLookupService: Sendable {
    func guestProfile(altCustomerId: String) async throws -> GuestInformation?
    func guestQRCode(altCustomerId: String) async throws -> String?
    func guestWallet(altCustomerId: String) async throws -> [String]
}

public enum UXLError: Error {
    case httpError(statusCode: Int, errorMessage: String?)
    case badServer(String?)
    case unknown
}

enum LoyaltyUXLConstants {
    static let chineseCountryCode: String = "CN"
    static let homePhoneTypeCode: String = "HT"
    static let mobilePhoneTypeCode: String = "MT"
    static let businessPhoneTypeCode: String = "BT"
    static let addressLine1PlaceHolder: String = "please complete"
}

final class UXLService: LoyaltyService, Sendable {
    let apolloFetcher: ApolloAsync
    
    init(apolloService: FetcherAsync) {
        self.apolloFetcher = apolloService
    }
    
    func countriesLookup() async throws -> [String] {
        let lookupTypes: [GraphQLEnum<UXLGraph.LookupType>] = [.case(.countries)]
       
        let query = UXLGraph.IOSChinaLookupsByTypeQuery(types: lookupTypes)
        
        let result = try await fetch(query: query, cachePolicy: .cacheFirst)
        
        let lookupsByTypes = result.data?.lookupsByTypes
        
        if let lookupsByTypes {
            let lookups = lookupsByTypes.compactMap(\.?.lookups)
            let _ = lookups.flatMap { String($0.description) }
            
        }
        
        return []
    }
    
    func guestSignOut() async {
        guard let apolloFetcher = apolloFetcher as? ApolloGQLService else { return }
        
        await apolloFetcher.guestSignOut()
    }
    
   func lookups(by lookupTypes: [UXLGraph.LookupType]) async throws -> [LookupGroup] {
        let lookups: [GraphQLEnum<UXLGraph.LookupType>] = lookupTypes.map { .case($0) }
        let query = UXLGraph.IOSChinaLookupsByTypeQuery(types: lookups)
        
        let result = try await fetch(query: query, cachePolicy: .cacheFirst)
        guard let lookupsByTypesData = result.data?.lookupsByTypes else { return [] }
            
        let lookupsMapped = zip(lookupTypes, lookupsByTypesData).compactMap { typeId, lookupData in
           lookupData?.mapType(for: typeId)
        }

        return lookupsMapped
    }

    func lookupRewardsProgram() async throws -> [LookupGroup] {
        let lookupTypes: [LookupType] = [
            .rewardsCurrencyTypes,
            .airlinePartnerProgramsTypes
        ]
        
        return try await lookups(by: lookupTypes)
    }
    
    
    func lookupStayFeatures() async throws -> [LookupGroup] {
        let lookupTypes: [LookupType] = [
            .activityOptionsGpc8,
            .fitnessOptionsGpc8,
            .foodPreferencesOptionsGpc8,
            .dietaryAlertsGpc8,
            .beverageAlcoholOptionsGpc8,
            .beverageNonAlcoholOptionsGpc8,
            .folioOptions,
            .golfInterestOptionsGpc8,
            .spaOptionsGpc8,
            .contactOptions,
            .contactTimeOptions,
            .industryOccupationList,
            .musicOptions,
            .petOptionsList,
            .petTypeList,
            .otherEvents,
            .sportsList,
            .pillowTypes,
            .roomAmenityTypes,
            .roomAttributeAccessibilityTypes,
            .roomAttributeLocationTypes,
            .roomAttributeBedTypes,
            .roomAttributeSmokingTypes,
            .roomPreferencePriorityTypes
        ]
        
        return try await lookups(by: lookupTypes)
    }
    
}

extension UXLService: ApolloWithFetcher {}

extension UXLService: GuestLookupService {
    func guestProfileStream(altCustomerId: String, isAfterLogin: Bool = false) async throws -> GuestInformation? {
        var information: GuestInformation? = nil
        do {
            let currentYear = Calendar.current.component(.year, from: Date())
            let query = LoyaltyUXLGraph.IOSChinaGuestProfileQuery(customerId: altCustomerId,
                                                                  startYear: GraphQLNullable(integerLiteral: Int32.IntegerLiteralType(currentYear - 1)),
                                                                  endYear: GraphQLNullable(integerLiteral: Int32.IntegerLiteralType(currentYear)))
            let sequence = try fetchStream(query: query, fetchBehavior: .NetworkFirst)
            
            for try await profileResult in sequence {
                if let guestProfile = profileResult.data?.mapGuestProfile(),
                   let contactInformation = profileResult.data?.customer.mapContactInformation(),
                   let loyaltyInformation = profileResult.data?.mapLoyaltyInformation(),
                   let subscriptions = profileResult.data?.customer.mapSubscription(),
                   let communicationOptions = profileResult.data?.customer.mapCommunicationOptions() {
                    information = GuestInformation(
                        altCustomerId: altCustomerId,
                        loyaltyInformation: loyaltyInformation,
                        guestProfile: guestProfile,
                        contactInformation: contactInformation,
                        subscriptions: subscriptions,
                        communicationOptions: communicationOptions
                    )
                    information?.saveGuestInformation()
                } else {
                    if let cachedInformation = GuestInformation.cachedGuestInformation(for: altCustomerId), isAfterLogin {
                        information = cachedInformation
                    } else {
                        var errorMessage: String = "Server Error"
                        if let errors = profileResult.errors,
                           let message = errors.first?.message {
                            errorMessage = message
                        }
                        throw UXLError.badServer(errorMessage)
                    }
                }
            }
        } catch {
            if let cachedInformation = GuestInformation.cachedGuestInformation(for: altCustomerId), isAfterLogin {
                information = cachedInformation
            } else {
                throw UXLError.badServer("Server Error")
            }
        }
        return information
    }

    func guestProfile(altCustomerId: String) async throws -> GuestInformation? {
        let currentYear = Calendar.current.component(.year, from: Date())
        let query = LoyaltyUXLGraph.IOSChinaGuestProfileQuery(customerId: altCustomerId, startYear: GraphQLNullable(integerLiteral: Int32.IntegerLiteralType(currentYear - 1)), endYear: GraphQLNullable(integerLiteral: Int32.IntegerLiteralType(currentYear)))
        print("Guest profile called for: \(altCustomerId)")
        let profileResult = try await fetch(query: query)
        
        
        print("Profile Result: \(profileResult)")
        guard let guestProfile = profileResult.data?.mapGuestProfile(),
              let contactInformation = profileResult.data?.customer.mapContactInformation(),
              let loyaltyInformation = profileResult.data?.mapLoyaltyInformation(),
              let subscriptions = profileResult.data?.customer.mapSubscription(),
              let communicationOptions = profileResult.data?.customer.mapCommunicationOptions()
        else {
            print("Something didn't occur")
            return nil
        }
        
        return GuestInformation(
            altCustomerId: altCustomerId,
            loyaltyInformation: loyaltyInformation,
            guestProfile: guestProfile,
            contactInformation: contactInformation,
            subscriptions: subscriptions,
            communicationOptions: communicationOptions
        )
    }
    
    func guestQRCodeStream(altCustomerId: String) -> any AsyncSequence<String, any Error> {
        let query = LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery(customerId: altCustomerId,
                                                           deviceId: .some(BaseFoundation.deviceIdentifier))
        do {
            let stream = try fetchStream(query: query)
                .compactMap { $0.data?.customer.qrCode }
                .map(\.qrCodeString)
            
            return stream
        } catch {
            return AsyncThrowingStream { $0.finish(throwing: error) }
        }
    }
    

    func guestQRCode(altCustomerId: String) async throws -> String? {
        let query = LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery(customerId: altCustomerId,
                                                           deviceId: .some(BaseFoundation.deviceIdentifier))
        
        let result = try await fetch(query: query)
        guard let qrCode = result.data?.customer.qrCode else { return nil }
        
        let qrCodeString = qrCode.qrCodeString
        
        print("QRCode: \(qrCodeString)")
        return qrCodeString
    }
    

    // We need to turn this into the stream otherwise we're always fetching...
    func guestStayPreferences(altCustomerId: String) async throws -> [FeatureLookup]? {
        typealias StaysFeaturesQuery = LoyaltyUXLGraph.IOSChinaGuestStaysFeaturesQuery
        typealias PreferencesFeature = StaysFeaturesQuery.Data.Customer.FeaturesByGroup.PreferencesFeature
        
        let staysFeaturesQuery = StaysFeaturesQuery(customerId: altCustomerId)
        let roomPreferencesQuery = LoyaltyUXLGraph.IOSChinaGuestRoomPreferencesQuery(customerId: altCustomerId)
        
        let staysFeaturesResult = try await fetch(query: staysFeaturesQuery, cachePolicy: .networkOnly)
        let roomPrefencesResult = try await fetch(query: roomPreferencesQuery, cachePolicy: .networkOnly)
        
        guard let featuresByGroup = staysFeaturesResult.data?.customer.featuresByGroup else { return nil }
        
        let preferences: [PreferencesFeature] = (featuresByGroup.preferencesFeatures ?? []).compactMap { $0 }
        
        let ancillaryFeatures: [FeatureLookup] = preferences.compactMap { fg in
            guard let feature = fg.feature else { return nil }

            guard let code = feature.code, let description = feature.description, let enumCode = feature.enumCode?.rawValue else { return nil }
            
            let featureLookup = FeatureLookup(code: code, description: description, enumCode: enumCode, value: fg.value)
            
            return featureLookup
        }
               
        let nameMap: [String: String] = ["smoking": "Smoking Types", "floor": "Location Types", "pillow": "Pillow Types"]
        
        let roomPreferences: [FeatureLookup] = roomPrefencesResult.data?.customer.preferences?.preferences?.compactMap { pref in
            guard let pref = pref, let category =  nameMap[pref.category?.code ?? ""] ?? pref.category?.code.lowercased() else { return nil }
            return FeatureLookup(code: category, description: pref.description ?? "", enumCode: "", value: pref.id)
        } ?? []
        
        return ancillaryFeatures + roomPreferences
    }
    
    func ambassadorPreferences(altCustomerId: String) async throws -> AmbassadorPreferences {
        let query = LoyaltyUXLGraph.IOSChinaAmbassadorPreferencesQuery(customerId: altCustomerId)
        let preferences = try await fetch(query: query, cachePolicy: .networkOnly)
        
        let lookupGroups = try await self.lookups(by: [.contactOptions, .contactTimeOptions, .sportsList, .musicOptions, .otherEvents, .industryOccupationList, .petTypeList, .petOptionsList])
        
        let features = preferences.data?.customer.featuresByGroup
        
        // Contact (Time) Options
        let selectedContactTimeOptions = features?.ambassadorPreferences?.bestContactTimes?.contactTimes?.compactMap {
            $0?.code
        } ?? []
        let selectedContactOption = [features?.ambassadorPreferences?.contactMethod?.code].compactMap {$0}
        
        // Experiences
        let liveEvents = preferences.data?.customer.featuresByGroup?.experience?.liveEvents
        let selectedSports = liveEvents?.sports?.compactMap{ $0?.code } ?? []
        let selectedMusic = liveEvents?.music?.compactMap{ $0?.code } ?? []
        let selectedOtherEvents = liveEvents?.otherEvents?.compactMap{ $0?.code } ?? []
        
        // Personal Info
        let preferredName = features?.personalInfo?.preferredName?.value
        let selectedIndustryOccupationCode = features?.personalInfo?.industryOccupation?.code
        let partnerName = features?.personalInfo?.partner?.value
        let children = features?.personalInfo?.children?.value?.compactMap { child -> AmbassadorPreferences.Child? in
            guard let name = child?.name else { return nil }
            return AmbassadorPreferences.Child(name: name, age: child?.age)
        } ?? []
        let pets = features?.personalInfo?.pets?.value?.compactMap { pet -> AmbassadorPreferences.Pet? in
            guard let pet else { return nil }
            return AmbassadorPreferences.Pet(name: pet.petName, typeCode: pet.petType?.code, travelWithOwnerCode: pet.travelsWithPet?.code)
        } ?? []
        
        var selectedCodes: [String] = []
        selectedCodes.append(contentsOf: selectedContactTimeOptions)
        selectedCodes.append(contentsOf: selectedContactOption)
        selectedCodes.append(contentsOf: selectedSports)
        selectedCodes.append(contentsOf: selectedMusic)
        selectedCodes.append(contentsOf: selectedOtherEvents)
        if let selectedIndustryOccupationCode {
            selectedCodes.append(selectedIndustryOccupationCode)
        }
        
        let favoriteBusinessBrands = features?.ambassadorPreferences?.favoriteBusinessBrands?.businessBrands?.compactMap {
            $0?.code?.rawValue
        } ?? []
        
        let favoriteLeisureBrands = features?.ambassadorPreferences?.favoriteLeisureBrands?.leisureBrands?.compactMap {
            $0?.code?.rawValue
        } ?? []
        
        return AmbassadorPreferences(
            lookupGroups: lookupGroups,
            selectedCodes: selectedCodes,
            favoriteBusinessBrands: favoriteBusinessBrands,
            favoriteLeisureBrands: favoriteLeisureBrands,
            preferredName: preferredName,
            partnerName: partnerName,
            children: children,
            pets: pets
        )
    }
    
    
    func guestUpdateStayPreferences(altCustomerId: String, featureGroup: PreferenceFeatureGroup, lookupCodes: [String]) async throws -> [FeatureLookup]? {
        typealias PreferencesFeature = LoyaltyUXLGraph.IOSChinaMutateCustomerFeaturesMutation.Data.AddCustomerFeatures.Customer.FeaturesByGroup.PreferencesFeature
        
        var inputCodes: [LoyaltyUXLGraph.CustomerFeaturesInput] = []
        
        if let descCode = featureGroup.descFeatureType {
            inputCodes.append(
                LoyaltyUXLGraph.CustomerFeaturesInput(
                    value: lookupCodes.joined(separator: featureGroup.descDelimiter),
                    code: .case(descCode)
                )
            )
        }
            
        if let lovCode = featureGroup.lovFeatureType {
            inputCodes.append(
                LoyaltyUXLGraph.CustomerFeaturesInput(
                    value: lookupCodes.joined(separator: featureGroup.lovDelimiter),
                    code: .case(lovCode)
                )
            )
        }
        
        let input = LoyaltyUXLGraph.AddCustomerFeaturesInput(customerId: altCustomerId, customerFeatures: inputCodes)
        let mutation = LoyaltyUXLGraph.IOSChinaMutateCustomerFeaturesMutation(input: input)
        
        // This does not update apollo cache (which is kind of crap)
        let result = try await perform(mutation: mutation)
        
        guard let featuresByGroup = result.data?.addCustomerFeatures?.customer?.featuresByGroup else { return nil }
        let preferences: [PreferencesFeature] = (featuresByGroup.preferencesFeatures ?? []).compactMap { $0 }
        let valuesToReturn: [FeatureLookup] = preferences.compactMap { fg in
            guard let feature = fg.feature else { return nil }

            guard let code = feature.code, let description = feature.description, let enumCode = feature.enumCode?.rawValue else { return nil }
            
            let featureLookup = FeatureLookup(code: code, description: description, enumCode: enumCode, value: fg.value)
            
            return featureLookup
        }
        
        return valuesToReturn
    }
    
    func guestUpdateRoomPreferences(altCustomerId: String, revisionToken: String, lookupCodes: [String]) async throws {
        let inputs = lookupCodes.map {
            LoyaltyUXLGraph.CustomerPreferenceInput(id: $0, scope: GraphQLNullable.from(LoyaltyUXLGraph.CustomerPreferenceScopeInput.init(type: GraphQLNullable.from(LoyaltyUXLGraph.LookupInput.init(code: "brand")), value: "MC")))
        }
        
        let input = LoyaltyUXLGraph.UpdateCustomerPreferencesInput(customerId: altCustomerId, revisionToken: revisionToken, preferences: GraphQLNullable.from(inputs))
        let mutation = LoyaltyUXLGraph.IOSChinaMutateRoomPreferencesMutation(input: input)
        
        // This does not update apollo cache (which is kind of crap)
        let result = try await perform(mutation: mutation)

        if let responseStatus = result.data?.updateCustomerPreferences?.status?.first??.asResponseStatus, let statusCode = responseStatus.httpStatus, statusCode >= 400 {
            throw UXLError.httpError(statusCode: statusCode, errorMessage: responseStatus.messages.first?.user?.message)
        }
    }
    
    func guestUpdateLoyaltyRewards(altCustomerId: String, revisionToken: String, currency: String, airlineCode: String?, frequentFlyerNumber: String?) async throws {
        var partnerInput: LoyaltyUXLGraph.RewardsPartnerInput? = nil
        if let airlineCode, let frequentFlyerNumber {
            partnerInput = LoyaltyUXLGraph.RewardsPartnerInput(account: GraphQLNullable.from(frequentFlyerNumber), preferred: GraphQLNullable.from(true), code: GraphQLNullable.from(airlineCode))
        }
        let rewardsInput = LoyaltyUXLGraph.RewardsInput(
            currency: GraphQLNullable.from(currency),
            partners: [partnerInput]
        )
        let input = LoyaltyUXLGraph.UpdateLoyaltyRewardsInput(customerId: altCustomerId, rewards: rewardsInput, revisionToken: revisionToken)
        let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestRewardsProfileMutation(input: input)
        let result = try await perform(mutation: mutation)
        
        if let responseStatus = result.data?.updateLoyaltyRewards.status?.first??.asResponseStatus,
            let statusCode = responseStatus.httpStatus, statusCode >= 400 {
            throw UXLError.httpError(statusCode: statusCode, errorMessage: responseStatus.messages.first?.user?.message)
        }
    }
    
    func updateGender(_ gender: String?, altCustomerId: String, revisionToken: String) async throws {
        var genderInput: GraphQLNullable<GraphQLEnum<LoyaltyUXLGraph.Gender>> = GraphQLNullable.none
        if gender == Gender.MALE.rawValue {
            genderInput = .from(.case(.male))
        } else if gender == Gender.FEMALE.rawValue {
            genderInput = .from(.case(.female))
        }
        
        let mutation = LoyaltyUXLGraph.IOSChinaMutateUserProfileMutation(
            input: .init(
                id: altCustomerId,
                revisionToken: revisionToken,
                profile: .from(.init(gender: genderInput))
            ))
        
        let result = try await perform(mutation: mutation)
        if let profileData = result.data, profileData.updateCustomerProfile == nil,
           let errorsMessage = result.errors?.first?.message {
            throw UXLError.badServer(errorsMessage)
        }
    }
    
    func checkCustomerAuthStatus(with memberId: String) async throws -> (isPhoneAuthEnabled: Bool, isAccountActivated: Bool){
        let query = LoyaltyUXLGraph.IOSChinaCustomerAuthMetadataQuery(rewardNumber: memberId)
        let result = try await fetch(query: query)
        if let message = result.errors?.first?.message {
            throw UXLError.badServer(message)
        }
        guard let metadata = result.data?.customerAuthMetadata else {
            throw UXLError.badServer("No Data")
        }
        
        return (metadata.isMobileAuthEnabled ?? false, metadata.isAccountActivated ?? false)
    }
    
    func updateBirthday(_ birthday: String?, altCustomerId: String, revisionToken: String) async throws {
        let mutation = LoyaltyUXLGraph.IOSChinaMutateUserPersonalInformationMutation(payload: .init(id: altCustomerId, revisionToken: revisionToken, personalInformation: .from(.init(birthday: .from(birthday)))))
        
        try await _ = perform(mutation: mutation)
    }
    
    func updateWeddingAnniversary(_ anniversary: String, altCustomerId: String, revisionToken: String) async throws {
        let inputCode = LoyaltyUXLGraph.CustomerFeaturesInput(
            value: anniversary,
            code: .case(LoyaltyUXLGraph.ConsumerFeatureTypes.weddingAnniversary)
        )
        let input = LoyaltyUXLGraph.AddCustomerFeaturesInput(customerId: altCustomerId, customerFeatures: [inputCode])
        let mutation = LoyaltyUXLGraph.IOSChinaMutateCustomerFeaturesMutation(input: input)
        
        try await _ = perform(mutation: mutation)
    }
    
    func updateContactInformation(_ personalInformation: PersonalInformation, altCustomerId: String, revisionToken: String) async throws {
        let countryCode: String = LoyaltyUXLConstants.chineseCountryCode
        let addresses = [
            LoyaltyUXLGraph.CustomerAddressInput(
                type: .from(.case(.home)),
                address: .from(LoyaltyUXLGraph.CustomerAddressDetailsInput(
                    line1: .from(personalInformation.streetAddress1),
                    line2: .from(personalInformation.streetAddress2),
                    city: personalInformation.city,
                    stateProvince: personalInformation.stateProvince,
                    country: .init(code: personalInformation.country ?? countryCode),
                    postalCode: personalInformation.postalCode
                ))
            )
        ]
        
        let emailAddresses = [LoyaltyUXLGraph.CustomerEmailAddressInput(
            address: .from(personalInformation.email),
            primary: .from(true)
        )]
        
        var phones: [LoyaltyUXLGraph.CustomerPhoneInput] = []
        if let homePhone = personalInformation.phoneHome.formattedChinesePhoneNumber.nilIfBlank() {
            phones += [LoyaltyUXLGraph.CustomerPhoneInput(
                country: .some(.init(code: countryCode)),
                number: .from(homePhone),
                type: .some(.init(code: LoyaltyUXLConstants.homePhoneTypeCode))
            )]
        }
        if let businessPhone = personalInformation.phoneBusiness.formattedChinesePhoneNumber.nilIfBlank() {
            phones += [LoyaltyUXLGraph.CustomerPhoneInput(
                country: .some(.init(code: countryCode)),
                number: .from(businessPhone),
                type: .some(.init(code: LoyaltyUXLConstants.businessPhoneTypeCode))
            )]
        }
        if let mobilePhone = personalInformation.phoneMobile.formattedChinesePhoneNumber.nilIfBlank() {
            phones += [LoyaltyUXLGraph.CustomerPhoneInput(
                country: .some(.init(code: countryCode)),
                number: .from(mobilePhone),
                type: .some(.init(code: LoyaltyUXLConstants.mobilePhoneTypeCode))
            )]
        }
        
        
        let contactInformationInput = LoyaltyUXLGraph.CustomerContactInformationInput(
            addresses: .from(addresses),
            emails: .from(emailAddresses),
            phones: .from(phones)
        )
    
        let input = LoyaltyUXLGraph.HrtUpdateCustomerContactInformationInput(
            id: altCustomerId,
            revisionToken: revisionToken,
            contactInformation: GraphQLNullable(contactInformationInput)
        )
        
        let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestContactInformationMutation(input: input)
        let result = try await perform(mutation: mutation)
        if let error = result.errors?.first {
            throw UXLError.badServer(error.message)
        }
        
        if let updateCustomerContactInformation = result.data?.highRiskTransaction?.updateCustomerContactInformation, updateCustomerContactInformation.isFailure {
            throw UXLError.httpError(statusCode: updateCustomerContactInformation.statusCode ?? 0, errorMessage: updateCustomerContactInformation.displayedErrorMessage)
        }
    }
    
    func guestWallet(altCustomerId: String) async throws -> [String] {
        return []
    }
    
    func guestUserRelationshipInformation(customerId: String) async throws -> UserRelationshipInfo? {
        let query = LoyaltyUXLGraph.IOSChinaUserRelationshipInformationQuery(customerId: customerId)
        let userResults = try await fetch(query: query)
        guard let userPartnerData = userResults.data?.customer.partnerRelationshipConnection,
              let userQualifiedData = userResults.data?.customer.qualifiedRateValidation?.explore else {
            return nil
        }
        let associations: QrvAssociations = .init(
            ritzCarltonClubMemberCode: userPartnerData.associations?.ritzCarltonClubMember?.associationCode,
            franchiseOwnerCode: userPartnerData.associations?.franchiseOwner?.associationCode)
        let residence: QrvResidence = .init(
            relationshipType: userPartnerData.residence?.relationshipType?.rawValue,
            type: userPartnerData.residence?.status?.rawValue
        )
        let userRelationshipFields: UserRelationshipFields = .init(associations: associations, residence: residence)
        let friendOrFamily: QrvExplore = .init(
            exploreDiscountGroup: userQualifiedData.mappingFriendOrFamilyGroup(),
            status: userQualifiedData.friendOrFamily?.asResponseStatus?.mappingStatus()
        )
        let participant: QrvExplore = .init(
            exploreDiscountGroup: userQualifiedData.mappingParticipantGroup(),
            status: userQualifiedData.participant?.asResponseStatus?.mappingStatus()
        )
        let qualifiedRateValidation: UserQualifiedRateValidation = .init(
            friendOrFamily: friendOrFamily,
            participant: participant
        )
        return UserRelationshipInfo(
            qualifiedRateValidation: qualifiedRateValidation,
            userRelationshipFields: userRelationshipFields)
    }
    
    func guestCorporateRelationshipInformation(customerId: String) async throws -> CorporateRelationshipInfo? {
        let query = LoyaltyUXLGraph.IOSChinaUserCorporateRelationshipInformationQuery(customerId: customerId)
        let corporateResults = try await fetch(query: query)
        
        guard let corporateData = corporateResults.data?.customer.qualifiedRateValidation?.corporate?.asQrvCorporateParticipant?.corporatePartner
        else { return nil }
        
        return corporateData.mappingCorporateInfo()
    }
}

struct FeatureLookup: Codable {
    var code: String
    var description: String
    var enumCode: String
    var value: String?
}

struct AmbassadorPreferences: Codable {
    var lookupGroups: [LookupGroup]
    var selectedCodes: [String]
    var favoriteBusinessBrands: [String]
    var favoriteLeisureBrands: [String]
    var preferredName: String?
    var partnerName: String?
    var children: [Child]
    var pets: [Pet]
    
    struct Child: Codable, Hashable {
        var name: String
        var age: Int?
    }
    
    struct Pet: Codable, Hashable {
        var name: String?
        var typeCode: String?
        var travelWithOwnerCode: String?
    }
}

extension Collection where Element == FeatureLookup {
    func preference(for featureGroup: PreferenceFeatureGroup) -> String? {
        let preference = first(where: { pref in
            pref.code.lowercased() == featureGroup.lovCode.lowercased()
        })
        
        return preference?.value
    }
    
    func preferences(for featureGroup: PreferenceFeatureGroup) -> [String] {
        guard let preference = first(where: { $0.code.lowercased() == featureGroup.lovCode.lowercased()}) else { return [] }
        guard let value = preference.value else { return [] }
        
        return value.components(separatedBy: featureGroup.lovDelimiter)
    }
}


struct LoyaltyProgramPartners: Sendable {
    var id: String?
    var href: String?
    var airlines: [PartnerAirline]
    var associations: [PartnerAssociation]
    var coBrands: [PartnerCoBrand]
    var relationships: [PartnerRelationship]
}


struct PartnerAirline: Sendable {
    var account: String?
    var partnerCode: String?
    var partnerDescription: String?
    var partnerLabel: String?
}

struct PartnerAssociation: Sendable {
    let code: String?
    let codeType: String?
    let codeDescription: String?
}

struct PartnerCoBrand: Sendable {
    let code: String?
    let label: String?
    let description: String?
    let enumCode: String?
}

struct PartnerRelationship: Sendable {
    var relationshipId: String?
    var relationshipTypeCode: String?
    var relationshipTypeLookup: String?
    var relatedEntityId: String?
    
    var attributes: [String: String] = [:]
}

extension LoyaltyUXLGraph.IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation {
    var isSuccess: Bool {
        asHrtUpdateCustomerContactInformationSuccessResponse?.contactInformation != nil
    }

    var isFailure: Bool {
        guard let asResponseStatus else { return false }
        return asResponseStatus.httpStatus != 200 || asResponseStatus.messages.count > 0
    }
    
    var statusCode: Int? {
        asResponseStatus?.httpStatus
    }
    
    var displayedErrorMessage: String? {
        guard let message = asResponseStatus?.messages.first, isFailure else { return nil }
        return message.user?.message
    }
}

extension LoyaltyUXLGraph.IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner {
    func mappingCorporateInfo() -> CorporateRelationshipInfo {
        let partner = QrvCorporatePartner(companyName: asQrvCorporatePartner?.companyName, emailDomainValidated: asQrvCorporatePartner?.emailDomainValidated)
        var uxlStatus: UXLStatus? = asResponseStatus?.mappingStatus()
        return .init(corporatePartner: .init(
            partner: partner,
            status: uxlStatus
        ))
    }
}

extension LoyaltyUXLGraph.IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore {
    func mappingFriendOrFamilyGroup() -> ExploreDiscountGroup {
        .init(
            eligibleRateCodes:
                friendOrFamily?.asQrvExploreFriendOrFamily?.exploreDiscountGroup.eligibleRateCodes.compactMap {
                    $0.description
                }
        )
    }
    
    func mappingParticipantGroup() -> ExploreDiscountGroup {
        .init(
            eligibleRateCodes: participant?.asQrvExploreParticipant?.exploreDiscountGroup.eligibleRateCodes.compactMap { $0.description
            },
            canAddFriendsAndFamily: participant?.asQrvExploreParticipant?.exploreDiscountGroup.canAddFriendsAndFamily ?? false,
            groupCode: participant?.asQrvExploreParticipant?.exploreDiscountGroup.groupCode.mappingGroupCode()
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsQrvExploreParticipant.ExploreDiscountGroup.GroupCode {
    func mappingGroupCode() -> QrvGroupCode {
        .init(
            code: code,
            description: description
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.AsResponseStatus {
    func mappingStatus() -> UXLStatus {
        .init(
            code: code,
            messages: messages.compactMap { .init(code: $0.user?.id, message: $0.user?.message) },
            errors: errors?.compactMap { .init(code: $0.code, message: $0.message) },
            warnings: warnings?.compactMap { .init(code: $0.code, message: $0.message) }
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.FriendOrFamily.AsResponseStatus {
    func mappingStatus() -> UXLStatus {
        .init(
            code: code,
            messages: messages.compactMap { .init(code: $0.user?.id, message: $0.user?.message) },
            errors: errors?.compactMap { .init(code: $0.code, message: $0.message) },
            warnings: warnings?.compactMap { .init(code: $0.code, message: $0.message) }
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaUserRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Explore.Participant.AsResponseStatus {
    func mappingStatus() -> UXLStatus {
        .init(
            code: code,
            messages: messages.compactMap { .init(code: $0.user?.id, message: $0.user?.message) },
            errors: errors?.compactMap { .init(code: $0.code, message: $0.message) },
            warnings: warnings?.compactMap { .init(code: $0.code, message: $0.message) }
        )
    }
}
