//
//  TripNotificationProtocol.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/3/2025.
//

import Foundation
import SwiftUI
import CommonUI

// MARK: - Core Protocol

protocol TripNotification: Sendable, Identifiable, Equatable {
    var id: String { get }
    var icon: Icon { get }
    var title: LocalizedStringResource { get }
    var description: LocalizedStringResource { get }
    var ctaTitle: LocalizedStringResource? { get }
    var action: NotificationAction? { get }
}

extension TripNotification {
    var isActionable: Bool { ctaTitle != nil }
}

// MARK: - Supporting Types

enum NotificationAction: Sendable {
    case requestSuiteUpgrade
    case modifySuiteUpgradeRequest
    case shareMobileKey
    case learnMoreMobileKey
    case custom(deepLink: String)
}

// MARK: - Concrete Implementation Examples

enum LateCheckoutRequestNotification: TripNotification {
    /// Phase of the late checkout request (aligned with Android)
    enum Phase {
        case checkInModifiable  // During stay
        case checkOutEligible   // Checkout day
    }

    case notRequested(standardCheckoutTime: LocalTime, phase: Phase)
    case requested(checkoutTime: LocalTime, phase: Phase)
    case granted(checkoutTime: LocalTime, checkoutDate: LocalDate, phase: Phase)

    var id: String {
        switch self {
        case .notRequested(_, let phase):
            return "lateCheckOutNotRequested_\(phase)"
        case .requested(_, let phase):
            return "lateCheckOutRequested_\(phase)"
        case .granted(_, _, let phase):
            return "lateCheckOutGranted_\(phase)"
        }
    }

    var icon: Icon {
        .loyalty(type: .priority_late_checkout)
    }

    var title: LocalizedStringResource {
        switch self {
        case .notRequested(let standardCheckoutTime, _):
            return .init(
                "notification_late_checkout_not_requested_title",
                defaultValue: "退房时间为\(standardCheckoutTime.formatted(.hourMinute))",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Standard checkout time title"
            )
        case .requested:
            return .init(
                "notification_late_checkout_requested_title",
                defaultValue: "已请求延迟退房",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late checkout requested title"
            )
        case .granted:
            return .init(
                "notification_late_checkout_granted_title",
                defaultValue: "已确认延迟退房",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late checkout granted title"
            )
        }
    }

    var description: LocalizedStringResource {
        switch self {
        case .notRequested:
            // NotRequestedCheckOutEligible - same message for both phases
            return .init(
                "notification_late_checkout_not_requested_description",
                defaultValue: "如果需要延迟退房，您可以通过在线客服、拨打电话或服务台进行确认。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late checkout not requested description"
            )
        case .requested(let checkoutTime, let phase):
            // Different messages based on phase (aligned with Android)
            switch phase {
            case .checkInModifiable:
                return .init(
                    "notification_late_checkout_requested_checkin_modifiable_description",
                    defaultValue: "我们收到了您延迟到\(checkoutTime.formatted(.hourMinute))退房的请求。请于此处查看更新或联系前台确认。",
                    table: "Notifications",
                    bundle: .atURL(Bundle.module.bundleURL),
                    comment: "Late checkout requested during stay description"
                )
            case .checkOutEligible:
                return .init(
                    "notification_late_checkout_requested_checkout_eligible_description",
                    defaultValue: "您已申请在\(checkoutTime.formatted(.hourMinute))办理延迟退房。请联系前台以确认可以延迟退房。",
                    table: "Notifications",
                    bundle: .atURL(Bundle.module.bundleURL),
                    comment: "Late checkout requested on checkout day description"
                )
            }
        case .granted(let checkoutTime, let checkoutDate, let phase):
            // Different messages based on phase (aligned with Android)
            switch phase {
            case .checkInModifiable:
                return .init(
                    "notification_late_checkout_granted_checkin_modifiable_description",
                    defaultValue: "您已准备好于\(checkoutDate.formatted(.monthDay))在\(checkoutTime.formatted(.hourMinute))延迟退房。",
                    table: "Notifications",
                    bundle: .atURL(Bundle.module.bundleURL),
                    comment: "Late checkout granted during stay description"
                )
            case .checkOutEligible:
                return .init(
                    "notification_late_checkout_granted_checkout_eligible_description",
                    defaultValue: "您已准备好今天在\(checkoutTime.formatted(.hourMinute))办理延迟退房。",
                    table: "Notifications",
                    bundle: .atURL(Bundle.module.bundleURL),
                    comment: "Late checkout granted on checkout day description"
                )
            }
        }
    }

