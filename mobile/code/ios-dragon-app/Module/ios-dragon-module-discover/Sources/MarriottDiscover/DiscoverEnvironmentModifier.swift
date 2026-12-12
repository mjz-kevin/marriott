//
//  DiscoverEnvironmentModifier.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/10/28.
//

import SwiftUI
import UXL

public extension View {
    /// Adds shop navigation capability to the view hierarchy
    /// Similar to authEnvironment() in UXL, this modifier enables sheet-based navigation
    /// for shop flows with different entry points
    
    @ViewBuilder
    @MainActor
    func discoverEnvironment(_ discoverModule: DiscoverModule) -> some View {
        modifier(DiscoverEnvironmentWithSheetModifier(discoverModule: discoverModule))
    }
}

struct DiscoverEnvironmentWithSheetModifier: ViewModifier {
    @Environment(\.authEnvironment) var authEnvironment
    
    let discoverModule: DiscoverModule
    
    func body(content: Content) -> some View {
        @Bindable var discoverEnvironment = discoverModule.environment
        
        content
            .fullScreenCoverWithAuth(item: $discoverEnvironment.activeLauncher, environment: authEnvironment) { launcher in
                Group {
                    switch launcher {
                    case let .nativeCampaignPage(contentid, ncpid):
                        discoverModule.campaignScreen(mbox: contentid, ncpid: ncpid)
                        
                    case .dailyPoster:
                        DailyPosterScreen()
                            .environment(\.discoverModule, discoverModule)
                            .environment(\.dismissAction, {
                                discoverModule.environment.activeLauncher = nil
                            })
                    }
                }
            }
    }
}
