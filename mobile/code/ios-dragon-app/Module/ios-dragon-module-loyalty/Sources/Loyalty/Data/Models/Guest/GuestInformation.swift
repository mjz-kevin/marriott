//
//  GuestInformation.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation
import Common

struct GuestInformation: Sendable, Codable {
    static let cachedKey: String = "GuestProfileInformation"
    let altCustomerId: String
    let loyaltyInformation: LoyaltyInformation
    let guestProfile: GuestProfile
    let contactInformation: GuestContactInformation
    let subscriptions: [GuestSubscription]
    let communicationOptions: [CommunicationOptionInput]
    var surname: String { guestProfile.surname }
    var givenName: String { guestProfile.givenName }
    
    var localeSurname: String? { guestProfile.localSurname }
    var localeGivenName: String? { guestProfile.localGivenName }
    var localeLanguage: String? { guestProfile.languageCode }
    
    var memberSince: Date { loyaltyInformation.rewards.enrollmentDate }
    
    var fullName: String {
        var personNameComponents = PersonNameComponents()
        
        if let localeGivenName, let localeSurname {
            personNameComponents.givenName = localeGivenName
            personNameComponents.familyName = localeSurname
        } else {
            personNameComponents.givenName = givenName
            personNameComponents.familyName = surname
        }
        
        let personFormatter = PersonNameComponentsFormatter()
        
        if let localeLanguage {
            personFormatter.locale = Locale(identifier: localeLanguage)
        }
        
        return personFormatter.string(from: personNameComponents)
    }
    
    /// Display name with an explicit space between given and family names (matches Loyalty Card).
    var displayName: String {
        let resolvedGivenName: String
        let resolvedSurname: String
        
        if let localeGivenName, let localeSurname {
            resolvedGivenName = localeGivenName
            resolvedSurname = localeSurname
        } else {
            resolvedGivenName = givenName
            resolvedSurname = surname
        }
        
        let trimmedGivenName = resolvedGivenName.trimmingCharacters(in: .whitespacesAndNewlines)
        let trimmedSurname = resolvedSurname.trimmingCharacters(in: .whitespacesAndNewlines)
        
        guard !trimmedGivenName.isEmpty else { return trimmedSurname }
        guard !trimmedSurname.isEmpty else { return trimmedGivenName }
        
        let profileNameOrder = fullName.trimmingCharacters(in: .whitespacesAndNewlines)
        if
            let givenNameRange = profileNameOrder.range(of: trimmedGivenName),
            let surnameRange = profileNameOrder.range(of: trimmedSurname),
            givenNameRange.lowerBound < surnameRange.lowerBound
        {
            return "\(trimmedGivenName) \(trimmedSurname)"
        }
        
        return "\(trimmedSurname) \(trimmedGivenName)"
    }
    
    var personInfo: PersonalInformation {
        let address: GuestAddress? = guestProfile.contactInformation?.addresses.first
        let email: String = guestProfile.contactInformation?.emails.first?.address ?? ""
        let contact: GuestContactInformation? = guestProfile.contactInformation
        let dateOfBirth: String = guestProfile.birthday ?? ""
        let weddingAnniversary: String = guestProfile.weddingAnniversary ?? ""
        let gender: Gender = guestProfile.gender ?? Gender.NON_DISCLOSE
        
        return PersonalInformation(
            name: fullName,
            streetAddress1: address?.addressLine1 ?? "",
            streetAddress2: address?.line2 ?? "",
            city: address?.city ?? "",
            country: address?.countryCode ?? "",
            stateProvince: address?.stateProvince ?? "",
            postalCode: address?.postalCode ?? "",
            email: email,
            phoneMobile: contact?.mobilePhone?.number ?? "",
            phoneHome: contact?.homePhone?.number ?? "",
            phoneBusiness: contact?.businessPhone?.number ?? "",
            dateOfBirth: dateOfBirth,
            weddingAnniversary: weddingAnniversary,
            gender: gender
        )
    }
    
    var totalNightsStayed: Int? {
        loyaltyInformation.rewardsSummary.first?.totalNights ?? 0
    }
    
    func saveGuestInformation() {
        UserDefaults.forUser(altCustomerId: altCustomerId).saveBase64Data(obj: self, for: Self.cachedKey)
    }
    
    static func cachedGuestInformation(for altCustomerId: String) -> GuestInformation? {
        UserDefaults.forUser(altCustomerId: altCustomerId).cachedBase64Data(for: Self.cachedKey)
    }
}

extension GuestInformation {
    var loyaltyTierType: LoyaltyTierLevelType {
        return loyaltyInformation.rewards.loyaltyTierLevelType
    }
    
    var loyaltyTier: LoyaltyTier {
        return loyaltyInformation.rewards.loyaltyTier
    }
    

}

// MARK: - Sample Data
extension GuestInformation: Samplable {
    static var sample: Self {
        return .init(
            altCustomerId: "",
            loyaltyInformation: .sample,
            guestProfile: .sample,
            contactInformation: .sample,
            subscriptions: [.sample],
            communicationOptions: []
        )
    }
}

extension GuestInformation {
    var isTransacationalPushOn: Bool {
        if let subscribed = subscriptions.first { $0.guestServiceDeviceId == BaseFoundation.deviceIdentifier }?.subscribed {
            return subscribed
        }

        return UserDefaults.forUser(altCustomerId: altCustomerId).bool(forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)
    }
}
