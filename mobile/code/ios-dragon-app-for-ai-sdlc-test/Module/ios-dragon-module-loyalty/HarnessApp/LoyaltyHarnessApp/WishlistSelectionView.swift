//
//  WishlistSelectionView.swift
//  LoyaltyHarnessApp
//
//  Simplified wishlist selection for testing cross-module functionality
//

import SwiftUI
import CommonUI
import CommonData
import Loyalty

struct WishlistSelectionView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.colorTheme) var colorTheme
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    
    let propertyId: String
    var completion: ((String?) -> Void)?
    
    // Create a mock property for testing
    private var mockProperty: PropertyData {
        PropertyData.property(with: propertyId)
    }
    
    var body: some View {
        NavigationStack {
            // Show the actual WishlistAddPropertyView
            WishlistAddPropertyView(property: mockProperty) { message in
                completion?(message)
            }
        }
    }
}

extension PropertyData {
    public static func property(with propertyId: String) -> PropertyData {
        PropertyData(
            id: propertyId,
            name: "",
            contact: nil,
            brandCode: "",
            brandName: "",
            reviewCount: 0,
            starRating: 0,
            gmtOffset: "",
            currency: "",
            openingDate: "",
            newProperty: false,
            latitude: 0,
            longitude: 0,
            maxNumberInRooms: 0,
            mobileKeyEnabled: false,
            bookable: true,
            hasSpa: true,
            hasGolf: true,
            hasFitness: true,
            isResort: true,
            hasUniquePropertyLogo: false,
            imagesByCategory: [PropertyImageCategory.preferred: [PropertyImage.preferredImage(with: "")]],
            matchingSearchFacets: [""],
            descriptions: []
        )
    }
}

extension PropertyImage {
    static func preferredImage(with urlPath: String) -> PropertyImage {
        PropertyImage(name: "",
                      title: "",
                      marketingCaption: "",
                      alternateText: "",
                      urls: [.classic : urlPath])
    }
}

#Preview {
    NavigationStack {
        WishlistSelectionView(propertyId: "BJSJS")
    }
}
