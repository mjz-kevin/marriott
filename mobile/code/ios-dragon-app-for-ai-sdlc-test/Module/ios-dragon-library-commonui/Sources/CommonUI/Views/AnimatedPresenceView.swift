//
//  AnimatedPresenceView.swift
//  CommonUI
//
//  Created by Tao on 2026/8/25.
//  

import SwiftUI

public struct AnimatedPresenceView<Content: View>: View, @MainActor Animatable {
    let animation: Animation
    
    @ViewBuilder var content: Content
    
    @State var height: CGFloat = 0
    @State var inteporate: CGFloat = 0
    
    
    public init(animation: Animation = .default, @ViewBuilder content: () -> Content) {
        self.animation = animation
        self.content = content()
    }
    
    public var body: some View {
        VisibleHeightLayout(visibleHeight: inteporate) {
            content
                .onGeometryChange(for: CGFloat.self, of: \.size.height) { newValue in
                    withAnimation(animation) {
                        self.height = newValue
                    }
                }
        }
        .modifier(AnimationValueReader(value: height))
        .onPreferenceChange(AnimationValueKey.self) { value in
            inteporate = value
        }
    }
}

@MainActor
struct VisibleHeightLayout: @preconcurrency Layout {
    let visibleHeight: CGFloat
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard let targetView = subviews.first else { return .zero }
        return CGSize(
            width: targetView.sizeThatFits(proposal).width,
            height: visibleHeight
        )
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        guard let targetView = subviews.first else { return }
        targetView.place(
            at: bounds.origin,
            proposal: ProposedViewSize(
                targetView.sizeThatFits(proposal)
            )
        )
    }
}

private struct AnimationValueKey: SwiftUI.PreferenceKey {
    static let defaultValue: Double = 0
    static func reduce(value: inout Double, nextValue: () -> Double) {
        value = nextValue()
    }
}

private struct AnimationValueReader: ViewModifier, @MainActor Animatable {
    var value: Double
    var animatableData: Double {
        get { value }
        set { value = newValue }
    }
    func body(content: Content) -> some View {
        content.preference(
            key: AnimationValueKey.self,
            value: value
        )
    }
}

