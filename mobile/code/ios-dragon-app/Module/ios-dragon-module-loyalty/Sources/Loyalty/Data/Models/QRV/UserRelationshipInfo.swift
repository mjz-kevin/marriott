//
//  UserRelationshipInfo.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/10.
//

import CommonData

struct UserRelationshipInfo: Codable, Sendable {
    static let corporatePartnerCode: String = "corporatePartner"
    static let qrvExplorePortalUrl: String = "qrvExplorePortalUrl"
    static let qrvCorporatePortalUrl: String = "qrvCorporatePortalUrl"
    
    let qualifiedRateValidation: UserQualifiedRateValidation?
    let userRelationshipFields: UserRelationshipFields?
    
    var containsError: Bool {
        qualifiedRateValidation?.friendOrFamily?.containsError ?? false ||
        qualifiedRateValidation?.participant?.containsError ?? false
    }
    
    var qualifiedGroupCode: String? {
        qualifiedRateValidation?.participant?.exploreDiscountGroup?.groupCode?.code
    }
    
    var qualifiedGroupDescription: String? {
        qualifiedRateValidation?.participant?.exploreDiscountGroup?.groupCode?.description
    }
    
    var errorCode: String? {
        guard containsError else { return nil }
        return qualifiedRateValidation?.friendOrFamily?.status?.code ?? qualifiedRateValidation?.participant?.status?.code
    }
    
    var userResidenceStatusActive: String {
        QRVCodeType.OtherCode.residenceStatusActive.rawValue
    }
    
    var userResidenceStatusPending: String {
        QRVCodeType.OtherCode.residenceStatusPending.rawValue
    }
    
    var userResidenceStatus: String? {
        userRelationshipFields?.residence?.type
    }
    
    var userResidentCode: String? {
        (userResidenceStatus == userResidenceStatusActive || userResidenceStatus == userResidenceStatusPending) ? userRelationshipFields?.residence?.relationshipType : nil
    }
    
    var canAddFriendsAndFamily: Bool? {
        qualifiedRateValidation?.participant?.exploreDiscountGroup?.canAddFriendsAndFamily
    }
    
    func groupCodes(isCorporatePartner: Bool) -> [String] {
        let participateGroupCode: String? = qualifiedGroupCode
        let clubMemberAssociationCode: String? = userRelationshipFields?.associations?.ritzCarltonClubMemberCode
        var franchiseAssociationsCode: String? = nil
        var corporatePartnerCode: String? = nil
        if let participateGroupCode: String, !QRVCodeType.hotelOwnerCodes.contains(participateGroupCode) {
            franchiseAssociationsCode = userRelationshipFields?.associations?.franchiseOwnerCode
        }
        if isCorporatePartner {
            corporatePartnerCode = Self.corporatePartnerCode
        }
        return [participateGroupCode, clubMemberAssociationCode, franchiseAssociationsCode, userResidentCode, corporatePartnerCode].compactMap {
            $0
        }
    }
    
    func eligibleRates(with corporateRateName: String?, canAddFriendsAndFamily: Bool) -> [QualifiedRateDetail] {
        var allRates: [QualifiedRateDetail] = []
        let explorerConfigKey: String? = canAddFriendsAndFamily ? Self.qrvExplorePortalUrl : nil
        if let particioantRates: [String] = qualifiedRateValidation?.participant?.exploreDiscountGroup?.eligibleRateCodes {
            allRates.append(contentsOf: particioantRates.compactMap {
                QualifiedRateDetail(description: $0.description, manageRateUrlConfigKey: explorerConfigKey)
            })
        }

        if let friendOrFamilyRates: [String] = qualifiedRateValidation?.friendOrFamily?.exploreDiscountGroup?.eligibleRateCodes {
            allRates.append(contentsOf: friendOrFamilyRates.compactMap {
                QualifiedRateDetail(description: $0.description, manageRateUrlConfigKey: nil)
            })
        }
        if let corporateRateName: String {
            allRates.append(QualifiedRateDetail(description: corporateRateName, manageRateUrlConfigKey: Self.qrvCorporatePortalUrl))
        }
        return allRates
    }
}

struct UserQualifiedRateValidation: Codable, Sendable {
    var friendOrFamily: QrvExplore?
    var participant: QrvExplore?
}

struct QrvExplore: Codable, Sendable {
    var exploreDiscountGroup: ExploreDiscountGroup?
    var status: UXLStatus?
    
    var containsError: Bool {
        status != nil && (status?.containsMessage ?? false)
    }
}

struct ExploreDiscountGroup: Codable, Sendable {
    var eligibleRateCodes: [String]?
    var canAddFriendsAndFamily: Bool?
    var groupCode: QrvGroupCode?
}

struct QrvGroupCode: Codable, Sendable {
    var code: String?
    var description: String?
}

struct UserRelationshipFields: Codable, Sendable {
    var associations: QrvAssociations?
    var residence: QrvResidence?
}

struct QrvAssociations: Codable, Sendable {
    var ritzCarltonClubMemberCode: String?
    var franchiseOwnerCode: String?
}

struct QrvResidence: Codable, Sendable {
    var relationshipType: String?
    var type: String?
}
