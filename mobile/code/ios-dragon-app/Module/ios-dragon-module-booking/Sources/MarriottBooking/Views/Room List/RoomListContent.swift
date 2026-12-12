//
//  RLMRoomListView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/18.
//

import SwiftUI
import CommonUI
import CommonData

struct RoomListContent: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Bindable var filterModel: RoomListFilterModel
    @Binding var searchSheetType: SearchSheetType?
    let searchCriteria: SearchCriteria
    
    var body: some View {
        VStack(spacing: .spaceRole.cardMarginDefault) {
            if !(dataStore.isLoadingRooms ?? true) {
                if let rooms = filterModel.rooms, rooms.count > 0 {
                    ForEach(rooms, id: \.type) { room in
                        RoomCardView(room: room, searchCriteria: searchCriteria, filterMode: filterModel.offerScope) {
                            state.currentRoom = room
                            state.currentRoomListOfferScope = filterModel.offerScope
                            navigation.push(Destination.rateList(type: room.type, searchCriteria: searchCriteria))
                        }
                        .contentShape(Rectangle()) // Fix a issue that may cause click to a wrong card
                    }
                } else {
                    VStack(spacing: .space.demiXLarge) {
                        Text(.thereAreNoRoomsAvailableForTheDatesYouHaveSelected)
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        SecondaryButton(.selectNewDates, type: .small) {
                            searchSheetType = .checkInCheckOutDates
                        }
                    }
                    .appMargin()
                    .frame(height: 200)
                }
            } else {
                VStack(spacing: .spaceRole.cardMarginDefault) {
                    ForEach(0..<3) { _ in
                        skeletonCard
                            .cornerRadius(20)
                    }
                }
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
    }
    
    var skeletonCard: some View {
        VStack(spacing: .space.demiLarge) {
            Rectangle()
                .frame(height: 150)
                .shimmer(type: .text)
            SkeletonText(length: .half)
            SkeletonText(length: .quarter)
        }
        .background(.theme.background.card)
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    var filterModel: RoomListFilterModel = .init()
    
    RoomListContent(filterModel: filterModel, searchSheetType: .constant(nil), searchCriteria: SearchCriteria())
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
        .environment(state)
}


