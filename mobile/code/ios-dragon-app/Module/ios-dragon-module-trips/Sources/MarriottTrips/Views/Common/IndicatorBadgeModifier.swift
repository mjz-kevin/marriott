//
//  IndicatorBadgeModifier.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/25/25.
//

import SwiftUI
import CommonUI

public enum IndicatorBadgeSize {
    /// 10x10
    case small
    /// 12x12
    case large

    var dimension: CGFloat {
        switch self {
        case .small: return 10
        case .large: return 12
        }
    }
}

public enum IndicatorBadgePlacement {
    case cornerOverlap
    case insideCorner

    func alignment() -> Alignment {
        return .topTrailing
    }

    func offset(for size: CGFloat) -> CGSize {
        switch self {
        case .cornerOverlap:
            return CGSize(width: size * 0.3, height: -size * 0.3)
        case .insideCorner:
            let padding = size * 0.4
            return CGSize(
                width: -(size/2 + padding),
                height: size/2 + padding
            )
        }
    }
}

struct IndicatorBadge: View {
    let size: IndicatorBadgeSize
    @Environment(\.colorTheme) var theme
    
    var body: some View {
        Circle()
            .fill(.theme.background.messageError)
            .frame(width: size.dimension, height: size.dimension)
    }
}

struct IndicatorBadgeModifier: ViewModifier {
    let isVisible: Bool
    let size: IndicatorBadgeSize
    let alignment: Alignment
    let offset: CGSize

    @Environment(\.colorTheme) var theme

    func body(content: Content) -> some View {
        content
            .overlay(alignment: alignment) {
                if isVisible {
                   IndicatorBadge(size: size)
                        .offset(offset)
                        .allowsHitTesting(false)
                }
            }
    }
}

public extension View {
    // Explicit control
    func indicatorBadge(
        isVisible: Bool = true,
        size: IndicatorBadgeSize = .small,
        alignment: Alignment = .topTrailing,
        offset: CGSize = .zero
    ) -> some View {
        modifier(IndicatorBadgeModifier(
            isVisible: isVisible,
            size: size,
            alignment: alignment,
            offset: offset
        ))
    }

    // Preset convenience
    func indicatorBadge(
        isVisible: Bool = true,
        size: IndicatorBadgeSize = .small,
        placement: IndicatorBadgePlacement = .cornerOverlap
    ) -> some View {
        modifier(IndicatorBadgeModifier(
            isVisible: isVisible,
            size: size,
            alignment: placement.alignment(),
            offset: placement.offset(for: size.dimension)
        ))
    }
}

//#Preview {
//    VStack(spacing: 40) {
//        HStack(spacing: 30) {
////            RoundedRectangle(cornerRadius: 12)
//            Rectangle()
//                .fill(Color.blue.opacity(0.2))
//                .frame(width: 80, height: 80)
//                .indicatorBadge(size: .large)
//                .overlay {
//                    Text("Large")
//                        .font(.caption)
//                }
//
////            RoundedRectangle(cornerRadius: 12)
//            Rectangle()
//                .fill(Color.green.opacity(0.2))
//                .frame(width: 80, height: 80)
//                .indicatorBadge(size: .small)
//                .overlay {
//                    Text("Small")
//                        .font(.caption)
//                }
//        }
//
//        HStack(spacing: 30) {
//            Image(systemName: "bell.fill")
//                .font(.largeTitle)
//                .foregroundColor(.gray)
//                .frame(width: 60, height: 60)
//                .background(Color.gray.opacity(0.1))
//                .cornerRadius(10)
//                .indicatorBadge()
//
//            Image(systemName: "envelope.fill")
//                .font(.largeTitle)
//                .foregroundColor(.gray)
//                .frame(width: 60, height: 60)
//                .background(Color.gray.opacity(0.1))
//                .cornerRadius(10)
//                .indicatorBadge(isVisible: false)
//                .overlay(alignment: .bottom) {
//                    Text("Hidden")
//                        .font(.caption2)
//                        .offset(y: 20)
//                }
//        }
//
//        Text("Notification Card")
//            .padding()
//            .frame(width: 200, height: 100)
//            .background(Color.orange.opacity(0.2))
//            .cornerRadius(16)
//            .indicatorBadge()
//    }
//    .padding()
//}
