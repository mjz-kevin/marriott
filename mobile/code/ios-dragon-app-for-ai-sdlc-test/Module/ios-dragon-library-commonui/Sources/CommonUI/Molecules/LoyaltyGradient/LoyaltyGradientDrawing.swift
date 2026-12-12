//
//  LoyaltyGradientDrawing.swift
//  CommonUI
//

import Common
import SwiftUI

enum LoyaltyGradientScaling {
    /// Scales a strip offset proportionally with container width.
    static func scaleOffset(_ offset: CGFloat, widthScale: CGFloat) -> CGFloat {
        offset * widthScale
    }
}

enum LoyaltyGradientDrawing {
    struct TierColors: Sendable {
        let dark: Color
        let middle: Color
        let light: Color

        init(tier: LoyaltyTier) {
            let colors = tier.bannerGradientColor
            dark = colors.0
            middle = colors.1
            light = colors.2
        }
    }

    static func showsStripStroke(for tier: LoyaltyTier) -> Bool {
        tier != .member
    }

    static func drawBackground(
        in context: inout GraphicsContext,
        contentSize: CGSize,
        canvasSize: CGSize,
        contentInsetTop: CGFloat,
        colors: TierColors,
        backgroundAngle: Double
    ) {
        if contentInsetTop > 0 {
            context.fill(
                Path(CGRect(x: 0, y: 0, width: canvasSize.width, height: contentInsetTop)),
                with: .color(colors.dark)
            )
        }

        let start = gradientStartOffset(size: contentSize, cssAngleDegrees: backgroundAngle)
        let end = gradientEndOffset(size: contentSize, cssAngleDegrees: backgroundAngle)
        let gradient = Gradient(stops: [
            .init(color: colors.dark, location: 0),
            .init(color: colors.middle, location: LoyaltyGradientConstants.middleColorStop),
            .init(color: colors.light, location: 1),
        ])
        context.fill(
            Path(CGRect(x: 0, y: contentInsetTop, width: contentSize.width, height: contentSize.height)),
            with: .linearGradient(
                gradient,
                startPoint: CGPoint(x: start.x, y: start.y + contentInsetTop),
                endPoint: CGPoint(x: end.x, y: end.y + contentInsetTop)
            )
        )
    }

    static func drawLightStrip(
        in context: inout GraphicsContext,
        containerSize: CGSize,
        contentInsetTop: CGFloat,
        geometry: LoyaltyGradientStripGeometry,
        highlightColor: Color,
        borderAlpha: CGFloat,
        showBorder: Bool
    ) {
        drawStrip(
            in: &context,
            containerSize: containerSize,
            contentInsetTop: contentInsetTop,
            geometry: geometry,
            rotationDegrees: LoyaltyGradientConstants.lightStripRotation,
            fillGradient: { top, bottom in
                Gradient(colors: [
                    highlightColor.opacity(LoyaltyGradientConstants.lightStripAlpha),
                    highlightColor.opacity(0),
                ])
            },
            borderAlpha: borderAlpha,
            showBorder: showBorder
        )
    }

    static func drawDarkStrip(
        in context: inout GraphicsContext,
        containerSize: CGSize,
        contentInsetTop: CGFloat,
        geometry: LoyaltyGradientStripGeometry,
        middleColor: Color,
        borderAlpha: CGFloat,
        showBorder: Bool
    ) {
        drawStrip(
            in: &context,
            containerSize: containerSize,
            contentInsetTop: contentInsetTop,
            geometry: geometry,
            rotationDegrees: LoyaltyGradientConstants.darkStripRotation,
            fillGradient: { _, _ in
                Gradient(colors: [middleColor, middleColor.opacity(0)])
            },
            borderAlpha: borderAlpha,
            showBorder: showBorder
        )
    }

    private static func drawStrip(
        in context: inout GraphicsContext,
        containerSize: CGSize,
        contentInsetTop: CGFloat,
        geometry: LoyaltyGradientStripGeometry,
        rotationDegrees: CGFloat,
        fillGradient: (CGFloat, CGFloat) -> Gradient,
        borderAlpha: CGFloat,
        showBorder: Bool
    ) {
        let origin = geometry.origin(in: containerSize)
        let rect = CGRect(
            x: origin.x,
            y: origin.y + contentInsetTop,
            width: geometry.width,
            height: geometry.height
        )
        let pivot = CGPoint(x: rect.midX, y: rect.midY)
        let halfWidth = geometry.width / 2
        let halfHeight = geometry.height / 2
        let localRect = CGRect(x: -halfWidth, y: -halfHeight, width: geometry.width, height: geometry.height)
        let gradientStart = CGPoint(x: 0, y: -halfHeight)
        let gradientEnd = CGPoint(x: 0, y: halfHeight)

        context.drawLayer { layerContext in
            layerContext.translateBy(x: pivot.x, y: pivot.y)
            layerContext.rotate(by: .degrees(rotationDegrees))

            layerContext.fill(
                Path(localRect),
                with: .linearGradient(
                    fillGradient(rect.minY, rect.maxY),
                    startPoint: gradientStart,
                    endPoint: gradientEnd
                )
            )

            if showBorder {
                let previousBlendMode = layerContext.blendMode
                layerContext.blendMode = .overlay
                layerContext.stroke(
                    Path(localRect),
                    with: .linearGradient(
                        Gradient(colors: [
                            Color.white.opacity(borderAlpha),
                            Color.white.opacity(0),
                        ]),
                        startPoint: gradientStart,
                        endPoint: gradientEnd
                    ),
                    lineWidth: LoyaltyGradientConstants.borderWidth
                )
                layerContext.blendMode = previousBlendMode
            }
        }
    }

    static func gradientStartOffset(size: CGSize, cssAngleDegrees: Double) -> CGPoint {
        let direction = cssGradientDirection(cssAngleDegrees: cssAngleDegrees)
        let center = CGPoint(x: size.width / 2, y: size.height / 2)
        let distance = gradientHalfDistance(size: size, direction: direction)
        return CGPoint(
            x: center.x - direction.x * distance,
            y: center.y - direction.y * distance
        )
    }

    static func gradientEndOffset(size: CGSize, cssAngleDegrees: Double) -> CGPoint {
        let direction = cssGradientDirection(cssAngleDegrees: cssAngleDegrees)
        let center = CGPoint(x: size.width / 2, y: size.height / 2)
        let distance = gradientHalfDistance(size: size, direction: direction)
        return CGPoint(
            x: center.x + direction.x * distance,
            y: center.y + direction.y * distance
        )
    }

    static func gradientHalfDistance(size: CGSize, direction: CGPoint) -> CGFloat {
        (abs(size.width * direction.x) + abs(size.height * direction.y)) / 2
    }

    static func cssGradientDirection(cssAngleDegrees: Double) -> CGPoint {
        let radians = cssAngleDegrees * .pi / 180
        return CGPoint(x: sin(radians), y: -cos(radians))
    }
}
