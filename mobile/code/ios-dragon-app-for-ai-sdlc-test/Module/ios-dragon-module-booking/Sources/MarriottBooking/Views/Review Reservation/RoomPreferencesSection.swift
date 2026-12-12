//
//  RoomPreferencesSection.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct RoomPreferencesSection: View {
    @Environment(BookingState.self) private var state
    @Environment(DataStore.self) private var dataStore
    @Environment(\.navControl) private var navigation

    let addOns: [CommerceCart.RoomAddOn]
    let numberOfRooms: Int
    let searchCriteria: SearchCriteria

    var body: some View {
        Button {
            navigation.push(Destination.roomPreferences(searchCriteria: searchCriteria))
        } label: {
            VStack(alignment: .leading, spacing: .space.large) {
                HStack(spacing: .space.large) {
                    Text(title)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    
                    Image(icon: .system(type: .arrow_right))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.default)
                }
                if visibleAddOns.isEmpty {
                    Text(.noPreferencesSelected)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                } else {
                    preferencesContent
                }
            }
        }
    }

    private var title: String {
        (state.currentProperty?.isMaxHotel ?? false) ?
        LocalizedStringResource.ReviewReservation.reservationDetailsPreferencesDisclosureGroupTitle.toString() :
        LocalizedStringResource.ReviewReservation.reservationDetailsPreferencesAccessibilityDisclosureGroupTitle.toString()
    }

    @ViewBuilder
    private var preferencesContent: some View {
        if numberOfRooms == 1 {
            singleRoomView
        } else if visibleAddOns.allSatisfy({ $0.applyToAllRooms }) {
            allRoomsView
        } else {
            multiRoomView
        }
    }

    private var singleRoomView: some View {
        guaranteedGroupedView(addOns: sortedAddOns)
    }

    private var allRoomsView: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(.preferencesAllRooms)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)

            guaranteedGroupedView(addOns: sortedAddOns)
        }
    }

    private var multiRoomView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(groupedByRoom, id: \.key) { room, addOns in
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(.room(room))
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)

                    guaranteedGroupedView(addOns: addOns)
                }
            }
        }
    }

    @ViewBuilder
    private func guaranteedGroupedView(addOns: [CommerceCart.RoomAddOn]) -> some View {
        let (guaranteed, notGuaranteed) = partitionedAddOns(addOns)

        if !guaranteed.isEmpty {
            Text(.ReviewReservation.preferenceGuaranteed)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
            
            Text(guaranteed.map { "• \($0.description)" }.joined(separator: "\n"))
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.leading)
        }

        if !notGuaranteed.isEmpty {
            Text(.ReviewReservation.preferenceNotGuaranteed)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
            
            Text(notGuaranteed.map { "• \($0.description)" }.joined(separator: "\n"))
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.leading)
        }
    }

    private var sortedAddOns: [CommerceCart.RoomAddOn] {
        visibleAddOns.sorted { $0.isGuaranteed && !$1.isGuaranteed }
    }

    private var groupedByRoom: [(key: String, value: [CommerceCart.RoomAddOn])] {
        Dictionary(grouping: visibleAddOns, by: { $0.ordinal ?? "1" })
            .sorted { $0.key < $1.key }
    }

    private var visibleAddOns: [CommerceCart.RoomAddOn] {
        guard let chinaAppAddOn = dataStore.chinaAppAddOn else {
            return addOns
        }

        return addOns.filter { $0.id != chinaAppAddOn.id }
    }

    private func partitionedAddOns(_ addOns: [CommerceCart.RoomAddOn]) -> (guaranteed: [CommerceCart.RoomAddOn], notGuaranteed: [CommerceCart.RoomAddOn]) {
        let guaranteed = addOns.filter { $0.isGuaranteed }
        let notGuaranteed = addOns.filter { !$0.isGuaranteed }
        return (guaranteed, notGuaranteed)
    }
}

#Preview("No Preferences") {
    @Previewable @State var state = BookingState()

    RoomPreferencesSection(addOns: [], numberOfRooms: 1, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("Single Room - With Preferences") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "High Floor",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "King Bed",
            statusCode: "REQUESTED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "3",
            description: "Non-Smoking",
            statusCode: "GUARANTEED",
            ordinal: "1"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 1, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("Multiple Rooms - All Rooms Same") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "High Floor",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "Non-Smoking",
            statusCode: "GUARANTEED",
            ordinal: "1"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 3, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("Multiple Rooms - Different Preferences") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "High Floor",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "King Bed",
            statusCode: "REQUESTED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "3",
            description: "Low Floor",
            statusCode: "REQUESTED",
            ordinal: "2"
        ),
        CommerceCart.RoomAddOn(
            id: "4",
            description: "Two Double Beds",
            statusCode: "GUARANTEED",
            ordinal: "2"
        ),
        CommerceCart.RoomAddOn(
            id: "5",
            description: "Near Elevator",
            statusCode: "REQUESTED",
            ordinal: "3"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 3, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("Only Guaranteed Items") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "High Floor",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "Non-Smoking",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "3",
            description: "Away From Elevator",
            statusCode: "GUARANTEED",
            ordinal: "1"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 1, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("Only Not Guaranteed Items") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "King Bed",
            statusCode: "REQUESTED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "City View",
            statusCode: "REQUESTED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "3",
            description: "Near Fitness Center",
            statusCode: "REQUESTED",
            ordinal: "1"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 1, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}

#Preview("With Property Context") {
    @Previewable @State var state = BookingState()

    let addOns = [
        CommerceCart.RoomAddOn(
            id: "1",
            description: "Accessible Room",
            statusCode: "GUARANTEED",
            ordinal: "1"
        ),
        CommerceCart.RoomAddOn(
            id: "2",
            description: "Quiet Room",
            statusCode: "REQUESTED",
            ordinal: "1"
        )
    ]

    RoomPreferencesSection(addOns: addOns, numberOfRooms: 1, searchCriteria: SearchCriteria())
        .padding()
        .previewLocale()
        .previewFontLoading()
        .environment(state)
        .task {
            state.currentProperty = PropertyData.mockProperty
        }
}
