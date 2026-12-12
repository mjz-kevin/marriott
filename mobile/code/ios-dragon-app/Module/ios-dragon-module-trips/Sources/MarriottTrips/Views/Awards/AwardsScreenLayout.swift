//
//  AwardsScreenLayout.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/17/25.
//

import Foundation
import CommonUI

extension Trip {
    var awardsScreenLayout: AwardsScreenLayout {
        AwardsScreenLayout(trip: self)
    }

    struct AwardsScreenLayout {
        let trip: Trip
    }
}

extension Trip.AwardsScreenLayout {

    enum Mode {
        case create
        case edit
    }

    var mode: Mode {
        trip.awards.hasActiveRequest ? .edit : .create
    }

    var previouslyRequestedRoomIds: Set<String> {
        guard trip.awards.hasActiveRequest, let request = trip.awards.request else {
            return []
        }
        return Set(request.options.map { $0.id })
    }

    var headerTitle: LocalizedStringResource {
        switch mode {
        case .create: Localizable.createScreenTitle
        case .edit: Localizable.editScreenTitle
        }
    }

    var sectionTitle: LocalizedStringResource {
        switch mode {
        case .create: Localizable.createSectionTitle
        case .edit: Localizable.editSectionTitle
        }
    }

    var submissionValidationMessage: LocalizedStringResource {
        switch mode {
        case .create: Localizable.createValidationMessage
        case .edit: Localizable.editValidationMessage
        }
    }

    var footerButtonTitle: LocalizedStringResource {
        switch mode {
        case .create: Localizable.submitButtonTitle
        case .edit: Localizable.updateButtonTitle
        }
    }

    var tertiaryButtonTitle: LocalizedStringResource {
        switch mode {
        case .create: Localizable.guaranteeUpgradeButtonTitle
        case .edit: Localizable.cancelButtonTitle
        }
    }

    func footerButtonConfiguration(_ action: @escaping (Mode) -> Void) -> FooterConfiguration {
        switch mode {
        case .create:
            return .tertiaryButton(
                Localizable.guaranteeUpgradeButtonTitle,
                type: .rightIcon(icon: .system(type: .arrow_forward))) {
                action(mode)
            }
        case .edit:
            return .standard
        }
    }

    var cancelConfirmationTitle: LocalizedStringResource {
        Localizable.cancelConfirmationTitle
    }

    var cancelConfirmationMessage: LocalizedStringResource {
        Localizable.cancelConfirmationMessage
    }

    var cancelConfirmationDestructiveActionLabel: LocalizedStringResource {
        Localizable.cancelConfirmationDestructiveActionLabel
    }

    var cancelConfirmationDismissLabel: LocalizedStringResource {
        Localizable.cancelConfirmationDismissLabel
    }

    var cancelSuccessMessage: LocalizedStringResource {
        Localizable.cancelSuccessMessage
    }

    var cancelErrorMessage: LocalizedStringResource {
        Localizable.cancelErrorMessage
    }

    var submitSuccessMessage: LocalizedStringResource {
        Localizable.submitSuccessMessage
    }

    var submitErrorMessage: LocalizedStringResource {
        Localizable.submitErrorMessage
    }

    var currentRoomSectionTitle: LocalizedStringResource {
        Localizable.currentRoomSectionTitle
    }

    var upgradeOptionsInfoLabel: LocalizedStringResource {
        Localizable.upgradeOptionsInfoLabel
    }
}

extension Trip.AwardsScreenLayout {
    struct Localizable {

        static var createScreenTitle: LocalizedStringResource {
            .init(
                "awards_create_screen_title",
                defaultValue: "申请房晚升级奖励",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Awards screen title for creating new request"
            )
        }

        static var editScreenTitle: LocalizedStringResource {
            .init(
                "awards_edit_screen_title",
                defaultValue: "编辑我的申请",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Awards screen title for editing existing request"
            )
        }

