//
//  LocationService.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 8/5/25.
//

import Foundation
import CoreLocation
import UIKit

/// Service protocol for managing location permissions and coordinate retrieval
/// Unifies location management across the Shop module
public protocol LocationService: Sendable {
    /// Current authorization status for location services
    var authorizationStatus: CLAuthorizationStatus { get }
    
    var location: CLLocation? { get }
    
    /// Request location permission from the user
    /// - Throws: LocationError if permission is denied or restricted
    func requestLocationAccess() async throws -> CLAuthorizationStatus
    
    /// Update the current location (for background updates if needed)
    /// - Throws: LocationError if location update fails
    func updateCurrentLocation() async throws -> CLLocation
}

// MARK: - Default Implementation
public extension LocationService {
    var coordinate: CLLocationCoordinate2D? {
        location?.coordinate
    }
    
    /// Default implementation for isLocationAuthorized
    var isLocationAuthorized: Bool {
        authorizationStatus.isLocationAuthorized
    }

    func requestPermissionWithOpeningSettings() async throws -> CLAuthorizationStatus {
        switch authorizationStatus {
        case .notDetermined:
            return try await requestLocationAccess()
        case .authorizedAlways, .authorizedWhenInUse:
            return authorizationStatus
        default:
            if let url = URL(string: UIApplication.openSettingsURLString) {
                Task { @MainActor in
                    UIApplication.shared.open(url, options: [:])
                }
                
                var iterator = NotificationCenter.default
                    .publisher(for: UIApplication.didBecomeActiveNotification)
                    .values.makeAsyncIterator()
                _ = await iterator.next()
                return try await requestLocationAccess()
            } else {
                return authorizationStatus
            }
        }
    }
}

/// Errors that can occur during location operations
public enum LocationError: LocalizedError {
    case permissionDenied
    case permissionRestricted
    case locationUnavailable
    case timeout
    
    public var errorDescription: String? {
        switch self {
        case .permissionDenied:
            return String(localized: LocalizedStringResource(
                "location_permission_denied_title",
                defaultValue: "Location Access Denied",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error title when location permission is denied. Chinese: 位置访问被拒绝"
            ))
        case .permissionRestricted:
            return String(localized: LocalizedStringResource(
                "location_permission_restricted_title",
                defaultValue: "Location Access Restricted",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error title when location permission is restricted. Chinese: 位置访问受限制"
            ))
        case .locationUnavailable:
            return String(localized: LocalizedStringResource(
                "location_unavailable_title",
                defaultValue: "Location Unavailable",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error title when current location is unavailable. Chinese: 位置不可用"
            ))
        case .timeout:
            return String(localized: LocalizedStringResource(
                "location_timeout_title",
                defaultValue: "Location Request Timeout",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error title when location request times out. Chinese: 位置请求超时"
            ))
        }
    }
    
    public var failureReason: String? {
        switch self {
        case .permissionDenied:
            return String(localized: LocalizedStringResource(
                "location_permission_denied_reason",
                defaultValue: "User denied location permission",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Failure reason for denied location permission. Chinese: 用户拒绝了位置权限"
            ))
        case .permissionRestricted:
            return String(localized: LocalizedStringResource(
                "location_permission_restricted_reason",
                defaultValue: "Location permission restricted by device policy",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Failure reason for restricted location permission. Chinese: 位置权限被设备策略限制"
            ))
        case .locationUnavailable:
            return String(localized: LocalizedStringResource(
                "location_unavailable_reason",
                defaultValue: "Device unable to determine current location",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Failure reason when location is unavailable. Chinese: 设备无法确定当前位置"
            ))
        case .timeout:
            return String(localized: LocalizedStringResource(
                "location_timeout_reason",
                defaultValue: "Location request exceeded time limit",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Failure reason for location timeout. Chinese: 位置请求超过时间限制"
            ))
        }
    }
    
    public var recoverySuggestion: String? {
        switch self {
        case .permissionDenied:
            return String(localized: LocalizedStringResource(
                "location_permission_denied_recovery",
                defaultValue: "Go to Settings > Privacy & Security > Location Services to enable location access.",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Recovery suggestion for denied location permission. Chinese: 前往设置 > 隐私与安全性 > 定位服务启用位置访问"
            ))
        case .permissionRestricted:
            return String(localized: LocalizedStringResource(
                "location_permission_restricted_recovery",
                defaultValue: "Contact your device administrator about location restrictions.",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Recovery suggestion for restricted location permission. Chinese: 请联系您的设备管理员了解位置限制"
            ))
        case .locationUnavailable:
            return String(localized: LocalizedStringResource(
                "location_unavailable_recovery",
                defaultValue: "Try again when you have better GPS signal or WiFi connection.",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Recovery suggestion when location is unavailable. Chinese: 当您有更好的GPS信号或WiFi连接时请重试"
            ))
        case .timeout:
            return String(localized: LocalizedStringResource(
                "location_timeout_recovery",
                defaultValue: "Try again with a stronger GPS or network connection.",
                table: "Location",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Recovery suggestion for location timeout. Chinese: 在更强的GPS或网络连接下重试"
            ))
        }
    }
}
