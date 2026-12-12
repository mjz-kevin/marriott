//
//  InterestsAndPassionsScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/22/24.
//

import SwiftUI
import CommonUI
import UXL


enum PreferenceSelectionType {
    case single
    case multiple
}

protocol PreferenceListItem {
    var label: LocalizedStringResource { get }
    var types: [UXLGraph.LookupType] { get }
    
    var selectionType: PreferenceSelectionType { get }
    
    static var allTypes: [UXLGraph.LookupType] { get }
}




struct InterestsAndPassionsScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    let taskId = UUID()
    
    let preferencesFeatureGroup: [PreferenceFeatureGroup] = [ .spa, .golf, .activities, .fitness ]
    
    @State var preferences: PreferenceEditorValues?
    
    var isLoaded: Bool { preferences != nil }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.preferencesInterestsAndPassions) {
            VStack(alignment: .leading, space: .spaceXLarge) {
                
                Text(LocalizedStringResource("Tell us about your interests and passions",
                                             table: "Preferences",
                                             bundle: .atURL(Bundle.module.bundleURL)))
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.bodyMedium)
                    .accessibilityIdentifier("interestsSubtitle")
                
                    
                VStack {
                    ForEach(preferencesFeatureGroup, id: \.self) { item in
                        if let preferences {
                            NavigationLink(value: preferences.lookupGroupTuple(for: item)) {
                                LinkListItem(headline: "\(item.title)",
                                             secondary: preferences.secondaryLabel(for: item).localized,
                                             noDivider: item.isDividerHidden)
                                .multilineTextAlignment(.leading)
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
        .task(id: taskId) {
            do {
                let featureGroup = self.preferencesFeatureGroup
                let prefs = try await loyaltyEnvironment.currentFeatures(features: featureGroup)
                
                self.preferences = prefs
            } catch {
                print("Error trying to refresh preferences...")
            }
        }
        .hideBonvoyTabBar()
        .accessibilityIdentifier("interestsTitle")
        
    }
    

    
}




struct RadioButtonSelectionScreen: View {
    @Environment(\.colorTheme) var colorTheme
    
    var title: String
    var headlineDescription: String
    
    var body: some View {
        
        VStack {
            
        }
        .navigationTitle(Text(title))
        .accessibilityIdentifier("\(title)SelectionTitle")
    }
}



extension String {
    var localized: LocalizedStringResource {
        LocalizedStringResource(stringLiteral: self)
    }
}

#Preview("Interests and Passions Prefs", traits: .english, .loyalty) {
    NavigationStack {
        InterestsAndPassionsScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
    
}

