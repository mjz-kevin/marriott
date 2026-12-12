//
//  AccountActivityListItem.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/3/24.
//

import SwiftUI
import CommonUI
import Common

struct AccountActivityListItem: View {
    @Environment(\.colorTheme) var colorTheme
    
    var model: LoyaltyAccountActivity
    
    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 0) {
                HStack(spacing: 4) {
                    Text(model.startDate.string(format: .long))
                        .accessibilityIdentifier("activityDate")
                    Spacer()
                    Text(awardTypeString)
                        .accessibilityIdentifier("activityAwardType")
                    Image(systemName: "star")
                        .accessibilityIdentifier("activityImage")
                }
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                
                HStack(alignment: .center) {
                    Text(model.activityDescription ?? "")
                        .textStyle(.subtitleMedium)
                        .multilineTextAlignment(.leading)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .accessibilityIdentifier("activityDescription")
                    Spacer()
                    
                    Image.icon(.system(type: .arrow_right))
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .accessibilityIdentifier("activityListChevron")
                }
                .padding(.top, with: .spaceMedium)
                .padding(.bottom, with: .spaceSmall)
                
                Text(pointsString)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    .accessibilityIdentifier("activityPoints")
            }
            
            .padding(.horizontal, with: .spaceXLarge)
            .padding(.vertical, 1)
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
        }
        .padding(.vertical, with: .spaceLarge)
    }
    
    var pointsString: String {
        if model.typeCode?.caseInsensitiveCompare("mrt_rewards") == .orderedSame {
            return (model.awardDescription ?? "")
        } else {
            let nights: Int
            if let endDate = model.endDate {
                nights = Calendar.current.dateComponents([.day], from: model.startDate, to: endDate).day ?? 0
            } else {
                nights = 0
            }
            let pointsText: String
            if model.totalEarning >= 0 {
                pointsText = LocalizedStringResource.pointsEarned(abs(model.totalEarning)).toString()
            } else {
                pointsText = LocalizedStringResource.pointsDeducted(abs(model.totalEarning)).toString()
            }
            if nights > 0 {
                return LocalizedStringResource.nights(nights).toString() + " • " + pointsText
            }
            return pointsText
        }
    }
    
    var awardTypeString: LocalizedStringResource {
        if model.isCancelled {
            return LocalizedStringResource.cancelled
        }
        return LocalizedStringResource(stringLiteral: model.typeDescription ?? "")
    }
}

#Preview("Account Activity List Item") {
    NavigationStack {
        VStack(spacing: 0) {
            ForEach(LoyaltyAccountActivity.samples, id: \.id) { activity in
                AccountActivityListItem(model: activity)
            }
        }
        .safeAreaPadding(SpaceToken.appMargin.size)
    }
    .previewLocale()
}
