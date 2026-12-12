//
//  Checkbox.swift
//  CommonUI
//
//  figma-name: a-control-checkbox
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=8319-3935&node-type=rounded_rectangle&m=dev
//  Created by Bain Kennedy on 10/24/24.
//

import SwiftUI

/// Checkbox Control - basic
public struct Checkbox: View {
    var label: String?
    @Binding var isChecked: Bool

    /// - Parameter label: The Text you want to label the toggle with (currently hdden, keeping with accessibility in mind.)
    /// - Parameter isChecked: Binding for checked value
    public init(_ label: String? = nil, isChecked: Binding<Bool>) {
        self.label = label
        self._isChecked = isChecked
    }
    
    public var body: some View {
        Toggle(label ?? "", isOn: $isChecked)
            .toggleStyle(.checkboxStyle)
            .labelsHidden()
            .accessibilityIdentifier("checkbox")
    }
}

private struct CheckboxColorKey: EnvironmentKey {
    static let defaultValue: Color? = nil
}

extension EnvironmentValues {
    var checkboxColor: Color? {
        get { self[CheckboxColorKey.self] }
        set { self[CheckboxColorKey.self] = newValue }
    }
}

extension Checkbox {
    public func checkboxColor(_ color: Color?) -> some View {
        environment(\.checkboxColor, color)
    }
}

public struct CheckboxToggleStyle: ToggleStyle {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isEnabled) var isEnabled
    @Environment(\.checkboxColor) var customColor
    
    public func makeBody(configuration: Configuration) -> some View {
        Button {
            withAnimation {
                configuration.isOn.toggle()
            }
        } label: {
            let shape = RoundedRectangle(
                cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusXXSmall.radius
            )
            Group {
                if configuration.isOn {
                    shape
                        .fill(shapeColor)
                } else {
                    shape
                        .strokeBorder(strokeColor)
                }
            }
            .frame(width: 18, height: 18)
            .overlay {
                if configuration.isOn {
                    Image(icon: .system(type: .check))
                        .resizable()
                        .foregroundStyle(.theme.icon.actionInverse)
                        .frame(width: 16, height: 16)
                }
            }
            .frame(width: 20, height: 20)
        }
        .buttonStyle(.plain)
    }
    
    var shapeColor: Color {
        if let customColor {
            return customColor
        } else {
            if isEnabled {
                return colorTheme.backgroundColor.actionBackground.colorValue
            } else {
                return colorTheme.backgroundColor.actionDisabled.colorValue
            }
        }
    }
    
    var strokeColor: Color {
        if let customColor {
            return customColor
        } else {
            if isEnabled {
                return colorTheme.textColor.defaultText.colorValue
            } else {
                return colorTheme.borderColor.borderAlternate.colorValue
            }
        }
    }
}

public extension ToggleStyle where Self == CheckboxToggleStyle {
    static var checkboxStyle: CheckboxToggleStyle { .init() }
}

#Preview(traits: .sizeThatFitsLayout) {
    @Previewable @State var checkbox1: Bool = true
    @Previewable @State var checkbox2: Bool = false
    @Previewable @State var checkbox3: Bool = true
    @Previewable @State var checkbox4: Bool = false
    
    VStack {
        HStack {
            Text("Checkbox 1")
            Spacer()
            Checkbox("Checkbox 1", isChecked: $checkbox1)
        }
        HStack {
            Text("Checkbox 2")
            Spacer()
            Checkbox("Checkbox 2", isChecked: $checkbox2)
        }
        
        Group {
            HStack {
                Text("Checkbox 3")
                Spacer()
                Checkbox("Checkbox 3", isChecked: $checkbox3)
            }
            
            HStack {
                Text("Checkbox 4")
                Spacer()
                Checkbox("Checkbox 4", isChecked: $checkbox4)
            }
        }
        .disabled(true)
        
        HStack {
            Text("Checkbox 5")
            Spacer()
            Checkbox("Checkbox 5", isChecked: $checkbox1)
                .checkboxColor(.red)
        }
        HStack {
            Text("Checkbox 6")
            Spacer()
            Checkbox("Checkbox 6", isChecked: $checkbox2)
                .checkboxColor(.red)
        }
        
        Group {
            HStack {
                Text("Checkbox 7")
                Spacer()
                Checkbox("Checkbox 7", isChecked: $checkbox3)
                    .checkboxColor(.red)
            }
            
            HStack {
                Text("Checkbox 8")
                Spacer()
                Checkbox("Checkbox 8", isChecked: $checkbox4)
                    .checkboxColor(.red)
            }
        }
        .disabled(true)
        
        
    }
    .padding()
    
}
