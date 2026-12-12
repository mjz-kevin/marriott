//
//  TripsListItem.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import SwiftUI
import CommonUI

struct TripsLinkListItem: View {
    var icon: Icon?
    var text: Text
    var action: () -> Void

    init(icon: Icon? = nil, text: Text, action: @escaping () -> Void) {
        self.icon = icon
        self.text = text
        self.action = action
    }

    init(icon: Icon? = nil, text: LocalizedStringResource, action: @escaping () -> Void) {
        self.icon = icon
        self.text = Text(text)
        self.action = action
    }

    var body: some View {
        Button {
            action()
        } label: {
            HStack {
                if let icon {
                    Image.icon(icon, size: .medium)
                        .foregroundStyle(.brand.icon)
                        .accessibilityIdentifier("linkItemIcon")
                }

                Spacer()
                    .frame(width: .space.large)

                text
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .accessibilityIdentifier("linkItemText")

                Spacer()
                    .frame(width: .space.medium)

                Image.icon(.system(type: .arrow_right), size: .medium)
                    .foregroundStyle(.theme.icon.default)
                    .accessibilityIdentifier("linkItemChevron")
            }
            .padding(.vertical, .space.large)
            .contentShape(Rectangle())
        }
        
    }
}
