//
//  PaymentMethodInput.swift
//  Common
//
//  Created by Sebastian Dombrowski on 10/13/25.
//

public struct PaymentMethodInput: Sendable {
    public let creditCardNumber: String
    public let expirationYear: Int
    public let expirationMonth: Int
    public let creditCardTypeCode: String
    public let purposeCode: String
    public let preferred: Bool
    public let cardNickname: String?
    public let revisionToken: String?
    public let postalCode: String?
    
    
    public init(creditCardNumber: String, expirationYear: Int, expirationMonth: Int, creditCardTypeCode: String, purposeCode: String, preferred: Bool, cardNickname: String?, revisionToken: String? = nil, postalCode: String? = nil) {
        self.creditCardNumber = creditCardNumber
        self.expirationYear = expirationYear
        self.expirationMonth = expirationMonth
        self.creditCardTypeCode = creditCardTypeCode
        self.purposeCode = purposeCode
        self.preferred = preferred
        self.cardNickname = cardNickname
        self.revisionToken = revisionToken
        self.postalCode = postalCode
    }
}
