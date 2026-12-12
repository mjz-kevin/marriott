//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/11/24.
//

import SwiftUI

/// Typography values for a single text-style token.
public struct TypographyValues: Equatable, Sendable {
    public let font: UIFont
    /// Design-system line height per line in points (e.g. 125% of 14pt → 17.5pt).
    public let lineHeight: CGFloat
    public let kerning: CGFloat
    /// Space after a paragraph when rendering multi-paragraph attributed text.
    public let paragraphSpacing: CGFloat
    
    /// Design tokens at 100% line height (line box ≈ font size).
    private var isCompactLineHeight: Bool {
        lineHeight <= font.pointSize + 0.01
    }
    
    /// Ratio of design line height to font size (e.g. 125% → 1.25).
    private var lineHeightRatio: CGFloat {
        lineHeight / font.pointSize
    }
    
    /// Line height used for rendering.
    ///
    /// - Compact styles (100%): never compress below font metrics to avoid clipping single-line UI.
    /// - Proportional styles up to ~135% (subtitle): apply the design line height even when below font metrics.
    /// - Larger proportional styles (body 150%, button nav): expand when needed, but do not compress below font metrics.
    var appliedLineHeight: CGFloat {
        if lineHeight < font.lineHeight {
            if isCompactLineHeight {
                return font.lineHeight
            }
            if lineHeightRatio <= 1.35 {
                return lineHeight
            }
            return font.lineHeight
        }
        return lineHeight
    }
    
    /// Whether SwiftUI / attributed text should override the default line height.
    var shouldApplyLineHeight: Bool {
        abs(appliedLineHeight - font.lineHeight) > 0.01
    }
    
    /// Line spacing adjustment relative to the font's natural line height.
    var swiftUILineSpacing: CGFloat {
        appliedLineHeight - font.lineHeight
    }
    
    /// Builds an `NSParagraphStyle` that pins each line to ``appliedLineHeight`` when needed.
    public func makeParagraphStyle() -> NSParagraphStyle {
        let paragraphStyle = NSMutableParagraphStyle()
        if shouldApplyLineHeight {
            paragraphStyle.minimumLineHeight = appliedLineHeight
            paragraphStyle.maximumLineHeight = appliedLineHeight
        }
        paragraphStyle.lineSpacing = 0
        paragraphStyle.paragraphSpacing = paragraphSpacing
        return paragraphStyle
    }
    
    /// Applies the design line height to a SwiftUI view.
    @ViewBuilder
    func applyLineHeight<V: View>(to content: V) -> some View {
        if shouldApplyLineHeight {
            if #available(iOS 26, *) {
                content.lineHeight(.exact(points: appliedLineHeight))
            } else {
                content.lineSpacing(swiftUILineSpacing)
            }
        } else {
            content
        }
    }
}

/// Text Style modifier implementation (typography) as outlined in CN Typography (`design-system/tokens/typography.md`).
public struct TextStyleModifier: ViewModifier {
    /// Defines types of typography supported
    public enum Style: String, CaseIterable, Sendable {
        case titleSmall
        case subtitleSmall
        case subtitleMedium
        case subtitleLarge
        case subtitleExtraLarge
        case bodyXXSmall
        case bodyExtraSmall
        case bodySmall
        case bodySmallUnderline
        case bodyMedium
        case bodyMediumUnderline
        case bodyLarge
        case labelExtraSmall
        case labelSmall
        case overline
        case formLabel
        case formInputLarge
        case formInputExtraLarge
        case formHintLarge
        case formHintExtraLarge
        case errorExtraSmall
        case errorSmall
        case attentionExtraSmall
        case attentionSmall
        case buttonSmall
        case buttonMedium
        case buttonLarge
        case buttonNavBar
        case numericExtraSmall
        case numericSmall
        case numericMedium
        case numericLarge
        case priceActive
        case priceSmall
        case priceCurrencyActive
        case priceCurrencySmall
        case priceCurrencyActiveCN
        case priceCurrencySmallCN
        case priceSavingsExtraLarge
        case priceSavingsSmall
        case priceSavingsMedium
        case priceSavingsLarge
        
        /// Alias for ``subtitleExtraLarge`` per CN Typography `Subtitle XLarge`.
        public static var subtitleXLarge: Style { .subtitleExtraLarge }
        
