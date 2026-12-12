//
//  AsyncImageCarousel.swift
//  CommonUI
//
//  Created by Paul Kim on 8/12/25.
//

import SwiftUI

/// Carousel component specialized for async images. Uses AsyncImageView for device caching and CDN transformations
public struct AsyncImageCarousel: View {
    
    private let sources: [any ImageURLProviding]
    private let scrollBehavior: CarouselScrollBehavior
    private let cachePolicy: ImageManager.CachePolicy
    private let sizingStrategy: AsyncImageView.SizingStrategy
    
    /// Carousel identity uses array index, not `url`.
    private struct Item {
        let index: Int
        let source: any ImageURLProviding
    }
    
    public init(
        sources: [any ImageURLProviding],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.sources = sources
        self.scrollBehavior = scrollBehavior
        self.cachePolicy = cachePolicy
        self.sizingStrategy = sizingStrategy
    }
    
    public var body: some View {
        let items = sources.enumerated().map { Item(index: $0.offset, source: $0.element) }
        LegacyCarousel(items, id: \.index, scrollBehavior: scrollBehavior) { item in
            AsyncImageView(source: item.source, cachePolicy: cachePolicy, sizingStrategy: sizingStrategy)
        }
    }
}

// MARK: - Extensions

extension AsyncImageCarousel {

    public init(
        marriottImageURLs: [URL?],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: marriottImageURLs.map { MarriottImageSource(url: $0) },
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        marriottImageURLs: [String?],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: marriottImageURLs.map { MarriottImageSource(url: $0) },
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    /// Initialize with direct URL strings that will be loaded without any CDN transformations
    /// - Parameters:
    ///   - urls: The URLs to load directly. No CDN transformations or rendition selection will be applied.
    ///   - scrollBehavior:
    ///   - cachePolicy: Caching policy to use
    ///   - sizingStrategy: 
    public init(
        urls: [String?],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: urls.map { PlainImageURL(url: $0) },
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    /// Initialize with direct URLs that will be loaded without any CDN transformations
    /// - Parameters:
    ///   - urls: The URLs to load directly. No CDN transformations or rendition selection will be applied.
    ///   - scrollBehavior:
    ///   - cachePolicy: Caching policy to use
    ///   - sizingStrategy:
    public init(
        urls: [URL?],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: urls.map { PlainImageURL(url: $0) },
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        marriottImageSources: [MarriottImageSource],
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: marriottImageSources,
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }

}

// MARK: - Preview

#Preview {
    ScrollView {
        GroupBox("Looping w/ frame height") {
            AsyncImageCarousel(
                sources: [
                    PlainImageURL(url: "https://picsum.photos/seed/1/900/600"),
                    PlainImageURL(url: "https://picsum.photos/seed/2/900/600"),
                    PlainImageURL(url: "https://picsum.photos/seed/3/900/600")
                ]
            )
            .frame(height: 200)
        }
        
        GroupBox("Finite w/ aspect ratio constraint") {
            AsyncImageCarousel(
                sources: [
                    PlainImageURL(url: "https://picsum.photos/seed/7/900/600"),
                    PlainImageURL(url: "https://picsum.photos/seed/8/900/600")
                ],
                scrollBehavior: .finite,
            )
            .aspectRatio(2.35, contentMode: .fit)
        }
        
        GroupBox("Finite w/ aspect ratio constraint") {
            AsyncImageCarousel(
                sources: [
                    MarriottImageSource(url: "/marriottassets/Mobile/Native_Apps/BookingOffers/mbv1072884_TwoWomenWalking_final_4000x2250.jpg"),
                    MarriottImageSource(url: URL(string: "/marriottassets/Mobile/Native_Apps/BookingOffers/mbv1072884_TwoWomenWalking_final_4000x2250.jpg"))
                ],
                scrollBehavior: .finite,
            )
            .aspectRatio(2.35, contentMode: .fit)
        }
    }
}
