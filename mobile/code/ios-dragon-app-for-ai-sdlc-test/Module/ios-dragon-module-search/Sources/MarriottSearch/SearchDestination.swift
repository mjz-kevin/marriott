//
//  SearchDestination.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/19.
//  

import Foundation
import CommonUI
import CommonData

enum SearchDestination: Hashable {
    case searchResult
    
    case hotelDetail(propertyId: String)
    
    case locationDetail(property: Property)
    
    case hotelImageGalleryScreen(property: Property, selectedCategory: Property.Media.Category?)
    
    case offerDetails(offerId: String, property: Property?)
    
    case amenitiesList(property: Property)
    
    case diningList(restaurants: [Property.Restaurant])
    
    case diningDetail(restaurant: Property.Restaurant)
    
    case attractionsScreen(property: Property)
    
    case transportationScreen(property: Property)
    
    case accessibilityScreen(property: Property)
    
    case fitnessScreen(property: Property)
    
    case housekeepingScreen(content: String)
    
    case spaScreen(property: Property)
    
    case roomList(propertyId: String)

    case promotionDetail(promotionId: String, shouldAutoRegister: Bool)
}

extension BonvoyNavigationControl {
    func navigateToHotelDetail(propertyId: String) {
        push(SearchDestination.hotelDetail(propertyId: propertyId))
    }
    
    func navigateToHotelImageGallery(property: Property, selectedCategory: Property.Media.Category?) {
        push(SearchDestination.hotelImageGalleryScreen(property: property, selectedCategory: selectedCategory))
    }
    
    func navigateToLocationDetail(property: Property) {
        push(SearchDestination.locationDetail(property: property))
    }
    
    func navigateToOfferDetail(property: Property?, offerId: String, defaultImageIndex: Int) {
        push(
            SearchDestination.offerDetails(
                offerId: offerId, property: property
            )
        )
    }
    
    func navigateToDiningList(restaurants: [Property.Restaurant]) {
        push(SearchDestination.diningList(restaurants: restaurants))
    }
    
    func navigateToDiningDetail(restaurant: Property.Restaurant) {
        push(SearchDestination.diningDetail(restaurant: restaurant))
    }
    
    func navigateToAmenitiesList(property: Property) {
        push(SearchDestination.amenitiesList(property: property))
    }
    
    func navigateToAttractions(property: Property) {
        push(SearchDestination.attractionsScreen(property: property))
    }
    
    func navigateToTransportation(property: Property) {
        push(SearchDestination.transportationScreen(property: property))
    }
    
    /// Navigate to accessibility screen
    func navigateToAccessibility(property: Property) {
        push(SearchDestination.accessibilityScreen(property: property))
    }
    
    func navigateToFitness(property: Property) {
        push(SearchDestination.fitnessScreen(property: property))
    }
    
    func navigateToHousekeeping(content: String) {
        push(SearchDestination.housekeepingScreen(content: content))
    }
    
    func navigateToSpa(property: Property) {
        push(SearchDestination.spaScreen(property: property))
    }

    func navigateToPromotionDetail(promotionId: String, shouldAutoRegister: Bool) {
        push(SearchDestination.promotionDetail(promotionId: promotionId, shouldAutoRegister: shouldAutoRegister))
    }
}