        /// Resolved typography for this style token.
        public var values: TypographyValues {
            switch self {
            case .titleSmall:
                return Self.token(font: .notoSansSC_Medium, size: 30, lineHeightPercent: 110)
            case .subtitleSmall:
                return Self.token(font: .notoSansSC_Medium, size: 14, lineHeightPercent: 125)
            case .subtitleMedium:
                return Self.token(font: .notoSansSC_Medium, size: 16, lineHeightPercent: 125)
            case .subtitleLarge:
                return Self.token(font: .notoSansSC_Medium, size: 18, lineHeightPercent: 125)
            case .subtitleExtraLarge:
                return Self.token(font: .notoSansSC_Medium, size: 22, lineHeightPercent: 125)
            case .bodyXXSmall:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 11)
            case .bodyExtraSmall:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 12)
            case .bodySmall:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 14)
            case .bodySmallUnderline:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 14)
            case .bodyMedium:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 16)
            case .bodyMediumUnderline:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 16)
            case .bodyLarge:
                return Self.bodyToken(font: .notoSansSC_Regular, size: 18)
            case .labelExtraSmall:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 100)
            case .labelSmall:
                return Self.token(font: .notoSansSC_Medium, size: 14, lineHeightPercent: 100)
            case .overline:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 100, kerning: 1.5)
            case .formLabel:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 100, kerning: 1.5)
            case .formHintLarge:
                fallthrough
            case .formInputLarge:
                return Self.token(font: .notoSansSC_Regular, size: 18, lineHeightPercent: 100)
            case .formHintExtraLarge:
                fallthrough
            case .formInputExtraLarge:
                return Self.token(font: .notoSansSC_Regular, size: 22, lineHeightPercent: 100)
            case .errorExtraSmall:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 150)
            case .errorSmall:
                return Self.token(font: .notoSansSC_Medium, size: 14, lineHeightPercent: 150)
            case .attentionExtraSmall:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 150)
            case .attentionSmall:
                return Self.token(font: .notoSansSC_Medium, size: 14, lineHeightPercent: 150)
            case .buttonSmall:
                return Self.token(font: .notoSansSC_Medium, size: 13, lineHeightPercent: 100)
            case .buttonMedium:
                return Self.token(font: .notoSansSC_Medium, size: 16, lineHeightPercent: 100)
            case .buttonLarge:
                return Self.token(font: .notoSansSC_Medium, size: 18, lineHeightPercent: 100)
            case .buttonNavBar:
                return Self.token(font: .notoSansSC_Medium, size: 11, lineHeightPercent: 150)
            case .numericExtraSmall:
                return Self.token(font: .swiss721BT_Bold, size: 10, lineHeightPercent: 100)
            case .numericSmall:
                return Self.token(font: .swiss721BT_Medium, size: 30, lineHeightPercent: 100, kerning: -0.5)
            case .numericMedium:
                return Self.token(font: .swiss721BT_BoldCondensed, size: 48, lineHeightPercent: 100, kerning: -3)
            case .numericLarge:
                return Self.token(font: .swiss721BT_BoldCondensed, size: 90, lineHeightPercent: 100, kerning: -3)
            case .priceActive:
                return Self.token(font: .swiss721BT_Medium, size: 22, lineHeightPercent: 100)
            case .priceSmall:
                return Self.token(font: .swiss721BT_Medium, size: 14, lineHeightPercent: 100)
            case .priceCurrencyActive:
                return Self.token(font: .swiss721BT_Medium, size: 16, lineHeightPercent: 100)
            case .priceCurrencySmall:
                return Self.token(font: .swiss721BT_Medium, size: 12, lineHeightPercent: 100)
            case .priceCurrencyActiveCN:
                return Self.token(font: .notoSansSC_Medium, size: 16, lineHeightPercent: 100)
            case .priceCurrencySmallCN:
                return Self.token(font: .notoSansSC_Medium, size: 12, lineHeightPercent: 100)
            case .priceSavingsExtraLarge:
                return Self.token(font: .swiss721BT_Medium, size: 22, fixedLineHeight: 26)
            case .priceSavingsLarge:
                return Self.token(font: .swiss721BT_Medium, size: 18, lineHeightPercent: 100)
            case .priceSavingsMedium:
                return Self.token(font: .swiss721BT_Medium, size: 16, lineHeightPercent: 100)
            case .priceSavingsSmall:
                return Self.token(font: .swiss721BT_Regular, size: 12, lineHeightPercent: 100)
            }
        }
        
        var isUnderlined: Bool {
            switch self {
            case .bodySmallUnderline, .bodyMediumUnderline:
                return true
            default:
                return false
            }
        }
    }
    
    let style: Style
    
    init(_ style: Style) {
        self.style = style
    }
    
    public func body(content: Content) -> some View {
        style.values.applyLineHeight(to:
            content
                .font(Font(style.values.font as CTFont))
                .kerning(style.values.kerning)
                .underline(style.isUnderlined)
        )
        .environment(\.typographyParagraphSpacing, style.values.paragraphSpacing)
    }
    
    /// Builds an `NSParagraphStyle` that includes line and paragraph spacing for attributed text rendering.
    public static func paragraphStyle(for style: Style) -> NSParagraphStyle {
        style.values.makeParagraphStyle()
    }
}

