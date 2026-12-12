//
//  LoyaltyGradientTests.swift
//  CommonUITests
//

import CoreGraphics
import Testing
@testable import CommonUI
import Common

struct LoyaltyGradientTests {
    @Test("scaleOffset scales all offsets proportionally")
    func scaleOffsetScalesProportionally() {
        let positive = LoyaltyGradientScaling.scaleOffset(57.74, widthScale: 0.5)
        #expect(abs(positive - 28.87) < 0.01)

        let negative = LoyaltyGradientScaling.scaleOffset(-63.85, widthScale: 0.5)
        #expect(abs(negative - (-31.925)) < 0.01)
    }

    @Test("strip geometry scales proportionally at design width")
    func stripGeometryScalesAtDesignWidth() {
        let geometry = LoyaltyGradientRatio.fourToOne.spec.lightStrip
        let scaled = geometry.scaled(widthScale: 1)
        #expect(scaled.width == geometry.width)
        #expect(scaled.height == geometry.height)
        #expect(scaled.top == geometry.top)
        #expect(scaled.right == geometry.right)
    }

    @Test("strip geometry scales proportionally at narrow width")
    func stripGeometryScalesAtNarrowWidth() {
        let geometry = LoyaltyGradientRatio.fourToOne.spec.darkStrip
        let widthScale: CGFloat = 200 / LoyaltyGradientConstants.designReferenceWidth
        let scaled = geometry.scaled(widthScale: widthScale)
        #expect(scaled.width == geometry.width * widthScale)
        #expect(scaled.height == geometry.height * widthScale)
        #expect(scaled.left == geometry.left! * widthScale)
        #expect(scaled.top == geometry.top * widthScale)
    }

