//
//  Duration.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/24.
//  

import Foundation

extension Duration {
    static func days<T>(_ days: T) -> Duration where T : BinaryInteger {
        return .seconds(days * 3600 * 24)
    }
}
