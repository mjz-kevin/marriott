//
//  ScrollableHStack.swift
//  CommonUI
//
//  Created by Bain Kennedy on 10/22/24.
//

import SwiftUI

/// Horizontal Collection View as defined in https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=7023-4625&node-type=rounded_rectangle&m=dev
/// a-collection-hstacked
/// Primary View is ScrollView with embedded LazyHStack
public struct ScrollableHStack<Content: View>: View {
    var type: ScrollableHStackType
    var content: () -> Content
    
    /// - Parameter type: ScrollableHStackType
    /// - Parameter content: Contents of HStack
    public init(type: ScrollableHStackType, content: @escaping () -> Content) {
        self.type = type
        self.content = content
    }
    
    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(alignment: .top, spacing: type.spacing) {
                content()
            }
            .scrollTargetLayout()
        }
        .scrollTargetBehavior(.viewAligned)
        .scrollIndicators(.never)
    }
}


public enum ScrollableHStackType {
    case fixedWidthMedium
    case fixedWidthLarge
    case fullWidthResponsive(margin: CGFloat)
    
    var spacing: CGFloat {
        switch self {
        case .fixedWidthMedium: return SpaceToken.spaceMedium.size
        case .fixedWidthLarge: return SpaceToken.spaceLarge.size
        case .fullWidthResponsive(let margin): return margin * 0.5
        }
    }
}



#Preview("Fixed Width Medium") {
    let colors: [Color] = ColorPaletteToken.Standard.allCases.map { $0.colorValue }
    
    
    ScrollableHStack(type: .fixedWidthLarge) {
        ForEach(colors, id: \.self) { color in
            RoundedRectangle(cornerRadius: 10.0)
                .frame(width: 150, height: 150)
                .foregroundStyle(color)
                .shadow(type: .shadow05)
                .padding(.vertical)
        }
    }
    .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
    .padding(.vertical)

}

#Preview("Fixed Width Large") {
    ScrollableHStack(type: .fixedWidthMedium) {
        ForEach(1...10, id: \.self) { num in
            Label(
                title: {
                    HStack {
                        Text("Item \(num)")
                    }
                },
                icon: {
                    Image(icon: .hospitality(type: .airport))
                }
            )
            .frame(width: 150)
            .padding()
            .overlay {
                RoundedRectangle(cornerRadius: 10.0)
                    
                    .stroke(lineWidth: 1.5)
                    .foregroundStyle(Color.standard.base10)
            }
        }
    }
    .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
}


#Preview("Full Width Responsive") {
    let colors: [Color] = ColorPaletteToken.Standard.allCases.map { $0.colorValue }
    let padding: CGFloat = SpaceToken.spaceXLarge.size
    
    ScrollableHStack(type: .fullWidthResponsive(margin: padding)) {
        ForEach(colors, id: \.self) { color in
            Rectangle()
                .containerRelativeFrame(.horizontal)
                .frame(height: 150)
                .foregroundStyle(color)
                .clipShape(RoundedRectangle(cornerRadius: 10))
                .shadow(type: .shadow05)
                .padding(.vertical, 20)
        }
    }
    .safeAreaPadding(.horizontal, padding)
    .padding(.vertical)
    
}
