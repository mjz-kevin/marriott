//
//  PropertyWishlistManager.swift
//  CommonData
//
//  Created by iwang632 on 2025/9/30.
//

import SwiftUI

/// Protocol for managing property wishlist functionality
public protocol PropertyWishlistManager: Sendable, AnyObject {
    /// Checks if a property exists in the user's wishlist
    /// - Parameter propertyId: The unique identifier of the property
    /// - Returns: `true` if the property is in the wishlist, `false` otherwise
    func isPropertyInWishlist(propertyId: String) async -> Bool
    
    /// Checks if multiple properties exist in the user's wishlist
    /// - Parameter propertyIds: The unique identifiers of the properties to check
    /// - Returns: Wishlist membership for each property, in the same order as `propertyIds`
    func arePropertiesInWishlist(propertyIds: [String]) async -> [Bool]
    
    /// Triggers the wishlist management experience for a specific property
    /// - Parameter propertyId: The unique identifier of the property to manage
    func launchWishlistExperience(propertyId: String,  completion: ((String?) -> Void)?)
    
    /// Show the wishlist selection modal for a property
    /// - Parameter propertyId: The property to add/remove from wishlists
    func propertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View
}
