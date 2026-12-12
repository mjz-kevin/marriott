//
//  FoodAndBeverageScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import SwiftUI
import CommonUI

struct AmbassadorPreferencesScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @State var preferences: AmbassadorPreferences?
    
    var isLoaded: Bool { preferences != nil }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.ambassadorTitle) {
            VStack(alignment: .leading, spacing: 0) {
                Text(.Preferences.ambassadorDescription)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.bodySmall)
                    .padding(.vertical, with: .demiXLarge)
                    .accessibilityIdentifier("ambassadorSubtitle")
                
                if let prefs = preferences {
                    VStack {
                        NavigationLink {
                            ambassadorPersonalInfoScreen
                        } label: {
                            LinkListItem(headline: .Preferences.ambassadorPersonalInfo,
                                         secondary: prefs.secondaryLabelForPersonalInfo.localized
                            )
                        }
                        NavigationLink {
                            ambassadorServicePreferencesScreen
                        } label: {
                            LinkListItem(headline: .Preferences.ambassadorService,
                                         secondary: prefs.secondaryLabel(for: [.contactOptions, .contactTimeOptions]).localized
                            )
                        }
                        NavigationLink {
                            ambassadorExperienceScreen
                        } label: {
                            LinkListItem(headline: .Preferences.ambassadorExperiences,
                                         secondary: prefs.secondaryLabel(for: [.musicOptions, .sportsList, .otherEvents]).localized,
                                         noDivider: true
                            )
                        }
                    }
                } else {
                    LinkListItemSkeletonLoader()
                    HorizontalDivider()
                    LinkListItemSkeletonLoader()
                    HorizontalDivider()
                    LinkListItemSkeletonLoader()
                }
            }
            .appMargin()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .accessibilityIdentifier("ambassadorTitle")
        .task {
            do {
                preferences = try await loyaltyEnvironment.ambassadorPreferences()
            } catch {
                print("Error trying to refresh preferences...")
            }
        }
    }
    
    @ViewBuilder
    var ambassadorPersonalInfoScreen: some View {
        if let prefs = preferences {
            AmbassadorPersonalInfoScreen(
                preferredName: Binding(
                    get: {
                        prefs.preferredName ?? ""
                    },
                    set: { name in
                        preferences?.preferredName = name.nilIfBlank()
                    }
                ),
                partnerName: Binding(
                    get: {
                        prefs.partnerName ?? ""
                    },
                    set: { name in
                        preferences?.partnerName = name.nilIfBlank()
                    }
                ),
                industryCode: Binding(
                    get: {
                        prefs.lookupGroups.codes(for: .industryOccupationList, selectedCodes: prefs.selectedCodes).first ?? ""
                    },
                    set: { code in
                        let industryCodes = prefs.lookupGroups.codes(for: .industryOccupationList, selectedCodes: prefs.selectedCodes)
                        var selectedCodes = prefs.selectedCodes.filter { code in
                            !industryCodes.contains(code)
                        }
                        if !code.isEmpty {
                            selectedCodes.append(code)
                        }
                        preferences?.selectedCodes = selectedCodes
                    }),
                children: Binding(get: {
                    prefs.children
                }, set: { children in
                    preferences?.children = children
                }),
                pets: Binding(get: {
                    prefs.pets
                }, set: { pets in
                    preferences?.pets = pets
                })
            )
        }
    }
    
    @ViewBuilder
    var ambassadorServicePreferencesScreen: some View {
        if let prefs = preferences {
            AmbassadorServicePreferencesScreen(lookupGroups: prefs.lookupGroups, selectedCodes: Binding(get: {
                Set(prefs.selectedCodes)
            }, set: { codes in
                preferences?.selectedCodes = Array(codes)
            }), favoriteBusinessBrands: Binding(get: {
                Set(preferences?.favoriteBusinessBrands.compactMap { code in
                    BrandLogo(code: code)
                } ?? [])
            }, set: { brands in
                preferences?.favoriteBusinessBrands = brands.compactMap { logo in
                    logo.rawValue
                }
            }), favoriteLeisureBrands: Binding(get: {
                Set(preferences?.favoriteLeisureBrands.compactMap { code in
                    BrandLogo(code: code)
                } ?? [])
            }, set: { brands in
                preferences?.favoriteLeisureBrands = brands.compactMap { logo in
                    logo.rawValue
                }
            }))
        }
    }
    
    @ViewBuilder
    var ambassadorExperienceScreen: some View {
        if let prefs = preferences {
            AmbassadorExperiencesScreen(
                lookupGroups: prefs.lookupGroups, selectedCodes: Binding(get: {
                    Set(prefs.selectedCodes)
                }, set: { codes in
                    preferences?.selectedCodes = Array(codes)
                })
            )
        }
    }
    
    struct Localizable {
        static var saveAlertTitle: LocalizedStringResource {
            .init(
                "ambassador_experiences_save_alert_title",
                defaultValue: "Save Preferences?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Ambassador - Save Alert Title"
            )
        }
        
        static var saveAlertMessage: LocalizedStringResource {
            .init(
                "ambassador_experiences_save_alert_message",
                defaultValue: "Your preferences have not been saved.\nWould you like to exit anyway?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Ambassador - Save Alert Title"
            )
        }
        
        static var saveAlertCTASave: LocalizedStringResource {
            .init(
                "ambassador_experiences_save_alert_cta_save",
                defaultValue: "Save",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Ambassador - Save Alert CTA Save"
            )
        }
        
        static var saveAlertCTAExit: LocalizedStringResource {
            .init(
                "ambassador_experiences_save_alert_cta_exit",
                defaultValue: "Exit",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Ambassador - Save Alert Exit"
            )
        }
        static var nameValidationErrorCharacters: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_name_error_characters",
                defaultValue: "Only English letters, hyphens and spaces allowed",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Name Error - Characters"
            )
        }
        
        static var nameValidationErrorTooShort: LocalizedStringResource {
            .init(
                "preference_ambassador_personal_info_name_error_too_short",
                defaultValue: "Need a minimum of 2 characters",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Personal Info Name Error - Too Short"
            )
        }
    }
}