    var ctaTitle: LocalizedStringResource? { nil }

    var action: NotificationAction? { nil }
}

enum CheckoutCompletionNotification: TripNotification {
    case success
    case successOTA

    var id: String {
        switch self {
        case .success: return "checkedOutSuccess"
        case .successOTA: return "checkedOutSuccessOTA"
        }
    }

    var icon: Icon { .loyalty(type: .more_points_on_stays) }

    var title: LocalizedStringResource {
        // Same title for both (aligned with Android)
        return .init(
            "notification_checked_out_success_title",
            defaultValue: "感谢您的光临",
            table: "Notifications",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Checked out success title"
        )
    }

    var description: LocalizedStringResource {
        switch self {
        case .success:
            return .init(
                "notification_checked_out_success_description",
                defaultValue: "本次住宿所赚取的万豪旅享家积分和晚数将在 72 小时内计入您的账户。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Checked out success description"
            )
        case .successOTA:
            return .init(
                "notification_checked_out_success_ota_description",
                defaultValue: "希望您享受到了愉快的住宿体验。通过我们直接预订，完成合格住宿即可赚取积分以及会员奖励住宿。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Checked out success OTA description"
            )
        }
    }

    var ctaTitle: LocalizedStringResource? { nil }

    var action: NotificationAction? { nil }
}

enum SuiteUpgradeNotification: TripNotification {
    case eligible
    case notEligible
    case pending
    case approved
    case denied

    var id: String {
        switch self {
        case .eligible: return "snaEligible"
        case .notEligible: return "snaNotEligible"
        case .pending: return "snaUpgradePending"
        case .approved: return "snaUpgradeApproved"
        case .denied: return "snaUpgradeDenied"
        }
    }

    var icon: Icon {
        .loyalty(type: .suite_night_awards)
    }

    var title: LocalizedStringResource {
        switch self {
        case .eligible:
            return .init(
                "notification_sna_eligible_title",
                defaultValue: "您已符合升级条件",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA eligible title"
            )
        case .notEligible:
            return .init(
                "notification_sna_not_eligible_title",
                defaultValue: "何处查看我的房晚升级奖励？",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA not eligible title"
            )
        case .pending:
            return .init(
                "notification_sna_upgrade_pending_title",
                defaultValue: "正在等待升级",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade pending title"
            )
        case .approved:
            return .init(
                "notification_sna_upgrade_approved_title",
                defaultValue: "您的升级申请已获批准",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade approved title"
            )
        case .denied:
            return .init(
                "notification_sna_upgrade_denied_title",
                defaultValue: "很抱歉",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade denied title"
            )
        }
    }

    var description: LocalizedStringResource {
        switch self {
        case .eligible:
            return .init(
                "notification_sna_eligible_description",
                defaultValue: "申请使用房晚升级奖励兑换本次住宿。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA eligible description"
            )
        case .notEligible:
            return .init(
                "notification_sna_not_eligible_description",
                defaultValue: "此预订不符合升级条件，但仍可累计用于续享尊贵会籍。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA not eligible description"
            )
        case .pending:
            return .init(
                "notification_sna_upgrade_pending_description",
                defaultValue: "如果您的房晚升级奖励仍待确认，我们将在您入住前通知您。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade pending description"
            )
        case .approved:
            return .init(
                "notification_sna_upgrade_approved_description",
                defaultValue: "您的房晚升级奖励申请已获批准，您的客房也已升级。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade approved description"
            )
        case .denied:
            return .init(
                "notification_sna_upgrade_denied_description",
                defaultValue: "很遗憾，我们无法满足您的房晚升级奖励申请。您的奖励将自动退还至您的账户。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "SNA upgrade denied description"
            )
        }
    }

