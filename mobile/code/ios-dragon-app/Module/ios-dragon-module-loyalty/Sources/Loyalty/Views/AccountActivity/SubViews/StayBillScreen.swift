//
//  StayBillScreen.swift
//  Loyalty
//
//  Created by iwang632 on 2026/3/24.
//

import Common
import CommonUI
import SwiftUI

struct StayBillScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.appConfig) var appConfig
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    var body: some View {
        VStack(alignment: .leading, spacing: .zero) {
            SheetHeaderView(showDragIndicator: true, rightItem: {
                Button {
                    dismiss()
                } label: {
                    Image.icon(.system(type: .clear))
                }
                .foregroundStyle(.theme.icon.default)
            }, titleItem: {
                Text(.Activity.missingStayOrBillTextTitle)
            })
            VStack {
                missingStayContent
                HorizontalDivider()
                missingBillContent
            }
            .appMargin()
        }
        .background(.theme.background.content)
    }
    
    private var missingStayContent: some View {
        VStack(alignment: .leading, spacing: .zero)  {
            LazyVStack(alignment: .leading, spacing: .space.demiLarge) {
                Text(.Activity.missingStayTitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("missingStayTitle")
                Text(.Activity.missingStayBodyOne)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("missingStayBodyOne")
                Text(.Activity.missingStayBodyTwo)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("missingStayBodyTwo")
            }
            .padding(.top, .space.large)
            TertiaryButton(.Activity.missingStayRequestForm,
                           type: .rightIcon(icon: .system(type: .arrow_forward))) {
                if let urlString: String = appConfig.link(for: .accountMissingStayRequestUrl),
                   let url: URL = .init(string: urlString) {
                    dismiss()
                    loyaltyEnvironment.navigateToWrapperWebView(url: url)
                }
            }
            .frame(alignment: .leading)
            .padding(.top, .space.large)
        }
        .foregroundStyle(.theme.text.default)
        .padding(.vertical, .space.large)
    }
    
    private var missingBillContent: some View {
        VStack(alignment: .leading, spacing: .zero) {
            LazyVStack(alignment: .leading, spacing: .space.demiLarge) {
                Text(.Activity.billingIssueTitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("billingIssueTitle")
                Text(.Activity.billingIssueBody)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("billingIssueBody")
            }
            TertiaryButton(.Activity.contactUsButtonTitle,
                           type: .rightIcon(icon: .system(type: .arrow_forward))) {
                if let urlString: String = appConfig.link(for: .contactMemberSupportUrl,
                                                          locale: "zh"),
                   let url: URL = .init(string: urlString) {
                    dismiss()
                    loyaltyEnvironment.navigateToWrapperWebView(url: url)
                }
            }
            .frame(alignment: .leading)
            .padding(.top, .space.large)
        }
        .foregroundStyle(.theme.text.default)
        .padding(.vertical, .space.large)
    }
}

#Preview(traits: .loyalty, .chinese) {
    StayBillScreen()
}
