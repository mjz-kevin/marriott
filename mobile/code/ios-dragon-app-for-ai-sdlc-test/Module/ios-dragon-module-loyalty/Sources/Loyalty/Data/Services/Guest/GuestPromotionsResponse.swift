//
//  GuestPromotionsResponse.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/3.
//

import Foundation

struct GuestPromotionsResponse: Codable {
    let promotions: [Promotion]?
    let links: [Link]?
    let promotionsDescriptions: [PromotionDescription]?
    let promotionsMedia: [PromotionMedia]?
    let promotionsOffersDescriptions: [PromotionOfferDescription]?
    let messages: [InfoMessage]?

    struct Promotion: Codable {
        let id: String
        let name: String?
        var ranking: Int?
        var hurdleBalance: Int?
        var state: State?
        var progressTracked: Bool?
        var earningLimited: Bool?
        var autoRegistered: Bool?
        var hurdleAchieved: Int?
        var offers: [Offer]?
        var earnings: [Earning]?
    }

    struct State: Codable {
        let code: String
        let description: String?
        let lookup: String?

        var toLookupItem: LookupItem {
            .init(code: code, description: description, label: lookup, enumCode: nil)
        }
    }

    struct Offer: Codable {
        let id: String
        let name: String?
        let startDate: String?
        let endDate: String?
        let hurdleType: LookupType?
        let maximumHurdle: Int?
    }

    struct LookupType: Codable {
        let code: String
        let description: String?
        let lookup: String?

        var toLookupItem: LookupItem {
            .init(code: code, description: description, label: lookup, enumCode: nil)
        }
    }

    struct Earning: Codable {
        let type: LookupType?
        let description: String?
        let quantity: Int?
    }

    struct Link: Codable {
        let id: String?
        let rel: String?
        let href: String?
    }

    struct PromotionDescription: Codable {
        let id: String
        let href: String?
        let name: String?
        let descriptions: [String]?
        let links: [Link]?
    }

    struct PromotionMedia: Codable {
        let id: String
        let href: String?
        let dataSource: String?
        let images: [MediaImage]?
    }

    struct MediaImage: Codable {
        let name: String?
        let url: String?
        let alternateText: String?
        let type: LookupType?
        let links: [Link]?
        let total: Int?
    }

    struct PromotionOfferDescription: Codable {
        let id: String
        let href: String?
        let descriptions: [OfferDescriptionKeyValuePair]?
        let links: [Link]?
        let dataSource: String?
    }

    struct OfferDescriptionKeyValuePair: Codable {
        let key: String
        let value: String?
    }
    
    struct InfoMessage: Codable {
        let type: String?
        let field: String?
        let message: String?
    }

    enum CodingKeys: String, CodingKey {
        case promotions
        case links
        case promotionsDescriptions = "promotions.descriptions"
        case promotionsMedia = "promotions.media"
        case promotionsOffersDescriptions = "promotions.offers.descriptions"
        case messages
    }
}

extension GuestPromotionsResponse {
    var guestPromotions: [GuestPromotion]? {
        promotions?.compactMap { promotion in
            guard let title: String = self.promotionsDescriptions?.first(where: { $0.id.hasPrefix(promotion.id) })?.name,
                    !title.isEmpty else { return nil }
            let images: [Media]? = promotionsMedia?.first { $0.id.hasPrefix(promotion.id) }?
                .images?.compactMap {
                Media(alternateText: $0.alternateText,
                      imageType: $0.type?.toLookupItem,
                      imageURLString: $0.url)
            }
            guard !((images?.filter { $0.isValidMedia })?.isEmpty ?? true) else { return nil }

            let status: LookupItem? = promotion.state?.toLookupItem
            let offers: [GuestOffer]? = promotion.offers?.compactMap { offer in
                let hurdleType: LookupItem? = offer.hurdleType?.toLookupItem
                let descriptions: [OfferDescription]? = promotionsOffersDescriptions?.first {
                    $0.id.hasPrefix(promotion.id)
                }?.descriptions?.compactMap {
                    if let type: PromotionOfferDescriptionPartType = .init(rawValue: $0.key) {
                        return .init(key: type, descriptionText: $0.value)
                    }
                    return nil
                }
                return GuestOffer(id: offer.id,
                                  name: offer.name,
                                  startDate: offer.startDate,
                                  endDate: offer.endDate,
                                  hurdleType: hurdleType,
                                  maximumHurdle: offer.maximumHurdle,
                                  descriptions: descriptions ?? [])
            }
            let earnings: [GuestEarning]? = promotion.earnings?.compactMap { earning in
                    .init(type: earning.type?.toLookupItem,
                          earningDescription: earning.description,
                          quantity: earning.quantity)
            }

            return GuestPromotion(id: promotion.id,
                                  name: promotion.name,
                                  title: title,
                                  ranking: promotion.ranking,
                                  hurdleBalance: promotion.hurdleBalance,
                                  hurdleAchieved: promotion.hurdleAchieved,
                                  progressTracked: promotion.progressTracked ?? false,
                                  earningLimited: promotion.earningLimited ?? false,
                                  autoRegistered: promotion.autoRegistered ?? false,
                                  status: status,
                                  offers: offers ?? [],
                                  earnings: earnings ?? [],
                                  images: images ?? [])
        }
    }
    
    var displayedMessage: String? {
        messages?.first { $0.type == "user" }?.message
    }
}
