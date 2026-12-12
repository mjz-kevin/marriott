//
//  DiscoverEnvironment.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/10/28.
//

import Observation
import Foundation
import SwiftUI
import UXL
import CommonData
import Common

@MainActor
@Observable
class DiscoverEnvironment {
    
    var activeLauncher: DiscoverNavigationLauncher?
}

enum DiscoverNavigationLauncher: Identifiable {
    var id: String { UUID().uuidString }
    
    case nativeCampaignPage(contentid: String, ncpid: String)
    
    case dailyPoster
}

// MARK: - Preset data for Preview
struct DiscoverPreviewModifier: PreviewModifier {
    private let fetcher = try! ApolloGQLService(
        configuration: ApolloGQLServiceConfiguration(url: "https://www.marriott.com", clientId: "", clientSecret: ""),
        credentialManager: CredentialManagerActor.mockStorage
    )

    private var sharedEnvironment: SharedEnvironment {
        SharedEnvironment(fetcher: fetcher, currencyExchanger: .init())
    }
    
    func body(content: Content, context: Void) -> some View {
        content
            .environment(\.loyaltyTier, LoyaltyTier.member)
            .environment(sharedEnvironment)
            .environment(\.fetcher, fetcher)
            .environment(\.locale, Locale(identifier: "zh-Hans"))
            .environment(\.openURL, OpenURLAction { url in
                print("Discover Preview OpenURL: \(url)")
                return .handled
            })
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    static var discover: Self = .modifier(DiscoverPreviewModifier())
}
