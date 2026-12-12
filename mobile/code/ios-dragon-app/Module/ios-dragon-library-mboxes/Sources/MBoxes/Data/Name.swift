//
//  MboxName.swift
//  MBoxes
//
//  Created by Ethan on 2025/8/28.
//


public extension Mbox {
    
    struct Name: ExpressibleByStringLiteral, RawRepresentable, Equatable, Sendable, Hashable, Codable {
        public let rawValue: String
        
        public init(stringLiteral value: StringLiteralType) {
            self.rawValue = value
        }
        
        public init?(rawValue: String) {
            self.rawValue = rawValue
        }
    }
}

public extension Mbox.Name {
    
#if DEBUG

    // Cobrand
    static let CNAPP_Guest_HomeSmallCard: Self = "CNAPP_Guest_Cobrand_HomeSmallCard_Dev"
    static let CNAPP_HomeSmallCard: Self = "CNAPP_HomeSmallCard_Dev"
    static let CNAPP_ReviewResCreditCard: Self = "CNAPP_ReviewResCreditCard_Dev"
    static let CNAPP_ResConfCreditCard: Self = "CNAPP_ResConfCreditCard_Dev"
    static let CNAPP_AccountLoyaltyCoBrand: Self = "CNAPP_AccountLoyaltyCoBrand_Dev"
    static let CNAPP_ManagePaymentCreditCard: Self = "CNAPP_ManagePaymentCreditCard_Dev"
    static let CNAPP_ManagePaymentCreditCardAccount: Self = "CNAPP_ManagePaymentCreditCardAccount_Dev"
    static let CNAPP_AccountLoyaltySilverBenefitsCoBrand: Self = "CNAPP_AccountLoyaltySilverBenefitsCoBrand_Dev"
#else

    // Cobrand
    static let CNAPP_Guest_HomeSmallCard: Self = "CNAPP_Guest_Cobrand_HomeSmallCard_Prod"
    static let CNAPP_HomeSmallCard: Self = "CNAPP_HomeSmallCard_Prod"
    static let CNAPP_ReviewResCreditCard: Self = "CNAPP_ReviewResCreditCard_Prod"
    static let CNAPP_ResConfCreditCard: Self = "CNAPP_ResConfCreditCard_Prod"
    static let CNAPP_AccountLoyaltyCoBrand: Self = "CNAPP_AccountLoyaltyCoBrand_Prod"
    static let CNAPP_ManagePaymentCreditCard: Self = "CNAPP_ManagePaymentCreditCard_Prod"
    static let CNAPP_ManagePaymentCreditCardAccount: Self = "CNAPP_ManagePaymentCreditCardAccount_Prod"
    static let CNAPP_AccountLoyaltySilverBenefitsCoBrand: Self = "CNAPP_AccountLoyaltySilverBenefitsCoBrand_Prod"
#endif
}
