//
//  CalendarOfferIndicator.swift
//  MarriottSearch
//
//  Created by bma845 on 2026/6/11.
//

import Common
import CommonData
import CommonUI
import SwiftUI

struct CalendarOfferIndicator: View {
    let offer: Offer

    var body: some View {
        VStack(spacing: 0) {
            HorizontalDivider()

            VStack(alignment: .leading, spacing: .space.large) {
                HStack(alignment: .center, spacing: .space.medium) {
                    activityTag
                    Text(verbatim: offer.title)
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(1)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }

                VStack(alignment: .leading, spacing: .space.small) {
                    detailRow(
                        label: Text(.CalendarOfferIndicator.applicableDatesLabel),
                        value: Text(verbatim: stayDateRangeText)
                    )

                    detailRow(
                        label: Text(.CalendarOfferIndicator.minimumStayLabel),
                        value: Text(.CalendarOfferIndicator.minimumStayNights(offer.minimumStay))
                    )
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .space.large)
        }
        .frame(maxWidth: .infinity)
        .background(.theme.background.content)
    }

    private var activityTag: some View {
        HStack(spacing: .space.small) {
            Image(icon: .hospitality(type: .tag))
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 12, height: 20)
            Text(.CalendarOfferIndicator.activityTag)
                .textStyle(.bodyExtraSmall)
        }
        .foregroundStyle(.theme.text.attention)
        .padding(.horizontal, .space.medium)
        .background {
            Capsule()
                .fill(.theme.background.bonvoyWhite)
                .stroke(.black.opacity(0.1), lineWidth: 1)
        }
    }

    private var stayDateRangeText: String {
        let start = formattedStayDate(offer.stayStartDate)
        let end = formattedStayDate(offer.stayEndDate)
        return "\(start) - \(end)"
    }

    private func formattedStayDate(_ date: Date) -> String {
        let calendar = Calendar.current
        let dateYear = calendar.component(.year, from: date)
        let currentYear = calendar.component(.year, from: Date())

        return dateYear == currentYear ? date.formatted(.dateTime.month(.abbreviated).day()) : date.formatted(.dateTime.year().month(.abbreviated).day())
    }

    private func detailRow(label: Text, value: Text) -> some View {
        HStack(alignment: .center) {
            label
            Spacer()
            value
        }
        .textStyle(.labelExtraSmall)
        .foregroundStyle(.theme.text.alternate)
    }
}

// MARK: - Preview

private extension Offer {
    static var previewKooza: Offer {
        let calendar = Calendar.current
        let stayStartDate = calendar.date(from: DateComponents(year: 2025, month: 12, day: 30))!
        let stayEndDate = calendar.date(from: DateComponents(year: 2026, month: 12, day: 29))!

        return Offer(
            id: "preview-kooza",
            title: "太阳马戏团KOOZA套餐",
            offerCategory: nil,
            bookingStartDate: stayStartDate,
            bookingEndDate: stayEndDate,
            numProperties: 1,
            imageUrl: nil,
            imageCaption: nil,
            url: nil,
            offerType: nil,
            parentOfferType: nil,
            descriptionTeaser: nil,
            termsAndConditions: nil,
            additionalTerms: nil,
            needToKnow: nil,
            description: nil,
            minimumStay: 999,
            stayStartDate: stayStartDate,
            stayEndDate: stayEndDate,
            clusterCode: "MBOP",
            participatinProperties: nil
        )
    }
}

#Preview(traits: .chinese) {
    CalendarOfferIndicator(offer: .previewKooza)
        .padding(.horizontal, .spaceRole.appMargin)
        .previewLocale()
}