// MARK: - Token helpers

private extension TextStyleModifier.Style {
    static let bodyParagraphSpacing: CGFloat = 8
    
    static func designLineHeight(fontSize: CGFloat, lineHeightPercent: CGFloat) -> CGFloat {
        fontSize * (lineHeightPercent / 100)
    }
    
    static func token(
        font: MarriottFontNames,
        size: CGFloat,
        lineHeightPercent: CGFloat,
        kerning: CGFloat = 0,
        paragraphSpacing: CGFloat = 0
    ) -> TypographyValues {
        TypographyValues(
            font: Font.marriottUI(name: font, size: size),
            lineHeight: Self.designLineHeight(fontSize: size, lineHeightPercent: lineHeightPercent),
            kerning: kerning,
            paragraphSpacing: paragraphSpacing
        )
    }
    
    static func token(
        font: MarriottFontNames,
        size: CGFloat,
        fixedLineHeight: CGFloat,
        kerning: CGFloat = 0,
        paragraphSpacing: CGFloat = 0
    ) -> TypographyValues {
        TypographyValues(
            font: Font.marriottUI(name: font, size: size),
            lineHeight: fixedLineHeight,
            kerning: kerning,
            paragraphSpacing: paragraphSpacing
        )
    }
    
    static func bodyToken(font: MarriottFontNames, size: CGFloat) -> TypographyValues {
        Self.token(font: font, size: size, lineHeightPercent: 150, paragraphSpacing: bodyParagraphSpacing)
    }
}

// MARK: - Environment

private struct TypographyParagraphSpacingKey: EnvironmentKey {
    static let defaultValue: CGFloat = 0
}

extension EnvironmentValues {
    var typographyParagraphSpacing: CGFloat {
        get { self[TypographyParagraphSpacingKey.self] }
        set { self[TypographyParagraphSpacingKey.self] = newValue }
    }
}

// MARK: - View Extension

public extension View {
    func textStyle(_ style: TextStyleModifier.Style) -> some View {
        modifier(TextStyleModifier(style))
    }
}

public extension Text {
    /// Applies font and kerning from a text-style token while preserving ``Text`` (e.g. ``TextField`` prompts).
    /// For full typography including line height, use ``View/textStyle(_:)`` on a view container instead.
    func textStyle(_ style: TextStyleModifier.Style) -> Text {
        let values = style.values
        var text = font(Font(values.font as CTFont))
            .kerning(values.kerning)
        if style.isUnderlined {
            text = text.underline()
        }
        return text
    }
}

extension UIFont {
    class func preferredFont(from font: Font) -> UIFont {
        let style: UIFont.TextStyle =
        switch font {
        case .largeTitle:   .largeTitle
        case .title:        .title1
        case .title2:       .title2
        case .title3:       .title3
        case .headline:     .headline
        case .subheadline:  .subheadline
        case .callout:      .callout
        case .caption:      .caption1
        case .caption2:     .caption2
        case .footnote:     .footnote
        default: /*.body */ .body
        }
        return  UIFont.preferredFont(forTextStyle: style)
    }
}

// TODO: Remove this method in favor of ``DeferredHTMLText`` after ``MarriottShop`` module was deleted completedly.
extension Text {
    /// Parses HTML synchronously. For untrusted or variable HTML (e.g. offer copy), prefer ``DeferredHTMLText`` to avoid SwiftUI / WebKit re-entrancy during layout.
    public init(html: String, textStyle: TextStyleModifier.Style = .bodyMedium, color: Color = .primary) {
        let attributed = HTMLAttributedTextBuilder.attributedString(html: html, textStyle: textStyle, color: color)
        self.init(attributed)
    }
}

#Preview {
    List {
        ForEach(TextStyleModifier.Style.allCases, id: \.self) { textStyle in
            Section {
                Text("The quick brown fox jumps over the lazy dog")
                    .textStyle(textStyle)
            } header: {
                Text(textStyle.rawValue)
            }
        }
    }
    .listStyle(.plain)
    .previewFontLoading()
}
