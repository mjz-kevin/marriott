//
//  PreferencesRadioSelectionScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//

import SwiftUI
import CommonUI

struct PreferencesRadioSelectionScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    
    let preference: PrefSelectionGroup
    var prefGroup: PreferenceFeatureGroup { preference.preference }
    var featureValues: [FeatureValue] {
        preference.lookupGroup.lookupItems.compactMap {
            FeatureValue(code: $0.code, label: $0.description ?? $0.label ?? "")
        }
    }
    var enableSubmit: Bool = true
    var onSelectionCodeUpdated: (String?) -> Void
    @State private var selectionCode: String?
    @State private var submitted: Bool = false
    
    init(
        preference: PrefSelectionGroup,
        enableSubmit: Bool = false,
        selectionCode: String? = nil,
        onSelectionCodeUpdated: @escaping (String?) -> Void
    ) {
        self.preference = preference
        self.enableSubmit = enableSubmit
        self.selectionCode = selectionCode
        self.onSelectionCodeUpdated = onSelectionCodeUpdated
    }
    
    init(
        preference: PrefSelectionGroup
    ) {
        self.preference = preference
        self.onSelectionCodeUpdated = { _ in }
    }
    
    var body: some View {
        TrackableScrollView(title: prefGroup.title) {
            VStack(alignment: .leading, space: .spaceXLarge) {
                Text(LocalizedStringResource("How interested are you in \(prefGroup.title)?", table: "Preferences", bundle: .atURL(Bundle.module.bundleURL)))
                    .textStyle(.bodyMedium)
                    .accessibilityIdentifier("gaugeInterestSubtitle")
                
                
                VStack(space: .spaceLarge) {
                    ForEach(featureValues) { value in
                        HStack {
                            RadioButton(tag: value.code, selection: $selectionCode, label: value.label)
                                .textStyle(.subtitleLarge)
                                .accessibilityIdentifier("selectionRadioButton")
                            Spacer()
                        }
                        .buttonStyle(.plain)
                        
                                                
                        if value != featureValues.last {
                            HorizontalDivider()
                        }
                    }
                }
                .frame(maxWidth: .infinity)
            }
            .appMargin()
            
        }
        .onChange(of: selectionCode) { oldValue, newValue in
            onSelectionCodeUpdated(selectionCode)
        }
        .modifierIf(enableSubmit) {
            $0.bottomActionOverlay(Localizable.saveButton, disabled: submitted) {
                Task {
                    submitted = true
                    defer { submitted = false }
               
                    
                    var selectionCodes: [String] = []
                    if let selectionCode = selectionCode {
                        selectionCodes.append(selectionCode)
                    }
                    
                    do {
                        _ = try await loyaltyEnvironment.updateCurrentFeature(featureGroup: preference.preference, lookupCodes: selectionCodes.sorted())
                        snackbar.show(message: LocalizedStringResource.Preferences.preferencesUpdateSuccessMessage.toString(),
                                      duration: .interactive,
                                      actions: [.dismiss])
                    } catch {
                        snackbar.show(message: error.localizedDescription,
                                      icon: Icon.system(type: .alert),
                                      style: .error,
                                      duration: .interactive,
                                      actions: [.dismiss])
                    }
                    
                    dismiss()
                }
            }
        }
        .hideBonvoyTabBar()
        .task {
            guard selectionCode == nil else { return }
            self.selectionCode = self.preference.selection.first?.code
        }
    }
}

extension PreferencesRadioSelectionScreen {
    
    struct Localizable {
        
        static var saveButton: LocalizedStringResource {
            .init(
                "preference_select_save_button",
                defaultValue: "Save",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Save button"
            )
        }
    }
}


#Preview("Golf Example", traits: .english, .loyalty) {
    NavigationStack {
        PreferencesRadioSelectionScreen(preference: .sample)
    }
    .tint(.primary)
}
