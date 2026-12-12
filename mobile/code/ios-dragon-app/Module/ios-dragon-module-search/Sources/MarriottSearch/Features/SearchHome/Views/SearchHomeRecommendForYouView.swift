//  RecommandForYouView.swift
//  MarriottShop
//
//  Created by Tao on 2025/10/17.
//

import Common
import SwiftUI
import CommonUI
import MBoxes
import CommonData

extension SearchHome {
    struct RecommendForYouView: View {
        @Environment(\.openURL) var openURL
        @Environment(\.analytics) var tracker
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @State private var webURL: URL?
        
        let bigCardModels: [RecommendForYouModel]
        let smallCardModels: [RecommendForYouModel]
        
        let maxCountForBigCardInMultipleLane = 3
        
        init(models: [RecommendForYouModel]) {
            if models.count <= 5 {
                bigCardModels = models
                smallCardModels = []
            } else {
                bigCardModels = Array(models.prefix(maxCountForBigCardInMultipleLane))
                smallCardModels = Array(models.dropFirst(maxCountForBigCardInMultipleLane))
            }
        }
        
        var body: some View {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.SearchHome.recommendForYou)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                InfiniteBigCardView(models: bigCardModels)
                if !smallCardModels.isEmpty {
                    smallCardsView(smallCardModels)
                }
            }
            .scrollClipDisabled()
            .scrollIndicators(.never)
            .sheet(item: $webURL) { url in
                WrappedWebView(url: url)
            }
        }

        private func openLink(_ url: URL) {
            if url.isWebURL {
                webURL = url
            } else {
                openURL(url)
            }
        }
        
        @ViewBuilder
        func smallCardsView(_ models: [RecommendForYouModel]) -> some View {
            ScrollView(.horizontal) {
                LazyHStack(spacing: .space.large) {
                    ForEach(Array(models.enumerated()), id: \.offset) { (offset, model) in
                        BlurLargeCardView(
                            tagIcon: model.tag?.icon,
                            tag: model.tag?.title,
                            imageURL: model.imageURL,
                            title: LocalizedStringResource(stringLiteral: model.headlineText ?? "")
                        )
                        .frame(width: 171)
                        .shadow(type: .shadow01)
                        .onTapGesture {
                            if let destination = model.destinationURL {
                                openLink(destination)
                            }
                            tracker.track(event: SearchAnalytics.RecommendForYou.merchandising(lane: Mbox.Name.CNAPP_RecommendForYou_iOS.rawValue,
                                                                                               tracking: model.tracking,
                                                                                               position: offset + maxCountForBigCardInMultipleLane + 1,
                                                                                               type: .click,
                                                                                               loggedIn: sharedEnvironment.loyaltyInfo != nil))
                        }.onScrollVisibilityChange(threshold: 0.1, {
                            if $0 {
                                tracker.track(event: SearchAnalytics.RecommendForYou.merchandising(lane: Mbox.Name.CNAPP_RecommendForYou_iOS.rawValue,
                                                                                                   tracking: model.tracking,
                                                                                                   position: offset + maxCountForBigCardInMultipleLane + 1,
                                                                                                   type: .load,
                                                                                                   loggedIn: sharedEnvironment.loyaltyInfo != nil))
                            }
                        })
                    }
                }
                .scrollTargetLayout()
            }
            .scrollTargetBehavior(.viewAligned)
            .fixedSize(horizontal: false, vertical: true)
        }
    }
}

extension SearchHome.RecommendForYouView {
    struct BlurLargeCardView: View {
        let tagIcon: Icon?
        let tag: LocalizedStringResource?
        let imageURL: URL?
        let title: LocalizedStringResource
        
        init(
            tagIcon: Icon? = nil,
            tag: LocalizedStringResource? = nil,
            imageURL: URL? = nil,
            title: LocalizedStringResource
        ) {
            self.tagIcon = tagIcon
            self.tag = tag
            self.imageURL = imageURL
            self.title = title
        }
        
        var body: some View {
            SmallVerticalCardView(
                tagIcon: tagIcon,
                tag: tag,
                imageURL: imageURL,
                title: title,
                background: {
                    AsyncImageView.BasicView(imageURL) { phase in
                        switch phase {
                        case .success(let image):
                            image.resizable().aspectRatio(contentMode: .fill)
                        default:
                            SkeletonImage()
                        }
                    }
                    .blur(radius: 5)
                    .overlay(.theme.gradientOverlay.default)
                }
            )
            .environment(\.smallVerticalCardHeroAspectRatio, 1)
            .environment(\.smallVerticalCardViewBorderColor, .clear)
            .environment(
                \.smallVerticalCardViewTitleLineLimit,
                 TextLineLimitation(
                    number: 2,
                    reservesSpace: true
                 )
            )
            .environment(\.smallHeroViewImageOverlayStyle, AnyShapeStyle(.clear))
            .environment(\.smallVerticalCardViewTitleForegroundStyle, AnyShapeStyle(.theme.text.defaultInverse))
            .environment(\.isSmallHeroViewTagStickingEdge, false)
        }
    }

}