func validateName(name: String) -> String? {
    if name.count > 0 && name.wholeMatch(of: /[a-zA-Z .'-]+/) == nil {
        return String(localized: AmbassadorPreferencesScreen.Localizable.nameValidationErrorCharacters)
    } else if name.count == 1 || name.count > 25 {
        return String(localized: AmbassadorPreferencesScreen.Localizable.nameValidationErrorTooShort)
    } else {
        return nil
    }
}

extension AmbassadorPreferences {
    func secondaryLabel(for lookupTypes: [LookupType]) -> String {
        return lookupTypes.compactMap { type in
            let values = lookupGroups.first(where: { $0.id == type})?.lookupItems.filter { selectedCodes.contains($0.code) }.compactMap { item in
                item.label
            }.joined(separator: ", ")
            return values?.nilIfBlank()
        }.joined(separator: ", ")
    }
    
    var secondaryLabelForChildren: String {
        var labelComponents: [String] = []
        
        self.children.forEach { child in
            labelComponents.append(child.name)
        }
        
        return labelComponents.joined(separator: ", ")
    }
    
    var secondaryLabelForPersonalInfo: String {
        var labelComponents: [String] = []
        if let preferredName = self.preferredName {
            labelComponents.append(preferredName)
        }
        if let partnerName = self.partnerName {
            labelComponents.append(partnerName)
        }
        self.children.forEach { child in
            labelComponents.append(child.name)
        }
        self.pets.forEach { pet in
            if let name = pet.name {
                labelComponents.append(name)
            }
        }
        
        return labelComponents.joined(separator: ", ")
    }
}

#Preview("English", traits: .english, .loyalty) {
    NavigationStack {
        AmbassadorPreferencesScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}

#Preview("Chinese", traits: .chinese, .loyalty) {
    NavigationStack {
        AmbassadorPreferencesScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}
