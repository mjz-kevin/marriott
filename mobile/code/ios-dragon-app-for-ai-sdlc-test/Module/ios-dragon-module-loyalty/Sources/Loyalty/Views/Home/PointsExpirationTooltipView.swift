//
//  PointsExpirationTooltipView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/8/24.
//

import SwiftUI
import CommonUI
import Common

struct PointsExpirationTooltipView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.locale) var locale

    var validUntil: Date

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, space: .spaceLarge) {
                HorizontalDivider()
                if let lastActivityDate = loyaltyEnvironment.lastActivityDate {
                    Text(.Points.maintainYourPointsSubtitle(lastActivityDate.formattedLongStyle(for: locale)))
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("maintainYourPointsSubtitle")
                }
                Text(.Points.maintainYourPointsBody(validUntil.formattedLongStyle(for: locale)))
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("maintainYourPointsBody")
                
                HorizontalDivider()
                Text(.Points.maintainYourPointsSecondBodyText)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("maintainYourPointsBody2")
                
                VStack(alignment: .leading, space: .spaceSmall) {
                    TertiaryButton(.Points.maintainYourPointsTAndCButton, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        if let urlString: String = appConfig.link(for: .loyaltyTermsDefaultItem8Url),
                           let url: URL = .init(string: urlString) {
                            dismiss()
                            loyaltyEnvironment.navigateToWrapperWebView(url: url)
                        }
                    }
                    .accessibilityIdentifier("loyaltyTermsButton")
                    TertiaryButton(.Points.maintainYourMissingRequestFormButton, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        if let urlString: String = appConfig.link(for: .accountMissingStayRequestUrl),
                           let url: URL = .init(string: urlString) {
                            dismiss()
                            loyaltyEnvironment.navigateToWrapperWebView(url: url)
                        }
                    }
                    .accessibilityIdentifier("missingRequestButton")
                }
                
            }
        }
        .appMargin()
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button {
                    dismiss()
                } label: {
                    Image.systemIcon(type: .clear)
                }
                .accessibilityIdentifier("dismissButton")
            }
            
            ToolbarItem(placement: .principal) {
                Text(.Points.maintainYourPointsTitle)
                    .accessibilityIdentifier("maintainYourPointsTitle")
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
    }
}

extension Int {
    static let standardFormatter: NumberFormatter = {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        return formatter
    }()
    
    var stringValue: String {
        Self.standardFormatter.string(for: self) ?? "0"
    }
}

extension Date {
    func formattedLongStyle(for locale: Locale) -> String {
        let dateFormatter = DateFormatter()
        dateFormatter.dateStyle = .long
        dateFormatter.locale = locale
        return dateFormatter.string(from: self)
    }
}
