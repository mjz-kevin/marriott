//
//  CarouselVisibility.swift
//  Carousel
//
//  Created by Tao on 2026/4/26.
//

import Foundation
import SwiftUI

public struct CarouselVisibility: Equatable, Sendable {
    public let scrollGeometry: ScrollGeometry
    public let frame: CGRect
    
    public var isVisible: Bool {
        frame.intersects(scrollGeometry.visibleRect)
    }
    
    public var visiblePercentage: Double {
        guard isVisible, 0 < frame.width else { return 0 }
        let visableRect = frame.intersection(scrollGeometry.visibleRect)
        return visableRect.width / frame.width
    }
}

extension ContainerValues {
    @Entry var carouselVisibilityObserver: (@MainActor (CarouselVisibility) -> Void)? = nil
    @Entry var id: CarouselItemID? = nil
    @Entry var index: Int = 0
}

struct CarouselSelectionPreference: PreferenceKey {
    nonisolated(unsafe) public static let defaultValue: CarouselIndex? = nil
    
    static func reduce(value: inout CarouselIndex?, nextValue: () -> CarouselIndex?) {
        value = nextValue()
    }
}
