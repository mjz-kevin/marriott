//
//  RoomSubPreferencesView.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/30.
//

import SwiftUI
import CommonUI
import CommonData

struct RoomSubPreferencesView<T: RoomPreferenceType>: View {
    @Environment(\.navControl) private var navigation
    @Environment(\.colorTheme) private var colorTheme

    let category: RoomPreferenceCategory
    let availablePreferences: [T]
    let selectedPreference: T?
    let disabledPreference: T?
    let onSelect: (T?) -> Void

    // Helper enum to represent selection options
    private enum SelectionOption: Hashable {
        case none
        case preference(id: String)
    }

    @State private var currentSelection: SelectionOption?

    init(category: RoomPreferenceCategory,
         availablePreferences: [T],
         selectedPreference: T?,
         disabledPreference: T?,
         onSelect: @escaping (T?) -> Void) {
        self.category = category
        self.availablePreferences = availablePreferences
        self.selectedPreference = selectedPreference
        self.disabledPreference = disabledPreference
        self.onSelect = onSelect

        // Initialize selection state
        if let selectedPreference = selectedPreference {
            self._currentSelection = State(initialValue: .preference(id: selectedPreference.id))
        } else {
            self._currentSelection = State(initialValue: SelectionOption.none)
        }
    }

    var body: some View {
        TrackableScrollView(title: category.localizedTitle) {
            VStack(alignment: .leading, spacing: .space.large) {
                // "No Preference" option (always first)
                RadioButton(
                    tag: SelectionOption.none,
                    selection: $currentSelection,
                    label: .noPreference
                )
                HorizontalDivider()

                // Available preference options
                ForEach(availablePreferences, id: \.id) { preference in
                    RadioButton(
                        tag: SelectionOption.preference(id: preference.id),
                        selection: $currentSelection,
                        label: preference.displayTitle
                    )
                    .disabled(preference == disabledPreference)
                    .opacity(preference == disabledPreference ? 0.5 : 1.0)
                    HorizontalDivider()
                }
            }
            .appMargin()
            .padding(.vertical, .space.large)
        }
        .foregroundStyle(.theme.text.default)
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .onChange(of: currentSelection) { oldValue, newValue in
            // Handle selection change
            guard let newValue = newValue else {
                return
            }

            switch newValue {
            case .none:
                onSelect(nil)
            case .preference(let id):
                if let preference = availablePreferences.first(where: { $0.id == id }) {
                    onSelect(preference)
                }
            }

            navigation.pop()
        }
    }
}

// MARK: - Preview

#Preview("Pillow Preferences") {
    NavigationStack {
        RoomSubPreferencesView<RoomPreference>(
            category: .pillow,
            availablePreferences: [
                .extraFeatherPillow,
                .extraFoamPillow,
                .foamPillowRequested
            ],
            selectedPreference: .extraFoamPillow,
            disabledPreference: nil
        ) { _ in }
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("Pillow with Disabled Option") {
    NavigationStack {
        RoomSubPreferencesView<RoomPreference>(
            category: .pillow,
            availablePreferences: [
                .extraFeatherPillow,
                .extraFoamPillow,
                .foamPillowRequested
            ],
            selectedPreference: nil,
            disabledPreference: .extraFeatherPillow  // Disabled due to Feather-Free Room
        ) { _ in }
    }
    .previewLocale()
    .previewFontLoading()
}

#Preview("Chinese Locale") {
    NavigationStack {
        RoomSubPreferencesView<RoomPreference>(
            category: .pillow,
            availablePreferences: [
                .extraFeatherPillow,
                .extraFoamPillow,
                .foamPillowRequested
            ],
            selectedPreference: .foamPillowRequested,
            disabledPreference: nil
        ) { _ in }
    }
    .previewLocale()
    .previewFontLoading()
}
