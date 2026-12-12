//
//  LoyaltyGradient.swift
//  CommonUI
//

import Common
import SwiftUI

/// Three-layer loyalty tier background treatment used for cards, headers, and account surfaces.
///
/// Strip sizes and offsets scale uniformly with container width against a 402pt design reference
/// so proportions stay consistent across responsive layouts.
public struct LoyaltyGradientView: View {
    private let tier: LoyaltyTier
    private let ratio: LoyaltyGradientRatio
    private let animationEnabled: Bool
    /// Extra canvas height above the visible component (e.g. overscroll bleed). Strips and ratio math use the visible area below this inset.
    private let contentInsetTop: CGFloat

    public init(
        tier: LoyaltyTier,
        ratio: LoyaltyGradientRatio = .fourToOne,
        animationEnabled: Bool = true,
        contentInsetTop: CGFloat = 0
    ) {
        self.tier = tier
        self.ratio = ratio
        self.animationEnabled = animationEnabled
        self.contentInsetTop = contentInsetTop
    }

    public var body: some View {
        Group {
            if animationEnabled {
                TimelineView(.animation) { timeline in
                    canvas(
                        borderAlphas: LoyaltyGradientAnimation.borderAlphas(
                            at: timeline.date,
                            animationEnabled: true
                        )
                    )
                }
            } else {
                canvas(
                    borderAlphas: LoyaltyGradientAnimation.borderAlphas(
                        at: .now,
                        animationEnabled: false
                    )
                )
            }
        }
        .clipped()
    }

    private func canvas(borderAlphas: LoyaltyGradientBorderAlphas) -> LoyaltyGradientCanvas {
        LoyaltyGradientCanvas(
            tier: tier,
            ratio: ratio,
            contentInsetTop: contentInsetTop,
            darkBorderAlpha: borderAlphas.dark,
            lightBorderAlpha: borderAlphas.light
        )
    }
}

private struct LoyaltyGradientCanvas: View {
    let tier: LoyaltyTier
    let ratio: LoyaltyGradientRatio
    let contentInsetTop: CGFloat
    let darkBorderAlpha: CGFloat
    let lightBorderAlpha: CGFloat

    var body: some View {
        Canvas { context, size in
            guard size.width > 0, size.height > 0 else { return }

            let contentSize = CGSize(
                width: size.width,
                height: max(0, size.height - contentInsetTop)
            )
            guard contentSize.width > 0, contentSize.height > 0 else { return }

            let colors = LoyaltyGradientDrawing.TierColors(tier: tier)
            let ratioSpec = ratio.spec
            let widthScale = contentSize.width / LoyaltyGradientConstants.designReferenceWidth
            let lightStrip = ratioSpec.lightStrip.scaled(widthScale: widthScale)
            let darkStrip = ratioSpec.darkStrip.scaled(widthScale: widthScale)
            let showStripStroke = LoyaltyGradientDrawing.showsStripStroke(for: tier)

            var drawContext = context
            LoyaltyGradientDrawing.drawBackground(
                in: &drawContext,
                contentSize: contentSize,
                canvasSize: size,
                contentInsetTop: contentInsetTop,
                colors: colors,
                backgroundAngle: ratioSpec.backgroundAngle
            )
            LoyaltyGradientDrawing.drawLightStrip(
                in: &drawContext,
                containerSize: contentSize,
                contentInsetTop: contentInsetTop,
                geometry: lightStrip,
                highlightColor: colors.light,
                borderAlpha: lightBorderAlpha,
                showBorder: showStripStroke
            )
            LoyaltyGradientDrawing.drawDarkStrip(
                in: &drawContext,
                containerSize: contentSize,
                contentInsetTop: contentInsetTop,
                geometry: darkStrip,
                middleColor: colors.middle,
                borderAlpha: darkBorderAlpha,
                showBorder: showStripStroke
            )
        }
    }
}

public extension View {
    /// Embeds the loyalty gradient as a resizable background behind this view.
    func loyaltyGradientBackground(
        tier: LoyaltyTier,
        ratio: LoyaltyGradientRatio = .fourToOne,
        animationEnabled: Bool = true
    ) -> some View {
        background {
            LoyaltyGradientView(
                tier: tier,
                ratio: ratio,
                animationEnabled: animationEnabled
            )
        }
    }
}
