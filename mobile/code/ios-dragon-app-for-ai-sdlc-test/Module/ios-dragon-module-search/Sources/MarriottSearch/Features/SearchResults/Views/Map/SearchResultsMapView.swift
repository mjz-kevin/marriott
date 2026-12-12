//
//  SearchResultsMapView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import SwiftData
import MapKit
import Common
import CommonUI
import CommonData

extension SearchResults {
    struct MapView: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(ViewModel.self) var viewModel
        @Environment(\.analytics) var tracker
        @Environment(\.snackbar) var snackbar
        @Environment(\.authEnvironment) var authEnvironment
        @State var mapPosition: MapCameraPosition = .automatic
        @State private var cameraDistance: CLLocationDistance = AnnotationView.MapPinPresentation.standardZoomCameraDistanceThreshold
        @State private var zoomMode: AnnotationView.MapPinPresentation.ZoomMode = .standard
        @State private var seenPropertyIds: Set<String> = []
        @State private var wishlistedPropertyIds: Set<String> = []
        
        /// Stores the user-positioned map center; non-nil means "Search this area" is available.
        @State private var mapAreaSearchCenter: CLLocationCoordinate2D?
        /// Controls selection-driven map camera moves after `viewModel.selectedPropertyId` changes.
        /// Advances with `stride()` each time a new property is selected; and `reset()` on new results received.
        /// Once `manual`, `isUserPositioned` treats the session (map camera change) like a user-guided map move flow (alongside `positionedByUser`).
        private enum PropertySelectState: Equatable {
            /// Fresh results received (first enter this screen, refreshed, or "Search this area")
            case initial
            /// The first property will be selected automatically upon new results received
            case auto
            /// Further property selection will be treated as user manually selected.
            case manual
            
            mutating func stride() {
                switch self {
                case .initial:
                    self = .auto
                case .auto:
                    self = .manual
                case .manual:
                    break
                }
            }
            
            mutating func reset() {
                self = .initial
            }
        }
        @State private var propertySelectState: PropertySelectState = .initial
        
        var body: some View {
            @Bindable var viewModel = viewModel
            Map(
                position: $mapPosition,
                selection: $viewModel.selectedPropertyId
            ) {
                if let displayItems = viewModel.displayItems {
                    ForEach(displayItems) { item in
                        if let property = try? sharedEnvironment.propertyStore.propertyOnMainContext(for: item.propertyPersistentId),
                           let name = property.name,
                           let coordinate = property.coordinate,
                           let brand = property.brand {
                            Annotation(
                                name,
                                coordinate: .init(
                                    latitude: coordinate.latitude,
                                    longitude: coordinate.longitude
                                ),
                                anchor: .bottom
                            ) {
                                AnnotationView(
                                    item: item,
                                    property: property,
                                    zoomMode: zoomMode,
                                    interaction: AnnotationView.MapPinPresentation.interaction(
                                        propertyId: property.id,
                                        selectedPropertyId: viewModel.selectedPropertyId,
                                        seenPropertyIds: seenPropertyIds
                                    ),
                                    isInWishlist: wishlistedPropertyIds.contains(property.id),
                                    isUsePoints: searchCriteriaEnvironment.searchCriteria.isUsePoints,
                                    includeTaxAndFees: searchCriteriaEnvironment.searchCriteria.includeTaxAndFees,
                                    checkInDate: searchCriteriaEnvironment.searchCriteria.dates.checkIn
                                )
                            }
                            .tag(item.propertyId)
                        }
                    }
                }
            }
            .overlay(alignment: .bottom) {
                ZStack(alignment: .bottom) {
                    cardStack
                    bottomActionButton
                }
                .animation(.easeInOut, value: viewModel.selectedPropertyId)
                .animation(.easeInOut, value: mapAreaSearchCenter)
            }
            .onMapCameraChange(frequency: .continuous) { context in
                let newMode = AnnotationView.MapPinPresentation.zoomMode(
                    cameraDistance: context.camera.distance
                )
                if newMode != zoomMode {
                    zoomMode = newMode
                }
            }
            .onMapCameraChange(frequency: .onEnd) { context in
                cameraDistance = context.camera.distance
                let newMode = AnnotationView.MapPinPresentation.zoomMode(
                    cameraDistance: context.camera.distance
                )
                if newMode != zoomMode {
                    zoomMode = newMode
                }
                
                guard isUserPositioned else { return }
                
                // Clear selected property and map annotation only when user drag and move the map.
                // Map camera changes triggered from user manually clicks a map annotation are excluded.
                if mapPosition.positionedByUser {
                    viewModel.selectedPropertyId = nil
                }
                
                mapAreaSearchCenter = context.camera.centerCoordinate
            }
            .taskOnChange(of: viewModel.displayItems, initial: true) { oldValue, newValue in
                cameraDistance = AnnotationView.MapPinPresentation.standardZoomCameraDistanceThreshold
                zoomMode = .standard
                seenPropertyIds.removeAll()
                
                // Move camera
                if searchCriteriaEnvironment.searchCriteria.searchFactor == .nearby() {
                    Task {
                        let coordinate = try await CoreLocationService.default.updateCurrentLocation().coordinate
                        moveMap(to: coordinate, animated: false)
                    }
                } else if let coordinate = searchCriteriaEnvironment.searchCriteria.searchFactor.coordinate {
                    // Move to target city
                    moveMap(to: coordinate, animated: false)
                }
                
                // Show error for empty result when "Search this area"
                if let newValue, newValue.isEmpty,
                   isMapAreaSearch {
                    snackbar.show(message: LocalizedStringResource.searchResultsMapAreaNoResultsError.toString(), actions: [.button(title: LocalizedStringResource.searchResultsMapAreaIgnore.toString(), action: {})])
                }
                
                if let newValue, !newValue.isEmpty {
                    // Reset "Search this area" related states
                    mapAreaSearchCenter = nil
                    propertySelectState.reset()
                    // Select pin
                    viewModel.selectedPropertyId = newValue.first?.propertyId
                    if let selectedPropertyId = viewModel.selectedPropertyId {
                        seenPropertyIds.insert(selectedPropertyId)
                    }
                }
                
                await refreshWishlistedPropertyIds(for: newValue)
            }
            .taskOnChange(of: viewModel.selectedPropertyId) { oldValue, newValue in
                if let newValue {
                    seenPropertyIds.insert(newValue)
                }
                if let newValue, newValue != oldValue {
                    Task {
                        let property = try await sharedEnvironment.propertyStore.propertyOnMainContext(for: newValue)
                        if let coordinate = property.coordinate {
                            moveMap(to: .init(latitude: coordinate.latitude, longitude: coordinate.longitude))
                            propertySelectState.stride()
                        }
                    }
                }
            }
            .taskOnChange(of: authEnvironment.altCustomerId, initial: true) { _, _ in
                await refreshWishlistedPropertyIds(for: viewModel.displayItems)
            }
            .taskOnChange(of: searchEnvironment.selectedItem) { oldValue, newValue in
                guard oldValue != nil, newValue == nil else { return }
                await refreshWishlistedPropertyIds(for: viewModel.displayItems)
            }
        }
        
