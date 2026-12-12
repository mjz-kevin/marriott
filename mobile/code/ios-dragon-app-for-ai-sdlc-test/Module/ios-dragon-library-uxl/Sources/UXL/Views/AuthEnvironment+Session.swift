//
//  AuthEnvironment+Session.swift
//  UXL
//

import SwiftUI
import Common

extension AuthEnvironment {
    /// Cold start: load Keychain, refresh if a refresh token exists, then sync UI auth state.
    @MainActor
    public func refreshAppSession() async {
        try? await credentialManager.checkKeychain()
        await checkStoredCredentials()
        await refreshStoredSessionIfPossible()
        await syncGuestDataStateFromCredential()
    }
    
    /// Foreground / module path: refresh only when the access token is already expired.
    @MainActor
    public func refreshGuestCredential() async {
        guard let credential = try? await credentialManager.getCredentialCodable(),
              credential.isAccessTokenExpired else {
            return
        }
        await refreshStoredSession()
        await syncGuestDataStateFromCredential()
    }
    
    @MainActor
    public func checkStoredCredentials() async {
        if let codable = try? await credentialManager.getCredentialCodable() {
            guestDataState = .signedIn(guest: codable)
        } else {
            guestDataState = .signedOut
        }
    }
    
    public func getCredentialMemberName() async throws -> String? {
        try await credentialManager.getCredentialMemberName()
    }
    
    public func getCredentialSecuredCode() async throws -> String? {
        try await credentialManager.getCredentialSecuredCode()
    }
    
    public func getAccessToken() async throws -> String? {
        try await credentialManager.getAccessToken()
    }
    
    @MainActor
    public func updateSecuredCode(_ securedCode: String?) async {
        guard let securedCode, !securedCode.isBlank() else { return }
        try? await credentialManager.updateCredential(securedCode: securedCode)
    }
    
    @MainActor
    public func signOut() async throws {
        await credentialManager.clearCredential()
        withAnimation {
            triggerSignOut()
        }
    }
    
    public func triggerSignOut() {
        isProfileDataReceived = false
        guestDataState = .signedOut
        authContinuation = nil
    }
    
    /// Sign out when credentials are cleared. `AsyncStream` is Sendable across the actor boundary.
    func startObservingCredentialClears() {
        Task {
            let stream = await credentialManager.observeGuestData()
            for await guestData in stream {
                if guestData == nil, (try? await credentialManager.getCredentialCodable()) == nil {
                    triggerSignOut()
                }
            }
        }
    }
    
    @MainActor
    private func refreshStoredSessionIfPossible() async {
        guard let credential = try? await credentialManager.getCredentialCodable(),
              !credential.refreshToken.isEmpty else {
            return
        }
        await refreshStoredSession()
    }
    
    @MainActor
    private func refreshStoredSession() async {
        do {
            try await tokenRefresh?.handleRefresh()
        } catch {
            UXLUtility.log("App session refresh failed: \(error)", .error)
        }
    }
    
    @MainActor
    private func syncGuestDataStateFromCredential() async {
        if let credential = try? await credentialManager.getCredentialCodable() {
            guestDataState = .signedIn(guest: credential)
        } else {
            triggerSignOut()
        }
    }
}
