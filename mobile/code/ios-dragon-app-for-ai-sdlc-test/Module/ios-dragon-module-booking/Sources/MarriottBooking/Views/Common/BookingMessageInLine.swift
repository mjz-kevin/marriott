//
//  BookingMessageInLine.swift
//  CommonUI
//
//  Created by iwang632 on 2025/7/25.
//

import SwiftUI
import Common
import CommonUI

struct BookingMessageInLine: View {
    @Environment(\.isInlineMessageDismissable) var isDismissable
    @Environment(\.inlineMessageIconStyle) var iconStyle
    @Environment(\.inlineMessageBorderStyle) var borderStyle
    @Environment(\.inlineMessageBackgroundStyle) var backgroundStyle
    @Environment(\.inlineMessageSizeClass) var sizeClass
    
    let leadingIcon: Icon
    let title: LocalizedStringResource?
    let message: LocalizedStringResource?
    let actionText: LocalizedStringResource?
    let action: (() -> Void)?
    let dismiss: (() -> Void)?
    
    init(leadingIcon: Icon,
         title: LocalizedStringResource? = nil,
         message: LocalizedStringResource? = nil,
         actionText: LocalizedStringResource? = nil,
         action: (() -> Void)? = nil,
         dismiss: (() -> Void)? = nil
    ) {
        self.leadingIcon = leadingIcon
        self.title = title
        self.message = message
        self.actionText = actionText
        self.action = action
        self.dismiss = dismiss
    }
    
    var maxWidth: CGFloat? {
        switch sizeClass {
        case .fixed(width: let width): return width
        default: return nil
        }
    }
    
    var isSpacerShowing: Bool {
        switch sizeClass {
        case .compact: return false
        default: return true
        }
    }
    
    var body: some View {
        StandardCard(cardType: .type9) {
            HStack(alignment: .top, space: .spaceDemiLarge) {
                Image(icon: leadingIcon)
                    .resizable()
                    .frame(width: 16, height: 16)
                    .foregroundStyle(iconStyle)
                VStack(alignment: .leading, spacing: 4) {
                    if let title {
                        Text(title)
                            .textStyle(.subtitleSmall)
                            .fontWeight(.medium)
                            .foregroundStyle(.theme.text.default)
                    }
                    if let message: LocalizedStringResource {
                        Text(message)
                            .textStyle(.bodyExtraSmall)
                            .fixedSize(horizontal: false, vertical: true)
                            .foregroundStyle(.theme.text.default)
                        
                    }
                    if let actionText: LocalizedStringResource {
                        TertiaryButton(
                            actionText,
                            type: .rightIcon(icon: .system(type: .arrow_forward)),
                            verticalPadding: 0
                        ) {
                            action?()
                        }
                        .textStyle(.bodySmall)
                    }
                }
                
                if isSpacerShowing {
                    Spacer()
                }
                
                if isDismissable {
                    Button {
                        dismiss?()
                    } label: {
                        Image(icon: .system(type: .clear))
                            .foregroundStyle(.theme.icon.action)
                    }
                }
            }
            .padding(.space.large)
            .background(backgroundStyle)
        }
        .overlay {
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                .strokeBorder(
                    borderStyle,
                    lineWidth: .borderWidth.standard
                )
        }
        .frame(maxWidth: maxWidth)
    }
}

public enum MessageSizeClass : Sendable {
    case regular
    case compact
    case fixed(width: CGFloat)
}

public struct InlineMessageStyle: Sendable {
    let isDismissable: Bool
    let iconStyle: ThemeStyle
    let borderStyle: ThemeStyle
    let backgroundStyle: ThemeStyle
    let sizeClass: MessageSizeClass
    
    struct BrandThemeStyle: ThemeStyleBridgeable, @unchecked Sendable {
        let branding: Brand
        let type: Color.HotelBrand.BrandColor
        
        func resolve(in theme: any CommonUI.Theme) -> any ShapeStyle {
            branding.brandColor.category(type).opacity(0.08)
        }
    }
    
    public static let informative = InlineMessageStyle(
        isDismissable: true,
        iconStyle: .theme.icon.default,
        borderStyle:  .theme.border.default,
        backgroundStyle: .theme.background.clear,
        sizeClass: .regular
    )
    
    public static let attention = InlineMessageStyle(
        isDismissable: true,
        iconStyle: .theme.text.attention,
        borderStyle:  .theme.border.messageAttention,
        backgroundStyle: .theme.background.clear,
        sizeClass: .regular
    )
    
    public static let error = InlineMessageStyle(
        isDismissable: true,
        iconStyle: .theme.text.error,
        borderStyle:  .theme.border.messageError,
        backgroundStyle: .theme.background.clear,
        sizeClass: .regular
    )
    
    static func branded(_ branding: Brand) -> InlineMessageStyle {
        InlineMessageStyle(
            isDismissable: true,
            iconStyle: .theme.icon.default,
            borderStyle:  ThemeStyle(
                token: BrandThemeStyle(branding: branding, type: .brandIcon)
            ),
            backgroundStyle: ThemeStyle(
                token: BrandThemeStyle(branding: branding, type: .brandIcon)
            ),
            sizeClass: .regular
        )
    }
}

public extension EnvironmentValues {
    @Entry var isInlineMessageDismissable: Bool = false
    @Entry var inlineMessageIconStyle: ThemeStyle = .theme.icon.default
    @Entry var inlineMessageBorderStyle: ThemeStyle = ThemeStyle.theme.border.default
    @Entry var inlineMessageBackgroundStyle: ThemeStyle = ThemeStyle.theme.background.clear
    @Entry var inlineMessageSizeClass: MessageSizeClass = .regular
}

extension View {
    @ViewBuilder
    func inlineMessageStyle(_ style: InlineMessageStyle) -> some View {
        self
            .environment(\.isInlineMessageDismissable, style.isDismissable)
            .environment(\.inlineMessageIconStyle, style.iconStyle)
            .environment(\.inlineMessageBorderStyle, style.borderStyle)
            .environment(\.inlineMessageBackgroundStyle, style.backgroundStyle)
            .environment(\.inlineMessageSizeClass, style.sizeClass)
    }
}

#Preview("Informative") {
    BookingMessageInLine(
        leadingIcon: .loyalty(type: .elite_status),
        title: "You have met the upgrade requirements.",
        message: "Request to redeem your room night upgrade award for this stay",
        actionText: "Apply for room upgrade bonus") {
            
        }
        .environment(\.inlineMessageSizeClass, .compact)
        .environment(\.isInlineMessageDismissable, true)
        .padding(20)
}

#Preview("Error") {
    BookingMessageInLine(
        leadingIcon: .loyalty(type: .elite_status),
        title: "You have met the upgrade requirements.",
        message: "Request to redeem your room night upgrade award for this stay",
        actionText: "Apply for room upgrade bonus") {
            
        }
        .padding(20)
        .inlineMessageStyle(.error)
}


#Preview("Branded") {
    BookingMessageInLine(
        leadingIcon: .loyalty(type: .elite_status),
        title: "You have met the upgrade requirements.",
        message: "Request to redeem your room night upgrade award for this stay",
        actionText: "Apply for room upgrade bonus") {
            
        }
    .padding(20)
    .inlineMessageStyle(.branded(.cityExpress))
}
