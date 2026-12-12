//
//  GuestInformation.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation
import Common

struct GuestContactInformation: Sendable, Codable {
    var addresses: [GuestAddress]
    var phones: [GuestPhone]
    var emails: [GuestEmail]
    var revisionToken: String?
    
    var primaryAddress: GuestAddress? {
        addresses.first { $0.primary == true }
    }
    var primaryEmail: GuestEmail? {
        emails.first { $0.primary }
    }
    var mobilePhone: GuestPhone? {
        phones.first(where: { $0.type == LoyaltyUXLConstants.mobilePhoneTypeCode})
    }
    var homePhone: GuestPhone? {
        phones.first(where: { $0.type == LoyaltyUXLConstants.homePhoneTypeCode})
    }
    var businessPhone: GuestPhone? {
        phones.first(where: { $0.type == LoyaltyUXLConstants.businessPhoneTypeCode})
    }
}

extension GuestContactInformation {
    func toSharedContactInfo() -> GuestContactInfo {
        let phone = mobilePhone?.number
        let alternateEmail = emails.first { !$0.primary }
        let address = GuestContactInfo.Address(city: primaryAddress?.city ?? "",
                                               province: primaryAddress?.stateProvince ?? "",
                                               line1: primaryAddress?.line1 ?? "",
                                               line2: primaryAddress?.line2 ?? "",
                                               postalCode: primaryAddress?.postalCode,
                                               countryCode: primaryAddress?.countryCode)

        return GuestContactInfo(phoneNo: phone ?? "",
                                email: primaryEmail?.address ?? "",
                                alternativeEmail: alternateEmail?.address,
                                address: address
        )
    }
}

// MARK: - Sample Data
extension GuestContactInformation: Samplable {
    static var sample: Self {
        .init(
            addresses: GuestAddress.samples,
            phones: GuestPhone.samples,
            emails: GuestEmail.samples
        )
    }
}
