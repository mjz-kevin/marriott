//
//  DidiSeamlessWebView.swift
//  Loyalty
//
//  Created by iwang632 on 2026/5/27.
//

import SwiftUI
import Common
import CommonUI
import CommonData

/// Loads the Didi H5 partner page after seamless-auth returns a `redirectUrl`.
struct DidiSeamlessWebView: View {
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.dismiss) private var dismiss
    @Environment(\.snackbar) private var snackbar

    /// Value sent as `webPageRedirectionUrl` in the authorize request (e.g. `https://travelpartner-dev.marriott.com.cn/didi`).
    let destinationURL: URL

    @State private var webPage = MRTWebView.WebPage(tracker: nil)
    @State private var isAuthorizing = true
    @State private var authorizationFailed = false
    @State private var networkGate = NetworkAvailabilityGate()

    var body: some View {
        Group {
            if authorizationFailed {
                ContentUnavailableView {
                    Label {
                        Text(.Loyalty.loyaltyDidiAuthFailedTitle)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                    } icon: {
                        Image(systemName: "exclamationmark.triangle")
                            .foregroundStyle(.theme.icon.default)
                    }
                } description: {
                    EmptyView()
                }
            } else if isAuthorizing {
                ProgressView()
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                MRTWebView(webpage: webPage)
                    .disableDidiSeamlessAuthOnWebView(true)
                    .webViewToolbarVisibility(.hidden, for: .topBarTrailing, .bottomBar)
            }
        }
        .background(.theme.background.content)
        .hideBonvoyTabBar()
        .navigationBarBackButtonHidden(true)
        .safeAreaInset(edge: .top, spacing: 0) {
            if authorizationFailed || isAuthorizing {
                AppBar(title: "", leading: .dismiss(action: dismiss.callAsFunction), isShowDivider: false)
            }
        }
        .oneTimeTask {
            await authorizeAndLoad()
        }
        .onChange(of: networkGate.validationState) { _, state in
            guard state == .unavailable else { return }
            handleAuthorizationFailure()
        }
        .onAppear {
            registerJSHanlder()
        }
        .onDisappear {
            snackbar.dismissAll()
        }
    }
    
    private func registerJSHanlder() {
        webPage.jsBridgeHandler?.registerHandler("openDeepLink") { params, _ in
            if let linkPath: String = params["path"] as? String,
               let url = URL(string: linkPath), UIApplication.shared.canOpenURL(url) {
                dismiss()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.7) {
                    UIApplication.shared.open(url)
                }
            }
        }
    }
    
    private func showErrorMessage() {
        snackbar.show(message: LocalizedStringResource.Loyalty.loyaltyDidiAuthFailedTitle.toString(), duration: .interactive, actions: [.button(title: LocalizedStringResource.cancel.toString(), action: {
            dismiss()
        })])
    }

    private func handleAuthorizationFailure() {
        authorizationFailed = true
        showErrorMessage()
    }

    @MainActor
    private func authorizeAndLoad() async {
        networkGate.requestValidation()
        guard await networkGate.validate() else { return }

        // access token may be expired, so refresh the access token beforehand to confirm the access token is not expired
        await loyaltyEnvironment.delegate?.refreshGuestCredential()
        guard let accessToken = try? await authEnvironment.getAccessToken(),
        let basicCredentialAuth: String = loyaltyEnvironment.delegate?.appBasicCredentail().basicAuthHeader else {
            handleAuthorizationFailure()
            return
        }

        let authenticator = DidiAuthenticator(
            accessToken: accessToken,
            basicAuth: basicCredentialAuth,
            webPageRedirectionUrl: destinationURL.absoluteString
        )
        let redirectURL = await authenticator.authenticate()
        await loadWebContent(at: redirectURL)
    }

    @MainActor
    private func loadWebContent(at url: URL?) async {
        guard let url: URL else { return }
        do {
            for try await event in webPage.load(url) {
                if case .startedProvisionalNavigation = event {
                    isAuthorizing = false
                }
            }
            if isAuthorizing {
                isAuthorizing = false
            }
        } catch {
            handleAuthorizationFailure()
        }
    }
}
