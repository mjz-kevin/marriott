//
//  AddGiftCardBottomSheet.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/1.
//

import SwiftUI
import Common
import CommonUI

struct AddGiftCardBottomSheet: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme

    let onClose: () -> Void
    let onCardAdded: (GiftCard) -> Void

    @State private var cardNumber = ""
    @State private var pin = ""
    @State private var cardNumberError: String?
    @State private var pinError: String?
    @State private var submitErrorMessage: String?
    @State private var isSubmitting = false
    @FocusState private var focusedField: Field?

    private enum Field: Hashable {
        case cardNumber
        case pin
    }

    private enum Constants {
        static let cardNumberMinDigits = 8
        static let cardNumberMaxDigits = 25
        static let pinDigits = 4
        static let cardNumberGroupSize = 4
    }

    private var sanitizedCardNumber: String {
        cardNumber.filter(\.isNumber)
    }

    private var sanitizedPIN: String {
        pin.filter(\.isNumber)
    }

    var body: some View {
        formContent
            .fixedSize(horizontal: false, vertical: true)
            .background {
                colorTheme.backgroundColor.contentBackground.colorValue
                    .ignoresSafeArea()
            }
            .styledSheetIndicatorBackgroundClear(true)
            .presentationBackground(.theme.background.content)
            .onAppear {
                focusedField = .cardNumber
            }
    }

    private var formContent: some View {
        VStack(alignment: .leading, spacing: 0) {
            sheetHeader
                .padding(.bottom, SpaceToken.spaceLarge.size)

            if let submitErrorMessage {
                MessageInline(message: String(localized: .GiftCards.giftCardsAddError))
                    .environment(\.messageInlineStyle, MessageInline.Style(
                        textColor: \.textColor.defaultText.colorValue,
                        iconColor: \.textColor.errorText.colorValue,
                        borderColor: \.borderColor.messageBorderError.colorValue,
                        borderStyle: .borderStyleSolid,
                        borderWidth: .borderWidthThin,
                        borderRadius: .borderRadiusCardDefault
                    ))
                    .padding(.horizontal, SpaceToken.spaceXLarge.size)
                    .padding(.bottom, SpaceToken.spaceLarge.size)
                    .accessibilityIdentifier("addGiftCardErrorBanner")
            }

            VStack(spacing: SpaceToken.spaceLarge.size) {
                GiftCardBorderedTextField(
                    label: .GiftCards.giftCardsCardNumberLabel,
                    text: $cardNumber,
                    errorMessage: cardNumberError,
                    focus: $focusedField,
                    field: .cardNumber
                )
                .keyboardType(.asciiCapableNumberPad)
                .onChange(of: cardNumber) { _, newValue in
                    submitErrorMessage = nil
                    cardNumberError = nil
                    let formatted = Self.formatGroupedDigits(
                        newValue,
                        groupSize: Constants.cardNumberGroupSize,
                        maxDigits: Constants.cardNumberMaxDigits
                    )
                    if formatted != newValue {
                        cardNumber = formatted
                    }
                }
                .accessibilityIdentifier("addGiftCardNumberInput")

                GiftCardBorderedTextField(
                    label: .GiftCards.giftCardsPinLabel,
                    text: $pin,
                    errorMessage: pinError,
                    focus: $focusedField,
                    field: .pin
                )
                .keyboardType(.asciiCapableNumberPad)
                .onChange(of: pin) { _, newValue in
                    submitErrorMessage = nil
                    pinError = nil
                    let digits = String(newValue.filter(\.isNumber).prefix(Constants.pinDigits))
                    if digits != newValue {
                        pin = digits
                    }
                }
                .accessibilityIdentifier("addGiftCardPinInput")
            }
            .padding(.horizontal, SpaceToken.spaceXLarge.size)

            PrimaryButton(
                .GiftCards.giftCardsConfirmAddButton,
                type: .large,
                isLoading: isSubmitting
            ) {
                submit()
            }
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.top, SpaceToken.spaceXLarge.size)
            .padding(.bottom, SpaceToken.spaceLarge.size)
            .accessibilityIdentifier("addGiftCardConfirmButton")
        }
    }

    private var sheetHeader: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                Color.clear
                    .frame(width: 44, height: 44)
                    .accessibilityHidden(true)
                Spacer()

                Text(.GiftCards.giftCardsAddButton)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .accessibilityIdentifier("addGiftCardSheetTitle")

                Spacer()

                Button {
                    onClose()
                } label: {
                    Image.icon(.system(type: .clear))
                        .foregroundStyle(.theme.icon.default)
                }
                .buttonStyle(.plain)
                .frame(width: 44, height: 44)
                .contentShape(Rectangle())
                .accessibilityIdentifier("addGiftCardSheetCloseButton")
            }
            .padding(.top, SpaceToken.spaceLarge.size)
            .padding(.bottom, SpaceToken.spaceMedium.size)
            .padding(.horizontal, SpaceToken.demiXLarge.size)

            HorizontalDivider()
        }
    }

    private func submit() {
        submitErrorMessage = nil
        cardNumberError = isValidCardNumber(sanitizedCardNumber) ? nil : String(localized: .GiftCards.giftCardsInvalidCardNumberError)
        pinError = isValidPIN(sanitizedPIN) ? nil : String(localized: .GiftCards.giftCardsInvalidPinError)

        guard cardNumberError == nil, pinError == nil else { return }

        isSubmitting = true
        focusedField = nil

        Task {
            do {
                let giftCard = try await loyaltyEnvironment.addGiftCard(
                    cardNumber: sanitizedCardNumber,
                    securityCode: sanitizedPIN
                )
                onCardAdded(giftCard)
            } catch {
                submitErrorMessage = errorMessage(from: error)
            }
            isSubmitting = false
        }
    }

    private func errorMessage(from error: Error) -> String {
        let defaultMessage = String(localized: .GiftCards.giftCardsAddError)
        switch error {
        case UXLError.httpError(_, let message):
            return message?.nilIfBlank() ?? defaultMessage
        case UXLError.badServer(let message):
            return message?.nilIfBlank() ?? defaultMessage
        default:
            return defaultMessage
        }
    }

    private func isValidCardNumber(_ digits: String) -> Bool {
        (Constants.cardNumberMinDigits...Constants.cardNumberMaxDigits).contains(digits.count)
    }

    private func isValidPIN(_ digits: String) -> Bool {
        digits.count == Constants.pinDigits
    }

    private static func formatGroupedDigits(_ string: String, groupSize: Int, maxDigits: Int) -> String {
        let digits = string.filter(\.isNumber).prefix(maxDigits)
        var result = ""

        for (index, character) in digits.enumerated() {
            if index > 0 && index % groupSize == 0 {
                result += " "
            }
            result.append(character)
        }

        return result
    }
}

