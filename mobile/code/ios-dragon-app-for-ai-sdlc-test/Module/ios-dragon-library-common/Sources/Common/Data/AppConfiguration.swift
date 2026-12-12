import Foundation

// MARK: - App Configuration

public struct AppConfiguration: Codable, Sendable {
    var mobileNativeAppLinks: MobileNativeAppLinks
    var mobileNativeAppPhoneNumbers: MobileNativeAppPhoneNumbers
    var mobilePasswordRules: MobilePasswordRules
    public var annualProcessingInterrupt: Bool?
    public var eliteBenefitCheckIn: EliteBenefitCheckIn?

    public init() {
        self.mobileNativeAppLinks = MobileNativeAppLinks()
        self.mobileNativeAppPhoneNumbers = MobileNativeAppPhoneNumbers()
        self.mobilePasswordRules = MobilePasswordRules()
        self.annualProcessingInterrupt = nil
        self.eliteBenefitCheckIn = nil
    }

    enum CodingKeys: String, CodingKey {
        case mobileNativeAppLinks = "Mobile_Native_App_Links"
        case mobileNativeAppPhoneNumbers = "Mobile_Native_App_Phone_Numbers"
        case mobilePasswordRules = "Mobile_Password_Rules"
        case eliteBenefitCheckIn = "Mobile_Native_App_Elite_Benefit_CheckIn_V2"
    }
}

extension AppConfiguration {
    static let cacheHostString = "https://cache.marriott.com"
    
    public var cacheHost: String {
        mobileNativeAppLinks.link(for: AppLinkName.defaultImageSourceUrl) ?? AppConfiguration.cacheHostString
    }
    public var cacheHostURL: URL {
        URL(string: cacheHost) ?? URL(string: AppConfiguration.cacheHostString)!
    }
}

// MARK: - AppConfiguration Convenience Methods

public extension AppConfiguration {
    // MARK: - Link Convenience Methods
    
    /// Get a link for the specified name and locale
    /// - Parameters:
    ///   - linkName: The app link name
    ///   - locale: Optional locale code
    /// - Returns: The URL string if found, nil otherwise
    func link(for linkName: AppLinkName, locale: String? = nil) -> String? {
        mobileNativeAppLinks.link(for: linkName, locale: locale)
    }
    
    /// Check if a link is available for the specified locale
    /// - Parameters:
    ///   - linkName: The app link name
    ///   - locale: The locale code to check
    /// - Returns: True if the link is available specifically in the specified locale
    func hasLink(for linkName: AppLinkName, locale: String) -> Bool {
        mobileNativeAppLinks.hasLink(for: linkName, locale: locale)
    }
    
    /// Get all available locales for a specific link
    /// - Parameter linkName: The app link name
    /// - Returns: Array of available locale codes
    func availableLocales(for linkName: AppLinkName) -> [String] {
        mobileNativeAppLinks.availableLocales(for: linkName)
    }
    
    // MARK: - Phone Number Convenience Methods
    
    /// Get a phone number for the specified type and locale
    /// - Parameters:
    ///   - phoneType: The phone number type
    ///   - locale: Optional locale code
    ///   - loyaltyTier: Optional loyalty tier for tier-specific numbers
    /// - Returns: The phone number string if found, nil otherwise
    func phoneNumber(for phoneType: AppPhoneNumberType, locale: String? = nil, loyaltyTier: LoyaltyTier? = nil) -> String? {
        mobileNativeAppPhoneNumbers.phoneNumber(for: phoneType, locale: locale, loyaltyTier: loyaltyTier)
    }
    
    /// Check if a phone number is available for the specified type and locale
    /// - Parameters:
    ///   - phoneType: The phone number type
    ///   - locale: The locale code to check
    /// - Returns: True if the phone number is available specifically in the specified locale
    func hasPhoneNumber(for phoneType: AppPhoneNumberType, locale: String) -> Bool {
        mobileNativeAppPhoneNumbers.hasPhoneNumber(for: phoneType, locale: locale)
    }
    
    /// Get all available locales for a specific phone number type
    /// - Parameter phoneType: The phone number type
    /// - Returns: Array of available locale codes
    func availableLocales(for phoneType: AppPhoneNumberType) -> [String] {
        mobileNativeAppPhoneNumbers.availableLocales(for: phoneType)
    }
    
    /// Get all available loyalty tiers for a specific phone number type
    /// - Parameters:
    ///   - phoneType: The phone number type
    ///   - locale: Optional locale code
    /// - Returns: Array of loyalty tiers that have specific numbers for this phone type
    func availableLoyaltyTiers(for phoneType: AppPhoneNumberType, locale: String? = nil) -> [LoyaltyTier] {
        mobileNativeAppPhoneNumbers.availableLoyaltyTiers(for: phoneType, locale: locale)
    }
    
