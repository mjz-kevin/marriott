//
//  SignInDestinations.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 1/23/25.
//

import SwiftUI
import CommonUI
import WebKit
import SafariServices

enum SignInNavOptions: Hashable {
    case sign
    case helpSigningIn
    case joinMarriottBonvoy
    case resetPassword
    case activateAccount
    case activateAccountEmailOrCode(ActivateAccountModel)
    case lookUpMemberNumber
    case completeChangePassword(resetPassword: ResetPasswordModel)
    case changePassword(token: String)
    case otpRequired(alternateCustomerId: String, securedCode: String, emailAddress: String, phoneNumbers: [String], mfaOptions: [String], sessionId: String)
    case verifyMFA(sessionId: String, securedCode: String?, type: MFAConfirmType)
    case webView(url: String)
}

extension SignInNavOptions: NavigationDestination {
    var view: some View {
        switch self {
        case .sign:
            SignInScreen()
        case .helpSigningIn:
            NeedHelpSigningInScreen()
        case .joinMarriottBonvoy:
            EnrollmentScreen()
        case .resetPassword:
            ResetPasswordScreen()
        case .activateAccount:
            ActivateMyAccountScreen()
        case .activateAccountEmailOrCode(let model):
            ActiveMyAccountPasswordScreen(model: model)
        case .lookUpMemberNumber:
            LookUpMemberNumberScreen()
        case .changePassword(let token):
            ChangePasswordScreen(token: token)
        case .completeChangePassword(let model):
            CompleteChangePasswordScreen(model: model)
        case .otpRequired(let alternateCustomerId, let securedCode, let emailAddress, let phoneNumbers, let mfaOptions, let sessionId):
            OTPRequiredScreen(alternateCustomerId: alternateCustomerId, securedCode: securedCode, emailAddress: emailAddress, phoneNumbers: phoneNumbers, mfaOptions: mfaOptions, sessionId: sessionId)
        case .verifyMFA(let sessionId, let securedCode, let type):
            ConfirmYourIdentityScreen(sessionId: sessionId, securedCode: securedCode, confirmBy: type)
        case .webView(let urlString):
            if let url = URL(string: urlString) {
                WebViewScreen(url: url)
            } else {
                Text("Invalid URL: \(urlString)")
            }
        }
    }
}

struct WebView: UIViewRepresentable {
    let url: URL
    
    func makeUIView(context: Context) -> WKWebView  {
        let wkwebView = WKWebView()
        let request = URLRequest(url: url)
        wkwebView.load(request)
        return wkwebView
    }
    
    func updateUIView(_ uiView: WKWebView, context: Context) {
    }
}

struct WebViewScreen: View {
    let url: URL
    
    var body: some View {
        WebView(url: url)
    }
}
