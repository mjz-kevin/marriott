//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/28/25.
//

import SwiftUI
import CommonUI
import UXL

struct AmbassadorChildrenScreen: View {
    @Environment(\.dismiss) var dismiss
    @Binding var originalChildren: [AmbassadorPreferences.Child]
    @State var children: [AmbassadorPreferences.Child]
    @State var childrenNamesValid: Bool = true
    
    init(children: Binding<[AmbassadorPreferences.Child]>) {
        self.children = children.wrappedValue
        self._originalChildren = children
    }
    
    var body: some View {
        TrackableScrollView(title: AmbassadorPersonalInfoScreen.Localizable.children) {
            VStack(alignment: .leading, spacing: 0) {
                Text(Localizable.heading)
                    .padding(.vertical, with: .demiXLarge)
                
                ForEach(0...children.count, id: \.self) { index in
                    AmbassadorChildItem(index: index, child: Binding(get: {
                        if index < children.count {
                            children[index]
                        } else {
                            AmbassadorPreferences.Child(name: "")
                        }
                    }, set: { child in
                        if index < children.count {
                            children[index] = child
                        } else if children.count < 6 && !child.name.isBlank() {
                            children.append(child)
                        }
                        let children = trimFromValidStart(in: children)
                        self.children = children
                        childrenNamesValid = children.allSatisfy {
                            validateName(name: $0.name) == nil
                        }
                    }))
                }
            }
            .appMargin()
        }
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: !childrenNamesValid) {
            originalChildren = children.filter { !$0.name.isBlank() && validateName(name: $0.name) == nil }
            dismiss()
        }
        .hideBonvoyTabBar()
    }
    
    func trimFromValidStart(in array: [AmbassadorPreferences.Child]) -> [AmbassadorPreferences.Child] {
        guard let index = array.enumerated().first(where: { idx, el in
            !el.name.isEmpty && array.dropFirst(idx + 1).allSatisfy { $0.name.isEmpty }
            })?.offset else {
                return array
            }
            return Array(array[...index])
    }
}

struct AmbassadorChildItem: View {
    var index: Int
    var child: Binding<AmbassadorPreferences.Child>
    @State var errorMessage: String? = nil
    
    var body: some View {
        VStack(spacing: 0) {
            TextInput(AmbassadorChildrenScreen.Localizable.nameLabel(number: index + 1), text: child.name, errorMessage: errorMessage)
            PickerInput(AmbassadorChildrenScreen.Localizable.pickerPlaceholder, value: Binding(get: {
                if let age = child.wrappedValue.age {
                    String(age)
                } else {
                    ""
                }
            }, set: { age in
                child.age.wrappedValue = Int(age)
            }), options: pickerInputRange, optionSelectionType: .keyboard, label: AmbassadorChildrenScreen.Localizable.ageLabel(number: index + 1))
            .padding(.bottom, with: .demiXLarge)
        }
        .onChange(of: child.name.wrappedValue) { oldValue, newValue in
            errorMessage = validateName(name: newValue)
        }
    }
    
    var pickerInputRange: [PickerData] {
        [PickerData(key: "", label: String(localized: AmbassadorChildrenScreen.Localizable.pickerPlaceholder))] + (1...99).map { PickerData(key: String($0), label: String($0) )}
    }
}

extension AmbassadorChildrenScreen {
    struct Localizable {
        static var heading: LocalizedStringResource {
            .init(
                "preference_ambassador_children_heading",
                defaultValue: "We respect your privacy and will only use this information to better assist you and your family.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Heading"
            )
        }
        
        static func nameLabel(number: Int) -> LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_child_name_label",
                defaultValue: "Child \(number) Name",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Child Name"
            )
        }
        
        static func ageLabel(number: Int) -> LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_child_age_label",
                defaultValue: "Child \(number) Age",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Child Age"
            )
        }
        
        static var pickerPlaceholder: LocalizedStringResource {
            .init(
                "preference_ambassador_children_picker_placeholder",
                defaultValue: "Select",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Picker Placeholder"
            )
        }
    }
}

#Preview {
    @Previewable @State var children: [AmbassadorPreferences.Child] = [
        AmbassadorPreferences.Child(name: "Kiddo 1", age: 5),
        AmbassadorPreferences.Child(name: "Kiddo 2", age: 10)
    ]
    AmbassadorChildrenScreen(children: $children)
}
