//
//  MainEnvironment+DeepLink.swift
//  DragonApp
//
//  Created by Tao on 2026/9/11.
//  

import Foundation
import CommonData

extension MainEnvironment {
    var forceTabSelectCollection: [String: BonvoyTabBarItem] {
        [
            "pr": .account,
            "prdt": .account,
            "prrg": .account,
            "aa": .account,
            "hp": .home,
            "ya": .account,
            "bop": .home,
            "discover": .discover
        ]
    }
    
    func handleDeeplink(url: URL) {
        if let name = url.fidName?.lowercased(), let tab = forceTabSelectCollection[name] {
            selectedTab = tab
        }

        let modules = DeeplinkManager.shared.deeplinkModules
        var handled = false
        
        for module in modules {
            handled = module.handleDeeplink(url: url) || handled
        }
        
        switch url.fidName?.lowercased() {
        case "web":
            if let dest = url.queryParameters.first(where: { $0.key.lowercased() == "url" })?.value ?? nil, let target = URL(string: dest), target.isWebURL {
                handleDeeplink(url: target)
            }
        default:
            if !handled, url.isWebURL {
                webURL = url
            } else {
                webURL = nil
            }
            break
        }
    }
}
