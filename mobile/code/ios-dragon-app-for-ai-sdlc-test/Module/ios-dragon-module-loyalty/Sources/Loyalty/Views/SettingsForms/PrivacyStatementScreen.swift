//
//  PrivacyStatementScreen.swift
//  Loyalty
//
//  Created by iwang632 on 2025/10/24.
//

import SwiftUI
import CommonUI

struct PrivacyStatementScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig

    var privacyContents: AttributedString? {
        var attributedString: AttributedString = .init(stringLiteral: "")
        if let privacyDict: [String: Any] = Bundle.loadJSONFromBundle(filename: "cn_privacy_statement_config"),
           let sections: [[String: String]] = privacyDict["sections"] as? [[String: String]] {
            sections.forEach { item in
                guard let content: String = item["content"] else { return }
                if let linkText: String = item["linkText"] {
                    let attributedItem = generateAttributedString(content: content,
                                                                  linkText: linkText,
                                                                  url: URL(string: item["linkUrl"] ?? ""))
                    attributedString.append(attributedItem)
                } else {
                    attributedString.append(AttributedString(content))
                }
            }
        }
        return attributedString
    }
    
    private func generateAttributedString(content: String, linkText: String, url: URL?) -> AttributedString {
        guard let url else { return AttributedString("") }
        let string = String(format: content, linkText)
        var attributedString: AttributedString = .init(string)
        let link: AttributedString = AttributedString.hyperlink(
            with: linkText,
            url: url,
            isUnderlined: true
        )
        
        guard attributedString.replace(with: linkText, attrString: link, options: .caseInsensitive) else {
            return attributedString
        }
        return attributedString
    }
    
    private func shouldUseFragmentWebview(for url: URL) -> Bool {
        if let privacyUrl = appConfig.link(for: .aboutPrivacyUrl), url.absoluteString.hasPrefix(privacyUrl) {
            return true
        }
        return false
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(privacyContents ?? "")
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .environment(\.openURL, OpenURLAction { url in
                    // mail out of app
                    if url.absoluteString.hasPrefix("mailto") {
                        return .systemAction(url)
                    }
                    // url link in the app
                    if let url: URL = .init(string: url.absoluteString) {
                        loyaltyEnvironment.navigateToWrapperWebView(url: url, useFragmentWebView:  shouldUseFragmentWebview(for: url))
                        return .handled
                    }
                    // others
                    return .systemAction(url)
                  })
        }
        .padding(.vertical, .space.large)
        .appMargin()
        .scaffold(largeTitle: PrivacyAccountManagementScreen.Localizable.privacyStatement.localizedString)
        .background(.theme.background.content)
        .hideBonvoyTabBar()
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                PrimaryButton(TermsAndConditionsScreen.Localizable.cta) {
                    dismiss()
                }
                .padding(.vertical, .space.large)
                .appMargin()
                .accessibilityIdentifier("dismissBtnIdentifier")
            }
            .background(.theme.background.content)
        }
    }
}

extension Bundle {
    static func loadJSONFromBundle(filename: String) -> [String: Any]? {
        guard let url = Bundle.module.url(forResource: filename, withExtension: "json") else { return nil }
        do {
            let data: Data = try Data(contentsOf: url)
            let jsonObject: [String: Any]? = try JSONSerialization.jsonObject(with: data, options: []) as? [String : Any]
            guard let dictionary: [String: Any] = jsonObject else  { return nil }
            return dictionary
        } catch {
            return nil
        }
    }
}

extension AttributedString {
    static func hyperlink(with string: String, url: URL, isUnderlined:Bool) -> AttributedString {
        var attrs: AttributeContainer = .init()
        attrs.link = url
        attrs.underlineStyle = isUnderlined ? .single : .none
        attrs.foregroundColor = .orange
        return AttributedString(string, attributes: attrs)
    }
    
    mutating func replace(with string: String, attrString: AttributedString, options: NSString.CompareOptions) -> Bool {
        let range: Range? = range(of: string, options: options)
        if let range: Range {
            replaceSubrange(range, with: attrString)
            return true
        }
        return false
    }
}
