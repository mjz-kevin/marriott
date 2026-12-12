//
//  PrivacyConsentFeature.swift
//  MarriottBooking
//
//  Created by Ethan on 2025/8/14.
//

public struct PrivacyConsentFeature {
    
    public let feature: Feature?
    public let value: String?
    
    public init(feature: Feature?, value: String?) {
        self.feature = feature
        self.value = value
    }
}
