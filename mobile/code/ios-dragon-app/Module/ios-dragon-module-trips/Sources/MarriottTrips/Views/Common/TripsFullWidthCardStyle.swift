//
//  FullWidthCardStyle.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/5/6.
//

import SwiftUI

struct TripsFullWidthCardStyle<BackgroundStyle: ShapeStyle>: ViewModifier {
    var background: BackgroundStyle
    
    public func body(content: Content) -> some View {
        content
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, with: .demiXLarge)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(background)
            .shadow(type: .shadow02)
    }
}

extension View {
    func fullWidthCardStyle<BackgroundStyle: ShapeStyle>(with content: BackgroundStyle) -> some View {
        modifier(TripsFullWidthCardStyle(background: content))
    }
}

#Preview {
    Text("Hello World!")
        .fullWidthCardStyle(with: .background)
}
