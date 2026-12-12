//
//  Utils.swift
//  Common
//
//  Created by mai092 on 2026/2/2.
//

import Foundation

func unwrap(_ value: Any) -> Any {
    (value as? AnyHashable)?.base ?? value
}

func hexString(from raw: Any?) -> String? {
    guard let raw else { return nil }
    let v = unwrap(raw)

    if let s = v as? String {
        let t = s.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !t.isEmpty else { return nil }

        if t.range(of: #"[A-Fa-f]"#, options: .regularExpression) != nil {
            return t.lowercased()
        }

        if t.range(of: #"^\d+$"#, options: .regularExpression) != nil,
           let dec = Int64(t) {
            return String(dec, radix: 16)
        }

        return nil
    }

    if let i = v as? Int { return String(i, radix: 16) }
    if let i64 = v as? Int64 { return String(i64, radix: 16) }
    if let i32 = v as? Int32 { return String(Int64(i32), radix: 16) }
    if let u = v as? UInt { return String(u, radix: 16) }
    if let n = v as? NSNumber { return String(n.int64Value, radix: 16) }

    return nil
}
