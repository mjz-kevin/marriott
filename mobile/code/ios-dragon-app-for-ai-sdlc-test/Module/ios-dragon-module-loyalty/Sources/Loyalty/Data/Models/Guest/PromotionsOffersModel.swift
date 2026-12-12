//
//  PromotionsOffersModel.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/30.
//

import Common
import CommonData
import Foundation
import SwiftUI

@MainActor
class BasePromotionModel: Sendable, @preconcurrency Identifiable {
    let promotion: GuestPromotion

    var id: String {
        promotion.id
    }

    var title: String = ""
    var displayedTitle: String {
        promotion.displayedTitle
    }
    // registered promotion and past promotion
    var expirationDate: String = ""
    var pointsEarned: Int?
    var nightsAward: Int?

    var showProgressBar: Bool = false
    var progressBarLabel: String = ""
    var progressBarValue: Float = 0.0

    var showPointsTile: Bool = true
    var showNightsTile: Bool = true

    var showViewDetailButton: Bool = false

    // new Promotion
    var imageURL: URL?
    let overlayTextType: StyledOverlayLabelType = .newPromotion
    let overlayTextLeadingTop: Double = .space.demiXLarge
    var detailText: String?
    var registerText: String?

    var noProgress: Bool {
        pointsEarned == 0
    }

    init(promotion: GuestPromotion) {
        self.promotion = promotion
    }

    func configuration() -> Self { return self }
}

@MainActor
class RegisteredPromotion: BasePromotionModel {
    override func configuration() -> Self {
        title = promotion.title ?? ""
        expirationDate = promotion.displayedEndDate

        // Progress bar
        if promotion.progressTracked && !promotion.isAchieved {
            setUpProgressBar(using: promotion)
        }

        promotion.earnings.forEach { item in
            if let type = item.type, let idType = PromotionId(rawValue: type.code) {
                if idType == .pointsEarned {
                    pointsEarned = item.quantity
                } else if idType == .nightsAward {
                    nightsAward = item.quantity
                }
            }
        }

        showViewDetailButton(basedOn: promotion)
        return self
    }

    func setUpProgressBar(using promotion: GuestPromotion) {
        showProgressBar = true
        if promotion.isNightsPromotion {
            showNightsTile = promotion.isNightsTile
            progressBarLabel = String(
                format: PromotionsOffersModel.Localizable.nightsTextFormatString.localizedString,
                locale: .current,
                promotion.offers.first?.maximumHurdle ?? 0
            )
            showNightsTile(basedOn: promotion)
        } else {
            progressBarLabel = String(
                format: PromotionsOffersModel.Localizable.staysTextFormatString.localizedString,
                locale: .current,
                promotion.offers.first?.maximumHurdle ?? 0,
                promotion.hurdleAchieved ?? 0
            )
            showNightsTile = false
        }

        if let maxHurdle: Int = promotion.offers.first?.maximumHurdle {
            let progressValue: Float = Float(promotion.hurdleAchieved ?? 0) / Float(maxHurdle)
            progressBarValue = progressValue
        }
    }

    func showNightsTile(basedOn promotion: GuestPromotion) {
        if [PromotionId.tr23.rawValue, PromotionId.sn24.rawValue].contains(promotion.id) {
            showNightsTile = false
        }
    }

    func showViewDetailButton(basedOn promotion: GuestPromotion) {
        showViewDetailButton = promotion.hurdleAchieved ?? 0 < promotion.hurdleBalance ?? 0 && !promotion.isPast
    }
}

@MainActor
class NewPromotion: BasePromotionModel {
    override func configuration() -> Self {
        let image: String = promotion.images.first?.imageURLString ?? ""
        imageURL = URL(string: image)
        title = promotion.title ?? ""
        detailText = PromotionsOffersModel.Localizable.promotionsDetailsActionTitle.localizedString
        registerText = PromotionsOffersModel.Localizable.promotionsRegisterActionTitle.localizedString
        return self
    }
}