extension SearchHome.RecommendForYouView {
    struct InfiniteBigCardView: View {
        @Environment(\.openURL) var openURL
        @Environment(\.analytics) var tracker
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @State private var webURL: URL?
        @State private var didiURL: URL?
        
        let section: Int
        var leadingViewId: Int { models.count * section / 2 - models.count / 2 }
        var trailingViewId: Int { models.count * section / 2 + models.count / 2 }
        
        @State var mainScrollPosition = ScrollPosition()
        @State var appeared: Bool = false
        
        let models: [RecommendForYouModel]
        
        init(models: [RecommendForYouModel]) {
            self.section = switch models.count {
            case 1: 1
            case 2: 16
            case 3: 10
            default: 10
            }
            self.models = models
        }
        
        var body: some View {
            ScrollView(.horizontal) {
                LazyHStack(spacing: .space.large) {
                    ForEach(0..<section * models.count, id: \.self) { index in
                        let model = models[index % models.count]
                        SearchStandardLayeredCard(
                            tag: model.tag?.title,
                            tagIcon: model.tag?.icon,
                            title: model.headlineText.flatMap(LocalizedStringResource.init(stringLiteral:)),
                            backgroundImageURL: model.imageURL
                        )
                        .aspectRatio(1, contentMode: .fill)
                        .containerRelativeFrame(.horizontal)
                        .onTapGesture {
                            if let destination = model.destinationURL {
                                if DidiAuthenticator.isDidiDestinationURL(with: destination.absoluteString) {
                                    didiURL = destination
                                    
                                } else {
                                    openLink(destination)
                                }
                            }
                            tracker.track(event: SearchAnalytics.RecommendForYou.merchandising(lane: Mbox.Name.CNAPP_RecommendForYou_iOS.rawValue,
                                                                                               tracking: model.tracking,
                                                                                               position: (index % models.count) + 1,
                                                                                               type: .click,
                                                                                               loggedIn: sharedEnvironment.loyaltyInfo != nil))
                        }
                        .onScrollVisibilityChange(threshold: 0.1, {
                            if $0 {
                                tracker.track(event: SearchAnalytics.RecommendForYou.merchandising(lane: Mbox.Name.CNAPP_RecommendForYou_iOS.rawValue,
                                                                                                   tracking: model.tracking,
                                                                                                   position: (index % models.count) + 1,
                                                                                                   type: .load,
                                                                                                   loggedIn: sharedEnvironment.loyaltyInfo != nil))
                            }
                        })
                    }
                    
                    if 1 < section {
                        Color.clear
                            .aspectRatio(1, contentMode: .fill)
                            .containerRelativeFrame(.horizontal)
                    }
                }
                .scrollTargetLayout()
            }
            .fixedSize(horizontal: false, vertical: true)
            .scrollTargetBehavior(.viewAligned)
            .defaultScrollAnchor(.center)
            .scrollPosition($mainScrollPosition)
            .onScrollPhaseChange { oldPhase, newPhase, context in
                guard appeared else { return }
                guard !newPhase.isScrolling else { return }
                
                let viewWidth = context.geometry.containerSize.width
                guard 0 < viewWidth, 1 < models.count else { return }
                
                let count = models.count
                let centerX = context.geometry.visibleRect.midX
                let viewid = Int((centerX - context.geometry.contentInsets.leading) / (viewWidth + CGFloat.space.large))

                switch viewid {
                case ..<leadingViewId:
                    withAnimation(nil) {
                        mainScrollPosition.scrollTo(id: trailingViewId / count * count + viewid % count)
                    }
                case trailingViewId...:
                    withAnimation(nil) {
                        mainScrollPosition.scrollTo(id: leadingViewId / count * count + viewid % count)
                    }
                default: break
                }
            }
            .onAppear { appeared = true }
            .environment(\.isStandardLayeredCardTagStickingEdge, false)
            .sheet(item: $webURL) { url in
                WrappedWebView(url: url)
            }
            .sheet(item: $didiURL) { url in
                if let delegate = searchEnvironment.searchDelegate {
                    BonvoyNavigationStack {
                        AnyView(delegate.sharedDidiSeamlessView(for: url))
                    }
                    .snackbarContainer()
                }
            }
        }

        private func openLink(_ url: URL) {
            if url.isWebURL {
                webURL = url
            } else {
                openURL(url)
            }
        }
    }
}

extension ThemeStyle.GradientOverlay {
    static var shop: LinearGradient {
        LinearGradient(
            colors: [ColorPaletteToken.Standard.neutral00.colorValue.opacity(0),
                     ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55),
                     ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55)],
            startPoint: .top,
            endPoint: .bottom
        )
    }
}

#Preview {
    ScrollView {
        SearchHome.RecommendForYouView(
            models: (1...12).map({ index in
                RecommendForYouModel(
                    offerTag: "\(index)",
                    imageURL: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
                    headlineText: "alsdfjlkasdfjalsdjflasjdflakssdf23d",
                    destinationURL: nil,
                    category: nil,
                    analyticsCategory: nil,
                    analyticsName: nil,
                    metaTags: nil,
                    offerExpirationDate: nil
                )
            })
        )
    }
    .safeAreaPadding(.horizontal, 16)
}
