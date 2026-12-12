//
//  LoyaltyEnvironment.swift
//  Loyalty
//
//  Created by Alan Downs on 11/25/24.
//

import Apollo
import SwiftUI
import Combine
import Common
import CommonData
import CommonUI
import MBoxes
import UXL
@preconcurrency import UXL

enum LoyaltyError: Error {
    case updateError(message: String?)
}

enum LoyaltyState {
    case unknown
    case signedOut
    case authenticating
    case authenticated(customerId: String, altCustomerId: String)
    case signedIn(guest: GuestInformation)
}

enum ExpirationType {
    case yearEnd
}

enum ViewState {
    case none
    case loading
    case success
    case failure
}

@Observable
class GuestAccount {
    var customerId: String
    var altCustomerId: String
    
    init(customerId: String, altCustomerId: String) {
        self.customerId = customerId
        self.altCustomerId = altCustomerId
    }
}

protocol GuestDataProvider {}

actor Customer {
    var altCustomerId: String?
    
    private let customerIDContinuation: AsyncStream<String?>.Continuation
    private let customerIDStream: AsyncStream<String?>
    
    public init() {
        var continuation: AsyncStream<String?>.Continuation!
        
        self.customerIDStream = AsyncStream { continuation = $0 }
        self.customerIDContinuation = continuation
    }
}

@Observable
class LoyaltyViewModel {
    var guestProfile: GuestProfile?
    
    private let guestService: GuestService
    
    public init(guestService: GuestService) {
        self.guestService = guestService
    }
    
}



@MainActor
@Observable
class LoyaltyEnvironment {
    let credentialManager: CredentialManagerActor
    
    let uxlService: UXLService
    let fetcher: FetcherAsync
    var store: PropertyStore?
    
    /// Navigation Path
    var navigationControl: BonvoyNavigationControl = .init()
    
    private(set) var loginState: LoginState = .loggedOut
    
    /// Delegate for module communication
    weak var delegate: LoyaltyModuleDelegate?
    var guestInformation: GuestInformation? { loginState.guestInformation }
    var programPartners: LoyaltyProgramPartners? { loginState.programPartners }
    var currentTier: LoyaltyTier? { loginState.guestInformation?.loyaltyTier }
    
    var showProfile: Bool = false
    var showLoyaltyCard: Bool = false
    var memberTierMessageAlreadyDisplayed = false
    var memberTierExpirationMessageAlreadyDisplayed = false
    var eliteSupportPhoneNumber: String? = "+12345678901" // TODO: load from config and mbox
    var ambassadorContactBoxPhoneInfo: AmbassadorContactBoxPhoneInfo?
    var ambassadorContactPhoneNumber: String {
        ambassadorContactBoxPhoneInfo?.callToActionText ?? ambassadorContactBoxPhoneInfo?.callToActionText2 ?? ""
    }
    var moreExperiences: [MoreExperiencesItem] = []
    private(set) var giftCardWalletSummary: GiftCardWalletSummary = .empty
    @ObservationIgnored
    private var giftCardWalletRefreshTask: Task<Void, Never>?

    private enum UserDefaultsKey {
        static let guestAwardCount = "guestAwardCount"
        static let previousFreeNightAwardsCount = "previousFreeNightAwardsCount"
        static let previousNightlyUpgradeAwardsCount = "previousNightlyUpgradeAwardsCount"
        static let previousSummaryGiftCardsCount = "previousSummaryGiftCardsCount"
    }

    var previousFreeNightAwardsCount: Int? {
        get {
            awardsUserDefaults?.object(forKey: UserDefaultsKey.previousFreeNightAwardsCount) as? Int
        }
        set {
            if let newValue {
                awardsUserDefaults?.set(newValue, forKey: UserDefaultsKey.previousFreeNightAwardsCount)
            } else {
                awardsUserDefaults?.removeObject(forKey: UserDefaultsKey.previousFreeNightAwardsCount)
            }
        }
    }

    var previousNightlyUpgradeAwardsCount: Int? {
        get {
            awardsUserDefaults?.object(forKey: UserDefaultsKey.previousNightlyUpgradeAwardsCount) as? Int
        }
        set {
            if let newValue {
                awardsUserDefaults?.set(newValue, forKey: UserDefaultsKey.previousNightlyUpgradeAwardsCount)
            } else {
                awardsUserDefaults?.removeObject(forKey: UserDefaultsKey.previousNightlyUpgradeAwardsCount)
            }
        }
    }
    
    var previousAwardCount: Int? {
        get {
            if UserDefaults.standard.object(forKey: UserDefaultsKey.guestAwardCount) == nil {
                 return nil
            } else {
                return UserDefaults.standard.integer(forKey: UserDefaultsKey.guestAwardCount)
            }
        }
        set {
            if let newValue {
                UserDefaults.standard.set(newValue, forKey: UserDefaultsKey.guestAwardCount)
            } else {
                UserDefaults.standard.removeObject(forKey: UserDefaultsKey.guestAwardCount)
            }
        }
    }
    
    var previousGiftCardsCount: Int? {
        get {
            awardsUserDefaults?.object(forKey: UserDefaultsKey.previousSummaryGiftCardsCount) as? Int
        }
        set {
            if let newValue {
                awardsUserDefaults?.set(newValue, forKey: UserDefaultsKey.previousSummaryGiftCardsCount)
            } else {
                awardsUserDefaults?.removeObject(forKey: UserDefaultsKey.previousSummaryGiftCardsCount)
            }
        }
    }
    
    var hasNewGiftCards: Bool {
        giftCardWalletSummary.hasNewGiftCards(previousGiftCardsCount ?? 0)
    }

    func markAwardsDetailPageViewed() {
        recordAwardsCountBaseline(
            freeNightAwardsCount: currentFreeNightAwardsCount,
            nightlyUpgradeAwardsCount: currentNightlyUpgradeAwardsCount
        )
        previousAwardCount = guestInformation?.loyaltyInformation.awardsCount
    }
    
    func markGiftCardsViewed() {
        previousGiftCardsCount = giftCardWalletSummary.totalCount
    }

    func recordAwardsCountBaseline(freeNightAwardsCount: Int, nightlyUpgradeAwardsCount: Int) {
        previousFreeNightAwardsCount = freeNightAwardsCount
        previousNightlyUpgradeAwardsCount = nightlyUpgradeAwardsCount
    }

    func hasNewAwards(in awards: [GuestAward]) -> Bool {
        let currentFreeNightAwardsCount = awards.count(where: { $0.type == .freeNightAward })
        let currentNightlyUpgradeAwardsCount = awards
            .filter { $0.type == .nightlyUpgrade }
            .reduce(0) { $0 + $1.count }

        let previousFreeNightAwardsCount = self.previousFreeNightAwardsCount ?? currentFreeNightAwardsCount
        let previousNightlyUpgradeAwardsCount = self.previousNightlyUpgradeAwardsCount ?? currentNightlyUpgradeAwardsCount

        return currentFreeNightAwardsCount > previousFreeNightAwardsCount ||
               currentNightlyUpgradeAwardsCount > previousNightlyUpgradeAwardsCount
    }
    
