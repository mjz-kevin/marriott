//
//  TextExtension.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/7/26.
//

import SwiftUI

// SwiftUI View Localization
extension Text {
    init(localized key: String, _ arguments: CVarArg...) {
        if arguments.isEmpty {
            self.init(LocalizedStringKey(key), bundle: .module)
        } else {
            let str = String(format: key.localized, arguments: arguments)
            self.init(LocalizedStringKey(str), bundle: .module)
        }
    }
}

extension LocalizedStringResource.BundleDescription {
    static let module: LocalizedStringResource.BundleDescription = .atURL(Bundle.module.bundleURL)
}
