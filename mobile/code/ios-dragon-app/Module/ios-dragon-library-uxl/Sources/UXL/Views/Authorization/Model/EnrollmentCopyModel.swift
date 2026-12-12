//
//  EnrollmentCopyModel.swift
//  UXL
//
//  Created by iwang632 on 2025/12/26.
//

import Common
import Foundation

public struct FirstCopyResponseModel: Sendable, Codable {
    let message: String
    let documentId: String
    
    public var isSuccess: Bool {
        message == "Success"
    }
}

extension EnrollmentInputForm {
    var firstCopyPostBody: [String: String] {
        let timestamp: String = Date.now.getISO8601DateTime()
        return [
            "country": "CN",
            "firstName": givenName,
            "lastName": surname,
            "phone": phoneNumberWithoutPrefix,
            "enrollmentTimestamp": timestamp,
            "bookingChannel": "mobile",
            "crossBorderTimestamp": timestamp,
            "communicationPreferences": "subscriptions3rdParty,subscriptionsOffers",
            "termConditionTimestamp": timestamp,
            "email": emailAddress,
            "stateProvince": "",
            "city": "",
            "postalCode": "",
            "addressLine1": "",
            "addressLine2": ""
        ]
    }
}