    var hasExpiringAwards: Bool {
        guard let altCustomerId: String else { return false }
        return (guestInformation?.loyaltyInformation.expiringAwardsCount ?? 0) != 0
    }

    private var awardsUserDefaults: UserDefaults? {
        guard let altCustomerId: String else { return nil }
        return UserDefaults.forUser(altCustomerId: altCustomerId)
    }

    private var currentFreeNightAwardsCount: Int {
        guestInformation?.loyaltyInformation.awards.count(where: { $0.type == .freeNightAward }) ?? 0
    }

    private var currentNightlyUpgradeAwardsCount: Int {
        guestInformation?.loyaltyInformation.awards
            .filter { $0.type == .nightlyUpgrade }
            .reduce(0) { $0 + $1.count } ?? 0
    }
    
    // Payment Methods Lookup...
    var paymentMethods: [UXLPaymentMethodResponse]?
    var paymentMethodFetching: Bool = false
    
    // promotions Lookup
    var promotionsModel: PromotionsOffersModel?
    var promotionsFetching: ViewState = .none
    var promotionRegistering: ViewState = .none
    var promotionRegisteringFailMessage: String = ""
    @ObservationIgnored
    var promotionSections: [PromotionsSection] {
        [.newPromotion, .registeredPromotion, .trendingOffers, .recommendedForYou, .fromYourWishList, .pastPromotion]
    }
    @ObservationIgnored
    var promotionHomeSections: [PromotionsSection] {
        [.newPromotion, .registeredPromotion]
    }
    
    // offers
    var contentService: LoyaltyContentService
    var trendingOffers: [RecommendForYouModel] = []
    
    // wishlist
    var currentWishlists: [Wishlist] = []
    var favoriteWishlistProperties: [PropertyData] = []
    var recentProperties: [PropertyData] = []
    
    /// Cached lookup categorized
    private var stayFeatures: [LookupGroup]?
    
    /// QRV UserRelationshipInformation
    private(set) var userRelationshipInfo: UserRelationshipInformation?
    
    private(set) var customerId: String?
    private(set) var altCustomerId: String?
    
    private(set) var forPreview: Bool = false
    // MARK: - Services
    let activityService: AccountActivityService
    
    var totalPoints: Int {
        guestInformation?.loyaltyInformation.rewards.currentPointsBalance ?? 0
    }
    
    var pointsExpirationDate: Date? {
        guestInformation?.loyaltyInformation.rewards.datePointsExpire
    }
    
    var lastActivityDate: Date? {
        guestInformation?.loyaltyInformation.rewards.lastQualifyingActivityDate
    }
    
    var eliteLifetimeCode: String? {
        guestInformation?.loyaltyInformation.rewards.eliteLifetimeCode
    }
    
    var eliteLifetimeDescription: String? {
        guestInformation?.loyaltyInformation.rewards.eliteLifetimeDescription
    }
    
    var hasAchievedLifetimeLevel: Bool {
        guard let eliteLifetimeCode = eliteLifetimeCode else { return false }
        return eliteLifetimeCode == LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER.rawValue ||
               eliteLifetimeCode == LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER.rawValue ||
               eliteLifetimeCode == LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER.rawValue ||
               eliteLifetimeCode == LoyaltyTierLevelType.TITANIUM_LIFETIME_ELITE_MEMBER.rawValue
    }
    
    var isLifetime: Bool {
        guestInformation?.loyaltyInformation.rewards.loyaltyTierLevelType.isLifetime ?? false
    }
    
    func isAccountExpiring(type: ExpirationType) -> Bool {
        switch type {
        case .yearEnd:
            let missingNightsToRenew = (guestInformation?.loyaltyInformation.rewards.eliteNightsToRenewCurrent ?? 0) > 0
            let isLifetimeMember = guestInformation?.loyaltyInformation.rewards.loyaltyTierLevelType.isLifetime != false
            var components = DateComponents(calendar: Calendar.current)
            let year = Calendar.current.component(.year, from: Date())
            components.setValue(1, for: .day)
            components.setValue(11, for: .month)
            components.setValue(year, for: .year)
            let thresholdDate = Calendar.current.date(from: components)!
            let isWithin2Months = thresholdDate <= Date()
            
            return !isLifetimeMember && missingNightsToRenew && isWithin2Months
        }
    }
    
    /// Callback for when guest info is updated
    var onGuestInfoUpdate: ((GuestInformation?, String?) -> Void)?
    func cacheUserGuestData() {
        if let guestInfo = guestInformation, let altCustomerId: String, let customerId: String {
            let personInfo = guestInfo.personInfo
            let cachedUserData: CachedGuestData = .init(firstName: guestInfo.localeGivenName ?? guestInfo.givenName,
                                                        lastName: guestInfo.guestProfile.localSurname ?? guestInfo.surname,
                                                        phone: personInfo.phoneMobile,
                                                        email: personInfo.email,
                                                        postalCode: personInfo.postalCode,
                                                        country: "CN",
                                                        city: personInfo.city,
                                                        addressLine1: personInfo.streetAddress1,
                                                        addressLine2: personInfo.streetAddress2,
                                                        stateProvince: personInfo.stateProvince,
                                                        altCustomerId: altCustomerId,
                                                        customerId: customerId)
            cachedUserData.saveUserCache()
        }
    }
    /// Callback for when user signs out
    var onSignOut: (() -> Void)?
    
    init(fetcher: FetcherAsync, credentialManager: CredentialManagerActor = .noStorage, propertyStore: PropertyStore?) {
        self.fetcher = fetcher
        self.uxlService = UXLService(apolloService: fetcher)
        self.credentialManager = credentialManager
        self.activityService = UXLAccountActivityService(fetcher: fetcher)
        // AuthEnvironment will register this as AuthAwareObserver
        self.contentService = LoyaltyContentServiceImpl()
        self.store = propertyStore
    }
    
    init(fetcher: FetcherAsync, credentialManager: CredentialManagerActor = .noStorage, forPreview: Bool) {
        self.fetcher = fetcher
        self.uxlService = UXLService(apolloService: fetcher)
        self.credentialManager = credentialManager
        
        self.activityService = UXLAccountActivityService(fetcher: fetcher)
        self.forPreview = forPreview
        // AuthEnvironment will register this as AuthAwareObserver
        self.contentService = LoyaltyContentServiceImpl()
    }
    