@MainActor
class PastPromotion: BasePromotionModel {
    override func configuration() -> Self {
        title = promotion.title ?? ""
        expirationDate = promotion.displayedEndDate
        showNightsTile = false
        showPointsTile = true
        showViewDetailButton = false
        promotion.earnings.forEach { item in
            if let type = item.type, let idType = PromotionId(rawValue: type.code) {
                if idType == .pointsEarned {
                    pointsEarned = item.quantity
                } else if idType == .nightsAward {
                    nightsAward = item.quantity
                }
            }
        }
        return self
    }
    var displayedPoints: LocalizedStringResource? {
        guard let pointsEarned: Int else { return nil }
        return "\(pointsEarned) \(PromotionsOffersModel.Localizable.pointsEarnedTitle.localizedString)".localizedStringResource
    }
    var displayedNightsAward: LocalizedStringResource? {
        guard let nightsAward: Int else { return nil }
        return "\(PromotionsOffersModel.Localizable.eliteNightsCreditText.localizedString) \(nightsAward)".localizedStringResource
    }
}

@MainActor
class PromotionsOffersModel: Sendable {
    let promotions: [GuestPromotion]

    init(promotions: [GuestPromotion]) {
        self.promotions = promotions
    }

    var newPromotions: [NewPromotion] {
        promotions.filter { $0.isNew }
            .compactMap { NewPromotion(promotion: $0).configuration() }
    }

    var registeredPromotions: [RegisteredPromotion] {
        promotions.filter { $0.isRegistered }
            .compactMap { RegisteredPromotion(promotion: $0).configuration() }
    }

    var pastPromotions: [PastPromotion] {
        promotions.filter { $0.isPast }
            .compactMap { PastPromotion(promotion: $0).configuration() }
    }

    struct Localizable {
        static func earnUtilDate(with date: String) -> LocalizedStringResource {
            .init(
                "earn_until_date",
                defaultValue: "Earn until \(date)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Earn points until end date"
            )
        }
        
        static func completeDate(with date: String) -> LocalizedStringResource {
            .init(
                "complete_date",
                defaultValue: "Completed \(date)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "completed end date of past promotion"
            )
        }
        
        static var nightsTextFormatString: LocalizedStringResource {
            .init(
                "promotions_nights_maximum",
                defaultValue: "%1$ld Nights Maximum",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions - Nights Maximum"
            )
        }

        static var staysTextFormatString: LocalizedStringResource {
            .init(
                "num_of_stays",
                defaultValue: "%2$ld of %1$ld Stays",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions - stay"
            )
        }

        static var pointsEarnedTitle: LocalizedStringResource {
            .init(
                "points_earned",
                defaultValue: "Points Earned",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title showing the number of points earned"
            )
        }

        static var eliteNightsCreditText: LocalizedStringResource {
            .init(
                "promotions_elite_nights_credit",
                defaultValue: "Bonus Elite Night Credits",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions - ELITE NIGHTS CREDIT"
            )
        }

        static var promotionsDetailsActionTitle: LocalizedStringResource {
            .init(
                "promotions_button_details",
                defaultValue: "Details",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for details button on unregistered Promotion"
            )
        }

        static var promotionsRegisterActionTitle: LocalizedStringResource {
            .init(
                "promotions_button_register",
                defaultValue: "Register",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for register button on unregistered Promotion"
            )
        }

        static var newPromotionsTitle: LocalizedStringResource {
            .init(
                "new_promotions_title",
                defaultValue: "New Promotions",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the new promotions."
            )
        }

        static var regPromosTitle: LocalizedStringResource {
            .init(
                "reg_promotions_title",
                defaultValue: "Registered Promotions",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the registered promotions."
            )
        }

        static var pastPromosTitle: LocalizedStringResource {
            .init(
                "past_promotions_title",
                defaultValue: "Past Promotions",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the past promotions."
            )
        }

        static var promotionsOffersTitle: LocalizedStringResource {
            .init(
                "promotions_offers",
                defaultValue: "Promotions & Offers",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the promotions and offers."
            )
        }