        @ViewBuilder
        var cardStack: some View {
            if viewModel.dataState.isSuccess,
               viewModel.selectedPropertyId != nil {
                CardStack()
            }
        }
        
        @ViewBuilder
        var bottomActionButton: some View {
            if viewModel.selectedPropertyId == nil {
                let isSearchThisArea = mapAreaSearchCenter != nil
                let ctaText: LocalizedStringResource = isSearchThisArea ? .searchResultsSearchThisArea : .searchResultsSwitchToList
                let ctaAction: (() -> Void) = isSearchThisArea ?
                triggerMapAreaSearch :
                {
                    viewModel.scrollPosition = .list
                    tracker.track(event: SearchAnalytics.ListAndMap.switchToListCTA)
                }
                
                PrimaryButton(ctaText, type: .medium, inverse: true) {
                    ctaAction()
                }
                .shadow(type: .shadow01)
                .padding(.bottom, .space.demiXLarge)
            }
        }
        
        func moveMap(to coordinate: CLLocationCoordinate2D, animated: Bool = true) {
            let camera = MapCamera(centerCoordinate: coordinate, distance: cameraDistance)
            withAnimation(animated ? .smooth : nil) {
                mapPosition = .camera(camera)
            }
        }
        
        func refreshWishlistedPropertyIds(for items: [SearchResults.Item]?) async {
            guard let items, let delegate = sharedEnvironment.delegate, !items.isEmpty else {
                wishlistedPropertyIds = []
                return
            }
            let propertyIds = items.map(\.propertyId)
            let inWishlist = await delegate.arePropertiesInWishlist(propertyIds: propertyIds)
            guard !Task.isCancelled else { return }
            wishlistedPropertyIds = Set(
                zip(propertyIds, inWishlist).compactMap { $1 ? $0 : nil }
            )
        }
        
        var isUserPositioned: Bool {
            mapPosition.positionedByUser || propertySelectState == .manual
        }
        
        func triggerMapAreaSearch() {
            guard let center = mapAreaSearchCenter else { return }
            var searchCriteria = searchCriteriaEnvironment.searchCriteria
            searchCriteria.searchFactor = .mapArea(center: center)
            searchCriteria.label = String(localized: .searchResultsMapArea)
            searchCriteriaEnvironment.displayedLabel = nil
            searchCriteriaEnvironment.searchCriteria = searchCriteria
        }
        
        private var isMapAreaSearch: Bool {
            if case .mapArea = searchCriteriaEnvironment.searchCriteria.searchFactor {
                true
            } else {
                false
            }
        }
    }
}