    func guestSignOut()  {
        Task { [weak self] in
                guard let self else { return }

                if let altCustomerId = self.altCustomerId {
                    try? await PushNotificationService.shared.unregisterService(userId: altCustomerId)
                }

                await MainActor.run {
                    self.navigationControl = .init()
                    self.customerId = nil
                    self.altCustomerId = nil
                    self.showProfile = false
                    self.showLoyaltyCard = false
                    self.loginState = .loggedOut
                    self.paymentMethods = []
                    self.giftCardWalletSummary = .empty
                    self.previousAwardCount = nil
                    self.memberTierMessageAlreadyDisplayed = false

                    self.onSignOut?()
                }
            }

            Task { [uxlService] in
                await uxlService.guestSignOut()
            }
    }
    
    
    func setLoginState(_ loginState: LoginState) {
        self.loginState = loginState
            
        // If the User is Authenticated...
        if case .authenticated(let customerId, let altCustomerId) = loginState {
            memberTierMessageAlreadyDisplayed = false
            self.customerId = customerId
            self.altCustomerId = altCustomerId
        }
    }
    
    
    func refreshProfile(altCustomerId: String, service: UXLService, isAfterLogin: Bool = false, skipPushNotificationSync: Bool = false) async throws  {
        do {
            var guestInfo: GuestInformation?
            // if the state is after login, and also caches the account data, then direct return the cache and create another task to query
            // remote profile
            if let cachedInformation = GuestInformation.cachedGuestInformation(for: altCustomerId), isAfterLogin {
                guestInfo = cachedInformation
                Task {
                    await delegate?.refreshGuestCredential()
                    try? await self.refreshProfile(altCustomerId: altCustomerId, service: service)
                }
            } else {
            // if there is no account cache or the state is not after login, it is real profile refresh, request profile data from remote directly
                await delegate?.refreshGuestCredential()
                guestInfo = try await service.guestProfileStream(altCustomerId: altCustomerId, isAfterLogin: isAfterLogin)
            }
            
            if let guestInfo {
                self.loginState =  .loggedIn(guest: guestInfo)
                cacheUserGuestData()
                // Notify delegate with guest info
                onGuestInfoUpdate?(guestInfo, nil)
                if !skipPushNotificationSync {
                    try updatePushNotificationStatus(guestInfo: guestInfo, altCustomerId: altCustomerId)
                }
                Task {
                    await delegate?.refreshGuestCredential()
                    await refreshGiftCardWallet()
                    await refreshPromotions()
                }
            } else {
                if isAfterLogin {
                    await retrieveUserProfileDataError()
                } else {
                    throw UXLError.badServer("server error")
                }
            }
        } catch {
            if isAfterLogin {
                await retrieveUserProfileDataError()
            } else {
                throw error
            }
        }
    }

    private func updatePushNotificationStatus(guestInfo: GuestInformation, altCustomerId: String) throws {
            Task {
                let isMarketingPushOn = UserDefaults.forUser(altCustomerId: altCustomerId).bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
                let isTransacationalPushOn = guestInfo.isTransacationalPushOn
                UserDefaults.forUser(altCustomerId: altCustomerId).set(isTransacationalPushOn, forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)

                try await PushNotificationService.shared.registService(userId: altCustomerId,
                                                                       transacationalPushOptIn: isTransacationalPushOn,
                                                                       marketingPushOptIn: isMarketingPushOn)
            }
        }

    func retrieveUserProfileDataError() async {
        onGuestInfoUpdate?(nil, LocalizedStringResource.Loyalty.loginSignInServerErrorMessage.localizedString)
    }
    
    func updatePassword(oldPassword: String, newPassword: String) async throws {
        let userName = guestInformation?.guestProfile.customerNumber
        
        let input = LoyaltyUXLGraph.HrtUpdateCustomerPasswordInput(
            username: GraphQLNullable.from(userName),
            newPassword: newPassword,
            oldPassword: oldPassword
        )
        let mutation = LoyaltyUXLGraph.IOSChinaMutateCustomerPasswordMutation(input: input)
        let result = try await uxlService.perform(mutation: mutation)
        
        if let status = result.data?.highRiskTransaction?.updateCustomerPassword?.asResponseStatus, let httpStatus = status.httpStatus, httpStatus >= 400 {
            throw LoyaltyError.updateError(message: status.messages.first?.user?.message)
        }
    }
    
