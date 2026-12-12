//
//  FormView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 7/21/25.
//

import SwiftUI
import CommonUI

public struct FormView<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    
    @State private var scrollOffset: CGFloat = 0
    
    var title: LocalizedStringResource
    
    var content: () -> Content
    
    public init(_ title: LocalizedStringResource, content: @escaping () -> Content) {
        self.title = title
        self.content = content
    }
    
    public var body: some View {
        TrackableScrollView(title: title) {
            content()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .contentMargins(.horizontal, SpaceToken.appMargin.size)
    }
}