        static var promotionsTitleSuffixAchieved: LocalizedStringResource {
            .init(
                "promotions_title_suffix_achieved",
                defaultValue: "Achieved",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions suffix - Achieved"
            )
        }

        static var promotionsTitleSuffixClosed: LocalizedStringResource {
            .init(
                "promotions_title_suffix_closed",
                defaultValue: "Closed",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions suffix - Closed"
            )
        }

        static var bonusPointsEarnedTitle: LocalizedStringResource {
            .init(
                "promotions_bonus_points_earned_text",
                defaultValue: "Bonus Points Earned",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Bonus points earned text for the Promotion Cells and Promotion Detail Screen"
            )
        }

        static var promotionBookNowTitle: LocalizedStringResource {
            .init(
                "promotions_book_now_text",
                defaultValue: "Book Now",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Promotions will be booked now"
            )
        }
        
        static var successfulPromotionRegistrationMessageContentText: LocalizedStringResource {
            .init("promotions_registration_successful",
                  defaultValue: "You successfully registered for the promotion.",
                  table: "Personal Info",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Successful promotion registration message content")
        }
        
        static var fromYourWishlistTitle: LocalizedStringResource {
            .init("from_your_wishlist_lane_title",
                  defaultValue: "From Your Wishlist",
                  table: "Personal Info",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "The title for the Wishlist content lane in the Earn And Redeem views."
            )
        }
        
        static var recommendedForYouTitle: LocalizedStringResource {
            .init("recommended_for_you_title",
                  defaultValue: "Recommended for You",
                  table: "Personal Info",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "The title for the recommended for you content lane in the Earn And Redeem views."
            )
        }
        
        static var trendingOffersTitle: LocalizedStringResource {
            .init("trending_Offers_title",
                  defaultValue: "Trending Offers",
                  table: "Personal Info",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "The title for the trending offers content lane in the Earn And Redeem views."
            )
        }
        
        static var sharingPromotionDetailTitle: LocalizedStringResource {
            .init("sharing_promotion_detail_title",
                  defaultValue: "You may be eligible to participate in this activity",
                  table: "Personal Info",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "The title for the promotion to share the deeplink of the detail."
            )
        }
    }
}

extension NewPromotion {
    static var mockPromotion: NewPromotion {
        let mock: NewPromotion = .init(promotion: .mockPromotion).configuration()
        mock.title = "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night."
        mock.imageURL = .init(string: AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-app-thumb13231-18595.jpg")

        return mock
    }
}

enum PromotionsSection: String, Sendable, Identifiable, Hashable {
    case newPromotion
    case registeredPromotion
    case trendingOffers
    case recommendedForYou
    case fromYourWishList
    case pastPromotion
    
    var id: String {
        title.localizedString
    }
    
    var isHorizontalScroll: Bool {
        switch self {
        case .newPromotion, .trendingOffers, .recommendedForYou, .fromYourWishList:
            return true
        case .registeredPromotion, .pastPromotion:
            return false
        }
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .newPromotion:
            return PromotionsOffersModel.Localizable.newPromotionsTitle
        case .registeredPromotion:
            return PromotionsOffersModel.Localizable.regPromosTitle
        case .trendingOffers:
            return PromotionsOffersModel.Localizable.trendingOffersTitle
        case .recommendedForYou:
            return PromotionsOffersModel.Localizable.recommendedForYouTitle
        case .fromYourWishList:
            return PromotionsOffersModel.Localizable.fromYourWishlistTitle
        case .pastPromotion:
            return PromotionsOffersModel.Localizable.pastPromosTitle
        }
    }
    
    var isVisible: Bool {
        switch self {
        case .newPromotion, .registeredPromotion, .trendingOffers, .pastPromotion:
            return true
        case .recommendedForYou:
            return true
        case .fromYourWishList:
            return true
        }
    }
    
    var identifierString: String {
        rawValue
    }
    
    var identifierScrollString: String {
        "\(rawValue)ScrollView"
    }
}
