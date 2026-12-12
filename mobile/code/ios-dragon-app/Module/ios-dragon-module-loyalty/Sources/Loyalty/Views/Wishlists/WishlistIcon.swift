//
//  WishlistIcon.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/20.
//
import SwiftUI

enum WishlistIcon: String, Sendable, Hashable {
    case mapAnnotationSelected = "MapPinSelected"
    case mapAnnotationUnSelected = "MapPinUnselected"
    
    var image: Image {
        Image(rawValue, bundle: .module)
    }
    
    var imageName: String {
        rawValue
    }
    
    var imageSize: CGSize {
        switch self {
        case .mapAnnotationSelected:
            return CGSize(width: 29, height: 41)
        case .mapAnnotationUnSelected:
            return CGSize(width: 22, height: 32)
        }
    }
}
