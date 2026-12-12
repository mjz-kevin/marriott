//
//  ListSwitch.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 8/14/25.
//

import SwiftUI

public enum ListSwitchType {
    case large
    case medium
    case small
}

public struct ListSwitch: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    @Binding var isOn: Bool
    var heading: LocalizedStringResource
    var bodyText: LocalizedStringResource? = nil
    var icon: Icon? = nil
    var type: ListSwitchType = .large
    
    public init(isOn: Binding<Bool>, heading: LocalizedStringResource, icon: Icon? = nil, bodyText: LocalizedStringResource? = nil, type: ListSwitchType = .large) {
        self._isOn = isOn
        self.heading = heading
        self.icon = icon
        self.bodyText = bodyText
        self.type = type
    }
    
    
    public var body: some View {
        HStack(alignment: .center, space: .spaceLarge) {
            if let icon {
                Image.icon(icon)
            }
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(heading)
                    .textStyle(headingStyle)
                    .accessibilityIdentifier("listSwitchHeading")
                if let bodyText {
                    Text(bodyText)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("listSwitchBody")
                }
            }
            Spacer()
            Toggle("", isOn: $isOn)
                .labelsHidden()
                .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
                .accessibilityIdentifier("listSwitch")
        }
        .foregroundStyle(.theme.text.default)
        .onTapGesture(perform: {
            isOn.toggle()
        })
    }
    
    var headingStyle: TextStyleModifier.Style {
        switch (type) {
        case .large:
            return .subtitleLarge
        case .medium:
            return .subtitleMedium
        case .small:
            return .subtitleSmall
        }
    }
}

#Preview {
    @Previewable @State var isOn: Bool = false
    
    ListSwitch(isOn: $isOn, heading: LocalizedStringResource(stringLiteral: "Lorem Ipsum "), icon: .system(type: .add), bodyText: LocalizedStringResource(stringLiteral: "Lorem Ipsum"))
    
    ListSwitch(isOn: $isOn, heading: LocalizedStringResource(stringLiteral: "Lorem Ipsum "), icon: .system(type: .add), bodyText: LocalizedStringResource(stringLiteral: "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged"))
    
    ListSwitch(isOn: $isOn, heading: LocalizedStringResource(stringLiteral: "Lorem Ipsum "), icon: .system(type: .add))
}
