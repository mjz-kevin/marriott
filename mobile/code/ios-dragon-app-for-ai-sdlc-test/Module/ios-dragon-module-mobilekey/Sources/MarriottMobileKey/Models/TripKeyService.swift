//
//  TripKeyService.swift
//  MarriottMobileKey
//
//  Created by John Suarez on 12/5/25.
//

import Foundation

public struct TripKeyService {
    public var isEligible: Bool = false
//    var status: Lookup<MobileKeyStatus> = .init(code: .none)
    public var keyStatus: MobileKeyStatus = .none
    public var issuedKey: MobileKey?
}
