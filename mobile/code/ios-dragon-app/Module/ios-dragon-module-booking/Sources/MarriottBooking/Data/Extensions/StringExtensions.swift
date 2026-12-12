//
//  StringExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/17.
//

import Foundation
import SwiftUI

extension String {
    static var localizedComma: String {
        ",".localized
    }
    
    static var localizedShortTimeStyle: String {
        "h:mm a".localized
    }
    
    var localized: String {
        NSLocalizedString(self, bundle: .module, comment: "")
    }
    
    var localizedStringResource: LocalizedStringResource {
        .init(stringLiteral: localized)
    }
    
    func localized(with args: CVarArg...) -> String {
        String(format: localized, arguments: args)
    }
    
    func toInt() -> Int? {
        Int(self)
    }
    
    func appendOnCondition(str: String, condition: Bool) -> String {
        condition ? self + str : self
    }
    
    func insertToStart(str: String) -> String {
        str + self
    }
}

extension String: @retroactive View {
    public var body: some View {
        Text(LocalizedStringResource(.init(self), bundle: .module))
    }
}

extension LocalizedStringResource {
    
    var string: String {
        String(localized: self)
    }
}
