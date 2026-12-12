//
//  PersonalInfoStubs.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/11/25.
//

import Foundation

public enum Gender: String, CaseIterable {
    case male = "M"
    case female = "F"
    case preferNotToDisclose = "P"

    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
        ]
    }
}

public struct ProfileScenario {
    let birthday: String?
    let gender: Gender?
    let fullName: String?
    let givenName: String?
    let surName: String?

    public init(
        birthday: String? = nil,
        gender: Gender? = nil,
        fullName: String? = nil,
        givenName: String? = nil,
        surName: String? = nil
    ) {
        self.birthday = birthday
        self.gender = gender
        self.fullName = fullName
        self.givenName = givenName
        self.surName = surName
    }

    func buildProfile() -> [String: Any] {
        var profile: [String: Any] = [
            "__typename": "CustomerProfile",
            "localizedName": NSNull(),
            "localizedLanguage": NSNull(),
            "birthday": birthday ?? NSNull(),
            "gender": gender ?? NSNull(),
            "preferredLanguage": [
                "__typename": "Lookup",
                "code": "en",
                "description": "英语",
            ],
        ]

        if let gender = gender {
            profile["gender"] = gender.lookup
        } else {
            profile["gender"] = NSNull()
        }

        profile["name"] = [
            "__typename": "CustomerName",
            "fullName": fullName ?? "PAUL CHRIS",
            "givenName": givenName ?? "CHRIS",
            "surname": surName ?? "PAUL",
        ]

        return profile
    }
}

public struct ProfileUpdateScenario {
    let birthday: String?
    let gender: Gender?

    public init(
        birthday: String? = nil,
        gender: Gender? = nil,
    ) {
        self.birthday = birthday
        self.gender = gender
    }

    func buildProfileUpdate() -> [String: Any] {
        var updatedProfile: [String: Any] = [
            "__typename": "CustomerProfile"
        ]
        
        if let birthday = birthday {
            updatedProfile["birthday"] = birthday
        }

        if let gender = gender {
            updatedProfile["gender"] = gender.lookup
        }
        

        return updatedProfile
    }
}

public enum PhoneType: String, CaseIterable {
    case mobile = "MT"
    case business = "BT"
    case home = "HT"

    var enumCode: String {
        switch self {
        case .mobile: return "MOBILE"
        case .business: return "BUSINESS"
        case .home: return "HOME"
        }
    }

    var description: String {
        switch self {
        case .mobile: return "Mobile"
        case .business: return "Business"
        case .home: return "Home"
        }
    }

    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
            "description": self.description,
            "enumCode": self.enumCode,
            "label": NSNull(),
        ]
    }
}

public struct PhoneData {
    let number: String
    let phoneType: PhoneType

    public init(number: String, phoneType: PhoneType) {
        self.number = number
        self.phoneType = phoneType
    }

    var phone: [String: Any] {
        return [
            "__typename": "CustomerPhone",
            "country": [
                "__typename": "Lookup",
                "code": "US",
                "description": "USA",
                "enumCode": NSNull(),
                "label": NSNull(),
            ],
            "type": phoneType.lookup,
            "number": number,
        ]
    }
}

public struct ContactScenario {
    let email: String?
    let emailSuspended: Bool
    let primaryEmail: Bool
    let addressLine1: String?
    let addressLine2: String?
    let city: String?
    let state: String?
    let zipCode: String?
    let isMailable: Bool
    let primary: Bool
    let phones: [PhoneData]

    public init(
        email: String? = nil,
        emailSuspended: Bool = false,
        primaryEmail: Bool = true,
        addressLine1: String? = nil,
        addressLine2: String? = nil,
        city: String? = nil,
        state: String? = nil,
        zipCode: String? = nil,
        isMailable: Bool = true,
        primary: Bool = true,
        phones: [PhoneData] = []
    ) {
        self.email = email
        self.emailSuspended = emailSuspended
        self.primaryEmail = primaryEmail
        self.addressLine1 = addressLine1
        self.addressLine2 = addressLine2
        self.city = city
        self.state = state
        self.zipCode = zipCode
        self.isMailable = isMailable
        self.primary = primary
        self.phones = phones
    }

    func buildContact() -> [String: Any] {
        return [
            "__typename": "CustomerContactInformation",
            "phones": phones.map { $0.phone },
            "emails": [
                [
                    "__typename": "CustomerEmailAddress",
                    "address": email ?? "CP3@MAILINATOR.COM",
                    "primary": primaryEmail,
                    "suspendEmailCommunications": emailSuspended,
                ]
            ],
            "addresses": [
                [
                    "__typename": "CustomerAddress",
                    "type": "HOME",
                    "primary": primary,
                    "isMailable": isMailable,
                    "address": [
                        "__typename": "CustomerAddressDetails",
                        "line1": addressLine1 ?? "PLEASE COMPLETE",
                        "line2": addressLine2 ?? "",
                        "city": city ?? "LOS ANGELES",
                        "stateProvince": state ?? "CA",
                        "country": [
                            "__typename": "Lookup",
                            "code": "CN",
                            "description": "China",
                            "enumCode": NSNull(),
                            "label": NSNull(),
                        ],
                        "postalCode": zipCode ?? "90032",
                    ],
                ]
            ],
        ]
    }
}

public enum CommunicationType: String, CaseIterable {
    case hotelDeals = "HTLDS"
    case program = "PRGRM"
    case partner = "PRTNR"
    case survey = "SRVY"
    case transactional = "TRNS"
    case marketing = "MRKT"
    case research = "RSRCH"
    case personalizedServices = "PSERVICES"
    case general = "GNRL"

    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
        ]
    }
}

public enum CommunicationMethod: String, CaseIterable {
    case email = "EML"
    case sms = "SMS"
    case all = "ALL"
    case push = "PUSH"
    case ps = "PS"
    case postal = "POST"

    var lookup: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": self.rawValue,
        ]
    }
}

public struct CommunicationOptions {
    let type: CommunicationType
    let method: CommunicationMethod
    let subscribed: Bool

    public init(
        type: CommunicationType,
        method: CommunicationMethod,
        subscribed: Bool = true
    ) {
        self.type = type
        self.method = method
        self.subscribed = subscribed
    }

    var communicationOption: [String: Any] {
        return [
            "__typename": "CustomerCommunicationOption",
            "type": type.lookup,
            "subscribed": subscribed,
            "method": method.lookup,
        ]
    }
}
