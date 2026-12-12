//
//  FoodAndBeverageScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import SwiftUI
import CommonUI

struct FoodAndBeverageScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    let taskId = UUID()
    
    let preferencesFeatureGroup: [PreferenceFeatureGroup] = [
        .food, .dietary, .beverage, .alcoholicBeverages
    ]
    
    @State var preferences: PreferenceEditorValues?
    
    var isLoaded: Bool { preferences != nil }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.preferencesFoodAndBeverage) {
            VStack(alignment: .leading, space: .spaceXLarge) {
                Text(Localizable.prefDescription)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.bodyMedium)
                    .accessibilityIdentifier("foodAndBeverageSubtitle")
                
                VStack {
                    ForEach(preferencesFeatureGroup, id: \.self) { item in
                        if let preferences {
                            let prefGroup = preferences.lookupGroupTuple(for: item)
                            let secondaryLabel = preferences.secondaryLabel(for: item)
                            
                            NavigationLink(value: prefGroup) {
                                LinkListItem(headline: "\(item.title)",
                                             secondary: secondaryLabel.localized,
                                             noDivider: item.isDividerHidden)
                            }
                            .accessibilityIdentifier("\(item)Label")
                        } else {
                            LinkListItemSkeletonLoader(headline: item.title, noDivider: item.isDividerHidden)
                        }
                    }
                }
            }
            .appMargin()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .accessibilityIdentifier("foodAndBeverageTitle")
        .task(id: taskId) {
            do {
                let featureGroup = self.preferencesFeatureGroup
                let prefs = try await loyaltyEnvironment.currentFeatures(features:          featureGroup)
                
                self.preferences = prefs
            } catch {
                print("Error trying to refresh preferences...")
            }
        }
        
    }
    
    struct Localizable {
        
        static var prefDescription: LocalizedStringResource {
            .init(
                "food_and_beverages_description",
                defaultValue: "Please indicate your food and beverage preferences.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Food and Beverage - Description"
            )
        }
    }
}

#Preview("FoodAndBeverageScreen", traits: .english, .loyalty) {
    NavigationStack {
        FoodAndBeverageScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}

#Preview("FoodAndBeverageScreen - Chinese", traits: .chinese, .loyalty) {
    NavigationStack {
        FoodAndBeverageScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}
