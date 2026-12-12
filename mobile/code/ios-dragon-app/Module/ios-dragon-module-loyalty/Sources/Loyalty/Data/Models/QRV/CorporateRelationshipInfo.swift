//
//  CorporateRelationshipInfo.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/10.
//

struct CorporateRelationshipInfo: Codable, Sendable {
    let corporatePartner: CorporatePartner?
    
    var isCorpratePartner: Bool {
        corporatePartner?.partner?.companyName != nil
    }
    
    var corporateName: String? {
        corporatePartner?.partner?.emailDomainValidated == true ? corporatePartner?.partner?.companyName : nil
    }
}

struct CorporatePartner: Codable, Sendable {
    var partner: QrvCorporatePartner?
    var status: UXLStatus?
}

struct QrvCorporatePartner: Codable, Sendable {
    var companyName: String?
    var emailDomainValidated: Bool?
}

struct UXLStatus: Codable, Sendable {
    var code: String
    var httpStatus: Int?
    var messages: [UXLStatusItem]?
    var errors: [UXLStatusItem]?
    var warnings: [UXLStatusItem]?
    
    var containsMessage: Bool {
        !(messages?.isEmpty ?? true && errors?.isEmpty ?? true && warnings?.isEmpty ?? true)
    }
}

struct UXLStatusItem: Codable, Sendable {
    var code: String?
    var message: String?
}
