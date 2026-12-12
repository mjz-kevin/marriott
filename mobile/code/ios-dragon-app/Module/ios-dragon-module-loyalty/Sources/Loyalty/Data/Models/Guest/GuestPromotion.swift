//
//  GuestPromotion.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/27.
//

import Common
import CommonUI
import Foundation
import SwiftUI

enum PromotionStatus: String, Sendable {
    case unknown = ""
    case nonMember = "NM"
    case unregistered = "U"
    case inProgress = "IP"
    case someEarnings = "RE"
    case maxAchievement = "RMA"
    case noProgress = "RNP"
    case someProgress = "RSP"
    case promotionEndedMaxAchieve = "PEMA"
    case promotionEndedNoEarnings = "PENE"
    case promotionEndedSomeEarnings = "PEPE"
    
    static let newStatus: [PromotionStatus] = [.nonMember, .unregistered]
    static let registeredStatus: [PromotionStatus] = [.inProgress, .someEarnings, .maxAchievement, .noProgress, .someProgress]
    static let pastStatus: [PromotionStatus] = [.promotionEndedMaxAchieve, .promotionEndedNoEarnings, .promotionEndedSomeEarnings]
    static let achievedStatus: [PromotionStatus] = [.promotionEndedMaxAchieve, .maxAchievement]
}

enum PromotionId: String {
    case nights = "nights"
    case pointsEarned = "HP"
    case nightsAward = "NT"
    case srg = "SRG"
    case eywr = "EYWR"
    case tr23 = "TR23"
    case sn24 = "SN24"
}

enum PromotionOfferDescriptionPartType: String, Codable {
    case short
    case termsAndCondition = "tc"
    case additionalDetails = "additional.details"
    case max
    case details
}

struct GuestPromotion: Sendable, Identifiable, Equatable, Hashable, Codable {
    let id: String
    
    var name: String?
    var title: String?
    
    var ranking: Int?
    var hurdleBalance: Int?
    var hurdleAchieved: Int?
    
    var progressTracked: Bool = false
    var earningLimited: Bool = false
    var autoRegistered: Bool = false
    
    var status: LookupItem?
    var offers: [GuestOffer] = []
    var earnings: [GuestEarning] = []
    var images: [Media] = []
    
    var isNew: Bool {
        PromotionStatus.newStatus.compactMap { $0.rawValue }.contains(status?.code.uppercased() ?? "")
    }
    
    var isRegistered: Bool {
        PromotionStatus.registeredStatus.compactMap { $0.rawValue }.contains(status?.code.uppercased() ?? "")
    }
    
    var isPast: Bool {
        PromotionStatus.pastStatus.compactMap { $0.rawValue }.contains(status?.code.uppercased() ?? "")
    }
    
    var isAchieved: Bool {
        PromotionStatus.achievedStatus.compactMap { $0.rawValue }.contains(status?.code.uppercased() ?? "")
    }
    
    var isNightsPromotion: Bool {
        if let offer: GuestOffer = offers.first {
            return PromotionId(rawValue: offer.hurdleType?.code.lowercased() ?? "") == .nights
        }
        return false
    }
    
    var isNightsTile: Bool {
        let idType: PromotionId? = .init(rawValue: id.prefix(3).uppercased())
        return idType != .srg && !id.contains(PromotionId.eywr.rawValue)
    }
    
    var displayedEndDate: String {
        offers.first?.endDate?.parsedDate?.string(format: .general, dateFormat: "MM/dd/yy") ?? ""
    }
    
    var detailedEndDate: String {
        offers.first?.endDate?.parsedDate?.string(format: .general, dateFormat: "yyyy/MM/dd") ?? ""
    }
    
    var detailedStartDate: String {
        offers.first?.startDate?.parsedDate?.string(format: .general, dateFormat: "yyyy/MM/dd") ?? ""
    }
    
    var offersShortDescription: String? {
        guard let offer: GuestOffer = offers.first else { return nil }
        return offer.descriptions.first { $0.key == .short }?.descriptionText?.securedDescription
    }
    
    var offersDetailsDescription: String? {
        guard let offer: GuestOffer = offers.first,
              let details: String = offer.descriptions.first { $0.key == .details }?.descriptionText?.securedHTMLDescription else { return nil }
        return details.replacingOccurrences(of: "{0}", with: detailedStartDate)
            .replacingOccurrences(of: "{1}", with: detailedEndDate)
    }
    
    var offersTermsAndConditionsDescription: String? {
        guard let offer: GuestOffer = offers.first else { return nil }
        return offer.descriptions.first { $0.key == .termsAndCondition }?.descriptionText
    }
    
    var mainPromotionMedia: Media? {
        guard !images.isEmpty else { return nil }
        return images.first { $0.isValidMedia }
    }
    
    var imageURL: URL? {
        guard let mainPromotionMedia: Media, let imageURLString: String = mainPromotionMedia.imageURLString else { return nil }
        return URL(string: imageURLString)?.securedURL
    }
    
    var displayedTitle: String {
        guard let title: String, !title.isEmpty else { return "" }
        var suffix: String = ""
        if isAchieved {
            suffix = PromotionsOffersModel.Localizable.promotionsTitleSuffixAchieved.localizedString
        }
        
        if isPast {
            suffix = PromotionsOffersModel.Localizable.promotionsTitleSuffixClosed.localizedString
        }
        
        return suffix.isEmpty ? title : "\(title) - \(suffix)"
    }
    
