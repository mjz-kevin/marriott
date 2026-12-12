//
//  RoomPreferencesView.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/29.
//

import SwiftUI
import CommonUI
import CommonData

struct RoomPreferencesView: View {
    @Environment(DataStore.self) private var dataStore
    @Environment(BookingState.self) private var bookingState
    @Environment(\.navControl) private var navigation
    @Environment(\.snackbar) private var snackbar
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.analytics) private var analytics

    let searchCriteria: SearchCriteria

    @State private var selection = RoomPreferenceSelection()
    @State private var isLoading = false
    @State private var hasChanges = false
    @State private var availablePreferences: [RoomPreference] = []
    @State private var dynamicPreferencesByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]] = [:]
    @State private var housekeepingType: HousekeepingType?

    private var numberOfRooms: Int {
        searchCriteria.roomsAndGuests.roomsCount
    }

    private var isMaxHotel: Bool {
        bookingState.currentProperty?.isMaxHotel ?? false
    }

    private var numberOfNights: Int {
        guard let checkIn = searchCriteria.checkInDate,
              let checkOut = searchCriteria.checkOutDate else {
            return 0
        }
        return Calendar.current.dateComponents([.day], from: checkIn, to: checkOut).day ?? 0
    }

    private var preferencesGroupedByCategory: [RoomPreferenceCategory: [RoomPreference]] {
        Dictionary(grouping: availablePreferences, by: { $0.category })
    }

    private var sortedCategories: [RoomPreferenceCategory] {
        // Combine hardcoded and dynamic categories
        let hardcodedCategories = Set(preferencesGroupedByCategory.keys)
        let dynamicCategories = Set(dynamicPreferencesByCategory.keys)
        let allCategories = hardcodedCategories.union(dynamicCategories)

        return allCategories
            .filter { $0.isVisible }
            .sorted {
                $0.displayOrder < $1.displayOrder
            }
    }

    private var currentRoomIndex: Int {
        // In "All Rooms" mode, use 1 as representative (methods will check all rooms)
        selection.applyToAllRooms ? 1 : selection.selectedRoomIndex
    }

    private func showsShortStayMessage(type: HousekeepingType) -> Bool {
        // Short stay if 1 night OR if 2 nights & every other day frequency
        return numberOfNights == 1 ||
               (numberOfNights == 2 && type == .planAEveryOtherDay)
    }

    var body: some View {
        VStack(spacing: 0) {
            TrackableScrollView(title: .ReviewReservation.preferencesRoomPreferences) {
                VStack(alignment: .leading, space: .spaceLarge) {
                    // Subtitle
                    Text(.preferencesSubtile)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                        .padding(.horizontal, .spaceRole.appMargin)

                    // Room tabs for multi-room bookings
                    if numberOfRooms > 1 {
                        roomTabsSection
                        HorizontalDivider()
                            .padding(.top, -.space.large)
                    }

                    // Housekeeping section
                    if let housekeepingType = housekeepingType {
                        housekeepingSection(type: housekeepingType)
                            .padding(.horizontal, .spaceRole.appMargin)
                    }

                    // Preference categories
                    ForEach(sortedCategories, id: \.self) { category in
                        if category.isDynamic {
                            // Dynamic category with picker
                            if let dynamicPreferences = dynamicPreferencesByCategory[category] {
                                dynamicPreferenceCategorySection(category: category, preferences: dynamicPreferences)
                                    .padding(.horizontal, .spaceRole.appMargin)
                            }
                        } else {
                            // Hardcoded category with checkboxes/toggles
                            if let preferences = preferencesGroupedByCategory[category] {
                                preferenceCategorySection(category: category, preferences: preferences)
                                    .padding(.horizontal, .spaceRole.appMargin)
                            }
                        }
                    }
                }
                .padding(.vertical, .space.large)
            }

            // Bottom save button
            VStack(spacing: 0) {
                HorizontalDivider()
                PrimaryButton(.save, isLoading: isLoading) {
                    savePreferences()
                }
                .disabled(!hasChanges)
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.top, .space.large)
            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
        }
        .foregroundStyle(.theme.text.default)
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .onFirstTask {
            loadPreferences()
        }
    }

    // MARK: - Room Tabs

    private var roomTabsSection: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: .space.medium) {
                roomTabButton(
                    label: .preferencesAllRooms,
                    isSelected: selection.applyToAllRooms,
                    onClick: {
                        var updatedSelection = selection
                        if updatedSelection.applyToAllRooms {
                            // If already in All Rooms mode, switch back to last selected room
                            updatedSelection.applyToAllRooms = false
                            updatedSelection.selectedRoomIndex = updatedSelection.lastSelectedRoomIndex
                        } else {
                            // Switch to All Rooms mode
                            updatedSelection.lastSelectedRoomIndex = updatedSelection.selectedRoomIndex  // Remember current room
                            updatedSelection.applyToAllRooms = true
                            updatedSelection.selectedRoomIndex = 0
                        }
                        selection = updatedSelection
                        hasChanges = true
                    })

                ForEach(1...numberOfRooms, id: \.self) { roomNumber in
                    roomTabButton(
                        label: .room(String(roomNumber)),
                        isSelected: selection.selectedRoomIndex == roomNumber && !selection.applyToAllRooms,
                        onClick: {
                            var updatedSelection = selection
                            updatedSelection.selectedRoomIndex = roomNumber
                            updatedSelection.lastSelectedRoomIndex = roomNumber
                            updatedSelection.applyToAllRooms = false
                            selection = updatedSelection
                            hasChanges = true
                        }
                    )
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
    }

    private func roomTabButton(
        label: LocalizedStringResource,
        isSelected: Bool,
        onClick: @escaping () -> Void
    ) -> some View {
        return Button {
            onClick()
        } label: {
            HStack(spacing: .space.small) {
                if isSelected {
                    Image.icon(.system(type: .check), size: .small)
                        .foregroundStyle(.theme.text.defaultReverse)
                }

                Text(label)
                    .textStyle(.buttonSmall)
                    .foregroundStyle(isSelected ? .theme.text.defaultReverse : .theme.text.default)
            }
            .padding(.horizontal, .space.large)
            .padding(.vertical, 10)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.circle)
                    .fill(isSelected ? .theme.background.action : .theme.background.content)
            }
            .shadow(type: .shadow04)
            .padding(.vertical, with: .spaceLarge)
        }
    }

    // MARK: - Housekeeping Section

    private func housekeepingSection(type: HousekeepingType) -> some View {
        let isPlanA = (type == .planADaily || type == .planAEveryOtherDay)
        let roomNumber = currentRoomIndex

        // For "All Rooms", show selected if ALL rooms have same choice
        let currentSelection: Bool? = {
            if selection.applyToAllRooms {
                let firstRoomChoice = selection.getHousekeeping(for: 1)
                for room in 2...numberOfRooms {
                    if selection.getHousekeeping(for: room) != firstRoomChoice {
                        return nil  // Mixed selections
                    }
                }
                return firstRoomChoice
            } else {
                return selection.getHousekeeping(for: roomNumber)
            }
        }()

        // Show weekly message for Plan A + 7+ nights
        let showWeeklyMessage = isPlanA && numberOfNights >= 7
        let secondaryDescription: LocalizedStringResource? = showWeeklyMessage ? .yourRoomWillBeServicedWeekly : nil

        return VStack(alignment: .leading, spacing: .space.medium) {
            Text(.housekeepingServicePreferences)
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)

            if showsShortStayMessage(type: type) {
                Text(.preferencesHousekeepingMessage)
                    .textStyle(.bodySmall)
            } else {
                VStack(alignment: .leading, spacing: .space.large) {
                    // For Plan B, show Decline first; for Plan A, show Accept first
                    if type == .planB {
                        housekeepingOption(
                            isSelected: currentSelection == false,
                            title: .decline,
                            description: .weWillNotProvideHousekeepingServiceDuringYourStay,
                            secondaryDescription: nil,
                            action: { setHousekeeping(false) }
                        )

                        housekeepingOption(
                            isSelected: currentSelection == true,
                            title: .accept,
                            description: .dailyHousekeepingServiceIsAvailableUponRequest,
                            secondaryDescription: secondaryDescription,
                            action: { setHousekeeping(true) }
                        )
                    } else {
                        housekeepingOption(
                            isSelected: currentSelection == true,
                            title: .accept,
                            description: .weWillNotProvideHousekeepingServiceDuringYourStay,
                            secondaryDescription: secondaryDescription,
                            action: { setHousekeeping(true) }
                        )

                        housekeepingOption(
                            isSelected: currentSelection == false,
                            title: .decline,
                            description: .weWillNotProvideHousekeepingServiceDuringYourStay,
                            secondaryDescription: nil,
                            action: { setHousekeeping(false) }
                        )
                    }
                }
            }
        }
    }

    private func housekeepingOption(isSelected: Bool, title: LocalizedStringResource, description: LocalizedStringResource, secondaryDescription: LocalizedStringResource? = nil, action: @escaping () -> Void) -> some View {
        RadioButton(
            isSelected: Binding(
                get: { isSelected },
                set: { newValue in
                    if newValue {
                        action()
                    }
                }
            ),
            label: title.toString(),
            secondaryLabel: description.toString(),
            disclaimerLabel: secondaryDescription?.toString()
        )
    }

    private func setHousekeeping(_ accept: Bool) {
        let roomNumber = currentRoomIndex
        var updatedSelection = selection
        updatedSelection.setHousekeeping(accept, for: roomNumber, numberOfRooms: numberOfRooms)
        selection = updatedSelection
        hasChanges = true
    }

    // MARK: - Preference Category Section

    private func preferenceCategorySection(category: RoomPreferenceCategory, preferences: [RoomPreference]) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(category.localizedTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)
                .padding(.bottom, .space.large)

            VStack(alignment: .leading, spacing: .space.medium) {
                ForEach(preferences, id: \.self) { preference in
                    preferenceRow(for: preference)
                }
            }
        }
    }

    private func dynamicPreferenceCategorySection(category: RoomPreferenceCategory, preferences: [DynamicRoomAddOn]) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            if category.isTitleVisible {
                Text(category.localizedTitle)
                    .textStyle(.overline)
                    .textCase(.uppercase)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.bottom, .space.large)
            }

            if category == .accessibility {
                Text(.accessibleRoomsAreGuaranteedOnlyIfAvailableAtBookingOtherwiseUponRequestWeWillDoOurBestToHonorYourOtherPreferencesButTheyAreNotGuaranteed)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }

            // Render a single picker row for this dynamic category
            dynamicPreferencePickerRow(category: category, availableOptions: preferences)
        }
    }

    private func dynamicPreferencePickerRow(category: RoomPreferenceCategory, availableOptions: [DynamicRoomAddOn]) -> some View {
        var currentSelection = selection.getDynamicPreference(
            for: category,
            roomIndex: currentRoomIndex,
            numberOfRooms: numberOfRooms
        )

        var displayText = currentSelection?.displayTitle ?? .noPreference
        
        // Get disabled preference (e.g., Extra Feather Pillow if Feather-Free Room is selected)
        var disabledPreference: DynamicRoomAddOn? = nil
        if let disabledPref = getDisabledPreference(for: category) {
            disabledPreference = availableOptions.filter { disabledPref.id == $0.id }.first
        }
        if currentSelection == disabledPreference {
            currentSelection = nil
            displayText = .noPreference
            handleDynamicSubPreferenceSelection(category: category, selectedPreference: nil)
        }

        return Button {
            // Navigate to sub-preferences screen
            navigation.push(Destination.roomSubPreferencesDynamic(
                category: category,
                availablePreferences: availableOptions,
                selectedPreference: currentSelection,
                disabledPreference: disabledPreference,
                onSelect: { newSelection in
                    handleDynamicSubPreferenceSelection(category: category, selectedPreference: newSelection)
                }
            ))
        } label: {
            LinkListItem(
                type: .large,
                headline: category.localizedTitle,
                secondary: displayText,
                leadingIcon: availableOptions.first?.icon,
                showNavLink: true
            )
        }
        .buttonStyle(.plain)
    }

    private func handleDynamicSubPreferenceSelection(category: RoomPreferenceCategory, selectedPreference: DynamicRoomAddOn?) {
        var updatedSelection = selection
        updatedSelection.selectDynamicPreference(
            selectedPreference,
            for: category,
            roomIndex: currentRoomIndex,
            numberOfRooms: numberOfRooms
        )

        Task {
            await MainActor.run {
                selection = updatedSelection
                hasChanges = true
            }
        }
    }

    @ViewBuilder
    private func preferenceRow(for preference: RoomPreference) -> some View {
        switch preference.displayType {
        case .toggle:
            preferenceToggleRow(preference: preference)
        case .checkbox:
            preferenceCheckboxRow(preference: preference)
        case .picker:
            preferencePickerRow(preference: preference)
        case .radio:
            // Housekeeping is handled separately in housekeepingSection
            EmptyView()
        }
    }

    private func preferenceToggleRow(preference: RoomPreference) -> some View {
        let isSelected = selection.isSelected(preference, for: currentRoomIndex, numberOfRooms: numberOfRooms)

        return VStack {
            ListSwitch(isOn: Binding(
                get: { isSelected },
                set: { isSelected in
                    var updatedSelection = selection
                    updatedSelection.togglePreference(preference, for: currentRoomIndex, numberOfRooms: numberOfRooms, isSelected: isSelected)
                    selection = updatedSelection
                    hasChanges = true
                }),
                       heading: preference.localizedTitle,
                       icon: preference.icon,
                       bodyText: getCurrentSelectionText(for: preference)
            )
            HorizontalDivider()
                .padding(.vertical, .space.medium)
        }
    }

    private func preferenceCheckboxRow(preference: RoomPreference) -> some View {
        let isSelected = selection.isSelected(preference, for: currentRoomIndex, numberOfRooms: numberOfRooms)
        let isDisabled = isPreferenceDisabled(preference)

        return
        VStack {
            HStack(alignment: .center, spacing: .space.large) {
                if let icon = preference.icon {
                    Image.icon(icon)
                        .foregroundStyle(isDisabled ? .theme.text.alternate : .theme.text.default)
                }
                
                Text(preference.localizedTitle)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(isDisabled ? .theme.text.alternate : .theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                
                Checkbox(
                    preference.localizedTitle.toString(),
                    isChecked: Binding(
                        get: { isSelected },
                        set: { isSelected in
                            guard !isDisabled else { return }
                            var updatedSelection = selection
                            updatedSelection.togglePreference(preference, for: currentRoomIndex, numberOfRooms: numberOfRooms, isSelected: isSelected)
                            selection = updatedSelection
                            hasChanges = true
                        }
                    )
                )
            }
            .padding(.top, .space.medium)
            .disabled(isDisabled)
            HorizontalDivider()
                .padding(.top, .space.medium)
        }
    }

    private func preferencePickerRow(preference: RoomPreference) -> some View {
        let currentSelection = getCurrentSelectionText(for: preference)
        let category = preference.category
        let displayText = currentSelection != nil ? currentSelection : .noPreference

        return Button {
            // Get available preferences for this category
            let categoryPrefs = availablePreferences.filter { $0.category == category }

            // Get currently selected preference for this category
            let selectedPref = getSelectedPreference(for: category)

            // Get disabled preference (e.g., Extra Feather Pillow if Feather-Free Room is selected)
            let disabledPref = getDisabledPreference(for: category)

            // Navigate to sub-preferences screen
            navigation.push(Destination.roomSubPreferences(
                category: category,
                availablePreferences: categoryPrefs,
                selectedPreference: selectedPref,
                disabledPreference: disabledPref,
                onSelect: { newSelection in
                    // Handle selection: update the selection state
                    handleSubPreferenceSelection(category: category, selectedPreference: newSelection)
                }
            ))
        } label: {
            LinkListItem(
                type: .large,
                headline: preference.localizedTitle,
                secondary: displayText,
                leadingIcon: preference.icon,
                showNavLink: true
            )
        }
        .buttonStyle(.plain)
    }

    // MARK: - Helper Methods

    private func isPreferenceDisabled(_ preference: RoomPreference) -> Bool {
        if selection.applyToAllRooms {
            // Check if ANY room has conflicting preference
            for room in 1...numberOfRooms {
                let selectedPrefs = selection.preferencesByRoom[room] ?? []
                if let exclusive = preference.exclusiveWith, selectedPrefs.contains(exclusive) {
                    return true
                }
                if preference == .extraFeatherPillow && selectedPrefs.contains(.featherFreeRoom) {
                    return true
                }
            }
            return false
        } else {
            let roomIndex = selection.selectedRoomIndex
            let selectedPrefs = selection.preferencesByRoom[roomIndex] ?? []

            if let exclusive = preference.exclusiveWith {
                return selectedPrefs.contains(exclusive)
            }
            if preference == .extraFeatherPillow {
                return selectedPrefs.contains(.featherFreeRoom)
            }
            return false
        }
    }
        
    private func getCurrentSelectionText(for preference: RoomPreference) -> LocalizedStringResource? {
        if selection.applyToAllRooms {
            // Show preference only if ALL rooms have it
            let merged = selection.getMergedPreferences(numberOfRooms: numberOfRooms)
            let categoryPrefs = availablePreferences.filter { $0.category == preference.category }
            if let selected = categoryPrefs.first(where: { merged.contains($0) }) {
                return selected != .featherFreeRoom ? selected.localizedTitle : nil
            }
        } else {
            let roomIndex = selection.selectedRoomIndex
            let selectedPrefs = selection.preferencesByRoom[roomIndex] ?? []
            let categoryPrefs = availablePreferences.filter { $0.category == preference.category }
            if let selected = categoryPrefs.first(where: { selectedPrefs.contains($0) }) {
                return selected != .featherFreeRoom ? selected.localizedTitle : nil
            }
        }

        return nil
    }

    private func getSelectedPreference(for category: RoomPreferenceCategory) -> RoomPreference? {
        if selection.applyToAllRooms {
            // Return preference only if ALL rooms have it
            let merged = selection.getMergedPreferences(numberOfRooms: numberOfRooms)
            let categoryPrefs = availablePreferences.filter { $0.category == category }
            return categoryPrefs.first(where: { merged.contains($0) })
        } else {
            let roomIndex = selection.selectedRoomIndex
            let selectedPrefs = selection.preferencesByRoom[roomIndex] ?? []
            let categoryPrefs = availablePreferences.filter { $0.category == category }
            return categoryPrefs.first(where: { selectedPrefs.contains($0) })
        }
    }

    private func getDisabledPreference(for category: RoomPreferenceCategory) -> RoomPreference? {
        if selection.applyToAllRooms {
            // Check if ANY room has Feather-Free Room
            for room in 1...numberOfRooms {
                let selectedPrefs = selection.preferencesByRoom[room] ?? []
                if category == .pillow && selectedPrefs.contains(.featherFreeRoom) {
                    return .extraFeatherPillow
                }
            }
            return nil
        } else {
            let roomIndex = selection.selectedRoomIndex
            let selectedPrefs = selection.preferencesByRoom[roomIndex] ?? []
            if category == .pillow && selectedPrefs.contains(.featherFreeRoom) {
                return .extraFeatherPillow
            }
            return nil
        }
    }

    private func handleSubPreferenceSelection(category: RoomPreferenceCategory, selectedPreference: RoomPreference?) {
        let categoryPrefs = availablePreferences.filter { $0.category == category }
        var updatedSelection = selection

        if updatedSelection.applyToAllRooms {
            // Apply to ALL rooms
            for room in 1...numberOfRooms {
                var currentPrefs = updatedSelection.preferencesByRoom[room] ?? []
                categoryPrefs.forEach { currentPrefs.remove($0) }
                if let selectedPreference {
                    currentPrefs.insert(selectedPreference)
                }
                updatedSelection.preferencesByRoom[room] = currentPrefs
            }
        } else {
            // Apply to single room
            let roomIndex = updatedSelection.selectedRoomIndex
            var currentPrefs = updatedSelection.preferencesByRoom[roomIndex] ?? []
            categoryPrefs.forEach { currentPrefs.remove($0) }
            if let selectedPreference {
                currentPrefs.insert(selectedPreference)
            }
            updatedSelection.preferencesByRoom[roomIndex] = currentPrefs
        }

        selection = updatedSelection
        hasChanges = true
    }

    private func loadPreferences() {
        // Extract housekeeping type
        housekeepingType = bookingState.currentProperty?.additionalInformation.extractHousekeeping()?.getHousekeepingType()

        // Get available hardcoded preferences
        var preferences = RoomPreference.allCases

        // Filter out accessibility preferences for Max Hotels
        if isMaxHotel {
            preferences = preferences.filter { $0.category != .accessibility }
        }

        availablePreferences = preferences

        // Load dynamic preferences from DataStore
        dynamicPreferencesByCategory = dataStore.availableAddOnsByCategory

        // Filter out accessibility from dynamic preferences for Max Hotels
        if isMaxHotel {
            dynamicPreferencesByCategory.removeValue(forKey: .accessibility)
        }

        // Initialize selection from current cart
        if let addOns = dataStore.cart?.roomAddOns {
            let transformedAddOns = dataStore.getTransformedRoomAddOns(
                searchCriteria: searchCriteria,
                property: bookingState.currentProperty
            )
            selection = RoomPreferenceSelection.from(
                roomAddOns: transformedAddOns,
                numberOfRooms: numberOfRooms,
                availableAddOnsByCategory: dynamicPreferencesByCategory
            )
        } else if numberOfRooms > 1 {
            // For multi-room bookings with no existing selections, default to room 1
            var updatedSelection = selection
            updatedSelection.selectedRoomIndex = 1
            updatedSelection.applyToAllRooms = false
            selection = updatedSelection
        }
    }

    private func savePreferences() {
        Task {
            // Skip API call if no changes were made
            guard hasChanges else {
                navigation.pop()
                return
            }

            analytics.track(event: BookingAnalytics.RoomPreferences.savePreferences)
            isLoading = true
            defer {
                isLoading = false
            }

            do {
                try await dataStore.updateRoomPreferences(
                    selection: selection,
                    numberOfRooms: numberOfRooms,
                    searchCriteria: searchCriteria,
                    property: bookingState.currentProperty
                )
                navigation.pop()
            } catch {
                let errorMessage = (error as? DataStoreError)?.localizedDescription
                ?? LocalizedStringResource.wereSorryWeAreUnableToSaveYourPreferencesAtThisTimePleaseTryAgainLater.toString()

                snackbar.show(
                    message: errorMessage,
                    icon: Icon.system(type: .alert),
                    style: .error,
                    duration: .interactive,
                    actions: [.dismiss]
                )
            }
        }
    }
}

