//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/21.
//  

import Foundation
import SwiftUI
import CommonUI
import MBoxes
import CommonData

extension SearchHome {
    struct HeroView: View {
        @Environment(\.openURL) var openURL
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.analytics) var tracker
        
        @State private var didiURL: URL?
        
        @AppStorage("FirstInstallOnboardingSeenKey") private var hasCompletedFirstInstallOnboarding = false
        private var homeMerchandisingTaskId: String {
            let memberKey = sharedEnvironment.loyaltyInfo?.memberNumber ?? "_guest_"
            return "\(memberKey)|\(hasCompletedFirstInstallOnboarding)"
        }
        
        @State var homeHero: HeroModel = HeroModel(
            hero: SearchHome.HeroModel.HeroItem(
                analyticsName: "XiamenDefaultHero1225",
                analyticsCategory: "booking",
                category: nil,
                metaTags: "global",
                layoutHint: .hero_Image,
                headlineText: nil,
                imageURL: URL(bundleImageName: "SearchHome/homeHeroFallback"),
                callToActionText: nil,
                destinationURL: nil,
                callToActionText2: NSLocalizedString("homeHeroFallbackTag", tableName: "SearchHome", bundle: .module, comment: ""),
                destinationURL2: URL(string: "marriottcn://mobile?fid=SR&ct=Hongkong"),
                callToActionImageName2: "location",
                offerExpirationDate: .distantFuture
            ),
            altSearch: []
        )
        
        var body: some View {
            ContentView(
                title: homeHero.hero?.title.flatMap(LocalizedStringResource.init(stringLiteral:)),
                primaryButtonText: homeHero.hero?.primaryButtonText.flatMap(LocalizedStringResource.init(stringLiteral:)),
                tertiaryButtonText: homeHero.hero?.tertiaryButtonText.flatMap(LocalizedStringResource.init(stringLiteral:)),
                tag: homeHero.hero?.tag.flatMap(LocalizedStringResource.init(stringLiteral:)),
                image: homeHero.hero?.imageURL,
                primaryAction: {
                    openHeroDestination(homeHero.hero?.primaryButtonDestination)
                    tracker.track(event: SearchAnalytics.Hero.merchandising(lane: Mbox.Name.CNAPP_HomeHero_iOS.rawValue,
                                                                            tracking: homeHero.hero?.tracking,
                                                                            position: 1,
                                                                            type: .click,
                                                                            loggedIn: sharedEnvironment.loyaltyInfo != nil))
                },
                tertiaryAction: {
                    openHeroDestination(homeHero.hero?.tertiaryButtonDestination)
                    tracker.track(event: SearchAnalytics.Hero.merchandising(lane: Mbox.Name.CNAPP_HomeHero_iOS.rawValue,
                                                                            tracking: homeHero.hero?.tracking,
                                                                            position: 1,
                                                                            type: .click,
                                                                            loggedIn: sharedEnvironment.loyaltyInfo != nil))
                },
                tagAction: {
                    openHeroDestination(homeHero.hero?.tagDestination)
                    tracker.track(event: SearchAnalytics.Hero.merchandising(lane: Mbox.Name.CNAPP_HomeHero_iOS.rawValue,
                                                                            tracking: homeHero.hero?.tracking,
                                                                            position: 1,
                                                                            type: .click,
                                                                            loggedIn: sharedEnvironment.loyaltyInfo != nil))
                },
                extentContent: {
                    searchFiltersView(homeHero.altSearches)
                }
            )
            .homeHeroViewStyle({
                switch homeHero.hero?.layoutHint ?? .hero_Image {
                case .hero_OfferPlacement: return .largeTitle
                default: return .central
                }
            }())
            .aspectRatio(1, contentMode: .fit)
            .transaction { t in t.animation = nil }
            .taskOnChange(of: homeMerchandisingTaskId, initial: true) {_, _ in
                try? await fetch()
            }
            .sheet(item: $didiURL) { url in
                if let delegate = searchEnvironment.searchDelegate {
                    BonvoyNavigationStack {
                        AnyView(delegate.sharedDidiSeamlessView(for: url))
                    }
                    .snackbarContainer()
                }
            }
            .onAppear {
                if let tracking = homeHero.hero?.tracking {
                    tracker.track(event: SearchAnalytics.Hero.merchandising(lane: Mbox.Name.CNAPP_HomeHero_iOS.rawValue,
                                                                            tracking: tracking,
                                                                            position: 1,
                                                                            type: .load,
                                                                            loggedIn: sharedEnvironment.loyaltyInfo != nil))
                }
            }
        }
        