    func passwordRules(for type: PasswordRulesType, locale: String? = nil) -> [PasswordRule] {
        return mobilePasswordRules.passwordRules(for: type, locale: locale) ?? []
    }

    func welcomeGiftMessage(
        brand: String,
        rewardsLevel: RewardsLevel,
        isResort: Bool,
        locale: String?
    ) -> String? {
        eliteBenefitCheckIn?.welcomeGiftMessage(
            brand: brand,
            rewardsLevel: rewardsLevel,
            isResort: isResort,
            locale: locale
        )
    }
    
    mutating func configureBaseUrl(baseUrl: String) {
        mobileNativeAppLinks.configureBaseUrl(baseUrl: baseUrl)
    }
}

// MARK: - Elite Benefit Check-In
public struct EliteBenefitCheckIn: Codable, Sendable {
    private let messageKeys: [String: String]
    private let messageStrings: [String: String]

    enum CodingKeys: String, CodingKey {
        case messageKeys = "Welcome_Gift_Message_Keys"
        case messageStrings = "Welcome_Gift_Message_Strings"
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        messageKeys = try container.decodeIfPresent([String: String].self, forKey: .messageKeys) ?? [:]
        messageStrings = try container.decodeIfPresent([String: String].self, forKey: .messageStrings) ?? [:]
    }

    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(messageKeys, forKey: .messageKeys)
        try container.encode(messageStrings, forKey: .messageStrings)
    }

    func welcomeGiftMessage(
        brand: String,
        rewardsLevel: RewardsLevel,
        isResort: Bool,
        locale: String?
    ) -> String? {
        guard !brand.isEmpty else { return nil }
        guard let tierToken = rewardsLevel.welcomeGiftTierToken else { return nil }
        let key = "\(brand.uppercased())_\(tierToken)_\(isResort ? "Resort" : "NonResort")"
        guard let benefitType = messageKeys[key], !benefitType.isEmpty else { return nil }

        if let locale, !locale.isEmpty {
            let localizedKey = "\(benefitType)_\(locale)"
            if let localized = messageStrings[localizedKey] {
                return localized.isEmpty ? nil : localized
            }
        }

        guard let body = messageStrings[benefitType], !body.isEmpty else { return nil }
        return body
    }
}

// MARK: - Mobile Native App Links
public struct MobileNativeAppLinks: Codable, Sendable {
    private var baseUrl: String = "https://www.marriott.com.cn"
    private var linkData: [String: String]

    public init() {
        self.linkData = [:]
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: DynamicKey.self)
        var data: [String: String] = [:]
        
        for key in container.allKeys {
            if let value = try? container.decode(String.self, forKey: key) {
                data[key.stringValue] = value
            }
        }
        
        self.linkData = data
    }
    
    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: DynamicKey.self)
        for (key, value) in linkData {
            if let codingKey = DynamicKey(stringValue: key) {
                try container.encode(value, forKey: codingKey)
            }
        }
    }
    
    public mutating func configureBaseUrl(baseUrl: String) {
        self.baseUrl = baseUrl
    }
    
    // MARK: - Link Resolution
    
    /// Gets a link for the specified name and locale
    /// - Parameters:
    ///   - linkName: The link name (e.g., "brandRitzReserve", "whatToExpectUrl")
    ///   - locale: Optional locale code (e.g., "ja", "zh", "fr")
    /// - Returns: The URL string if found, nil otherwise
    public func link(for linkName: AppLinkName, locale: String? = nil) -> String? {
        return link(for: linkName.rawValue, locale: locale)
    }
    
    /// Gets a link for the specified name and locale using string-based lookup
    /// - Parameters:
    ///   - linkName: The link name as string
    ///   - locale: Optional locale code
    /// - Returns: The URL string if found, nil otherwise
    public func link(for linkName: String, locale: String? = nil) -> String? {
        // Try locale-specific version first if locale is provided
        var link = linkData[linkName]
        if let locale = locale {
            let localizedKey = "\(linkName)_\(locale)"
            if let localizedLink = linkData[localizedKey] {
                link = localizedLink
            }
        }
        
        // Fall back to base version
        if link?.starts(with: "/") == true {
            link = "\(baseUrl)\(link!)"
        }
        return link
    }
    
    /// Gets all available locales for a given link name
    /// - Parameter linkName: The base link name
    /// - Returns: Array of locale codes that have variants for this link
    public func availableLocales(for linkName: AppLinkName) -> [String] {
        return availableLocales(for: linkName.rawValue)
    }
    
    /// Gets all available locales for a given link name using string-based lookup
    /// - Parameter linkName: The base link name as string
    /// - Returns: Array of locale codes that have variants for this link
    public func availableLocales(for linkName: String) -> [String] {
        let prefix = "\(linkName)_"
        return linkData.keys
            .compactMap { key in
                guard key.hasPrefix(prefix) else { return nil }
                return String(key.dropFirst(prefix.count))
            }
            .sorted()
    }
    
    /// Gets all links that match a pattern
    /// - Parameter pattern: The pattern to match (supports basic wildcards)
    /// - Returns: Dictionary of matching link names and their URLs
    public func links(matching pattern: String) -> [String: String] {
        let regex = pattern.replacingOccurrences(of: "*", with: ".*")
        guard let regexPattern = try? NSRegularExpression(pattern: "^\(regex)$") else {
            return [:]
        }
        
        return linkData.filter { key, _ in
            let range = NSRange(location: 0, length: key.utf16.count)
            return regexPattern.firstMatch(in: key, options: [], range: range) != nil
        }
    }
    
    /// Checks if a link is available for the specified locale
    /// - Parameters:
    ///   - linkName: The link name
    ///   - locale: The locale code to check
    /// - Returns: True if the link is available specifically in the specified locale (not fallback)
    public func hasLink(for linkName: AppLinkName, locale: String) -> Bool {
        let localizedKey = "\(linkName.rawValue)_\(locale)"
        return linkData[localizedKey] != nil
    }
}