// MARK: - Preview Helpers

fileprivate extension PropertyData {
    static func mockProperty(isMaxHotel: Bool = false) -> PropertyData {
        PropertyData(
            id: "SHAOD",
            name: "上海浦东丽思卡尔顿酒店",
            contact: nil,
            brandCode: "RC",
            brandName: "The Ritz-Carlton",
            reviewCount: 4.5,
            starRating: 5.0,
            gmtOffset: "+8",
            currency: "CNY",
            openingDate: nil,
            participateRewards: true,
            newProperty: false,
            latitude: 31.2304,
            longitude: 121.4737,
            maxNumberInRooms: 3,
            mobileKeyEnabled: true,
            bookable: true,
            hasSpa: true,
            hasGolf: false,
            hasFitness: true,
            isResort: false,
            hasUniquePropertyLogo: false,
            isMaxHotel: isMaxHotel,
            imagesByCategory: [:],
            matchingSearchFacets: [],
            descriptions: [],
            acceptedPaymentMethods: nil
        )
    }
}

fileprivate extension BookingState {
    static func mockState(property: PropertyData?) -> BookingState {
        let state = BookingState()
        state.currentProperty = property
        return state
    }
}

fileprivate extension SearchCriteria {
    static func mock(
        numberOfRooms: Int = 1,
        checkIn: Date = Date(),
        nights: Int = 4
    ) -> SearchCriteria {
        let checkOut = Calendar.current.date(byAdding: .day, value: nights, to: checkIn) ?? checkIn

        return SearchCriteria(
            checkInDate: checkIn,
            checkOutDate: checkOut,
            roomsAndGuests: RoomsAndGuestsData(roomsCount: numberOfRooms, adultsCount: 2)
        )
    }
}

