//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/28/25.
//

import SwiftUI
import CommonUI
import UXL

struct AmbassadorPersonalInfoScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    
    @State var preferredName: String
    @State var partnerName: String
    @State var industryCode: String
    @State var children: [AmbassadorPreferences.Child]
    @State var pets: [AmbassadorPreferences.Pet]
    
    @Binding var originalPreferredName: String
    @Binding var originalPartnerName: String
    @Binding var originalIndustryCode: String
    @Binding var originalChildren: [AmbassadorPreferences.Child]
    @Binding var originalPets: [AmbassadorPreferences.Pet]
    
    @State var submitted: Bool = false
    @State var showSaveAlert: Bool = false
    @State var preferredNameErrorMessage: String?
    @State var partnerNameErrorMessage: String?
    
    init(preferredName: Binding<String>, partnerName: Binding<String>, industryCode: Binding<String>, children: Binding<[AmbassadorPreferences.Child]>, pets: Binding<[AmbassadorPreferences.Pet]>) {
        self.preferredName = preferredName.wrappedValue
        self.partnerName = partnerName.wrappedValue
        self.industryCode = industryCode.wrappedValue
        self.children = children.wrappedValue
        self.pets = pets.wrappedValue
        self._originalPreferredName = preferredName
        self._originalPartnerName = partnerName
        self._originalIndustryCode = industryCode
        self._originalChildren = children
        self._originalPets = pets
    }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.ambassadorPersonalInfo, onDismiss: {
            onDismiss()
        }) {
            VStack(alignment: .leading, spacing: 0) {
                Text(Localizable.heading)
                    .padding(.vertical, with: .demiXLarge)
                    
                TextInput(Localizable.preferredName, text: $preferredName, errorMessage: preferredNameErrorMessage)
                
                LookupPickerInput(Localizable.industry, type: .industryOccupationList, selectedValue: $industryCode, pickerType: .table)
                
                TextInput(Localizable.partnerName, text: $partnerName, errorMessage: partnerNameErrorMessage)
                
                Text(Localizable.additionalInfo)
                    .textStyle(.overline)
                    .padding(.top, with: .demiXLarge)
                
                NavigationLink {
                    AmbassadorChildrenScreen(children: $children)
                } label: {
                    LinkListItem(headline: Localizable.children, secondary: childrenLabel)
                }
                NavigationLink {
                    AmbassadorPetsScreen(pets: $pets)
                } label: {
                    LinkListItem(headline: Localizable.pets, secondary: petsLabel, noDivider: true)
                }
            }
            .appMargin()
        }
        .onChange(of: preferredName) { oldValue, newValue in
            preferredNameErrorMessage = validateName(name: newValue)
        }
        .onChange(of: partnerName) { oldValue, newValue in
            partnerNameErrorMessage = validateName(name: newValue)
        }
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: submitted || preferredNameErrorMessage != nil || partnerNameErrorMessage != nil) {
            submit()
        }
        .hideBonvoyTabBar()
        .alert(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertTitle), isPresented: $showSaveAlert) {
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTAExit)) {
                dismiss()
            }
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTASave)) {
                if preferredNameErrorMessage == nil && partnerNameErrorMessage == nil {
                    submit()
                }
            }
        } message : {
            Text(AmbassadorPreferencesScreen.Localizable.saveAlertMessage)
        }
    }
    
    func onDismiss() -> Bool {
        if originalPreferredName != preferredName || originalPartnerName != partnerName || originalIndustryCode != industryCode || originalChildren != children || originalPets != pets {
            showSaveAlert = true
            return false
        }
        return true
    }
    
    func submit() {
        Task {
            submitted = true
            
            do {
                _ = try await loyaltyEnvironment.updateAmbassadorPersonalInfoPreferences(preferredName: preferredName.nilIfBlank(), parterName: partnerName.nilIfBlank(), industryCode: industryCode.nilIfBlank(), children: children, pets: pets)
                originalPreferredName = preferredName
                originalPartnerName = partnerName
                originalIndustryCode = industryCode
                originalChildren = children
                originalPets = pets
                dismiss()
            } catch LoyaltyError.updateError(let message) {
                showErrorMessage(message)
            } catch {
                showErrorMessage()
            }
        }
    }
    
    func showErrorMessage(_ message: String? = nil) {
        print("Error updating data: \(String(describing: message))")
        snackbar.show(message: message ?? LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    var childrenLabel: LocalizedStringResource? {
        self.children.map { $0.name }.joined(separator: ", ").localized
    }
    
    var petsLabel: LocalizedStringResource? {
        self.pets.compactMap { $0.name }.joined(separator: ", ").localized
    }
}

extension AmbassadorPersonalInfoScreen {
    struct Localizable {
        static var heading: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_heading",
                defaultValue: "Tell us a little bit about you and your family so we can improve your experience.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Heading"
            )
        }
        
        static var preferredName: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_preferred_name",
                defaultValue: "Preferred Name",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Preferred Name"
            )
        }
        
        static var industry: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_industry",
                defaultValue: "Industry/Occupation",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Industry"
            )
        }
        
        static var partnerName: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_partner_name",
                defaultValue: "Spouse or Partner's Name",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Partner Name"
            )
        }
        
        static var children: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_children",
                defaultValue: "Children",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Children"
            )
        }
        
        static var pets: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_pets",
                defaultValue: "Pets",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Pets"
            )
        }
        
        static var additionalInfo: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_additional_info",
                defaultValue: "Additional Info",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Additional Info"
            )
        }
    }
}

#Preview(traits: .loyalty) {
    @Previewable @State var preferredName: String = ""
    @Previewable @State var partnerName: String = ""
    @Previewable @State var industryCode: String = ""
    @Previewable @State var children: [AmbassadorPreferences.Child] = [
        AmbassadorPreferences.Child(name: "Kiddo 1", age: 5),
        AmbassadorPreferences.Child(name: "Kiddo 2", age: 10)
    ]
    @Previewable @State var pets: [AmbassadorPreferences.Pet] = [
        AmbassadorPreferences.Pet(name: "My Dog", typeCode: "DOG"),
        AmbassadorPreferences.Pet(name: "My Cat", typeCode: "CAT"),
    ]
    
    AmbassadorPersonalInfoScreen(
        preferredName: $preferredName,
        partnerName: $partnerName,
        industryCode: $industryCode,
        children: $children,
        pets: $pets
    )
}
