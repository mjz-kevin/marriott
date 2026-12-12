//
//  UIApplication+Util.swift
//  Common
//
//  Created by iwang632 on 2026/3/24.
//

import UIKit

extension UIApplication {
    @MainActor
    public static func openPhone(_ number: String?) {
        if let cleanNumber: String = number?.filter("0123456789+".contains),
           let url: URL = .init(string: "telprompt://\(cleanNumber)"),
           shared.canOpenURL(url) {
            shared.open(url)
        }
    }
    
    @MainActor
    public static func openEmail(_ mail: String?) {
        if let mail: String,
           let url = URL(string: "mailto:\(mail)"), shared.canOpenURL(url) {
            shared.open(url)
        }
    }
}
