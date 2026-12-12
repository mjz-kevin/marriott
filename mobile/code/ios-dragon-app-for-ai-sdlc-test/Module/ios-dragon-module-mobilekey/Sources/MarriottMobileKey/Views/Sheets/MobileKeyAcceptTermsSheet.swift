import CommonUI
import OSLog
import SwiftUI

private let termsLog = Logger(subsystem: "com.marriott.mobilekey", category: "Terms")

public struct MobileKeyAcceptTermsSheet: View {
    @Environment(\.dismiss) var dismiss

    @State private var acceptedTerms: Bool = false
    @State private var showTermsDetail: Bool = false

    let onAccept: () -> Void

    public init(onAccept: @escaping () -> Void) {
        self.onAccept = onAccept
    }

    public var body: some View {
        ScrollView {
            VStack(alignment: .center, spacing: .space.demiXLarge) {
                VStack(spacing: .space.large) {
                    dismissButton

                    Text("Accept Terms of Use")
                        .textStyle(.titleSmall)
                        .multilineTextAlignment(.center)
                        .accessibilityIdentifier("termsSheetTitle")

                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text("To request Mobile Key, please accept the Terms of Use.")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)

                        Text("Once requested, please visit the front desk with your ID so we can enable your Mobile Key.")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }

                HorizontalDivider()

                // Checkbox with Terms of Use link
                Button(action: {
                    acceptedTerms.toggle()
                }) {
                    HStack(alignment: .top, spacing: .space.medium) {
                        Image(systemName: acceptedTerms ? "checkmark.square.fill" : "square")
                            .font(.title3)
                            .foregroundStyle(acceptedTerms ? .theme.icon.actionSuccess : .theme.icon.alternate)

                        HStack(spacing: .space.small) {
                            Text("I accept the ")
                                .textStyle(.bodyMedium)
                                .foregroundStyle(.theme.text.default)

                            Button(action: {
                                showTermsDetail = true
                            }) {
                                Text("Terms of Use")
                                    .textStyle(.bodyMedium)
                                    .underline()
                                    .foregroundStyle(.theme.text.default)
                            }

                            Text(" required to use Mobile Key.")
                                .textStyle(.bodyMedium)
                                .foregroundStyle(.theme.text.default)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("acceptTermsCheckbox")
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                Button {
                    onAccept()
                    dismiss()
                } label: {
                    Text("Request Mobile Key")
                }
                .buttonStyle(.primaryButton)
                .appMargin()
                .disabled(!acceptedTerms)
                .accessibilityIdentifier("requestMobileKeyCTA")
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
        .sheet(isPresented: $showTermsDetail) {
            TermsOfUseDetailSheet()
        }
    }

    var dismissButton: some View {
        HStack {
            Spacer()
            Button {
                dismiss()
            } label: {
                Image.icon(.system(type: .clear))
            }
            .buttonStyle(.plain)
            .accessibilityIdentifier("dismissTermsSheetButton")
        }
    }
}

// MARK: - Terms of Use Detail Sheet
struct TermsOfUseDetailSheet: View {
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: .space.large) {
                    Text("Mobile Key Terms of Use")
                        .textStyle(.titleSmall)

                    VStack(alignment: .leading, spacing: .space.medium) {
                        TermsSection(
                            title: "1. Acceptance of Terms",
                            text: "By using Mobile Key, you agree to these Terms of Use. Mobile Key allows you to access your hotel room using your mobile device via Bluetooth technology."
                        )

                        TermsSection(
                            title: "2. Requirements",
                            text: "You must have a valid reservation and present valid identification to hotel staff to enable Mobile Key. Your device must have Bluetooth enabled and a device passcode set for security."
                        )

                        TermsSection(
                            title: "3. Security",
                            text: "You are responsible for the security of your mobile device. Report any lost or stolen devices immediately to hotel staff. Do not share your Mobile Key with unauthorized individuals."
                        )

                        TermsSection(
                            title: "4. Limitations",
                            text: "Mobile Key may not be available at all properties. Hotel reserves the right to disable Mobile Key access at any time. A physical key card may be required as backup."
                        )

                        TermsSection(
                            title: "5. Privacy",
                            text: "Your Mobile Key usage data may be collected for security and service improvement purposes. This data is handled in accordance with our Privacy Policy."
                        )

                        TermsSection(
                            title: "6. Support",
                            text: "For assistance with Mobile Key, please contact the front desk or visit the FAQ section in the app."
                        )
                    }
                }
                .padding(.space.large)
            }
            .navigationTitle("Terms of Use")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") {
                        dismiss()
                    }
                }
            }
        }
    }
}

// MARK: - Terms Section Component
struct TermsSection: View {
    let title: String
    let text: String

    var body: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text(title)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)

            Text(text)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
        }
    }
}

#Preview {
    MobileKeyAcceptTermsSheet {
        termsLog.info("Terms accepted")
    }
}
