//
//  QRVCorporateView.swift
//  MarriottBooking
//
//  Created by Tao on 2026/3/12.
//  

import SwiftUI
import CommonUI
import CommonData
import WebKit
import Common

struct QRVCorporateView: View {
    let action: () -> Void
    
    var body: some View {
        VStack(spacing: 0) {
            Image(icon: .loyalty(type: .verified_rates))
                .renderingMode(.template)
                .resizable()
                .foregroundStyle(.theme.icon.default)
                .frame(width: 40, height: 40)
            
            Spacer(minLength: .space.large)
            
            Text(.QRV.corporateTitle)
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(.theme.text.default)
            
            Spacer(minLength: .space.large)
            
            Text(.QRV.corporateContent)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
            
            Spacer(minLength: .space.xLarge)
            
            Divider()
            
            PrimaryButton(.QRV.corporateCtaTitle) {
                action()
            }
        }
        .multilineTextAlignment(.center)
    }
}

struct QRVCorporateAuthPreference: PreferenceKey {
    typealias Value = QRVCorporateWebScreen.Result?
    
    static func reduce(value: inout QRVCorporateWebScreen.Result?, nextValue: () -> QRVCorporateWebScreen.Result?) {
        let next = nextValue()
        if let next {
            value = next
        }
    }
}

struct QRVCorporateWebScreen: View {
    enum Result: Equatable {
        case succeed
        case error(String?)
    }
    
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.fetcher) var fetcher
    
    @State var webPage: MRTWebView.WebPage = MRTWebView.WebPage(tracker: nil)
    @State var result: Result?
    
    let propertyId: String
    let callback: (Result) -> Void
    
    var body: some View {
        NavigationStack {
            MRTWebView(webpage: webPage)
        }
        .oneTimeTask {
            let qrvCorporatePortalUrl: URL? = appConfig.link(for: .qrvCorporatePortalUrl).flatMap(URL.init(string:))
            do {
                let qrvAuthenticator = QRVAuthenticator(
                    authEnvironment: authEnvironment,
                    propertyCode: propertyId,
                    fetcher: fetcher
                )
                let parSession = try await qrvAuthenticator.getSession()
                let redirectContext = try await qrvAuthenticator.authenticate(with: parSession)
                guard let redirectURL = redirectContext.redirectURLRequest.url else {
                    callback(.error(nil))
                    return
                }
                webPage.load(redirectURL)
            } catch {
                callback(.error(nil))
            }
        }
        .onChange(of: result, initial: false) { oldValue, newValue in
            guard let newValue else { return }
            callback(newValue)
        }
        .onChange(of: webPage.url) { oldValue, newValue in
            guard let url = newValue else { return }
            checkVerification(url: url)
        }
    }
    
    func checkVerification(url: URL) {
        let qrvCorporatePortalUrl = appConfig.link(for: .qrvCorporatePortalUrl).flatMap(URL.init(string:))
        
        let fallbackDevUrl = QRVAuthenticator.Constants.destinationDevURL
        let fallbackProdUrl = QRVAuthenticator.Constants.destinationProdURL
        let corporateHost = qrvCorporatePortalUrl?.host
        let validDomains = [corporateHost].compactMap { $0 } + [fallbackDevUrl, fallbackProdUrl]
        
        guard let host = url.host,
              validDomains.contains { URL(string: $0)?.host()?.lowercased() == host.lowercased() },
              let components = URLComponents(url: url, resolvingAgainstBaseURL: false),
              let queryItems = components.queryItems,
              let registrationComplete = queryItems.first(where: { $0.name == "registrationComplete" })?.value,
              let registrationCompleteBool = Bool(registrationComplete)
        else {
            return
        }
        let errorCode = queryItems.first(where: { $0.name == "errorCode" })?.value
        if registrationCompleteBool {
            result = .succeed
        } else {
            result = .error(errorCode)
        }
    }
}
