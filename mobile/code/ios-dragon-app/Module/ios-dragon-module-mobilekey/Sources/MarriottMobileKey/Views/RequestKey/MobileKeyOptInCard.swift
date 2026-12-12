import CommonUI
import SwiftUI

/// State representing the Mobile Key opt-in availability and user choice
public enum MobileKeyOptInState: Equatable {
    /// User can choose to opt in or out (default state)
    case available(isOptedIn: Bool)

    /// System requirements not met, setup needed
    case setupIncomplete

    /// Mobile Key requires front desk intervention
    case flagged(message: String)

    /// Mobile Key is not available at this property
    case unavailable

    /// User has already requested a Mobile Key
    case requested
}

/// Mobile Key opt-in card component that displays toggle and status based on current state
/// Supports: Available, Setup Incomplete, Flagged, Unavailable, and Requested states
public struct MobileKeyOptInCard: View {
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.hotelBrand) var brandColor

    let state: MobileKeyOptInState
    let onOptInChange: (Bool) -> Void
    let onSetupTapped: () -> Void
    let onHowItWorksTapped: () -> Void

    public init(
        state: MobileKeyOptInState,
        onOptInChange: @escaping (Bool) -> Void,
        onSetupTapped: @escaping () -> Void,
        onHowItWorksTapped: @escaping () -> Void
    ) {
        self.state = state
        self.onOptInChange = onOptInChange
        self.onSetupTapped = onSetupTapped
        self.onHowItWorksTapped = onHowItWorksTapped
    }

    public var body: some View {
        VStack(spacing: .space.large) {
            // Header with icon and title
            headerSection

            // Main content based on state
            stateContentSection

            // "How Mobile Key Works" info card (always shown)
            howMobileKeyWorksCard
        }
    }

    // MARK: - Header Section

    @ViewBuilder
    private var headerSection: some View {
        HStack(spacing: .space.medium) {
            Image.icon(.hospitality(type: .keyless_entry), size: .medium)
                .foregroundColor(brandColor?.category(.brandIcon))

            Text("Mobile Key")
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)

            Spacer()
        }
    }

    // MARK: - State Content Section

    @ViewBuilder
    private var stateContentSection: some View {
        switch state {
        case .available(let isOptedIn):
            VStack(spacing: .space.large) {
                mobileKeyToggle(isOptedIn: isOptedIn, isEnabled: true)
            }

        case .setupIncomplete:
            VStack(spacing: .space.large) {
                mobileKeyToggle(isOptedIn: false, isEnabled: false)
                setupIncompleteWarning
            }

        case .flagged(let message):
            flaggedInfoBanner(message: message)

        case .unavailable:
            unavailableMessage

        case .requested:
            VStack(spacing: .space.large) {
                mobileKeyToggle(isOptedIn: true, isEnabled: false)
                requestedSuccessBanner
            }
        }
    }

    // MARK: - Toggle Control

    @ViewBuilder
    private func mobileKeyToggle(isOptedIn: Bool, isEnabled: Bool) -> some View {
        HStack(spacing: 0) {
            // "Not now" button
            Button(action: {
                if isEnabled {
                    onOptInChange(false)
                }
            }) {
                Text("Not now")
                    .textStyle(.buttonSmall)
                    .foregroundStyle(isOptedIn ? .theme.background.actionDisabled : .theme.text.defaultReverse)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, .space.demiLarge)
            }
            .background(isOptedIn ? .theme.background.actionTertiary : (isEnabled ? .theme.background.action : .theme.background.actionDisabled))
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.circle))
            .disabled(!isEnabled)
            .compositingGroup()

            // "Yes" button
            Button(action: {
                if isEnabled {
                    onOptInChange(true)
                }
            }) {
                Text("Yes")
                    .textStyle(.buttonSmall)
                    .foregroundStyle(isOptedIn ? .theme.background.actionTertiary : (isEnabled ? .theme.text.default : .theme.background.actionDisabled))
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, .space.demiLarge)
            }
            .background(isOptedIn ? .theme.background.actionDisabled : .theme.background.actionTertiary)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.circle))
            .disabled(!isEnabled)
            .compositingGroup()
        }
        .padding(.space.small)
        .background(.theme.background.actionTertiary)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.circle))
    }

    // MARK: - Setup Incomplete Warning

    @ViewBuilder
    private var setupIncompleteWarning: some View {
        Button(action: onSetupTapped) {
            HStack(alignment: .top, spacing: .space.demiLarge) {
                Image.icon(.system(type: .gear), size: .small)
                    .foregroundColor(colorTheme.textColor.attentionText.colorValue)

                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Setup needed for Mobile Key")
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)

                    Text("Skip for now? You can still set up and request a Mobile Key after check in.")
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .fixedSize(horizontal: false, vertical: true)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)

                    HStack(spacing: .space.small) {
                        Text("Set Up Now")
                            .textStyle(.buttonSmall)
                            .foregroundStyle(.theme.text.default)

                        Image(systemName: "arrow.right")
                            .font(.system(size: 12, weight: .medium))
                            .foregroundStyle(.theme.text.default)
                    }
                    .padding(.top, .space.small)
                }                
            }
            .padding(.space.large)
        }
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .overlay(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                .stroke(colorTheme.textColor.attentionText.colorValue, lineWidth: 1)
        )
    }

    // MARK: - Flagged Info Banner

    @ViewBuilder
    private func flaggedInfoBanner(message: String) -> some View {
        HStack(alignment: .top, spacing: .space.demiLarge) {
            Image.icon(.system(type: .information), size: .small, color: .default)
                .foregroundColor(colorTheme.textColor.defaultText.colorValue)

            Text(message)
                .textStyle(.bodyExtraSmall)
                .fixedSize(horizontal: false, vertical: true)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                .foregroundStyle(.theme.text.default)
        }
        .padding(.space.large)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .overlay(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                .stroke(colorTheme.borderColor.borderDefault.colorValue, lineWidth: 1)
        )
    }

    // MARK: - Unavailable Message

    @ViewBuilder
    private var unavailableMessage: some View {
        Text("Mobile Key is currently unavailable.")
            .textStyle(.bodySmall)
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Requested Success Banner

    @ViewBuilder
    private var requestedSuccessBanner: some View {
        HStack(spacing: .space.demiLarge) {
            Image.icon(.system(type: .check), size: .small, color: .default)
                .font(.system(size: 16, weight: .medium))
                .foregroundStyle(.theme.text.default)

            Text("Your Mobile Key has been requested.")
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.space.large)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .overlay(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                .stroke(colorTheme.borderColor.borderDefault.colorValue, lineWidth: 1)
        )
    }

    // MARK: - How Mobile Key Works Card

    @ViewBuilder
    private var howMobileKeyWorksCard: some View {
        Button(action: onHowItWorksTapped) {
            HStack(spacing: .space.demiLarge) {
                ZStack {
                    // Background with brand color at 8% opacity
                    RoundedRectangle(cornerRadius: .borderRadius.medium)
                        .fill(brandColor?.category(.brandIcon).opacity(0.08) ?? .clear)
                        .frame(width: 48, height: 48)

                    // Icon in brand color
                    Image.icon(.hospitality(type: .overview), size: .medium)
                        .foregroundColor(brandColor?.category(.brandIcon))
                }

                VStack(alignment: .leading, spacing: 4) {
                    Text("How Mobile Key Works")
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)

                    Text("Use your phone to unlock your room and other areas around the hotel.")
                        .textStyle(.bodyExtraSmall)
                        .fixedSize(horizontal: false, vertical: true)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .foregroundStyle(.theme.text.alternate)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.space.demiLarge)
        }
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .shadow(color: Color.black.opacity(0.07), radius: 20, x: 0, y: 4)
        .overlay(
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
        )
    }
}

// MARK: - Previews

#Preview("Available - Not Opted In", traits: .english) {
    MobileKeyOptInCard(
        state: .available(isOptedIn: false),
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}

#Preview("Available - Opted In", traits: .english) {
    MobileKeyOptInCard(
        state: .available(isOptedIn: true),
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}

#Preview("Setup Incomplete", traits: .english) {
    MobileKeyOptInCard(
        state: .setupIncomplete,
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}

#Preview("Flagged", traits: .english) {
    MobileKeyOptInCard(
        state: .flagged(message: "When you arrive, please stop by the front desk to enable Mobile Key."),
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}

#Preview("Unavailable", traits: .english) {
    MobileKeyOptInCard(
        state: .unavailable,
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}

#Preview("Requested", traits: .english) {
    MobileKeyOptInCard(
        state: .requested,
        onOptInChange: { _ in },
        onSetupTapped: { },
        onHowItWorksTapped: { }
    )
    .environment(MobileKeyEnvironment.mock())
    .environment(\.hotelBrand, Color.HotelBrand.wHotels)
    .padding()
}
