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
            safeLet(parameters["mbox"], parameters["ncpid"]) {
                environment.activeLauncher = .nativeCampaignPage(contentid: $0, ncpid: $1)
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
