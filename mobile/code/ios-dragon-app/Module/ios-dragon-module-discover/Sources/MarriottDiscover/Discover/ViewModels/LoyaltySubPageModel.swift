//
//  LoyaltySubPageModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/5/11.
//

import Foundation

struct LoyaltySubPageModel {
    
    let loyaltyPage: LoyaltyPage?
    let moreChoicesPage: MoreChoicesPage?
    let serverTime: Date?
}

extension LoyaltySubPageModel {
    
    struct LoyaltyPage {
        let carousel: Carousel?
        let pages: [Page]?
    }
    
    struct MoreChoicesPage {
        let title: String?
        let sections: [Section]?
    }
}

extension LoyaltySubPageModel.LoyaltyPage {
    
    enum Page {
        case campaign(CampaignPage)
        case marketing(MarketingPage)
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page {
    
    struct CampaignPage {
        
        let targetId: String?
        let title: String?
        let url: URL?
        let pageName: String?
    }
    
    struct MarketingPage {
        
        let targetId: String?
        let title: String?
        let sections: [Section]?
        let bottomSheet: BottomSheet?
        let pageName: String?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage {
    
    struct Section {
        
        let icon: LoyaltySubPageModel.Icon?
        let title: String?
        let description: String?
        let subSections: [SubSection]?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct BottomSheet {
        
        let title: String?
        let items: [Item]?
        let termsAndCondition: TermsAndCondition?
        let tracking: LoyaltySubPageModel.Tracking?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section {
    
    struct SubSection {
        
        let title: String?
        let cta: LoyaltySubPageModel.Cta?
        let card: Card?
        let tracking: LoyaltySubPageModel.Tracking?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
    
    enum Card {
        case promotionCard([PromotionCard])
        case hotelCard([HotelCard])
        case miniCard([MiniCard])
        case verticalCard([VerticalCard])
        case circularCard([CircularCard])
        case cobrandCard(CobrandCard)
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.MiniCard {
    
    enum Target {
        case openDeeplink(URL?)
        case openBottomSheet(String?)
    }
    
    enum Style {
        case white
        case coral
        case green
        case blue
        case yellow
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.PromotionCard {
    
    enum Tag {
        case regular(LoyaltySubPageModel.Tag)
        case pointsPerNight(Double)
        case auctionQualifier(Double)
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card.CircularCard {
    
    enum Asset {
        case icon(URL?)
        case image(URL?)
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection.Card {
    
    struct CircularCard {
        
        let asset: Asset?
        let overline: String?
        let title: String?
        let target: URL?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct MiniCard {
        
        let style: Style?
        let icon: LoyaltySubPageModel.Icon?
        let title: String?
        let body: String?
        let miniCardTarget: Target?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct HotelCard {
        
        let code: String?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct PromotionCard {
        let tag: Tag?
        let overline: String?
        let title: String?
        let body: String?
        let image: LoyaltySubPageModel.Image?
        let target: URL?
        let ctas: [LoyaltySubPageModel.Cta]?
        let loyaltyStripInd: Bool?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct VerticalCard {
        let tag: LoyaltySubPageModel.Tag?
        let image: LoyaltySubPageModel.Image?
        let overline: String?
        let title: String?
        let target: URL?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct CobrandCard {
        let title: String?
        let body: String?
        let image: LoyaltySubPageModel.Image?
        let cta: LoyaltySubPageModel.Cta?
        let tracking: LoyaltySubPageModel.Tracking?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.BottomSheet {
    
    struct Item {
        
        let icon: LoyaltySubPageModel.Icon?
        let title: String?
        let redeemIdentifier: String?
        let body: Body?
        let cta: LoyaltySubPageModel.Cta?
    }
    
    struct TermsAndCondition {
        
        let title: String?
        let target: URL?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.BottomSheet.Item {
    
    struct Body {
        
        let overline: String?
        let title: String?
        let body: [String?]?
    }
}

extension LoyaltySubPageModel.MoreChoicesPage {
    
    struct Section {
        let title: String?
        let icon: LoyaltySubPageModel.Icon?
        let target: URL?
        let tracking: LoyaltySubPageModel.Tracking?
    }
}

extension LoyaltySubPageModel.LoyaltyPage {
    
    struct Carousel {
        let items: [Item]?
    }
}

extension LoyaltySubPageModel.LoyaltyPage.Carousel {
    
    struct Item {
        let tag: LoyaltySubPageModel.Tag?
        let title: String?
        let body: String?
        let image: LoyaltySubPageModel.Image?
        let cta: LoyaltySubPageModel.Cta?
        let target: URL?
        let endDateTime: Date?
        let tracking: LoyaltySubPageModel.Tracking?
    }
}

// Common Struct ↓
extension LoyaltySubPageModel {
    
    struct Tag {
        
        let icon: Icon?
        let text: String?
    }

    struct Cta {
        
        let text: String?
        let target: URL?
    }

    struct Image {
        
        let url: URL?
    }

    struct Icon {
        
        let url: URL?
    }

    struct Tracking {
        
        let lane: String?
        let type: String?
        let msg: String?
    }
}
