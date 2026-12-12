//
//  DeferredHTMLText.swift
//  CommonUI
//
//  Created by bma845 on 2026/4/7.
//

import SwiftUI

enum HTMLAttributedTextBuilder {
    static func preparedHTMLDocument(from html: String) -> String {
        let sanitized = html.replacingOccurrences(of: "\0", with: "")
        if sanitized.range(of: "<html", options: .caseInsensitive) != nil {
            return sanitized
        }
        return """
        <!DOCTYPE html>
        <html><head><meta charset="utf-8"></head><body>\(sanitized)</body></html>
        """
    }

    static func attributedString(
        html: String,
        textStyle: TextStyleModifier.Style,
        color: Color
    ) -> AttributedString {
        let document = preparedHTMLDocument(from: html)
        let data = Data(document.utf8)
        guard let nsAttributedString = try? NSMutableAttributedString(
            data: data,
            options: [
                .documentType: NSAttributedString.DocumentType.html,
                .characterEncoding: String.Encoding.utf8.rawValue,
            ],
            documentAttributes: nil
        ) else {
            return AttributedString(html)
        }
        // Apply text style
        let range = NSRange(location: 0, length: nsAttributedString.length)
        let values = textStyle.values
        nsAttributedString.addAttribute(.font, value: values.font, range: range)
        nsAttributedString.addAttribute(.foregroundColor, value: UIColor(color), range: range)
        nsAttributedString.addAttribute(
            .paragraphStyle,
            value: values.makeParagraphStyle(),
            range: range
        )
        if values.kerning != 0 {
            nsAttributedString.addAttribute(.kern, value: values.kerning, range: range)
        }
        if textStyle.isUnderlined {
            nsAttributedString.addAttribute(.underlineStyle, value: NSUnderlineStyle.single.rawValue, range: range)
        }
        let bridged = AttributedString(nsAttributedString)
        // Rare: bridging can yield an empty `AttributedString` while the NSMutableAttributedString still has text.
        if bridged.characters.isEmpty, nsAttributedString.length > 0 {
            return AttributedString(nsAttributedString.string)
        }
        return bridged
    }
}

/// Renders HTML by coordinating `NSAttributedString` / WebKit parsing **asynchronously**, after the current view update cycle.
/// Prefer this over ``Text.init(html:textStyle:color:)`` when content comes from the network or can trigger SwiftUI AttributeGraph re-entrancy.
public struct DeferredHTMLText: View {
    private let html: String
    private let textStyle: TextStyleModifier.Style
    private let color: Color
    private let lineSpacing: CGFloat

    @State private var attributed: AttributedString?

    public init(
        html: String,
        textStyle: TextStyleModifier.Style = .bodyMedium,
        color: Color = .primary,
        lineSpacing: CGFloat = 0
    ) {
        self.html = html
        self.textStyle = textStyle
        self.color = color
        self.lineSpacing = lineSpacing
    }

    public var body: some View {
        ZStack(alignment: .topLeading) {
            if let attributed {
                text(for: attributed)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .fixedSize(horizontal: false, vertical: true)
            } else {
                // Non-zero placeholder so layout and `.task` reliably participate when the parent first measures.
                Color.clear
                    .frame(minWidth: 1, minHeight: 1)
                    .accessibilityHidden(true)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .task(id: html) {
            // Use snapshots considering this performed asynchronously
            let snapshot = html
            let style = textStyle
            let snapshotColor = color
            // Defer past the current AttributeGraph/layout pass (same main thread, next run-loop turn).
            await withCheckedContinuation { continuation in
                DispatchQueue.main.async {
                    continuation.resume()
                }
            }
            let next = HTMLAttributedTextBuilder.attributedString(html: snapshot, textStyle: style, color: snapshotColor)
            attributed = next
        }
    }

    @ViewBuilder
    private func text(for attributed: AttributedString) -> some View {
        let values = textStyle.values
        if lineSpacing > 0 {
            if #available(iOS 26, *), values.shouldApplyLineHeight {
                Text(attributed)
                    .lineSpacing(lineSpacing)
                    .lineHeight(.exact(points: values.appliedLineHeight))
            } else {
                Text(attributed).lineSpacing(lineSpacing)
            }
        } else if #available(iOS 26, *), values.shouldApplyLineHeight {
            Text(attributed).lineHeight(.exact(points: values.appliedLineHeight))
        } else {
            Text(attributed)
        }
    }
}
