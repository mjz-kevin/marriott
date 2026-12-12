//
//  RadioButton.swift
//  CommonUI
//
//  Created by Bain Kennedy on 1/29/25.
//

import SwiftUI



public struct RadioButton: View {
    @Environment(\.colorTheme) var colorTheme

    @Binding private var isSelected: Bool

    var label: LocalizedStringResource
    
    var secondaryLabel: LocalizedStringResource? = nil
    var disclaimerLabel: LocalizedStringResource? = nil

    public init(isSelected: Binding<Bool>, label: String = "", secondaryLabel: String? = nil, disclaimerLabel: String? = nil) {
        self._isSelected = isSelected
        self.label = LocalizedStringResource(stringLiteral: label)
        if let secondaryLabel { self.secondaryLabel = LocalizedStringResource(stringLiteral: secondaryLabel) }
        if let disclaimerLabel { self.disclaimerLabel = LocalizedStringResource(stringLiteral: disclaimerLabel) }
    }

    public init<V: Hashable>(tag: V, selection: Binding<V?>, label: String = "", secondaryLabel: String? = nil, disclaimerLabel: String? = nil) {
        self._isSelected = Binding(
            get: { selection.wrappedValue == tag },
            set: { _ in selection.wrappedValue = tag }
        )

        self.label = LocalizedStringResource(stringLiteral: label)
        if let secondaryLabel { self.secondaryLabel = LocalizedStringResource(stringLiteral: secondaryLabel) }
        if let disclaimerLabel { self.disclaimerLabel = LocalizedStringResource(stringLiteral: disclaimerLabel) }
        
    }
    
    public init<V:Hashable>(tag: V, selection: Binding<V?>, label: LocalizedStringResource = "", secondaryLabel: LocalizedStringResource? = nil, disclaimerLabel: LocalizedStringResource? = nil) {
        self._isSelected = Binding(
            get: { selection.wrappedValue == tag },
            set: { _ in selection.wrappedValue = tag }
        )
        
        self.label = label
        self.secondaryLabel = secondaryLabel
        self.disclaimerLabel = disclaimerLabel
    }
    
    

    var selectedWidth: CGFloat {
        isSelected ? 10 : 21
    }

    public var body: some View {
        Button {
            self.isSelected = true
        } label: {
            HStack(space: .spaceLarge) {
                Circle()
                    .fill(colorTheme.backgroundColor.actionBackground.colorValue)
                    .frame(width: 24, height: 24)
                    .overlay {
                        Circle()
                            .frame(width: selectedWidth, height: selectedWidth)
                            .foregroundStyle(.theme.icon.actionInverse)
                            .animation(.spring(duration: 0.5, bounce: 0.25), value: selectedWidth)
                    }                
                    .accessibilityIdentifier(isSelected ? "selected" : "notSelected")
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(label)
                        .textStyle(.subtitleLarge)
                    
                    if let secondaryLabel {
                        Text(secondaryLabel)
                            .textStyle(.bodySmall)
                    }
                    
                    if let disclaimerLabel {
                        Text(disclaimerLabel)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    }
                }
                
                Spacer()
            }
        }
        .accessibilityIdentifier("radioButton")
    }


}

enum RadioButtonTest: String, CaseIterable {
    case option1
    case option2
    case option3
}

#Preview {
    @Previewable @State var itemSelected: Bool = true
    @Previewable @State var notSelected: Bool = false

    @Previewable @State var selectedTestCase: RadioButtonTest? = .option1

    VStack(alignment: .leading, space: .spaceDemiLarge) {
        RadioButton(isSelected: $itemSelected, label: "Test Item")
        RadioButton(isSelected: $notSelected, label: "Test Item2")

        Divider()

        ForEach(RadioButtonTest.allCases, id: \.self) { testCase in
            RadioButton(tag: testCase, selection: $selectedTestCase, label: testCase.rawValue)

        }
    }
    .tint(.black)
    .safeAreaPadding()
}
