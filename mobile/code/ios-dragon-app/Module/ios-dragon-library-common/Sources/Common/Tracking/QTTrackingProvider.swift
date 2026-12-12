//
//  QTTrackingProvider.swift
//  Common
//
//  Created by Tao on 2026/6/25.
//  

import Foundation
import QTCommon
import AppTrackingTransparency
import QTSDKMonitor


extension QTConfigure {
    static let primaryDomain = "https://quickaplus-he-api-cn-shanghai.aliyuncs.com"
}

public func ResetQTStorePath() {
    QTConfigure.resetStorePath()
}

public final class QTTrackingProvider: Sendable {
    public static let shared: QTTrackingProvider = QTTrackingProvider()
    
    let queue = DispatchQueue(
        label: "com.marriott.china.ios.QTTrackingProvider",
        qos: .background,
        target: DispatchQueue.global()
    )
    
    public func deviceID() -> String { QTConfigure.umidString() }
    
    public func initialize(appKey: String) async {
        QTConfigure.isHook(false)
#if DEBUG
        let channel: String? = "Dev"
        QTConfigure.setLogEnabled(UserDefaults.standard.bool(forKey: QTTrackingProvider.isLogEnabledKey))
        QTConfigure.setSDKMonitorEnable(true)
#else
        let channel: String? = nil /// App Store
#endif
        let status = await ATTrackingManager.requestTrackingAuthorization()
        if status != .authorized {
            QTConfigure.customSetIdfaBlock { "" }
        }
        QTConfigure.setCustomDomain(QTConfigure.primaryDomain, standbyDomain: nil)
        let _: Void = QTConfigure.initWithAppkey(appKey, channel: channel)
        observeLocation()
    }
    
    func observeLocation() {
        if let location = CoreLocationService.default.location {
            setLatitude(location.coordinate.latitude, longitude: location.coordinate.longitude)
            return
        }
        
        withObservationTracking({ CoreLocationService.default.location }) {
            Task.detached {
                self.observeLocation()
            }
        }
    }
    
    func observeEnteringBackground() {
        NotificationCenter.default.addObserver(
            forName: UIApplication.didEnterBackgroundNotification,
            object: nil,
            queue: nil) { _ in
                self.clearUTMAttributes()
            }
    }
    
    public func handleURL(_ url: URL) {
        QTConfigure.initUrl(url)
    }
    
    func extractUTMAttributes(from url: URL) {
        var attributes: TrackingAttributes = [:]
        for (key, value) in url.queryParameters {
            if key.lowercased().hasPrefix("utm_") {
                attributes[key] = value
            }
        }
        QTMobClick.registerGlobalProperty(attributes)
    }
    
    func clearUTMAttributes() {
        QTMobClick.getGlobalProperties()?.keys
            .compactMap({ $0.base as? String })
            .filter({ $0.lowercased().hasPrefix("utm_") })
            .forEach { key in
                QTMobClick.unregisterGlobalProperty(key)
            }
    }
}

#if DEBUG
public extension QTTrackingProvider {
    static let isLogEnabledKey = "isLogEnabledKey"

    func setLogEnable(_ enable: Bool) {
        QTConfigure.setLogEnabled(enable)
    }
}
#endif

extension QTTrackingProvider: TrackingProvider {
    public var channel: TrackingChannel { .qt }

    public func track(
        _ event: String,
        pageName: String?,
        attributes: TrackingAttributes,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        queue.async {
            if let pageName {
                QTMobClick.event(event, pageName: pageName, attributes: attributes)
            } else {
                QTMobClick.event(event, attributes: attributes)
            }
            Log.os.info(
                "【QT】 【Event】event: \(event) pageName: \(pageName)",
                attributes: attributes,
                file: file,
                function: function,
                line: line
            )
        }
    }
    
    public func enterPage(
        _ pageName: String,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        queue.async {
            QTMobClick.beginLogPageView(pageName)
            Log.os.info(
                "【QT】【Enter Page】pageName: \(pageName)",
                file: file,
                function: function,
                line: line
            )
        }
    }
    
    public func exitPage(
        _ pageName: String,
        attributes: TrackingAttributes,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        queue.async {
            UMSpm.updatePageProperties(pageName, properties: attributes)
            QTMobClick.endLogPageView(pageName)
            Log.os.info(
                "【QT】【Exit Page】pageName: \(pageName)",
                attributes: attributes,
                file: file,
                function: function,
                line: line
            )
        }
    }
    
    public func configGlobalAttributes(_ attributes: TrackingAttributes) {
        QTMobClick.registerGlobalProperty(attributes)
    }
    
    public func clearGlobalAttributes(_ keys: [AnyHashable]) {
        keys.compactMap({ $0 as? String }).forEach { key in
            QTMobClick.unregisterGlobalProperty(key)
        }
    }
    
    public func profileSignIn(
        _ altCustomerId: String,
        attributes: TrackingAttributes,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        QTMobClick.profileSignIn(withPUID: altCustomerId)
        QTMobClick.event("$$_user_profile", attributes: attributes)
        
        Log.os.info(
            "【QT】【Sign In】altCustomerId: \(altCustomerId)",
            attributes: attributes,
            file: file,
            function: function,
            line: line
        )
    }
    
    public func profileSignOff(file: String = #fileID, function: String = #function, line: UInt = #line) {
        QTMobClick.profileSignOff()
        
        Log.os.info(
            "【QT】【Sign Out】",
            file: file,
            function: function,
            line: line
        )
    }
    
    public func setLatitude(_ latitude: Double, longitude: Double) {
        QTMobClick.setLatitude(latitude, longitude: longitude)
    }
    
    public func extracGlobalAttributes(from params: TrackingAttributes) {
        
    }
}
