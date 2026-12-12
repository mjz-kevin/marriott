//
//  NotificationNudgeManager.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/17/25.
//

import Foundation
import UXL
import Common

fileprivate typealias StorageKey = String

private let storageKeyBirthday: StorageKey = "notificationNudge_birthday"
private let storageKeyLastTier: StorageKey = "notificationNudge_lastTier"
private let storageKeyTierWelcomeDisplayed: StorageKey = "notificationNudge_tierWelcomeDisplayed"
private let storageKeyTierRenewedDisplayedYear: StorageKey = "notificationNudge_tierRenewedDisplayedYear"
//private let storageKeyLastProfileRefreshNudgeTimestamp = "notificationNudge_lastProfielRefreshNudge"
//private let storageKeyLastProfileUpdateTimestamp = "notificationNudge_lastProfielRefreshNudge"
private let storageKeyNextProfileRefreshNudge: StorageKey = "notificationNudge_nextProfileRefreshNudge"
private let storageKeyAnnualEliteLastDisplayed: StorageKey = "notificationNudge_annualEliteLastDisplayed"

@MainActor
@Observable
class NotificationNudgeManager {
    
    var sharedLoyaltyInfo: SharedLoyaltyInfo? = nil
    private var altCustomerId: String? { sharedLoyaltyInfo?.altCustomerId }

    private var authEnvironment: AuthEnvironment
    private(set) var currentNotification: NotificationNudge? = nil
    private var notificationQueue: [NotificationNudge] = []
    private var useFullScreenPushOptInDualAfterJoinWelcome = false

    private var birthdayChecked: Bool = false
    let profileRefreshIntervalInitial = 45
    let profileRefreshIntervalAfterUpdate = 365
    let profileRefreshIntervalAfterNudgeClose = 90
    var annualProcessingInterrupt = false
    private var daysBetweenNotificationReAsk: Int = 30

    init(authEnvironment: AuthEnvironment ) {
        self.authEnvironment = authEnvironment
        
        // init birthdayChecked
        let year = Calendar.current.component(.year, from: Date())
        birthdayChecked = UserDefaults.standard.integer(forKey: storageKeyBirthday) == year
        
        trackNotificationChanges()
    }
    
    public func loadAppConfig(_ appConfig: AppConfiguration) {
        annualProcessingInterrupt = appConfig.annualProcessingInterrupt ?? false
    }
    
    public func onPersonalInfoUpdated() {
        saveNextProfileRefreshNudge(daysFromNow: profileRefreshIntervalAfterUpdate)
    }
    
    private func trackNotificationChanges() {
        withObservationTracking {
            _ = authEnvironment.showEnrollmentNotifications
            _ = sharedLoyaltyInfo
        } onChange: {
            Task { @MainActor in
                self.checkWelcome()
                self.checkBirthday()
                self.checkTier()
                self.checkProfileRefresh()
                self.checkAnnualElite()
                if !self.authEnvironment.showEnrollmentNotifications {
                    self.checkPushOptInNudgeIfNeeded()
                }

                self.trackNotificationChanges()
            }
        }
    }
    
    private func show(_ nudge: NotificationNudge) {
        self.notificationQueue.append(nudge)
        if self.currentNotification == nil {
            currentNotification = notificationQueue.removeFirstOrNil()
            notificationDisplayed()
        }
    }
    
    func dismissNotification() {
        let dismissed = currentNotification
        currentNotification = notificationQueue.removeFirstOrNil()
        notificationDisplayed()
        if case .welcome = dismissed {
            useFullScreenPushOptInDualAfterJoinWelcome = true
            checkPushOptInNudgeIfNeeded()
        }
    }
    
    private func notificationDisplayed() {
        guard let currentNotification else { return }
        switch currentNotification {
            
        case .welcome(_):
            authEnvironment.enrollmentNotificationsDisplayed()
        case .birthday(_, _):
            let year = Calendar.current.component(.year, from: Date())
            UserDefaults.standard.set(year, forKey: storageKeyBirthday)
        case .tierWelcome(_, let tier, _):
            UserDefaults.standard.set(tier.rawValue, forKey: storageKeyTierWelcomeDisplayed.with(sharedLoyaltyInfo))
        case .tierRenewed(_, _, _):
            UserDefaults.standard.set(Calendar.current.component(.year, from: Date()), forKey: storageKeyTierRenewedDisplayedYear.with(sharedLoyaltyInfo))
        case .profileRefresh(phoneNumber: _, emailAddress: _):
            saveNextProfileRefreshNudge(daysFromNow: profileRefreshIntervalAfterNudgeClose)
        case .annualElite(_):
            UserDefaults.standard.set(Date.now, forKey: storageKeyAnnualEliteLastDisplayed.with(sharedLoyaltyInfo))
        case .pushOptInDual, .pushOptInMarketingOnly:
            recordOptInNudgePresented()
        }
    }
    
