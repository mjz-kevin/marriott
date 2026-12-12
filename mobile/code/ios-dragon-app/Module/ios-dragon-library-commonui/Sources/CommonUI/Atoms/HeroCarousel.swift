//
//  HeroCarousel.swift
//  CommonUI
//
//  Created by Paul Kim on 8/12/25.
//

import SwiftUI
import Common

public struct HeroCarousel: View {
    
    private let sources: [any ImageURLProviding]
    private let scrollBehavior: CarouselScrollBehavior
    private let tag: String?
    private let action: Action?
    private let cachePolicy: ImageManager.CachePolicy
    private let sizingStrategy: AsyncImageView.SizingStrategy
    
    public init(
        sources: [any ImageURLProviding],
        tag: String? = nil,
        action: Action? = nil,
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.sources = sources
        self.scrollBehavior = scrollBehavior
        self.tag = tag
        self.action = action
        self.cachePolicy = cachePolicy
        self.sizingStrategy = sizingStrategy
    }
    
    public var body: some View {
        AsyncImageCarousel(sources: sources, scrollBehavior: scrollBehavior, cachePolicy: cachePolicy, sizingStrategy: sizingStrategy)
            .overlay {
                Color.theme.gradientOverlay.default
                    .scaleEffect(y: 0.6, anchor: .bottom)
                    .allowsHitTesting(false)
            }
            .overlay {
                ZStack {
                    if let tag {
                        Text(tag)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .padding(.space.medium)
                            .background(.theme.solidOverlay.blur)
                            .blurBackground(.regular)
                            .cornerRadius(.borderRadius.medium)
                            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                            .allowsHitTesting(false)
                    }
                    if let action {
                        Button {
                            action.action()
                        } label: {
                            Image.icon(action.icon, size: .small, renderingMode: .template)
                        }
                        .foregroundStyle(.theme.icon.defaultInverse)
                        .padding(.space.medium)
                        .background(.theme.solidOverlay.blur)
                        .blurBackground(.regular)
                        .cornerRadius(.borderRadius.medium)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
                    }
                }
                .padding(.spaceRole.cardMarginDefault)
            }
            .carouselIndicators(.dots)
    }
    
    public struct Action {
        public let icon: Icon
        public let action: () -> Void

        public init(
            icon: Icon,
            action: @escaping () -> Void
        ) {
            self.icon = icon
            self.action = action
        }
    }
}

extension HeroCarousel {

    /// Convenience initializer for String URLs
    public init(
        urls: [String?],
        tag: String? = nil,
        action: Action? = nil,
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: urls.map { PlainImageURL(url: $0) },
            tag: tag,
            action: action,
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        urls: [URL?],
        tag: String? = nil,
        action: Action? = nil,
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: urls.map { PlainImageURL(url: $0) },
            tag: tag,
            action: action,
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        marriottImageURLs: [URL?],
        tag: String? = nil,
        action: Action? = nil,
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: marriottImageURLs.map { MarriottImageSource(url: $0) },
            tag: tag,
            action: action,
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        marriottImageURLs: [String?],
        tag: String? = nil,
        action: Action? = nil,
        scrollBehavior: CarouselScrollBehavior = .looping,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: AsyncImageView.SizingStrategy = .responsive
    ) {
        self.init(
            sources: marriottImageURLs.map { MarriottImageSource(url: $0) },
            tag: tag,
            action: action,
            scrollBehavior: scrollBehavior,
            cachePolicy: cachePolicy,
            sizingStrategy: sizingStrategy
        )
    }
    
    public init(
        marriottImageSources: [MarriottImageSource],
        tag: String? = nil,
        action: Action? = nil,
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

#Preview {
    ScrollView {
        VStack {
            HeroCarousel(
                sources: [
                    PlainImageURL(url: "https://picsum.photos/seed/1/900/600"),
                    PlainImageURL(url: "https://picsum.photos/seed/2/900/600"),
                    PlainImageURL(url: "https://picsum.photos/seed/3/900/600")
                ],
                tag: "Hello",
                action: .init(icon: .system(type: .heart_outline)) {
                    print("tapped")
                }
            )
            .carouselIndicators(.dots)
            .frame(maxWidth: .infinity)
            .aspectRatio(2.35, contentMode: .fit)
            
            HeroCarousel(
                sources: [
                    PlainImageURL(url: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor"),
                    PlainImageURL(url: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-blue-bar-21304-81612:Classic-Hor"),
                    PlainImageURL(url: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Ver")
                ],
                tag: "Hello",
                action: .init(icon: .system(type: .heart_outline)) {
                    print("tapped")
                }
            )
            .carouselIndicators(.dots)
            .frame(maxWidth: .infinity)
            .aspectRatio(2.35, contentMode: .fit)
        }
        .padding()
    }
    
}
