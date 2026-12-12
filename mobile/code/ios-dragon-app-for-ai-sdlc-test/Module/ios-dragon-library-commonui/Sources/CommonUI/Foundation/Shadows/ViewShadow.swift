//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/17/24.
//

import SwiftUI

/// Shadow view modifier implementation (drop shadows) as outlined in https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=329-13265&m=dev
public struct ViewShadowModifier: ViewModifier {
    /// Defines types of shadows supported
    public enum ShadowType: CaseIterable, Equatable {
        case shadow01
        case shadow02
        case shadow03
        case shadow04
        case shadow05
        case none
        
        /// Required values for drawing a shadow
        ///  - Parameter x: X offset
        ///  - Parameter y: Y offset
        ///  - Parameter radius: Blur amount
        ///  - Parameter color: Shadow color
        var values: [(x: CGFloat, y: CGFloat, radius: CGFloat, color: Color)] {
            switch self {
            case .shadow01:
                return [(x: 0, y: 7, radius: 20, color: Color("shadow01", bundle: .module))]
            case .shadow02:
                return [(x: 0, y: 4, radius: 20, color: Color("shadow02", bundle: .module))]
            case .shadow03:
                return [(x: 0, y: 4, radius: 14, color: Color("shadow03", bundle: .module))]
            case .shadow04:
                return [(x: 0, y: 2, radius: 10, color: Color("shadow04", bundle: .module))]
            case .shadow05:
                return [(x: 0, y: 4, radius: 4, color: Color("shadow05_01", bundle: .module)),
                        (x: 0, y: 4, radius: 4, color: Color("shadow05_02", bundle: .module)),
                        (x: 1, y: 4, radius: 10, color: Color("shadow05_03", bundle: .module))
                ]
            case .none:
                return [(x: 0, y: 0, radius: 0, color: Color.clear)]
            }
        }
    }
    
    private let shadowType: ShadowType
    
    init(_ shadowType: ShadowType) {
        self.shadowType = shadowType
    }
    
    public func body(content: Content) -> some View {
        if shadowType == .shadow05 {
            content
                .shadow(color: shadowType.values[0].color, radius: shadowType.values[0].radius, x: shadowType.values[0].x, y: shadowType.values[0].y)
                .shadow(color: shadowType.values[1].color, radius: shadowType.values[1].radius, x: shadowType.values[1].x, y: shadowType.values[1].y)
                .shadow(color: shadowType.values[2].color, radius: shadowType.values[2].radius, x: shadowType.values[2].x, y: shadowType.values[2].y)
        } else if shadowType == .none {
            content
        } else {
            content
                .shadow(color: shadowType.values[0].color, radius: shadowType.values[0].radius, x: shadowType.values[0].x, y: shadowType.values[0].y)
        }
    }
}

// MARK: - View Extension
public extension View {
    /// .shadow view modifier.  Applies a drop shadow to a view which maps to one of the defined shadow tokens
    /// - Parameter type: Shadow Type (token)
    /// - Returns: View with a shadow applied
    func shadow(type: ViewShadowModifier.ShadowType) -> some View {
        modifier(ViewShadowModifier(type))
    }
}
