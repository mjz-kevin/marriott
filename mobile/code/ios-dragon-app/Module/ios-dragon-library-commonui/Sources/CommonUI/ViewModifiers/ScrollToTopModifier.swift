//
//  ScrollToTopModifier.swift
//  CommonUI
//

import SwiftUI

public enum ScrollToTopTarget: Sendable {
    case top
    case offset(y: CGFloat)
    case id(any Hashable & Sendable, anchor: UnitPoint? = .top)
}

struct ScrollToTopModifier<ButtonContent: View>: ViewModifier {
    private let isVisible: Bool
    private let scrollPosition: Binding<ScrollPosition>
    private let onTap: () -> Void
    private let target: () -> ScrollToTopTarget
    private let button: (@escaping () -> Void) -> ButtonContent

    init(
        isVisible: Bool,
        scrollPosition: Binding<ScrollPosition>,
        onTap: @escaping () -> Void,
        target: @escaping () -> ScrollToTopTarget,
        @ViewBuilder button: @escaping (@escaping () -> Void) -> ButtonContent
    ) {
        self.isVisible = isVisible
        self.scrollPosition = scrollPosition
        self.onTap = onTap
        self.target = target
        self.button = button
    }

    func body(content: Content) -> some View {
        content
            .overlay(alignment: .bottom) {
                if isVisible {
                    button(scrollToTarget)
                        .transition(.opacity)
                }
            }
    }

    private func scrollToTarget() {
        onTap()

        withAnimation(.easeOut(duration: 0.3)) {
            switch target() {
            case .top:
                scrollPosition.wrappedValue.scrollTo(edge: .top)
            case .offset(let y):
                scrollPosition.wrappedValue.scrollTo(y: y)
            case .id(let id, let anchor):
                scrollPosition.wrappedValue.scrollTo(id: id, anchor: anchor)
            }
        }
    }
}

public extension View {
    func scrollToTop(
        isVisible: Bool,
        scrollPosition: Binding<ScrollPosition>,
        onTap: @escaping () -> Void = {}
    ) -> some View {
        scrollToTop(
            isVisible: isVisible,
            scrollPosition: scrollPosition,
            onTap: onTap,
            target: { .top }
        )
    }

    func scrollToTop(
        isVisible: Bool,
        scrollPosition: Binding<ScrollPosition>,
        onTap: @escaping () -> Void = {},
        target: @escaping () -> ScrollToTopTarget
    ) -> some View {
        modifier(ScrollToTopModifier(
            isVisible: isVisible,
            scrollPosition: scrollPosition,
            onTap: onTap,
            target: target,
            button: { action in
                Button(action: action) {
                    HStack(spacing: .space.medium) {
                        Image.icon(
                            .china(type: .back_to_top),
                            size: .small
                        )
                        Text(.backToTop)
                            .textStyle(.buttonSmall)
                    }
                    .foregroundStyle(.theme.text.default)
                    .padding(.horizontal, .space.demiXLarge)
                    .padding(.vertical, 12)
                    .background(
                        .theme.background.content,
                        in: Capsule()
                    )
                }
                .buttonStyle(.plain)
                .shadow(type: .shadow01)
                .accessibilityLabel(.backToTop)
            }
        ))
    }

    func scrollToTop<ButtonContent: View>(
        isVisible: Bool,
        scrollPosition: Binding<ScrollPosition>,
        onTap: @escaping () -> Void = {},
        @ViewBuilder button: @escaping (_ action: @escaping () -> Void) -> ButtonContent
    ) -> some View {
        scrollToTop(
            isVisible: isVisible,
            scrollPosition: scrollPosition,
            onTap: onTap,
            target: { .top },
            button: button
        )
    }

    func scrollToTop<ButtonContent: View>(
        isVisible: Bool,
        scrollPosition: Binding<ScrollPosition>,
        onTap: @escaping () -> Void = {},
        target: @escaping () -> ScrollToTopTarget,
        @ViewBuilder button: @escaping (_ action: @escaping () -> Void) -> ButtonContent
    ) -> some View {
        modifier(ScrollToTopModifier(
            isVisible: isVisible,
            scrollPosition: scrollPosition,
            onTap: onTap,
            target: target,
            button: button
        ))
    }
}
