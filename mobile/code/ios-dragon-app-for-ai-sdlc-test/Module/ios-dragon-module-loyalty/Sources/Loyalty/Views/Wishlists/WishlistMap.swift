//
//  WishlistMap.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/19.
//
import CommonData
import CoreLocation
import Foundation
import MapKit
import SwiftUI

@Observable
final class WishlistMap: @unchecked Sendable {
    static var defaultRegion: MapCameraPosition {
        MapCameraPosition.camera(
            .init(centerCoordinate: CLLocationCoordinate2D(latitude: 35.50, longitude: 103.23),
                  distance: 15000000)
        )
    }
    var wishlist: Wishlist
    /// Currently Selected Map item Identifier
    var selectedMapItemId: String? = nil
    /// Currently Selected property
    var selectedWishlistProperty: PropertyData?
    /// Map Region currently displayed on the map
    var mapRegion: MapCameraPosition
    /// Array of hotels locations to display in the map
    var placeList: [WishlistPlace] = []
    var filteredPlaceList: [WishlistPlace]
    var hasFilteredWishlist: Bool = false
    var showPropertyCard: Bool = false
    var showFilterModal = false
    
    var itemFilterCount: Int = 0
    @ObservationIgnored
    var propertyResultsCount: Int = 0
    var selectedPropertyTypes: [PropertyTypeOption] = []
    var selectedAmenityStringValue: [String] = []
    var previousPropertyTypeSelections: [PropertyTypeOption] = []
    var previousFilterSelections: [PropertyAmenity] = []
    var sectionSelections: [Int] = []
    var filteredProperties = false
    var selectedResetAll = false
    
    @ObservationIgnored
    var filterPropertyList: [PropertyTypeButton] = []
    @ObservationIgnored
    var filterAmenityOptionList: [PropertyAmenity] = []
    var mapOptionList: MapFilterOptionList = .init()
    
    var propertyHeaderSelectionCount: String {
        !previousPropertyTypeSelections.isEmpty ? " (\(previousPropertyTypeSelections.count))" : ""
    }
    
    var showResultButtonTitle: LocalizedStringResource {
        filteredPlaceList.count < 1 ? WishlistScreen.WishlistLocalizable.wishlistMapFiltersNoResultsFoundCtaTitle :
        String(format: WishlistScreen.WishlistLocalizable.wishlistMapFiltersShowFilterResultsCtaTitle.localizedString, String(filteredPlaceList.count)).localizedStringResource
    }
    
    init (mapRegion: MapCameraPosition = WishlistMap.defaultRegion, wishlist: Wishlist) {
        let list = wishlist.properties.map { WishlistPlace(property: $0) }
        self.placeList = list
        self.mapRegion = mapRegion
        self.filteredPlaceList = list
        self.wishlist = wishlist
        self.mapRegion = zoomToFitMapAnnotations()
        configure()
    }
    
