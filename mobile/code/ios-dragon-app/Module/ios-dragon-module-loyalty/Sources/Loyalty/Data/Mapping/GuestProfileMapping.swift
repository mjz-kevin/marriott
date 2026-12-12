//
//  GuestProfileMapping.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/18/25.
//

import Foundation
import UXL



extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data {
    func mapGuestProfile() -> GuestProfile? {
        guard let guestProfile = self.customer.profile else { return nil }
        guard let rewards = self.customer.loyaltyInformation?.rewards else { return nil }
        
        let currentPointsTotal = rewards.currentPointBalance ?? 0
        
        if let customerNumber = self.customer.loyaltyInformation?.rewards?.number,
           let givenName = guestProfile.name?.givenName,
           let surname = guestProfile.name?.surname {
            
            let localGivenName = guestProfile.localizedName?.givenName
            let localSurname = guestProfile.localizedName?.surname
            let languageCode = guestProfile.preferredLanguage?.code
            
            let birthday = guestProfile.birthday
            let gender = Gender.allCases.first(where: { $0.rawValue == guestProfile.gender?.code ?? "" })
            let weddingAnniversary = self.customer.featuresByGroup?.ancillaryFeatures?.first(where: {
                $0?.feature?.code?.lowercased() == "wedding-anniversary".lowercased()
            })??.value
            
            let addresses = self.customer.contactInformation?.addresses?.compactMap { addressWrapper -> GuestAddress? in
                addressWrapper?.mapToGuestAddress()
            } ?? []
            let phones = self.customer.contactInformation?.phones?.compactMap { phone in
                phone?.mapToGuestPhone(addresses.first)
            } ?? []
            let emailAddresses = self.customer.contactInformation?.emails?.compactMap { email in
                email?.mapToGuestEmail()
            } ?? []
            let contactInformation = GuestContactInformation(addresses: addresses, phones: phones, emails: emailAddresses, revisionToken: self.customer.revisionToken)
            
            let features: [GuestProfile.Feature] = self.customer.featuresByGroup?.privacyConsentFeatures?.compactMap { element in
                guard let element = element, let code = element.feature?.code else { return nil }
                return GuestProfile.Feature(code: code, value: element.value)
            } ?? []
            
            let promotions: [GuestPromotion] = self.customer.loyaltyInformation?.promotions?.edges.compactMap { element in
                guard let element, let promotion = element.node?.asLoyaltyPromotion else { return nil }
                return promotion.mapToPromotion()
            } ?? []
            
            return GuestProfile(
                customerNumber: customerNumber,
                givenName: givenName,
                surname: surname,
                localGivenName: localGivenName,
                localSurname: localSurname,
                languageCode: languageCode,
                birthday: birthday,
                gender: gender,
                weddingAnniversary: weddingAnniversary,
                contactInformation: contactInformation,
                currentPointsTotal: currentPointsTotal,
                features: features,
                promotions: promotions
            )
        }
        
        return nil
    }
}

