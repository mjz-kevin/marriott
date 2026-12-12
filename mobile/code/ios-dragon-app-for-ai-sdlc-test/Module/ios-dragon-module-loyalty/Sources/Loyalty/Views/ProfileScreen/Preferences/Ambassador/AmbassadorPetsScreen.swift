//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/28/25.
//

import SwiftUI
import CommonUI
import UXL

struct AmbassadorPetsScreen: View {
    @Environment(\.dismiss) var dismiss
    @Binding var originalPets: [AmbassadorPreferences.Pet]
    @State var pet1: AmbassadorPreferences.Pet
    @State var pet2: AmbassadorPreferences.Pet
    @State var pet1NameValid: Bool = true
    @State var pet2NameValid: Bool = true
    
    init(pets: Binding<[AmbassadorPreferences.Pet]>) {
        self.pet1 = pets.wrappedValue[safe: 0] ?? AmbassadorPreferences.Pet()
        self.pet2 = pets.wrappedValue[safe: 1] ?? AmbassadorPreferences.Pet()
        self._originalPets = pets
    }
    
    var body: some View {
        TrackableScrollView(title: AmbassadorPersonalInfoScreen.Localizable.pets) {
            VStack(alignment: .leading, spacing: 0) {
                Text(Localizable.heading)
                .padding(.vertical, with: .demiXLarge)
            
                AmbassadorPetItem(index: 1, pet: $pet1)
                AmbassadorPetItem(index: 2, pet: $pet2)
            }
            .appMargin()
        }
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: !pet1NameValid || !pet2NameValid) {
            originalPets = [pet1, pet2]
            dismiss()
        }
        .hideBonvoyTabBar()
        .onChange(of: pet1) { oldValue, newValue in
            pet1NameValid = newValue.name?.nilIfEmpty() != nil && validateName(name: newValue.name!) == nil
        }
        .onChange(of: pet2) { oldValue, newValue in
            pet2NameValid = newValue.name?.nilIfEmpty() != nil && validateName(name: newValue.name!) == nil
        }
    }
}

struct AmbassadorPetItem: View {
    var index: Int
    var pet: Binding<AmbassadorPreferences.Pet>
    @State var errorMessage: String? = nil
    
    var body: some View {
        VStack(spacing: 0) {
            TextInput(AmbassadorPetsScreen.Localizable.nameLabel(number: index), text: Binding(get: {
                pet.wrappedValue.name ?? ""
            }, set: { name in
                pet.wrappedValue.name = name.nilIfBlank()
                errorMessage = validateName(name: name)
            }), errorMessage: errorMessage)
            
            LookupPickerInput(AmbassadorPetsScreen.Localizable.pickerPlaceholder, type: .petTypeList, selectedValue: Binding(get: {
                pet.wrappedValue.typeCode ?? ""
            }, set: { type in
                pet.wrappedValue.typeCode = type
            }), pickerType: .table, label: AmbassadorPetsScreen.Localizable.typeLabel(number: index), showEmptySelection: true)
            
            LookupPickerInput(AmbassadorPetsScreen.Localizable.pickerPlaceholder, type: .petOptionsList, selectedValue: Binding(get: {
                pet.wrappedValue.travelWithOwnerCode ?? ""
            }, set: { type in
                pet.wrappedValue.travelWithOwnerCode = type
            }), pickerType: .table, label: AmbassadorPetsScreen.Localizable.travelLabel, showEmptySelection: true)
            .padding(.bottom, with: .demiXLarge)
        }
    }
}

extension AmbassadorPetsScreen {
    struct Localizable {
        static var heading: LocalizedStringResource {
            .init(
                "preference_ambassador_pets_heading",
                defaultValue: "Tell us about your pets.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Heading"
            )
        }
        
        static func nameLabel(number: Int) -> LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_pet_name_label",
                defaultValue: "Pet \(number) Name",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Pet Name"
            )
        }
        
        static func typeLabel(number: Int) -> LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_pet_type_label",
                defaultValue: "Pet \(number) Type",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Pet Type"
            )
        }
        
        static var travelLabel: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_pet_travel_label",
                defaultValue: "Travels With You?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Pet Travel"
            )
        }
        
        static var pickerPlaceholder: LocalizedStringResource {
            .init(
                "preference_ambassador_pets_pickerPlaceholder",
                defaultValue: "Select",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Picker Placeholder"
            )
        }
    }
}

#Preview(traits: .loyalty) {
    @Previewable @State var pets: [AmbassadorPreferences.Pet] = [
        AmbassadorPreferences.Pet(name: "My Dog", typeCode: "DOG"),
        AmbassadorPreferences.Pet(name: "My Cat")
    ]
    AmbassadorPetsScreen(pets: $pets)
}