    func zoomToFitMapAnnotations() -> MapCameraPosition {
        if placeList.isEmpty || filteredPlaceList.isEmpty {
            return Self.defaultRegion
        }

        let propertyCount: Int = hasFilteredWishlist ? filteredPlaceList.count : placeList.count
        let selectedPlace: [WishlistPlace] = hasFilteredWishlist ? filteredPlaceList : placeList
        
        if propertyCount == 1 {
            return MapCameraPosition.camera(
                .init(centerCoordinate: selectedPlace[0].place.coordinate,
                      distance: 50000)
            )
        } else if propertyCount == 0 {
            return Self.defaultRegion
        }
        
        var topLeftCoord = CLLocationCoordinate2D()
        topLeftCoord.latitude = -90
        topLeftCoord.longitude = 180

        var bottomRightCoord = CLLocationCoordinate2D()
        bottomRightCoord.latitude = 90
        bottomRightCoord.longitude = -180

        if hasFilteredWishlist {
            filteredPlaceList.forEach { place in
                topLeftCoord.longitude = fmin(topLeftCoord.longitude, place.place.coordinate.longitude)
                topLeftCoord.latitude = fmax(topLeftCoord.latitude, place.place.coordinate.latitude)

                bottomRightCoord.longitude = fmax(bottomRightCoord.longitude, place.place.coordinate.longitude)
                bottomRightCoord.latitude = fmin(bottomRightCoord.latitude, place.place.coordinate.latitude)
            }
        } else {
            placeList.forEach { place in
                topLeftCoord.longitude = fmin(topLeftCoord.longitude, place.place.coordinate.longitude)
                topLeftCoord.latitude = fmax(topLeftCoord.latitude, place.place.coordinate.latitude)

                bottomRightCoord.longitude = fmax(bottomRightCoord.longitude, place.place.coordinate.longitude)
                bottomRightCoord.latitude = fmin(bottomRightCoord.latitude, place.place.coordinate.latitude)
            }
        }
        
        let latitude = topLeftCoord.latitude - (topLeftCoord.latitude - bottomRightCoord.latitude) * 0.5
        let longitude = topLeftCoord.longitude + (bottomRightCoord.longitude - topLeftCoord.longitude) * 0.5
        let span = MKCoordinateSpan(
            latitudeDelta: fabs(topLeftCoord.latitude - bottomRightCoord.latitude) * 1.5, // 乘以1.5以增加边距
            longitudeDelta: fabs(topLeftCoord.longitude - bottomRightCoord.longitude) * 1.5
        )

        return MapCameraPosition.camera(
            .init(
                centerCoordinate: CLLocationCoordinate2D(
                    latitude: latitude,
                    longitude: longitude
                ),
                distance: propertyCount == 1 ? 50000 : max(span.latitudeDelta, span.longitudeDelta) * 400000
            )
        )
    }
    
    func setSelectedMapItem(item: WishlistPlace?) {
        if selectedMapItemId != item?.id {
            selectedMapItemId = item?.id
            showPropertyCard = true
            selectedWishlistProperty = item?.property
            if let coordinate = item?.place.coordinate {
                mapRegion = MapCameraPosition.camera(.init(centerCoordinate: coordinate, distance: 50000))
            }
        } else {
            showPropertyCard = false
            selectedMapItemId = nil
        }
    }
    
    func toggleRemoveProperty(_ data: PropertyData) {
        var properties: [PropertyData] = wishlist.properties
        if properties.compactMap({ $0.id }).contains(data.id) {
            properties.removeAll(where: { $0.id == data.id })
            showPropertyCard = false
            selectedMapItemId = nil
        } else {
            properties.append(data)
            setSelectedMapItem(item: filteredPlaceList.first(where: { $0.property.id == data.id }))
        }
        wishlist.properties = properties
    }
    
    func toggleSelectAnnotation(isSelected: Bool, place: WishlistPlace) {
        setSelectedMapItem(item: place)
        showPropertyCard = isSelected
        selectedWishlistProperty = isSelected ? place.property : nil
        if isSelected && !wishlist.isPropertyIn(with: place.property.id) {
            var properties: [PropertyData] = wishlist.properties
            if !properties.compactMap({ $0.id }).contains(place.property.id) {
                properties.append(place.property)
            }
            wishlist.properties = properties
        }
    }

    func configure() {
        let propertyTypes: [PropertyTypeButton] = [
            .init(type: .resort, isEnabled: wishlist.properties.contains { $0.isResort }),
            .init(type: .newHotel, isEnabled: wishlist.properties.contains { $0.newProperty }),
            .init(type: .extendedStay, isEnabled: wishlist.properties.contains { $0.isExtendedStay })
        ]
        
        filterPropertyList = propertyTypes
        
        let enabledFilters: [PropertyAmenity] = PropertyAmenity.allCases.compactMap { amenity in
            let properties: [PropertyData] = wishlist.properties.compactMap { property in
                let filteredAmenity = property.allAmenities.filter { $0.title == amenity.title }
                if !filteredAmenity.isEmpty {
                    return property
                }
                return nil
            }
            if !properties.isEmpty {
                return amenity
            }
            return nil
        }
        
        filterAmenityOptionList = enabledFilters
    }
    
