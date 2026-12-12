//
//  BadgeViewModifier.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/16.
//  

import SwiftUI
import CommonUI

struct BadgeViewModifier<Badge: View>: ViewModifier {
    let badgeView: Badge
    
    func body(content: Content) -> some View {
        content.overlay(alignment: .topTrailing) {
            ForEach(subviews: badgeView) { subview in
                subview
                    .padding(.vertical, with: .spaceSmall)
                    .padding(.horizontal, with: .spaceMedium)
                    .background {
                        Capsule()
                            .fill(.theme.background.bonvoyWhite)
                            .strokeBorder(.theme.border.default)
                    }
                    .offset(x: 2, y: -2)
            }
        }
    }
}

extension View {
    @ViewBuilder
    func badge<Badge: View>(@ViewBuilder _ badge: () -> Badge) -> some View {
        modifier(BadgeViewModifier(badgeView: badge()))
    }
}

