//
//  CreateAwardRequestResponse.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/15/25.
//

import CommonData

enum CreateAwardRequestSuccess {
    case withRequest(AwardRequest)
    case needsAwardRequestsRefresh
}

enum CreateAwardRequestError: Error, Sendable {
    case invalidInput(message: String?)
    case notFound(message: String?)
    case notModifiable(message: String?)
    case unknown(code: String?, message: String?)
}
