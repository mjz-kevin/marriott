//
//  Bundle+Utils.swift
//  Common
//
//  Created by Tao on 2026/3/9.
//  

import Foundation

extension Bundle {
    public var appShortVersion: String? {
        object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String
    }
    
    public var bundleVersion: String? {
        object(forInfoDictionaryKey: "CFBundleVersion") as? String
    }
}

public enum VersionComparator {
    public static func compare(_ lhs: String, _ rhs: String) -> Int? {
        guard let lhsParts = versionParts(lhs),
              let rhsParts = versionParts(rhs) else { return nil }

        let maxCount = max(lhsParts.count, rhsParts.count)

        for index in 0..<maxCount {
            let left = index < lhsParts.count ? lhsParts[index] : 0
            let right = index < rhsParts.count ? rhsParts[index] : 0

            if left < right { return -1 }
            if left > right { return 1 }
        }

        return 0
    }

    private static func versionParts(_ version: String) -> [Int]? {
        let parts = version.split(separator: ".", omittingEmptySubsequences: false)
        guard !parts.isEmpty else { return nil }

        var values: [Int] = []
        values.reserveCapacity(parts.count)

        for part in parts {
            guard let value = Int(part), value >= 0 else { return nil }
            values.append(value)
        }

        return values
    }
}
