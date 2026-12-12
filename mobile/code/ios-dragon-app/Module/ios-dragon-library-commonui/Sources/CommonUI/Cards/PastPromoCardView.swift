//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/17/25.
//

import SwiftUI

public struct PastPromoCardView: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    var heading: LocalizedStringResource
    var bodyLabel: LocalizedStringResource?
    var pointsLabel: LocalizedStringResource?
    var awardsLabel: LocalizedStringResource?
    
    public init(heading: LocalizedStringResource, bodyLabel: LocalizedStringResource? = nil, pointsLabel: LocalizedStringResource? = nil, awardsLabel: LocalizedStringResource? = nil) {
        self.heading = heading
        self.bodyLabel = bodyLabel
        self.pointsLabel = pointsLabel
        self.awardsLabel = awardsLabel
    }
    
    public var body: some View {
        StandardCard(cardType: .type1) {
            VStack(alignment: .leading, spacing: 0) {
                Text(heading)
                    .textStyle(.subtitleSmall)
                    .lineLimit(2)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                if let bodyLabel = bodyLabel {
                    Text(bodyLabel)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .padding(.top, with: .spaceMedium)
                }
                if pointsLabel != nil || awardsLabel != nil {
                    Spacer()
                        .frame(height: SpaceToken.spaceLarge.size)
                }
                if let pointsLabel = pointsLabel {
                    HStack(space: .spaceMedium) {
                        Image(icon: .system(type: .success))
                            .resizable()
                            .frame(width: 24, height: 24)
                        Text(pointsLabel)
                            .textStyle(.bodySmall)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .padding([.top, .bottom], with: .spaceMedium)
                    }
                }
                if let awardsLabel = awardsLabel {
                    HStack(space: .spaceMedium) {
                        Image(icon: .loyalty(type: .elite_status))
                            .resizable()
                            .frame(width: 24, height: 24)
                        Text(awardsLabel)
                            .textStyle(.bodySmall)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .padding([.top, .bottom], with: .spaceMedium)
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(with: .demiXLarge)
        }
    }
}

#Preview {
    HStack {
        PastPromoCardView(
            heading: "Unlock More: Get 2,000 bonus points, then get even more.",
            bodyLabel: "Completed 12/31/19",
            pointsLabel: "3500 Points Earned",
            awardsLabel: "Gold Elite Status Achieved"
        )
        .padding(.space.demiXLarge)
    }.previewLocale()
}
