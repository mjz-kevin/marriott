// The Swift Programming Language
// https://docs.swift.org/swift-book

import SwiftUI
import MBoxes
import Common
import CommonData

extension DiscoverModule: DeeplinkModule {
    
    public func handleDeeplink(url: URL) -> Bool {
        switch url.fidName?.lowercased() {
        case "ncp":
            let parameters = url.lowercasedQueryParameters
            safeLet(parameters["mbox"], parameters["ncpid"]) {mbox, ncpid in
                // Dismiss NCP before routing an in-app deeplink so auth layers are not stacked
                // and torn down out of order when Search opens its fullScreenCover.
                environment.activeLauncher = nil
                DispatchQueue.main.async {
                    self.environment.activeLauncher = .nativeCampaignPage(contentid: mbox, ncpid: ncpid)
                }
            }
        case "dailypos":
            environment.activeLauncher = .dailyPoster
            
        case "discover":
            environment.activeLauncher = nil
            
            let parameters = url.lowercasedQueryParameters
            if let tab = (parameters["tab"]?.lowercased()).flatMap(DiscoverTab.init(rawValue:)) {
                discoverTab = tab
                
                guard let section = parameters["section"]?.lowercased() else { return true }
                
                switch discoverTab {
                case .inspiration:
                    let position = InspirationView.Position.init(rawValue: section)
                    inspirationScrollAnchor = ScrollPosition(id: position)
                case .loyalty:
                    loyaltyContentId = section
                case .brands:
                    let tier = BrandTier.init(shortName: section)
                    brandsScrollAnchor = ScrollPosition(id: tier)
                }
            }
        default:
            environment.activeLauncher = nil
            return false
        }
        return true
    }
}
