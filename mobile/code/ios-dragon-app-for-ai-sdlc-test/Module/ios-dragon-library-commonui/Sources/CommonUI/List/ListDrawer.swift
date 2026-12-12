//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/6/25.
//

import SwiftUI

struct ListDrawer: View {
    @Environment(\.colorTheme) var colorTheme
    var subtitle: String
    var overline: String
    @Binding var isOpen: Bool
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .center, spacing: 0) {
                Text(overline.uppercased())
                    .textStyle(.overline)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                Spacer()
                Image(icon: .system(type: isOpen ? .arrow_up : .arrow_down))
                    .resizable()
                    .frame(width: SpaceToken.spaceXLarge.size, height: SpaceToken.spaceXLarge.size)
                    .tint(colorTheme.iconColor.iconDefault.colorValue)
            }.padding(.bottom, SpaceToken.spaceLarge.size)
            Text(subtitle)
                .textStyle(.subtitleLarge)
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
        }.onTapGesture {
            isOpen.toggle()
        }
    }
}

#Preview {
    @Previewable @State var isOpen: Bool = false
    VStack {
        ListDrawer(subtitle: "Subtitle Large", overline:"Overline Lorem Ipsum", isOpen: $isOpen)
        if (isOpen) {
            Text("Lorem Ipsum")
        }
    }
    
}
