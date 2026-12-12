//
//  LocalCMSService.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/5/14.
//

import Foundation
import Apollo
import ApolloSQLite

final class LocalCMSService: CMSService {
    
    private let apolloClient: ApolloClient = ApolloClient(url: URL(string: LocalCMSService.localCMSUrl)!)
    
    func fetch(query: DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery) async -> LoyaltySubPageModel? {
        let response = try? await self.apolloClient.fetch(query: query)
        return response?.data?.cncms.asLoyaltySubPageModel
    }
}

private extension LocalCMSService {
    
    private static var localCMSUrl: String {
#if DEBUG
        let environment = UserDefaults.standard.string(forKey: "com.marriott.localCMSEnvironment")
        ?? "dxp-dev.marriott.com.cn"
        return "https://\(environment)/api/subgraph"
#else
        "https://dxp.marriott.com.cn/api/subgraph"
#endif
    }
}

final class MockCMSService: CMSService {
    func fetch(query: DiscoverUXLGraph.IOSChinaLoyaltySubTabQuery) async -> LoyaltySubPageModel? {
        LoyaltySubPageModel.fallBack
    }
}
