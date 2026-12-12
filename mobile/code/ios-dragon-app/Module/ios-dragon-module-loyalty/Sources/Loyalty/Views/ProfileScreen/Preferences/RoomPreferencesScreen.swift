//
//  RoomPreferencesScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//
import SwiftUI
import CommonUI

struct RoomPreferencesScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.dismiss) var dismiss
 

    let roomOptionsPreferencesFeatureGroup: [PreferenceFeatureGroup] = [
        .accessibility, .roomLocation, .roomType
    ]
    let otherPreferencesFeatureGroup: [PreferenceFeatureGroup] = [
        .pillowType, .roomAmenities
    ]
    
    @State var roomPreferences: PreferenceEditorValues?
    @State var otherPreferences: PreferenceEditorValues?
    @State var extraTowelsLookupItem: LookupItem?
    @State var extraTowelsSelected: Bool = false
    @State var refrigeratorRequredLookupItem: LookupItem?
    @State var refrigeratorRequiredSelected: Bool = false
    @State var featherFreeRoomLookupItem: LookupItem?
    @State var featherFreeRoomSelected: Bool = false
    @State var accessibilityCode: String? = nil
    @State var roomLocationCode: String? = nil
    @State var roomTypeCode: String? = nil
    @State var initialRoomPreferencesCodes: [PreferenceFeatureGroup: String?] = [:]
    @State var selectedPreferencesCodes: [PreferenceFeatureGroup: String?] = [:]
    @State var selectedPreferencesLabels: [PreferenceFeatureGroup: String?] = [:]
    @State var ctaLoading: Bool = false
    
    var isLoaded: Bool { roomPreferences != nil }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.roomPreferencesTitle) {
            VStack(alignment: .leading, space: .spaceXLarge) {
                if roomPreferences == nil {
                    RoomPreferenceSkeleton()
                } else {
                    Text(.Preferences.roomPreferncesDescription)
                        .textStyle(.bodyExtraSmall)
                        .accessibilityIdentifier("roomPreferenceSubtitle")
                    HorizontalDivider()
                    roomOptionsView
                    otherPreferencesView
                }
            }
            .appMargin()
        }
        .foregroundStyle(.theme.text.default)
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .accessibilityIdentifier("roomPreferenceTitle")
        .bottomActionOverlay(.Preferences.preferenceSelectSaveButton, isLoading: ctaLoading) {
            savePreferences()
        }
        .hideBonvoyTabBar()
        .task {
            guard selectedPreferencesCodes == initialRoomPreferencesCodes else { return }
            
            do {
                try await loadData()
            } catch {
                print("Error trying to refresh preferences...")
            }
        }
    }
    
    func loadData() async throws {
        let additionalLovCodes = ["feather", "toiletry", "Pillow Types", "amenity"]
        
        let featureGroup = self.roomOptionsPreferencesFeatureGroup + self.otherPreferencesFeatureGroup
        let prefs = try await loyaltyEnvironment.currentFeatures(features: featureGroup, additionalLovCodes: additionalLovCodes)
        let roomPreferencesLabels = roomOptionsPreferencesFeatureGroup.map {
            $0.lookupLabel
        }
        let roomPreferencesCodes = roomOptionsPreferencesFeatureGroup.map {
            $0.lovCode
        }
        
        self.roomPreferences = PreferenceEditorValues(
            lookupGroups: prefs?.lookupGroups.filter {
                roomPreferencesLabels.contains($0.label)
            } ?? [],
            guestPreferences: prefs?.guestPreferences?.filter {
                roomPreferencesCodes.contains($0.code)
            } ?? [])
        
        // selected preferences (codes and labels)
        self.selectedPreferencesCodes = Dictionary<PreferenceFeatureGroup, String?>(uniqueKeysWithValues: roomOptionsPreferencesFeatureGroup.compactMap { featureGroup in
            guard let tuple = roomPreferences?.lookupGroupTuple(for: featureGroup) else { return nil }
            return (tuple.preference, tuple.selection.first?.code)
        })
        
        self.selectedPreferencesLabels = Dictionary<PreferenceFeatureGroup, String?>(uniqueKeysWithValues: roomOptionsPreferencesFeatureGroup.compactMap { featureGroup in
            guard let tuple = roomPreferences?.lookupGroupTuple(for: featureGroup) else { return nil }
            return (tuple.preference, tuple.selection.first?.description)
        })
        
        let otherPreferencesCodes = otherPreferencesFeatureGroup.map {
            $0.lookupLabel
        }
        let otherPreferences = PreferenceEditorValues(
            lookupGroups: prefs?.lookupGroups.filter {
                otherPreferencesCodes.contains($0.label)
            } ?? [],
            guestPreferences: prefs?.guestPreferences?.filter {
                otherPreferencesCodes.contains($0.code) || additionalLovCodes.contains($0.code)
            } ?? [])
        self.otherPreferences = otherPreferences
        
        let pillowTuple = otherPreferences.lookupGroupTuple(for: PreferenceFeatureGroup.pillowType)
        
        if let pillowTuple, let pillowCode = pillowTuple.selection.first?.code, let pillowLabel = pillowTuple.selection.first?.label {
            self.selectedPreferencesCodes[PreferenceFeatureGroup.pillowType] = pillowCode
            self.selectedPreferencesLabels[PreferenceFeatureGroup.pillowType] = pillowLabel
        }
        
        self.initialRoomPreferencesCodes = selectedPreferencesCodes
        
        // set correct state for check boxes / toggles
        let roomAmenities = otherPreferences.lookupGroups.first(where: { $0.label.description == PreferenceFeatureGroup.roomAmenities.lookupLabel })
        featherFreeRoomLookupItem = roomAmenities?.lookupItems.first(where: { $0.code == "B5" })
        featherFreeRoomSelected = otherPreferences.guestPreferences?.first(where: { $0.value == "B5"}) != nil
        
        extraTowelsLookupItem = roomAmenities?.lookupItems.first(where: { $0.code == "E6"})
        extraTowelsSelected = otherPreferences.guestPreferences?.first(where: { $0.value == "E6"}) != nil
        
        refrigeratorRequredLookupItem = roomAmenities?.lookupItems.first(where: { $0.code == "R4"})
        refrigeratorRequiredSelected = otherPreferences.guestPreferences?.first(where: { $0.value == "R4"}) != nil
    }
        
    @ViewBuilder
    var roomOptionsView: some View {
        VStack(alignment: .leading) {
            Text(.Preferences.editRoomPreferencesRoomOptionsSectionTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .accessibilityIdentifier("roomOptionsTitle")
            
            if let featherFreeRoomLookupItem, let description = featherFreeRoomLookupItem.description {
                HStack(alignment: .center, space: .spaceLarge) {
                    Image.icon(.hospitality(type: .feather_free))
                        .accessibilityIdentifier("featherFreeIcon")
                    Toggle(description, isOn: $featherFreeRoomSelected)
                        .textStyle(.subtitleLarge)
                        .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
                        .accessibilityIdentifier("featherFreeSwitch")
                }
                .padding(.vertical, with: .demiXLarge)
                HorizontalDivider()
            }
            
            ForEach(roomOptionsPreferencesFeatureGroup, id: \.self) { item in
                if let roomPreferences, let prefSelectionGroup = roomPreferences.lookupGroupTuple(for: item) {
                    roomPreferencesNavigationLink(preferenceFeatureGroup: item, prefSelectionGroup: prefSelectionGroup)
                }
            }
        }
    }
    
    @ViewBuilder
    func roomPreferencesNavigationLink(preferenceFeatureGroup: PreferenceFeatureGroup, prefSelectionGroup: PrefSelectionGroup) -> some View {
        NavigationLink(destination: PreferencesRadioSelectionScreen(
            preference: prefSelectionGroup,
            enableSubmit: false,
            selectionCode: selectedPreferencesCodes[preferenceFeatureGroup] ?? nil,
            onSelectionCodeUpdated: { newValue in
                selectedPreferencesCodes[preferenceFeatureGroup] = newValue
                selectedPreferencesLabels[preferenceFeatureGroup] = prefSelectionGroup.lookupGroup.lookupItems.first(where: { $0.code == newValue})?.label
            })) {
                LinkListItem(headline: "\(preferenceFeatureGroup.title)",
                             secondary: selectedPreferencesLabels[preferenceFeatureGroup]??.localized ?? .Preferences.roomPreferncesNoPreference,
                             noDivider: preferenceFeatureGroup.isDividerHidden)
                .multilineTextAlignment(.leading)
            }
            .accessibilityIdentifier("\(preferenceFeatureGroup)Label")
    }
    
    @ViewBuilder
    var otherPreferencesView: some View {
        VStack(alignment: .leading) {
            Text(.Preferences.editRoomPreferencesOtherPreferencesSectionTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .accessibilityIdentifier("otherPreferenceText")
            if let extraTowelsLookupItem, let description = extraTowelsLookupItem.description {
                RoomPreferenceCheckbox(label: description, isChecked: $extraTowelsSelected, icon: .hospitality(type: .extra_towels))
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("extraTowelsCheckBox")
                HorizontalDivider()
            }
            if let refrigeratorRequredLookupItem, let description = refrigeratorRequredLookupItem.description {
                RoomPreferenceCheckbox(label: description, isChecked: $refrigeratorRequiredSelected, icon: .hospitality(type: .kitchen))
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("kitchenCheckBox")
            }
            if let pillowTuple = otherPreferences?.lookupGroupTuple(for: PreferenceFeatureGroup.pillowType) {
                HorizontalDivider()
                roomPreferencesNavigationLink(preferenceFeatureGroup: PreferenceFeatureGroup.pillowType, prefSelectionGroup: pillowTuple)
            }
        }
    }
    
    func savePreferences() {
        ctaLoading = true
        // feather free room and extra feather pillow cannot be selected together
        if featherFreeRoomSelected && selectedPreferencesCodes.values.contains("V9") {
            snackbar.show(message: LocalizedStringResource.Preferences.roomPreferncesFeatherWarning.toString(),
                          icon: Icon.system(type: .alert),
                          style: .error,
                          duration: .interactive,
                          actions: [.dismiss])
            ctaLoading = false
            return
        }
        Task {
            defer {
                ctaLoading = false
            }
            var lookupCodes: [String] = []
            if featherFreeRoomSelected, let featherFreeRoomLookupItem {
                lookupCodes.append(featherFreeRoomLookupItem.code)
            }
            if extraTowelsSelected, let extraTowelsLookupItem {
                lookupCodes.append(extraTowelsLookupItem.code)
            }
            if refrigeratorRequiredSelected, let refrigeratorRequredLookupItem {
                lookupCodes.append(refrigeratorRequredLookupItem.code)
            }
            selectedPreferencesCodes.values.forEach { code in
                if code != nil {
                    lookupCodes.append(code!)
                }
            }
            
            do {
                try await loyaltyEnvironment.updateRoomPreferences(lookupCodes: lookupCodes)
                snackbar.show(message: LocalizedStringResource.Preferences.preferencesUpdateSuccessMessage.toString(),
                              duration: .interactive,
                              actions: [.dismiss])
                dismiss()
            } catch let error as UXLError {
                if case .httpError(_, let errorMessage) = error, let errorMessage = errorMessage {
                    snackbar.show(message: errorMessage,
                                  icon: Icon.system(type: .alert),
                                  style: .error,
                                  duration: .interactive,
                                  actions: [.dismiss])
                } else {
                    snackbar.show(
                        message: LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                        icon: Icon.system(type: .alert),
                        style: .error,
                        duration: .interactive,
                        actions: [.dismiss])
                }
            } catch {
                snackbar.show(message: LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                              icon: Icon.system(type: .alert),
                              style: .error,
                              duration: .interactive,
                              actions: [.dismiss])
            }
        }
    }
}

struct RoomPreferenceSkeleton: View {
    var body: some View {
        VStack(alignment: .leading) {
            SkeletonText(size: .small, length: .half)
                .padding(.top, with: .spaceMedium)
                .padding(.bottom, 10)
            SkeletonText(size: .large, length: .full)
            HorizontalDivider()
            
            Text(.Preferences.editRoomPreferencesRoomOptionsSectionTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .accessibilityIdentifier("roomOptionsTitle")
            LinkListSkeletonLoader(headline: .Preferences.roomPreferncesSkeletonAccessiblity)
            HorizontalDivider()
            LinkListSkeletonLoader(headline: .Preferences.roomPreferncesSkeletonRoomLocation)
            HorizontalDivider()
            LinkListSkeletonLoader(headline: .Preferences.roomPreferncesSkeletonRoomType)
            
            Text(.Preferences.editRoomPreferencesOtherPreferencesSectionTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .accessibilityIdentifier("otherOptionsTitle")
                .padding(.vertical, with: .spaceLarge)
            SkeletonText(size: .large, length: .full)
                .padding(.top, with: .spaceLarge)
                .padding(.bottom, with: .spaceDemiLarge)
            SkeletonText(size: .large, length: .full)
            LinkListSkeletonLoader(headline: .Preferences.roomPreferncesSkeletonPillowType)
        }
    }
}

struct LinkListSkeletonLoader: View {
    var headline: LocalizedStringResource
    var showSecondarySkeletonLoader: Bool = true
    
    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                VStack(alignment: .leading, space: .spaceSmall) {
                    HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                        Text(headline)
                            .textStyle(.subtitleLarge)
                            .accessibilityIdentifier("listHeadline")
                        Spacer()
                    }
                    .padding(0)
                    if showSecondarySkeletonLoader {
                        SkeletonText(size: .medium, length: .half)
                            .accessibilityIdentifier("listSecondaryText")
                    }
                }
                .padding(0)
            }
            .frame(maxWidth: .infinity)
            .overlay(alignment: .topTrailing) {
                Image(icon: .system(type: .arrow_right))
                    .resizable()
                    .frame(width: 24, height: 24)
            }
            .foregroundStyle(.theme.text.default)
            .padding(.vertical, with: .spaceLarge)
            .background { Color.clear }
        }
    }
}

struct RoomPreferenceCheckbox: View {
    var label: String
    @Binding var isChecked: Bool
    var icon: Icon
    
    var body: some View {
        HStack(alignment: .center, space: .spaceLarge) {
            Image.icon(icon)
                .accessibilityIdentifier("checkboxIcon")
            Text(label)
                .textStyle(.subtitleLarge)
                .accessibilityIdentifier("checkboxLabel")
            Spacer()
            Checkbox(isChecked: $isChecked)
        }
        .padding(.vertical, with: .demiXLarge)
    }
}

#Preview("RoomPreferencesScreen", traits: .english, .loyalty) {
    NavigationStack {
        RoomPreferencesScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}

#Preview("RoomPreferencesSkeleton", traits: .english, .loyalty) {
    NavigationStack {
        RoomPreferenceSkeleton()
    }
}

#Preview("RoomPreferencesScreen - Chinese", traits: .chinese, .loyalty) {
    NavigationStack {
        RoomPreferencesScreen()
            .navigationDestination(PrefSelectionGroup.self)
    }
}