    ///skipPushNotificationSync: set to true to sync push notification state if necessary.
    func refreshGuestData(skipPushNotificationSync: Bool = false) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        try await refreshProfile(altCustomerId: altCustomerId, service: uxlService, skipPushNotificationSync: skipPushNotificationSync)
    }
    
    func getQRCodeForCurrentUser() async throws -> String? {
        guard let altCustomerId else { return nil }
        
        let qrCodeString = try await uxlService.guestQRCode(altCustomerId: altCustomerId)
        return qrCodeString
    }
    
    func lookupStayFeatures() async throws -> [LookupGroup] {
        if let stayFeatures {
            return stayFeatures
        }
        
        let stayFeatures = try await uxlService.lookupStayFeatures()
        self.stayFeatures = stayFeatures
        return stayFeatures
    }
    
    
    func currentFeatures(features: [PreferenceFeatureGroup]? = nil, additionalLovCodes: [String]? = nil) async throws -> PreferenceEditorValues? {
        let service = uxlService
        
        guard let altCustomerId else { return nil }
        async let lookupStayFeatures = lookupStayFeatures()
        async let featureValues = service.guestStayPreferences(altCustomerId: altCustomerId)
        
        var (lookupGroups, guestPreferences) = (try await lookupStayFeatures, try await featureValues)
        
        let endpoints = features?.compactMap { $0.lookupLabel.lowercased() }
        let lovCodes = features?.compactMap { $0.lovCode.lowercased() }
        
        if let endpoints, let lovCodes {
            lookupGroups = lookupGroups.filter { endpoints.contains($0.label.lowercased()) }
            guestPreferences = guestPreferences?.filter { lovCodes.contains($0.code.lowercased()) || additionalLovCodes?.contains($0.code.lowercased()) == true}
        }
        
        let editorValues = PreferenceEditorValues(lookupGroups: lookupGroups, guestPreferences: guestPreferences)
        
        return editorValues
    }
    
    func ambassadorPreferences() async throws -> AmbassadorPreferences? {
        guard let altCustomerId else { return nil }
        
        return try await uxlService.ambassadorPreferences(altCustomerId: altCustomerId)
    }
    
    func updateAmbassadorExperiences(sportsCodes: [String] = [], musicCodes: [String] = [], otherEventsCodes: [String] = []) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        
        let sportsInput = sportsCodes.compactMap {
            GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceSportsOptionsCodes>(rawValue: $0)
        }
        let musicInput = musicCodes.compactMap {
            GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceMusicOptionsCodes>(rawValue: $0)
        }
        let otherEventsInput = otherEventsCodes.compactMap {
            GraphQLEnum<LoyaltyUXLGraph.CustomerPreferenceExperienceOtherEventsOptionsCodes>(rawValue: $0)
        }
        
        let experienceInput = LoyaltyUXLGraph.CustomerPreferenceExperienceInput(sports: sportsInput, music: musicInput, otherEvents: otherEventsInput)
        let input = LoyaltyUXLGraph.SaveCustomerPreferenceExperienceInput(customerId: altCustomerId, liveEvents: experienceInput)
        let mutation = LoyaltyUXLGraph.IOSChinaMutateAmbassadorExperiencePreferencesMutation(input: input)
        
        let result = try await uxlService.perform(mutation: mutation)
        
        if let error = result.errors?.first {
            throw LoyaltyError.updateError(message: error.message ?? "")
        }
    }
    
    func updateAmbassadorServicePreferences(contactOptionCode: String?, contactOptionTimeCodes: [String], favoriteBusinessBrands: [String], favoriteLeisureBrands: [String]) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        
        var contactMethod: LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactMethodOptionsCodes = .none
        if let contactOptionCode {
            contactMethod = .init(rawValue: contactOptionCode) ?? .none
        }
        let favoriteBusinessBrandCodes: [GraphQLEnum<LoyaltyUXLGraph.BrandCodes>] = favoriteBusinessBrands.compactMap { brandCode in
            guard let brand = LoyaltyUXLGraph.BrandCodes(rawValue: brandCode.uppercased()) else { return nil }
            return .case(brand)
        }
        let favoriteLeisureBrandCodes: [GraphQLEnum<LoyaltyUXLGraph.BrandCodes>] = favoriteLeisureBrands.compactMap { brandCode in
            guard let brand = LoyaltyUXLGraph.BrandCodes(rawValue: brandCode.uppercased()) else { return nil }
            return .case(brand)
        }
        print("business brands: \(favoriteBusinessBrands)\t\(favoriteBusinessBrandCodes)")
        let input = LoyaltyUXLGraph.SaveCustomerPreferenceAmbassadorInput(
            customerId: altCustomerId,
            contactMethod: GraphQLNullable.from(.case(contactMethod)),
            bestContactTime: GraphQLNullable.from(contactOptionTimeCodes.compactMap({ code in
                guard let enumValue = LoyaltyUXLGraph.CustomerPreferenceAmbassadorContactTimeOptionsCodes(rawValue: code) else { return nil }
                return .case(enumValue)
            })),
            favoriteBusinessBrands: GraphQLNullable.from(favoriteBusinessBrandCodes),
            favoriteLeisureBrands: GraphQLNullable.from(favoriteLeisureBrandCodes)
        )
        
        let mutation = LoyaltyUXLGraph.IOSChinaMutateAmbassadorServicePreferencesMutation(input: input)
        
        let result = try await uxlService.perform(mutation: mutation)
        
        if let error = result.errors?.first {
            throw LoyaltyError.updateError(message: error.message ?? "")
        }
    }
    
    func updateAmbassadorPersonalInfoPreferences(preferredName: String?, parterName: String?, industryCode: String?, children: [AmbassadorPreferences.Child], pets: [AmbassadorPreferences.Pet], ) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        
        let petsInput: [LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetInput] = pets.compactMap { pet -> LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetInput? in
            guard let petName = pet.name else { return nil }
            
            var petTypeInput: GraphQLNullable<GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetList>> = GraphQLNullable.none
            if let type = pet.typeCode, let petType = LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetList(rawValue: type) {
                petTypeInput = GraphQLNullable.from(.case(petType))
            }
            var travelInput: GraphQLNullable<GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTravelOptionsCodes>> = GraphQLNullable.none
            if let code = pet.travelWithOwnerCode, let travelOptionsCode = LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetTravelOptionsCodes(rawValue: code) {
                travelInput = GraphQLNullable.from(.case(travelOptionsCode))
            }
            
            return LoyaltyUXLGraph.CustomerPreferencePersonalInfoPetInput(petName: petName, petType: petTypeInput, travelsWithPet: travelInput)
        }
        
        let childrenInput = children.compactMap { child -> LoyaltyUXLGraph.CustomerPreferencePersonalInfoChildrenInput? in
            guard let name = child.name.nilIfBlank() else { return nil }
            
            let childAge: GraphQLNullable<Int32> = child.age != nil ? .some(Int32(child.age ?? 0)) : .none
            
            return LoyaltyUXLGraph.CustomerPreferencePersonalInfoChildrenInput(name: name, age: childAge, lastModifiedDate: LoyaltyUXLGraph.Date.currentDate)
        }
        
        var industryCodeInput: GraphQLNullable<GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes>> = GraphQLNullable.none
        if let industryCode, let enumIndustryCode = LoyaltyUXLGraph.CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes(rawValue: industryCode) {
            industryCodeInput = GraphQLNullable<GraphQLEnum<LoyaltyUXLGraph.CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes>>.from(.case(enumIndustryCode))
        }
                
        let input = LoyaltyUXLGraph.SaveCustomerPreferencePersonalInfoInput(
            customerId: altCustomerId,
            preferredName: GraphQLNullable.from(preferredName),
            partner: GraphQLNullable.from(parterName),
            pets: GraphQLNullable.from(petsInput),
            children: GraphQLNullable.from(childrenInput),
            industryOccupation: industryCodeInput
        )
        
        let mutation = LoyaltyUXLGraph.IOSChinaMutateAmbassadorPersonalInfoPreferencesMutation(input: input)
        let result = try await uxlService.perform(mutation: mutation)
        
        if let error = result.errors?.first {
            throw LoyaltyError.updateError(message: error.message ?? "")
        }
    }
    
    func updateCurrentFeature(featureGroup: PreferenceFeatureGroup, lookupCodes: [String]) async throws -> PreferenceEditorValues? {
        guard let altCustomerId else { return nil }
        async let lookupStayFeatures = lookupStayFeatures()
        async let featureValues = uxlService.guestUpdateStayPreferences(altCustomerId: altCustomerId, featureGroup: featureGroup, lookupCodes: lookupCodes)
        
//        let (lookupGroups, guestPreferences) = (try await lookupStayFeatures, try await featureValues)
        let (_, _) = (try await lookupStayFeatures, try await featureValues)
//        let endpoints = featureG?.compactMap { $0.endPoint.lowercased() }
//        let lovCodes = features?.compactMap { $0.lovCode.lowercased() }
//        
//        if let endpoints, let lovCodes {
//            lookupGroups = lookupGroups.filter { endpoints.contains($0.label.lowercased()) }
//            guestPreferences = guestPreferences?.filter { lovCodes.contains($0.code.lowercased()) }
//        }
//        
//        let editorValues = PreferenceEditorValues(lookupGroups: lookupGroups, guestPreferences: guestPreferences)
//        
        return nil
    }
    
    func updateRoomPreferences(lookupCodes: [String]) async throws {
        // the latest revision token is required to make room preference updates
        try await refreshGuestData()
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        _ = try await uxlService.guestUpdateRoomPreferences(altCustomerId: altCustomerId, revisionToken: revisionToken, lookupCodes: lookupCodes)
    }
    
    func updateLoyaltyRewards(currency: String, airlineCode: String?, frequentFlyerNumber: String?) async throws {
        // the latest revision token is required to make room preference updates
        try await refreshGuestData()
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        _ = try await uxlService.guestUpdateLoyaltyRewards(altCustomerId: altCustomerId, revisionToken: revisionToken, currency: currency, airlineCode: airlineCode, frequentFlyerNumber: frequentFlyerNumber)
        try await refreshGuestData()
    }
    
    func loadCreditCardTypes() throws -> any AsyncSequence<[PickerData], any Error> {
        let query = LoyaltyUXLGraph.IOSChinaLoyaltyLookupCreditCardTypesQuery()
        
        let results = try fetcher.fetchStream(query: query)
        
        return results.map{ result in
            result.data?.lookupCreditCardTypes?.lookups?.compactMap { cardType in
                guard let code = cardType?.code, let label = cardType?.label else { return nil }
                return PickerData(key: code, label: label)
            } ?? []
        }
    }
    
    func loadCreditCardPurposes() throws -> any AsyncSequence<[PickerData], any Error> {
        let query = LoyaltyUXLGraph.IOSChinaLookupByTypeQuery(type: .case(.creditCardPurposeTypes))
        let results = try fetcher.fetchStream(query: query)
        
        return results.map{ result in
            result.data?.lookupsByType?.lookups?.compactMap { cardType in
                guard let code = cardType?.code, let label = cardType?.label else { return nil }
                return PickerData(key: code, label: label)
            } ?? []
        }
    }
    
    func loadRewardsLevelType() throws -> any AsyncSequence<[RewardsLevelType], any Error> {
        let query = LoyaltyUXLGraph.IOSChinaLookupRewardsLevelTypesQuery()
        let results = try fetcher.fetchStream(query: query)
        
        return results.map { result in
            result.data?.lookupRewardsLevelTypes?.lookups?.compactMap { lookup in
                guard let code = lookup?.code, !code.isBlank() else { return nil }
                return RewardsLevelType(code: code, nightsRequired: lookup?.nightsRequired ?? 0)
            } ?? []
        }
    }
    
    func navigateToProfile() {
        navigationControl.push(AccountRootNavigation.profile)
    }
    
    // MARK: - Service calls
    func refreshActivity() throws -> any AsyncSequence<CustomerAccountActivity, any Error> {
        guard let altCustomerId = altCustomerId else {
            throw AccountActivityServiceError.failed
        }
        
        return activityService.fetchAccountActivity(for: altCustomerId)
    }
    
    
    // MARK: - Loyalty Card Functions
    func launchProgramBenefits(_ isFromLoyaltyCard: Bool = false) async {
        navigationControl.push(AccountRootNavigation.benefits(isFromLoyaltyCard: isFromLoyaltyCard))
    }
    
    func switchToAccountActivity() {
        navigationControl.popToRoot()
        navigationControl.push(AccountRootNavigation.accountActivity)
    }
    
    // MARK: - Security Preference Changes
    func updateSecurityPreferences(enhancedSecurity: Bool, useBiometrics: Bool) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        
        let mutation = LoyaltyUXLGraph.IOSChinaLoyaltyMutateGuestAuthPreferencesMutation(input: .init(customerId: altCustomerId, mfaOptIn: enhancedSecurity))
        _ = try await fetcher.perform(mutation: mutation)
    }
    
    // MARK: - Payment Methods Refresh
    func refreshPaymentMethods() async throws {
        paymentMethodFetching = true
        defer { paymentMethodFetching = false }
        
        let retrieveMethods = retrievePaymentMethods()
        for try await methods in retrieveMethods {
            self.paymentMethods = methods
        }
    }
    
    // MARK: - promotion offers Refresh
    func refreshPromotions() async {
        promotionsFetching = .loading
        do {
            let retrievePromotions = retrievePromotionsService()
            for try await promotion in retrievePromotions {
                self.promotionsModel = .init(promotions: promotion)
            }
            promotionsFetching = .success
        } catch {
            self.promotionsFetching = .failure
        }
    }
    
    func registerPromotion(for promotion: GuestPromotion, completionAction: (ViewState) -> Void) async {
        promotionRegistering = .loading
        do {
            let registerStates = register(promotion)
            for try await _ in registerStates {
                promotionRegistering = .success
                let registeredPromotions = retrievePromotionsService()
                for try await promotion in registeredPromotions {
                    // refresh home page
                    self.promotionsModel = .init(promotions: promotion)
                }
                completionAction(promotionRegistering)
            }
        } catch {
            if case let PromotionsError.registerMessageError(message) = error {
                self.promotionRegisteringFailMessage = message ?? ""
            }
            promotionRegistering = .failure
            completionAction(promotionRegistering)
        }
    }
    
    // Content Service
    @MainActor
    func fetchOffers() async throws {
        self.trendingOffers = (try await self.contentService.fetchPromotionOffers())
    }
    
    @MainActor
    func fetchAmbassdorContactPhoneInfo() async throws {
        self.ambassadorContactBoxPhoneInfo = (try await self.contentService.fetchAmbassadorContact())
    }
    
    @MainActor
    func fetchMoreExperiences() async throws {
        self.moreExperiences = try await self.contentService.fetchMoreExperiences()
    }
    
    func updateGender(_ gender: String?) async throws {
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        
        try await uxlService.updateGender(gender, altCustomerId: altCustomerId, revisionToken: revisionToken)
    }
    
    func updateBirthday(_ birthday: String?) async throws {
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        
        try await uxlService.updateBirthday(birthday, altCustomerId: altCustomerId, revisionToken: revisionToken)
    }
    
    func updateWeddingAnniversary(_ anniversary: String) async throws {
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        
        try await uxlService.updateWeddingAnniversary(anniversary, altCustomerId: altCustomerId, revisionToken: revisionToken)
    }
    
    func updateContactInformation(_ personalInformation: PersonalInformation) async throws {
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        
        try await uxlService.updateContactInformation(personalInformation, altCustomerId: altCustomerId, revisionToken: revisionToken)
    }
    
    func checkMobileAuthEnabled() async -> Bool {
        guard let customerId, !customerId.isBlank() else { return true }
        guard let phoneNumber = guestInformation?.contactInformation.mobilePhone?.number, !phoneNumber.isBlank() else { return true }
        // the register mobile phone function can only be suited for CN customers.
        guard let countryCode = guestInformation?.contactInformation.addresses.first?.countryCode, countryCode == "CN" else { return true }
        guard let metadata = try? await uxlService.checkCustomerAuthStatus(with: customerId) else { return true }
        return metadata.isPhoneAuthEnabled
    }
}

