//
//  CancelOrDeleteAccountScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import SwiftUI
import CommonUI
import WebKit


struct CancelOrDeleteAccountScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.appConfig) var appConfig
    @Environment(\.openURL) private var openURL
    
    var body: some View {
        TrackableScrollView(title: Localizable.cancelOrDeleteTitle) {
            ScrollView {
                VStack(alignment: .leading) {
                    VStack(alignment: .leading, space: .spaceLarge) {
                        actionLink(Localizable.cancelAccountHeader, description: Localizable.cancelAccountDescription, link: .externalWebView(url: appConfig.link(for: .cancelAccountUrl) ?? ""))
                            .accessibilityIdentifier("cancelAccount")
                        HorizontalDivider()

                        deleteLink
                            .accessibilityIdentifier("deleteAccount")
                    }
                    .padding(.vertical, SpaceToken.appMargin.size)
                    
                    .background(colorTheme.backgroundColor.contentBackground.colorValue)
                    
                    VStack {
                        visitHelpCenter()
                    }
                    .padding(.bottom, with: .spaceJumbo)
                    .ignoresSafeArea(edges: .bottom)
                }
                .background(colorTheme.backgroundColor.baseBackground.colorValue)
            }
            .appMargin()
        }
    }
    
    func actionLink(_ header: LocalizedStringResource, description: LocalizedStringResource, link: WebNav) -> some View {
        NavigationLink(value: link) {
            HStack(alignment: .top, space: .spaceSmall) {
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(header)
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("linkHeader")
                    Text(description)
                        .lineSpacing(1.0)
                        .textStyle(.bodySmall)
                        .multilineTextAlignment(.leading)
                        .accessibilityIdentifier("linkDescription")
                        
                }
                Image.systemIcon(type: .arrow_right)
            }
        }
        .buttonStyle(.navStyle)
    }
    
    var deleteLink: some View {
        NavigationLink {
//            if let path = appConfig.link(for: .deleteAccountUrl),
//                let url = URL(string: path) {
//                WebView(url: url, title: "提交删除账户申请")
//            }
            if let url = URL(string: "https://privacyportal.onetrust.com/webform/0894cd2c-85ba-4d0b-8ec1-e18f3735e0e0/b03c7f1f-4aca-4502-b5eb-d8d883be4c8c") {
                WebView(url: url, title: "提交删除账户申请")
            }
        } label: {
            HStack(alignment: .top, space: .spaceSmall) {
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(Localizable.deleteAccountHeader)
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("linkHeader")
                    Text(Localizable.deleteAccountDescription)
                        .lineSpacing(1.0)
                        .textStyle(.bodySmall)
                        .multilineTextAlignment(.leading)
                        .accessibilityIdentifier("linkDescription")
                    
                }
                Image.systemIcon(type: .arrow_right)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.navStyle)
    }
    
    func visitHelpCenter() -> some View {
        VStack(alignment: .leading, spacing: 0) {
            
            Text(PersonalInfoScreen.Localizable.personalInfoAdditionalSupportTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .kerning(0.9)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("additionalSupportTitle")
            Button(action: {
                contactCustomerSupport()
            }, label: {
                LinkListItem(type: .large, headline: PersonalInfoScreen.Localizable.personalInfoCustomerSupport, showNavLink: false, trailingIcon: Icon.system(type: .phone), noDivider: true)
            })
            .accessibilityIdentifier("customerSupport")
            
            HorizontalDivider()
        }
        .padding(.top, with: .appMargin)

    }
    
    func contactCustomerSupport() {
        guard let rawPhone = appConfig.phoneNumber(for: .rewardsLoginHelpCN, locale: "zh") else {
            return
        }
        openURL.call(rawPhone)
    }
    
    struct Localizable {
        static var cancelOrDeleteTitle: LocalizedStringResource {
            .init("cancel_or_delete_screen_title",
                  defaultValue: "Cancel or Delete Account",
                  table: "Settings",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Title")
        }
        
        static var cancelAccountHeader: LocalizedStringResource {
            .init("cancel_account_header",
                  defaultValue: "Cancel Account",
                  table: "Settings",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Header for canceling account")
        }
        
        static var cancelAccountDescription: LocalizedStringResource {
            .init("cancel_account_description",
                  defaultValue: "Submit a request to deactivate your Marriott Bonvoy account.  All unredeemed points, awards and achieved member status will be forfeited but retained in our system.",
                  table: "Settings",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Description for canceling account")
        }
        
        static var deleteAccountHeader: LocalizedStringResource {
            .init("delete_account_header",
                  defaultValue: "Delete Account",
                  table: "Settings",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Header for deleting account")
        }
        
        static var deleteAccountDescription: LocalizedStringResource {
            .init("delete_account_description",
                  defaultValue: "Submit a request to delete your Marriott Bonvoy account information, including your personal data. All unredeemed points, awards and achieved member status will be forfeited and will not be reinstated or transferred. This data cannot be recovered.",
                  table: "Settings",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Description for deleting account")
        }
    }
}


#Preview(traits: .english, .loyalty) {
    NavigationStack {
        CancelOrDeleteAccountScreen()
            .navigationDestination(for: WebNav.self) { $0.view }
    }
}

extension CancelOrDeleteAccountScreen {
    struct UIKitWebView: UIViewRepresentable {
        let url: URL

        func makeCoordinator() -> Coordinator {
            Coordinator()
        }

        func makeUIView(context: Context) -> WKWebView {
            let webView = WKWebView()
            webView.uiDelegate = context.coordinator
            webView.load(URLRequest(url: url))
            return webView
        }

        func updateUIView(_ uiView: WKWebView, context: Context) { }

        class Coordinator: NSObject, WKUIDelegate {
            func webView(
                _ webView: WKWebView,
                createWebViewWith configuration: WKWebViewConfiguration,
                for navigationAction: WKNavigationAction,
                windowFeatures: WKWindowFeatures
            ) -> WKWebView? {
                if let url = navigationAction.safeRequest?.url {
                    webView.load(URLRequest(url: url))
                }
                return nil
            }
        }
    }

    struct WebView: View {
        let url: URL
        let title: String
        
        @Environment(\.dismiss) var dismiss
        
        var body: some View {
            UIKitWebView(url: url)
                .toolbarVisibility(.hidden, for: .navigationBar)
                .safeAreaInset(edge: .top, spacing: 0) {
                    AppBar(title: title, leading: .back(action: dismiss.callAsFunction), isShowDivider: true)
                }
        }
    }
}
