//
//  Footer.swift
//  CommonUI
//
//  Created by Paul Kim on 10/16/25.
//

import SwiftUI

// MARK: - Footer Modifier

struct FooterModifier<FooterContent: View>: ViewModifier {
    
    let footerContent: FooterContent
    @State private var toolbarVisibility: Visibility = .hidden

    func body(content: Content) -> some View {
        content
            .hideBonvoyTabBar()
            .safeAreaInset(edge: .bottom) {
                VStack(spacing: 0) {
                    HorizontalDivider()

                    footerContent
                        .safeAreaPadding(.horizontal, .space.xLarge)
                }
                .background(.theme.background.content)
            }
    }
}

extension View {
    /// Footer modifier that displays content in a safe area inset at the bottom of the screen.
    ///
    /// This is the most flexible footer option, allowing any custom content to be placed in the footer area.
    /// The footer includes a divider line at the top and white background.
    ///
    /// - Parameter content: The custom content to display in the footer
    /// - Returns: A view with the footer content inserted at the bottom
    @ViewBuilder
    public func footer<Content: View>(
        @ViewBuilder content: () -> Content
    ) -> some View {
        modifier(FooterModifier(footerContent: content()))
    }
}


//
//fileprivate extension FooterConfiguration {
//    var displayName: String {
//        switch self {
//        case .standard: return "Standard"
//        case .bodyText: return "Body Text"
//        case .tertiaryButton: return "Tertiary"
//        case .bodyAndTertiary: return "Body & Tertiary"
//        case .checkbox: return "Checkbox"
//        case .onboarding: return "Onboarding"
//        case .price: return "Price"
//        }
//    }
//
//    var buttonTitle: LocalizedStringResource {
//        switch self {
//        case .standard, .bodyText, .tertiaryButton, .bodyAndTertiary, .checkbox:
//            return "Continue"
//        case .onboarding:
//            return "Next"
//        case .price:
//            return "Select Room"
//        }
//    }
//}
