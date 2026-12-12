//
//  BonvoyTabBarItem.swift
//  DragonApp
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI
import CommonUI

// MARK: - Bonvoy Tab Bar Item
/// App-specific implementation of TabBarItem for DragonApp navigation
enum BonvoyTabBarItem: Int, TabBarItem {
    case home
    case discover
    case trips
//    case wishlists
    case account
    
    var icon: TabBarIcon {
        switch self {
        case .home: return .asset(name: "TabBarIcons/Home")
        case .discover: return .asset(name: "TabBarIcons/Discover")
        case .trips: return .asset(name: "TabBarIcons/Trips")
//        case .wishlists: return .asset(name: "TabBarIcons/Wishlist")
        case .account: return .asset(name: "TabBarIcons/Account")
        }
    }
    
    var selectedIcon: TabBarIcon {
        switch self {
        case .home: return .asset(name: "TabBarIcons/HomeSelected")
        case .discover: return .asset(name: "TabBarIcons/DiscoverSelected")
        case .trips: return .asset(name: "TabBarIcons/TripsSelected")
//        case .wishlists: return .asset(name: "TabBarIcons/WishlistSelected")
        case .account: return .asset(name: "TabBarIcons/AccountSelected")
        }
    }
    
    var alternateIcon: TabBarIcon? {
        switch self {
        case .discover: return .asset(name: "TabBarIcons/DiscoverArrowUp")
        default: return nil
        }
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .home: return Localizable.tabHome
        case .discover: return Localizable.tabDiscover
        case .trips: return Localizable.tabTrips
//        case .wishlists: return Localizable.tabWishlists
        case .account: return Localizable.tabAccount
        }
    }
    
    // MARK: - Localizable
    struct Localizable {
        static var tabHome: LocalizedStringResource {
            .init(
                "tab_home",
                defaultValue: "Home",
                table: "TabBar",
                comment: "Tab bar home button"
            )
        }
        
        static var tabDiscover: LocalizedStringResource {
            .init(
                "tab_discover",
                defaultValue: "Discover",
                table: "TabBar",
                comment: "Tab bar discover button"
            )
        }
        
        static var tabTrips: LocalizedStringResource {
            .init(
                "tab_trips",
                defaultValue: "Trips",
                table: "TabBar",
                comment: "Tab bar trips button"
            )
        }
        
//        static var tabWishlists: LocalizedStringResource {
//            .init(
//                "tab_wishlists",
//                defaultValue: "Wishlists",
//                table: "TabBar",
//                comment: "Tab bar wishlists button"
//            )
//        }
        
        static var tabAccount: LocalizedStringResource {
            .init(
                "tab_account",
                defaultValue: "Account",
                table: "TabBar",
                comment: "Tab bar account button"
            )
        }
    }
}
