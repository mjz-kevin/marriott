//
//  StaySummaryView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/26.
//

import SwiftUI
import CommonUI
import CommonData

struct StaySummaryView: View {
    let checkinTime: String
    let checkoutTime: String
    let checkinDate: Date
    let checkoutDate: Date

    var body: some View {
        HStack(alignment: .top, spacing: .space.medium) {
            VStack(alignment: .leading, spacing: .space.small) {
                Text(checkinDate, format: .dateTime.weekday().month().day())
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                Text(checkinTime)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
            VStack(spacing: .space.small) {
                HStack(spacing: .space.medium) {
                    let dashedLine = DashedLine()
                        .fill(.theme.uiElement.separator)
                        .frame(height: 1)
                        .frame(maxWidth: .infinity)
                    dashedLine
                        .rotationEffect(.degrees(180))
                    Image(icon: .hospitality(type: .bed))
                        .resizable()
                        .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                        .foregroundStyle(.brand.icon)
                    dashedLine
                }
                Text(.numberNights(checkinDate.nightsBetween(targetDate: checkoutDate)))
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
            VStack(alignment: .trailing, spacing: .space.small) {
                Text(checkoutDate, format: .dateTime.weekday().month().day())
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                Text(checkoutTime)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
}

extension Date {
    func nightsBetween(targetDate: Date) -> Int {
        let calendar = Calendar.current
        let components = calendar.dateComponents([.day], from: self, to: targetDate)
        return max(0, components.day ?? 0)
    }
}