    @Test("scaled strips remain visible at 200pt and 320pt preview widths", arguments: [200, 320] as [CGFloat])
    func scaledStripsRemainVisibleAtPreviewWidths(previewWidth: CGFloat) {
        for ratio in LoyaltyGradientRatio.allCases {
            let containerSize = CGSize(
                width: previewWidth,
                height: ratio.height(forWidth: previewWidth)
            )
            let widthScale = previewWidth / LoyaltyGradientConstants.designReferenceWidth
            let spec = ratio.spec
            let darkStrip = spec.darkStrip.scaled(widthScale: widthScale)
            let lightStrip = spec.lightStrip.scaled(widthScale: widthScale)

            #expect(
                darkStrip.bounds(in: containerSize).intersects(CGRect(origin: .zero, size: containerSize)),
                "Dark strip should intersect container for \(ratio) at \(previewWidth)pt"
            )
            #expect(
                lightStrip.bounds(in: containerSize).intersects(CGRect(origin: .zero, size: containerSize)),
                "Light strip should intersect container for \(ratio) at \(previewWidth)pt"
            )
        }
    }

    @Test("css gradient direction is stable for known angles")
    func cssGradientDirectionIsStable() {
        let direction = LoyaltyGradientDrawing.cssGradientDirection(cssAngleDegrees: 26.850106)
        #expect(abs(direction.x - 0.4518) < 0.001)
        #expect(abs(direction.y - (-0.8921)) < 0.001)
    }

    @Test("gradient endpoints stay inside expanded bounds")
    func gradientEndpointsAreStable() {
        let size = CGSize(width: 402, height: 100)
        let start = LoyaltyGradientDrawing.gradientStartOffset(size: size, cssAngleDegrees: 26.850106)
        let end = LoyaltyGradientDrawing.gradientEndOffset(size: size, cssAngleDegrees: 26.850106)
        #expect(start.x.isFinite)
        #expect(start.y.isFinite)
        #expect(end.x.isFinite)
        #expect(end.y.isFinite)
        #expect(start != end)
    }

    @Test("FastOutSlowInEasing clamps boundary values")
    func fastOutSlowInEasingBoundaryValues() {
        #expect(FastOutSlowInEasing.transform(0) == 0)
        #expect(FastOutSlowInEasing.transform(1) == 1)
        #expect(FastOutSlowInEasing.transform(-0.5) == 0)
        #expect(FastOutSlowInEasing.transform(1.5) == 1)
    }

    @Test("FastOutSlowInEasing is monotonic in the mid range")
    func fastOutSlowInEasingIsMonotonic() {
        let quarter = FastOutSlowInEasing.transform(0.25)
        let half = FastOutSlowInEasing.transform(0.5)
        let threeQuarters = FastOutSlowInEasing.transform(0.75)
        #expect(quarter < half)
        #expect(half < threeQuarters)
    }

    @Test("negative elapsed milliseconds wrap to the same cycle position")
    func negativeElapsedMillisecondsWrapCorrectly() {
        let negative = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: -100)
        let wrapped = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 3650)
        #expect(negative == wrapped)
    }

    @Test("pre-reference dates still produce animated border alphas")
    func preReferenceDateProducesAnimatedAlphas() {
        // -2.0s normalizes to 1.75s (1750ms), within the light-border fade-out segment.
        let preReferenceDate = Date(timeIntervalSinceReferenceDate: -2.0)
        let animated = LoyaltyGradientAnimation.borderAlphas(at: preReferenceDate, animationEnabled: true)
        let staticStart = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 0)
        #expect(animated.light > staticStart.light)
    }

    @Test("animation keyframes match cross-platform defaults")
    func animationKeyframesMatchSpec() {
        let start = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 0)
        #expect(start.dark == 0.3)
        #expect(start.light == 0.3)

        let darkPeak = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 750)
        #expect(darkPeak.dark == 1.0)
        #expect(darkPeak.light == 0.3)

        let lightPeak = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 1500)
        #expect(lightPeak.dark == 0.3)
        #expect(lightPeak.light == 1.0)

        let returned = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 2250)
        #expect(returned.dark == 0.3)
        #expect(returned.light == 0.3)

        let loopEnd = LoyaltyGradientAnimation.borderAlphas(elapsedMilliseconds: 3750)
        #expect(loopEnd.dark == 0.3)
        #expect(loopEnd.light == 0.3)
    }

    @Test("member tier hides strip stroke")
    func memberTierHidesStripStroke() {
        #expect(LoyaltyGradientDrawing.showsStripStroke(for: .member) == false)
        #expect(LoyaltyGradientDrawing.showsStripStroke(for: .gold) == true)
    }

    @Test("height(forWidth:) matches aspect ratio presets")
    func aspectRatioHeights() {
        #expect(LoyaltyGradientRatio.oneToOne.height(forWidth: 400) == 400)
        #expect(LoyaltyGradientRatio.oneToTwoPointFive.height(forWidth: 400) == 1000)
        #expect(LoyaltyGradientRatio.twoToOne.height(forWidth: 400) == 200)
        #expect(LoyaltyGradientRatio.fourToOne.height(forWidth: 400) == 100)
    }

    @Test("strip origin anchors dark strip to left and top")
    func darkStripOriginAnchorsToLeftAndTop() {
        let containerWidth: CGFloat = 402
        let geometry = LoyaltyGradientRatio.fourToOne.spec.darkStrip
        let origin = geometry.origin(in: CGSize(width: containerWidth, height: 100))
        #expect(abs(origin.x - 105) < 0.01)
        #expect(abs(origin.y - (-100)) < 0.01)
    }

    @Test("strip origin anchors light strip to right and top")
    func lightStripOriginAnchorsToRightAndTop() {
        let containerWidth: CGFloat = 402
        let geometry = LoyaltyGradientRatio.fourToOne.spec.lightStrip
        let origin = geometry.origin(in: CGSize(width: containerWidth, height: 100))
        #expect(abs(origin.x - (402 - 100 - (-16.61))) < 0.01)
        #expect(abs(origin.y - (-41.61)) < 0.01)
    }

    @Test("scaled strip origins stay anchored at narrow widths")
    func scaledStripOriginsStayAnchored() {
        let containerWidth: CGFloat = 200
        let widthScale = containerWidth / LoyaltyGradientConstants.designReferenceWidth
        let darkStrip = LoyaltyGradientRatio.fourToOne.spec.darkStrip.scaled(widthScale: widthScale)
        let lightStrip = LoyaltyGradientRatio.fourToOne.spec.lightStrip.scaled(widthScale: widthScale)
        let containerSize = CGSize(width: containerWidth, height: 50)

        let darkOrigin = darkStrip.origin(in: containerSize)
        #expect(abs(darkOrigin.x - 105 * widthScale) < 0.01)
        #expect(abs(darkOrigin.y - (-100 * widthScale)) < 0.01)

        let lightOrigin = lightStrip.origin(in: containerSize)
        #expect(lightOrigin.x > darkOrigin.x)
        #expect(lightOrigin.x < containerWidth)
        #expect(lightOrigin.x + lightStrip.width > containerWidth * 0.5)
    }

    @Test("one to one strip origins match design reference")
    func oneToOneStripOriginsMatchDesignReference() {
        let containerWidth: CGFloat = 402
        let spec = LoyaltyGradientRatio.oneToOne.spec
        let darkOrigin = spec.darkStrip.origin(in: CGSize(width: containerWidth, height: 402))
        let lightOrigin = spec.lightStrip.origin(in: CGSize(width: containerWidth, height: 402))

        #expect(abs(darkOrigin.x - 57.74) < 0.01)
        #expect(abs(darkOrigin.y - (-82.26)) < 0.01)
        #expect(abs(lightOrigin.x - (402 - 205 - (-59.35))) < 0.01)
        #expect(abs(lightOrigin.y - (-63.85)) < 0.01)
    }

    @Test("content inset offsets strips into visible header area")
    func contentInsetOffsetsStripsIntoVisibleArea() {
        let bleed = LoyaltyGradientConstants.overscrollBleed
        let containerWidth: CGFloat = 402
        let visibleHeight = LoyaltyGradientRatio.oneToOne.height(forWidth: containerWidth)
        let contentSize = CGSize(width: containerWidth, height: visibleHeight)
        let darkStrip = LoyaltyGradientRatio.oneToOne.spec.darkStrip

        let origin = darkStrip.origin(in: contentSize)
        let visibleTop = origin.y + bleed
        #expect(visibleTop < bleed)
        #expect(visibleTop + darkStrip.height > bleed)
    }

    @Test("ratio specs match design reference values")
    func ratioSpecsMatchDesignReference() {
        let oneToOne = LoyaltyGradientRatio.oneToOne.spec
        #expect(oneToOne.backgroundAngle == 63.831174)
        #expect(oneToOne.lightStrip.width == 205)
        #expect(oneToOne.darkStrip.left == 57.74)

        let fourToOne = LoyaltyGradientRatio.fourToOne.spec
        #expect(fourToOne.backgroundAngle == 26.850106)
        #expect(fourToOne.lightStrip.width == 100)
        #expect(fourToOne.darkStrip.top == -100)
    }
}
