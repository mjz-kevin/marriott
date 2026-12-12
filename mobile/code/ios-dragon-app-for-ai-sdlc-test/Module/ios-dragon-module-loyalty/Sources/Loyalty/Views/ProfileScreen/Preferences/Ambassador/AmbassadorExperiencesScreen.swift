//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/28/25.
//

import SwiftUI
import CommonUI

struct AmbassadorExperiencesScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    
    let lookupGroups: [LookupGroup]
    @State var selectedCodes: Set<String>
    @Binding var originalSelectedCodes: Set<String>
    @State var submitted: Bool = false
    @State var showSaveAlert: Bool = false
    
    init(lookupGroups: [LookupGroup], selectedCodes: Binding<Set<String>>) {
        self.lookupGroups = lookupGroups
        self.selectedCodes = selectedCodes.wrappedValue
        self._originalSelectedCodes = selectedCodes
    }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.ambassadorExperiences, onDismiss: {
            onDismiss()
        }) {
            VStack(alignment: .leading, spacing: 0){
                Text(Localizable.subtitle)
                
                Text(Localizable.sports)
                    .textStyle(.bodySmall)
                    .padding(.vertical, with: .demiXLarge)
                chipList(for: .sportsList)
                
                Text(Localizable.music)
                    .textStyle(.bodySmall)
                    .padding(.vertical, with: .demiXLarge)
                chipList(for: .musicOptions)
                
                Text(Localizable.events)
                    .textStyle(.bodySmall)
                    .padding(.vertical, with: .demiXLarge)
                chipList(for: .otherEvents)
                
            }
            .appMargin()

        }
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: submitted) {
            submit()
        }
        .hideBonvoyTabBar()
        .alert(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertTitle), isPresented: $showSaveAlert) {
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTAExit)) {
                dismiss()
            }
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTASave)) {
                submit()
            }
        } message : {
            Text(AmbassadorPreferencesScreen.Localizable.saveAlertMessage)
        }
    }
    
    func submit() {
        Task {
            submitted = true
            defer { submitted = false }
       
            let sportsCodes = lookupGroups.codes(for: .sportsList, selectedCodes: selectedCodes)
            let musicCodes = lookupGroups.codes(for: .musicOptions, selectedCodes: selectedCodes)
            let otherEventCodes = lookupGroups.codes(for: .otherEvents, selectedCodes: selectedCodes)
                
            do {
                _ = try await loyaltyEnvironment.updateAmbassadorExperiences(sportsCodes: sportsCodes, musicCodes: musicCodes, otherEventsCodes: otherEventCodes)
                originalSelectedCodes = selectedCodes
                dismiss()
            } catch LoyaltyError.updateError(let message) {
                showErrorMessage(message)
            } catch {
                showErrorMessage()
            }
        }
    }
    
    func onDismiss() -> Bool {
        if originalSelectedCodes != selectedCodes {
            showSaveAlert = true
            return false
        }
        return true
    }
    
    func showErrorMessage(_ message: String? = nil) {
        print("Error updating data: \(String(describing: message))")
        snackbar.show(message: message ?? LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
       
    @ViewBuilder
    func chipList(for type: LookupType) -> some View {
        FlowLayout(spacing: 8) {
            ForEach(lookupGroups.toFeatureValues(for: type)) { value in
                SmallSelectionChip(value: value, selected: Binding(get: {
                    selectedCodes.contains(value.code)
                }, set: { selected in
                    if selected {
                        selectedCodes.insert(value.code)
                    } else {
                        selectedCodes.remove(value.code)
                    }
                }))
            }
        }
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .contain)
    }
}

extension AmbassadorExperiencesScreen {
    struct Localizable {
        static var subtitle: LocalizedStringResource {
            .init(
                "preference_ambassador_experiences_subtitle",
                defaultValue: "What type of events do you enjoy?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Experiences Subtitle"
            )
        }
        
        static var sports: LocalizedStringResource {
            .init(
                "preference_ambassador_experiences_sports",
                defaultValue: "Sports",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Experiences Sports"
            )
        }
        
        static var music: LocalizedStringResource {
            .init(
                "preference_ambassador_experiences_music",
                defaultValue: "Music",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Experiences Music"
            )
        }
        
        static var events: LocalizedStringResource {
            .init(
                "preference_ambassador_experiences_events",
                defaultValue: "Other events",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Experiences Other Events"
            )
        }
    }
}

#Preview(traits: .english, .loyalty) {
    @Previewable @State var selectedCodes: Set<String> = Set([])
    AmbassadorExperiencesScreen(
        lookupGroups: [], selectedCodes: $selectedCodes
    )
}