// MARK: - App Link Names

public enum AppLinkName: String, CaseIterable, Sendable {
//    // Brand Links
    case brandHomesVillas = "brandHomesVillas"
    case brandRitzReserve = "brandRitzReserve"
    case brandEdition = "brandEdition"
    case brandLuxuryCollection = "brandLuxuryCollection"
    case brandAutograph = "brandAutograph"
    case brandTribute = "brandTribute"
    case brandDesignHotels = "brandDesignHotels"
    case brandCourtyard = "brandCourtyard"
    case brandFairfield = "brandFairfield"
    case brandSpringHill = "brandSpringHill"
    case brandResidence = "brandResidence"
    case brandTownPlace = "brandTownPlace"
    case brandAloft = "brandAloft"
    case brandElement = "brandElement"
    case brandMoxy = "brandMoxy"
    case brandFourPoints = "brandFourPoints"
    case brandSheraton = "brandSheraton"
    case brandWestin = "brandWestin"
    case brandLeMeridien = "brandLeMeridien"
    case brandRenaissance = "brandRenaissance"
    case brandGaylord = "brandGaylord"
    case brandDelta = "brandDelta"
    case brandMarriott = "brandMarriott"
    case brandJW = "brandJW"
    case brandStRegis = "brandStRegis"
    case brandW = "brandW"
    case brandACHotels = "brandACHotels"
    case brandProtea = "brandProtea"
    case brandCityExpress = "brandCityExpress"
    case brandMarriottVacationClub = "brandMarriottVacationClub"
    case brandMarriottExecutiveApartments = "brandMarriottExecutive"
    case brandBulgari = "brandBulgari"
    
    // General Links
    case accountLoyaltyProgramTermsConditionsUrl = "accountLoyaltyProgramTermsConditionsUrl"
    case aboutDigitalEntryTermsOfUseUrl = "aboutDigitalEntryTermsOfUseUrl"
    case aboutPrivacyContactUsUrl = "aboutPrivacyContactUsUrl"
    case aboutPrivacyUrl = "aboutPrivacyUrl"
    case aboutPrivacyMarriottGroupUrl = "aboutPrivacyMarriottGroupUrl"
    case accountMissingStayRequestUrl = "accountMissingStayRequestUrl"
    case appSweepstakesUrl = "appSweepstakesUrl"
    case argosPrivacyPolicyUrl = "argosPrivacyPolicyUrl"
    
