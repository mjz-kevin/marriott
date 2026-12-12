//
//  ElevatedTokenErrorData.swift
//  UXL
//
//  Created by Bain Kennedy on 2025-10-28.
//  Copyright © 2025 Marriott International. All rights reserved.
//

import Foundation

/// Normalized representation of elevated token error data from GraphQL responses.
public struct ElevatedTokenErrorData: Sendable, Hashable, Equatable {
    public let sessionId: String?
    public let emailAddress: String?
    public let phones: [PhoneData]
    public let mfaOptions: [String]

    public init(
        sessionId: String?,
        emailAddress: String?,
        phones: [PhoneData],
        mfaOptions: [String]
    ) {
        self.sessionId = sessionId
        self.emailAddress = emailAddress
        self.phones = phones
        self.mfaOptions = mfaOptions
    }
}

public struct PhoneData: Sendable, Hashable, Equatable {
    public let number: PhoneNumberData?
    public let type: String?

    public init(number: PhoneNumberData?, type: String?) {
        self.number = number
        self.type = type
    }
}

public struct PhoneNumberData: Sendable, Hashable, Equatable {
    public let phoneNumber: String?
    public let formatted: String?

    public init(phoneNumber: String?, formatted: String?) {
        self.phoneNumber = phoneNumber
        self.formatted = formatted
    }
}

extension ElevatedTokenErrorData {
    public var primaryPhone: PhoneData? {
        phones.first
    }

    public var supportsEmailMFA: Bool {
        mfaOptions.contains { $0.uppercased().contains("EMAIL") }
    }

    public var supportsSMSMFA: Bool {
        mfaOptions.contains { $0.uppercased().contains("SMS") }
    }

    public var displayPhoneNumber: String? {
        if let formatted = primaryPhone?.number?.formatted, !formatted.isEmpty {
            return formatted
        }
        return primaryPhone?.number?.phoneNumber
    }
}

extension PhoneData {
    public var displayNumber: String? {
        if let formatted = number?.formatted, !formatted.isEmpty {
            return formatted
        }
        return number?.phoneNumber
    }
}
