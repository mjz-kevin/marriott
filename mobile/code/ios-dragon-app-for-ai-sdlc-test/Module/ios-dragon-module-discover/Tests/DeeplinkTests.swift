//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/11/24.
//  

import Testing
import Foundation
import Common
import CommonData
@testable import MarriottDiscover

@Suite("DeeplinkTests")
@MainActor struct DeeplinkTests {
    
    let discoverModule = DiscoverModule(customerId: nil, configuration: DiscoverModuleConfiguration())
    
    @Test func `test deeplink to ncp`() async {
        let deeplink = URL(string: "marriottcn://mobile?fid=ncp&mbox=mboxName&ncpid=ncpid2333")!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        switch discoverModule.environment.activeLauncher {
        case .nativeCampaignPage(let contentid, let ncpid) where contentid == "mboxName" && ncpid == "ncpid2333":
            #expect(Bool(true))
        default: #expect(Bool(false))
        }
    }
    
    @Test(arguments: ["marriottcn://mobile?fid=dailypos", "marriottcn://mobile?fid=DAILYPOS"])
    func `test deeplink to daily poster`(_ string: String) async {
        let deeplink = URL(string:  string)!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        switch discoverModule.environment.activeLauncher {
        case .dailyPoster: #expect(Bool(true))
        default: #expect(Bool(false))
        }
    }
    
    @Test func `test deeplink to inspiration without section`() async {
        let deeplink = URL(string: "marriottcn://mobile?fid=discover&tab=ins")!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        #expect(discoverModule.discoverTab == .inspiration)
        #expect(discoverModule.inspirationScrollAnchor == nil)
    }
    
    @Test(arguments: ["marriottcn://mobile?fid=discover&tab=ins&section=destination", "marriottcn://mobile?fid=DISCOVER&tab=INS&section=DESTINATION"])
    func `test deeplink to inspiration with section`(_ string: String) async {
        let deeplink = URL(string: string)!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        #expect(discoverModule.discoverTab == .inspiration)
        #expect(discoverModule.inspirationScrollAnchor == .init(id: InspirationView.Position.destination))
    }
    
    @Test(arguments: ["marriottcn://mobile?fid=discover&tab=br", "marriottcn://mobile?fid=DISCOVER&tab=BR"])
    func `test deeplink to brands without section`(_ string: String) async {
        let deeplink = URL(string: string)!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        #expect(discoverModule.discoverTab == .brands)
        #expect(discoverModule.brandsScrollAnchor == nil)
    }

    @Test func `test unrelated deeplink does not clear active launcher`() async {
        let deeplinkNCP = URL(string: "marriottcn://mobile?fid=ncp&mbox=mboxName&ncpid=ncpid2333")!
        discoverModule.handleDeeplink(url: deeplinkNCP)

        let deeplinkSR = URL(string: "marriottcn://mobile?fid=sr&ct=shanghai")!
        let isHandled = discoverModule.handleDeeplink(url: deeplinkSR)

        #expect(!isHandled)
        switch discoverModule.environment.activeLauncher {
        case .nativeCampaignPage(let contentid, let ncpid) where contentid == "mboxName" && ncpid == "ncpid2333":
            #expect(Bool(true))
        default:
            #expect(Bool(false))
        }
    }

    @Test(arguments: ["lux", "pre", "sele", "longst", "LUX", "PRE", "SELE", "LONGST"])
    func `test deeplink to brands with section`(_ section: String) async {
        let deeplink = URL(string: "marriottcn://mobile?fid=discover&tab=br&section=\(section)")!
        
        let isHandled = discoverModule.handleDeeplink(url: deeplink)
        #expect(isHandled)
        #expect(discoverModule.discoverTab == .brands)
        #expect(discoverModule.brandsScrollAnchor == .init(id: BrandTier(shortName: section.lowercased())!))
    }
}
