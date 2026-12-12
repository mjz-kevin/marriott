//
//  FooterButton.swift
//  CommonUI
//
//  Created by Paul Kim on 5/20/25.
//

import SwiftUI

struct FooterButtonModifier<Header: View, Footer: View>: ViewModifier {

    let title: LocalizedStringResource
    let action: () async -> Void
    let header: Header
    let footer: Footer
    @Binding var isDisabled: Bool

    @State private var isLoading = false

    func body(content: Content) -> some View {
        content
            .modifier(FooterModifier(footerContent:
                VStack(spacing: .space.large) {
                    header
                    VStack(spacing: .space.medium) {
                        PrimaryButton(title, isLoading: isLoading) {
                            Task {
                                isLoading = true
                                await action()
                                isLoading = false
                            }
                        }
                        .disabled(isDisabled)
                        footer
                    }
                }
                .padding(.top, .spaceRole.cardMarginDefault)
            ))
    }
}

extension View {
    /// Footer with a primary button and optional header/footer content slots.
    ///
    /// This modifier provides a structured footer layout with a primary button and two ViewBuilder slots
    /// for additional content above (header) and below (footer) the button.
    ///
    /// - Parameters:
    ///   - title: The button title
    ///   - isDisabled: Binding to control whether the button is disabled
    ///   - action: The async action to perform when the button is tapped
    ///   - header: Optional content to display above the button
    ///   - footer: Optional content to display below the button
    /// - Returns: A view with a footer containing the button and optional content
    @ViewBuilder
    public func footerButton<Header: View, Footer: View>(
        _ title: LocalizedStringResource,
        isDisabled: Binding<Bool> = .constant(false),
        action: @escaping () async -> Void,
        @ViewBuilder header: () -> Header,
        @ViewBuilder footer: () -> Footer
    ) -> some View {
        modifier(FooterButtonModifier(
            title: title,
            action: action,
            header: header(),
            footer: footer(),
            isDisabled: isDisabled
        ))
    }
}

// MARK: - Tier 2 Specialized Overloads

extension View {
    /// Specialized overload when no header or footer content is needed.
    @ViewBuilder
    public func footerButton(
        _ title: LocalizedStringResource,
        isDisabled: Binding<Bool> = .constant(false),
        action: @escaping () async -> Void
    ) -> some View {
        footerButton(
            title,
            isDisabled: isDisabled,
            action: action,
            header: { EmptyView() },
            footer: { EmptyView() }
        )
    }

    /// Specialized overload when only header content is provided.
    @ViewBuilder
    public func footerButton<Header: View>(
        _ title: LocalizedStringResource,
        isDisabled: Binding<Bool> = .constant(false),
        action: @escaping () async -> Void,
        @ViewBuilder header: () -> Header
    ) -> some View {
        footerButton(
            title,
            isDisabled: isDisabled,
            action: action,
            header: header,
            footer: { EmptyView() }
        )
    }

    /// Specialized overload when only footer content is provided.
    @ViewBuilder
    public func footerButton<Footer: View>(
        _ title: LocalizedStringResource,
        isDisabled: Binding<Bool> = .constant(false),
        action: @escaping () async -> Void,
        @ViewBuilder footer: () -> Footer
    ) -> some View {
        footerButton(
            title,
            isDisabled: isDisabled,
            action: action,
            header: { EmptyView() },
            footer: footer
        )
    }
}

// MARK: - Tier 3: Configuration Enum and Convenience API

/// Configuration options for common footer button variants based on the Figma design system.
public enum FooterConfiguration {
    /// Standard footer with just a primary button
    case standard

    /// Footer with body text above the button
    /// - Parameter text: The body text to display above the button
    case bodyText(LocalizedStringResource)

    /// Footer with a tertiary button below the primary button
    /// - Parameters:
    ///   - title: The tertiary button title
    ///   - type: The tertiary button type (icon configuration)
    ///   - action: The action to perform when the tertiary button is tapped
    case tertiaryButton(LocalizedStringResource, type: TertiaryButtonType, action: () -> Void)

