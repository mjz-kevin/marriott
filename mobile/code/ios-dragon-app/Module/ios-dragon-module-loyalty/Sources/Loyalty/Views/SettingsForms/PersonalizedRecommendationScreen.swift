//
//  PersonalizedRecommendationScreen.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/1/25.
//


//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/1/25.
//

import SwiftUI
import CommonUI

struct PersonalizedRecommendationScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var environment
    
    @State var toggleValue: Bool = false
    
    var body: some View {
        TrackableScrollView(title: Localizable.title) {
            HStack(alignment: .top, space: .spaceLarge) {
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(Localizable.title)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("personalizedTitle")
                    Text(Localizable.description)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("personalizedDescription")
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                Toggle("", isOn: $toggleValue)
                    .padding(.bottom, with: .demiXLarge)
                    .textStyle(.subtitleLarge)
                    .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
                    .labelsHidden()
                    .accessibilityIdentifier("personalizedToggle")
            }
            .foregroundStyle(.theme.text.default)
            .appMargin()
        }.task {
            if let userId = environment.guestInformation?.guestProfile.customerNumber {
                toggleValue = UserDefaults.standard.bool(forKey: "settingsPersonalizedRecommendation_\(userId)")
            } else {
                toggleValue = false
            }
        }.onChange(of: toggleValue) { _, newValue in
            if let userId = environment.guestInformation?.guestProfile.customerNumber {
                UserDefaults.standard.set(newValue, forKey: "settingsPersonalizedRecommendation_\(userId)")
            }
        }
    }
}

extension PersonalizedRecommendationScreen {
    
    struct Localizable {
        
        static var title: LocalizedStringResource {
            .init(
                "personalized_recommendation_title",
                defaultValue: "Personalized Recommendation",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management - Personalized Recommendation Title"
            )
        }
        
        static var description: LocalizedStringResource {
            .init(
                "personalized_recommendation_description",
                defaultValue: "Turn on to receive personalized recommendation.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management - Personalized Recommendation Description"
            )
        }
    }
}

#Preview {
    PersonalizedRecommendationScreen()
}
