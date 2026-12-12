//
//  String+Crypto.swift
//  Common
//
//  Created by iwang632 on 2026/4/22.
//

import CryptoKit
import Foundation

public extension String {
    func encryptionData(for key: SymmetricKey?) -> Data? {
        guard let valueData = data(using: .utf8), let key else { return nil }
        guard let sealedBox = try? AES.GCM.seal(valueData, using: key),
             let encryptedData = sealedBox.combined else { return nil }
        return encryptedData
    }
}

public extension Data {
    func decrypto(for key: SymmetricKey?) -> String? {
        guard let key, let sealedBox = try? AES.GCM.SealedBox(combined: self),
              let decryptedData = try? AES.GCM.open(sealedBox, using: key) else { return nil }
        return String(data: decryptedData, encoding: .utf8)
    }
}
