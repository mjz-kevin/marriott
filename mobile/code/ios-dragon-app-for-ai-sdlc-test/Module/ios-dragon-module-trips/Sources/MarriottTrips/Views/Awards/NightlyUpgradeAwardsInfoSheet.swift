//
//  NightlyUpgradeAwardsInfoSheet.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/17/2025.
//

import SwiftUI
import CommonUI

struct NightlyUpgradeAwardsInfoSheet: View {

    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.xLarge) {
                header

                howItWorksSection

                tipsSection
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.bottom, .space.xLarge)
        }
        .background(.theme.background.content)
    }

    // MARK: - Header

    private var header: some View {
        HStack {
            Text(Localizable.title)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)

            Button {
                dismiss()
            } label: {
                Image.icon(.system(type: .clear), size: .medium)
                    .foregroundStyle(.theme.icon.default)
            }
            .buttonStyle(.scale)
        }
        .padding(.top, .space.large)
    }

    // MARK: - How It Works Section

    private var howItWorksSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(Localizable.howItWorksTitle)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.medium) {
                bulletPoint(Localizable.worthDescription)

                bulletPoint(Localizable.notificationDescription)
            }
        }
    }

    // MARK: - Tips Section

    private var tipsSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(Localizable.tipsTitle)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.medium) {
                bulletPoint(Localizable.tipSelectMoreRooms)

                bulletPoint(Localizable.tipRoomFeaturesNotGuaranteed)

                bulletPoint(Localizable.tipModifyCancel)
            }
        }
    }

    // MARK: - Helper Views

    private func bulletPoint(_ text: LocalizedStringResource) -> some View {
        HStack(alignment: .top, spacing: .space.medium) {
            Text("•")
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)

            Text(text)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

extension NightlyUpgradeAwardsInfoSheet {
    struct Localizable {
        static var title: LocalizedStringResource {
            .init(
                "awards_info_sheet_title",
                defaultValue: "Nightly Upgrade Awards",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Info sheet title"
            )
        }

        static var howItWorksTitle: LocalizedStringResource {
            .init(
                "awards_info_sheet_how_it_works_title",
                defaultValue: "How Nightly Upgrade Awards Work",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Section title for how awards work"
            )
        }

        static var worthDescription: LocalizedStringResource {
            .init(
                "awards_info_sheet_worth_description",
                defaultValue: "Each Nightly Upgrade Award is worth one-night upgrade to a premium room or suite.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Description of what each award is worth"
            )
        }

        static var notificationDescription: LocalizedStringResource {
            .init(
                "awards_info_sheet_notification_description",
                defaultValue: "We'll let you know if we can accommodate your upgrade request before your stay.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Description about upgrade request notifications"
            )
        }

        static var tipsTitle: LocalizedStringResource {
            .init(
                "awards_info_sheet_tips_title",
                defaultValue: "Tips for Using Nightly Upgrade Awards",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Section title for tips on using awards"
            )
        }

        static var tipSelectMoreRooms: LocalizedStringResource {
            .init(
                "awards_info_sheet_tip_select_more_rooms",
                defaultValue: "Selecting more rooms increases the likelihood of being upgraded",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Tip about selecting multiple rooms"
            )
        }

        static var tipRoomFeaturesNotGuaranteed: LocalizedStringResource {
            .init(
                "awards_info_sheet_tip_room_features_not_guaranteed",
                defaultValue: "Any original room features you select are not guaranteed with the upgrade",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Tip about room features not being guaranteed"
            )
        }

        static var tipModifyCancel: LocalizedStringResource {
            .init(
                "awards_info_sheet_tip_modify_cancel",
                defaultValue: "You can modify or cancel your request before it's confirmed and the awards will be returned to your account",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Tip about modifying or canceling requests"
            )
        }
    }
}

#Preview {
    NightlyUpgradeAwardsInfoSheet()
}
