//
//  AccountRootNavigation.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/6/25.
//

import SwiftUI
import CommonUI
import SafariServices

enum AccountRootNavigation: Hashable, Sendable {
    case profile
    case nightsActivity
    case benefits(_ tier: LoyaltyTier? = nil, isFromLoyaltyCard: Bool = false)
    case rewards
    case giftCards(_ presentNudge: Bool = false)
    case accountActivity
    case lifetimeStatus
    case promotionsAndOffers
    case promotionDetail(_ promotion: GuestPromotion, shouldAutoRegister: Bool = false)
    case promotionLoader(_ promotionID: String)
    case wrapWebview(_ url: URL, useFragmentWebView: Bool = false)
    case authenticateWebView(_ url: URL)
    case hotelDetail(_ propertyCode: String)
}

enum WebNav: Hashable {
    // TODO:  This will need to be configured correctly.
    static let internalBaseUrl = URL(string: "https://www.marriott.com.cn")
    
    case marriottWebView(url: String)
    case externalWebView(url: String)
    case placeholder
    
    var urlString: String {
        switch self {
        case .marriottWebView(let url): return "\(Self.internalBaseUrl?.absoluteString ?? "")\(url)"
        case .externalWebView(let url): return url
        case .placeholder: return "https://placehold.co"
        @unknown default: return "Unknown URL"
        }
    }
    
    var url: URL? {
        switch self {
        case .marriottWebView(let url):
            return Self.internalBaseUrl?.appendingPathComponent(url, conformingTo: .internetLocation)
        default:
            return URL(string: urlString)
        }
    }
}

extension WebNav: NavigationDestination {
    var view: some View {
        if let url = self.url {
            WrappedWebView(url: url)
        } else {
            Text(verbatim: "Bad URL:")
        }
    }
}
