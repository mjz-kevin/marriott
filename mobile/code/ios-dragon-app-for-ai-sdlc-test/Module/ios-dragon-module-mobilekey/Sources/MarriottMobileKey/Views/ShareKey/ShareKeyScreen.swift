//
//  ShareKeyScreen.swift
//  MarriottShop
//
//  Created by John Suarez on 11/14/25.
//

import Common
import CommonUI
import OSLog
import SwiftUI

private let shareKeyLog = Logger(subsystem: "com.marriott.mobilekey", category: "ShareKey")

public struct ShareKeyScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(\.deepLinkGenerator) var deepLinkGenerator

    @State var viewModel: MobileKeyViewModel

    @State var textInput: String = ""

    public var body: some View {
        ZStack {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                Text(.MobileKey.shareKeySubtitle)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                TextInput(.MobileKey.shareKeyGuestName, text: $textInput)
                    .onChange(of: textInput) { _, newValue in
                        textInput = newValue
                    }
                Text(.MobileKey.shareKeySuggestion)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.top, .space.medium)
                Spacer()
            }
            .background(.theme.background.content)
            .onChange(of: viewModel.showShareError) {
                shareKeyLog.debug("showShareError: \(viewModel.showShareError)")
                snackbar.dismissAll()
                if viewModel.showShareError == true {
                    snackbar.show(
                        message: String(
                            localized: .MobileKey.shareKeyShareError
                        ),
                        style: .error,
                        actions: [
                            .dismiss
                        ]
                    )
                }
            }
            .padding([.bottom, .horizontal], .spaceRole.appMargin)
        }
        .scaffold(
            largeTitle: String(localized: .MobileKey.mobileKeyShareYourKey),
            leading: .back(action: dismiss.callAsFunction)
        )
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                VStack(alignment: .center, spacing: .space.medium) {
                    Text(.MobileKey.shareKeyDisclaimer)
                        .textStyle(.bodyExtraSmall)
                        .padding(.vertical, .space.medium)
                    PrimaryButton(
                        .MobileKey.shareKeyCreateInvitation,
                        action: {
                            viewModel.createSharedKey()
                        }
                    )
                    Button(
                        action: {
                            // TBD
                        },
                        label: {
                            HStack(space: .spaceSmall) {
                                Text(.MobileKey.shareKeyTermsOfUse)
                                    .textStyle(.buttonSmall)
                                Image.icon(
                                    .system(type: .arrow_forward),
                                    size: .small
                                )
                            }
                        }
                    )
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, .spaceRole.appMargin)
            }
        }
        .shareSheet(
            isPresented: $viewModel.showShareSheet,
            text: shareText ?? "", // should not show, viewModel.showShareSheet should be false if empty
            previewTitle: String(localized: .MobileKey.mobileKeyShareYourKey)
        )
    }

    private var shareText: String? {
        let deepLinkConfiguration = DeepLinkConfiguration(
            title: String(localized: .MobileKey.mobileKeyShareYourKey),
            contentDescription: String(
                localized: .MobileKey.mobileKeyShareYourKey
            ),
            contentImageUrl: nil,
            propertyCode: nil,
            params: nil
        )
        if let deepLink = deepLinkGenerator.generateDeepLink(
            for: deepLinkConfiguration
        ) {
            return String(
                localized: .MobileKey.shareKeyShareText(
                    deeplink: deepLink.absoluteString
                )
            )
        }
        return nil
    }
}

#Preview("Default (English)", traits: .english) {
    VStack {
        ShareKeyScreen(
            viewModel: MobileKeyViewModel(
                brandLogo: .bonvoyLogo,
                room: AssignedRoom(
                    number: "1048",
                    directions:
                        "Head left from lobby, then a right at the fountain.",
                    isPrimary: true,
                    isVisible: true
                ),
                keyService: TripKeyService(isEligible: true)
            )
        )
        .snackbarContainer()
    }
}

#Preview("Default (Chinese)", traits: .chinese) {
    VStack {
        ShareKeyScreen(
            viewModel: MobileKeyViewModel(
                brandLogo: .bonvoyLogo,
                room: AssignedRoom(
                    number: "1048",
                    directions:
                        "Head left from lobby, then a right at the fountain.",
                    isPrimary: true,
                    isVisible: true
                ),
                keyService: TripKeyService(isEligible: true)
            ),
        )
    }
}
