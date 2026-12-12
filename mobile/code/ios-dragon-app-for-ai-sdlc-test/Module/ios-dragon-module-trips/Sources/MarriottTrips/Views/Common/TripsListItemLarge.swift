//
//  TripsListItemLarge.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/5/6.
//

import SwiftUI
import CommonUI

struct TripsListItemLarge: View {
    var title: String
    var subtitle: String?
    var value: String?
    var trailing: Trailing
    
    enum Trailing {
        case none
        case chevron
        case customView(AnyView)
    }
    
    init(
        title: String,
        subtitle: String? = nil,
        value: String? = nil,
        trailing: Trailing = .none
    ) {
        self.title = title
        self.subtitle = subtitle
        self.value = value
        self.trailing = trailing
    }
    
    var body: some View {
        TripsListItem {
            Text(title)
                .textStyle(.subtitleLarge)
        } subtitleContent: {
            Group {
                if let value {
                    Text(value)
                        .foregroundStyle(.theme.text.default)
                } else if let subtitle {
                    Text(subtitle)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            .textStyle(.bodySmall)
        } trailingContent: {
            trailingContent
        }
    }
    
    @ViewBuilder
    var trailingContent: some View {
        switch trailing {
        case .none:
            EmptyView()
        case .chevron:
            Image(icon: .system(type: .arrow_right))
                .frame(
                    width: .spaceRole.iconSmall,
                    height: .spaceRole.iconSmall
                )
        case .customView(let anyView):
            anyView
        }
    }
}

#Preview {
    TripsListItemLarge(title: "Title", subtitle: "Subtitle", trailing: .chevron)
}