    case buyAndGiftPoints = "buyAndGiftPoints"
    case californiaPrivacyActStmtUrl = "californiaPrivacyActStmtUrl"
    case californiaPrivacyPolicyUrl = "californiaPrivacyPolicyUrl"
    case cancelAccountUrl = "cancelAccountUrl"
    case changePasswordUrl = "changePasswordUrl"
    case chinaTermsAndConditionURL = "chinaTermsAndConditionURL"
    case contactMemberSupportUrl = "contactMemberSupportUrl"
    case creditCardsUrl = "creditCardsURL"
    case defaultHomepageUrl = "defaultHomepageUrl"
    case defaultImageSourceUrl = "defaultImageSourceUrl"
    case deleteAccountUrl = "deleteAccountUrl"
    case earnPageDiningUrl = "earnPageDiningUrl"
    case earnPageSpaWellnessUrl = "earnPageSpaWellnessUrl"
    case earnPageGolfUrl = "earnPageGolfUrl"
    case earnPageMeetingEventHotelsUrl = "earnPageMeetingEventHotelsUrl"
    case earnPageEarnWithoutAStayUrl = "earnPageEarnWithoutAStayUrl"
    case earnPageVacationsByMarriottUrl = "earnPageVacationsByMarriottUrl"
    case marriottPillowUrl = "marriottPillowUrl"
    case redeemPageTermsAndConditionsUrl = "redeemPageTermsAndConditionsUrl"
    case westinWhiteTeaBodyLotionUrl = "westinWhiteTeaBodyLotionUrl"
    case earnCreditCardRewardsUrl = "earnCreditCardRewardsUrl"
    case earnPageMilesToPointsUrl = "earnPageMilesToPointsUrl"
    case earnPageToursAndActivitiesUrl = "earnPageToursAndActivitiesUrl"
    case earnPoints = "earnPoints"
    case earnPointsAirlineMilesUrl = "earnPointsAirlineMilesUrl"
    case earnPointsHertzUrl = "earnPointsHertzUrl"
    case earnPointsHotelStaysUrl = "earnPointsHotelStaysUrl"
    case earnPointsRewardingEventsUrl = "earnPointsRewardingEventsUrl"
    case earnPointsRewardsPartnersUrl = "earnPointsRewardsPartnersUrl"
    case pointCentralRedeemPointsUrl = "pointCentralRedeemPointsUrl"
    case pointCentralEarnPointsUrl = "pointCentralEarnPointsUrl"
    case eatAroundTownUrl = "eatAroundTownUrl"
    case eat2EatUrl = "eat2EatUrl"
    case editPersonalInfoUrl = "editPersonalInfoUrl"
    case externalKnowledgeBaseUrl = "externalKnowledgeBaseUrl"
    case findReservationUrl = "findReservationUrl"
    case globalAboutPrivacyUrlExcludeCN = "globalAboutPrivacyUrlExcludeCN"
    case helpFaqsUrl = "helpFaqsUrl"
    case earnAndRedeemPointsFAQsUrl = "earnAndRedeemPointsFAQsUrl"
    case hotelReviewsLiteUrl = "hotelReviewsLiteUrl"
    case icpSystemUrl = "icpSystemUrl"
    case legalCollectedPersonalInformationUrl = "legalCollectedPersonalInformationUrl"
    case legalTermsCollectionUserPersonalDataUrl = "legalTermsCollectionUserPersonalDataUrl"
    case legalTermsConsentCollectionPersonalizedServicesUrl = "legalTermsConsentCollectionPersonalizedServicesUrl"
    case legalTermsConsentProvisionPersonalDataPersonalizedServicesUrl = "legalTermsConsentProvisionPersonalDataPersonalizedServicesUrl"
    case legalTermsProvisionsPersonalDataUrl = "legalTermsProvisionsPersonalDataUrl"
    case legalTermsPersonalDataUseMarketingUrl = "legalTermsPersonalDataUseMarketingUrl"
    case legalTermsProvisionDataUseMarketingUrl = "legalTermsProvisionDataUseMarketingUrl"
    case legalTermsConsentMarketingChannelUrl = "legalTermsConsentMarketingChannelUrl"
    case legalThirdPartyInformationUrl = "legalThirdPartyInformationUrl"
    case lifetimeJourneyUrl = "lifetimeJourneyUrl"
    case loyaltyPointsGridUrl = "loyaltyPointsGridUrl"
    case loyaltyProgramCustomerSupportUrl = "loyaltyProgramCustomerSupportUrl"
    case loyaltyTermsDefaultItem8Url = "loyaltyTermsDefaultItem8Url"
    case legalTermsConsentCrossBorderuseMarketing = "legalTermsConsentCrossBorderuseMarketing"
    case legalTermsProvisionsCrossBorderPersonalDataForPersonalizedServices = "legalTermsProvisionsCrossBorderPersonalDataForPersonalizedServices"
    case marriottActivitiesUrl = "marriottActivitiesUrl"
    case marriottGroupURL = "marriottGroupURL"
    case memberBenefitsGoldEliteUrl = "memberBenefitsGoldEliteUrl"
    case memberBenefitsLifetimeStatusUrl = "memberBenefitsLifetimeStatusUrl"
    case memberBenefitsPlatinumEliteAmbassadorUrl = "memberBenefitsPlatinumEliteAmbassadorUrl"
    case memberBenefitsPlatinumEliteUrl = "memberBenefitsPlatinumEliteUrl"
    case memberBenefitsPlatinumPremierEliteUrl = "memberBenefitsPlatinumPremierEliteUrl"
    case memberBenefitsRewardsUrl = "memberBenefitsRewardsUrl"
    case memberBenefitsSilverEliteUrl = "memberBenefitsSilverEliteUrl"
    case memberBenefitsUrl = "memberBenefitsUrl"
    case memberCardDiningLinkUrl = "memberCardDiningLinkUrl"
    case nightsDetailBearWithUsMessagingLearnMoreUrl = "nightsDetailBearWithUsMessagingLearnMoreUrl"
    case petPolicyMarriottURL = "petPolicyMarriottURL"
    case ppcPersonalInfoUrl = "ppcPersonalInfoUrl"
    case privacyModalUrl = "privacyModalUrl"
    case redeemPoints = "redeemPoints"
    case redeemPointsBuyPointsUrl = "redeemPointsBuyPointsUrl"
    case pointsProgramBuyPoints = "pointsProgramBuyPoints"
    case pointsProgramBuyPointsForWallet = "pointsProgramBuyPointsForWallet"
    case pointsProgramGiftPoints = "pointsProgramGiftPoints"
    case pointsProgramGiftPointsForWallet = "pointsProgramGiftPointsForWallet"
    case pointsProgramMultiplyPoints = "pointsProgramMultiplyPoints"
    case redeemPointsFindYourMomentUrl = "redeemPointsFindYourMomentUrl"
    case redeemPointsShareDonateUrl = "redeemPointsShareDonateUrl"
    case redeemPointsShopStyleUrl = "redeemPointsShopStyleUrl"
    case redeemPointsTransferPointsUrl = "redeemPointsTransferPointsUrl"
    case regionChinaPrivacyExcludeCNUrl = "regionChinaPrivacyExcludeCNUrl"
    case reservationAvailabilitySearchUrl = "reservationAvailabilitySearchUrl"
    case reservationLookupUrl = "reservationLookupUrl"
    case searchDefaultUrl = "searchDefaultUrl"
    case settingsPageAboutMarriottUrl = "settingsPageAboutMarriottUrl"
    case settingsPageBrandUrl = "settingsPageBrandUrl"
    case settingsPageCareerUrl = "settingsPageCareerUrl"
    case settingsPageCityGuideUrl = "settingsPageCityGuideUrl"
    case settingsPageShopMarriottUrl = "settingsPageShopMarriottUrl"
    case smsTermsConditionModalPageUrl = "smsTermsConditionModalPageUrl"
    case smsTermsConditionPageUrl = "smsTermsConditionPageUrl"
    case transferPoints = "transferPoints"
    case termsConditionPageTermsUrl = "termsConditionPageTermsUrl_ios"
    case termsConditionPageTermsOfUseUrl = "termsConditionPageTermsOfUseUrl"
    case whatToExpectUrl = "whatToExpectUrl"
    case ritzWhatToExpectUrl = "ritzWhatToExpectUrl"
    case tripInsuranceCovidURL = "tripInsuranceCovidURL"
    case tripInsuranceMarriottURL = "tripInsuranceMarriottURL"
    case yourPrivacyRightsUrl = "yourPrivacyRightsUrl"
    case freeNightAwardsLearnMoreUrl = "freeNightAwardsLearnMoreUrl"
    case nightlyUpgradeAwardsLearnMoreUrl = "nightlyUpgradeAwardsLearnMoreUrl"
    case marriottGiftCardBrowsingUrl = "marriottGiftCardBrowsingUrl"
    case marriottGiftCardFAQUrl = "marriottGiftCardFAQUrl"
    case annualChoiceBenefitLearnMoreUrl = "annualChoiceBenefitLearnMoreUrl"
    case loyaltyProgramEarningsByBrandsTermsAndConditionsUrl = "loyaltyProgramEarningsByBrandsTermsAndConditionsUrl"
    case earnMilesToPointsUrl = "earnMilesToPointsUrl"
    case redeemPointsToMilesUrl = "redeemPointsToMilesUrl"
    case earnCruiseWithPointsUrl = "earnCruiseWithPointsUrl"
    case earnVacationsByMarriottUrl = "earnVacationsByMarriottUrl"
    case earnWithoutAStayUrl = "earnWithoutAStayUrl"
    case starbucksLearnMoreUrl = "starbucksLearnMoreUrl"
    case starbucksLinkAccountUrl = "starbucksLinkAccountUrl"
    case starbucksOpenEarnUrl = "starbucksOpenEarnUrl"
    case starbucksOpenRedeemUrl = "starbucksOpenRedeemUrl"
    case starbucksTermsAndConditionsUrl = "starbucksTermsAndConditionsUrl"
    case uberLinkAccountUrl = "uberLinkAccountUrl"
    case uberOpenUrl = "uberOpenUrl"
    case redeemPageGiftCardsUrl = "redeemPageGiftCardsUrl"
    case redeemPageShopWithPointsUrl = "redeemPageShopWithPointsUrl"
    case redeemPageShopWithPointsForUSUrl = "redeemPageShopWithPointsForUSUrl"
    case redeemPageShopForGiftCardsUrl = "redeemPageShopForGiftCardsUrl"
    case redeemPageCruiseWithPointsUrl = "redeemPageCruiseWithPointsUrl"
    case redeemPageUberGiftCardUrl = "redeemPageUberGiftCardUrl"
    case redeemPageStarbucksGiftCardUrl = "redeemPageStarbucksGiftCardUrl"
    case redeemPageTsaGiftUrl = "redeemPageTsaGiftUrl"
    case redeemPageTsaPrecheckUrl = "redeemPageTsaPrecheckUrl"
    case redeemPageMarriottPillowUrl = "redeemPageMarriottPillowUrl"
    case redeemPageViewAllAirlineTransferPartnersUrl = "redeemPageViewAllAirlineTransferPartnersUrl"
    case redeemPageCulinaryExperienceUrl = "redeemPageCulinaryExperienceUrl"
    case redeemPageWaterExperienceUrl = "redeemPageWaterExperienceUrl"
    case redeemPageWestinWhiteTeaBodyLotionUrl = "redeemPageWestinWhiteTeaBodyLotionUrl"
    case educationalVideoUrl = "educationalVideoUrl"
    case contactUsUrl = "contactUsUrl"
    case freeNightAwardsHelpUrl = "freeNightAwardsHelpUrl"
    case nightlyUpgradeAwardsHelpUrl = "nightlyUpgradeAwardsHelpUrl"
    case annualChoiceBenefitHelpUrl = "annualChoiceBenefitHelpUrl"
    case marriottGiftCardsHelpUrl = "marriottGiftCardsHelpUrl"
    case qrvExplorePortalUrl = "qrvExplorePortalUrl"
    case qrvCorporatePortalUrl = "qrvCorporatePortalUrl"
}

