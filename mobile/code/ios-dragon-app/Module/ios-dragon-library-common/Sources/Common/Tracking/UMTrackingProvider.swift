//
//  UMTrackingProvider.swift
//  Common
//
//  Created by Tao on 2026/6/25.
//  

#if canImport(UMCommon)

import Foundation
import UMCommon
import Synchronization
import AppTrackingTransparency
import Common

public final class UMTrackingProvider: NSObject, @unchecked Sendable {
    var delegates: [UMCommonDeepLinkDelegate] = []
    
    public static let shared: UMTrackingProvider = UMTrackingProvider()
    
    var globalAttributes: TrackingAttributes = [:]
    let queue = DispatchQueue(
        label: "com.marriott.china.ios.UMTrackingProvider",
        qos: .background,
        target: DispatchQueue.global()
    )
    
    private override init() {
        super.init()
        UMCommonDeepLink.sharedInstance().delegate = self
    }
    
    public func umengZID() -> String { UMConfigure.getUmengZID() }
    
    public func initialize(appKey: String) async {
        let _ = await ATTrackingManager.requestTrackingAuthorization()
        
#if DEBUG
        let channel: String? = "Dev"
        UMConfigure.setLogEnabled(true)
#else
        let channel: String? = nil /// App Store
#endif
        UMConfigure.initWithAppkey(appKey, channel: channel)
        
        observeLocation()
        configDefaultAttributes()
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
    
    public func configDefaultAttributes() {
        clearGlobalAttributes([
            TrackingAttributesKey.campaignCode,
            TrackingAttributesKey.campaignName
        ])
        
        configGlobalAttributes([
            TrackingAttributesKey.campaignCode: "",
            TrackingAttributesKey.campaignName: ""
        ])
    }
}

extension UMTrackingProvider: TrackingProvider {
    public var channel: TrackingChannel { .um }

    public func track(
        _ event: String,
        pageName: String?,
        attributes: TrackingAttributes,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        queue.async {
            MobClick.event(event, attributes: self.globalAttributes.appending(attributes))
            Log.os.info("【UM】 【Event】\(event) \(pageName)", attributes: attributes)
        }
    }

    public func enterPage(
        _ pageName: String,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        queue.async {
            MobClick.beginLogPageView(pageName)
            
            Log.os.info("【UM】 【Enter Page】\(pageName)")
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
            MobClick.endLogPageView(pageName)
            
            Log.os.info("【UM】 【Exit Page】\(pageName)", attributes: attributes)
        }
    }
    
    public func configGlobalAttributes(_ attributes: TrackingAttributes) {
        MobClick.registerPreProperties(attributes)
        
        queue.async {
            self.globalAttributes.append(attributes)
        }
    }
    
    public func clearGlobalAttributes(_ keys: [AnyHashable]) {
        keys.compactMap({ $0 as? String }).forEach { key in
            MobClick.unregisterPreProperty(key)
        }
        
        queue.async {
            keys.forEach { key in
                self.globalAttributes[key] = nil
            }
        }
    }
    
    public func profileSignIn(
        _ altCustomerId: String,
        attributes: TrackingAttributes,
        file: String = #fileID,
        function: String = #function,
        line: UInt = #line
    ) {
        MobClick.profileSignIn(withPUID: altCustomerId)
        for (key, value) in attributes {
            MobClick.userProfile(key, to: "\(value)")
        }
        
        Log.os.info("【UM】【Sign In】\(altCustomerId)", attributes: attributes)
    }
    
    public func profileSignOff(file: String = #fileID, function: String = #function, line: UInt = #line) {
        MobClick.profileSignOff()
        
        Log.os.info("【UM】【Sign Out")
    }
    
    public func setLatitude(_ latitude: Double, longitude: Double) {
        MobClick.setLatitude(latitude, longitude: longitude)
    }
    
    public func extracGlobalAttributes(from params: TrackingAttributes) {
        var attributes: TrackingAttributes =  [:]
        if let campaignCode = params[TrackingAttributesKey.campaignCode] {
            attributes[TrackingAttributesKey.campaignCode]  = campaignCode
        }
        if let campaignName = params[TrackingAttributesKey.campaignName] {
            attributes[TrackingAttributesKey.campaignName]  = campaignName
        }
        configGlobalAttributes(attributes)
    }
}

extension UMTrackingProvider: UMCommonDeepLinkDelegate {
    public func didResolveDeepLink(_ params: [AnyHashable : Any]) {
        self.queue.async {
            self.delegates.forEach { delegate in
                delegate.didResolveDeepLink?(params)
            }
        }
    }
}

extension UMCommonDeepLink {
    public func handleOpenURL(_ url: URL) async -> [AnyHashable : Any] {
        var delegate: DeepLinkDelegate? = nil
        defer {
            if let delegate = delegate {
                UMTrackingProvider.shared.queue.async {
                    UMTrackingProvider.shared.delegates.removeAll(where: {
                        ($0 as? DeepLinkDelegate) == delegate
                    })
                }
            }
        }

        struct DeepLinkParams: @unchecked Sendable {
            let value: [AnyHashable: Any]
        }
        
        let mutex: Mutex<CheckedContinuation<DeepLinkParams, Never>?> = Mutex(nil)
        return await withCheckedContinuation { continuation in
            mutex.withLock { c in
                c = continuation
            }
            
            delegate = DeepLinkDelegate { params in
                mutex.withLock { c in
                    c?.resume(returning: DeepLinkParams(value: params))
                    c = nil
                }
            }

            UMTrackingProvider.shared.queue.async {
                guard let delegate else {
                    mutex.withLock { c in
                        c?.resume(returning: DeepLinkParams(value: [:]))
                        c = nil
                    }
                    return
                }
                
                UMTrackingProvider.shared.delegates.append(delegate)

                if self.handleOpen(url) == false {
                    mutex.withLock { c in
                        c?.resume(returning: DeepLinkParams(value: [:]))
                        c = nil
                    }
                }
            }            
        }
        .value
    }
    
    final class DeepLinkDelegate: NSObject, UMCommonDeepLinkDelegate, Sendable {
        let onResolve: @Sendable ([AnyHashable : Any]) -> Void

        init(onResolve: @Sendable @escaping ([AnyHashable : Any]) -> Void) {
            self.onResolve = onResolve
        }

        func didResolveDeepLink(_ params: [AnyHashable : Any]) {
            onResolve(params)
        }

        static func == (lhs: DeepLinkDelegate, rhs: DeepLinkDelegate) -> Bool {
            return lhs === rhs
        }
    }
}

#endif
