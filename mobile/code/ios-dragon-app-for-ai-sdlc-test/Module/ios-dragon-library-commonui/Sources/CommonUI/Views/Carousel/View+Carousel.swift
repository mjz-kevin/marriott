//
//  View+Carousel.swift
//  CommonUI
//
//  Created by Tao on 2026/4/29.
//  

import SwiftUI

extension View {
    public func showCarouselIndicator(_ show: Bool) -> some View {
        self.environment(\.isCarouselIndicatorShowing, show)
    }
    
    public func carouselViewAligned(_ aligned: Bool) -> some View {
        self.environment(\.isCarouselViewAligned, aligned)
    }
    
    public func carouselPrelayoutMultiplier(_ multiplier: CGFloat) -> some View {
        self.environment(\.carouselPrelayoutMultiplier, multiplier)
    }
    
    public func carouselScrolled(_ timeInterval: TimeInterval) -> some View {
        modifier(AutoScrollingCarouselViewModifier(timeInterval: timeInterval))
    }
    
    public func onScrollVisibilityChange(_ observer: @MainActor @escaping (CarouselVisibility) -> Void) -> some View {
        self.containerValue(\.carouselVisibilityObserver, observer)
    }
    
    public func onCarouselSelectionChange(perform action: @escaping (CarouselIndex?) -> Void) -> some View {
        onPreferenceChange(CarouselSelectionPreference.self, perform: action)
    }
}
