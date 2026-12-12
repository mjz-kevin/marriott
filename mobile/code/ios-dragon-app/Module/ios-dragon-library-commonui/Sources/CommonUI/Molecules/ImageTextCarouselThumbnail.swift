//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/15/25.
//

import SwiftUI

public struct ImageTextCarouselThumbnail: View {
    var image: Image
    var label: String
    var isTextCentered: Bool = false
    var action: (() -> Void)? = nil
    
    public init(image: Image, label: String, isTextCentered: Bool = false, action: (() -> Void)? = nil) {
        self.image = image
        self.label = label
        self.isTextCentered = isTextCentered
        self.action = action
    }
    
    public var body: some View {
        if let action = action {
            Button {
                action()
            } label: {
                content()
            }
        } else {
            content()
        }
    }
    
    @ViewBuilder
    private func content() -> some View {
        VStack(alignment: isTextCentered ? .center : .leading) {
            image
                .resizable()
                .aspectRatio(contentMode: .fill)
                .frame(width: 80, height: 80)
                .shadow(type: .shadow02)
            Text(label)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
        }
    }
}

#Preview {
    VStack {
        ImageTextCarouselThumbnail(image: Image("MGMIcon", bundle: .module), label: "Bedroom")
        ImageTextCarouselThumbnail(image: Image("MGMIcon", bundle: .module), label: "Bedroom", isTextCentered: true)
        ImageTextCarouselThumbnail(image: Image("MGMIcon", bundle: .module), label: "Bedroom", isTextCentered: true) {}
    }
}
