//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/16/25.
//

import SwiftUI

public struct IconText: View {
    var icon: Icon
    var text: String
    var isLarge: Bool = false
    var isIconLeft: Bool = false
    
    public init(icon: Icon, text: String, isLarge: Bool = false, isIconLeft: Bool = false) {
        self.icon = icon
        self.text = text
        self.isLarge = isLarge
        self.isIconLeft = isIconLeft
    }
    
    public var body: some View {
        HStack(space: .spaceSmall) {
            if isIconLeft {
                Image.icon(icon, size: .small)
            }
            Text(text)
                .textStyle(isLarge ? .bodyMedium : .bodyExtraSmall)
            if !isIconLeft {
                Image.icon(icon, size: .small)
            }
        }
    }
}

#Preview {
    VStack {
        IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor")
        IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isIconLeft: true)
        IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isLarge: true)
        IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isLarge: true, isIconLeft: true)
    }
    .previewLocale()
}
