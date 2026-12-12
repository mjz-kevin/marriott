import SwiftUI
import CommonUI
import CommonData

struct HeaderDesignationResolver {
    var userRelationshipInfo: UserRelationshipInformation?
    var canShowLifetimeMember: Bool
    var isCardMember: Bool
    var programAssociations: [ProgramAssociation]
    var isQrvFeatureEnabled: Bool

    var totalDesignations: [HeaderDesignations] {
        let qrv = qrvDesignationAndGroupCode()
        let designations = lifetimeDesignation() + qrv.designation + relationshipDesignations(excludingDuplicatesFor: qrv.groupCode)
        return designations.sorted { $0.sortOrder < $1.sortOrder }
    }

    private func lifetimeDesignation() -> [HeaderDesignations] {
        canShowLifetimeMember ? [.lifetimeMember] : []
    }
    
    private func qrvDesignationAndGroupCode() -> (designation: [HeaderDesignations], groupCode: String?) {
        guard isQrvFeatureEnabled,
              let qualifiedGroup = userRelationshipInfo?.qualifiedGroup,
              let code = qualifiedGroup.code,
              let groupDescription = qualifiedGroup.description
        else {
            return ([], nil)
        }
        return ([.qualifiedRate(description: groupDescription)], code)
    }

    private func relationshipDesignations(excludingDuplicatesFor qualifiedRateGroupCode: String?) -> [HeaderDesignations] {
        let groupCodes = Set(userRelationshipInfo?.groupCodes ?? [])
        var list: [HeaderDesignations] = []
        if isCardMember { list.append(.cardMember) }
        if groupCodes.contains(QRVCodeType.OtherCode.residenceOwner.rawValue) {
            list.append(.residenceOwner)
        }
        let hasFranchise = groupCodes.contains(QRVCodeType.HotelOwnerCode.franchiseOwner.rawValue)
        if hasFranchise, !isDuplicate(qualifiedRateGroupCode: qualifiedRateGroupCode, isFranchiseRelationship: true) {
            list.append(.hotelOwner)
        }
        if groupCodes.contains(QRVCodeType.OtherCode.residencesClubMember.rawValue) {
            list.append(.residenceClubMember)
        }
        if groupCodes.contains(UserRelationshipInfo.corporatePartnerCode) {
            list.append(.corporateTruncated)
        }
        return list
    }

    private func isDuplicate(qualifiedRateGroupCode: String?, isFranchiseRelationship: Bool) -> Bool {
        guard isFranchiseRelationship, let code = qualifiedRateGroupCode else { return false }
        return [QRVCodeType.HotelOwnerCode.hotelOwner.rawValue, QRVCodeType.HotelOwnerCode.titaniumElite.rawValue].contains(code)
    }
}


enum HeaderDesignations {
    case lifetimeMember
    case qualifiedRate(description: String)
    case cardMember
    case hotelOwner
    case residenceOwner
    case residenceClubMember
    case corporateTruncated
    
    var icon: Icon {
        switch self {
        case .lifetimeMember:
            return .loyalty(type: .lifetime)
        case .qualifiedRate, .corporateTruncated:
            return .loyalty(type: .verified)
        case .hotelOwner:
            return .system(type: .city)
        case .cardMember:
            return .system(type: .key_station)
        case .residenceOwner:
            return .system(type: .nav___home)
        case .residenceClubMember:
            return .loyalty(type: .residence_club_member)
        }
    }
    
    var label: LocalizedStringResource {
        switch self {
        case .lifetimeMember:
            return LocalizedStringResource.Loyalty.loyaltyHeaderBonvoyLifetime
        case let .qualifiedRate(description):
            return LocalizedStringResource(stringLiteral: description)
        case .cardMember:
            return LocalizedStringResource.Loyalty.loyaltyRewardsCardmemberTitle
        case .hotelOwner:
            return LocalizedStringResource.Loyalty.loyaltyHotelOwnerTitle
        case .residenceOwner:
            return LocalizedStringResource.Loyalty.loyaltyResidenceOwnerTitle
        case .residenceClubMember:
            return LocalizedStringResource.Loyalty.loyaltyResidenceClubMemberTitle
        case .corporateTruncated:
            return LocalizedStringResource.Loyalty.loyaltyCorporateParterTitle
        }
    }
}

extension HeaderDesignations {
    var sortOrder: Int {
        switch self {
        case .lifetimeMember:
            return 1
        case .qualifiedRate:
            return 2
        case .hotelOwner:
            return 3
        case .cardMember:
            return 4
        case .residenceOwner:
            return 5
        case .residenceClubMember:
            return 6
        case .corporateTruncated:
            return 7
        }
    }
}
