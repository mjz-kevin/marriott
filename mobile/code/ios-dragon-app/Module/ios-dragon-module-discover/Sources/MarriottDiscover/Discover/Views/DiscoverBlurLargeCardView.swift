//
//  DiscoverBlurLargeCardView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/16.
//

import SwiftUI
import CommonUI

struct DiscoverBlurLargeCardView: View {
    let tag: LocalizedStringResource?
    let imageURL: URL?
    let title: LocalizedStringResource
    let labelText: LocalizedStringResource?
    
    init(
        tag: LocalizedStringResource? = nil,
        imageURL: URL? = nil,
        title: LocalizedStringResource,
        bodyText: LocalizedStringResource? = nil
    ) {
        self.tag = tag
        self.imageURL = imageURL
        self.title = title
        self.labelText = bodyText
    }
    
    var body: some View {
        SmallVerticalCardView(
            tag: tag,
            imageURL: imageURL,
            title: title,
            labelText: Text("\(Image("symbol_visability", bundle: .module)) \(labelText ?? "")"),
            background: {
                AsyncImageView(url: imageURL)
                    .blur(radius: 5)
                    .overlay(.theme.gradientOverlay.default)
            }
        )
        .environment(\.smallVerticalCardViewBorderColor, .clear)
        .environment(\.smallHeroViewImageOverlayStyle, AnyShapeStyle(.clear))
        .environment(\.smallVerticalCardViewTitleForegroundStyle, AnyShapeStyle(.theme.text.defaultInverse))
        .environment(\.smallVerticalCardViewTitleLineLimit, TextLineLimitation(number: 2, reservesSpace: true))
        .contentShape(Rectangle())
    }
}

#Preview {
    HStack(space: .spaceLarge) {
        DiscoverBlurLargeCardView(
            tag: "sdfsdf",
            imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            title: "sdfsdf",
            bodyText: "sdfsdfsf"
        )
        .aspectRatio(163.0 / 240, contentMode: .fit)
        
        DiscoverBlurLargeCardView(
            tag: "sdfsf",
            imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
            title: "sdfsalksdjfal adf a adf adf",
            bodyText: "sdfsdfsf"
        )
        .aspectRatio(163.0 / 240, contentMode: .fit)
    }
    .padding(.horizontal, with: .spaceLarge)
}
