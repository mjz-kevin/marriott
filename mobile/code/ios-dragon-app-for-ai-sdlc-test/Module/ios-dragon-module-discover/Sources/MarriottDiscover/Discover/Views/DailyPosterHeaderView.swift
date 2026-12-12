//
//  DailyPosterHeaderView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/19.
//  

import SwiftUI
import CommonUI

struct DailyPosterHeaderView: View {
    private enum Constants {
        static let titleHeight: CGFloat = 18
    }

    let title: LocalizedStringResource
    let icon: Icon
    let imageURL: URL?
    
    var body: some View {
        VStack {
            Image(icon: icon)
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
        }
        .padding(.vertical, with: .spaceMedium)
        .frame(maxWidth: .infinity)
        .foregroundStyle(.theme.text.defaultInverse)
        .background {
            ThemeStyle.theme.gradientOverlay.default
                .clipShape(ContainerRelativeShape())
        }
        .background(alignment: .bottom) {
            DiscoverImageView(url: imageURL)
                .blur(radius: 5)
                .frame(maxWidth: .infinity, alignment: .bottom)
                .clipShape(ContainerRelativeShape())
        }
        .containerShape(
            UnevenRoundedRectangle(
                bottomLeadingRadius: .borderRadius.cardDefault,
                bottomTrailingRadius: .borderRadius.cardDefault
            )
        )
        .overlay(alignment: .top) {
            Text(title)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.defaultInverse)
                .frame(height: Constants.titleHeight)
                .offset(y: -Constants.titleHeight)
        }
    }
}
