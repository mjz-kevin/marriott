//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/4/21.
//

import SwiftUI
import CommonUI

public struct TripsListRadioButton: View {
    public enum TitleTextStyle {
        case large
        case medium
    }
    
    @Environment(\.colorTheme) var theme: Theme
    
    @Binding var isSelected: Bool
    var titleTextStyle: TitleTextStyle
    var titleValue: String
    var bodyValue: String?
    var disclaimerValue: String?
    
    /// Creates a radio button and generates its content.
    /// - Parameters:
    ///   - isSelected: A binding to a property that determines the selected state of the radio button.
    ///   - titleTextStyle: The style of the title text. Defaults to `.medium`.
    ///   - title: The text value for the title of the radio button.
    ///   - body: An optional text value for the body content of the radio button. Defaults to `nil`.
    ///   - disclaimer: An optional text value for the disclaimer content of the radio button. Defaults to `nil`.
    public init(
        isSelected: Binding<Bool>,
        titleTextStyle: TitleTextStyle = .medium,
        title: String,
        body: String? = nil,
        disclaimer: String? = nil
    ) {
        self._isSelected = isSelected
        self.titleTextStyle = titleTextStyle
        self.titleValue = title
        self.bodyValue = body
        self.disclaimerValue = disclaimer
    }
    
    /// Creates a radio button and generates its content using a tag and a selection binding.
    /// - Parameters:
    ///   - tag: A hashable value that represents the tag for this radio button.
    ///   - selection: A binding to a property that holds the currently selected tag.
    ///   - titleTextStyle: The style of the title text. Defaults to `.medium`.
    ///   - title: The text value for the title of the radio button.
    ///   - body: An optional text value for the body content of the radio button. Defaults to `nil`.
    ///   - disclamer: An optional text value for the disclaimer content of the radio button. Defaults to `nil`.
    public init<V: Hashable>(
        tag: V,
        selection: Binding<V?>,
        titleTextStyle: TitleTextStyle = .medium,
        title: String,
        body: String? = nil,
        disclaimer: String? = nil
    ) {
        self._isSelected = Binding(
            get: { selection.wrappedValue == tag },
            set: { _ in selection.wrappedValue = tag }
        )
        self.titleTextStyle = titleTextStyle
        self.titleValue = title
        self.bodyValue = body
        self.disclaimerValue = disclaimer
    }
    
    public var body: some View {
        Button {
            withAnimation {
                isSelected.toggle()
            }
        } label: {
            HStack(alignment: .top, space: .spaceLarge) {
                TripsRadioButtonControl(isSelected: $isSelected)
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(titleValue)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                    if let bodyValue {
                        Text(bodyValue)
                            .textStyle(.bodySmall)
                            .foregroundStyle(theme.textColor.defaultText.colorValue)
                    }
                    if let disclaimerValue {
                        Text(disclaimerValue)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(theme.textColor.alternateText.colorValue)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .multilineTextAlignment(.leading)
            }
        }
    }
}

fileprivate enum Fruit {
    case apple
    case banana
}

#Preview(traits: .sizeThatFitsLayout) {
    @Previewable @State var fruit: Fruit? = .apple
    VStack(spacing: 16) {
        TripsListRadioButton(isSelected: .constant(false), title: "Title")
        TripsListRadioButton(isSelected: .constant(false), title: "Title", body: "Body content")
        TripsListRadioButton(isSelected: .constant(false), title: "Title", disclaimer: "Disclaimer")
        TripsListRadioButton(isSelected: .constant(false), title: "Title", body: "Body content", disclaimer: "Disclaimer")
        Divider()
        TripsListRadioButton(tag: Fruit.apple, selection: $fruit, title: "Apple")
        TripsListRadioButton(tag: Fruit.banana, selection: $fruit, title: "Banana")
    }
    .padding(16)
}