// MARK: - Previews

#Preview("1. Single Room") {
    @Previewable @State var state = BookingState.mockState(
        property: PropertyData.mockProperty(isMaxHotel: false)
    )
    @Previewable @State var dataStore = DataStore.mockStore()

    NavigationStack {
        RoomPreferencesView(searchCriteria: SearchCriteria.mock(numberOfRooms: 1))
            .environment(state)
            .environment(dataStore)
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("2. Multi-Room (3 rooms)", traits: .chinese) {
    @Previewable @State var state = BookingState.mockState(
        property: PropertyData.mockProperty()
    )
    @Previewable @State var dataStore = DataStore.mockStore()

    NavigationStack {
        RoomPreferencesView(searchCriteria: SearchCriteria.mock(numberOfRooms: 3))
            .environment(state)
            .environment(dataStore)
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("3. Short Stay (2 nights)") {
    @Previewable @State var state = BookingState.mockState(
        property: PropertyData.mockProperty()
    )
    @Previewable @State var dataStore = DataStore.mockStore()

    NavigationStack {
        RoomPreferencesView(searchCriteria: SearchCriteria.mock(numberOfRooms: 1, nights: 2))
            .environment(state)
            .environment(dataStore)
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("4. Max Hotel (No Accessibility)") {
    @Previewable @State var state = BookingState.mockState(
        property: PropertyData.mockProperty(isMaxHotel: true)
    )
    @Previewable @State var dataStore = DataStore.mockStore()

    NavigationStack {
        RoomPreferencesView(searchCriteria: SearchCriteria.mock(numberOfRooms: 1))
            .environment(state)
            .environment(dataStore)
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("5. Chinese Locale - Multi-Room", traits: .chinese) {
    @Previewable @State var state = BookingState.mockState(
        property: PropertyData.mockProperty()
    )
    @Previewable @State var dataStore = DataStore.mockStore()

    NavigationStack {
        RoomPreferencesView(searchCriteria: SearchCriteria.mock(numberOfRooms: 3))
            .environment(state)
            .environment(dataStore)
    }
    .previewLocale()
    .previewFontLoading()
}
