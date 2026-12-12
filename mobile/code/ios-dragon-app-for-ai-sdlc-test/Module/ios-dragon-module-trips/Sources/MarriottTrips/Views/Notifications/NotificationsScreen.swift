//
//  NotificationsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/3/2025.
//

import SwiftUI
import CommonUI

struct NotificationsScreen: View {
    @Environment(Trip.self) private var trip
    @Environment(DataStore.self) private var dataStore
    @Environment(\.navControl) private var navControl
    @Environment(\.snackbar) private var snackbar

    @TripStorage(.notificationReadState) var readState
    @State private var scrollOffset: CGFloat = 0
    @State private var lateCheckoutExcludedPropertyIds: [String]? = nil
    @State private var showAwardActionSheet = false
    private var isFromAward: Bool

    init(isFromAward: Bool = false) {
        self.isFromAward = isFromAward
    }

    private var notifications: [any TripNotification] {
        trip.displayableNotifications
            .filter { notification in
                // Filter out late checkout notification if user/trip is not eligible
                if notification is LateCheckoutRequestNotification {
                    return trip.isEligibleForLateCheckout(
                        userIsEligible: dataStore.isUserEligibleForLateCheckout,
                        excludedPropertyIds: lateCheckoutExcludedPropertyIds
                    )
                }
                return true
            }
            .sorted {
                let lhsDate = readState.readTimestamps[$0.id]
                let rhsDate = readState.readTimestamps[$1.id]

                switch (lhsDate, rhsDate) {
                case (nil, nil): return false
                case (nil, _): return true
                case (_, nil): return false
                case (.some(let lhsDate), .some(let rhsDate)): return lhsDate > rhsDate
                }
            }
    }

    private var currentNotificationIDs: [String] {
        trip.displayableNotifications.map { $0.id }.sorted()
    }

    private var hotelMessages: [String] {
        trip.property.messages.compactMap { $0.text }
    }

    var body: some View {
        ScrollView {
            LazyVStack(spacing: .space.demiXLarge) {
                HotelInformationView()

                if !hotelMessages.isEmpty {
                    HotelMessagesCard(messages: hotelMessages)
                }

                ListStack {
                    ForEach(notifications, id: \.id) { notification in
                        NotificationCard(
                            notification: notification,
                            isRead: readState.isRead(notification.id),
                            onActionTapped: handleAction
                        )
                    }
                }
                .listStackStyle(.separatedList)
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .onScrollOffsetChange { scrollOffset = $0 }
        .scaffold(largeTitle: String(localized: title), leading: .back(action: {
            if isFromAward {
                navControl.popToSubpath(tag: NavigationTag.beforeAwards(tripId: trip.id).tag)
            } else {
                navControl.pop()
            }
        }))
        .loadTask(id: trip.id) {
            lateCheckoutExcludedPropertyIds = await dataStore.getLateCheckoutProps()
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .notificationsScreen
                ),
                requestId: "NotificationsScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onAppear {
            markCurrentNotificationsAsRead()
        }
        .onChange(of: currentNotificationIDs) { _, _ in
            markCurrentNotificationsAsRead()
        }
        .confirmationDialog(
            "",
            isPresented: $showAwardActionSheet,
            titleVisibility: .visible
        ) {
            Button(Localizable.modifyAwardRequest) {
                navControl.push(TripDestination.awards(isFromNotificationScreen: true))
            }
            Button(Localizable.cancelAwardRequest, role: .destructive) {
                Task {
                    await cancelAwardRequest()
                }
            }
            Button(Localizable.dismissAction, role: .cancel) { }
        }
    }

    private func markCurrentNotificationsAsRead() {
        let unreadNotificationIDs = currentNotificationIDs.filter { !readState.isRead($0) }
        guard !unreadNotificationIDs.isEmpty else { return }

        var updatedReadState = readState
        updatedReadState.markAllAsRead(unreadNotificationIDs)
        readState = updatedReadState
    }

    private func handleAction(_ action: NotificationAction?) {
        guard let action else { return }
        switch action {
        case .requestSuiteUpgrade:
            guard trip.showAwardUpgradeEntry else { return }
            navControl.push(TripDestination.awards(isFromNotificationScreen: true))
        case .modifySuiteUpgradeRequest:
            // 检查是否已过截止时间
            if trip.isPastAwardRequestDeadline {
                snackbar.show(
                    message: String(localized: Localizable.pastDeadlineMessage),
                    style: .error,
                    actions: [.dismiss]
                )
            } else {
                showAwardActionSheet = true
            }
        case .shareMobileKey, .learnMoreMobileKey, .custom:
            break
        }
    }

    private func cancelAwardRequest() async {
        do {
            try await dataStore.send(
                action: .cancelAwardRequest(trip),
                requestId: "NotificationsScreen - cancelAwardRequest \(trip.confirmationNumber)"
            )

            // 在后台异步刷新 award 数据，不阻塞 UI
            Task {
                try? await dataStore.send(
                    action: .updateTrip(trip, segments: [.awards], force: true),
                    requestId: "NotificationsScreen - refresh awards \(trip.confirmationNumber)"
                )
            }

            snackbar.show(
                message: String(localized: Localizable.cancelSuccessMessage),
                style: .standard,
                actions: [.dismiss]
            )
        } catch {
            snackbar.show(
                message: String(localized: Localizable.cancelErrorMessage),
                style: .error,
                actions: [.dismiss]
            )
        }
    }
}

extension NotificationsScreen {
    var title: LocalizedStringResource {
        return .init(
            "NotificationsScreen_title",
            defaultValue: "行程更新",
            table: "NotificationsScreen",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "NotificationsScreen title"
        )
    }

