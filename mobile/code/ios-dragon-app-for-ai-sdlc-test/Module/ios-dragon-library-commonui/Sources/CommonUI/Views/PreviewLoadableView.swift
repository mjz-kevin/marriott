//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 1/6/25.
//

import SwiftUI

/// Wrapper view for previews to automatically load the Marriott Fonts
public struct PreviewLoadableView<Content: View>: View {
    @State var fontsLoaded = false
    let content: () -> Content
    
    public init(content: @escaping () -> Content) {
        self.content = content
    }
    
    public var body: some View {
        VStack {
            if fontsLoaded {
                content()
            }
        }
        .onAppear {
            Font.registerMarriottFonts()
            fontsLoaded = true
        }
    }
}

#Preview {
    PreviewLoadableView {
        Text("Hello World")
            .textStyle(.bodyLarge)
    }
}


// View Modifier for preview font loading
public struct PreviewFontLoadingModifier: ViewModifier {
    public func body(content: Content) -> some View {
        PreviewLoadableView {
            content
        }
    }
}

public extension View {
    func previewFontLoading() -> some View {
        modifier(PreviewFontLoadingModifier())
    }
}
