//
//  FastOutSlowInEasing.swift
//  CommonUI
//

import CoreGraphics

/// Cubic ease-in-out curve matching Android `FastOutSlowInEasing`.
enum FastOutSlowInEasing {
    static func transform(_ value: CGFloat) -> CGFloat {
        if value <= 0 { return 0 }
        if value >= 1 { return 1 }
        if value < 0.5 {
            return 4 * value * value * value
        }
        let adjusted = -2 * value + 2
        return 1 - (adjusted * adjusted * adjusted) / 2
    }
}
