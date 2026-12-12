//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/21.
//  

import Foundation
import Common
import CommonData
import MBoxes

extension SearchHome {
    struct HeroModel: MboxComponent {
        let hero: HeroItem?
        let altSearch: [AltSearch]
        
        init(hero: HeroItem?, altSearch: [AltSearch]) {
            self.hero = hero
            self.altSearch = altSearch
        }
        
        var altSearches: [AltSearch] {
            switch hero?.layoutHint {
            case .hero_AltSearchBottom: return altSearch
            default: return []
            }
        }
    }
}

extension SearchHome.HeroModel {
    struct HeroItem: MboxComponent {
        let analyticsName: String?
        let analyticsCategory: String?
        let category: String?
        let metaTags: String?
        let layoutHint: LayoutHint?
        let headlineText: String?
        let imageURL: URL?
        let callToActionText: String?
        let destinationURL: URL?
        let callToActionText2: String?
        let destinationURL2: URL?
        let callToActionImageName2: String?
        let offerExpirationDate: Date?
        
        var title: String? {
            switch layoutHint {
            case .hero_OfferPlacement: return headlineText
            case .hero_ImageAndHeadline: return headlineText
            case .hero_AltSearchBottom: return headlineText
            default: return nil
            }
        }
        
        var primaryButtonText: String? {
            switch layoutHint {
            case .hero_ImageAndHeadline: return callToActionText2
            default: return nil
            }
        }
        
        var primaryButtonDestination: URL? {
            switch layoutHint {
            case .hero_ImageAndHeadline: return destinationURL2
            default: return nil
            }
        }
        
        var tertiaryButtonText: String? {
            switch layoutHint {
            case .hero_OfferPlacement: return callToActionText
            default: return nil
            }
        }
        
        var tertiaryButtonDestination: URL? {
            switch layoutHint {
            case .hero_OfferPlacement: return destinationURL
            default: return nil
            }
        }
        
        var tag: String? {
            switch layoutHint {
            case .hero_OfferPlacement: return callToActionText2
            case .hero_Image: return callToActionText2
            default: return nil
            }
        }
        
        var tagDestination: URL? {
            switch layoutHint {
            case .hero_OfferPlacement: return destinationURL2
            case .hero_Image: return destinationURL2
            default: return nil
            }
        }
        
        var tracking: Tracking? {
            let trackingCategory = category?.nilIfBlank() ?? analyticsCategory
            if analyticsName == nil, trackingCategory == nil, metaTags == nil { return nil }
            return Tracking(analyticsName: analyticsName, analyticsCategory: trackingCategory, metaTags: metaTags)
        }
    }

    struct AltSearch: MboxComponent {
        let callToActionText: String?
        let callToActionImageName: String?
        let destinationURL: URL?
    }
}

extension SearchHome.HeroModel.HeroItem {
    enum LayoutHint: String, MboxComponent {
        case hero_OfferPlacement
        case hero_Image
        case hero_ImageAndHeadline
        case hero_AltSearchBottom
    }
}

