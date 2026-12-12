//
//  FolioDeliveryPreferenceScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//
import SwiftUI
import CommonUI

struct FolioDeliveryPreferenceScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    
    let preferenceFeatureGroup: PreferenceFeatureGroup = .folio
    
    @State var preferences: PreferenceEditorValues?
    @State var selectionCode: String?
    @State var submitted: Bool = false
    
    var body: some View {
        TrackableScrollView(title: .Preferences.folioDeliveryPreferenceTitle) {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.Preferences.folioDeliveryDescription)
                    .textStyle(.bodyMedium)
                    .accessibilityIdentifier("folioDeliverySubtitle")
                
                if let lookupItems = preferences?.lookupGroups.first?.lookupItems {
                    ForEach(lookupItems.indices, id: \.self) { index in
                        HStack {
                            RadioButton(tag: lookupItems[index].code, selection: $selectionCode, label: lookupItems[index].description ?? lookupItems[index].label ?? "")
                                .textStyle(.subtitleLarge)
                                .accessibilityIdentifier("selectionRadioButton")
                            Spacer()
                        }
                        if index < lookupItems.count - 1 {
                            HorizontalDivider()
                        }
                    }
                } else {
                    SkeletonText(size: .large, length: .half)
                    HorizontalDivider()
                    SkeletonText(size: .large, length: .half)
                    HorizontalDivider()
                    SkeletonText(size: .large, length: .half)
                }
            }
            .buttonStyle(.plain)
            .frame(maxWidth: .infinity)
            .appMargin()
        }
        .accessibilityIdentifier("folioDeliveryTitle")
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: submitted) {
            Task {
                submitted = true
                defer { submitted = false }
           
                var selectionCodes: [String] = []
                if let selectionCode = selectionCode {
                    selectionCodes.append(selectionCode)
                }
                
                do {
                    _ = try await loyaltyEnvironment.updateCurrentFeature(featureGroup: .folio, lookupCodes: selectionCodes)
                } catch {
                    print("What the hell: \(error.localizedDescription)")
                }
                
                dismiss()
            }
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .task {
            do {
                let prefs = try await loyaltyEnvironment.currentFeatures(features: [self.preferenceFeatureGroup])
                
                self.preferences = prefs
                self.selectionCode = prefs?.guestPreferences?.first?.value
                
                
            } catch {
                print("Error trying to refresh preferences...")
            }
        }
    }
}

#Preview("Folio Delivery", traits: .english, .loyalty) {
    NavigationStack {
        FolioDeliveryPreferenceScreen()
    }
}

#Preview("Folio Delivery - Chinese", traits: .chinese, .loyalty) {
    NavigationStack {
        FolioDeliveryPreferenceScreen()
    }
}
