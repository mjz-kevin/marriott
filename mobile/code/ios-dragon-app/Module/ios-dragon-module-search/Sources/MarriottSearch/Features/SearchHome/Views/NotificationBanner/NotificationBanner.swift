//
//  NotificationBanner.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/4/17.
//

import SwiftUI
import CommonUI
import MBoxes

extension SearchHome {
    
    struct NotificationBanner: View {
        
        @Binding var model: NotificationBannerModel?
        @State private var webURL: URL?
        
        @Environment(\.openURL) var openURL
        @Environment(\.colorTheme) var colorTheme
        
        @Environment(\.authEnvironment) var authEnvironment
        
        var body: some View {
            VStack(alignment: .leading, space: .spaceMedium) {
                HStack {
                    if let title = model?.title {
                        Text(title)
                            .lineLimit(1)
                            .textStyle(.subtitleSmall)
                            .foregroundStyle(.theme.text.default)
                    }
                    Spacer()
                    Button {
                        handleDismiss()
                    } label: {
                        Image.icon(.system(type: .clear), size: .small)
                    }
                    .buttonStyle(.plain)
                }
                if let content = model?.content {
                    DeferredHTMLText(html: content,
                                     textStyle: .bodyExtraSmall,
                                     color: colorTheme.textColor.alternateText.colorValue,
                                     lineSpacing: 6)
                        .environment(\.openURL, OpenURLAction { url in
                            handle(url: url)
                            return .handled
                        })
                        .sheet(item: $webURL) { url in
                            WrappedWebView(url: url, needDismiss: false)
                        }
                }
                if let ctaCopy = model?.ctaCopy {
                    Button {
                        handle(url: model?.ctaDestination)
                    } label: {
                        HStack {
                            Text(ctaCopy)
                                .textStyle(.buttonSmall)
                                .foregroundStyle(.theme.text.default)
                            Image.icon(.system(type: .arrow_forward), size: .small)
                        }
                    }.buttonStyle(.plain)
                }
            }
            .padding(.all, with: .spaceLarge)
            .overlay(alignment: .top) {
                if model?.emergencyLevel == .urgent {
                    Color.supplemental.alert30.frame(height: 5)
                }
            }
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            .shadow(type: .shadow02)
        }
    }
}

extension SearchHome.NotificationBanner {
    
    static var contentForLastDismissed: String {
        "SearchHome.NotificationBanner.contentForLastDismissed"
    }
}

private extension SearchHome.NotificationBanner {
    
    func handle(url: URL?) {
        guard let url else { return }
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
    
    func handleDismiss() {
        UserDefaults.forUser(altCustomerId: authEnvironment.altCustomerId).setValue(model?.md5, forKey: Self.contentForLastDismissed)
        withAnimation {
            model = nil
        }
    }
}

extension SearchHome.NotificationBanner.NotificationBannerModel {
    
    var md5: String {
        "\(title ?? "")\(emergencyLevel?.rawValue ?? "")\(content ?? "")\(ctaCopy ?? "")\(ctaDestination?.absoluteString ?? "")"
            .md5
    }
}