/// Just refactoring this to use LoyaltyEnvironment for right now...
extension LoyaltyEnvironment {
    func paymentService() throws -> PaymentMethodService {
        guard !forPreview else { return MockPaymentMethodService() }
        guard let altCustomerId else {
            throw SecurityError.notLoggedIn
        }
        
        return EAPIPaymentMethodService(restSync: fetcher, altCustomerId: altCustomerId)
    }
    
    func retrievePaymentMethods() -> AsyncThrowingStream<[UXLPaymentMethodResponse], any Error> {
        do {
            let service = try paymentService()
            return service.retrievePaymentMethods()
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
    
    /// returns the id for the newly created payment method
    func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        var memberInformation: PaymentMethodMemberInformation? = nil
        if let guestInfo = guestInformation {
            let address = guestInfo.contactInformation.addresses.first(where: {
                $0.primary
            })
            memberInformation = PaymentMethodMemberInformation(
                memberEmailAddress: guestInfo.contactInformation.emails.first(where: {
                    $0.primary
                })?.address ?? "",
                memberCountry: address?.countryCode ?? "",
                memberCity: address?.city ?? "",
                memberId: guestInfo.loyaltyInformation.rewards.number,
                memberLevel: guestInfo.loyaltyInformation.rewards.loyaltyTierLevelType.rawValue,
                memberPostalCode: address?.postalCode ?? ""
            )
        }
        
        let request = UXLAddPaymentMethodRequest(
            ccNumber: input.creditCardNumber,
            expiration: PaymentMethodRequestExpiration(
                month: input.expirationMonth,
                year: input.expirationYear
            ),
            memberInformation: memberInformation,
            nickname: input.cardNickname,
            panLast4: String(input.creditCardNumber.suffix(4)),
            paymentIssuerType: PaymentMethodRequestPaymentIssuerType(code: input.creditCardTypeCode),
            paymentMethodType: PaymentMethodRequestPaymentMethodType(),
            preferred: input.preferred,
            purpose: PaymentMethodRequestPurpose(
                code: input.purposeCode)
        )
        
        
        let result = try await paymentService().add(request: request)
        guard let paymentMethodId = result.first?.paymentMethodId else {
            throw NSError(domain: "Payment Method Response", code: 1, userInfo: [NSLocalizedDescriptionKey : "No payment method returned"])
        }
        paymentMethods = result
        return paymentMethodId
    }
    
    func editPaymentMethod(for paymentMethodId: String, with input: PaymentMethodInput) async throws {        
        let request = UXLEditPaymentMethodRequest(
            expiration: PaymentMethodRequestExpiration(
                month: input.expirationMonth,
                year: input.expirationYear
            ),
            nickname: input.cardNickname,
            paymentIssuerType: PaymentMethodRequestPaymentIssuerType(code: input.creditCardTypeCode),
            preferred: input.preferred,
            purpose: PaymentMethodRequestPurpose(
                code: input.purposeCode
            ),
            revisionToken: input.revisionToken ?? ""
        )
        
        let result = try await paymentService().update(paymentMethodId: paymentMethodId, request: request)
        guard let paymentMethodId = result.first?.paymentMethodId else {
            throw NSError(domain: "Payment Method Response", code: 1, userInfo: [NSLocalizedDescriptionKey : "No payment method returned"])
        }
    }
    
    
    
    func delete(paymentMethodId: String) async throws {
        try await paymentService().delete(paymentMethodId: paymentMethodId)
    }
    
    func update(paymentMethodId: String, request: UXLEditPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse] {
        try await paymentService().update(paymentMethodId: paymentMethodId, request: request)
    }
}

extension LoyaltyEnvironment {
    func promotionService() throws -> PromotionsService {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        return GuestPromotionsService(restSync: fetcher, altCustomerId: altCustomerId)
    }
    
