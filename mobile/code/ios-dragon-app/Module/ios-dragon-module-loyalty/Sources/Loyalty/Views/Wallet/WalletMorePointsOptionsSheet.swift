//
//  WalletMorePointsOptionsSheet.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonUI

enum WalletMorePointsOption: CaseIterable, Identifiable {
    case redeemPoints
    case earnPoints
    case buyPoints
    case buyGiftPoints
    case transferPoints
    case doublePoints
    case donatePoints

    var id: Self { self }

    var localizedTitle: LocalizedStringResource {
        switch self {
        case .earnPoints: .Points.pointsNavEarnPoints
        case .redeemPoints: .Points.pointsNavRedeemPoints
        case .buyPoints: .Points.pointsNavBuyPoints
        case .buyGiftPoints: .Points.pointsNavBuyGiftPoints
        case .transferPoints: .Points.pointsNavTransferPoints
        case .doublePoints: .Points.pointsNavDoublePoints
        case .donatePoints: .Points.pointsNavDonatePoints
        }
    }

    var icon: Image {
        switch self {
        case .earnPoints:
            Image(icon: .loyalty(type: .more_points_on_stays))
        case .redeemPoints:
            Image(icon: .hospitality(type: .gift))
        case .buyPoints:
            Image(icon: .loyalty(type: .buy_points))
        case .buyGiftPoints:
            Image(icon: .loyalty(type: .gift_points))
        case .transferPoints:
            Image(icon: .loyalty(type: .transfer_points))
        case .doublePoints:
            Image(icon: .loyalty(type: .more_points_on_stays))
        case .donatePoints:
            Image(icon: .loyalty(type: .donate_points))
        }
    }

    var appLinkName: AppLinkName {
        switch self {
        case .earnPoints: .earnPoints
        case .redeemPoints: .redeemPoints
        case .buyGiftPoints: .pointsProgramGiftPointsForWallet
        case .transferPoints: .redeemPointsTransferPointsUrl
        case .buyPoints: .pointsProgramBuyPointsForWallet
        case .doublePoints: .pointsProgramMultiplyPoints
        case .donatePoints: .redeemPointsShareDonateUrl
        }
    }
}

struct WalletMorePointsOptionsSheet: View {
    @Environment(\.colorTheme) private var colorTheme

    let onClose: () -> Void
    let onSelect: (WalletMorePointsOption) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            morePointsSheetHeader
                .padding(.bottom, SpaceToken.spaceMedium.size)

            VStack(spacing: 0) {
                ForEach(Array(WalletMorePointsOption.allCases.enumerated()), id: \.element.id) { _, option in
                    Button {
                        onSelect(option)
                    } label: {
                        HStack(spacing: SpaceToken.spaceLarge.size) {
                            option.icon
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .frame(width: SpaceToken.demiXLarge.size, height: SpaceToken.demiXLarge.size)
                                .foregroundStyle(.theme.icon.default)

                            Text(option.localizedTitle)
                                .textStyle(.subtitleSmall)
                                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .multilineTextAlignment(.leading)
                        }
                        .padding(.vertical, SpaceToken.spaceDemiLarge.size)
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier(option.accessibilityIdentifier)
                }
            }
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
    }

    private var morePointsSheetHeader: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                Color.clear
                    .frame(width: 44, height: 44)
                    .accessibilityHidden(true)
                Spacer()
                
                Text(LocalizedStringResource.Loyalty.walletMorePointsOptionsTitle)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .accessibilityIdentifier("walletMoreOptionsSheetTitle")

                Spacer()
                Button {
                    onClose()
                } label: {
                    Image.icon(.system(type: .clear))
                        .foregroundStyle(.theme.icon.default)
                }
                .buttonStyle(.plain)
                .frame(width: 44, height: 44)
                .contentShape(Rectangle())
                .accessibilityIdentifier("walletMoreOptionsDismissButton")
            }
            .padding(.top, SpaceToken.spaceLarge.size)
            .padding(.bottom, SpaceToken.spaceMedium.size)
            .padding(.horizontal, SpaceToken.demiXLarge.size)

            HorizontalDivider()
        }
    }
}

private extension WalletMorePointsOption {
    var accessibilityIdentifier: String {
        switch self {
        case .earnPoints: "walletMoreOptionEarnPoints"
        case .redeemPoints: "walletMoreOptionRedeemPoints"
        case .buyPoints: "walletMoreOptionBuyPoints"
        case .buyGiftPoints: "walletMoreOptionBuyGiftPoints"
        case .transferPoints: "walletMoreOptionTransferPoints"
        case .doublePoints: "walletMoreOptionDoublePoints"
        case .donatePoints: "walletMoreOptionDonatePoints"
        }
    }
}

#Preview("Wallet More Options", traits: .loyalty, .chinese) {
    Color.clear
        .sheetAdaptable(isPresented: .constant(true)) {
            WalletMorePointsOptionsSheet(onClose: {}, onSelect: { _ in })
        }
}