// MARK: - Mobile Native App Phone Numbers

public struct MobileNativeAppPhoneNumbers: Codable, Sendable {
    private var phoneData: [String: String]

    public init() {
        self.phoneData = [:]
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: DynamicKey.self)
        var data: [String: String] = [:]
        
        for key in container.allKeys {
            if let value = try? container.decode(String.self, forKey: key) {
                data[key.stringValue] = value
            }
        }
        
        self.phoneData = data
    }
    
    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: DynamicKey.self)
        for (key, value) in phoneData {
            if let codingKey = DynamicKey(stringValue: key) {
                try container.encode(value, forKey: codingKey)
            }
        }
    }
    
    // MARK: - Phone Number Resolution
    
    /// Gets a phone number for the specified type and locale
    /// - Parameters:
    ///   - phoneType: The phone number type (e.g., "globalRewards", "oneTimePasswordSupport")
    ///   - locale: Optional locale code (e.g., "zh", "ja", "ko")
    ///   - loyaltyTier: Optional loyalty tier for tier-specific numbers
    /// - Returns: The phone number string if found, nil otherwise
    public func phoneNumber(for phoneType: AppPhoneNumberType, locale: String? = nil, loyaltyTier: LoyaltyTier? = nil) -> String? {
        return phoneNumber(for: phoneType.rawValue, locale: locale, loyaltyTier: loyaltyTier)
    }
    
    /// Gets a phone number for the specified type and locale using string-based lookup
    /// - Parameters:
    ///   - phoneType: The phone number type as string
    ///   - locale: Optional locale code
    ///   - loyaltyTier: Optional loyalty tier for tier-specific numbers
    /// - Returns: The phone number string if found, nil otherwise
    public func phoneNumber(for phoneType: String, locale: String? = nil, loyaltyTier: LoyaltyTier? = nil) -> String? {
        // Try tier-specific number first if tier is provided
        if let tier = loyaltyTier, let locale = locale {
            let tierLocalizedKey = "\(phoneType)_\(tier.name.lowercased().replacingOccurrences(of: " elite", with: ""))_\(locale)"
            if let tierLocalizedNumber = phoneData[tierLocalizedKey] {
                return tierLocalizedNumber
            }
        }
        
        // Try tier-specific number without locale
        if let tier = loyaltyTier {
            let tierKey = "\(phoneType)_\(tier.name.lowercased().replacingOccurrences(of: " elite", with: ""))"
            if let tierNumber = phoneData[tierKey] {
                return tierNumber
            }
        }
        
        // Try locale-specific version if locale is provided
        if let locale = locale {
            let localizedKey = "\(phoneType)_\(locale)"
            if let localizedNumber = phoneData[localizedKey] {
                return localizedNumber
            }
        }
        
        // Fall back to base version
        return phoneData[phoneType]
    }
    
    /// Gets all available locales for a given phone number type
    /// - Parameter phoneType: The phone number type
    /// - Returns: Array of locale codes that have variants for this phone type
    public func availableLocales(for phoneType: AppPhoneNumberType) -> [String] {
        return availableLocales(for: phoneType.rawValue)
    }
    
    /// Gets all available locales for a given phone number type using string-based lookup
    /// - Parameter phoneType: The phone number type as string
    /// - Returns: Array of locale codes that have variants for this phone type
    public func availableLocales(for phoneType: String) -> [String] {
        let prefix = "\(phoneType)_"
        let tierNames = LoyaltyTier.allCases.map { $0.name.lowercased().replacingOccurrences(of: " elite", with: "") }
        
        return phoneData.keys
            .compactMap { key in
                guard key.hasPrefix(prefix) else { return nil }
                let suffix = String(key.dropFirst(prefix.count))
                
                // Filter out tier-specific suffixes to get only locales
                // Check if any tier name is contained in the suffix
                for tierName in tierNames {
                    if suffix.hasPrefix(tierName) || suffix.contains("_\(tierName)") {
                        return nil
                    }
                }
                
                return suffix
            }
            .sorted()
    }
    
    /// Gets all available loyalty tiers for a given phone number type and locale
    /// - Parameters:
    ///   - phoneType: The phone number type
    ///   - locale: Optional locale code
    /// - Returns: Array of loyalty tiers that have specific numbers for this phone type
    public func availableLoyaltyTiers(for phoneType: AppPhoneNumberType, locale: String? = nil) -> [LoyaltyTier] {
        return availableLoyaltyTiers(for: phoneType.rawValue, locale: locale)
    }
    
    /// Gets all available loyalty tiers for a given phone number type and locale using string-based lookup
    /// - Parameters:
    ///   - phoneType: The phone number type as string
    ///   - locale: Optional locale code
    /// - Returns: Array of loyalty tiers that have specific numbers for this phone type
    public func availableLoyaltyTiers(for phoneType: String, locale: String? = nil) -> [LoyaltyTier] {
        let basePrefix = phoneType
        
        return LoyaltyTier.allCases.filter { tier in
            let tierName = tier.name.lowercased().replacingOccurrences(of: " elite", with: "")
            
            if let locale = locale {
                // Check for tier-specific locale number
                let tierLocalizedKey = "\(basePrefix)_\(tierName)_\(locale)"
                if phoneData[tierLocalizedKey] != nil {
                    return true
                }
            }
            
            // Check for tier-specific number without locale
            let tierKey = "\(basePrefix)_\(tierName)"
            return phoneData[tierKey] != nil
        }
    }
    
    /// Checks if a phone number is available for the specified type and locale
    /// - Parameters:
    ///   - phoneType: The phone number type
    ///   - locale: The locale code to check
    /// - Returns: True if the phone number is available specifically in the specified locale
    public func hasPhoneNumber(for phoneType: AppPhoneNumberType, locale: String) -> Bool {
        let localizedKey = "\(phoneType.rawValue)_\(locale)"
        return phoneData[localizedKey] != nil
    }
}

