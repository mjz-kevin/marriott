//
//  SearchResultsMapPinShape.swift
//  MarriottSearch
//

import SwiftUI
import CommonUI

/// Pin chrome: rounded rect (`borderRadius-m`) + fixed centered pointer.
/// Bubble stretches with the rect; pointer keeps design proportions so width growth
/// never flattens the tip.
struct SearchResultsMapPinShape: InsettableShape {
    /// ViewBox from MapPin SVG (pointer geometry reference).
    static let size = CGSize(width: 34, height: 32)
    /// Bubble bottom edge in the viewBox. Pointer cubics are authored in this space (Y 24…32).
    private static let pathBubbleHeight: CGFloat = 24
    /// Layout bubble height (compact-x / minimized unselected). Independent of path Y.
    static let bubbleHeight: CGFloat = 24
    /// 4×2 brand logo box on the standard pin. `BrandLogoImage` has no intrinsic size.
    static let brandLogoHeight: CGFloat = 30
    /// Minimum chrome width for the standard-zoom pin layout.
    static let standardMinWidth: CGFloat = 108
    static let chromeStrokeLineWidth: CGFloat = 1
    /// Icon-only badge offset from `topTrailing` alignment (y is applied negated).
    static let standardIconOnlyBadgeTopOffset: CGFloat = 2
    static let standardIconOnlyBadgeTrailingOffset: CGFloat = 4
    /// Pointer shoulder attachments on the bubble bottom edge (viewBox x).
    static let pointerLeadingX: CGFloat = 10
    static let pointerTrailingX: CGFloat = 24

    /// Fixed pointer height (8pt). Do not derive from `size.height - bubbleHeight`
    /// — those constants live in different spaces.
    static let pointerHeight: CGFloat = size.height - pathBubbleHeight

    var cornerRadius: CGFloat = .borderRadius.medium
    var insetAmount: CGFloat = 0

    func inset(by amount: CGFloat) -> SearchResultsMapPinShape {
        var copy = self
        copy.insetAmount += amount
        return copy
    }

    func path(in rect: CGRect) -> Path {
        let drawRect = rect.insetBy(dx: insetAmount, dy: insetAmount)
        guard drawRect.width > 0, drawRect.height > 0 else { return Path() }

        let pointerHeight = min(max(Self.pointerHeight, 0), max(drawRect.height * 0.25, 0))
        let bubbleRect = CGRect(
            x: drawRect.minX,
            y: drawRect.minY,
            width: drawRect.width,
            height: max(drawRect.height - pointerHeight, 0)
        )
        let radius = min(cornerRadius, bubbleRect.height / 2, bubbleRect.width / 2)
        let pointerScale = pointerHeight / Self.pointerHeight
        let midX = bubbleRect.midX
        let viewBoxMidX = Self.size.width / 2

        /// Pointer cubics stay uniformly scaled about the bubble center (viewBox).
        func pointerPoint(x: CGFloat, y: CGFloat) -> CGPoint {
            CGPoint(
                x: midX + (x - viewBoxMidX) * pointerScale,
                y: bubbleRect.maxY + (y - Self.pathBubbleHeight) * pointerScale
            )
        }

        var path = Path()

        // Rounded bubble — absolute corner radius (not viewBox-Y-scaled).
        path.move(to: CGPoint(x: bubbleRect.minX + radius, y: bubbleRect.minY))
        path.addLine(to: CGPoint(x: bubbleRect.maxX - radius, y: bubbleRect.minY))
        path.addArc(
            center: CGPoint(x: bubbleRect.maxX - radius, y: bubbleRect.minY + radius),
            radius: radius,
            startAngle: .degrees(-90),
            endAngle: .degrees(0),
            clockwise: false
        )
        path.addLine(to: CGPoint(x: bubbleRect.maxX, y: bubbleRect.maxY - radius))
        path.addArc(
            center: CGPoint(x: bubbleRect.maxX - radius, y: bubbleRect.maxY - radius),
            radius: radius,
            startAngle: .degrees(0),
            endAngle: .degrees(90),
            clockwise: false
        )

        // Bottom edge → pointer (exact SVG cubics, fixed scale)
        path.addLine(to: pointerPoint(x: Self.pointerTrailingX, y: Self.pathBubbleHeight))
        path.addCurve(
            to: pointerPoint(x: 21.4668, y: 25.1729),
            control1: pointerPoint(x: 23.2157, y: 24),
            control2: pointerPoint(x: 21.7913, y: 24.4589)
        )
        path.addCurve(
            to: pointerPoint(x: 18.8203, y: 30.8242),
            control1: pointerPoint(x: 21.4427, y: 25.2237),
            control2: pointerPoint(x: 19.5264, y: 29.2708)
        )
        path.addCurve(
            to: pointerPoint(x: 15.1797, y: 30.8242),
            control1: pointerPoint(x: 18.1098, y: 32.3874),
            control2: pointerPoint(x: 15.8902, y: 32.3874)
        )
        path.addCurve(
            to: pointerPoint(x: 12.5332, y: 25.1729),
            control1: pointerPoint(x: 14.4737, y: 29.271),
            control2: pointerPoint(x: 12.5575, y: 25.2242)
        )
        path.addCurve(
            to: pointerPoint(x: Self.pointerLeadingX, y: Self.pathBubbleHeight),
            control1: pointerPoint(x: 12.2087, y: 24.4589),
            control2: pointerPoint(x: 10.7843, y: 24)
        )

        path.addLine(to: CGPoint(x: bubbleRect.minX + radius, y: bubbleRect.maxY))
        path.addArc(
            center: CGPoint(x: bubbleRect.minX + radius, y: bubbleRect.maxY - radius),
            radius: radius,
            startAngle: .degrees(90),
            endAngle: .degrees(180),
            clockwise: false
        )
        path.addLine(to: CGPoint(x: bubbleRect.minX, y: bubbleRect.minY + radius))
        path.addArc(
            center: CGPoint(x: bubbleRect.minX + radius, y: bubbleRect.minY + radius),
            radius: radius,
            startAngle: .degrees(180),
            endAngle: .degrees(270),
            clockwise: false
        )
        path.closeSubpath()
        return path
    }
}
