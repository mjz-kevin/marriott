//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/14/25.
//

import SwiftUI

public enum ListToggleType {
    case large
    case medium
    case small
}

public enum TextMask {
    case lastCharacters(Int)
    case lastWord
    case all
    case allNumbers
}

public struct ListToggle: View {
    @Environment(\.colorTheme) var colorTheme
    
    var text: String
    var textMask: TextMask = .lastWord
    var type: ListToggleType = .large
    
    var loading: Bool = false
    @Binding var isVisible: Bool
    private var textStyle: TextStyleModifier.Style {
        switch type {
        case .large:
            return .subtitleLarge
        case .medium:
            return .subtitleMedium
        case .small:
            return .bodySmall
        }
    }
    
    public init(
        text: String,
        isVisible: Binding<Bool>,
        type: ListToggleType = .large,
        textMask: TextMask = .all
    ) {
        self.text = text
        self._isVisible = isVisible
        self.type = type
        self.textMask = textMask
    }
    
    var visibilityIcon: Icon {
        isVisible ? Icon.system(type: .visability_off) : Icon.system(type: .visability)
    }
    
    public var body: some View {
        HStack(space: .spaceLarge) {
            Text(isVisible ? text : maskText(text))
                .textStyle(textStyle)
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
            Spacer()
            Button(action: {
                withAnimation { isVisible.toggle() }
            }) {
                Image(icon: visibilityIcon)
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(colorTheme.iconColor.iconAlt.colorValue)
            }
        }
        .padding(type == .medium ? SpaceToken.spaceLarge.size : 0)
    }
    
    func maskText(_ text: String) -> String {
        switch textMask {
        case .lastCharacters(let count):
            return text.dropLast(count) + String(repeating: "•", count: count)
        case .lastWord:
            if let index = text.lastIndex(of: " ") {
                return text[...index] + String(repeating: "•", count: text.count - index.utf16Offset(in: text) - 1)
            }
        case .all:
            return String(repeating: "•", count: text.count)
        case .allNumbers:
            return String(text.map { $0.isNumber ? "•" : $0})
        }
        return text
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    @Previewable @State var roomVisible = false

    ScrollView {
        Text("Type = Large")
        VStack(spacing: 20) {
            ListToggle(text: "Room 1048", isVisible: $roomVisible)
            ListToggle(text: "Long Room Name Example That Wraps onto Multiple Lines", isVisible: $roomVisible)
        }
        
        Text("Type = Medium")
        VStack(spacing: 20) {
            ListToggle(text: "Room 1048", isVisible: $roomVisible, type: .medium)
            ListToggle(text: "Room 1048", isVisible: $roomVisible, type: .medium)
                .background(colorTheme.backgroundColor.baseBackground.colorValue)
        }
        
        Text("Type = Small")
        VStack(spacing: 20) {
            ListToggle(text: "Room 1048", isVisible: $roomVisible, type: .small)
        }
    }.previewLocale()
}
