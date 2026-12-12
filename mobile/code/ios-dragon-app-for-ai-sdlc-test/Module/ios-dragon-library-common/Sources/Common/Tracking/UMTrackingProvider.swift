//
//  UMTrackingProvider.swift
//  Common
//
//  Created by Tao on 2026/6/25.
//  

import Foundation
import UMCommon
import Synchronization
import AppTrackingTransparency
import UIKit
import Common

public final class UMTrackingProvider: NSObject, @unchecked Sendable {
    
    public static let shared: UMTrackingProvider = UMTrackingProvider()
    
    var delegates: [UMCommonDeepLinkDelegate] = []
    var globalAttributes: TrackingAttributes = [:]
    let queue = DispatchQueue(
        label: "com.marriott.china.ios.UMTrackingProvider",
        qos: .background,
        target: DispatchQueue.global()
    )
    let observation = Observations()
    
    var hasHandledURL: Bool = false
    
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
        
        await checkInitialization()
        
        observation.isInitialized = true
        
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
    
    public func willConnectScene(_ options: UIScene.ConnectionOptions) {
        let perform: @Sendable () -> Void = {
            UMConfigure.handleSceneWillConnect(withOptions: options)
            
            if let url = options.urlContexts.first?.url ?? options.userActivities.first?.webpageURL {
                self.handleURL(url)
            }
        }
        
        if observation.isInitialized {
            perform()
        } else {
            withObservationTracking({ observation.isInitialized }) {
                DispatchQueue.main.async(execute: perform)
            }
        }
    }
    
    public func handleURL(_ url: URL) {
        queue.async { self.hasHandledURL = true }
        
        let perform: @Sendable () -> Void = {
            Task {
                if url.isUmengLink {
                    let attributes = await UMCommonDeepLink.sharedInstance().handleOpenURL(url)
                    UMTrackingProvider.shared.extracGlobalAttributes(from: Self.installTrackingParams(from: attributes))
                } else {
                    UMTrackingProvider.shared.extracGlobalAttributes(
                        from: url.queryParameters
                    )
                }
            }
        }
        
        if observation.isInitialized {
            perform()
        } else {
            withObservationTracking({ observation.isInitialized }) {
                DispatchQueue.main.async(execute: perform)
            }
        }
    }
}

extension URL {
    public var isUmengLink: Bool {
        return self.queryParameters.keys.lazy.contains(where: { $0.lowercased() == "_umlnk_refid" })
    }
}

extension UMTrackingProvider {
    static let hasRetrievedInstallLinkKey = "UMTrackingProvider.hasRetrievedUMInstallLink"

    enum InstallParamsError: Error {
        case empty
    }
    
    func checkInitialization() async {
        for attempt in 1...5 {
            let id: String? = UMConfigure.umidString()
            if id == nil {
                try? await Task.sleep(for: .seconds(1))
            }
        }
    }

    public func retriveInstallLink() async -> URL? {
        guard UserDefaults.standard.bool(forKey: Self.hasRetrievedInstallLinkKey) == false else {
            return nil
        }
        UserDefaults.standard.set(true, forKey: Self.hasRetrievedInstallLinkKey)
        
        let handled = await withCheckedContinuation { continuation in
            self.queue.async {
                continuation.resume(returning: self.hasHandledURL)
            }
        }
        guard handled == false else { return nil }
        
        do {
            let params = try await fetchInstallParams()
            log(params)
            return Self.makeInstallDeeplink(from: params)
        } catch {
            log(error)
        }
        return nil
    }
    
    func log(_ params: [AnyHashable: Any]) {
        func encode(_ params: [AnyHashable: Any]) -> String {
            return "{" + params.map { (key, value) in
                if let pms = value as? [AnyHashable: Any] {
                    return "\(key)=\(encode(pms))"
                } else {
                    return "\(key)=\(value)"
                }
            }.joined(separator: ",") + "}"
        }
        
        Log.info("Marketing Params", attributes: [
            "source": "umeng_ulink",
            "param": encode(params)
        ])
    }
    
    func log(_ error: Error) {
        Log.error("Marketing Params", attributes: [
            "error": error.localizedDescription,
            "source": "umeng_ulink"
        ])
    }

    func fetchInstallParams() async throws -> [AnyHashable: Any] {
        struct Params: @unchecked Sendable {
            let value: [AnyHashable: Any]
        }
        
        let mutex: Mutex<CheckedContinuation<Params, any Error>?> = Mutex(nil)
        let params = try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Params, any Error>) in
            mutex.withLock { c in
                c = continuation
            }

            UMCommonDeepLink.sharedInstance().getInstallParams { params, error in
                mutex.withLock { c in
                    defer { c = nil }
                    if let error {
                        c?.resume(throwing: error)
                    } else if let params, params.isEmpty == false {
                        c?.resume(returning: Params(value: params))
                        let source = Self.installTrackingParams(from: params)
                    } else {
                        c?.resume(throwing: InstallParamsError.empty)
                    }
                }
            }
        }
        return params.value
    }

    static func installTrackingParams(from params: [AnyHashable: Any]) -> [AnyHashable: Any] {
        (params["install_params"] as? [AnyHashable: Any]) ?? [:]
    }

    static func makeInstallDeeplink(from params: [AnyHashable: Any]) -> URL? {
        let source = installTrackingParams(from: params)
        let queryItems = source
            .compactMap { key, value -> URLQueryItem? in
                guard let name = key as? String,
                      let stringValue = stringValue(from: value),
                      stringValue.isEmpty == false
                else { return nil }
                return URLQueryItem(name: name, value: stringValue)
            }
            .sorted { $0.name < $1.name }
        guard queryItems.isEmpty == false else { return nil }

        var components = URLComponents()
        components.scheme = "marriottcn"
        components.host = "mobile"
        components.queryItems = queryItems
        return components.url
    }

    private static func stringValue(from value: Any) -> String? {
        switch value {
        case let string as String:
            return string
        case let number as NSNumber:
            return number.stringValue
        case is NSNull, is [Any], is [AnyHashable: Any]:
            return nil
        default:
            return "\(value)"
        }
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

extension UMTrackingProvider {
    @Observable
    final class Observations {
        var isInitialized: Bool = false
    }
}

extension UMCommonDeepLink {
    func handleOpenURL(_ url: URL) async -> [AnyHashable : Any] {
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
