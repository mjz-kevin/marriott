//
//  OutSignedPointItemView.swift
//  Loyalty
//
//  Created by iwang632 on 2026/4/28.
//
import SwiftUI
import CommonUI

struct OutSignedPointItemView: View {
    var point: OutSignedPointsItem
    var action: (() -> Void)? = nil
    
    enum Constants {
        static let offersSquareSizeHeight: Double = 184.0
    }
    
    var body: some View {
        Button {
            self.action?()
        } label: {
            ZStack(alignment: .bottomLeading) {
                AsyncImageView(url: point.imageURL)
                    .frame(height: Constants.offersSquareSizeHeight)
                    .shadeImageOverlay()
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium + .borderRadius.xxSmall))
                    .shadow(type: .none)

                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(point.headlineText ?? "")
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.defaultInverse)
                        .lineLimit(2)
                        .accessibilityIdentifier("pointViewTitle")
                    if let bodyText = point.bodyText {
                        Text(bodyText)
                            .textStyle(.subtitleSmall)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .lineLimit(1)
                            .accessibilityIdentifier("pointViewBody")
                    }
                }
                .padding(.bottom, .space.large)
                .padding(.horizontal, .space.large)
            }
            .frame(height: Constants.offersSquareSizeHeight)
        }
        .buttonStyle(.navStyle)
    }
}
