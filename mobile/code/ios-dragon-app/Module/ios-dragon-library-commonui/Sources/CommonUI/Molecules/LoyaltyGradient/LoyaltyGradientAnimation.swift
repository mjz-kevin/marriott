//
//  LoyaltyGradientAnimation.swift
//  CommonUI
//

import Foundation

struct LoyaltyGradientBorderAlphas: Equatable, Sendable {
    let dark: CGFloat
    let light: CGFloat
}

enum LoyaltyGradientAnimation {
    static let durationMilliseconds = 3750
    static let darkBorderPeakMilliseconds = 750
    static let lightBorderPeakMilliseconds = 1500
    static let defaultReturnMilliseconds = 2250

    private struct Keyframe: Sendable {
        let time: Int
        let darkAlpha: CGFloat
        let lightAlpha: CGFloat
    }

    private static let keyframes: [Keyframe] = [
        Keyframe(time: 0, darkAlpha: LoyaltyGradientConstants.defaultBorderAlpha, lightAlpha: LoyaltyGradientConstants.defaultBorderAlpha),
        Keyframe(time: darkBorderPeakMilliseconds, darkAlpha: LoyaltyGradientConstants.fullBorderAlpha, lightAlpha: LoyaltyGradientConstants.defaultBorderAlpha),
        Keyframe(time: lightBorderPeakMilliseconds, darkAlpha: LoyaltyGradientConstants.defaultBorderAlpha, lightAlpha: LoyaltyGradientConstants.fullBorderAlpha),
        Keyframe(time: defaultReturnMilliseconds, darkAlpha: LoyaltyGradientConstants.defaultBorderAlpha, lightAlpha: LoyaltyGradientConstants.defaultBorderAlpha),
        Keyframe(time: durationMilliseconds, darkAlpha: LoyaltyGradientConstants.defaultBorderAlpha, lightAlpha: LoyaltyGradientConstants.defaultBorderAlpha),
    ]

    static func borderAlphas(elapsedMilliseconds: Int) -> LoyaltyGradientBorderAlphas {
        let clampedTime = positiveModulo(elapsedMilliseconds, modulus: durationMilliseconds)
        guard
            let endIndex = keyframes.firstIndex(where: { $0.time >= clampedTime }),
            endIndex > 0
        else {
            return LoyaltyGradientBorderAlphas(
                dark: LoyaltyGradientConstants.defaultBorderAlpha,
                light: LoyaltyGradientConstants.defaultBorderAlpha
            )
        }

        let start = keyframes[endIndex - 1]
        let end = keyframes[endIndex]
        let segmentDuration = CGFloat(end.time - start.time)
        let progress = segmentDuration > 0
            ? CGFloat(clampedTime - start.time) / segmentDuration
            : 0
        let easedProgress = FastOutSlowInEasing.transform(progress)

        return LoyaltyGradientBorderAlphas(
            dark: lerp(from: start.darkAlpha, to: end.darkAlpha, progress: easedProgress),
            light: lerp(from: start.lightAlpha, to: end.lightAlpha, progress: easedProgress)
        )
    }

    static func borderAlphas(at date: Date, animationEnabled: Bool) -> LoyaltyGradientBorderAlphas {
        guard animationEnabled else {
            return LoyaltyGradientBorderAlphas(
                dark: LoyaltyGradientConstants.defaultBorderAlpha,
                light: LoyaltyGradientConstants.defaultBorderAlpha
            )
        }

        return borderAlphas(elapsedMilliseconds: elapsedMilliseconds(at: date))
    }

    private static func elapsedMilliseconds(at date: Date) -> Int {
        let cycleDurationSeconds = Double(durationMilliseconds) / 1000.0
        var elapsedSeconds = date.timeIntervalSinceReferenceDate
            .truncatingRemainder(dividingBy: cycleDurationSeconds)
        if elapsedSeconds < 0 {
            elapsedSeconds += cycleDurationSeconds
        }
        return Int(elapsedSeconds * 1000.0)
    }

    private static func positiveModulo(_ value: Int, modulus: Int) -> Int {
        let remainder = value % modulus
        return remainder >= 0 ? remainder : remainder + modulus
    }

    private static func lerp(from start: CGFloat, to end: CGFloat, progress: CGFloat) -> CGFloat {
        start + (end - start) * progress
    }
}
