//
//  RoomCardView.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/6/26.
//

import CommonUI
import SwiftUI

struct RoomUpgradeView: View {
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var shouldIncludeTaxesAndFees: Bool = true
    let roomUpgrade: RoomUpgrade
    let viewRateAction: () -> Void
    @State private var showRoomDetail: Bool = false

    @Environment(\.colorTheme) private var theme

    var body: some View {
        ZStack(alignment: .topLeading) {
            VStack(spacing: 0) {
                RoomCardImageCarouselView(
                    roomType: roomUpgrade.roomType,
                    onClick: { viewRateAction () }
                )
                headerView
            }
            .background(.theme.background.card)
        }
        .border(
            color: theme.borderColor.cardBorderDefault.colorValue,
            borderStyle: .borderStyleSolid,
            borderWidth: .borderWidthThin,
            borderRadius: .borderRadiusLarge
        )
        .clipShape(
            RoundedRectangle(
                cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius
            )
        )
        .shadow(type: .shadow02)
        .sheet(isPresented: $showRoomDetail) {
            RoomDetailView(room: roomUpgrade.toRoom())
        }
    }
}

extension RoomUpgradeView {
    private var headerView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            infoView
            HorizontalDivider()
            amountsView
        }
        .padding(.spaceRole.cardMarginDefault)
    }
}

extension RoomUpgradeView {
    private var infoView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(roomUpgrade.toRoom().displayedDescription)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
            Button {
                showRoomDetail = true
            } label: {
                HStack(spacing: 0) {
                    Text(.roomDetails)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                    Icon.system(type: .arrow_right).image
                        .foregroundStyle(.theme.icon.default)
                }
            }

        }
    }
}

extension RoomUpgradeView {
    private var amountsView: some View {
        HStack(alignment: .center) {
            VStack(alignment: .leading, spacing: .space.medium) {
                HStack(alignment: .bottom, spacing: .space.small) {
                    Text("+$\(String(roomUpgrade.rateDifference.formatted(.number)))")
                        .textStyle(.priceCurrencyActive)
                        .foregroundStyle(.theme.text.default)
                    Text(.pricePerNight(roomUpgrade.rate.currency))
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
                if shouldIncludeTaxesAndFees {
                    Text(.taxesAndFeesIncluded)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            Spacer()
            viewRatesCTA
        }
    }

    private var viewRatesCTA: some View {
        PrimaryButton(
            .upgrade,
            type: .small,
            action: viewRateAction
        )
    }
}

fileprivate struct IconText: View {
    var icon: Icon
    var text: String

    @Environment(\.hotelBrand) private var brand

    var body: some View {
        HStack(space: .spaceSmall) {
            Image.icon(icon, size: .small)
                .foregroundColor(brand?.category(.brandIcon))
            Text(text)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .lineLimit(2)
                .multilineTextAlignment(.leading)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}

#Preview {
    @Previewable @State var shouldIncludeTaxesAndFees: Bool = true
    @Previewable @State var dataStore = DataStore.mockStore()

    ScrollView() {
        Toggle("include taxes and fees", isOn: $shouldIncludeTaxesAndFees)
            .padding()

        RoomUpgradeView(
            roomUpgrade: RoomUpgrade.mock
        ) { }
            .padding()
        RoomUpgradeView(
            roomUpgrade: RoomUpgrade.mock
        ) { }
            .padding()
    }
    .previewLocale()
    .previewFontLoading()
    .environment(dataStore)
}
