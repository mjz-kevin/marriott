//
//  SearchCriteriaBar.swift
//  MarriottBooking
//
//  Created by Bain Kennedy on 8/18/25.
//

import SwiftUI
import CommonUI
import CommonData

/// A bar that displays current search criteria and allows editing via delegation
public struct SearchCriteriaBar: View {
    
    // MARK: - Properties
    
    /// The current search criteria to display
    let searchCriteria: SearchCriteria
    
    /// Delegate for handling edits
    let editingDelegate: SearchCriteriaEditingDelegate?
    
    /// Callback when criteria is updated
    let onCriteriaUpdated: ((SearchCriteria) -> Void)?
    
    // MARK: - State
    
    @State private var isEditingDates = false
    @State private var isEditingGuests = false
    @State private var isEditingRates = false
    
    // MARK: - Initialization
    
    public init(
        searchCriteria: SearchCriteria,
        editingDelegate: SearchCriteriaEditingDelegate?,
        onCriteriaUpdated: ((SearchCriteria) -> Void)? = nil
    ) {
        self.searchCriteria = searchCriteria
        self.editingDelegate = editingDelegate
        self.onCriteriaUpdated = onCriteriaUpdated
    }
    
    // MARK: - Body
    
    public var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: .space.medium) {
                // Dates button
                datesButton
                
                // Rooms & Guests button
                roomsGuestsButton
                
                // Rate types button (if special rates selected)
                if hasSpecialRates {
                    rateTypesButton
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .frame(height: 44)
        .background(.theme.background.content)
    }
    
    // MARK: - Components
    
    @ViewBuilder
    private var datesButton: some View {
        Button(action: editDates) {
            HStack(spacing: .space.small) {
                Image.icon(.hospitality(type: .calendar), size: .small, color: .default)
                
                if let checkIn = searchCriteria.checkInDate,
                   let checkOut = searchCriteria.checkOutDate {
                    Text("\(checkIn, format: .dateTime.month().day()) - \(checkOut, format: .dateTime.month().day())")
                } else {
                    Text(Localizable.selectDates)
                }
            }
            .textStyle(.labelSmall)
            .foregroundStyle(.theme.text.default)
            .padding(.horizontal, .space.demiLarge)
            .padding(.vertical, .space.medium)
            .background(.theme.background.card)
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(.theme.border.default, lineWidth: 1)
            }
        }
        .disabled(editingDelegate == nil)
    }
    
    @ViewBuilder
    private var roomsGuestsButton: some View {
        Button(action: editRoomsGuests) {
            HStack(spacing: .space.small) {
                Image.icon(.system(type: .sign_in), size: .small, color: .default)
                Text(roomsGuestsText)
            }
            .textStyle(.labelSmall)
            .foregroundStyle(.theme.text.default)
            .padding(.horizontal, .space.demiLarge)
            .padding(.vertical, .space.medium)
            .background(.theme.background.card)
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(.theme.border.default, lineWidth: 1)
            }
        }
        .disabled(editingDelegate == nil)
    }
    
    @ViewBuilder
    private var rateTypesButton: some View {
        Button(action: editRateTypes) {
            HStack(spacing: .space.small) {
                Image.icon(.loyalty(type: .member_rates), size: .small, color: .default)
                Text(Localizable.specialRates)
                if searchCriteria.rateTypes.count > 1 {
                    Text("(\(searchCriteria.rateTypes.count))")
                        .textStyle(.labelExtraSmall)
                }
            }
            .textStyle(.labelSmall)
            .foregroundStyle(.theme.text.default)
            .padding(.horizontal, .space.demiLarge)
            .padding(.vertical, .space.medium)
            .background(.theme.background.actionTertiary)
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(.theme.border.action, lineWidth: 1)
            }
        }
        .disabled(editingDelegate == nil)
    }
    
    // MARK: - Computed Properties
    
    private var roomsGuestsText: String {
        let rooms = searchCriteria.roomsAndGuests.roomsCount
        let guests = searchCriteria.roomsAndGuests.totalGuestsCount
        
        if rooms == 1 {
            return Localizable.roomGuests(rooms, guests).toString()
        } else {
            return Localizable.roomsGuests(rooms, guests).toString()
        }
    }
    
    private var hasSpecialRates: Bool {
        searchCriteria.rateTypes.contains { $0.category != .regularRate }
    }
    
    // MARK: - Actions
    
    private func editDates() {
        guard let delegate = editingDelegate else { return }
        
        Task { @MainActor in
            delegate.presentDateSelection(currentCriteria: searchCriteria) { checkIn, checkOut in
                let updated = searchCriteria.copy()
                updated.checkInDate = checkIn
                updated.checkOutDate = checkOut
                
                searchCriteria.updateFrom(updated)
                onCriteriaUpdated?(updated)
            }
        }
    }
    
    private func editRoomsGuests() {
        guard let delegate = editingDelegate else { return }
        
        Task { @MainActor in
            delegate.presentRoomsAndGuestsSelection(currentCriteria: searchCriteria) { roomsAndGuests in
                let updated = searchCriteria.copy()
                updated.roomsAndGuests = roomsAndGuests
                
                searchCriteria.updateFrom(updated)
                onCriteriaUpdated?(updated)
            }
        }
    }
    
    private func editRateTypes() {
        guard let delegate = editingDelegate else { return }
        
        Task { @MainActor in
            delegate.presentRateTypeSelection(currentCriteria: searchCriteria) { rateTypes in
                let updated = searchCriteria.copy()
                updated.rateTypes = rateTypes
                
                searchCriteria.updateFrom(updated)
                onCriteriaUpdated?(updated)
            }
        }
    }
    
    // MARK: - Localization
    
    struct Localizable {
        static var selectDates: LocalizedStringResource {
            .init(
                "search_criteria_bar_select_dates",
                defaultValue: "Select Dates",
                table: "Booking",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Search criteria bar - Select dates button. Chinese: 选择日期"
            )
        }
        
        static func roomGuests(_ rooms: Int, _ guests: Int) -> LocalizedStringResource {
            .init(
                "search_criteria_bar_room_guests",
                defaultValue: "\(rooms) Room, \(guests) Guests",
                table: "Booking",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Search criteria bar - Single room with guests. Chinese: 1间客房，N位宾客"
            )
        }
        
        static func roomsGuests(_ rooms: Int, _ guests: Int) -> LocalizedStringResource {
            .init(
                "search_criteria_bar_rooms_guests",
                defaultValue: "\(rooms) Rooms, \(guests) Guests",
                table: "Booking",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Search criteria bar - Multiple rooms with guests. Chinese: N间客房，N位宾客"
            )
        }
        
        static var specialRates: LocalizedStringResource {
            .init(
                "search_criteria_bar_special_rates",
                defaultValue: "Special Rates",
                table: "Booking",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Search criteria bar - Special rates button. Chinese: 特别房价"
            )
        }
    }
}

// MARK: - Preview

#Preview("Search Criteria Bar", traits: .chinese) {
    VStack(spacing: .space.large) {
        // With dates set
        SearchCriteriaBar(
            searchCriteria: SearchCriteria(
                checkInDate: Date(),
                checkOutDate: Date().addingTimeInterval(86400 * 3),
                roomsAndGuests: RoomsAndGuestsData(roomsCount: 2, adultsCount: 3)
            ),
            editingDelegate: nil
        )
        
        // Without dates
        SearchCriteriaBar(
            searchCriteria: SearchCriteria(),
            editingDelegate: nil
        )
        
        // With special rates
        SearchCriteriaBar(
            searchCriteria: SearchCriteria(
                checkInDate: Date(),
                checkOutDate: Date().addingTimeInterval(86400 * 2),
                rateTypes: [.regularRate, RateTypeData(category: .aaa)]
            ),
            editingDelegate: nil
        )
        
        Spacer()
    }
    .padding(.vertical)
    .background(.theme.background.base)
}