// MARK: - App Phone Number Types

public enum AppPhoneNumberType: String, CaseIterable, Sendable {
    // Global support numbers
    case globalRewards = "globalRewards"
    case globalReservations = "globalReservations"
    case eliteRewards = "eliteRewards"
    
    // Specialized support
    case oneTimePasswordSupport = "oneTimePasswordSupport"
    case rewardsContactUs = "rewardsContactUs"
    case rewardsLoginHelp = "rewardsLoginHelp"
    case rewardsLoginHelpCN = "rewardsLoginHelpCN"
    
    // Regional current locale numbers
    case currentLocaleUSA = "currentLocaleUSA"
    case currentLocaleUK = "currentLocaleUK"
    case currentLocaleAU = "currentLocaleAU"
    case currentLocaleDE = "currentLocaleDE"
    case currentLocaleES = "currentLocaleES"
    case currentLocaleFR = "currentLocaleFR"
    case currentLocaleJA = "currentLocaleJA"
    case currentLocaleCN = "currentLocaleCN"
    case currentLocaleHK = "currentLocaleHK"
    case currentLocaleKR = "currentLocale_KR"
    
    // Ambassador-specific numbers
    case rewardsMainTollFreeAmbassador = "rewardsMainTollFree_ambassador"
    case rewardsMainDirectAmbassador = "rewardsMainDirect_ambassador"
    
