//
//  AccountActivityDetailScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/3/24.
//

import SwiftUI
import CommonUI

struct AccountActivityDetailScreen: View {
    var activity: LoyaltyAccountActivity
    @State var scrollOffset: CGFloat = 0
    
    var body: some View {
        TrackableScrollView(title: LocalizedStringResource(stringLiteral: title), overline: overlineText) {
            VStack(space: .demiXLarge) {
                HorizontalDivider()
                if activity.isHotelStay {
                    HStack {
                        Text(LocalizedStringResource("Nights", bundle: .atURL(Bundle.module.bundleURL)))
                            .textStyle(.subtitleLarge)
                            .accessibilityIdentifier("nightsLabel")
                        Spacer()
                        Text(LocalizedStringResource("\(nightCount) Nights", bundle: .atURL(Bundle.module.bundleURL)))
                            .textStyle(.bodyLarge)
                            .accessibilityIdentifier("nightsValue")
                    }
                    HorizontalDivider()
                    HStack(alignment: .top) {                    Text(LocalizedStringResource("Points Earned", bundle: .atURL(Bundle.module.bundleURL)))
                            .textStyle(.subtitleLarge)
                            .accessibilityIdentifier("pointsLabel")
                        Spacer()
                        VStack(alignment: .trailing, space: .spaceMedium) {
                            Text(totalPointsText)
                                .textStyle(.bodyLarge)
                                .accessibilityIdentifier("totalPoints")
                            Text(basePointsText)
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("basePoints")
                            Text(elitePointsText)
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("elitePoints")
                            if (activity.totalEarning > 0 && activity.extraEarning > 0) {
                                Text(extraPointsText)
                                    .textStyle(.labelSmall)
                                    .foregroundStyle(.theme.text.alternate)
                                    .accessibilityIdentifier("extraPoints")
                            }
                            
                        }
                    }
                    HorizontalDivider()
                    if let hotelBills = activity.hotelBills {
                        ForEach(hotelBills) {
                            HotelBillView(hotelBill: $0) {
                                // TODO: show Folio
                            }
                        }
                    } else {
                        hotelBillPreparing
                    }
                    
                    if let address = activity.propertyAddress {
                        HorizontalDivider()
                        ListInlineAddress(
                            addressLine1: address.line1,
                            addressLine2: formattedAddressLine2(address),
                            onClicked: {
                                // TODO: open navigation
                            }, phoneNumber: activity.contactPhoneNumber,
                            onPhoneClicked: {
                                UIApplication.openPhone(activity.contactPhoneNumber)
                            }
                        )
                        .environment(\.hotelBrand, .aloft)
                    }
                } else {
                    VStack(alignment: .trailing, space: .spaceMedium) {
                        HStack {
                            Text(pointsDescription)
                                .textStyle(.subtitleLarge)
                                .accessibilityIdentifier("pointsDescription")
                            Spacer()
                            Text(pointsValue)
                                .textStyle(.bodyLarge)
                                .accessibilityIdentifier("pointsValue")
                        }
                        if let canceledActionString = activity.canceledActionString {
                            Text(canceledActionString)
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("canceledAcitionText")
                        }
                        if let orderedActionString = activity.orderedActionString {
                            Text(orderedActionString)
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("orderedAcitionText")
                        }
                    }
                }
            }
        }
        .backgroundStyle(.theme.background.content)
        .contentMargins(.horizontal, SpaceToken.spaceXLarge.size)
        .foregroundStyle(.theme.text.default)
    }
    
    private var title: String {
        if activity.isHotelStay {
            return activity.propertyName ?? activity.activityDescription ?? ""
        } else {
            return activity.activityDescription ?? ""
        }
    }
    
    private var pointsDescription: LocalizedStringResource {
        if activity.totalEarning >= 0 {
            return LocalizedStringResource("Points Earned", bundle: .atURL(Bundle.module.bundleURL))
        } else {
            return LocalizedStringResource("Points Deducted", bundle: .atURL(Bundle.module.bundleURL))
        }
    }
    
    private var pointsValue: String {
        if activity.self.typeCode?.caseInsensitiveCompare("mrt_rewards") == .orderedSame {
            return activity.awardActionsDescription ?? ""
        } else {
            let formatter = NumberFormatter()
            formatter.numberStyle = .decimal
            formatter.maximumFractionDigits = 0
            return formatter.string(from: NSNumber(value: abs(activity.totalEarning))) ?? ""
        }
    }
    
    private func formattedAddressLine2(_ address: PropertyAddress) -> String {
        let part1 = [address.city, address.stateProvinceCode, address.countryDescription].compactMap { $0 }.joined(separator: ", ")
        return [part1, address.postalCode].compactMap { $0 }.joined(separator: " ")
    }
    
    private var overlineText: LocalizedStringResource? {
        return LocalizedStringResource(stringLiteral: activity.startDate.formatted(date: .long, time: .omitted))
    }
    
    private var nightCount: Int {
        if let endDate = activity.endDate {
            return Calendar.current.dateComponents([.day], from: activity.startDate, to: endDate).day ?? 0
        } else {
            return 0
        }
    }
    
    private var totalPointsText: LocalizedStringResource {
        return LocalizedStringResource("\(activity.totalEarning) Points", bundle: .atURL(Bundle.module.bundleURL))
    }
    
    private var basePointsText: LocalizedStringResource {
        return LocalizedStringResource("\(activity.baseEarning) Base", bundle: .atURL(Bundle.module.bundleURL))
    }
    
    private var elitePointsText: LocalizedStringResource {
        return LocalizedStringResource("\(activity.eliteEarning) Elite Bonus", bundle: .atURL(Bundle.module.bundleURL))
    }
    
    private var extraPointsText: LocalizedStringResource {
        return LocalizedStringResource("\(activity.extraEarning) Extra", bundle: .atURL(Bundle.module.bundleURL))
    }
    
    @ViewBuilder
    var hotelBillPreparing: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(LocalizedStringResource("Hotel Bill is Being Prepared", bundle: .atURL(Bundle.module.bundleURL)))
                .textStyle(.subtitleLarge)
                .accessibilityIdentifier("hotelBillPrepText")
            Text(LocalizedStringResource("In the meantime, please contact the hotel for details.", bundle: .atURL(Bundle.module.bundleURL)))
                .textStyle(.labelSmall)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("hotelBillPrepSubText")
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

#Preview("English", traits: .english) {
    NavigationStack {
        AccountActivityDetailScreen(activity: .sample)
    }
}

#Preview("Chinese", traits: .chinese) {
    NavigationStack {
        AccountActivityDetailScreen(activity: .sample)
    }
}
