//
//  LocalePreviewTrait.swift
//  CommonUI
//
//  Created by Ethan on 2025/8/15.
//

import SwiftUI

enum LocalePreview: String {
    case english = "en_US"
    case chinese = "zh_CN"
    
    var locale: Locale {
        Locale(identifier: self.rawValue)
    }
}

struct LocalePreviewTrait: PreviewModifier {
    var localePreview: LocalePreview
    
    @State private var loadedFonts = false
    
    func body(content: Content, context: Void) -> some View {
        ZStack {
            if loadedFonts {
                content
                    .environment(\.locale, localePreview.locale)
            }
        }
        .task {
            Font.registerMarriottFonts()
            loadedFonts = true
        }
    }
}

public extension PreviewTrait where T == Preview.ViewTraits {
    static var english: Self = .modifier(LocalePreviewTrait(localePreview: .english))
    static var chinese: Self = .modifier(LocalePreviewTrait(localePreview: .chinese))
}