    private func saveNextProfileRefreshNudge(daysFromNow: Int) {
        UserDefaults.standard.set(Date.now.addingTimeInterval(TimeInterval(daysFromNow * 24 * 60 * 60)), forKey: storageKeyNextProfileRefreshNudge.with(sharedLoyaltyInfo))
    }
    
    private func checkWelcome() {
        if let sharedLoyaltyInfo = self.sharedLoyaltyInfo, self.authEnvironment.showEnrollmentNotifications {
            self.show(.welcome(userName: sharedLoyaltyInfo.welcomeNudgeUserName))
        }
    }
    
    private func checkBirthday() {
        if !self.birthdayChecked, let sharedLoyaltyInfo = self.sharedLoyaltyInfo, let birthday = sharedLoyaltyInfo.birthday?.toBirthdate() {
            let calendar = Calendar.current
            let now = Date()
            let startOfToday = calendar.startOfDay(for: now)
            let startOfTargetDate = calendar.startOfDay(for: birthday)
            if let startOfEighthDay = calendar.date(byAdding: .day, value: 8, to: startOfToday), startOfTargetDate >= startOfToday && startOfTargetDate < startOfEighthDay {
                self.show(.birthday(userName: sharedLoyaltyInfo.givenName, tier: sharedLoyaltyInfo.tierLevel))
            }
        }
    }
    
    private func checkTier() {
        guard let sharedLoyaltyInfo = self.sharedLoyaltyInfo else { return }
        let year = Calendar.current.component(.year, from: Date())
        let currentTier = sharedLoyaltyInfo.tierLevel.rawValue
        let lastTier = UserDefaults.standard.integer(forKey: storageKeyLastTier.with(sharedLoyaltyInfo))
        let tierWelcomeDisplayed = UserDefaults.standard.integer(forKey:  storageKeyTierWelcomeDisplayed.with(sharedLoyaltyInfo))
        UserDefaults.standard.set(currentTier, forKey: storageKeyLastTier.with(sharedLoyaltyInfo))
        let lastDisplayedYear = UserDefaults.standard.integer(forKey:  storageKeyTierRenewedDisplayedYear.with(sharedLoyaltyInfo))
        let tierRenewalDisplayed = lastDisplayedYear == year || lastDisplayedYear == 0
        if lastDisplayedYear == 0 {
            UserDefaults.standard.set(Calendar.current.component(.year, from: Date()), forKey: storageKeyTierRenewedDisplayedYear.with(sharedLoyaltyInfo))
        }
        if tierWelcomeDisplayed != currentTier && lastTier > 0 && currentTier > lastTier {
            self.show(.tierWelcome(userName: sharedLoyaltyInfo.givenName, tier: sharedLoyaltyInfo.tierLevel, memberRewardsNumber: sharedLoyaltyInfo.memberNumber))
        } else if !tierRenewalDisplayed && sharedLoyaltyInfo.hasRenewed == true && sharedLoyaltyInfo.tierLevel != .member {
            self.show(.tierRenewed(userName: sharedLoyaltyInfo.givenName, tier: sharedLoyaltyInfo.tierLevel, memberRewardsNumber: sharedLoyaltyInfo.memberNumber))
        }
    }
    
    private func checkProfileRefresh() {
        guard let sharedLoyaltyInfo, let contactInfo = sharedLoyaltyInfo.contactInfo else { return }
        
        guard let nextProfileRefreshNudge = UserDefaults.standard.object(forKey: storageKeyNextProfileRefreshNudge) as? Date else {
            saveNextProfileRefreshNudge(daysFromNow: profileRefreshIntervalInitial)
            return
        }
        if nextProfileRefreshNudge <= Date.now {
            self.show(.profileRefresh(
                phoneNumber: PhoneNumberFormatter.formatForDisplay(
                    contactInfo.phoneNo,
                    countryCode: contactInfo.address.countryCode ?? "CN"
                ),
                emailAddress: contactInfo.email
            ))
        }
    }

    public func checkPushOptInNudgeIfNeeded() {
        guard isPreliminaryPushOptInAvailable else { return }
        guard let info = sharedLoyaltyInfo else { return }
        guard !pushOptInNudgeAlreadyQueuedOrVisible() else { return }
        optInDateExpiredPresentNudgeIfNotConsented(
            countryCode: info.contactInfo?.address.countryCode ?? "*",
        )
    }

