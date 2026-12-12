//
//  PhoneNumberText.swift
//  CommonUI
//

import SwiftUI
import Common

/// Displays a phone number using the same libphonenumber-based grouping as Android
/// `PhoneNumberUtils.formatNumber`. The visible text is a Markdown `tel://` link so the
/// system handles dialing. Apply font, color, and hit-testing with the same modifiers as `Text`.
public struct PhoneNumberText: View {
    private let phoneNumber: String
    private let countryCode: String?
    
    public init(_ phoneNumber: String, countryCode: String? = nil) {
        self.phoneNumber = phoneNumber
        self.countryCode = countryCode
    }
    
    public var body: some View {
        Text(PhoneNumberFormatter.attributedForDisplay(phoneNumber, countryCode: countryCode))
    }
}

public extension OpenURLAction {
    /// Opens the system dialer using the same `tel://` URL as ``PhoneNumberText`` Markdown links.
    func call(_ number: String?) {
        guard let url = PhoneNumberFormatter.telURL(number) else { return }
        self(url)
    }
}

public extension View {
    /// Picker for Call Us / front desk when the number is not already on screen.
    /// `confirmationDialog` only presents `Button` actions; tapping one opens `tel://`.
    func phoneNumberCallDialog(
        _ title: Text,
        isPresented: Binding<Bool>,
        phoneNumbers: [String],
        countryCode: String? = nil
    ) -> some View {
        modifier(
            PhoneNumberCallDialogModifier(
                title: title,
                isPresented: isPresented,
                phoneNumbers: phoneNumbers,
                countryCode: countryCode
            )
        )
    }
}

private struct PhoneNumberCallDialogModifier: ViewModifier {
    @Environment(\.openURL) private var openURL
    let title: Text
    @Binding var isPresented: Bool
    let phoneNumbers: [String]
    let countryCode: String?
    
    func body(content: Content) -> some View {
        content.confirmationDialog(title, isPresented: $isPresented, titleVisibility: .visible) {
            ForEach(phoneNumbers, id: \.self) { phoneNumber in
                if PhoneNumberFormatter.telURL(phoneNumber) != nil {
                    Button(PhoneNumberFormatter.formatForDisplay(phoneNumber, countryCode: countryCode)) {
                        openURL.call(phoneNumber)
                    }
                }
            }
        }
    }
}

#Preview {
    VStack(alignment: .leading, spacing: 16) {
        PhoneNumberText("+8613512345678")
            .textStyle(.subtitleMedium)
            .tint(BrandStyle.textLink)
        PhoneNumberText("8187062699", countryCode: "US")
            .textStyle(.bodyMedium)
            .tint(BrandStyle.textLink)
        PhoneNumberText("+1 (000) 000-0000")
            .textStyle(.labelSmall)
            .foregroundStyle(.theme.text.alternate)
            .allowsHitTesting(false)
    }
    .environment(\.hotelBrand, .moxyHotels)
    .previewLocale()
}
