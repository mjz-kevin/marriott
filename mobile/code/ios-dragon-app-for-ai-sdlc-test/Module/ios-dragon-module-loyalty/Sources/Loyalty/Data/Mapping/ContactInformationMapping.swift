//
//  ContactInformationMapping.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/18/25.
//

import Foundation

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer {
    func mapContactInformation() -> GuestContactInformation? {
        guard let contactInformation else { return nil }
        let addresses = contactInformation.mapAddresses()
        return GuestContactInformation(
            addresses: contactInformation.mapAddresses(),
            phones: contactInformation.mapPhones(addresses.first),
            emails: contactInformation.mapEmails(),
            revisionToken: revisionToken)
    }

    func mapSubscription() -> [GuestSubscription] {
        guard let subscriptions else { return [] }

        return subscriptions
            .compactMap { subscription in
                guard let subscription = subscription,
                    let subscribed = subscription.subscribed,
                      let guestServiceDeviceId = subscription.guestServiceDeviceId
                else { return nil }
                return GuestSubscription(subscribed: subscribed, guestServiceDeviceId: guestServiceDeviceId)
            }
    }

    func mapCommunicationOptions() -> [CommunicationOptionInput] {
        communicationOptions?.compactMap { option in
            guard let option, let type = CommunicationOptionType(rawValue: option.type?.code ?? ""), let method = CommunicationOptionMethod(rawValue: option.method?.code ?? "") else {
                return nil as CommunicationOptionInput?
            }

            return CommunicationOptionInput(key: .init(type: type, method: method), subscribed: option.subscribed ?? false)
        } ?? []
    }

}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.ContactInformation {
    func mapAddresses() -> [GuestAddress] {
        guard let addresses = addresses else { return [] }
        
        return addresses.compactMap { address in
            guard let address else { return nil }
            
            return address.mapToGuestAddress()
        }
    }
    
    func mapEmails() -> [GuestEmail] {
        guard let emails = emails else { return [] }
        
        return emails.compactMap { email in
            guard let email else { return nil }
            return email.mapToGuestEmail()
        }
    }
    
    func mapPhones(_ guestAddress: GuestAddress?) -> [GuestPhone] {
        guard let phones = phones else { return [] }
        
        return phones.compactMap { phone in
            guard let phone else { return nil }
            return phone.mapToGuestPhone(guestAddress)
        }
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.ContactInformation.Email {
    func mapToGuestEmail() -> GuestEmail? {
        let address = self.address
        let primary = self.primary ?? false
        let suspendEmailCommunications = self.suspendEmailCommunications ?? false
        
        return GuestEmail(address: address,
                          primary: primary,
                          suspendEmailCommunications: suspendEmailCommunications)
        
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.ContactInformation.Address {
    func mapToGuestAddress() -> GuestAddress? {
        let type = self.type?.rawValue ?? ""
        let primary = self.primary ?? false
        let isMailable = self.isMailable ?? false
        
        guard let line1 = address?.line1 else {
            return nil
        }
        
        let line2 = address?.line2
        let city = address?.city
        let stateProvince = address?.stateProvince
        let countryCode = address?.country?.code
        let countryName = address?.country?.description
        let postalCode = address?.postalCode
        
        return GuestAddress(type: type,
                            primary: primary,
                            isMailable: isMailable,
                            line1: line1,
                            line2: line2,
                            city: city,
                            stateProvince: stateProvince,
                            countryCode: countryCode,
                            countryName: countryName,
                            postalCode: postalCode)
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.ContactInformation.Phone {
    func mapToGuestPhone(_ guestAddress: GuestAddress?) -> GuestPhone? {
        guard let number = self.number else { return nil }
        
        let countryCode = self.country?.code ?? guestAddress?.countryCode ?? LoyaltyUXLConstants.chineseCountryCode
        let countryName = self.country?.description ?? guestAddress?.countryName ?? ""
        let type = self.type?.code ?? LoyaltyUXLConstants.mobilePhoneTypeCode
        let typeDescription = self.type?.description ?? ""
        
        return GuestPhone(number: number,
                          countryCode: countryCode,
                          countryName: countryName,
                          type: type,
                          typeDescription: typeDescription)
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion {
    func mapToPromotion() -> GuestPromotion? {
        let id: String = id ?? UUID().uuidString
        let earnings = earnings?.compactMap {
            GuestEarning(type: nil, earningDescription: $0?.description, quantity: 0)
        } ?? []
        let offers = offers?.compactMap { $0?.mapToOffers() } ?? []
                
        return GuestPromotion(id: id,
                              name: name,
                              title: earningDescription,
                              ranking: ranking,
                              hurdleBalance: hurdleBalance,
                              hurdleAchieved: hurdleAchieved,
                              progressTracked: progressTracked ?? false,
                              autoRegistered: autoRegistered ?? false,
                              status: .init(code: state?.code ?? "", description: state?.description, label: nil, enumCode: nil),
                              offers: offers,
                              earnings: earnings)
        
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer {
    func mapToOffers() -> GuestOffer? {
        GuestOffer(id: id ?? UUID().uuidString,
                   name: name,
                   startDate: hurdle?.startDate,
                   endDate: hurdle?.endDate,
                   hurdleType: hurdle?.hurdleType?.mapToLookupItem(),
                   maximumHurdle: hurdle?.maximumHurdle,
                   descriptions: descriptions?.descriptions?.compactMap {
                        if let type: String = $0?.key,
                           let key: PromotionOfferDescriptionPartType = .init(rawValue: type) {
                            return OfferDescription(key: key,
                                                    descriptionText: $0?.value)
                        }
                        return nil
                   } ?? [])
    }
}

extension LoyaltyUXLGraph.IOSChinaGuestProfileQuery.Data.Customer.LoyaltyInformation.Promotions.Edge.Node.AsLoyaltyPromotion.Offer.Hurdle.HurdleType {
    func mapToLookupItem() -> LookupItem? {
        .init(code: code,
              description: description,
              label: label,
              enumCode: enumCode)
    }
}
