//
//  ActionItem.swift
//  CommonUI
//
//  Created by Nobel on 2025/8/26.
//

import SwiftUI

public enum ActionItem: Identifiable {
    public var id: String {
        switch self {
        case .none:
            "none"
        case .back:
            "back"
        case .dismiss:
            "dismiss"
        case .icon(let icon, _):
            "icon" + icon.imageName
        case .text(let title, _):
            "text" + title.key
        case .custom(let view):
            "\(view)"
        }
    }
    
    case none
    case back(action: () -> Void)
    case dismiss(action: () -> Void)
    case icon(Icon, action: () -> Void)
    case text(LocalizedStringResource, action: () -> Void)
    case custom(AnyView)
}

extension ActionItem: View {
    public var body: some View {
        switch self {
        case .none:
            EmptyView()
        case .back(let action):
            button(icon: .system(type: .arrow_back), action: action)
                    .accessibilityIdentifier("backButton")
        case .dismiss(let action):
            button(icon: .system(type: .clear), action: action)
                    .accessibilityIdentifier("dismissButton")
        case .icon(let icon, let action):
            button(icon: icon, action: action)
                    .accessibilityIdentifier("\(icon.imageName.lowercased())Button")
        case .text(let title, let action):
            TertiaryButton(title, action: action)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("\(title.key)")
        case .custom(let view):
            view
        }
    }
    
    @ViewBuilder
    func button(icon: Icon, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(icon: icon)
                .foregroundStyle(.theme.text.default)
        }
    }
    
    @MainActor
    func button(text: LocalizedStringResource, action: @escaping () -> Void) -> some View {
        TertiaryButton(text, action: action)
    }
}

#Preview {
    ScrollView {
        VStack(alignment: .leading) {
            ActionItem.back(action: {})
            ActionItem.dismiss(action: {})
            ActionItem.text("Action", action: {})
            ActionItem.icon(.system(type: .plus), action: {})
            ActionItem.custom(AnyView(TertiaryButton("Action", action: {})))
        }
    }
}
