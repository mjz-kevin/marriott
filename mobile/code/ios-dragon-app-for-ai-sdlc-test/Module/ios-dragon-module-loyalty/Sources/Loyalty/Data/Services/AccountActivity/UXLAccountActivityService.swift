//
//  UXLAccountActivityService.swift
//  Loyalty
//
//  Created by James Kennedy on 5/5/25.
//

import Foundation
import UXL

extension LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery: TwoTokenOperation {
    
}

struct UXLAccountActivityService: AccountActivityService {
    
    let fetcher: ApolloAsync
    
    init(fetcher: ApolloAsync) {
        self.fetcher = fetcher
    }
    
    func fetchAccountActivity(for customerId: String, refreshOnly: Bool = false) -> any AsyncSequence<CustomerAccountActivity, any Error> {
        let query = LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery(customerId: customerId, sort: "-postDate,-startDate", numberOfMonths: 24)
        
        do {
            let sequence = try fetcher.fetchStream(query: query)
                .map { result in
                    guard let data = result.data else { return CustomerAccountActivity() }
                    
                    return CustomerAccountActivity(
                        currentPointBalance: data.customer.loyaltyInformation?.rewards?.currentPointBalance ?? 0,
                        totalNights: data.customer.loyaltyInformation?.rewardsSummary?.yearly?.first??.totalNights ?? 0,
                        activity: data.customer.loyaltyInformation?.mapAccountActivity() ?? [],
                        monthlyRewards: data.customer.loyaltyInformation?.mapRewardsSummary() ?? [],
                    )
                }
            
            return sequence
        } catch {
            return AsyncThrowingStream { continuation in
              continuation.finish(throwing: error)
            }
        }
    }
}


