//
//  Biometric+Crypto.swift
//  UXL
//
//  Created by iwang632 on 2026/4/22.
//

import CryptoKit
import Common
import Foundation

let securedCodeCryptoKey: String = "com.marriott.securedCode"

public extension String {
    var encryptionSecuredCode: Data? {
        encryptionData(for: securedCodeSymmetrickKey)
    }
    
    var securedCodeSymmetrickKey: SymmetricKey? {
        guard let keyData = securedCodeCryptoKey.data(using: .utf8) else { return nil }
        return SymmetricKey(data: keyData)
    }
}

public extension Data {
    var decryptionSecuredCode: String? {
        decrypto(for: securedCodeCryptoKey.securedCodeSymmetrickKey)
    }
}
