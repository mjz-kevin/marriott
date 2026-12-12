//
//  File.swift
//  Common
//
//  Created by Sebastian Dombrowski on 9/22/25.
//

import Foundation

extension LocalizedStringResource {
    public func toString() -> String {
        String(localized: self)
    }
}
