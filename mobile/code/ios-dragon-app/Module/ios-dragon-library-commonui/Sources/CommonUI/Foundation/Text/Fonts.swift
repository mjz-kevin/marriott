//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/11/24.
//

import SwiftUI

public enum MarriottFontNames: String, CaseIterable {
    case notoSansSC_Bold = "NotoSansSC-Bold"
    case notoSansSC_Medium = "NotoSansSC-Medium"
    case notoSansSC_Regular = "NotoSansSC-Regular"
    case swiss721BT_Bold = "Swiss721BT-Bold"
    case swiss721BT_BoldCondensed = "Swiss721BT-BoldCondensed"
    case swiss721BT_Medium = "Swiss721BT-Medium"
    case swiss721BT_Regular = "Swiss721BT-Regular"
    
    /// File extension which corresponds to the matching font resource file
    var fileExtension: String {
        switch self {
        case .notoSansSC_Bold,
                .notoSansSC_Medium,
                .notoSansSC_Regular,
                .swiss721BT_Medium,
                .swiss721BT_Regular:
            return "ttf"
        case .swiss721BT_Bold,
                .swiss721BT_BoldCondensed:
            return "otf"
        }
    }
}

public extension Font {
    /// Representation of the fonts utilized for typography as outlined in CN Typography (`design-system/tokens/typography.md`).
    /// Fonts are packaged as part of this framework (CommonUI) and must be registered in the consuming application.
    
    /// Registers the fonts for use.  This method must be called to properly utiize the defined fonts packaged in this framework (CommonUI).
    static func registerMarriottFonts() {
        MarriottFontNames.allCases.forEach { marriottFont in
            registerFont(fontName: marriottFont.rawValue, fontExtension: marriottFont.fileExtension)
        }
    }
    
    /// Method for retrieving/utilizing a defined Marriott custom font.  Font weight is not needed, since that is achieved by specific font resource files, and defined by the Marriott font type/name.
    /// - Parameters:
    ///   - name: Marriott font name (type)
    ///   - size: Font size
    /// - Returns: SwiftUI Font with the correct font type, weight, and size based on the given parameters and predefined values
    static func marriott(name: MarriottFontNames, size: CGFloat) -> Font {
        Font.custom(name.rawValue, size: size)
    }
    
    static func marriottUI(name: MarriottFontNames, size: CGFloat) -> UIFont {
        UIFont(name: name.rawValue, size: size) ?? .systemFont(ofSize: size)
    }
}

fileprivate extension Font {
    /// Performs the custom font registration since they are required to be preregistered before use.  Registration is done through Core Graphics to allow font resource files to be packaged in this framework (CommonUI), as opposed to the common way of font registration through an application and Info.plist entry
    /// - Parameters:
    ///   - fontName:  Name of the font resource fie to register
    ///   - fontExtension: File extension for the font resource to register
    static func registerFont(fontName: String, fontExtension: String) {
        guard let fontURL = Bundle.module.url(forResource: fontName, withExtension: fontExtension) else {
            print("Couldn't create font from filename: \(fontName) with extension \(fontExtension)")
            return
        }
        
        
        var error: Unmanaged<CFError>?
        CTFontManagerRegisterFontsForURL(fontURL as CFURL, .process, &error)
    }
}

extension UIFont {
    static func marriott(name: MarriottFontNames, size: CGFloat) -> UIFont {
        UIFont(name: name.rawValue, size: size) ?? UIFont.systemFont(ofSize: size)
    }
}