    /// Footer with body text above and tertiary button below the primary button
    /// - Parameters:
    ///   - body: The body text to display above the button
    ///   - tertiary: The tertiary button title
    ///   - tertiaryType: The tertiary button type (icon configuration)
    ///   - tertiaryAction: The action to perform when the tertiary button is tapped
    case bodyAndTertiary(
        body: LocalizedStringResource,
        tertiary: LocalizedStringResource,
        tertiaryType: TertiaryButtonType,
        tertiaryAction: () -> Void
    )

    /// Footer with a checkbox above the primary button
    /// - Parameters:
    ///   - label: The checkbox label text
    ///   - isChecked: Binding to the checkbox state
    case checkbox(LocalizedStringResource, isChecked: Binding<Bool>)

    /// Footer with carousel dots indicator above the primary button (for onboarding flows)
    /// - Parameters:
    ///   - currentPage: Binding to the current page index
    ///   - totalPages: Total number of pages
    case onboarding(currentPage: Binding<Int>, totalPages: Int)

    /// Footer with price display and button (horizontal layout)
    /// - Parameters:
    ///   - price: The price with currency information
    ///   - overline: Optional text above the price (e.g., "From")
    ///   - context: Optional text after the price on same line (e.g., "USD / Night")
    ///   - caption: Optional text below the price (e.g., "Taxes & Fees Included")
    case price(
        price: Price,
        overline: LocalizedStringResource?,
        context: LocalizedStringResource?,
        caption: LocalizedStringResource?
    )
}

extension View {
    /// Footer with a primary button using predefined configuration variants.
    ///
    /// This convenience method provides quick access to common footer patterns from the design system.
    /// For custom layouts, use the ViewBuilder-based `footerButton(_:isDisabled:action:header:footer:)` method.
    ///
    /// - Parameters:
    ///   - title: The primary button title
    ///   - configuration: The footer configuration variant (default: .standard)
    ///   - isDisabled: Binding to control whether the button is disabled
    ///   - action: The async action to perform when the primary button is tapped
    /// - Returns: A view with the configured footer
    @ViewBuilder
    public func footerButton(
        _ title: LocalizedStringResource,
        configuration: FooterConfiguration = .standard,
        isDisabled: Binding<Bool> = .constant(false),
        action: @escaping () async -> Void
    ) -> some View {
        switch configuration {
        case .standard:
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action)

        case .bodyText(let text):
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action,
                header: {
                    Text(text)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.center)
                }
            )

        case .tertiaryButton(let tertiaryTitle, let tertiaryType, let tertiaryAction):
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action,
                footer: {
                    TertiaryButton(
                        tertiaryTitle,
                        type: tertiaryType,
                        verticalPadding: 0,
                        action: tertiaryAction,
                    )
                }
            )

        case .bodyAndTertiary(let bodyText, let tertiaryTitle, let tertiaryType, let tertiaryAction):
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action,
                header: {
                    Text(bodyText)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.center)
                },
                footer: {
                    TertiaryButton(
                        tertiaryTitle,
                        type: tertiaryType,
                        verticalPadding: 0,
                        action: tertiaryAction
                    )
                }
            )

        case .checkbox(let label, let isChecked):
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action,
                header: {
                    HStack(spacing: .space.large) {
                        Text(label)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        Checkbox(isChecked: isChecked)
                            .padding(.space.small)
                    }
                }
            )

        case .onboarding(let currentPage, let totalPages):
            footerButton(
                title,
                isDisabled: isDisabled,
                action: action,
                header: {
                    CarouselDotsIndicator(
                        count: totalPages,
                        selection: currentPage.wrappedValue,
                        style: .theme.background.action
                    )
                    .padding(.bottom, .space.medium)
                }
            )

        case .price(let price, let overline, let context, let caption):
            footer {
                HStack(spacing: .space.medium) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        if let overline {
                            Text(overline)
                                .textStyle(.overline)
                                .foregroundStyle(.theme.text.alternate)
                        }

                        HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                            Text(price.formatted(presentation: .standard))
                                .textStyle(.priceActive)
                                .foregroundStyle(.theme.text.default)

                            if let context {
                                Text(context)
                                    .textStyle(.labelExtraSmall)
                                    .foregroundStyle(.theme.text.default)
                            }
                        }

                        if let caption {
                            Text(caption)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    PrimaryButton(title) {
                        Task {
                            await action()
                        }
                    }
                    .disabled(isDisabled.wrappedValue)
                }
                .padding(.top, .spaceRole.cardMarginDefault)
            }

        }
    }
}