    enum Localizable {
        static var hotelMessagesTitle: LocalizedStringResource {
            return .init(
                "NotificationsScreen_hotelMessagesTitle",
                defaultValue: "酒店通知",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel messages card title"
            )
        }

        static var modifyAwardRequest: LocalizedStringResource {
            return .init(
                "NotificationsScreen_modifyAwardRequest",
                defaultValue: "更改申请",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Modify award request button"
            )
        }

        static var cancelAwardRequest: LocalizedStringResource {
            return .init(
                "NotificationsScreen_cancelAwardRequest",
                defaultValue: "取消申请",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel award request button"
            )
        }

        static var dismissAction: LocalizedStringResource {
            return .init(
                "NotificationsScreen_dismissAction",
                defaultValue: "取消",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Dismiss action button"
            )
        }

        static var cancelSuccessMessage: LocalizedStringResource {
            return .init(
                "NotificationsScreen_cancelSuccessMessage",
                defaultValue: "已成功取消套房升级申请",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel award request success message"
            )
        }

        static var cancelErrorMessage: LocalizedStringResource {
            return .init(
                "NotificationsScreen_cancelErrorMessage",
                defaultValue: "取消申请失败，请稍后重试",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Cancel award request error message"
            )
        }

        static var pastDeadlineMessage: LocalizedStringResource {
            return .init(
                "NotificationsScreen_pastDeadlineMessage",
                defaultValue: "正在处理您的房晚升级奖励，暂时无法修改或取消。请稍后重试。",
                table: "NotificationsScreen",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Message when past NUA deadline"
            )
        }
    }
}

fileprivate struct HotelInformationView: View {
    @Environment(Trip.self) var trip

    var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            Image.icon(.hospitality(type: .location), size: .small)
                .foregroundStyle(.brand.icon)

            Text(trip.property.name ?? "")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

fileprivate struct HotelMessagesCard: View {
    let messages: [String]
    @State private var showSheet: Bool = false

    private var combinedMessage: String {
        messages.joined(separator: "\n\n")
    }

    var body: some View {
        Button {
            showSheet = true
        } label: {
            VStack(alignment: .leading, spacing: .space.small) {
                HStack(spacing: .space.large) {
                    Image.icon(.system(type: .information), size: .small)
                        .foregroundStyle(.brand.icon)

                    Text(NotificationsScreen.Localizable.hotelMessagesTitle)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)

                    Spacer()

                    Image.icon(.system(type: .arrow_right), size: .small)
                        .foregroundStyle(.theme.icon.default)
                }

                Text(combinedMessage)
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .lineLimit(1)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, .space.xLarge)
            }
            .padding(.space.large)
            .background(.theme.background.base)
            .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusMedium.radius))
        }
        .buttonStyle(.plain)
        .sheetAdaptable(isPresented: $showSheet) {
            HotelMessagesSheet(messages: messages)
        }
    }
}

fileprivate struct HotelMessagesSheet: View {
    let messages: [String]
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(spacing: .space.demiXLarge) {
                HStack {
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image.icon(.system(type: .clear), size: .medium)
                            .foregroundStyle(.theme.icon.default)
                    }
                }
                Text(NotificationsScreen.Localizable.hotelMessagesTitle)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.titleSmall)
                    .padding(.bottom, .space.large)
            }
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, .space.large)

            ScrollView {
                VStack(alignment: .leading, spacing: .space.large) {
                    ForEach(messages, id: \.self) { message in
                        Text(message)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .foregroundStyle(.theme.text.default)
        .padding(.horizontal, .spaceRole.appMargin)
    }
}

fileprivate struct NotificationCard: View {
    let notification: any TripNotification
    let isRead: Bool
    let onActionTapped: (NotificationAction?) -> Void
    @Environment(\.navControl) private var navControl
    
    var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            Image.icon(notification.icon, size: .medium)
                .foregroundStyle(.brand.icon)
                .padding(12)
                .background(.theme.background.content)
                .border(.theme.uiElement.divider, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusSmall)
            
            VStack(alignment: .leading, spacing: .space.medium) {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(notification.title)
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                    
                    Text(notification.description)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
                
                if let cta = notification.ctaTitle {
                    TertiaryButton(cta, type: .rightIcon(icon: .system(type: .arrow_right)), verticalPadding: 0) {
                        onActionTapped(notification.action)
                    }
                }
            }
            Spacer()
        }
        .padding(.trailing, .space.demiLarge)
        .indicatorBadge(isVisible: !isRead)
        .padding(.vertical, .space.large)
    }
}

#Preview {
    @Previewable @State var trip = TripBuilder.preArrival
    
    NavigationStack {
        NotificationsScreen()
    }
    .environment(trip)
    .environment(DataStore(uxlProvider: MockUXL(), propertyStore: nil))
    .previewLocale(Locale.current.identifier, showControl: true)
    
}