    var ctaTitle: LocalizedStringResource? {
        switch self {
        case .eligible:
            return .init(
                "notification_cta_request_upgrade",
                defaultValue: "申请房晚升级奖励",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request upgrade CTA"
            )
        case .pending:
            return .init(
                "notification_cta_modify_request",
                defaultValue: "更改我的需求",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Modify request CTA"
            )
        default:
            return nil
        }
    }

    var action: NotificationAction? {
        switch self {
        case .eligible:
            return .requestSuiteUpgrade
        case .pending:
            return .modifySuiteUpgradeRequest
        default:
            return nil
        }
    }
}

enum MobileKeyNotification: TripNotification {
    case preArrival
    case requestedMobileCheckIn
    case requestedPhysicalCheckIn
    case readyWithSharing
    case readyWithoutSharing

    var id: String {
        switch self {
        case .preArrival: return "mobileKeyPreArrival"
        case .requestedMobileCheckIn: return "mobileKeyRequestedMobileCheckIn"
        case .requestedPhysicalCheckIn: return "mobileKeyRequestedPhysicalCheckIn"
        case .readyWithSharing: return "mobileKeyReadyWithKeySharing"
        case .readyWithoutSharing: return "mobileKeyReadyWithoutKeySharing"
        }
    }

    var icon: Icon {
        .hospitality(type: .keyless_entry)
    }

    var title: LocalizedStringResource {
        switch self {
        case .preArrival:
            return .init(
                "notification_mobile_key_pre_arrival_title",
                defaultValue: "酒店开通手机房卡服务",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key pre-arrival title"
            )
        case .requestedMobileCheckIn:
            return .init(
                "notification_mobile_key_requested_title",
                defaultValue: "您已申请开通手机房卡",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key requested title"
            )
        case .requestedPhysicalCheckIn:
            return .init(
                "notification_mobile_key_physical_checkin_title",
                defaultValue: "请前往前台办理手机房卡",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key physical check-in title"
            )
        case .readyWithSharing:
            return .init(
                "notification_mobile_key_ready_sharing_title",
                defaultValue: "分享您的手机房卡",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key ready with sharing title"
            )
        case .readyWithoutSharing:
            return .init(
                "notification_mobile_key_ready_title",
                defaultValue: "已为您准备就绪",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key ready title"
            )
        }
    }

    var description: LocalizedStringResource {
        switch self {
        case .preArrival:
            return .init(
                "notification_mobile_key_pre_arrival_description",
                defaultValue: "入住期间，使用手机房卡即可进出客房并畅行酒店内其他区域。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key pre-arrival description"
            )
        case .requestedMobileCheckIn:
            return .init(
                "notification_mobile_key_requested_description",
                defaultValue: "您将在客房备妥后收到您的手机房卡。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key requested description"
            )
        case .requestedPhysicalCheckIn:
            return .init(
                "notification_mobile_key_physical_checkin_description",
                defaultValue: "为了保障您的安全，我们需要验证您的身份方可提供手机房卡。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key physical check-in description"
            )
        case .readyWithSharing:
            return .init(
                "notification_mobile_key_ready_sharing_description",
                defaultValue: "邀请至多 3 位宾客进入您的客房",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key ready with sharing description"
            )
        case .readyWithoutSharing:
            return .init(
                "notification_mobile_key_ready_description",
                defaultValue: "利用手机房卡解锁您的客房及酒店内其他区域。",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile key ready description"
            )
        }
    }

    var ctaTitle: LocalizedStringResource? {
        switch self {
        case .preArrival, .requestedMobileCheckIn:
            return .init(
                "notification_cta_learn_more",
                defaultValue: "了解详情",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Learn more CTA"
            )
        case .readyWithSharing:
            return .init(
                "notification_cta_start_sharing",
                defaultValue: "开启分享之旅",
                table: "Notifications",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Start sharing CTA"
            )
        default:
            return nil
        }
    }

    var action: NotificationAction? {
        switch self {
        case .preArrival, .requestedMobileCheckIn:
            return .learnMoreMobileKey
        case .readyWithSharing:
            return .shareMobileKey
        default:
            return nil
        }
    }
}
