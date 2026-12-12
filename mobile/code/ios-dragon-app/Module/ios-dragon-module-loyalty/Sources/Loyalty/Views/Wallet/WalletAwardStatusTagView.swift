//
//  WalletAwardStatusTagView.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonData
import CommonUI

enum WalletAwardStatusTag: Equatable {
    case new
    case expiringSoon

    static func status(hasNewAwards: Bool, hasExpiringAwards: Bool) -> WalletAwardStatusTag? {
        if hasNewAwards {
            return .new
        }

        if hasExpiringAwards {
            return .expiringSoon
        }

        return nil
    }

    var text: LocalizedStringResource {
        switch self {
        case .new: .Loyalty.walletHubNewAwardsTag
        case .expiringSoon: .Loyalty.walletHubExpiringAwardsTag
        }
    }

    var accessibilitySuffix: String {
        switch self {
        case .new: "NewTag"
        case .expiringSoon: "ExpiringSoonTag"
        }
    }
}

extension LoyaltyEnvironment {
    var walletAwardStatusTag: WalletAwardStatusTag? {
        let loyaltyInformation = guestInformation?.loyaltyInformation
        let rewardsCount = loyaltyInformation?.awardsCount ?? 0
        let awards = loyaltyInformation?.awards ?? []

        return WalletAwardStatusTag.status(
            hasNewAwards: rewardsCount > 0 && hasNewAwards(in: awards),
            hasExpiringAwards: hasExpiringAwards
        )
    }
}

struct WalletAwardStatusTagView: View {
    enum Constants {
        static let tagViewHeight: CGFloat = 20
        static let textLimitLine: Int = 1
        static let strokeLineWidth: CGFloat = 1
    }

    let status: WalletAwardStatusTag
    var accessibilityPrefix: String?

    private var textColor: ThemeStyle {
        switch status {
        case .new: .theme.text.success
        case .expiringSoon: .theme.text.attention
        }
    }

    private var accessibilityIdentifier: String {
        if let accessibilityPrefix {
            return "\(accessibilityPrefix)\(status.accessibilitySuffix)"
        }

        return "walletRewards\(status.accessibilitySuffix)"
    }

    var body: some View {
        Text(status.text)
            .textStyle(.labelExtraSmall)
            .lineLimit(Constants.textLimitLine)
            .foregroundStyle(textColor)
            .padding(.horizontal, .space.medium)
            .frame(height: Constants.tagViewHeight)
            .background(.theme.background.bonvoyWhite)
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(Color.black.opacity(0.1), lineWidth: Constants.strokeLineWidth)
            }
            .accessibilityIdentifier(accessibilityIdentifier)
    }
}
