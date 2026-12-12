//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/16/25.
//

import SwiftUI

public enum SideBySideTextSize {
    case xsmall
    case small
    case medium
    case large
}

public enum SideBySideTextColor {
    case standard
    case alternate
}

public struct SideBySideText: View {
    var text1: String?
    var text2: String?
    var textSize: SideBySideTextSize = .medium
    var color: SideBySideTextColor = .standard
    var strikeThroughText2: Bool

    public init(text1: String? = nil, text2: String? = nil, textSize: SideBySideTextSize = .medium, color: SideBySideTextColor = .standard, strikeThroughText2: Bool = false) {
        self.text1 = text1
        self.text2 = text2
        self.textSize = textSize
        self.color = color
        self.strikeThroughText2 = strikeThroughText2
    }
    
    public var body: some View {
        HStack(space: .spaceLarge) {
            if let text1 = text1 {
                Text(text1)
                    .textStyle(textStyle)
            }
            Spacer()
            if let text2 = text2 {
                Text(text2)
                    .textStyle(textStyle)
                    .strikethrough(strikeThroughText2)
            }
        }
        .foregroundStyle(color == .standard ? .theme.text.default : .theme.text.alternate)
    }
    
    var textStyle: TextStyleModifier.Style {
        switch textSize {
        case .xsmall:
            return .labelExtraSmall
        case .small:
            return .labelSmall
        case .medium:
            return .subtitleMedium
        case .large:
            return .subtitleLarge
        }
    }
}

#Preview {
    VStack {
        SideBySideText(text1: "Arrival Time", text2: "a-text*2", textSize: .xsmall)
        SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .small)
        SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .medium)
        SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .large)
    }
    .previewLocale()
}