        @ViewBuilder
        func searchFiltersView(_ altSearches: [HeroModel.AltSearch]) -> some View {
            if !altSearches.isEmpty {
                FlowLayout(
                    horizontalAlignment: .center,
                    isHorizontalSpaceFilled: false,
                    maxRows: 2
                ) {
                    ForEach(Array(altSearches.enumerated()), id: \.offset) { (offset, search) in
                        if let text = search.callToActionText {
                            let image = search.callToActionImageName
                                .flatMap(Icon.init(name:))
                                .flatMap(Image.icon(_:))
                            OverlayButton(
                                LocalizedStringResource(stringLiteral: text),
                                image: image,
                                isOnScrim: true
                            ) {
                                openHeroDestination(search.destinationURL)
                                tracker.track(event: SearchAnalytics.Hero.clickCategoryButton(loggedIn: sharedEnvironment.loyaltyInfo != nil,
                                                                                              linkDescription: text))
                                tracker.track(event: SearchAnalytics.Hero.merchandising(lane: Mbox.Name.CNAPP_HomeHero_iOS.rawValue,
                                                                                        tracking: homeHero.hero?.tracking,
                                                                                        position: offset + 1,
                                                                                        type: .click,
                                                                                        loggedIn: sharedEnvironment.loyaltyInfo != nil))
                            }
                        }
                    }
                }
                .clipped()
            }
        }
        
        private func openHeroDestination(_ destination: URL?) {
            guard let destination else { return }
            if DidiAuthenticator.isDidiDestinationURL(with: destination.absoluteString) {
                didiURL = destination
            } else {
                openURL(destination)
            }
        }
    }
}

extension SearchHome.HeroView {
    func fetch() async throws {
        async let altSearchBaseModel: ContentBaseModel<SearchHome.HeroModel.AltSearch> = Mbox.shared.fetchMBox(
            with: .init(name: .CNAPP_Home_AltSearch_iOS)
        )
        let heroBaseModel: ContentBaseModel<SearchHome.HeroModel.HeroItem> = try await Mbox.shared.fetchMBox(
            with: .init(name: .CNAPP_HomeHero_iOS)
        )
        let hero: SearchHome.HeroModel.HeroItem? = heroBaseModel.lineupItems?.first?.sourceContent?.first
        let altSearch: [SearchHome.HeroModel.AltSearch] = (try? await altSearchBaseModel)?.lineupItems?.first?.sourceContent ?? []
        
        guard let hero,  Date.now <= (hero.offerExpirationDate ?? .distantFuture) else { return }
        
        withAnimation {
            homeHero = SearchHome.HeroModel(hero: hero, altSearch: altSearch)
        }
    }
}

extension Icon {
    init?(name: String?) {
        switch name {
        case "resort": self = Icon.hospitality(type: .resort)
        case "spa": self = Icon.hospitality(type: .spa)
        case "golf": self = Icon.hospitality(type: .golf)
        case "beach": self = Icon.hospitality(type: .beach)
        case "tennis": self = Icon.hospitality(type: .tennis)
        case "pool": self = Icon.hospitality(type: .pool)
        case "new": self = Icon.hospitality(type: .new)
        case "casino": self = Icon.hospitality(type: .casino)
        case "charging stations": self = Icon.hospitality(type: .ev_charging_station)
        case "family friendly": self = Icon.hospitality(type: .family_travel)
        case "ski": self = Icon.hospitality(type: .skiing)
        case "star": self = Icon.system(type: .star_outline)
        case "luxury": self = Icon.hospitality(type: .luxury)
        case "homes and villas": self = Icon.hospitality(type: .homes___villas)
        case "location": self = Icon.hospitality(type: .location)
        default: return nil
        }
    }
}

extension URL {
    init?(bundleImageName: String) {
        self.init(string: "bundleimage:///" + bundleImageName)
    }
}
