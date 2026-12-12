//
//  BiometricStateManager.swift
//  Loyalty
//
//  Created by iwang632 on 2026/4/15.
//

import Common
import Foundation
import LocalAuthentication

@MainActor
public class BiometricStateManager : Sendable {
    static let hasSetBiometricInformationKey: String = "com.marriott.seenTouchIDInfo"
    static let biometricTypeKey: String = "com.marriott.biometryTypeKey"
    static let biometricToggledOnKey: String = "com.marriott.isBiometricOn"
    public static let sharedStateMgr: BiometricStateManager = .init()
    
    private let biometricAuthMgr: BiometricAuthManager
    
    private init() {
        biometricAuthMgr = .init()
        if !initializedToggle {
            setBiometricToggledOn(true)
        }
    }
    
    public var biometricAbilityEnabled: Bool {
        biometricAuthMgr.canAuthenticateBiometrics
    }
    
    var hasSetBiometricInformation: Bool {
        UserDefaults.standard.bool(forKey: Self.hasSetBiometricInformationKey)
    }
    
    var initializedToggle: Bool {
        UserDefaults.standard.object(forKey: Self.biometricToggledOnKey) != nil
    }
    
    var biometricType: BiometricType {
        let key: String = UserDefaults.standard.string(forKey: Self.biometricTypeKey) ?? "none"
        return .init(rawValue: key) ?? .none
    }
    
    public var biometricToggledOn: Bool {
        UserDefaults.standard.bool(forKey: Self.biometricToggledOnKey)
    }
    
    var isBiometricAuthenticationEnabled: Bool {
        biometricToggledOn && biometricAuthMgr.canAuthenticateBiometrics
    }
    
    func setBiometricInformation(_ hasSet: Bool) {
        UserDefaults.standard.set(hasSet, forKey: Self.hasSetBiometricInformationKey)
    }
    
    func setBiometricType(_ type: BiometricType) {
        UserDefaults.standard.set(type.rawValue, forKey: Self.biometricTypeKey)
    }
    
    public func setBiometricToggledOn(_ toggleOn: Bool) {
        UserDefaults.standard.set(toggleOn, forKey: Self.biometricToggledOnKey)
    }
    
    private func validationReason(for type: BiometricType) -> String {
        switch type {
        case .faceID:
            return LocalizedStringResource.Biometric.biometricsFaceIDValidationReason.toString()
        case .touchID:
            return LocalizedStringResource.Biometric.biometricsTouchIDValidationReason.toString()
        default:
            return ""
        }
    }
    
    func detectBiometricType() -> BiometricType {
        let biometricType: BiometricType = biometricAuthMgr.detectBiometricType()
        if biometricType == .none {
            setBiometricToggledOn(false)
        } else {
            setBiometricType(biometricType)
            setBiometricInformation(true)
        }
        return biometricType
    }
    
    public func biometricNudgeMessages() -> (title: LocalizedStringResource, body: LocalizedStringResource)? {
        let type = biometricAuthMgr.detectBiometricType()
        switch type {
        case .faceID:
            return (title : .Biometric.biometricFaceIDMessageTitle, body: .Biometric.biometricFaceIDMessageBody)
        case .touchID:
            return (title: .Biometric.biometricTouchIDMessageTitle, body: .Biometric.biometricTouchIDMessageBody)
        default:
            return nil
        }
    }
    
    public func authenticate(with completion: @escaping (Bool, (any Error)?)->Void) {
        guard biometricAuthMgr.canAuthenticatePasscode else {
            setBiometricToggledOn(false)
            completion(false, NSError(domain: LAErrorDomain, code: LAError.biometryNotAvailable.rawValue))
            return
        }
        let detectedType = detectBiometricType()
        // If detection disabled biometrics (type == .none), abort early
        guard detectedType != .none else {
            completion(false, NSError(domain: LAErrorDomain, code: LAError.biometryNotAvailable.rawValue))
            return
        }
        
        let reason = validationReason(for: detectedType)
        biometricAuthMgr.authenticate(reason: reason, with: completion)
    }
}