    // Localized display name for the phone number type
    public var displayName: String {
        switch self {
        case .globalRewards:
            return "Global Rewards"
        case .globalReservations:
            return "Global Reservations"
        case .eliteRewards:
            return "Elite Rewards"
        case .oneTimePasswordSupport:
            return "OTP Support"
        case .rewardsContactUs:
            return "Rewards Contact"
        case .rewardsLoginHelp:
            return "Login Help"
        case .currentLocaleUSA:
            return "USA Support"
        case .currentLocaleUK:
            return "UK Support"
        case .currentLocaleAU:
            return "Australia Support"
        case .currentLocaleDE:
            return "Germany Support"
        case .currentLocaleES:
            return "Spain Support"
        case .currentLocaleFR:
            return "France Support"
        case .currentLocaleJA:
            return "Japan Support"
        case .currentLocaleCN:
            return "China Support"
        case .currentLocaleHK:
            return "Hong Kong Support"
        case .currentLocaleKR:
            return "Korea Support"
        case .rewardsMainTollFreeAmbassador:
            return "Ambassador Toll-Free"
        case .rewardsMainDirectAmbassador:
            return "Ambassador Direct"
        case .rewardsLoginHelpCN:
            return "Login Help"
        }
    }
    
    /// Get the appropriate phone number type based on user's loyalty tier
    /// - Parameter loyaltyTier: The user's loyalty tier
    /// - Returns: The most appropriate phone number type for the tier
    public static func phoneNumberType(for loyaltyTier: LoyaltyTier) -> AppPhoneNumberType {
        switch loyaltyTier {
        case .ambassador:
            return .rewardsMainTollFreeAmbassador
        case .titanium, .platinum:
            return .eliteRewards
        default:
            return .globalRewards
        }
    }
}

