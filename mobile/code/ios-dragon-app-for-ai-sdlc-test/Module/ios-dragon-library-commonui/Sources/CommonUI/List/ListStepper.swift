//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/13/25.
//

import SwiftUI

public enum ListStepperSize {
    case large
    case small
}

/// - Parameter stepperValue: The current value of the stepper
/// - Parameter subtitle: The optoinal text that will be displayed on the (top) left
/// - Parameter bodyLabel: The optional text that will be displayed on the (bottom) left
/// - Parameter onToolTipClicked: If this closure is not nil, a tool tip symbol will be displayed at the end of the body label and clicks on the body label trigger this closure
/// - Parameter icon: An optional icon that's displayed to the left of subtitle
/// - Parameter stepSize: stepperValue will be increased / decreased by this amount
/// - Parameter min: if stepperValue is equal to min, the decrement button will be disabled
/// - Parameter max: if stepperValue is equal to max, the increment button will be disabled
/// - Parameter subtitleSize: Determines the font type of the subtitle
/// - Parameter stepperSize: Determines the size of the stepper buttons and the stepper label in between
public struct ListStepper: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    @Binding var stepperValue: Int
    var subtitle: String
    var bodyLabel: String? = nil
    var onToolTipClicked: (() -> Void)? = nil
    var icon: Icon? = nil
    var stepSize: Int = 1
    var min: Int = 0
    var max: Int = Int.max
    var subtitleSize: ListStepperSize = .large
    var stepperSize: ListStepperSize = .large
    
    private var decrementEnabled: Bool {
        stepperValue >= min + stepSize
    }
    private var incrementEnabled: Bool {
        stepperValue <= max - stepSize
    }
    private var iconSize: CGFloat {
        stepperSize == .large ? 32 : 24
    }

    public init(
        stepperValue: Binding<Int>,
        subtitle: String,
        bodyLabel: String? = nil,
        onToolTipClicked: (() -> Void)? = nil,
        icon: Icon? = nil,
        stepSize: Int = 1,
        min: Int = 0,
        max: Int = Int.max,
        subtitleSize: ListStepperSize = .large,
        stepperSize: ListStepperSize = .large
    ) {
        self._stepperValue = stepperValue
        self.subtitle = subtitle
        self.bodyLabel = bodyLabel
        self.onToolTipClicked = onToolTipClicked
        self.icon = icon
        self.stepSize = stepSize
        self.min = min
        self.max = max
        self.subtitleSize = subtitleSize
        self.stepperSize = stepperSize
    }

    public var body: some View {
        HStack(space: .spaceLarge) {
            if let icon = icon {
                Image(icon: icon)
                    .resizable()
                    .frame(width: iconSize, height: iconSize)
            }
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(subtitle)
                    .textStyle(subtitleSize == .large ? .subtitleLarge : .subtitleSmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                if let text = bodyLabel {
                    if let action = onToolTipClicked {
                        Button(action: {
                            action()
                        }) {
                            Text(text + " ⓘ")
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            
                        }
                        
                    } else {
                        Text(text)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    }
                }
            }
            Spacer()
            HStack(spacing: 0) {
                Button(action: {
                    if (decrementEnabled) {
                        stepperValue -= stepSize
                    }
                }) {
                    ZStack(alignment: .center) {
                        Image(icon: .system(type: .minus))
                            .resizable()
                            .foregroundStyle(
                                decrementEnabled ? colorTheme.iconColor.iconDefault.colorValue
                                : colorTheme.iconColor.iconDisabled.colorValue
                            )
                            .frame(width: iconSize / 1.5, height: iconSize / 1.5)
                        Circle()
                            .stroke(
                                decrementEnabled ? colorTheme.borderColor.actionBorder.colorValue
                                : colorTheme.borderColor.borderDefault.colorValue
                            )
                            .frame(width: iconSize, height: iconSize)
                    }
                }
                .disabled(!decrementEnabled)
                
                Spacer()
                Text(stepperValue.description)
                    .textStyle(stepperSize == .large ? .subtitleExtraLarge : .subtitleMedium)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                Spacer()
                
                Button(action: {
                    if (incrementEnabled) {
                        stepperValue += stepSize
                    }
                }) {
                    ZStack(alignment: .center) {
                        Image(icon: .system(type: .plus))
                            .resizable()
                            .foregroundStyle(
                                    incrementEnabled ? colorTheme.iconColor.iconDefault.colorValue
                                    : colorTheme.iconColor.iconDisabled.colorValue
                            )
                            .frame(width: iconSize / 1.5, height: iconSize / 1.5)
                        Circle()
                            .stroke(
                                    incrementEnabled ? colorTheme.borderColor.actionBorder.colorValue
                                    : colorTheme.borderColor.borderDefault.colorValue
                            )
                            .frame(width: iconSize, height: iconSize)
                    }
                }
                .disabled(!incrementEnabled)
            }
            .frame(width: stepperSize == .large ? 118 : 96)
        }
    }
}

#Preview {
    @Previewable @State var stepperValue: Int = 0
    VStack(spacing: 20) {
        Text("Type = Large")
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", max: 10)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Tool Tip", onToolTipClicked: {}, icon: Icon.hospitality(type: .body_lotion), max: 10)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Body text lorem ipsum", icon: Icon.hospitality(type: .body_lotion), max: 10)
        
        Text("Type = Small")
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", icon: Icon.hospitality(type: .body_lotion), max: 10, subtitleSize: .small)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Tool Tip", onToolTipClicked: {}, max: 10, subtitleSize: .small)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Body text lorem ipsum", max: 10, subtitleSize: .small)
        
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", icon: Icon.hospitality(type: .body_lotion), max: 10, subtitleSize: .small, stepperSize: .small)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", max: 10, subtitleSize: .small, stepperSize: .small)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Body text lorem ipsum", subtitleSize: .small, stepperSize: .small)
        ListStepper(stepperValue: $stepperValue, subtitle: "Lorem Ipsum", bodyLabel: "Tool Tip", onToolTipClicked: {}, max: 10, subtitleSize: .small, stepperSize: .small)
    }
    .previewLocale()
}
