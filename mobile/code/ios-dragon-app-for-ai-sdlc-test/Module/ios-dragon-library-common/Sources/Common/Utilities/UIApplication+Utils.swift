//
//  UIApplication+Util.swift
//  Common
//
//  Created by iwang632 on 2026/3/24.
//

import UIKit

extension UIApplication {
    @MainActor
    public static func openEmail(_ mail: String?) {
        if let mail: String,
           let url = URL(string: "mailto:\(mail)"), shared.canOpenURL(url) {
            shared.open(url)
        }
    }
}