public enum PasswordRulesType: String, Sendable {
    case signup = "signup"
    case udpate = "update"
}

struct PasswordRulesSection: Sendable {
    var type: PasswordRulesType
    var rules: [PasswordRule]
}

public struct PasswordRule: Identifiable, Sendable {
    public let id: String
    public let description: String
    public let regex: String
    
    public init(id: String, description: String, regex: String) {
        self.id = id
        self.description = description
        self.regex = regex
    }
    
    public func isValid(password: String) -> Bool {
        let pattern = try? Regex(self.regex)
        if let pattern, password.wholeMatch(of: pattern) != nil {
            return true
        } else {
            return false
        }
    }
}

// MARK: - Mobile Password Rules

public struct MobilePasswordRules: Codable, Sendable {
    var rules: [String: [PasswordRulesSection]] = [:]

    public init() {}

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: DynamicCodingKeys.self)
        
        let regexes = try container.decode([String: String].self, forKey: DynamicCodingKeys(stringValue: "validationregexs")!)

        var parsedData: [String: [String: [String: String]]] = [:]

        for key in container.allKeys {
           let keyString = key.stringValue
           if keyString != "validationregexs" {
               let components = keyString.split(separator: "_").map(String.init)
               guard components.count == 2 else { continue }
               let section = components[0]
               let language = components[1]

               let sectionRules = try container.decode([String: String].self, forKey: key)

               if parsedData[language] == nil {
                   parsedData[language] = [:]
               }
               parsedData[language]?[section] = sectionRules
           }
        }

        for (language, sectionsData) in parsedData {
           var languageSections: [PasswordRulesSection] = []
           for (section, rulesData) in sectionsData {
               let rules = rulesData.map { (ruleId, description) in
                   PasswordRule(
                       id: ruleId,
                       description: description,
                       regex: regexes[ruleId] ?? ""
                   )
               }
               if let type = PasswordRulesType(rawValue: section) {
                   languageSections.append(PasswordRulesSection(type: type, rules: rules))
               }
           }
           self.rules[language] = languageSections
        }
    }
    
    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: DynamicCodingKeys.self)
        
        guard let valuesKey = DynamicCodingKeys(stringValue: "Mobile_Password_Rules") else {
            throw EncodingError.invalidValue("values", EncodingError.Context(
                codingPath: container.codingPath,
                debugDescription: "Could not create 'values' coding key."
            ))
        }
        
        var valuesContainer = container.nestedContainer(keyedBy: DynamicCodingKeys.self, forKey: valuesKey)

        var regexes: [String: String] = [:]
        
        for (language, sections) in rules {
            for section in sections {
                let sectionKeyString = "\(section.type.rawValue)_\(language)"
                guard let sectionKey = DynamicCodingKeys(stringValue: sectionKeyString) else { continue }
                
                var sectionRules: [String: String] = [:]
                for rule in section.rules {
                    sectionRules[rule.id] = rule.description
                    regexes[rule.id] = rule.regex
                }
                try valuesContainer.encode(sectionRules, forKey: sectionKey)
            }
        }
        
        let regexesKey = DynamicCodingKeys(stringValue: "validationregexs")!
        try valuesContainer.encode(regexes, forKey: regexesKey)
    }

    func passwordRules(for type: PasswordRulesType, locale: String? = nil) -> [PasswordRule]? {
        (self.rules[locale ?? ""] ?? self.rules[""])?.first(where: { $0.type == type})?.rules
    }

    private struct DynamicCodingKeys: CodingKey {
       var stringValue: String
       init?(stringValue: String) { self.stringValue = stringValue }
       var intValue: Int?
       init?(intValue: Int) { self.stringValue = "\(intValue)"; self.intValue = intValue }
    }
}
