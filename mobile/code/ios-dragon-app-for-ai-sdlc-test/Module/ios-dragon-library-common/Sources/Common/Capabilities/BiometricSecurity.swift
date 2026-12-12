//
//  BiometricSecurity.swift
//  Common
//
//  Created by Bain Kennedy on 5/15/25.
//

import LocalAuthentication

public enum BiometricType: String, Hashable {
    case none = "none"
    case touchID = "Touch ID"
    case faceID = "Face ID"
}

/// Protocol to allow mocking in client code and tests.
public protocol BiometricAuthenticating {
    /// Mirrors LAContext.canEvaluatePolicy(_:error:)
    func canEvaluatePolicy(_ policy: LAPolicy, error: NSErrorPointer) -> Bool
    /// evaluate policy and reply
    func evaluatePolicy(_ policy: LAPolicy, reason: String, completion: @escaping (Bool, (any Error)?) -> Void)
    /// Mirrors LAContext.biometryType
    var biometryType: LABiometryType { get }
}

/// Real-world adapter over LAContext.
public final class LAContextAdapter: BiometricAuthenticating {
    public init() {}

    public func canEvaluatePolicy(_ policy: LAPolicy, error: NSErrorPointer) -> Bool {
        LAContext().canEvaluatePolicy(policy, error: error)
    }
    
    public func evaluatePolicy(_ policy: LAPolicy, reason: String, completion: @escaping (Bool, (any Error)?) -> Void) {
        LAContext().evaluatePolicy(policy, localizedReason: reason, reply: completion)
    }

    public var biometryType: LABiometryType {
        LAContext().biometryType
    }
}

/// Manager that clients call to detect available biometric.
public struct BiometricAuthManager {
    private let context: BiometricAuthenticating

    /// - Parameter context: by default uses `LAContextAdapter` under the hood.
    public init(context: BiometricAuthenticating = LAContextAdapter()) {
        self.context = context
    }
    
    // Cache results in a single helper called once per logical operation:
    private func evaluatePolicies() -> (canPasscode: Bool, canBiometrics: Bool, passcodeError: NSError?, biometricsError: NSError?) {
        var passcodeErr: NSError?
        var biometricsErr: NSError?
        let canPasscode = context.canEvaluatePolicy(.deviceOwnerAuthentication, error: &passcodeErr)
        let canBiometrics = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &biometricsErr)
        return (canPasscode, canBiometrics, passcodeErr, biometricsErr)
    }
    
    public var canAuthenticateBiometrics: Bool {
        evaluatePolicies().canBiometrics
    }
    
    public var canAuthenticatePasscode: Bool {
        evaluatePolicies().canPasscode
    }

    public func detectBiometricType() -> BiometricType {
        let policies = evaluatePolicies()
        guard policies.canPasscode && policies.canBiometrics else { return .none }

        switch context.biometryType {
        case .faceID:  return .faceID
        case .touchID: return .touchID
        default:       return .none
        }
    }

    private func authenticate(with reason: String, completion: @escaping (Bool, (any Error)?)->Void) {
        let policys = evaluatePolicies()
        var (canAuthenticatePasscode, error) = (policys.canPasscode, policys.passcodeError)
        if !canAuthenticatePasscode {
            completion(false, error);
            return
        }
        var (canAuthenticateBiometrics, biometricsError) = (policys.canBiometrics, policys.biometricsError)
        if canAuthenticateBiometrics {
            context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, reason: reason, completion: completion)
        } else {
            completion(false, biometricsError);
        }
    }
    
    public func authenticate(reason: String, with completion: @escaping (Bool, (any Error)?)->Void) {       
        if !reason.isBlank() {
            authenticate(with: reason, completion: completion)
        } else {
            completion(false, NSError(domain: LAErrorDomain, code: LAError.biometryNotAvailable.rawValue))
        }
    }
}