    private var optInPresentedDate: Date {
        get {
            guard let id = altCustomerId else { return .distantPast }
            let date = UserDefaults.forUser(altCustomerId: id).object(forKey: PushNotificationUserDefaultsKeys.notificationOptInNudgeLastPresented) as? Date
            return date ?? .distantPast
        }
    }

    private func recordOptInNudgePresented() {
        guard let id = altCustomerId else { return }
        UserDefaults.forUser(altCustomerId: id).set(Date(), forKey: PushNotificationUserDefaultsKeys.notificationOptInNudgeLastPresented)
    }

    private var isPreliminaryPushOptInAvailable: Bool {
        let presented = optInPresentedDate
        if presented == .distantPast { return true }
        let calendar = Calendar.current
        #if DEBUG
        let minuteOverride = 10 // This value is for QA test
        if minuteOverride > 0, let reAsk = calendar.date(byAdding: .minute, value: minuteOverride, to: presented) {
            return reAsk < Date()
        }
        #endif
        guard let reAsk = calendar.date(byAdding: .day, value: daysBetweenNotificationReAsk, to: presented) else { return false }
        return reAsk < Date()
    }

    private func optInDateExpiredPresentNudgeIfNotConsented(countryCode: String) {
        guard let id = altCustomerId else { return }
        let dualPresentation: PushOptInDualPresentation = useFullScreenPushOptInDualAfterJoinWelcome ? .fullScreenJoin : .bottomSheet
        useFullScreenPushOptInDualAfterJoinWelcome = false
        let persistedMarketingOptIn = UserDefaults.forUser(altCustomerId: id).bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
        if canUserSeeTransactionalNudge {
            show(.pushOptInDual(countryCode: countryCode, presentation: dualPresentation, marketingOptIn: persistedMarketingOptIn))
        } else if canUserSeeMarketingNudge {
            show(.pushOptInMarketingOnly)
        }
    }

    private var canUserSeeMarketingNudge: Bool {
        guard let id = altCustomerId else { return false }
        return !UserDefaults.forUser(altCustomerId: id).bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
    }

    private var canUserSeeTransactionalNudge: Bool {
        guard let id = altCustomerId else { return false }
        return !UserDefaults.forUser(altCustomerId: id).bool(forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)
    }

    
    private func pushOptInNudgeAlreadyQueuedOrVisible() -> Bool {
        if case .pushOptInDual = currentNotification { return true }
        if case .pushOptInMarketingOnly = currentNotification { return true }
        return notificationQueue.contains { nudge in
            if case .pushOptInDual = nudge { return true }
            if case .pushOptInMarketingOnly = nudge { return true }
            return false
        }
    }

    private func checkAnnualElite() {
        guard annualProcessingInterrupt, let sharedLoyaltyInfo = self.sharedLoyaltyInfo else { return }
        let enrollmentTimeElapsed = (Calendar.current.dateComponents([.day], from: sharedLoyaltyInfo.enrollmentDate, to: Date()).day ?? 0) >= 60
        let lastDisplayTime = UserDefaults.standard.object(forKey: storageKeyAnnualEliteLastDisplayed.with(sharedLoyaltyInfo)) as? Date ?? Date.now
        let lastDisplayTimeElapsed = (Calendar.current.dateComponents([.day], from: lastDisplayTime, to: Date()).day ?? 0) >= 30
        if enrollmentTimeElapsed && lastDisplayTimeElapsed {
            self.show(.annualElite(tier: sharedLoyaltyInfo.tierLevel))
        }
    }
}

extension StorageKey {
    fileprivate func with(_ sharedLoyaltyInfo: SharedLoyaltyInfo?) -> StorageKey {
        return self + "_" + (sharedLoyaltyInfo?.memberNumber ?? "")
    }
}

extension SharedLoyaltyInfo {
    var welcomeNudgeUserName: String {
        localGivenName?.nilIfBlank() ?? givenName
    }
}

fileprivate extension String {
    func toBirthdate() -> Date? {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let date = formatter.date(from: self)
        if date != nil {
            return date
        } else {
            formatter.defaultDate = Calendar.current.startOfDay(for: Date())
            formatter.dateFormat = "MM-dd"
            return formatter.date(from: self)
        }
    }
}


private extension Array {
    /// Removes the first element of the array and returns it,
    /// or returns nil if the array is empty.
    mutating func removeFirstOrNil() -> Element? {
        // Check if the array is empty first
        guard !isEmpty else {
            return nil
        }
        // If not empty, call the standard removeFirst()
        return removeFirst()
    }
}