private struct GiftCardBorderedTextField<Field: Hashable>: View {
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.colorScheme) private var colorScheme

    let label: LocalizedStringResource
    @Binding var text: String
    var errorMessage: String?
    var focus: FocusState<Field?>.Binding
    let field: Field

    private var isFocused: Bool {
        focus.wrappedValue == field
    }

    private var showsFloatingLabel: Bool {
        isFocused || !text.isEmpty
    }
    
    private var placeholderText: String {
        showsFloatingLabel ? "" : String(localized: label)
    }

    private var hasError: Bool {
        guard let errorMessage, !errorMessage.isEmpty else { return false }
        return true
    }

    private var borderColor: Color {
        if hasError {
            colorTheme.borderColor.messageBorderError.colorValue
        } else if isFocused {
            colorTheme.textColor.defaultText.colorValue
        } else {
            colorTheme.borderColor.borderAlternate.colorValue
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
            HStack(spacing: SpaceToken.spaceMedium.size) {
                VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                    if showsFloatingLabel {
                        Text(label)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .accessibilityIdentifier("giftCardInputLabel")
                    }

                    TextField(placeholderText, text: $text)
                        .textStyle(.formInputLarge)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .id(colorScheme)
                        .focused(focus, equals: field)
                        .tint(colorTheme.iconColor.iconDecorative.colorValue)
                        .accessibilityIdentifier("giftCardInputTextField")
                }
                .frame(maxWidth: .infinity, alignment: .leading)

                if isFocused, !text.isEmpty {
                    Button {
                        text = ""
                    } label: {
                        Image(icon: .system(type: .cancel))
                            .resizable()
                            .frame(width: 16, height: 16)
                            .foregroundStyle(colorTheme.iconColor.iconAlt.colorValue)
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("giftCardInputClearButton")
                }
            }
            .padding(.horizontal, SpaceToken.spaceLarge.size)
            .padding(.vertical, showsFloatingLabel ? SpaceToken.spaceMedium.size : SpaceToken.spaceLarge.size)
            .frame(minHeight: 56)
            .background(colorTheme.backgroundColor.cardBackground.colorValue)
            .border(
                color: borderColor,
                borderStyle: .borderStyleSolid,
                borderWidth: hasError || isFocused ? .borderWidthMedium : .borderWidthThin,
                borderRadius: .borderRadiusLarge
            )
            .contentShape(Rectangle())
            .onTapGesture {
                focus.wrappedValue = field
            }

            if let errorMessage, !errorMessage.isEmpty {
                HStack(spacing: SpaceToken.spaceSmall.size) {
                    Image(systemName: "exclamationmark.circle")
                        .accessibilityIdentifier("giftCardInputErrorIcon")
                    Text(errorMessage)
                        .accessibilityIdentifier("giftCardInputErrorMessage")
                }
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(colorTheme.textColor.errorText.colorValue)
            }
        }
    }
}

#Preview("Add Gift Card Sheet", traits: .loyalty, .chinese) {
    Color.clear
        .sheet(isPresented: .constant(true)) {
            AddGiftCardBottomSheet(onClose: {}, onCardAdded: { _ in })
                .fixedSize(horizontal: false, vertical: true)
                .presentationDetents([.medium, .large])
                .presentationContentInteraction(.scrolls)
                .styledSheet()
        }
}
