//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/9/25.
//

import SwiftUI

public enum SkeletonTextSize {
    case small
    case medium
    case large
    case custom(height: CGFloat)
}

public enum SkeletonTextLength: Equatable {
    case full
    case threeQuarters
    case half
    case quarter
    case eigth
    case customPercentage(CGFloat)
    case customWidth(CGFloat)
}

public enum ShimmerType {
    case text
    case image
    case textInverse
}

public struct SkeletonText: View {
    var size : SkeletonTextSize
    var length : SkeletonTextLength
    var alignment: Alignment
    @State private var frameWidth: CGFloat = 0
    
    public init(size: SkeletonTextSize = .medium, length: SkeletonTextLength, alignment: Alignment = .leading) {
        self.size = size
        self.length = length
        self.alignment = alignment
    }
    
    public var body: some View {
        VStack(spacing: 0) {
            Rectangle()
                .frame(width: width, height: height)
                .skeletonLoader()
        }
        .frame(maxWidth: .infinity, alignment: alignment)
        .onFrameChange(coordinateSpace: .local) {
            self.frameWidth = $0.width
        }
    }
    
    var height: CGFloat {
        switch size {
        case .small:
            SpaceToken.spaceMedium.size
        case .medium:
            SpaceToken.spaceDemiLarge.size
        case .large:
            SpaceToken.demiXLarge.size
        case .custom(height: let height):
            height
        }
        
    }
    
    var spacerCount: Int {
        switch length {
        case .full:
            return 0
        case .threeQuarters:
            return 1
        case .half:
            return 2
        case .quarter:
            return 3
        default:
            return 0
        }
    }
    
    var width: CGFloat {
        switch length {
        case .full:
            return frameWidth
        case .threeQuarters:
            return 0.75 * frameWidth
        case .half:
            return 0.5 * frameWidth
        case .quarter:
            return 0.25 * frameWidth
        case .eigth:
            return 0.125 * frameWidth
        case .customPercentage(percentage: let percentage):
            return percentage * frameWidth
        case .customWidth(width: let width):
            return width
        }
    }
}

public extension View {
    @ViewBuilder
    func skeletonLoader(shimmerType: ShimmerType = .text, isLoading: Bool = true) -> some View {
        if isLoading {
            opacity(0)
                .modifier(ShimmerModifier(type: shimmerType))
        } else {
            self
        }
    }
    
    func shimmer(type: ShimmerType = .text) -> some View {
        modifier(ShimmerModifier(type: type))
    }
}

extension View {
    @ViewBuilder
    public func disableRedaction(_ disable: Bool) -> some View {
        if disable {
            unredacted()
        } else {
            self
        }
    }
}

private struct ShimmerModifier: ViewModifier {
    @Environment(\.colorScheme) var colorScheme

    var type: ShimmerType = .text
    @State private var phase: CGFloat = 0
    
    var defaultDarkColor: ColorTokenBridgeable {
        ColorPaletteToken.Supplemental.neutral45
    }
    
    var defaultLightColor: ColorTokenBridgeable {
        ColorPaletteToken.Standard.neutral20
    }
    
    var colorToken: ColorTokenBridgeable {
        if type == .text || type == .image {
            return colorScheme == .dark ? defaultDarkColor : defaultLightColor
        }
        return colorScheme == .dark ? defaultLightColor : defaultDarkColor
    }
    
    var clippedShape: some Shape {
        (type == .text || type == .textInverse) ? AnyShape(RoundedRectangle(cornerRadius: 8)) : AnyShape(Rectangle())
    }
    
    public func body(content: Content) -> some View {
        content
            .overlay(
                Rectangle()
                    .fill(colorToken.colorValue)
                    .clipShape(clippedShape)
            )
            .modifier(AnimatedMask(shimmerType: type, phase: phase))
            .clipShape(clippedShape)
            .onAppear {
                withAnimation(
                    .linear(duration: duration)
                    .delay(1.5)
                    .repeatForever(autoreverses: false)
                ) {
                    phase = 1
                }
            }
    }
    
    var duration: TimeInterval {
        (UIScreen.main.bounds.size.width + (shimmerWidth(type: type) * 2.0)) / 1000
    }
}


private struct AnimatedMask: AnimatableModifier {
    var shimmerType: ShimmerType = .text
    var phase: CGFloat
    
    nonisolated var animatableData: CGFloat {
        get { phase }
        set { phase = newValue }
    }
    
