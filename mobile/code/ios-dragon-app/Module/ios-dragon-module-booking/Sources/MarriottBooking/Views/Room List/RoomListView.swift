//
//  RoomListView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/24.
//

import SwiftUI
import CommonData
import CommonUI
import Common

struct RoomListView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    
    @State var filterModel: RoomListFilterModel = .init()
    private let searchCriteria: SearchCriteria
    @State private var searchSheetType: SearchSheetType?
    @State private var didConfigureInitialOfferScope = false
    
    private var searchEditingMode: SearchEditingMode {
        state.modifyReservationParams != nil ? .modifyReservation : .newSearch
    }
    
    init(searchCriteria: SearchCriteria) {
        self.searchCriteria = searchCriteria
    }

    var body: some View {
        Group {
            CardOverlayScrollView {
                RoomListPropertyHeroView()
            } content: {
                VStack(spacing: .space.demiXLarge) {
                    searchView
                    RoomListContent(filterModel: filterModel, searchSheetType: $searchSheetType, searchCriteria: searchCriteria)
                }
                .padding(.bottom, .space.xLarge)
            } stickyHeader: {
                RoomListStickyHeaderView(filterModel: filterModel, searchSheetType: $searchSheetType, searchCriteria: searchCriteria)
            }
        }
#if DEBUG
    .overlay(alignment: .topTrailing) {
        FPSMonitorView()
            .padding(.top, 8)
            .padding(.trailing, 16)
            .dismissibleOnTap()
    }
#endif
        .toolbarVisibility(.hidden, for: .navigationBar)
        .task(id: dataStore.propertyId) {
            let propertyId = dataStore.propertyId
            guard !propertyId.isEmpty else { return }
            try? await dataStore.fetchImages(forceRefresh: true)
            dataStore.configuration?.delegate.onRoomListVisited(propertyId)
        }
        .onFirstTask {
            state.currentRoom = nil
            if state.bookingFlowStartDepth == nil {
                state.bookingFlowStartDepth = navigation.pathCount
            }
            configureInitialOfferScopeIfNeeded()
        }
        .taskOnChange(of: monitoredSearchCriteriaOptions, initial: true) { _, _ in
            await fetchRooms()
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.RoomList.screenViewed
        }
    }
    
    private var offerClusterCode: String {
        mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
    }
    
    private var searchView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            VStack(spacing: 17) {
                RoomListSearchView(filterModel: filterModel, searchCriteria: searchCriteria, searchSheetType: $searchSheetType)
                    .environment(\.searchEditingMode, searchEditingMode)
                    .padding(.top, .space.demiXLarge)
                HorizontalDivider()
                    .padding(.horizontal, .spaceRole.appMargin)
            }
            Text(.youCanSelectAccessibleRoomOptionsAfterChoosingARoom)
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.alternate)
            .padding(.horizontal, .spaceRole.appMargin)

            if shouldShowOfferScopePicker {
                RoomListOfferScopePickerView(
                    filterModel: filterModel,
                    offerClusterCode: offerClusterCode
                )
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.top, .space.medium)
            }
        }
    }
    
    private var shouldShowOfferScopePicker: Bool {
        mbopInfoEnvironment.isMBOPFlow
    }

    private func configureInitialOfferScopeIfNeeded() {
        guard !didConfigureInitialOfferScope,
                shouldShowOfferScopePicker
        else { return }
        
        didConfigureInitialOfferScope = true
        filterModel.setOfferScope(
            .validOffers,
            offerClusterCode: offerClusterCode
        )
    }

    private var monitoredSearchCriteriaOptions: EquatableArray {
        EquatableArray([
            dataStore.guestCustomerId,
            dataStore.propertyId,
            searchCriteria.checkInDate,
            searchCriteria.checkOutDate,
            searchCriteria.roomsAndGuests,
            searchCriteria.rateTypes,
            searchCriteria.isSearchingWithPoints,
        ])
    }
    
    private func fetchRooms() async {
        dataStore.searchCriteriaEditingDelegate?.addOrUpdateToRecentSearches(altCustomerId: authEnvironment.altCustomerId)
        let propertyId = dataStore.propertyId
        if !propertyId.isEmpty {
            func showError(_ message: String) {
                guard !Task.isCancelled else {  return}
                snackbar.show(message: message, style: .error, actions: [.dismiss])
            }
            
            do {
                try await dataStore
                    .fetchRooms(
                        searchProductOptions: searchCriteria.toSearchProductOptions(isLoggedIn: dataStore.isLoggedIn),
                        forceRefresh: true
                    )
                if dataStore.rooms.isEmpty {
                    showError(LocalizedStringResource.roomFetchingError.toString())
                }
                configureInitialOfferScopeIfNeeded()
                filterModel.initializeRoomSections(
                    with: dataStore.rooms,
                    isLoading: dataStore.isLoadingRooms ?? false,
                    offerClusterCode: offerClusterCode
                )
            } catch {
                showError(LocalizedStringResource.requestTimeoutError.toString())
            }
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomListView(searchCriteria: SearchCriteria())
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
        .environment(state)
}
