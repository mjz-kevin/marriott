//
//  GuestProfile.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/19/25.
//

import Foundation



public struct GuestProfile: Sendable, Codable {
    var customerNumber: String
    var givenName: String
    var surname: String
    
    var localGivenName: String?
    var localSurname: String?
    var languageCode: String?
    
    var birthday: String?
    var gender: Gender?
    var weddingAnniversary: String?
    
    var contactInformation: GuestContactInformation? = nil
    
    var currentPointsTotal: Int = 0
    
    var features: [Feature]
    var promotions: [GuestPromotion] = []
}

public enum Gender: String, CaseIterable, Sendable, Codable {
    case MALE = "M"
    case FEMALE = "F"
    case NON_DISCLOSE = ""
    
    var label: LocalizedStringResource {
        switch self {
        case .MALE:
            return Localizable.male
        case .FEMALE:
            return Localizable.female
        case .NON_DISCLOSE:
            return Localizable.nonDisclose
        }
    }
    
    struct Localizable {
        static var male: LocalizedStringResource {
            .init("gender_male",
                  defaultValue: "Male",
                  table: "Loyalty",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Gender - Male"
            )
        }
        
        static var female: LocalizedStringResource {
            .init("gender_female",
                  defaultValue: "Female",
                  table: "Loyalty",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Gender - Female"
            )
        }
        
        static var nonDisclose: LocalizedStringResource {
            .init("gender_non_disclose",
                  defaultValue: "Prefer not to disclose",
                  table: "Loyalty",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Gender - Non Disclose"
            )
        }
    }
}

// MARK: - Sample Data
extension GuestProfile: Samplable {
    public static var sample: Self {
        .init(
            customerNumber: "558456812",
            givenName: "John",
            surname: "Doe",
            features: []
        )
    }
    
    static var chineseProfile: Self {
        .init(customerNumber: "558456812",
              givenName: "Kang",
              surname: "Liu",
              localGivenName: "康",
              localSurname: "劉",
              languageCode: "zh",
              features: []
        )
    }
}

public extension GuestProfile {
    
    struct Feature : Sendable, Codable {
        public let code: String
        public let value: String?
    }
}
