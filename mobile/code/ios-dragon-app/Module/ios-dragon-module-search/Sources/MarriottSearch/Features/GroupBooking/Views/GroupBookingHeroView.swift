//
//  GroupBookingHeroView.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/17.
//  
//
    

import Foundation
import SwiftUI
import CommonUI

extension GroupBooking.Screen {
    struct HeroView: View {
        @Environment(\.safeAreaInsets) private var safeAreaInsets
        @Environment(\.dismiss) private var dismiss

        let imageURLs: [URL]
        let tracker: GroupBookingHeaderTracker
        @State private var lastCarouselIndex: Int?

        /// Aligns with `CardOverlayScrollView` `initialOverlap` on event landing so dots sit above the sheet.
        private let cardOverlayOverlap: CGFloat = 24

        var body: some View {
            Group {
                if imageURLs.isEmpty {
                    Color.clear
                        .background {
                            fallback
                        }
                } else {
                    AdaptiveCarousel(isInfinity: false, spacing: 0) {
                        imageViews
                    }
                }
            }
            .overlay {
                Color.theme.gradientOverlay.default
                    .scaleEffect(y: 0.6, anchor: .bottom)
                    .allowsHitTesting(false)
            }
            .carouselIndicators(
                imageURLs.count > 1 ? .dots : .none,
                padding: EdgeInsets(
                    top: 0,
                    leading: 0,
                    bottom: cardOverlayOverlap + .space.large,
                    trailing: 0
                )
            )
            .frame(maxWidth: .infinity)
            .aspectRatio(375.0 / 328.0, contentMode: .fill)
            .clipped()
            .onPreferenceChange(CarouselStatePreferenceKey.self) { state in
                if let change = GroupBooking.Tracking.carouselSwipeChange(
                    previousIndex: lastCarouselIndex,
                    currentIndex: state?.index,
                    imageCount: imageURLs.count
                ) {
                    tracker.trackCarouselSwipe(
                        fromIndex: change.fromIndex,
                        toIndex: change.toIndex,
                        imageCount: imageURLs.count
                    )
                }
                if let currentIndex = state?.index {
                    lastCarouselIndex = currentIndex
                }
            }
        }
        
        private var imageViews: some View {
            ForEach(Array(imageURLs.enumerated()), id: \.offset) { index, item in
                AsyncImageView(url: item, failure: { _ in
                    fallback
                })
                .containerRelativeFrame(.horizontal)
                .id(index)
            }
        }
        
        private var fallback: some View {
            Image("Fallback/fallback_image_group_booking_header", bundle: .module)
                .resizable()
                .scaledToFill()
        }
    }
}
