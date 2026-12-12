//
//  UserRelationshipInformation.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/9.
//

struct UserRelationshipInformation: Sendable, Codable {
    static let cachedKey: String = "UserRelationshipInformation"
    
    let customerId: String
    let groupCodes: [String]
    let qualifiedGroup: QualifiedGroupCode
    let rates: [QualifiedRateDetail]
    let canAddFriendsAndFamily: Bool?
    
    var isResidenceOwner: Bool {
        groupCodes.contains(QRVCodeType.OtherCode.residenceOwner.rawValue)
    }
    
    var isAssociate: Bool {
        !Set(groupCodes).intersection(Set(QRVCodeType.associateCodes)).isEmpty
    }

    var isHotelOwner: Bool {
        !Set(groupCodes).intersection(Set(QRVCodeType.hotelOwnerCodes)).isEmpty
    }

    var isResidenceClubMember: Bool {
        groupCodes.contains(QRVCodeType.OtherCode.residencesClubMember.rawValue)
    }
    
    init(customerId: String, groupCodes: [String], qualifiedGroup: QualifiedGroupCode, rates: [QualifiedRateDetail], canAddFriendsAndFamily: Bool?) {
        self.customerId = customerId
        self.groupCodes = groupCodes
        self.qualifiedGroup = qualifiedGroup
        self.rates = rates
        self.canAddFriendsAndFamily = canAddFriendsAndFamily
    }
}

struct QualifiedRateDetail: Sendable, Codable {
    var description: String
    var manageRateUrlConfigKey: String?
    
    init(description: String, manageRateUrlConfigKey: String?) {
        self.description = description
        self.manageRateUrlConfigKey = manageRateUrlConfigKey
    }
}

struct QualifiedGroupCode: Sendable, Codable {
    var description: String?
    var code: String?
    
    init(code: String?, description: String?) {
        self.description = description
        self.code = code
    }
}

enum QRVCodeType {
    enum AssociateCode: String, Codable, Sendable, CaseIterable {
        case group = "A"
        case qcc = "Q"
        case goldenAnniversary = "G"
    }
    
    enum FranchiseCode: String, Codable, Sendable, CaseIterable {
        case associateGroup = "F"
        case mvwAssociateGroup = "M"
    }
    
    enum LegacyAlumniCode: String, Codable, Sendable, CaseIterable {
        case spg = "S"
        case mvw = "C"
        case club = "U"
        case qcc = "R"
        case goldenAnniversary = "N"
    }
    
    enum HotelOwnerCode: String, Codable, Sendable, CaseIterable {
        case hotelOwner = "O"
        case titaniumElite = "T"
        case franchiseOwner = "FO"
    }
    
    enum MarriottPartnerCode: String, Codable, Sendable, CaseIterable {
        case partnerGroup = "P"
        case mtaAssociate = "L"
    }
    
    enum OtherCode: String, Codable, Sendable, CaseIterable {
        case boardOfDirectorsGroup = "B"
        case marriottFamilyGroup = "J"
        case residencesClubMember = "RS"
        case residenceStatusActive = "ACTIVE"
        case residenceStatusPending = "PENDING"
        case residenceStatusInactive = "INACTIVE"
        case homeAddressType = "H"
        case residenceOwner = "RESIDENCE_OWNER"
    }
    
    static var qrvCodes: [String] {
        [
            AssociateCode.group.rawValue,
            AssociateCode.qcc.rawValue,
            AssociateCode.goldenAnniversary.rawValue,
            FranchiseCode.associateGroup.rawValue,
            FranchiseCode.mvwAssociateGroup.rawValue,
            LegacyAlumniCode.spg.rawValue,
            LegacyAlumniCode.mvw.rawValue,
            LegacyAlumniCode.club.rawValue,
            LegacyAlumniCode.qcc.rawValue,
            LegacyAlumniCode.goldenAnniversary.rawValue,
            HotelOwnerCode.hotelOwner.rawValue,
            HotelOwnerCode.titaniumElite.rawValue,
            MarriottPartnerCode.partnerGroup.rawValue,
            OtherCode.boardOfDirectorsGroup.rawValue,
            OtherCode.marriottFamilyGroup.rawValue,
            MarriottPartnerCode.mtaAssociate.rawValue
        ]
    }
    
    static var associateCodes: [String] {
        AssociateCode.allCases.compactMap{ $0.rawValue }
    }
    
    static var FranchiseCodes: [String] {
        FranchiseCode.allCases.compactMap{ $0.rawValue }
    }
    
    static var legacyAlumniCodes: [String] {
        LegacyAlumniCode.allCases.compactMap{ $0.rawValue }
    }
    
    static var hotelOwnerCodes: [String] {
        HotelOwnerCode.allCases.compactMap{ $0.rawValue }
    }
    
    static var marriottPartnerCodes: [String] {
        MarriottPartnerCode.allCases.compactMap{ $0.rawValue }
    }
}
