//
//  PushNotificationService.swift
//  DragonApp
//
//  Created by mai092 on 2025/11/4.
//

import UIKit

let AdobePushMobileAppUuid = "CC5DB7A4-0D12-4F60-9437-F8AD739C1D37"

#if DEBUG
let pushRegisterHost = "https://marriott-intl-mkt-stage5-m.adobe-campaign.com"
let marketingPushTrackHost = "https://marriott-intl-mid-stage5-all-t.adobe-campaign.com"
let transacationalPushTrachHosts = [
    "stagert8": "https://marriott-intl-rt-stage8-t.adobe-campaign.com",
    "stagert9": "https://marriott-intl-rt-stage9-t.adobe-campaign.com"
]
#else
let pushRegisterHost = "https://marriott-intl-mkt-prod13-lb.campaign.adobe.com"
let marketingPushTrackHost = "https://marriott-intl-mid-prod13-all-t.adobe-campaign.com"
let transacationalPushTrachHosts = [
    "prodrt16": "https://marriott-intl-rt-prod16-t.adobe-campaign.com",
    "prodrt17": "https://marriott-intl-rt-prod17-t.adobe-campaign.com",
    "prodrt18": "https://marriott-intl-rt-prod18-t.adobe-campaign.com",
    "prodrt19": "https://marriott-intl-rt-prod19-t.adobe-campaign.com",
    "prodrt20": "https://marriott-intl-rt-prod20-t.adobe-campaign.com"
]
#endif




public enum PushNotificationUserDefaultsKeys {
    public static let marketingPushOptIn = "marketingPushOptIn"
    public static let transactionalPushOptIn = "transactionalPushOptIn"
    public static let notificationOptInNudgeLastPresented = "notificationOptInNudgeLastPresented"
}

@MainActor
public class PushNotificationService: NSObject {
    private let networkClient: PushNotificationNetworkClient
    public var deviceToken: String? = nil

    public static let shared: PushNotificationService = PushNotificationService()

    private override init() {
        let configuration = PushNotificationNetworkClientConfiguration(registerHost: pushRegisterHost, trackingHost: marketingPushTrackHost)
        self.networkClient = ACPPushNotificationNetworkClient(configuration: configuration)
        super.init()
    }
}

extension PushNotificationService {
    public func registService(userId: String, transacationalPushOptIn: Bool, marketingPushOptIn: Bool) async throws {
        guard let deviceToken = deviceToken else { return }
        let params = PushNotificationRegisterParam(
            mobileAppUuid: AdobePushMobileAppUuid,
            registrationToken: deviceToken,
            userKey: userId,
            marketingOptIns: .init(optInInd: transacationalPushOptIn, mobileMarketingOptInInd: marketingPushOptIn)
        )
        try await networkClient.registerClient(params: params)
    }

    public func unregisterService(userId: String) async throws {
        guard let deviceToken = deviceToken else { return }
        let params = PushNotificationRegisterParam(
            mobileAppUuid: AdobePushMobileAppUuid,
            registrationToken: deviceToken,
            userKey: userId,
            marketingOptIns: .init(optInInd: false, mobileMarketingOptInInd: false)
        )
        try await networkClient.registerClient(params: params)
    }
}

extension PushNotificationService: @MainActor UNUserNotificationCenterDelegate {
    public func requestNotificationAuthorization() async {
        do {
            let granted = try await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge])
            if granted {
                UIApplication.shared.registerForRemoteNotifications()
            }
        } catch {

        }
    }

    public func checkNotificationPermission() async -> Bool {
        let settings = await UNUserNotificationCenter.current().notificationSettings()
        return settings.authorizationStatus == .authorized
    }

    public func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        let content = response.notification.request.content
        let payload = content.userInfo

#if DEBUG
        PushNotificationDebugRecorder.shared.record(
            userInfo: payload,
            content: content,
            trigger: .userTap
        )
#endif

        if let _ = payload["trackAction"] as? String {
            handleTransactionalPush(payload: payload)
        } else {
            handleMarketingPush(payload: payload)
        }
        completionHandler()
    }

    public func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        let content = notification.request.content

#if DEBUG
        PushNotificationDebugRecorder.shared.record(
            userInfo: content.userInfo,
            content: content,
            trigger: .foregroundDelivery
        )
#endif
        
        completionHandler([.banner, .sound])
    }

    public func clearApplicationBadge() async {
        try? await UNUserNotificationCenter.current().setBadgeCount(0)
    }

    private func handleTransactionalPush(payload: [AnyHashable : Any]) {
        Task { [payload] in
            let messageId: String? = hexString(from: payload["_mId"])
            let deliveryId: String? = hexString(from: payload["_dId"])

            guard let messageId, let deliveryId else { return }

            guard let trackAction = payload["trackAction"] as? String,
                  let trackingHost = transacationalPushTrachHosts[trackAction]
            else { return }

            let configuration = PushNotificationNetworkClientConfiguration(
                registerHost: pushRegisterHost,
                trackingHost: trackingHost
            )
            let transactionalNetworkClient = ACPPushNotificationNetworkClient(configuration: configuration)

            try await transactionalNetworkClient.trackNotificationClick(
                messageId: messageId,
                deliveryId: deliveryId
            )
        }
        handleTransacationPushDeeplink(payload)
    }

    private func handleMarketingPush(payload: [AnyHashable : Any]) {
        Task { [payload] in
            let messageId: String? = hexString(from: payload["_mId"])
            let deliveryId: String? = hexString(from: payload["_dId"])

            guard let messageId, let deliveryId else { return }

            try await networkClient.trackNotificationClick(
                messageId: messageId,
                deliveryId: deliveryId
            )
        }

        guard let actionId = payload["action_id"] as? String,
              actionId == "DL"
        else {
            return
        }

        guard let deeplink = payload["destinationURL"] as? String,
              let url = URL(string: deeplink),
              UIApplication.shared.canOpenURL(url)
        else { return }

        UIApplication.shared.open(url)
    }
}

// MARK: - Transactional Push Deep Link Handler
extension PushNotificationService {
    private func handleTransacationPushDeeplink(_ payload: [AnyHashable : Any]) {
        // Chat screen deep link handler in Trips module
        if let actionId = payload["action_id"] as? String, actionId.lowercased() == "sfc" {
            let confirmationNum: String? = {
                if let i = payload["cnum"] as? Int { return String(i) }
                if let n = payload["cnum"] as? NSNumber { return n.stringValue }
                if let s = payload["cnum"] as? String { return s}
                return nil
            }()
            
            if let confirmationNum,
               let url = URL(string: "marriottcn://mobile?fid=SFC&confirmationNumber=\(confirmationNum)"),
               UIApplication.shared.canOpenURL(url) {
                UIApplication.shared.open(url)
            }
        }
    }
}
