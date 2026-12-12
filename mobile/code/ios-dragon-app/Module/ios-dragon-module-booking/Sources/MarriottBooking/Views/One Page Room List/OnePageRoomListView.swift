//
//  OnePageRoomListView.swift
//  MarriottBooking
//

import SwiftUI
import CommonData
import CommonUI
import Common

struct OnePageRoomListView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(\.analytics) var analytics
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment

    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true
    @State var filterModel: RoomListFilterModel = .init()
    private let searchCriteria: SearchCriteria
    @State private var searchSheetType: SearchSheetType?
    @State private var didConfigureInitialOfferScope = false
    @State private var expandedRoomTypes: Set<String> = []
    @State private var scrollPosition = ScrollPosition(edge: .top)
    @State private var stickyRoomCoordinator = OnePageStickyRoomCoordinator()
    @State private var stickyRoomPresentation = OnePageStickyRoomPresentation()
    @State private var displayedStickyRoom: Room?
    @State private var isBackToTopVisible = false
    @State private var viewportHeight: CGFloat = 0

    private var searchEditingMode: SearchEditingMode {
        state.modifyReservationParams != nil ? .modifyReservation : .newSearch
    }

    init(searchCriteria: SearchCriteria) {
        self.searchCriteria = searchCriteria
    }

    var body: some View {
        Group {
            CardOverlayScrollView(
                scrollPosition: $scrollPosition,
                onScrollOffsetChanged: { offsetY in
                    stickyRoomCoordinator.updateScrollOffset(offsetY)
                    updateBackToTopVisibility(offsetY: offsetY)
                }
            ) {
                OnePageRoomListPropertyHeroView()
            } content: {
                VStack(spacing: .space.demiXLarge) {
                    searchView
                    OnePageRoomListContent(
                        filterModel: filterModel,
                        searchSheetType: $searchSheetType,
                        expandedRoomTypes: $expandedRoomTypes,
                        searchCriteria: searchCriteria,
                        stickyRoomCoordinator: stickyRoomCoordinator
                    )
                }
                .background(.theme.background.content)
            } stickyHeader: {
                roomListStickyHeader
            }
        }
        .scrollToTop(
            isVisible: isBackToTopVisible,
            scrollPosition: $scrollPosition,
            onTap: {
                analytics.track(event: BookingAnalytics.OnePageRoomList.backToTopCTA)
            }
        )
        .onGeometryChange(for: CGFloat.self, of: \.size.height) { height in
            viewportHeight = height
            updateBackToTopVisibility(
                offsetY: stickyRoomCoordinator.currentScrollOffsetY
            )
        }
        .background(.theme.background.content)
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
            expandedRoomTypes.removeAll()
            stickyRoomCoordinator.reset()
            await fetchRooms()
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.OnePageRoomList.screenViewed
        }
        .trackViewAnalytics(for: .onDisappear) {
            BookingAnalytics.OnePageRoomList.includeTaxesAndFeesFinalState(isEnabled: isIncludeTaxAndFees)
        }
        .onPreferenceChange(QRVCorporateAuthPreference.self) { result in
            switch result {
            case .succeed:
                Task {
                    await fetchRooms()
                }
                snackbar.show(
                    message: LocalizedStringResource.QRV.corporateAuthSucceedMessage.toString(),
                    style: .standard,
                    actions: [.dismiss]
                )
            case .error:
                snackbar.show(
                    message: LocalizedStringResource.QRV.corporateAuthFailedMessage.toString(),
                    style: .error,
                    actions: [.dismiss]
                )
            case .none:
                break
            }
        }
    }

    private var offerClusterCode: String {
        mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
    }

    private var activeStickyRoom: Room? {
        guard let activeRoomType = stickyRoomCoordinator.activeRoomType else {
            return nil
        }

        return filterModel.rooms?.first { $0.type == activeRoomType }
    }

    private var roomListStickyHeader: some View {
        return VStack(spacing: 0) {
            OnePageRoomListStickyHeaderView(
                filterModel: filterModel,
                searchSheetType: $searchSheetType,
                searchCriteria: searchCriteria
            )
            .transaction { transaction in
                transaction.animation = nil
            }
            .onFrameChange(coordinateSpace: .global) { frame in
                stickyRoomCoordinator.updatePageHeader(frame: frame)
            }

            Group {
                if let room = displayedStickyRoom {
                    OnePageRoomListStickyRoomCard(room: room) {
                        collapseStickyRoom(room)
                    }
                    .id(room.type)
                    .background(.theme.background.content)
                    .opacity(stickyRoomPresentation.isVisible ? 1 : 0)
                    .allowsHitTesting(stickyRoomPresentation.isInteractive)
                    .accessibilityHidden(!stickyRoomPresentation.isInteractive)
                }
            }
            .frame(
                height: stickyRoomPresentation.displayedRoomType != nil
                    ? OnePageStickyRoomCoordinator.Constants.stickyHeaderHeight
                    : 0
            )
            .clipped()
        }
        .compositingGroup()
        .shadow(type: .shadow02)
        .onChange(of: stickyRoomCoordinator.activeRoomType, initial: true) { _, _ in
            updateDisplayedStickyRoom()
        }
    }

    private func updateDisplayedStickyRoom() {
        let animation = Animation.easeOut(
            duration: OnePageStickyRoomCoordinator.Constants.animationDuration
        )

        if let room = activeStickyRoom {
            switch stickyRoomPresentation.phase {
            case .hidden, .inserted, .visible:
                var revealGeneration: OnePageStickyRoomPresentation.Generation?
                withTransaction(Transaction(animation: nil)) {
                    displayedStickyRoom = room
                    revealGeneration = stickyRoomPresentation.prepareReveal(
                        roomType: room.type
                    )
                }

                if let revealGeneration {
                    completeStickyRoomReveal(
                        generation: revealGeneration,
                        animation: animation
                    )
                }

            case .disappearing:
                withTransaction(Transaction(animation: nil)) {
                    displayedStickyRoom = room
                }
                withAnimation(animation) {
                    stickyRoomPresentation.prepareReveal(roomType: room.type)
                }
            }
        } else {
            var hideGeneration: OnePageStickyRoomPresentation.Generation?

            withAnimation(animation, completionCriteria: .logicallyComplete) {
                hideGeneration = stickyRoomPresentation.beginHide()
            } completion: {
                guard activeStickyRoom == nil,
                      let hideGeneration
                else { return }

                withTransaction(Transaction(animation: nil)) {
                    if stickyRoomPresentation.finishHide(
                        generation: hideGeneration
                    ) {
                        displayedStickyRoom = nil
                    }
                }
            }
        }
    }

    private func completeStickyRoomReveal(
        generation: OnePageStickyRoomPresentation.Generation,
        animation: Animation
    ) {
        Task { @MainActor in
            await Task.yield()
            guard activeStickyRoom?.type == stickyRoomPresentation.displayedRoomType else {
                return
            }

            withAnimation(animation) {
                stickyRoomPresentation.finishReveal(generation: generation)
            }
        }
    }

    private func collapseStickyRoom(_ room: Room) {
        analytics.track(event: BookingAnalytics.OnePageRoomList.collapseRateListCTA)
        let targetOffset = stickyRoomCoordinator.targetScrollOffset(
            for: room.type
        )
        let animation = Animation.easeOut(
            duration: OnePageStickyRoomCoordinator.Constants.animationDuration
        )
        stickyRoomCoordinator.beginStickyCollapse()

        Task { @MainActor in
            withAnimation(
                animation,
                completionCriteria: .logicallyComplete
            ) {
                expandedRoomTypes.remove(room.type)
                stickyRoomCoordinator.updateExpandedRoomTypes(expandedRoomTypes)

                if let targetOffset {
                    scrollPosition.scrollTo(y: targetOffset)
                }
            } completion: {
                stickyRoomCoordinator.endStickyCollapse()
            }
        }
    }

    private var searchView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            VStack(spacing: 17) {
                OnePageRoomListSearchView(
                    filterModel: filterModel,
                    searchCriteria: searchCriteria,
                    searchSheetType: $searchSheetType
                )
                .environment(\.searchEditingMode, searchEditingMode)
                .padding(.top, .space.demiXLarge)
                if !groupBookingEnvironment.isActiveGroupBooking {
                    HorizontalDivider()
                        .padding(.horizontal, .spaceRole.cardMarginDefault)
                }
            }
            if !groupBookingEnvironment.isActiveGroupBooking {
                Text(.youCanSelectAccessibleRoomOptionsAfterChoosingARoom)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.horizontal, .spaceRole.cardMarginDefault)
            }
            if shouldShowOfferScopePicker {
                RoomListOfferScopePickerView(
                    filterModel: filterModel,
                    offerClusterCode: offerClusterCode
                )
                .padding(.horizontal, .spaceRole.cardMarginDefault)
                .padding(.top, .space.medium)
            }
        }
    }

    private enum BackToTopConstants {
        static let hysteresis: CGFloat = 48
        static let animationDuration: TimeInterval = 0.3
    }

    private func updateBackToTopVisibility(offsetY: CGFloat) {
        guard viewportHeight > 0 else { return }

        let showThreshold = viewportHeight
        let hideThreshold = showThreshold - BackToTopConstants.hysteresis
        let shouldShow = isBackToTopVisible
            ? offsetY >= hideThreshold
            : offsetY >= showThreshold

        guard shouldShow != isBackToTopVisible else { return }

        withAnimation(.easeOut(duration: BackToTopConstants.animationDuration)) {
            isBackToTopVisible = shouldShow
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
            groupBookingEnvironment.bookingCodes,
        ])
    }

    private func fetchRooms() async {
        dataStore.searchCriteriaEditingDelegate?.addOrUpdateToRecentSearches(
            altCustomerId: authEnvironment.altCustomerId
        )
        let propertyId = dataStore.propertyId
        if !propertyId.isEmpty {
            func showError(_ message: String) {
                guard !Task.isCancelled else { return }
                snackbar.show(
                    message: message,
                    icon: .system(type: .alert),
                    style: .error,
                    actions: [.dismiss]
                )
            }

            do {
                try await dataStore
                    .fetchRooms(
                        searchProductOptions: searchCriteria.toSearchProductOptions(
                            isLoggedIn: dataStore.isLoggedIn,
                            groupBookingCodes: groupBookingEnvironment.bookingCodes.isEmpty
                                ? nil
                                : groupBookingEnvironment.bookingCodes
                        ),
                        forceRefresh: true
                    )
                if dataStore.rooms.isEmpty, !groupBookingEnvironment.isActiveGroupBooking {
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

    OnePageRoomListView(searchCriteria: SearchCriteria())
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
        .environment(state)
}
