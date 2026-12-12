//
//  OnePageRoomListContent.swift
//  MarriottBooking
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct OnePageRoomListContent: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.analytics) private var analytics
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @Bindable var filterModel: RoomListFilterModel
    @Binding var searchSheetType: SearchSheetType?
    @Binding var expandedRoomTypes: Set<String>
    let searchCriteria: SearchCriteria
    let stickyRoomCoordinator: OnePageStickyRoomCoordinator

    var body: some View {
        VStack(spacing: .spaceRole.cardMarginDefault) {
            if !(dataStore.isLoadingRooms ?? false) {
                if let rooms = filterModel.rooms, rooms.count > 0 {
                    ForEach(rooms, id: \.type) { room in
                        OnePageRoomCardView(
                            room: room,
                            searchCriteria: searchCriteria,
                            filterMode: filterModel.offerScope,
                            isExpanded: expandedRoomTypes.contains(room.type),
                            onToggleExpand: {
                                withAnimation {
                                    toggleExpand(for: room)
                                }
                            }
                        )
                        .contentShape(Rectangle())
                    }
                } else {
                    emptyStateView
                }
            } else {
                VStack(spacing: .spaceRole.cardMarginDefault) {
                    ForEach(0..<3) { _ in
                        skeletonCard
                    }
                }
            }
        }
        .padding(.horizontal, .spaceRole.cardMarginDefault)
        .onPreferenceChange(OnePageRoomCardFramePreferenceKey.self) { frames in
            stickyRoomCoordinator.updateRoomFrames(frames)
        }
        .onChange(of: expandedRoomTypes, initial: true) { _, roomTypes in
            stickyRoomCoordinator.updateExpandedRoomTypes(roomTypes)
        }
    }

    @ViewBuilder
    private var emptyStateView: some View {
        if groupBookingEnvironment.isActiveGroupBooking {
            groupBookingNoInventoryView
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
    }

    // Group booking has no "select new dates" CTA; it shows a no-inventory
    // message guiding the guest to contact the event planner.
    private var groupBookingNoInventoryView: some View {
        VStack(spacing: .space.medium) {
            Text(.groupBookingNoInventoryTitle)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)

            Text(.groupBookingNoInventorySubtitle)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, .space.xxLarge)
        .appMargin()
    }

    private func toggleExpand(for room: Room) {
        if expandedRoomTypes.contains(room.type) {
            analytics.track(event: BookingAnalytics.OnePageRoomList.collapseRateListCTA)
            expandedRoomTypes.remove(room.type)
        } else {
            analytics.track(event: BookingAnalytics.OnePageRoomList.expandRateListCTA)
            expandedRoomTypes.insert(room.type)
            state.currentRoom = room
            state.currentRoomListOfferScope = filterModel.offerScope
        }
    }

    var skeletonCard: some View {
        VStack(spacing: 0) {
            SkeletonImage()
                .aspectRatio(358 / 160, contentMode: .fit)

            VStack(alignment: .leading, spacing: .space.medium) {
                SkeletonText(length: .threeQuarters)
                SkeletonText(length: .quarter)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .spaceRole.cardMarginDefault)
            .padding(.vertical, .spaceRole.cardMarginDefault)

            HorizontalDivider()
                .padding(.vertical, .space.small)
                .padding(.horizontal, .spaceRole.cardMarginDefault)

            HStack {
                Spacer()
                Rectangle()
                    .fill(.clear)
                    .frame(width: 58, height: 32)
                    .shimmer(type: .text)
                    .clipShape(
                        RoundedRectangle(cornerRadius: .borderRadius.circle)
                    )
            }
            .padding(.spaceRole.cardMarginDefault)
        }
        .background(.theme.background.card)
        .clipShape(
            RoundedRectangle(cornerRadius: .borderRadius.large)
        )
        .overlay {
            RoundedRectangle(cornerRadius: .borderRadius.large)
                .strokeBorder(
                    .theme.border.card,
                    lineWidth: .borderWidth.thin
                )
        }
        .shadow(type: .shadow02)
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    var filterModel: RoomListFilterModel = .init()

    OnePageRoomListContent(
        filterModel: filterModel,
        searchSheetType: .constant(nil),
        expandedRoomTypes: .constant([]),
        searchCriteria: SearchCriteria(),
        stickyRoomCoordinator: OnePageStickyRoomCoordinator()
    )
    .previewLocale()
    .previewFontLoading()
    .environment(dataStore)
    .environment(state)
}