    static func == (lhs: GuestPromotion, rhs: GuestPromotion) -> Bool {
        lhs.id == rhs.id
    }
}

struct GuestOffer: Sendable, Identifiable, Hashable, Codable {
    let id: String
    var name: String?
    var startDate: String?
    var endDate: String?
    var hurdleType: LookupItem?
    var maximumHurdle: Int?
    var descriptions: [OfferDescription] = []
}

struct GuestEarning: Sendable, Hashable, Codable {
    let type: LookupItem?
    let earningDescription: String?
    let quantity: Int?
}

struct OfferDescription: Sendable, Hashable, Codable {
    var key: PromotionOfferDescriptionPartType?
    var descriptionText: String?
}

struct Media: Equatable, Codable, Hashable, Sendable {
    let alternateText: String?
    let imageType: LookupItem?
    let imageURLString: String?
    
    var isValidMedia: Bool {
        imageType?.code == "promotion-hero-image"
    }
}

// mock object for preview
extension GuestPromotion {
    static var mockPromotion: GuestPromotion {
        let offers: [GuestOffer] = [
            .init(id: "HE24A",
                  name: "1K POINTS & 1 ELITE NIGHT/NT SEG 08",
                  startDate: "2024-02-07",
                  endDate: "2025-12-31",
                  hurdleType: .init(code: "nights", description: "", label: "", enumCode: ""),
                  maximumHurdle: 76,
                  descriptions: [
                    .init(key: .details, descriptionText: "<li>Register now, then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>"),
                    .init(key: .max, descriptionText: ""),
                    .init(key: .additionalDetails, descriptionText: ""),
                    .init(key: .short, descriptionText: "Bonus Points? Higher Elite Status? 1,000 Times. Yes."),
                    .init(key: .termsAndCondition, descriptionText: "Registration of your Marriott Bonvoy Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night...")
                  ]),
            .init(id: "SN24A",
                  name: " EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                  startDate: "2024-04-01",
                  endDate: "2026-11-26",
                  hurdleType: .init(code: "stays", description: "", label: "", enumCode: ""),
                  maximumHurdle: 1,
                  descriptions: [
                    .init(key: .details, descriptionText: ""),
                    .init(key: .max, descriptionText: ""),
                    .init(key: .additionalDetails, descriptionText: ""),
                    .init(key: .short, descriptionText: "")
                  ])
        ]
        let earnings: [GuestEarning] = [
            .init(type: .init(code: "HP",
                              description: "",
                              label: "",
                              enumCode: nil),
                  earningDescription: "Rewards Points",
                  quantity: 4000),
            .init(type: .init(code: "NT",
                              description: "",
                              label: "Bonus Elite Nights",
                              enumCode: nil),
                  earningDescription: "test2",
                  quantity: 4)
        ]
        
        let images: [Media] = [
            .init(alternateText: "Test Image", imageType: .init(code: "promotion-image", description: nil, label: nil, enumCode: nil), imageURLString: AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-hero-en34505-45313-square.jpg"),
            .init(alternateText: "Test Image2", imageType: .init(code: "promotion-hero-image", description: nil, label: nil, enumCode: nil), imageURLString: AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-hero-en34505-45313-square.jpg")
        ]
        
        return .init(id: "HE24",
                     name: "Q1 GLOBAL PROMOTION 2024",
                     title: "Test Promotion",
                     ranking: 6595,
                     hurdleBalance: 5,
                     hurdleAchieved: 4,
                     progressTracked: true,
                     earningLimited: true,
                     autoRegistered: false,
                     status: .init(code: "RE", description: "Register Award", label: "", enumCode: ""),
                     offers: offers,
                     earnings: earnings,
                     images: images)
    }
}

extension URL {
    var securedURL: URL? {
        if scheme?.caseInsensitiveCompare("http") == .orderedSame {
            var components: URLComponents? = .init(url: self, resolvingAgainstBaseURL: true)
            components?.scheme = "https"
            return components?.url
        }
        return self
    }
}

extension String {
    var securedDescription: String? {
        // these replacement is from global ios, still need to verify
        self.replacingOccurrences(of: "<br>", with: "")
            .replacingOccurrences(of: "<p>", with: "")
            .replacingOccurrences(of: "</p>", with: "")
            .replacingOccurrences(of: "<ul>", with: "")
            .replacingOccurrences(of: "</ul>", with: "")
            .replacingOccurrences(of: "<li>", with: "•  ")
            .replacingOccurrences(of: "</li>", with: "\n")
            .replacingOccurrences(of: "<strong>", with: "")
            .replacingOccurrences(of: "</strong>", with: "")
            .replacingOccurrences(of: "\n\r\n•", with: "\n\n•")
            .replacingOccurrences(of: "\r\n•", with: "•")
            .replacingOccurrences(of: "\n\r\n", with: "")
    }
    
    var securedHTMLDescription: String? {
            replacingOccurrences(of: "<li>", with: "<li>•  ")
            .replacingOccurrences(of: "</li>", with: "<br></li>")
            .replacingOccurrences(of: "\n\r\n•", with: "\n\n•")
            .replacingOccurrences(of: "\r\n•", with: "•")
            .replacingOccurrences(of: "\n\r\n", with: "")
    }
}
