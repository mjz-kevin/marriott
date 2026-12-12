//
//  DoubleSlider.swift
//  CommonUI
//
//  Created by Bain Kennedy on 10/25/24.
//

import SwiftUI

public struct DoubleSliderView: View {
    @Environment(\.colorTheme) var colorTheme
    
    @Binding var selection: ClosedRange<CGFloat>
    
    var range: ClosedRange<CGFloat>
    var minimumDistance: CGFloat = 0
    
    
    private let barHeight: CGFloat = 4
    
    public init(selection: Binding<ClosedRange<CGFloat>>, in range: ClosedRange<CGFloat>, minimumDistance: CGFloat = 0) {
        self._selection = selection
        self.range = range
        self.minimumDistance = minimumDistance
    }
    
    
    @State private var slider1: GestureProperties = .init()
    @GestureState private var isActiveSlider1: Bool = false
    @State private var slider2: GestureProperties = .init()
    @GestureState private var isActiveSlider2: Bool = false
    @State private var indicatorWidth: CGFloat = 30
    @State private var isInitial: Bool = false
    public var body: some View {
        GeometryReader { reader in
            let maxSliderWidth = reader.size.width - 30
            let minimumDistance = minimumDistance == 0 ? 0 : (minimumDistance / (range.upperBound - range.lowerBound)) * maxSliderWidth
            
            ZStack(alignment: .leading) {
                Capsule()
                    .fill(Color.standard.neutral30.opacity(0.60))
                    .frame(height: barHeight)
                
                /// Sliders
                HStack(spacing: 0) {
                    SliderCircle()
                        .background(alignment: .leading) {
                            Rectangle()
                                .fill(TintShapeStyle())
                                .frame(width: indicatorWidth, height: barHeight)
                                .offset(x: 15)
                                .allowsHitTesting(false)
                        }
                        .accessibilityIdentifier("firstPoint")
                        .offset(x: slider1.offset)
                        .gesture(
                            DragGesture(minimumDistance: 0)
                                .updating($isActiveSlider1) { _, out, _ in
                                    out = true
                                }
                                .onChanged { value in
                                    /// Calculating Offset
                                    var translation = value.translation.width + slider1.lastStoredOffset
                                    translation = min(max(translation, 0), slider2.offset - minimumDistance)
                                    slider1.offset = translation
                                    
                                    calculateNewRange(reader.size)
                                }.onEnded { _ in
                                    /// Storing Previous Offset
                                    slider1.lastStoredOffset = slider1.offset
                                }
                        )
                    
                    SliderCircle()
                        .accessibilityIdentifier("secondPoint")
                        .offset(x: slider2.offset - 25)
                        .gesture(
                            DragGesture(minimumDistance: 0)
                                .updating($isActiveSlider2) { _, out, _ in
                                    out = true
                                }
                                .onChanged { value in
                                    /// Calculating Offset
                                    var translation = value.translation.width + slider2.lastStoredOffset
                                    translation = min(max(translation, slider1.offset + minimumDistance), maxSliderWidth)
                                    slider2.offset = translation
                                    
                                    calculateNewRange(reader.size)
                                }.onEnded { _ in
                                    /// Storing Previous Offset
                                    slider2.lastStoredOffset = slider2.offset
                                }
                        )
                }
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("doubleSlider")
            }
            .frame(maxHeight: .infinity)
            .task {
                guard !isInitial else { return }
                isInitial = true
                try? await Task.sleep(for: .seconds(0))
                let maxWidth = reader.size.width - 30
                
                /// Converting Selection Range into Offset
                let start = selection.lowerBound.interpolate(inputRange: [range.lowerBound, range.upperBound], outputRange: [0, maxWidth])
                
                slider1.offset = start
                slider1.lastStoredOffset = start
                
                let end = selection.upperBound.interpolate(inputRange: [range.lowerBound, range.upperBound], outputRange: [0, maxWidth])
                
                slider2.offset = end
                slider2.lastStoredOffset = end
                
                calculateNewRange(reader.size)
            }
            .onChange(of: selection) { _, newValue in
                // Avoid overriding the user’s drag in-flight
                guard !isActiveSlider1 && !isActiveSlider2 else { return }

                let maxWidth = reader.size.width - 30

                // Clamp incoming selection to range for safety
                let clampedLower = min(max(newValue.lowerBound, range.lowerBound), range.upperBound)
                let clampedUpper = min(max(newValue.upperBound, range.lowerBound), range.upperBound)

                // Convert new selection into offsets
                let start = clampedLower.interpolate(
                    inputRange: [range.lowerBound, range.upperBound],
                    outputRange: [0, maxWidth]
                )
                let end = clampedUpper.interpolate(
                    inputRange: [range.lowerBound, range.upperBound],
                    outputRange: [0, maxWidth]
                )

                // Enforce minimum distance in offset space
                let minOffsetDistance = minimumDistance == 0 ? 0 : (minimumDistance / (range.upperBound - range.lowerBound)) * maxWidth
                let adjustedStart = min(start, end - minOffsetDistance)
                let adjustedEnd = max(end, adjustedStart + minOffsetDistance)

                slider1.offset = adjustedStart
                slider1.lastStoredOffset = adjustedStart

                slider2.offset = adjustedEnd
                slider2.lastStoredOffset = adjustedEnd

                indicatorWidth = slider2.offset - slider1.offset
                calculateNewRange(reader.size)
            }
        }
        .frame(height: 30)
    }
    
    
    func SliderCircle() -> some View {
        Circle()
            .foregroundStyle(colorTheme.uiElementsColor.knob.colorValue)
            .frame(width: 28, height: 28)
            .contentShape(.rect)
            .shadow(color: .standard.neutral30.opacity(0.8), radius: 4, x: 0, y: 4)
    }
    
