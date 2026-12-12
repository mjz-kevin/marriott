//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/14/24.
//

import SwiftUI

/// Border Style view modifier implementation as outlined in https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=329-13265&m=dev
public struct BorderStyleModifier: ViewModifier {
    
    /// Defines types of borders supported
    public enum BorderStyle: CaseIterable {
        case borderStyleSolid
        case borderStyleDotted
        
        /// Border dash values (size of dash/dot and spacing)
        public var borderDash: [CGFloat] {
            switch self {
            case .borderStyleSolid:
                return [1, 0]
            case .borderStyleDotted:
                return [2, 6]
            }
        }
    }
    
    /// Defines types of border widths supported
    public enum BorderWidth: CaseIterable {
        case borderWidthHairline
        case borderWidthThin
        case borderWidthStandard
        case borderWidthMedium
        case borderWidthThick
        
        /// Border width values
        public var width: CGFloat {
            switch self {
            case .borderWidthHairline:
                return 0.5
            case .borderWidthThin:
                return 1
            case .borderWidthStandard:
                return 1.5
            case .borderWidthMedium:
                return 2
            case .borderWidthThick:
                return 4
            }
        }
    }
    
    /// Defines types of border radii
    public enum BorderRadius: CaseIterable, Equatable {
        case borderRadiusXXSmall
        case borderRadiusXSmall
        case borderRadiusSmall
        case borderRadiusMedium
        case borderRadiusLarge
        case borderRadiusXLarge
        case borderRadiusCircle(radius: CGFloat)
        case borderRadiusCardSharp
        case borderRadiusCardDefault
        case borderRadiusCardSmall
        
        /// Border Radius values
        public var radius: CGFloat {
            switch self {
            case .borderRadiusXXSmall:
                return 2
            case .borderRadiusXSmall:
                return 4
            case .borderRadiusSmall:
                return 6
            case .borderRadiusMedium:
                return 8
            case .borderRadiusLarge:
                return 14
            case .borderRadiusXLarge:
                return 24
            case .borderRadiusCircle(let radius):
                return radius / 2
            case .borderRadiusCardSharp:
                return 0
            case .borderRadiusCardDefault:
                return 14
            case .borderRadiusCardSmall:
                return 6
            }
        }
        
        /// CaseIterable conformance
        public static var allCases: [BorderStyleModifier.BorderRadius] {
            [.borderRadiusXXSmall, .borderRadiusXSmall, .borderRadiusSmall, .borderRadiusMedium, .borderRadiusLarge, .borderRadiusXLarge, .borderRadiusCircle(radius: 0), .borderRadiusCardSharp, .borderRadiusCardDefault, .borderRadiusCardSmall]
        }
        
        /// Equatable conformance
        static public func == (lhs: BorderStyleModifier.BorderRadius, rhs: BorderStyleModifier.BorderRadius) -> Bool {
            switch (lhs, rhs) {
            case (.borderRadiusXXSmall, .borderRadiusXXSmall):
                return true
            case (.borderRadiusXSmall, .borderRadiusXSmall):
                return true
            case (.borderRadiusSmall, .borderRadiusSmall):
                return true
            case (.borderRadiusMedium, .borderRadiusMedium):
                return true
            case (.borderRadiusLarge, .borderRadiusLarge):
                return true
            case (.borderRadiusXLarge, .borderRadiusXLarge):
                return true
            case (.borderRadiusCircle(let lhsRadius), .borderRadiusCircle(let rhsRadius)):
                return lhsRadius == rhsRadius
            case (.borderRadiusCardSharp, .borderRadiusCardSharp):
                return true
            case (.borderRadiusCardDefault, .borderRadiusCardDefault):
                return true
            case (.borderRadiusCardSmall, .borderRadiusCardSmall):
                return true
            default:
                return false
            }
        }
    }
    
    let color: Color
    let borderStyle: BorderStyle
    let borderWidth: BorderWidth
    let borderRadius: BorderRadius
    
    init(color: Color, borderStyle: BorderStyle, borderWidth: BorderWidth, borderRadius: BorderRadius) {
        self.color = color
        self.borderStyle = borderStyle
        self.borderWidth = borderWidth
        self.borderRadius = borderRadius
    }
    
    public func body(content: Content) -> some View {
        content
            .overlay {
                switch borderStyle {
                case .borderStyleSolid:
                    RoundedRectangle(cornerRadius: borderRadius.radius)
                        .strokeBorder(color, lineWidth: borderWidth.width)
                case .borderStyleDotted:
                    RoundedRectangle(cornerRadius: borderRadius.radius)
                        .strokeBorder(color, style: StrokeStyle(lineWidth: borderWidth.width, dash: borderStyle.borderDash))
                }
                    
            }
    }
}

/// Generic Border Style view modifier that accepts any ShapeStyle
public struct BorderShapeStyleModifier<S: ShapeStyle>: ViewModifier {
    let style: S
    let borderStyle: BorderStyleModifier.BorderStyle
    let borderWidth: BorderStyleModifier.BorderWidth
    let borderRadius: BorderStyleModifier.BorderRadius
    
    init(style: S, borderStyle: BorderStyleModifier.BorderStyle, borderWidth: BorderStyleModifier.BorderWidth, borderRadius: BorderStyleModifier.BorderRadius) {
        self.style = style
        self.borderStyle = borderStyle
        self.borderWidth = borderWidth
        self.borderRadius = borderRadius
    }
    
    public func body(content: Content) -> some View {
        content
            .overlay {
                switch borderStyle {
                case .borderStyleSolid:
                    RoundedRectangle(cornerRadius: borderRadius.radius)
                        .strokeBorder(style, lineWidth: borderWidth.width)
                case .borderStyleDotted:
                    RoundedRectangle(cornerRadius: borderRadius.radius)
                        .strokeBorder(style, style: StrokeStyle(lineWidth: borderWidth.width, dash: borderStyle.borderDash))
                }
            }
    }
}

// MARK: - View Extension
public extension View {
    /// .border view modifier.  Applies a border to a view which maps to the appropriate token definitions.  Applies the border to the view using an overlay with a shape
    /// - Parameters:
    ///   - color: Border color
    ///   - borderStyle: Border Style Type (token); solid or dashed
    ///   - borderWidth: Border Width Type (token)
    ///   - borderRadius: Border Radius Type (token)
    /// - Returns: View with the border applied
    func border(color: Color, borderStyle: BorderStyleModifier.BorderStyle, borderWidth: BorderStyleModifier.BorderWidth, borderRadius: BorderStyleModifier.BorderRadius) -> some View {
        modifier(BorderShapeStyleModifier(style: color, borderStyle: borderStyle, borderWidth: borderWidth, borderRadius: borderRadius))
    }
    
    /// .border view modifier that accepts any ShapeStyle.
    /// - Parameters:
    ///   - style: Border color (can be Color, ThemeStyle, or any ShapeStyle)
    ///   - borderStyle: Border Style Type (token); solid or dashed
    ///   - borderWidth: Border Width Type (token)
    ///   - borderRadius: Border Radius Type (token)
    /// - Returns: View with the border applied
    func border<S: ShapeStyle>(_ style: S, borderStyle: BorderStyleModifier.BorderStyle, borderWidth: BorderStyleModifier.BorderWidth, borderRadius: BorderStyleModifier.BorderRadius) -> some View where S: ShapeStyle {
        modifier(BorderShapeStyleModifier(style: style, borderStyle: borderStyle, borderWidth: borderWidth, borderRadius: borderRadius))
    }
}

public extension RoundedRectangle {
    static var withCircle: Self {
        RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000).radius)
    }
    
}