    func isWishlistAmenityListItemSelected(for amenityOption: PropertyAmenity) -> Binding<Bool> {
        .init {
            self.previousFilterSelections.contains(amenityOption)
        } set: { [weak self] newValue in
            guard let self else { return }
            if newValue {
                self.previousFilterSelections.append(amenityOption)
            } else {
                if let index = self.previousFilterSelections.firstIndex(of: amenityOption) {
                    self.previousFilterSelections.remove(at: index)
                }
            }
            self.sectionSelections = self.trackAllAmenities(with: previousFilterSelections)
            self.mapOptionList.updateValueForFilterSections(with: sectionSelections)
            self.selectedAmenityStringValue = previousFilterSelections.map { $0.title }
            self.itemFilterCount = previousFilterSelections.count
            let wishlistAmenities = self.filterAllWishlistProperties()
            self.propertyResultsCount = wishlistAmenities.count
            self.filteredPlaceList = wishlistAmenities.map { WishlistPlace(property: $0) }
        }
    }
    
    private func filterPropertyTypes() -> [PropertyData] {
        let filteredProperties = wishlist.properties.filter { property in
            previousPropertyTypeSelections.contains { selection in
                switch selection {
                case .resort:
                    return property.isResort
                case .extendedStay:
                    return property.isExtendedStay
                case .newHotel:
                    return property.newProperty
                }
            }
        }
        
        // Check if any property has a property type selected but does not meet the criteria
        if filteredProperties.contains(where: { property in
            previousPropertyTypeSelections.contains { selection in
                switch selection {
                case .resort:
                    return !property.isResort
                case .extendedStay:
                    return !property.isExtendedStay
                case .newHotel:
                    return !property.newProperty
                }
            }
        }) {
            // If any property does not meet the criteria, return an empty array
            return []
        }
        // Set the flag indicating that properties were filtered
        self.filteredProperties = !filteredProperties.isEmpty

        return filteredProperties
    }
    
    private func filterAllWishlistProperties() -> [PropertyData] {
        var wishlistProperties: [PropertyData]?
        var wishlistAmenities: [PropertyData]?

        if !previousPropertyTypeSelections.isEmpty {
            wishlistProperties = filterPropertyTypes()
        }

        if !selectedAmenityStringValue.isEmpty {
            wishlistAmenities = filterByAmenityByString()
        }
        
        selectedResetAll = false

        if let wishlistProperties = wishlistProperties {
            if !wishlistProperties.isEmpty {
                guard let wishlistAmenities = wishlistAmenities else {
                    // just return wishlist properties filtered
                    return wishlistProperties
                }
                return Array(Set(wishlistAmenities).intersection(Set(wishlistProperties)))
            } else {
                return wishlistProperties
            }
        } else {
            guard let wishlistAmenities = wishlistAmenities else { return filterByAmenityByString() }
            return wishlistAmenities
        }
    }
    
    private func filterByAmenityByString() -> [PropertyData] {
        wishlist.properties.filter { property in
            selectedAmenityStringValue.allSatisfy { amenity in
                property.allAmenities.contains { $0.title == amenity }
            }
        }
    }
    
    func isWishlistPropertyTypeItemSelected(for propertyType: PropertyTypeOption) -> Binding<Bool> {
        .init { [weak self] in
            guard let self else { return false }
            return self.previousPropertyTypeSelections.contains(propertyType)
        } set: { [weak self] newValue in
            guard let self else { return }
            if newValue {
                self.previousPropertyTypeSelections.append(propertyType)
            } else {
                if let index = self.previousPropertyTypeSelections.firstIndex(of: propertyType) {
                    self.previousPropertyTypeSelections.remove(at: index)
                }
            }
            self.itemFilterCount = previousPropertyTypeSelections.count
            self.selectedPropertyTypes = self.previousPropertyTypeSelections
            if previousPropertyTypeSelections.isEmpty && selectedAmenityStringValue.isEmpty {
                self.filteredPlaceList = self.wishlist.properties.map { WishlistPlace(property: $0) }
            } else {
                let wishlistProperties = filterAllWishlistProperties()
                propertyResultsCount = wishlistProperties.count
                self.filteredPlaceList = wishlistProperties.map { WishlistPlace(property: $0) }
            }
        }
    }
    
