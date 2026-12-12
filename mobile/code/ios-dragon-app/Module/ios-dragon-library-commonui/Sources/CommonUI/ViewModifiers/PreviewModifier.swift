//
//  PreviewModifier.swift
//  Common
//
//  Created by Bain Kennedy on 1/27/25.
//

import SwiftUI

struct LocalePreviewModifier: ViewModifier {
    @Environment(\.colorTheme) var colorTheme
    @State var loadedFonts = false
    @State var identifier: String = "zh_CN"
   
    var showControl: Bool = true
    
    func body(content: Content) -> some View {
        VStack {
            if loadedFonts {
                if showControl {
                    Picker("Language", selection: $identifier) {
                        Text("EN").tag("en_US")
                        Text("CN").tag("zh_CN")
                    }
                    .pickerStyle(.segmented)
                    .padding()
                    
                }
                content
                    .environment(\.locale, .init(identifier: identifier))
            }
        }
        .accentColor(colorTheme.textColor.defaultText.colorValue)
        .task {
            Font.registerMarriottFonts()
//            await MainActor.run {
//                UINavigationBar.appearance().largeTitleTextAttributes = [ .font : Font.marriott(name: .swiss721BT_Medium, size: 30)]
//            }
            loadedFonts = true
        }
    }
}

public extension View {
    /// This is used to load fonts and change the default locale.
    ///
    /// - Parameter defaultLocaleIdentifier: The Locale Identifier String (Locale: "zh_CN")
    /// - Parameter showControl: Show a control at top to change locale.
    func previewLocale(_ defaultLocaleIdentifier: String = "zh_CN", showControl: Bool = false) -> some View {
        self
            .modifier(LocalePreviewModifier(identifier: defaultLocaleIdentifier, showControl: showControl))

    }
}
