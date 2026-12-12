//
//  ContextMenu.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/18.
//

import SwiftUI

@MainActor
@ViewBuilder
func contextMenuBuilder(contextMenuItems: [ContextMenuActionType]) -> some View {
    ForEach(contextMenuItems) { (contextMenuItem: ContextMenuActionType) in
        Button {
            contextMenuItem.action?()
        } label: {
            Label {
                Text(contextMenuItem.title)
            } icon: {
                contextMenuItem.image
            }
        }
    }
}

extension View {
    @ViewBuilder
    func menu(_ items: [ContextMenuActionType]) -> some View {
        self
            .contextMenu {
                contextMenuBuilder(contextMenuItems: items)
            }
    }
}