public extension View {

    @available(*, deprecated, message: "Use footerButton(_:isDisabled:action:) instead")
    func footerButton(title: String, isDisabled: Binding<Bool> = .constant(false), action: @escaping () async -> Void) -> some View {
        footerButton(.init(stringLiteral: title), isDisabled: isDisabled, action: action)
    }

}

#Preview {
    @Previewable @State var isChecked: Bool = false
    @Previewable @State var currentPage: Int = 0
    @Previewable @State var selectedIndex: Int = 0
    
    var selectedConfiguration: FooterConfiguration {
        configurations[selectedIndex]
    }

    let action: () async -> Void = {
        print("Primary Button Tapped")
    }

    let tertiaryAction: () -> Void = {
        print("Tertiary Button Tapped")
    }

    let configurations: [FooterConfiguration] = [
        .standard,
        .bodyText("By continuing, you agree to our Terms of Service"),
        .tertiaryButton("Skip for now", type: .rightIcon(icon: .system(type: .arrow_forward)), action: tertiaryAction),
        .bodyAndTertiary(
            body: "Terms and conditions apply",
            tertiary: "Learn more",
            tertiaryType: .rightIcon(icon: .system(type: .arrow_forward)),
            tertiaryAction: tertiaryAction
        ),
        .checkbox("I agree to the terms", isChecked: $isChecked),
        .onboarding(currentPage: $currentPage, totalPages: 3),
        .price(
            price: Price(amount: 299, currencyCode: "USD"),
            overline: "From",
            context: "USD / Night",
            caption: "Taxes & Fees Included"
        )
    ]

    func displayName(_ config: FooterConfiguration) -> String {
        switch config {
        case .standard: "Standard"
        case .bodyText: "Body Text"
        case .tertiaryButton: "Tertiary"
        case .bodyAndTertiary: "Body & Tertiary"
        case .checkbox: "Checkbox"
        case .onboarding: "Onboarding"
        case .price: "Price"
        default: ""
        }
    }

    var buttonTitle: LocalizedStringResource {
        switch selectedConfiguration {
        case .standard, .bodyText, .tertiaryButton, .bodyAndTertiary, .checkbox:
            return "Continue"
        case .onboarding:
            return "Next"
        case .price:
            return "Select Room"
        default:
            return ""
        }
    }

    return VStack(spacing: 0) {
        VStack {
            ForEach(configurations.indices, id: \.self) { index in
                Button(displayName(configurations[index])) {
                    selectedIndex = index
                }
            }
            
            Spacer()
            
            if case .onboarding = selectedConfiguration {
                LegacyCarousel([1, 2, 3], scrollBehavior: .looping) { pageIndex in
                    Text("\(pageIndex)")
                }
                .border(.black)
                .onPreferenceChange(CarouselStatePreferenceKey.self) { state in
                    if let state {
                        currentPage = state.index
                    }
                }
            }
        }
        .padding(.top, 40)
        .footerButton(
            buttonTitle,
            configuration: selectedConfiguration,
            action: action
        )
    }
    .previewLocale(Locale.current.identifier)

}