    func retrievePromotionsService() -> AsyncThrowingStream<[GuestPromotion], any Error> {
        do {
            let service = try promotionService()
            return service.retrievePromotions()
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
    
    func register(_ promotion: GuestPromotion) -> AsyncThrowingStream<Data, any Error> {
        do {
            let service = try promotionService()
            return service.registerPromotions(for: promotion)
        } catch let error {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
}

enum SecurityError: Error {
    case notLoggedIn
    case requiresElevatedToken
    
}


typealias PrefTuple = (PreferenceFeatureGroup, LookupGroup, [LookupItem])



struct PrefSelectionGroup: Hashable {
    var preference: PreferenceFeatureGroup
    var lookupGroup: LookupGroup
    var selection: [LookupItem]
}


extension PrefSelectionGroup: Samplable {
    static var sample: PrefSelectionGroup {
        return .init(preference: .golf,
                     lookupGroup: .init(id: .golfInterestOptionsGpc8, label: "Golf Interest Options", lookupItems: [
                        .init(code: "ENTHU", description: "Enthusastic", label: nil, enumCode: nil),
                        .init(code: "CASUAL", description: "Casual", label: nil, enumCode: nil),
                        .init(code: "NOINTR", description: "No Interest", label: nil, enumCode: nil),
                        
                     ]),
                     selection: [
                        .init(code: "ENTHU", description: "Enthusastic", label: nil, enumCode: nil)
                     ])
    }
}

                                                                                                       
struct PreferenceEditorValues: Codable {
    let lookupGroups: [LookupGroup]
    let guestPreferences: [FeatureLookup]?
    
    func lookupGroupTuple(for featureGroup: PreferenceFeatureGroup) -> PrefSelectionGroup? {
        let filteredGroup = lookupGroups
                            .filter { featureGroup.lookupType.contains($0.id) }
        
        
        let selectedItems = preferences(for: featureGroup)
        
        guard let lookupGroup = filteredGroup.first else { return nil }
        
        return PrefSelectionGroup(preference: featureGroup, lookupGroup: lookupGroup, selection: selectedItems)
    }
    
    func preferences(for featureGroup: PreferenceFeatureGroup) -> [LookupItem] {
        let filtered = lookupGroups
                            .filter { featureGroup.lookupType.contains($0.id) }
                            .flatMap { $0.lookupItems }
        
       
        let preferences = guestPreferences ?? []
        
        let prefSet = preferences
                        .first { $0.code == featureGroup.lovCode || $0.code == featureGroup.lookupLabel }
                        
        if let value = prefSet?.value {
            return filtered.filter { value.contains($0.code) }
        } else {
            return []
        }
    }
    
    func secondaryLabel(for featureGroup: PreferenceFeatureGroup) -> String {
        let featurePrefs = self.preferences(for: featureGroup)
        
        return ListFormatter.localizedString(byJoining: featurePrefs.compactMap(\.label))
    }
}
    


struct StayFeature {
    let lookupGroup: LookupGroup
    
    let code: String
    let enumCode: String
    let label: String
    let description: String?
    let value: String?
}






// MARK: Previews/Testing
extension LoyaltyEnvironment {
    static func previewEnvironment(fetcher: FetcherAsync = MockFetcher(mockRegistry: .defaultMockRegistry)) -> LoyaltyEnvironment {
        let credentialManager = CredentialManagerActor.mockStorage
        let propertyStore: PropertyStore? = {
            if let mockGraphQLProvider = fetcher as? GraphQLProvider {
                return PropertyStore(uxl: mockGraphQLProvider)
            }
            return nil
        }()
        let loyaltyEnvironment: LoyaltyEnvironment = .init(fetcher: fetcher, credentialManager: credentialManager, propertyStore: propertyStore)

        return loyaltyEnvironment
    }
}

extension View {
    
    func previewLoyaltyEnvironment(authEnvironment: AuthEnvironment? = nil) -> some View {
        var authEnv = authEnvironment
        let loyaltyEnvironment = LoyaltyEnvironment.previewEnvironment()
        
        if authEnv == nil {
            let gqlService = loyaltyEnvironment.uxlService.apolloFetcher as! ApolloGQLService
            authEnv = AuthEnvironment(fetcher:  gqlService, credentialManager: .noStorage)
        }
        
//        authEnv?.register(module: loyaltyEnvironment)
        
        return self.environment(LoyaltyEnvironment.previewEnvironment())
            .authEnvironment(authEnv!)
            .previewLocale()
    }
    
    
}




struct LoyaltyModuleTrait: PreviewModifier {
    static func makeSharedContext() async throws -> LoyaltyEnvironment {
        let loyaltyEnvironment: LoyaltyEnvironment = .init(
            fetcher: MockFetcher(mockRegistry: .defaultMockRegistry),
            credentialManager: .mockStorage,
            forPreview: true
        )
        
        return loyaltyEnvironment
    }
    
    func body(content: Content, context: LoyaltyEnvironment) -> some View {
        content
            .environment(context)
            .environment(\.fetcher, context.fetcher)
            .snackbarContainer()
    }
}



extension PreviewTrait where T == Preview.ViewTraits {
    static var loyalty: Self = .modifier(LoyaltyModuleTrait())
}

// MARK: - AuthAwareObserver
extension LoyaltyEnvironment: AuthAwareObserver {
    public nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            await MainActor.run {
                // Handle auth state changes
                switch state {
                case .loggedIn(let guestData):
                    self.customerId = guestData.customerId
                    self.altCustomerId = guestData.altCustomerId
                    
                    // Update login state if needed
                    if case .loggedOut = self.loginState {
                        self.loginState = .authenticated(customerId: guestData.customerId, altCustomerId: guestData.altCustomerId)
                    }
                    
                    // Trigger login fetch
                    let altCustomerId = guestData.altCustomerId
                    Task {
                        do {
                            try await self.refreshProfile(altCustomerId: altCustomerId, service: self.uxlService, isAfterLogin: true)
                        } catch {
                            print("Error during afterLoginFetch: \(error)")
                        }
                    }
                    
                case .loggedOut:
                    self.customerId = nil
                    self.altCustomerId = nil
                    self.loginState = .loggedOut
                    self.onSignOut?()
                    
                case .authenticating:
                    // Could update UI to show authenticating state if needed
                    break
                    
                case .unknown:
                    // Initial state, no action needed
                    break
                }
            }
        }
    }
}

// wishlist refresh
extension LoyaltyEnvironment {
    @MainActor
    func handleCurrentWishlist(with wishlists: [Wishlist]) async {
        guard let store: PropertyStore, altCustomerId != nil, !wishlists.isEmpty else { return }
        self.currentWishlists = wishlists
        
        var properties: [PropertyData] = []
        currentWishlists.forEach { wishlist in
            wishlist.properties.forEach { property in
                if !properties.compactMap({ $0.id }).contains(property.id) {
                    properties.append(property)
                }
            }
        }
        // take use of property info stream cache system to receive the data
//        let mostLovedProperties = store.propertyInfoStream(propertyIds: properties.compactMap { $0.id })
//        for await property in mostLovedProperties {
//            self.favoriteWishlistProperties = [property]
//        }
        let propertyIds = properties.compactMap(\.id)
        self.favoriteWishlistProperties = await store.properties(for: propertyIds)
            .discardingError()
            .unsafeSendable()
            .collect()
    }
    
    @MainActor
    func loadRecentProperties() async {
        guard let store: PropertyStore,
              let propertyIds: [String] = delegate?.loadRecentPropertyIds(), !propertyIds.isEmpty else { return }
        self.recentProperties = await store.properties(for: propertyIds)
            .discardingError()
            .unsafeSendable()
            .collect()
    }
}

// navigation path
extension LoyaltyEnvironment {
    func navigateToWrapperWebView(url: URL?, useFragmentWebView: Bool = false) {
        if let destinationURL: URL = url {
            navigationControl.push(AccountRootNavigation.wrapWebview(destinationURL, useFragmentWebView: useFragmentWebView))
        }
    }
    
    func navigateToAuthenticateWebView(url: URL?) {
        if let destinationURL: URL = url {
            navigationControl.push(AccountRootNavigation.authenticateWebView(destinationURL))
        }
    }
    
    func navigateToEditProfileScreen() {
        navigationControl.popToRoot()
        navigationControl.push(AccountRootNavigation.profile)
        navigationControl.push(MyProfileNavigation.personalInformation)
    }
    
    func navigateToPromotionOfferScreen() {
        navigationControl.push(AccountRootNavigation.promotionsAndOffers)
    }
    
    func navigateToPromotionDetailScreen(promotion: GuestPromotion, shouldAutoRegister: Bool = false) {
        navigationControl.push(AccountRootNavigation.promotionDetail(promotion, shouldAutoRegister: shouldAutoRegister))
    }
    
    func navigateToHotelDetail(with propertyCode: String) {
        navigationControl.push(AccountRootNavigation.hotelDetail(propertyCode))
    }
    
    func navigateToGiftCards(_ presentNudge: Bool) {
        navigationControl.push(AccountRootNavigation.giftCards(presentNudge))
    }
    
    func navigateToEditProfileScreenFromGiftCard() {
        navigationControl.push(MyProfileNavigation.personalInformation)
    }
    
    func navigateToWishlistDetailScreen(wishlist: Wishlist) {
        navigationControl.push(WishlistNavigation.wishlistDetail(wishlist))
    }
    
    func navigateToWishlistMapScreen(wishlist: Wishlist) {
        navigationControl.push(WishlistNavigation.wishlistMap(wishlist))
    }
}

// extension for QRV related API fetches
extension LoyaltyEnvironment {
    private var cachedUserRelationshipInformation: UserRelationshipInformation? {
        set {
            guard let customerId: String else { return }
            UserDefaults.forUser(altCustomerId: customerId).saveBase64Data(obj: newValue, for: UserRelationshipInformation.cachedKey)
        }
        
        get {
            guard let customerId: String else { return nil }
            return UserDefaults.forUser(altCustomerId: customerId).cachedBase64Data(for: UserRelationshipInformation.cachedKey)
        }
    }
    
    @MainActor
    func fetchUserRelationshipInformation(isCorporateEnabled: Bool = false) async throws {
        guard let customerId: String = altCustomerId else { return }
        var corporateRelationship: CorporateRelationshipInfo? = nil
        let userRelationship = try await uxlService.guestUserRelationshipInformation(customerId: customerId)
        if let userRelationship, !userRelationship.containsError {
            if isCorporateEnabled {
                corporateRelationship = try? await uxlService.guestCorporateRelationshipInformation(customerId: customerId)
            }
            
            let groupCodes = userRelationship.groupCodes(isCorporatePartner: corporateRelationship?.isCorpratePartner ?? false)
            let canAddFriendsAndFamily = userRelationship.canAddFriendsAndFamily ?? false
            let rates = userRelationship.eligibleRates(with: corporateRelationship?.corporateName, canAddFriendsAndFamily: canAddFriendsAndFamily)
            
            let qualifiedGroup = QualifiedGroupCode(
                code: userRelationship.qualifiedGroupCode,
                description: userRelationship.qualifiedGroupDescription
            )
            
            self.userRelationshipInfo = UserRelationshipInformation(
                customerId: customerId,
                groupCodes: groupCodes,
                qualifiedGroup: qualifiedGroup,
                rates: rates,
                canAddFriendsAndFamily: canAddFriendsAndFamily
            )
            if let userRelationshipInfo: UserRelationshipInformation {
                cachedUserRelationshipInformation = userRelationshipInfo
            }
        } else {
            self.userRelationshipInfo = cachedUserRelationshipInformation
        }
    }
    
    private func saveUserRelationshipInformation(_ model: UserRelationshipInformation) {
        guard let customerId: String else { return }
        UserDefaults.forUser(altCustomerId: customerId).saveBase64Data(obj: model, for: UserRelationshipInformation.cachedKey)
    }
}

extension LoyaltyEnvironment {
    func fetchRedeemedPoints() async throws -> [OutSignedPointsItem]? {
        try await contentService.fetchRedeemedPoints()
    }
    
    func fetchEarnedPoints() async throws -> [OutSignedPointsItem]? {
        try await contentService.fetchEarnedPoints()
    }
}

// Gift Cards
extension LoyaltyEnvironment {
    
    var hasRegisteredEmail: Bool {
        guestInformation?.contactInformation.primaryEmail?.address.nilIfBlank() != nil
    }

    func refreshGiftCardWallet() async {
        if let existingTask = giftCardWalletRefreshTask {
            await existingTask.value
            return
        }

        let task = Task {
            defer { giftCardWalletRefreshTask = nil }
            await performGiftCardWalletRefresh()
        }
        giftCardWalletRefreshTask = task
        await task.value
    }

    /// Marks all prefetched new promotional gift cards as seen, then returns the last card for nudge presentation.
    func prepareGiftCardNudgeOnWalletEntry() async -> GiftCard? {
        guard let altCustomerId = altCustomerId?.nilIfBlank() else { return nil }
        
        await performNewGiftCardsRefresh()
        let cards = giftCardWalletSummary.newCards
        guard !cards.isEmpty else { return nil }
        
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        try? await giftCardService.markGiftCardsAsSeen(altCustomerId: altCustomerId, cards: cards)

        await refreshGiftCardWallet()
        return eligiblePromotionalNewGiftCards(from: cards).last
    }

    private func eligiblePromotionalNewGiftCards(from cards: [GiftCard]) -> [GiftCard] {
        cards.filter { card in
            !card.isExpired
        }
    }

    private func performGiftCardWalletRefresh() async {
        guard let altCustomerId = altCustomerId?.nilIfBlank() else {
            giftCardWalletSummary = .empty
            return
        }

        let email = guestInformation?.contactInformation.primaryEmail?.address.nilIfBlank()
        let giftCardService = UXLGiftCardService(fetcher: fetcher)

        do {
            let allCards = try await giftCardService.fetchGiftCards(altCustomerId: altCustomerId, email: email)
            giftCardWalletSummary = GiftCardWalletSummary.totalCards(
                allCards: allCards.giftCards
            )
        
            // initialize the first gift cards total counts
            if previousGiftCardsCount == nil {
                markGiftCardsViewed()
            }
        } catch {
            giftCardWalletSummary = .empty
        }
    }
    
    private func performNewGiftCardsRefresh() async {
        guard let altCustomerId = altCustomerId?.nilIfBlank() else {
            giftCardWalletSummary.newCards = []
            return
        }
        
        let email = guestInformation?.contactInformation.primaryEmail?.address.nilIfBlank()
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        do {
            let newGiftCards = try await giftCardService.fetchNewGiftCards(altCustomerId: altCustomerId, email: email)
            giftCardWalletSummary.newCards = newGiftCards.giftCards
        } catch {
            return
        }
    }

    func fetchGiftCardFAQs() async throws -> [GiftCardFAQ] {
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        return try await giftCardService.fetchGiftCardFAQs()
    }

    func addGiftCard(cardNumber: String, securityCode: String) async throws -> GiftCard {
        guard let altCustomerId = altCustomerId?.nilIfBlank() else {
            throw UXLError.badServer(nil)
        }
        
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        let result = try await giftCardService.addGiftCard(
            altCustomerId: altCustomerId,
            cardNumber: cardNumber,
            securityCode: securityCode
        )
        await refreshGiftCardWallet()
        
        guard let addedCard = result.giftCards.last else {
            throw UXLError.badServer("No Data")
        }
        return addedCard
    }
    
    func redeemGiftCard(_ card: GiftCard) async throws -> GiftCardInfo? {
        guard let altCustomerId,
              let cardISO = card.cardISO,
              let cardSerialNumber = card.serialNumber,  !altCustomerId.isBlank() else { return nil }
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        let cardInfo: GiftCardInfo = try await giftCardService.giftCardInfo(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            securityCode: nil,
            serialNumber: cardSerialNumber)
        return cardInfo
    }

    func manageGiftCard(_ card: GiftCard, actionType: GiftCardActionType) async throws {
        guard let altCustomerId,
              let cardISO = card.cardISO,
              let serialNumber = card.serialNumber,
              !altCustomerId.isBlank() else {
            throw UXLError.badServer(nil)
        }
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        _ = try await giftCardService.manageGiftCard(
            altCustomerId: altCustomerId,
            actionType: actionType,
            cardISO: cardISO,
            securityCode: nil,
            serialNumber: serialNumber
        )
        await refreshGiftCardWallet()
    }

    func removeGiftCard(_ card: GiftCard) async throws {
        guard let altCustomerId,
              let cardISO = card.cardISO,
              let serialNumber = card.serialNumber,
              !altCustomerId.isBlank() else {
            throw UXLError.badServer(nil)
        }
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        _ = try await giftCardService.removeGiftCard(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            serialNumber: serialNumber
        )
        await refreshGiftCardWallet()
        markGiftCardsViewed()
    }

    func reportLostGiftCard(_ card: GiftCard) async throws {
        guard let altCustomerId,
              let cardISO = card.cardISO,
              let serialNumber = card.serialNumber,
              !altCustomerId.isBlank() else {
            throw UXLError.badServer(nil)
        }
        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        _ = try await giftCardService.reportLostGiftCard(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            serialNumber: serialNumber
        )
        await refreshGiftCardWallet()
    }

    func fetchGiftCardTransactionHistory(for giftCard: GiftCard, offset: Int? = nil) async throws -> GiftCardTransactionHistory {
        guard let altCustomerId = altCustomerId?.nilIfBlank(),
              let cardISO = giftCard.cardISO?.nilIfBlank(),
              let serialNumber = giftCard.serialNumber?.nilIfBlank() else {
            throw UXLError.badServer(nil)
        }

        let giftCardService = UXLGiftCardService(fetcher: fetcher)
        return try await giftCardService.fetchGiftCardTransactionHistory(
            altCustomerId: altCustomerId,
            cardISO: cardISO,
            endDate: nil,
            offset: offset,
            serialNumber: serialNumber,
            showCurrency: true,
            startDate: nil
        )
    }
}

extension LoyaltyUXLGraph.IOSChinaLookupRewardsLevelTypesQuery: BasicAuthOnlyOperation {}
//extension LoyaltyUXLGraph.IOSChinaMutateCustomerPasswordMutation: BasicAuthOnlyOperation {}
