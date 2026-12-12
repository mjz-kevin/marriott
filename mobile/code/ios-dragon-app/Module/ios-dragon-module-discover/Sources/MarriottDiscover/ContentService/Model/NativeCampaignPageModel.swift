//
//  NativeCampaignPageModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/4.
//

import Foundation
import MBoxes
import Common
import CommonData

struct NativeCampainPageModel: MboxComponent {
    
    let tracking: Tracking?
    let ncpid: String?
    let heroBanner: [HeroBanner]?
    let headline: String?
    let body: String?
    let content: [Content]?
    let termsAndConditions: [TermsAndCondition]?
    let callToAction: CallToAction?
    let offerExpirationDate: Date?
}

extension NativeCampainPageModel {
    
    struct HeroBanner: MboxComponent {
        
        let image: URL?
    }
    
    struct Content: MboxComponent {
        
        let type: `Type`
        let sectionName: String?
        let cards: [Card]?
        
        init(from decoder: Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)
            self.type = try container.decode(`Type`.self, forKey: .type)
            self.sectionName = try container.decodeIfPresent(String.self, forKey: .sectionName)
            
            switch self.type {
            case .bannerCard:
                self.cards = try container.decodeIfPresent([BannerCard].self, forKey: .cards)?.map { .banner($0) }
            case .gridCard:
                self.cards = try container.decodeIfPresent([GridCard].self, forKey: .cards)?.map { .grid($0) }
            }
        }
    }
    
    struct TermsAndCondition: MboxComponent {
        
        let headline: String?
        let destination: URL?
    }
    
    struct CallToAction: MboxComponent {
        
        let copy: String?
        let destination: URL?
        let tracking: Tracking?
    }
}

extension NativeCampainPageModel.Content {
    
    enum `Type`: String, MboxComponent {
        
        case bannerCard
        case gridCard
    }
    
    enum Card: MboxComponent {
        
        case banner(BannerCard)
        case grid(GridCard)
    }
    
    struct BannerCard: MboxComponent {
        
        let tracking: Tracking?
        let image: URL?
        let headline: String?
        let body: String?
        @Convert<EmptyToNil> var label: String?
        let destination: URL?
    }
    
    struct GridCard: MboxComponent {
        let tracking: Tracking?
        let image: URL?
        let headline: String?
        let destination: URL?
    }
}
