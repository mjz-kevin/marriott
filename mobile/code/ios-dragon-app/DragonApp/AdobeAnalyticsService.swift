//
//  AdobeAnalyticsService.swift
//  DragonApp
//
//  Created by Alan Downs on 10/30/25.
//

import Foundation
import UIKit
import SwiftUI
import Common
import AEPAnalytics
import AEPCore
import AEPIdentity
import AEPLifecycle
import AEPServices
import AEPSignal
import AEPUserProfile
import AEPTarget
import OSLog

struct AdobeAnalyticsConfiguration {
    let eventQueueLength: String
    let minBatchSize: String
    let batchQueueLimit: String
    let pushTokenKey: String
    let audienceManagerVisitorSyncIdentifier: String
    
    static var `default`: AdobeAnalyticsConfiguration {
        AdobeAnalyticsConfiguration(
            eventQueueLength: "100",
            minBatchSize: "10",
            batchQueueLimit: "100",
            pushTokenKey: "MRTPushTokenKey",
            audienceManagerVisitorSyncIdentifier: "adf7dd8sd"
        )
    }
}

class AdobeAnalyticsService: AnalyticsProvider {
    let configuration: AdobeAnalyticsConfiguration
    let environmentFileId: String
    var mainEnvironment: MainEnvironment?
    var userId: String? = nil
    
    var appLaunchedByPushNotification = false
    var appLaunchedByDeepLink = false
    
    init(configuration: AdobeAnalyticsConfiguration,
         environmentFileId: String = "697d0c070f1e/f3fb5bb59d2a/launch-cc9c89e1f45e-development") {
        self.configuration = configuration
        self.environmentFileId = environmentFileId
    }
    
    func track(event: AnalyticsEvent) {
        Task {
            let data = await defaultEventData.merging(event.properties ?? [:]) { (_, new) in new }.mapDictionary {
                ($0.key.rawValue, $0.value)
            }
            switch event.type {
            case .state:
                MobileCore.track(state: event.pageName, data: data)
                Logger.analytics.info("adobe analytics logging: state tracked - \(event.pageName) data: \n \(data)")
            case .action(let action):
                MobileCore.track(action: action, data: data.merging([AnalyticsIdentifier.pageName.rawValue: event.pageName]) { (old, _) in old })
                Logger.analytics.info("adobe analytics logging: action tracked - \(action ?? "nil") data: \n \(data)")
            }
        }
    }
    
    func userLogin(with userId: String?) {
        self.userId = userId
        
        // audience manager
        let state: MobileVisitorAuthenticationState = userId == nil ? .unknown : .authenticated
        Identity.syncIdentifiers(
            identifiers: [configuration.audienceManagerVisitorSyncIdentifier: userId ?? ""],
            authenticationState: state
        )
    }
    
    func appSceneUpdated(_ scenePhase: ScenePhase) {
        switch scenePhase {
        case .active:
            MobileCore.lifecycleStart(additionalContextData: nil)
        case .background, .inactive:
            MobileCore.lifecyclePause()
        default:
            break
        }
    }
}

fileprivate extension AdobeAnalyticsService {

    #if DEBUG
        static let TARGET_AT_PROPERTY_SWIFT = "3942393d-7dc4-0092-87ad-d21061fd1368" // China App Dev
    #else
        static let TARGET_AT_PROPERTY_SWIFT = "1cb3ae3f-a04b-ad41-dfd3-3e66367e7b71" // China App Prod
    #endif
    
    func setupAdobeServices(launchOptions: [UIApplication.LaunchOptionsKey: Any]?) {
        appLaunchedByPushNotification = launchOptions?[.remoteNotification] != nil
        appLaunchedByDeepLink = launchOptions?[.url] != nil
        
        MobileCore.setLogLevel(.warning)
        MobileCore.configureWith(appId: self.environmentFileId)
        MobileCore.updateConfigurationWith(
            configDict: [
                "target.propertyToken": AdobeAnalyticsService.TARGET_AT_PROPERTY_SWIFT,
                "messaging.useSandbox": useSandbox(),
                "messaging.eventDataset": eventDataset(),
                "optimize.datasetId": eventDataset(),
            ])
        let extensions = [
            Analytics.self,
            AEPIdentity.Identity.self,
            Lifecycle.self,
            Signal.self,
            UserProfile.self,
            Target.self
        ].compacted()
        
        let appState = UIApplication.shared.applicationState
        MobileCore.registerExtensions(extensions) {
            DispatchQueue.main.async {
                if appState != .background {
                    MobileCore.lifecycleStart(additionalContextData: nil)
                }
            }
        }
    }
}