    private func calculateNewRange(_ size: CGSize) {
        indicatorWidth = slider2.offset - slider1.offset
        
        let maxWidth = size.width - 30
        /// Calculating New Range Values
        let startProgress = slider1.offset / maxWidth
        let endProgress = slider2.offset / maxWidth
        
        /// Interpolating Between Upper and Lower Bounds
        let newRangeStart = range.lowerBound.interpolated(towards: range.upperBound, amount: startProgress)
        let newRangeEnd = range.lowerBound.interpolated(towards: range.upperBound, amount: endProgress)
        
        /// Updating Selection
        selection = newRangeStart...newRangeEnd
    }
    
    private struct GestureProperties {
        var offset: CGFloat = 0
        var lastStoredOffset: CGFloat = 0
    }
}

/// Interpolation Technique
extension CGFloat {
    func interpolate(inputRange: [CGFloat], outputRange: [CGFloat]) -> CGFloat {
        /// If Value less than it's Initial Input Range
        let x = self
        let length = inputRange.count - 1
        if x <= inputRange[0] { return outputRange[0] }
        
        for index in 1...length {
            let x1 = inputRange[index - 1]
            let x2 = inputRange[index]
            
            let y1 = outputRange[index - 1]
            let y2 = outputRange[index]
            
            /// Linear Interpolation Formula: y1 + ((y2-y1) / (x2-x1)) * (x-x1)
            if x <= inputRange[index] {
                let y = y1 + ((y2-y1) / (x2-x1)) * (x-x1)
                return y
            }
        }
        
        /// If Value Exceeds it's Maximum Input Range
        return outputRange[length]
    }
}

#Preview {
    @Previewable @State var selection: ClosedRange<CGFloat> = 250...800
    
    @Previewable @State var sliderSelection: CGFloat = 35
    
    let closedRange: ClosedRange<CGFloat> = 0...1000
    
    VStack(spacing: 50) {
        
        VStack {
            Text("Selected Range: \(Int(selection.lowerBound)):\(Int(selection.upperBound))")
            
            Button {
                selection = 10...900
            } label: {
                Text("Reset")
            }
            
            DoubleSliderView(
                selection: $selection,
                in: closedRange,
                minimumDistance: 250
            )
            .overlay(alignment: .bottom) {
                HStack {
                    Text("\(Int(closedRange.lowerBound))")
                        .font(.caption2)
                        .foregroundStyle(.gray)
                    
                    Spacer()
                    
                    Text("\(Int(closedRange.upperBound))")
                        .font(.caption2)
                        .foregroundStyle(.gray)
                }
                .offset(y: 20)
            }
        }
        
        Divider()
        
        
        VStack {
            Text("Selected Value: \(Int(sliderSelection))")
            Slider(value: $sliderSelection, in: 30...100)
                .overlay(alignment: .bottom) {
                    HStack {
                        Text("30")
                            .font(.caption2)
                            .foregroundStyle(.gray)
                        
                        Spacer()
                        
                        Text("100")
                            .font(.caption2)
                            .foregroundStyle(.gray)
                    }
                    .offset(y: 20)
                }
        }
    }
    .padding()
    .tint(Color.standard.accent10)
    
}

