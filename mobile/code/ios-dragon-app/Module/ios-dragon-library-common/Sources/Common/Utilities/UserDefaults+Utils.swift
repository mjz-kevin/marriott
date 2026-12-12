//
//  UserDefault+Utils.swift
//  Common
//
//  Created by mai092 on 2025/11/17.
//

import Foundation

public extension UserDefaults {
    static func forUser(altCustomerId: String?) -> UserDefaults {
        guard let altCustomerId, !altCustomerId.isEmpty else {
            return UserDefaults(suiteName: "guest") ?? .standard
        }

        let suiteName = "user_\(altCustomerId)"
        return UserDefaults(suiteName: suiteName) ?? .standard
    }

    func hasValue(forKey key: String) -> Bool {
        return object(forKey: key) != nil
    }
    
    func saveBase64Data<T>(obj: T, for key: String) where T : Codable {
        if let dataString: String = try? JSONEncoder().encode(obj).base64EncodedString() {
            set(dataString, forKey: key)
        }
    }
    
    func cachedBase64Data<T>(for key: String) -> T? where T : Codable {
        guard let dataString: String = string(forKey: key), !dataString.isEmpty,
              let data: Data = .init(base64Encoded: dataString),
              let obj: T = try? JSONDecoder().decode(T.self, from: data)
        else { return nil }
        
        return obj
    }
}
