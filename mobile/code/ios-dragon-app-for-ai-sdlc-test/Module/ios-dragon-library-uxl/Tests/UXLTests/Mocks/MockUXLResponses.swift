//
//  MockUXLResponses.swift
//  UXL
//
//  Created by Bain Kennedy on 1/29/25.
//

import Foundation

enum MockUXLResponse: String {
    case dragonSignInRequireOTP
    case dragonChallengeSessionExpired
    
    var jsonURL: URL?  {
        let bundle = Bundle.module
        return bundle.url(forResource: self.rawValue, withExtension: "json")
    }
}