        static var createSectionTitle: LocalizedStringResource {
            .init(
                "awards_create_section_title",
                defaultValue: "您的升级选项",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Awards section title for creating new request"
            )
        }

        static var editSectionTitle: LocalizedStringResource {
            .init(
                "awards_edit_section_title",
                defaultValue: "编辑您的客房选择",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Awards section title for editing existing request"
            )
        }

        static var createValidationMessage: LocalizedStringResource {
            .init(
                "awards_create_validation_message",
                defaultValue: "请至少选择一个选项以提交申请。",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Validation message when no options selected for new request"
            )
        }

        static var editValidationMessage: LocalizedStringResource {
            .init(
                "awards_edit_validation_message",
                defaultValue: "请至少更改一个选项以修改此申请。",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Validation message when no changes made to existing request"
            )
        }

        static var submitButtonTitle: LocalizedStringResource {
            .init(
                "awards_submit_button_title",
                defaultValue: "提交申请",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title for submitting new award request"
            )
        }

        static var updateButtonTitle: LocalizedStringResource {
            .init(
                "awards_update_button_title",
                defaultValue: "更新申请",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title for updating existing award request"
            )
        }

        static var cancelButtonTitle: LocalizedStringResource {
            .init(
                "awards_cancel_button_title",
                defaultValue: "取消申请",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title for canceling award request"
            )
        }

        static var guaranteeUpgradeButtonTitle: LocalizedStringResource {
            .init(
                "awards_guarantee_upgrade_button_title",
                defaultValue: "付费确保升级",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title for guaranteed upgrade option"
            )
        }

        static var cancelConfirmationTitle: LocalizedStringResource {
            .init(
                "awards_cancel_confirmation_title",
                defaultValue: "Cancel Award Request",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for cancel request confirmation dialog"
            )
        }

        static var cancelConfirmationMessage: LocalizedStringResource {
            .init(
                "awards_cancel_confirmation_message",
                defaultValue: "Are you sure you want to cancel your upgrade award request?",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Message for cancel request confirmation dialog"
            )
        }

        static var cancelConfirmationDestructiveActionLabel: LocalizedStringResource {
            .init(
                "awards_cancel_confirmation_destructive_action_label",
                defaultValue: "Cancel Request",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Label for destructive action to confirm cancellation"
            )
        }

        static var cancelConfirmationDismissLabel: LocalizedStringResource {
            .init(
                "awards_cancel_confirmation_dismiss_label",
                defaultValue: "Keep Editing",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Label for dismiss action in confirmation dialog"
            )
        }

        static var cancelSuccessMessage: LocalizedStringResource {
            .init(
                "awards_cancel_success_message",
                defaultValue: "Your upgrade award request has been cancelled.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Success message after cancelling request"
            )
        }

        static var cancelErrorMessage: LocalizedStringResource {
            .init(
                "awards_cancel_error_message",
                defaultValue: "We're having trouble cancelling your request. Please try again later.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error message when cancel request fails"
            )
        }

        static var submitSuccessMessage: LocalizedStringResource {
            .init(
                "awards_submit_success_message",
                defaultValue: "Request received! We'll send you an update before your stay.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Success message after submitting request"
            )
        }

        static var submitErrorMessage: LocalizedStringResource {
            .init(
                "awards_submit_error_message",
                defaultValue: "We're having trouble submitting your request. Please try again later.",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error message when submit request fails"
            )
        }

        static var currentRoomSectionTitle: LocalizedStringResource {
            .init(
                "awards_current_room_section_title",
                defaultValue: "Your Current Room",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for current room section"
            )
        }

        static var upgradeOptionsInfoLabel: LocalizedStringResource {
            .init(
                "awards_upgrade_options_info_label",
                defaultValue: "Nightly Upgrade Awards ⓘ",
                table: "Awards",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Label for info button about Nightly Upgrade Awards"
            )
        }
    }
}
