//
//  Untitled.swift
//  Loyalty
//
//  Created by mai092 on 2025/11/17.
//

import Foundation
import UXL
import Common

extension LoyaltyUXLGraph.IOSChinaGuestCommunicationPreferencesQuery.Data.Customer {
    var isTransactionalPushOn: Bool {
        if let matched = subscriptions?.first(where: {$0?.guestServiceDeviceId == BaseFoundation.deviceIdentifier }),
           let subscribed = matched?.subscribed
        {
            return subscribed
        }
        return UserDefaults.forUser(altCustomerId: id).bool(forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)
    }

    var isMarketingPushOn: Bool {
        UserDefaults.forUser(altCustomerId: id).bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
    }
}