    func isEnabled(for amenity: PropertyAmenity) -> Bool {
        !filterAmenityOptionList.contains(amenity)
    }
    
    func isEnabledPropertyType(for propertyType: PropertyTypeOption) -> Bool {
        !filterPropertyList.contains { $0.isEnabled && $0.type == propertyType }
    }
    
    func trackAllAmenities(with selections: [PropertyAmenity]) -> [Int] {
        let amenitiesGroup = mapOptionList.amenitiesGroup
        let activitiesGroup = mapOptionList.activitiesGroup
        let transportationGroup = mapOptionList.transportationGroup
        let businessGroup = mapOptionList.businessEventsGroup
        
        let amenities = selections.filter { amenity in
            amenitiesGroup.contains(amenity)
        }
        
        let activities = selections.filter { activity in
            activitiesGroup.contains(activity)
        }
        
        let transportation = selections.filter { transportation in
            transportationGroup.contains(transportation)
        }
        
        let businessEvents = selections.filter { businessEvents in
            businessGroup.contains(businessEvents)
        }
        
        return [amenities.count, activities.count, transportation.count, businessEvents.count]
    }
    
    func clearAll() {
        filteredProperties = false
        previousPropertyTypeSelections = []
        previousFilterSelections = []
        sectionSelections = []
        filteredPlaceList = placeList
        selectedResetAll = true
        itemFilterCount = 0
        mapOptionList.updateValueForFilterSections(with: [])
    }
    
    func showResults() {
        if selectedResetAll {
            showFilterModal.toggle()
        } else {
            // otherwise we take all properties and filter them.
            discardSelectedMapItem()
            showFilterModal.toggle()
            itemFilterCount = previousFilterSelections.count + previousPropertyTypeSelections.count
        }
        hasFilteredWishlist = !selectedResetAll
        showPropertyCard = false
        selectedWishlistProperty = nil
        mapRegion = zoomToFitMapAnnotations()
    }
    
    func discardSelectedMapItem() {
        showPropertyCard = false
        selectedMapItemId = nil
        selectedWishlistProperty = nil
    }
}

struct WishlistPlace: Sendable, Identifiable, Equatable {
    static func == (lhs: WishlistPlace, rhs: WishlistPlace) -> Bool {
        lhs.id < rhs.id
    }

    var id: String
    var place: Place
    var property: PropertyData

    init(property: PropertyData) {
        id = UUID().uuidString
        self.property = property

        place = Place(id: property.id,
                      name: property.name,
                      latitude: property.latitude ?? 0,
                      longitude: property.longitude ?? 0,
                      selected: false,
                      subTitle1: "",
                      subTitle2: "")
    }
}

struct Place: Sendable, Identifiable, Equatable {
    static func == (lhs: Place, rhs: Place) -> Bool {
        lhs.id == rhs.id
    }
    
    var id: String
    var name: String
    var latitude: Double
    var longitude: Double
    var selected: Bool
    var subTitle1: String
    var subTitle2: String
    var coordinate: CLLocationCoordinate2D {
        didSet {
            self.latitude = coordinate.latitude
            self.longitude = coordinate.longitude
        }
    }

    init(id: String,
         name: String,
         latitude: Double,
         longitude: Double,
         selected: Bool,
         subTitle1: String,
         subTitle2: String) {
        self.id = id
        self.name = name
        self.latitude = latitude
        self.longitude = longitude
        self.selected = selected
        self.subTitle1 = subTitle1
        self.subTitle2 = subTitle2
        self.coordinate = CLLocationCoordinate2D(latitude: latitude, longitude: longitude)
    }
}

extension PropertyData {
    var allAmenities: [WishlistPropertyAmenity] {
        PropertyAmenity.allPropertyAmenities(property: self)
    }
    
    var topAmenities: [WishlistPropertyAmenity] {
        PropertyAmenity.topAmenities(startIndex: 0, itemCount: 2, property: self)
    }
    
    var isExtendedStay: Bool {
        matchingSearchFacets.contains("extended-stay")
    }
}
