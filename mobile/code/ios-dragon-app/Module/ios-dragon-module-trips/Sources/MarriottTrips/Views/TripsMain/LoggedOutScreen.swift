//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct LoggedOutScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.navControl) var navControl
    @Environment(\.colorTheme) var theme
    @Environment(\.colorScheme) var colorScheme

    var playerUrl: URL? {
        if colorScheme == .dark {
            Bundle.module.url(forResource: "animation_trips_video_dark", withExtension: "mp4")
        } else {
            
            Bundle.module.url(forResource: "animation_trips_video", withExtension: "mp4")
        }
    }
    
    var body: some View {
        VStack(space: .spaceXLarge) {
            VStack {
                if let playerUrl {
                    VideoView(url: playerUrl)
                        .scaledToFill()
                        .ignoresSafeArea(edges: .top)
                        .accessibilityIdentifier("loggedOutImage")
                        .id(playerUrl.absoluteString)
                }
            }
            .frame(height: 475)
            
            VStack(space: .demiXLarge) {
                Text(Localizable.signedOutTripsTitle)
                    .textStyle(.subtitleExtraLarge)
                    .accessibilityIdentifier("loggedOutSubtitle")
                
                Text(Localizable.signedOutTripsSubtitle)
                    .fixedSize(horizontal: false, vertical: true)
                    .lineSpacing(1.5)
                    .textStyle(.bodyMedium)
                    .padding(.horizontal, 44)
                    .accessibilityIdentifier("loggedOutBody")
                
                PrimaryButton(Localizable.signInButton, type: .medium) {
                    authEnvironment.launchSignIn()
                }
                .accessibilityIdentifier("signInButton")
                .fixedSize(horizontal: true, vertical: false)
                .frame(maxWidth: 150)
                .trackInteractionAnalytics(for: .onTap) {
                    TripsAnalytics.TripsGuestLandingPage.loginCTA
                }
                
                TertiaryButton(Localizable.findExistingReservationButton, type: .rightIcon(icon: .system(type: .arrow_right))) {
                    //                    navigation.pushTo(.findReservation)
                    navControl.push(TripsDestination.findReservation)
                }
                .accessibilityIdentifier("findReservationButton")
                .trackInteractionAnalytics(for: .onTap) {
                    TripsAnalytics.TripsGuestLandingPage.findReservationsCTA
                }
            }
            .multilineTextAlignment(.center)
            
            Spacer()
        }
        .background(.theme.background.base)
        .edgesIgnoringSafeArea(.top)
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsGuestLandingPage.screenViewed
        }
//        .transaction { transaction in
//            transaction.animation = nil
//        }
    }
}

extension LoggedOutScreen {
    
    struct Localizable {
        static var signedOutTripsTitle: LocalizedStringResource {
            .init(
                "signed_out_trips_title",
                defaultValue: "Have a Great Trip",
                table: "Logged Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Logged out screen message title"
            )
        }
        
        static var signInButton: LocalizedStringResource {
            .init(
                "sign_in_button",
                defaultValue: "Sign In",
                table: "Logged Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Sign In Button"
            )
        }
        
        static var signedOutTripsSubtitle: LocalizedStringResource {
            .init(
                "signed_out_trips_subtitle",
                defaultValue: "Join to save trips for easy access, Mobile Key, in-room dining and more.",
                table: "Logged Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Logged out screen message subtitle"
            )
        }
        
        static var findExistingReservationButton: LocalizedStringResource {
            .init(
                "find_existsing_reservation_button",
                defaultValue: "Find Existing Reservation",
                table: "Logged Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Existing Reservation button"
            )
        }
        
        static var joinMarriotButton: LocalizedStringResource {
            .init(
                "join_marriot_bonvoy_button",
                defaultValue: "Join Marriott Bonvoy",
                table: "Logged Out",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Join Marriott Bonvoy button"
            )
        }
    }
    
}

// Should be in Common?
enum LocalePreview: String {
    case english = "en_US"
    case chinese = "zh_CN"
    
    var locale: Locale {
        Locale(identifier: self.rawValue)
    }
}

struct LocalePreviewTrait: PreviewModifier {
    var localePreview: LocalePreview
    
    @State private var loadedFonts = false
    
    func body(content: Content, context: Void) -> some View {
        ZStack {
            if loadedFonts {
                content
                    .environment(\.locale, localePreview.locale)
            }
        }
        .task {
            Font.registerMarriottFonts()
            loadedFonts = true
        }
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    static var english: Self = .modifier(LocalePreviewTrait(localePreview: .english))
    static var chinese: Self = .modifier(LocalePreviewTrait(localePreview: .chinese))
}

#Preview {
    LoggedOutScreen()
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
