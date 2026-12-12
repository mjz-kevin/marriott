//
//  PastTripCardView.swift
//  MarriottTrips
//
//  Created by mhou516 on 1/5/26.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct PastTripCardView: View {
    let trip: Trip
    @Environment(\.navControl) var navControl
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(DataStore.self) private var dataStore: DataStore

    private var propertyData: PropertyData? {
        trip.property.data
    }

    private var hotelPhoneNumber: String {
        guard let rawPhone = propertyData?.contact?.phones.first else { return "" }
        if let formatter = try? PhoneNumberFormatter(),
           let phoneNumber = formatter.format(rawPhone) {
            return phoneNumber.formattedWithCountry
        }
        return rawPhone
    }

    var body: some View {
        VStack(spacing: 0) {
            heroView
            tripSummaryView
            actionRowsView
        }
        .frame(maxWidth: .infinity)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .hotelBrand(from: propertyData?.brandCode)
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("pastTripCard")
        .task(id: trip.property.id) {
            await dataStore.loadPropertyDataIfNeeded(for: trip)
        }
    }

    private let aspectRatio: CGFloat = 311 / 136

    @ViewBuilder var heroView: some View {
        PropertyHeroImage(propertyData: propertyData)
            .aspectRatio(aspectRatio, contentMode: .fit)
    }

    @ViewBuilder var tripSummaryView: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            // 酒店名称
            Text(trip.property.name ?? "")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("propertyName")

            // 日期范围
            dateRangeView

            // 积分信息
            if let point = trip.earnings.totalEarning, point > 0 {
                Text(pointsEarnedLabel)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("pointsEarnedLabel")
            }
        }
        .padding(.spaceRole.cardMarginDefault)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder var dateRangeView: some View {
        let dateRange = trip.arrivalDate..<trip.departureDate
        let nights = trip.arrivalDate.days(until: trip.departureDate)
        HStack(spacing: .space.small) {
            Text(dateRange, format: .localDate.interval.monthDay)
            Text(nightsLabel(nights))
        }
        .textStyle(.bodySmall)
        .foregroundStyle(.theme.text.default)
        .accessibilityIdentifier("stayDurationText")
    }

    func nightsLabel(_ nights: Int) -> LocalizedStringResource {
        .init(
            "past_trip_card_nights_label",
            defaultValue: "\(nights)晚",
            table: "Past Trip Card",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Number of nights label"
        )
    }

    var pointsEarnedLabel: LocalizedStringResource {
        .init(
            "past_trip_card_points_earned_label",
            defaultValue: "获取\(Int(trip.earnings.totalEarning ?? 0) ?? 0)积分",
            table: "Past Trip Card",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Points earned label with total points"
        )
    }

    @ViewBuilder var actionRowsView: some View {
        VStack(spacing: 0) {
            HorizontalDivider()

            // 酒店账单
            ListLink(hotelBillLabel, leadingIcon: .hospitality(type: .overview)) {
                navControl.push(TripsDestination.hotelBillUnavailable(
                    propertyName: trip.property.name,
                    hotelContact: hotelPhoneNumber,
                    reason: .noLongerAvailable
                ))
            }
            .padding(.horizontal, .spaceRole.cardMarginDefault)
            .padding(.vertical, .space.large)
            .accessibilityIdentifier("hotelBillAction")
        }
    }

    var hotelBillLabel: LocalizedStringResource {
        .init(
            "past_trip_card_hotel_bill_label",
            defaultValue: "酒店账单",
            table: "Past Trip Card",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Hotel bill action label"
        )
    }

    var bookAgainLabel: LocalizedStringResource {
        .init(
            "past_trip_card_book_again_label",
            defaultValue: "再次预定",
            table: "Past Trip Card",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Book again action label"
        )
    }
}

private struct PropertyHeroImage: View {
    let propertyData: PropertyData?

    private let aspectRatio: CGFloat = 311 / 136

    private var imageSource: MarriottImageSource? {
        guard let firstImage = propertyData?.imagesFrom(category: .preferred).first else {
            return nil
        }
        return MarriottImageSource(
            defaultUrl: firstImage.classicImageUrl,
            classicHorizontal: firstImage.urls[.classic],
            featureHorizontal: firstImage.urls[.feature],
            panoramicHorizontal: firstImage.urls[.pano],
            square: firstImage.urls[.square],
            wideHorizontal: firstImage.urls[.wide]
        )
    }

    var body: some View {
        GeometryReader { geometry in
            ZStack {
                // 背景图片
                if let imageSource {
                    AsyncImageView(source: imageSource)
                        .accessibilityElement(children: .contain)
                        .frame(width: geometry.size.width,
                               height: geometry.size.width / aspectRatio)
                        .clipped()
                        .overlay {
                            LinearGradient(
                                stops: [
                                    Gradient.Stop(color: .black.opacity(0), location: 0.00),
                                    Gradient.Stop(color: .black.opacity(0.54), location: 1.00),
                                ],
                                startPoint: UnitPoint(x: 0.5, y: 0),
                                endPoint: UnitPoint(x: 0.5, y: 1)
                            )
                        }
                } else {
                    Rectangle()
                        .fill(Color.gray.opacity(0.3))
                        .frame(width: geometry.size.width,
                               height: geometry.size.width / aspectRatio)
                }

                // Brand Logo
                VStack {
                    Spacer()
                    HStack {
                        if let brandCode = propertyData?.brandCode {
                            BrandLogoImage(brandCode: brandCode, renderingMode: .template(AnyShapeStyle(.white)))
                                .frame(height: 80, alignment: .leading)
                                .accessibilityIdentifier("brandLogoImage")
                        }
                        Spacer()
                    }
                }
                .padding(.spaceRole.cardMarginDefault)
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("heroImage")
    }
}
