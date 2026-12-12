//
//  LoyaltyGradientRatio.swift
//  CommonUI
//

import Foundation

/// Aspect-ratio presets for the Loyalty Gradient component.
/// Strip geometry and background angle are chosen per ratio, not by stretching one layout.
public enum LoyaltyGradientRatio: CaseIterable, Sendable {
    case oneToOne
    case oneToTwoPointFive
    case twoToOne
    case fourToOne

    /// Container height for a given width, matching the design aspect-ratio presets.
    public func height(forWidth width: CGFloat) -> CGFloat {
        switch self {
        case .oneToOne: width
        case .oneToTwoPointFive: width * 2.5
        case .twoToOne: width / 2
        case .fourToOne: width / 4
        }
    }

    var spec: LoyaltyGradientRatioSpec {
        switch self {
        case .oneToOne:
            LoyaltyGradientRatioSpec(
                backgroundAngle: 63.831174,
                lightStrip: LoyaltyGradientStripGeometry(
                    width: 205, height: 330, top: -63.85, left: nil, right: -59.35
                ),
                darkStrip: LoyaltyGradientStripGeometry(
                    width: 210, height: 420, top: -82.26, left: 57.74, right: nil
                )
            )
        case .oneToTwoPointFive:
            LoyaltyGradientRatioSpec(
                backgroundAngle: 78.880032,
                lightStrip: LoyaltyGradientStripGeometry(
                    width: 205, height: 330, top: -63.85, left: nil, right: -59.35
                ),
                darkStrip: LoyaltyGradientStripGeometry(
                    width: 210, height: 420, top: -82.26, left: 57.74, right: nil
                )
            )
        case .twoToOne:
            LoyaltyGradientRatioSpec(
                backgroundAngle: 45.497859,
                lightStrip: LoyaltyGradientStripGeometry(
                    width: 181, height: 265, top: -59.82, left: nil, right: -38.82
                ),
                darkStrip: LoyaltyGradientStripGeometry(
                    width: 190, height: 300, top: -86.76, left: 48.24, right: nil
                )
            )
        case .fourToOne:
            LoyaltyGradientRatioSpec(
                backgroundAngle: 26.850106,
                lightStrip: LoyaltyGradientStripGeometry(
                    width: 100, height: 150, top: -41.61, left: nil, right: -16.61
                ),
                darkStrip: LoyaltyGradientStripGeometry(
                    width: 158, height: 220, top: -100, left: 105, right: nil
                )
            )
        }
    }
}

struct LoyaltyGradientRatioSpec: Sendable {
    let backgroundAngle: Double
    let lightStrip: LoyaltyGradientStripGeometry
    let darkStrip: LoyaltyGradientStripGeometry
}

struct LoyaltyGradientStripGeometry: Sendable, Equatable {
    let width: CGFloat
    let height: CGFloat
    let top: CGFloat
    let left: CGFloat?
    let right: CGFloat?

    var bottom: CGFloat { top + height }

    /// Top-left origin before rotation. Dark strips anchor to `left` + `top`; light strips anchor to `right` + `top`.
    func origin(in containerSize: CGSize) -> CGPoint {
        let originX: CGFloat
        if let left {
            originX = left
        } else {
            originX = containerSize.width - width - (right ?? 0)
        }
        return CGPoint(x: originX, y: top)
    }

    func scaled(widthScale: CGFloat) -> LoyaltyGradientStripGeometry {
        LoyaltyGradientStripGeometry(
            width: width * widthScale,
            height: height * widthScale,
            top: LoyaltyGradientScaling.scaleOffset(top, widthScale: widthScale),
            left: left.map { LoyaltyGradientScaling.scaleOffset($0, widthScale: widthScale) },
            right: right.map { LoyaltyGradientScaling.scaleOffset($0, widthScale: widthScale) }
        )
    }

    /// Unrotated bounds before rotation; useful for visibility checks.
    func bounds(in containerSize: CGSize) -> CGRect {
        CGRect(origin: origin(in: containerSize), size: CGSize(width: width, height: height))
    }
}

enum LoyaltyGradientConstants {
    static let designReferenceWidth: CGFloat = 402
    /// Extra height above the header so pull-down overscroll reveals gradient instead of page background.
    static let overscrollBleed: CGFloat = 200
    static let middleColorStop: CGFloat = 0.52
    static let lightStripAlpha: CGFloat = 0.7
    static let defaultBorderAlpha: CGFloat = 0.3
    static let fullBorderAlpha: CGFloat = 1
    static let lightStripRotation: CGFloat = 135
    static let darkStripRotation: CGFloat = -45
    static let borderWidth: CGFloat = 1
}
