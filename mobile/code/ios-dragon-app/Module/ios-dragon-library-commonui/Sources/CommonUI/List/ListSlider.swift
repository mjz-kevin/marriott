//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/7/25.
//

import SwiftUI

struct ListSlider: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.locale) var locale: Locale
    
    @Binding var selection: ClosedRange<Int>
    var range: ClosedRange<Int>
    var maximumFractionDigits: Int = 0
    let thumbRadius = SpaceToken.spaceXLarge.size / 2
    
    @State private var lowerSliderX = CGFloat(0)
    @State private var upperSliderX = CGFloat(0)
    @State private var viewWidth: CGFloat = 0
    
    var body: some View {
        let leftHandleDragGesture = DragGesture(minimumDistance: 2, coordinateSpace: .local)
            .onChanged { value in
                if (value.location.x < thumbRadius) {
                    lowerSliderX = 0
                } else if (value.location.x + thumbRadius > viewWidth) {
                    lowerSliderX = viewWidth - thumbRadius * 2
                } else {
                    lowerSliderX = value.location.x - thumbRadius
                }
                
                // move othe slider if necessary
                if value.location.x + thumbRadius > upperSliderX {
                    if (value.location.x + thumbRadius > viewWidth) {
                        upperSliderX = viewWidth
                    } else {
                        upperSliderX = value.location.x + thumbRadius
                    }
                }
                
                sliderUpdated()
            }
        let rightHandleDragGesture = DragGesture(minimumDistance: 2, coordinateSpace: .local)
            .onChanged { value in
                if (value.location.x < thumbRadius) {
                    $upperSliderX.wrappedValue = thumbRadius * 2
                } else if (value.location.x > viewWidth - thumbRadius) {
                    $upperSliderX.wrappedValue = viewWidth
                } else {
                    $upperSliderX.wrappedValue = value.location.x + thumbRadius
                }
                
                // move othe slider if necessary
                if value.location.x - thumbRadius < lowerSliderX {
                    if (value.location.x < thumbRadius) {
                        $lowerSliderX.wrappedValue = 0
                    } else {
                        $lowerSliderX.wrappedValue = value.location.x - thumbRadius
                    }
                }
                
                sliderUpdated()
            }
        
        return GeometryReader { geometry in
            VStack() {
                ZStack(alignment: .leading) {
                        Rectangle()
                            .fill(colorTheme.backgroundColor.actionSecondary.colorValue)
                            .frame(height: CGFloat(1.0), alignment: .center)
                        Rectangle()
                            .fill(colorTheme.borderColor.actionBorder.colorValue)
                            .frame(width: upperSliderX - lowerSliderX, height: CGFloat(1.0), alignment: .leading)
                            .offset(x: lowerSliderX)
                    
                        Circle()
                            .fill(colorTheme.backgroundColor.actionBackgroundInverse.colorValue)
                            .strokeBorder(colorTheme.borderColor.actionBorder.colorValue)
                            .frame(width: thumbRadius * 2, height: thumbRadius * 2)
                            .offset(x: upperSliderX - thumbRadius * 2, y: 0)
                            .gesture(rightHandleDragGesture)
                        // place left slider (minimum price) on top so that minimum price is moved up (instead maximum price down) if both thumbs are on top of each other
                        Circle()
                            .fill(colorTheme.backgroundColor.actionBackgroundInverse.colorValue)
                            .strokeBorder(colorTheme.borderColor.actionBorder.colorValue, lineWidth: 1)
                            .frame(width: thumbRadius * 2, height: thumbRadius * 2)
                            .offset(x: lowerSliderX, y: 0)
                            .gesture(leftHandleDragGesture)
                }
                HStack(spacing: 0) {
                    Text(formatCurrency(selection.lowerBound))
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    Spacer()
                    Text(formatCurrency(selection.upperBound))
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                }
            }
            .onGeometryChange(for: CGRect.self) { proxy in
                proxy.frame(in: .global)
            } action: { newValue in
                viewWidth = newValue.width
            }
            .onAppear() {
                let diff = CGFloat(max(range.upperBound - range.lowerBound, 0))
                lowerSliderX = CGFloat((Double(selection.lowerBound - range.lowerBound) / Double(diff))) * viewWidth
                upperSliderX = CGFloat((Double(selection.upperBound - range.lowerBound) / Double(diff))) * viewWidth
            }
        }
    }
    
    func sliderUpdated() {
        let diff = CGFloat(max(range.upperBound - range.lowerBound, 0))
        let lowerBound = range.lowerBound + Int(round((lowerSliderX / (viewWidth - thumbRadius * 2)) * diff)) // lower slider's range is from 0 to viewWidth - thumbRadius * 2
        let upperBound = range.lowerBound + Int(round(((upperSliderX - thumbRadius * 2) / (viewWidth - thumbRadius * 2)) * diff)) // upper slider's range is from thumbradius * 2 to viewWidth
        selection = lowerBound...upperBound
    }
    
    func formatCurrency(_ value: Int) -> String {
            let numberFormatter = NumberFormatter()
            numberFormatter.numberStyle = .currencyISOCode
            numberFormatter.locale = locale
            numberFormatter.maximumFractionDigits = maximumFractionDigits
            return numberFormatter.string(for: value)!
        }
}

#Preview {
    @Previewable @State var selection = 107...675
    VStack {
        ListSlider(selection: $selection, range: 107...675)
    }
}
