//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/9/25.
//

import SwiftUI

public enum BadgeCounterType {
    case text(String)
    case image(Image)
}

public struct BadgeCounter: View {
    var type: BadgeCounterType
    
    public init(type: BadgeCounterType) {
        self.type = type 
    }
    
    public var body: some View {
        Circle()
            .foregroundStyle(.theme.background.action)
            .frame(width: 22, height: 22)
            .overlay {
                switch type {
                case .text(let text):
                    Text(text)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.defaultReverse)
                case .image(let image):
                    image
                        .resizable()
                        .frame(width: SpaceToken.spaceLarge.size, height: SpaceToken.spaceLarge.size)
                        .foregroundStyle(.theme.icon.actionInverse)
                }
            }
            .padding(1)
    }
}

#Preview {
    VStack {
        BadgeCounter(type: .image(Image(icon: .system(type: .check))))
        BadgeCounter(type: .text("1"))
        BadgeCounter(type: .text("99"))
        BadgeCounter(type: .text("100"))
        BadgeCounter(type: .image(Image(systemName: "asterisk")))
    }.previewLocale()
}