    func body(content: Content) -> some View {
        content
            .overlay {
                /// https://marriottcloud.atlassian.net/browse/CNAPP-2428
                /// 2. The loading image should be a static skeleton, not an animation.
                GradientMask(shimmerType: shimmerType, phase: shimmerType == .text ? phase : 0.45)
                    .allowsHitTesting(false)
            }
    }
}

private struct GradientMask: View {
    @Environment(\.colorScheme) var colorScheme
    var shimmerType: ShimmerType = .text
    let phase: CGFloat
    
    var body: some View {
        GeometryReader { geometry in
            LinearGradient(gradient:
                            Gradient(stops: [
                                .init(color: color.opacity(0), location: 0),
                                .init(color: color.opacity(1), location: 0.5),
                                .init(color: color.opacity(0), location: 1)
                            ]),
                           startPoint: UnitPoint(x: 0, y: 0.5),
                           endPoint: UnitPoint(x: 1, y: 0.5)
            )
            
            .frame(width: shimmerWidth(type: shimmerType), height: geometry.size.height * 18)
            .rotationEffect(.degrees(shimmerAngle))
            .offset(x: baseOffset(geometry, phase), y: -geometry.size.height * 8)
            .opacity(phase == 0 ? 0 : 1)
        }
    }
    
    var boundingBoxWidth: CGFloat {
        let width = shimmerWidth(type: shimmerType)
        let radians = shimmerAngle * .pi / 180
        return width * (abs(cos(radians)) + abs(sin(radians)))
    }
    
    var shimmerAngle: CGFloat {
        switch shimmerType {
        case .text, .textInverse:
            return -36.54
        case .image:
            return -26.43
        }
    }
    
    var defaultDarkColor: Color {
        .init(red: 112 / 255, green: 112 / 255, blue: 112 / 255, opacity: 0.4)
    }
    
    var defaultLightColor: Color {
        .init(red: 255 / 255, green: 255 / 255, blue: 255 / 255, opacity: 0.76)
    }
    
    func baseOffset(_ geometry: GeometryProxy, _ phase: CGFloat) -> CGFloat {
        let start = geometry.frame(in: .global).minX
        let width = geometry.frame(in: .global).maxX
        let boundingBoxHalfWidth: CGFloat = self.boundingBoxWidth / 2
        return ((width + boundingBoxHalfWidth) * phase) - start
    }
    
    var color: Color {
        if shimmerType == .text || shimmerType == .image {
            return colorScheme == .dark ? defaultDarkColor : defaultLightColor
        }
        return colorScheme == .dark ? defaultLightColor : defaultDarkColor
    }
}


private func shimmerWidth(type: ShimmerType) -> CGFloat {
    switch type {
    case .text, .textInverse:
        return 55
    case .image:
        return 185
    }
}

#Preview("skeletonLoader") {
    @Previewable @State var isLoading: Bool = true
   
    let loadInSeconds = 5
    
    VStack {
        
        Text("Random view")
            .skeletonLoader(isLoading: isLoading)
        Color.red
            .frame(width: 300, height: 100)
            .skeletonLoader(isLoading: isLoading)
        PrimaryButton("Random button") {}
            .skeletonLoader(isLoading: isLoading)

        if !isLoading {
            Button {
                withAnimation {
                    isLoading = true
                }
            } label: {
                Text("Show Loading")
            }
            .transition(.slide)
        }
    }
    
    .task {
        try? await Task.sleep(nanoseconds: 1_000_000_000 * UInt64(loadInSeconds))
        withAnimation {
            isLoading.toggle()
        }
    }
    .safeAreaPadding()
}

#Preview {
    VStack {
        SkeletonText(size: .small, length: .full)
        SkeletonText(size: .small, length: .threeQuarters)
        SkeletonText(size: .small, length: .half)
        SkeletonText(size: .small, length: .quarter)
        SkeletonText(size: .small, length: .eigth)
        
        SkeletonText(size: .medium, length: .full)
        SkeletonText(size: .medium, length: .threeQuarters)
        SkeletonText(size: .medium, length: .half)
        SkeletonText(size: .medium, length: .quarter)
        SkeletonText(size: .medium, length: .eigth)
        
        SkeletonText(size: .large, length: .full)
        SkeletonText(size: .large, length: .threeQuarters)
        SkeletonText(size: .large, length: .half)
        SkeletonText(size: .large, length: .quarter)
        SkeletonText(size: .large, length: .eigth)
    }
    .previewLocale()
    .safeAreaPadding()
}
