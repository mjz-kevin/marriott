//
//  DiscoverModuleDelegate.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/8/26.
//  

import Foundation
import SwiftUI
import Common
import CommonData
import CoreLocation

/// Protocol for communicating Discover module events and data to other modules
public protocol DiscoverModuleDelegate: AnyObject {
    func propertyWishlistManager() -> any PropertyWishlistManager
    func sharedDidiSeamlessView(for url: URL) -> any View
}