extension AdobeAnalyticsService {
    var defaultEventData: [AnalyticsIdentifier: any Codable] {
        get async {
            var data: [AnalyticsIdentifier: any Codable] = [:]
            data[.AANALYTICS_LANGUAGE] = Locale.currentAppLocale.language.languageCode
            data[.AANALYTICS_MARRIOTT_WEBSITES] = Locale.current.region.map { "iOS" + $0.identifier }
            data[.AANALYTICS_LOGIN_STATUS] = userId != nil ? "Authenticated" : "Unauthenticated"
            data[.AANALYTICS_CUSTOMER_ID] = userId
            data[.AANALYTICS_MEMBER_COUNTRY] = await mainEnvironment?.sharedLoyaltyInfo?.memberCountry
            data[.AANALYTICS_MEMBER_STATE] = await mainEnvironment?.sharedLoyaltyInfo?.memberState
            data[.AANALYTICS_ACCOUNT_NUMBER] = await mainEnvironment?.sharedLoyaltyInfo?.memberNumber
            data[.AANALYTICS_MEMBER_LEVEL] = await mainEnvironment?.sharedLoyaltyInfo.map { "MR:" + $0.tierLevel.memberLevelForTracking }
            data[.AANALYTICS_ACCOUNT_CREATE_DATE] = await mainEnvironment?.sharedLoyaltyInfo
                .map { DateFormatter.string(date: $0.enrollmentDate, format: .medium(.hyphen)) }
            data[.AANALYTICS_ACCOUNT_AGE] = await mainEnvironment?.sharedLoyaltyInfo
                .flatMap { Date.daysBetweenDates(start: $0.enrollmentDate, end: Date.now) }
            data[.AANALYTICS_BONVOY_POINTS_BALANCE] = await mainEnvironment?.sharedLoyaltyInfo?.currentPointsBalance
            let stayNotif = await mainEnvironment?.sharedLoyaltyInfo?.isTransacationalPushOn.trackingValue ?? "N"
            let promo = UserDefaults.forUser(altCustomerId: userId)
                .bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
                .trackingValue
            let phone = await mainEnvironment?.sharedLoyaltyInfo?.countOfPhones.isNotZero.trackingValue ?? "N"
            data[.AANALYTICS_PREFERENCES] = "Biomet:N|StayNotif:\(stayNotif)|Promo:\(promo)|Phone:\(phone)"
            
            #if DEBUG
            data[.AANALYTICS_ENVIRONMENT] = "development"
            #else
            data[.AANALYTICS_ENVIRONMENT] = "production"
            #endif
            
            return data
        }
    }
    
    func useSandbox() -> Bool {
        #if PROD && !QA
        false
        #else
        true
        #endif
    }
    
    func eventDataset() -> String {
#if DEBUG
        return "64b6b22a90ee951ca9cf0961"
#else
        // Adobe thinks the value is the same in production now
        return "64b6b22a90ee951ca9cf0961"
#endif
    }
    
    /**
     *  Application Version
     *
     *  @return App Version
     */
    private var appVersion: String {
        guard let short = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String,
              let vers = Bundle.main.infoDictionary?["CFBundleVersion"] as? String
        else {
            return ""
        }
        return "\(short).\(vers)"
    }
}

extension AdobeAnalyticsService {
    func getIdentityURLParameters(completion: @escaping (([String: String]?) -> Void))
    {
        AEPIdentity.Identity.getUrlVariables { result, error in
            guard let params = result?.split(separator: "="),
                  params.count == 2,
                  let key = params.first,
                  let value = params.last
            else {
                completion(nil)
                return
            }

            let dict = [String(key): String(value)]
            completion(dict)
        }
    }
}

extension AdobeAnalyticsService {
    func application(didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) {
        setupAdobeServices(launchOptions: launchOptions)
    }
    
    func handleApplicationOpenURL(_ url: URL, options: [UIApplication.OpenURLOptionsKey: Any]?) {
#if !PROD || QA
//        if !ProcessInfo.processInfo.mrt_isAutomationTesting() {
//            MRTReportBreadcrumb("starting Assurance with \(url.absoluteString)")
//            Assurance.startSession(url: url)
//        }
#endif
    }
}

public extension Logger {
    private static let subsystem = #bundle.bundleIdentifier ?? "com.marriott.dragon"
    
    static let analytics = Logger(subsystem: subsystem, category: "AdobeAnalytics")
    
}

private extension Int {
    
    var isNotZero: Bool {
        self != 0 ? true : false
    }
}

private extension Bool {
    
    var trackingValue: String {
        switch self {
        case true: "Y"
        case false: "N"
        }
    }
}

private extension LoyaltyTier {
    
    var memberLevelForTracking: String {
        switch self {
        case .member: "Basic"
        case .silver: "Silver"
        case .gold: "Gold"
        case .platinum: "Platinum"
        case .titanium: "Titanium"
        case .ambassador: "Ambassador"
        }
    }
}
