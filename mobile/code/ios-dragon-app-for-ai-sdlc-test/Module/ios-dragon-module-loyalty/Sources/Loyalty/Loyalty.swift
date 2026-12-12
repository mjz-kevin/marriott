// The Swift Programming Language
// https://docs.swift.org/swift-book

import SwiftUI
import UXL
import Combine
import Common
import CommonUI
import CommonData

// After the move of LoyaltyTier Objects to Common
typealias LoyaltyTier = Common.LoyaltyTier
typealias LoyaltyTierLevelType = Common.LoyaltyTierLevelType

public struct LoyaltyModuleConfiguration {
    var fetcher: FetcherAsync
    var authEnvironment: AuthEnvironment
    var credentialManager: CredentialManagerActor
    let propertyStore: PropertyStore
    public weak var delegate: LoyaltyModuleDelegate?
    
    public init(
        fetcher: FetcherAsync,
        authEnvironment: AuthEnvironment,
        credentialManager: CredentialManagerActor,
        propertyStore: PropertyStore,
        delegate: LoyaltyModuleDelegate? = nil
    ) {
        self.fetcher = fetcher
        self.authEnvironment = authEnvironment
        self.credentialManager = credentialManager
        self.propertyStore = propertyStore
        self.delegate = delegate
    }
}

public enum LoyaltyNavigationDestination {
    case benefits
    case personalInfo
    case promotionsAndOffers
}


@MainActor
public class LoyaltyModule {
    let configuration: LoyaltyModuleConfiguration
    let environment: LoyaltyEnvironment
    public let wishlistEnvironment: WishlistEnvironment
    let authEnvironment: AuthEnvironment
    
    let presentationHandler = LoyaltyModule.PresentationHandler()
    
    var cancellables = Set<AnyCancellable>()
    
    public var points: Int {
        return environment.guestInformation?.loyaltyInformation.rewards.currentPointsBalance ?? 0
    }
    
    public var freeNightAwards: Int {
        environment.guestInformation?.loyaltyInformation.awards.filter { $0.type == .freeNightAward}.count ?? 0
    }
    
    public var nightsThisYear: Int {
        environment.guestInformation?.loyaltyInformation.rewardsSummary.first?.totalNights ?? 0
    }
    
    /// Delegate to receive loyalty module events (stored from configuration)
    private weak var delegate: LoyaltyModuleDelegate?
    
    public init(configuration: LoyaltyModuleConfiguration) {
        self.configuration = configuration
        self.delegate = configuration.delegate
        
        // Initialize environments with fetcher and credential manager
        authEnvironment = configuration.authEnvironment
        environment = LoyaltyEnvironment(fetcher: configuration.fetcher, credentialManager: configuration.credentialManager, propertyStore: configuration.propertyStore)
        environment.delegate = configuration.delegate
        wishlistEnvironment = WishlistEnvironment(fetcher: configuration.fetcher, propertyStore: configuration.propertyStore)
        DeeplinkManager.shared.register(self)
        
        
        // Set up callbacks to notify delegate
        environment.onGuestInfoUpdate = { [weak self] (guestInfo, errorMessage) in
            Task { @MainActor [weak self] in
                guard let self = self, let delegate = self.delegate else { return }
                if let guestInfo: GuestInformation {
                    let sharedInfo = self.createSharedLoyaltyInfo(from: guestInfo)
                    delegate.loyaltyModuleDidUpdateGuestInfo(sharedInfo)
                    await authEnvironment.onUserInformation(received: true, message: nil)
                } else {
                    await authEnvironment.onUserInformation(received: false, message: errorMessage)
                }
            }
        }
        
        environment.onSignOut = { [weak self] in
            Task { @MainActor [weak self] in
                self?.delegate?.loyaltyModuleDidSignOut()
            }
        }
        
        // Auto-register with AuthEnvironment (following Trips pattern)
        Task {
            await configuration.authEnvironment.register(module: environment)
        }
        
        Task {
            await configuration.authEnvironment.register(module: wishlistEnvironment)
        }
    }
    
    public func currentGuestFeatures() -> [GuestProfile.Feature]? {
        environment.guestInformation?.guestProfile.features
    }
    
    public func loadPaymentMethods(_ forceLoad: Bool = false) -> AsyncThrowingStream<[PaymentMethodInfo], any Error> {
        return AsyncThrowingStream { continuation in
            if environment.customerId == nil {
                continuation.finish()
                return
            }
            
            let oldPaymentMethods = environment.paymentMethods?.compactMap {
                $0.toPaymentMethodInfo()
            } ?? []
            if !oldPaymentMethods.isEmpty && !forceLoad {
                continuation.yield(oldPaymentMethods)
                continuation.finish()
            } else {
                
                Task {
                    do {
                        for try await newPaymentMethods in environment.retrievePaymentMethods() {
                            continuation.yield(newPaymentMethods.compactMap {
                                $0.toPaymentMethodInfo()
                            })
                        }
                        continuation.finish()
                    } catch {
                        print("Error loading payment methods: \(error)")
                        continuation.finish(throwing: error)
                    }
                }
            }
        }
    }
    
    public func loadCreditCardTypes() throws -> any AsyncSequence<[PickerData], any Error> {
        try environment.loadCreditCardTypes()
    }
    
    public func loadCreditCardPurposes() throws -> any AsyncSequence<[PickerData], any Error> {
        try environment.loadCreditCardPurposes()
    }
    
    /// returns the id for the newly created payment method
    public func addPaymentMethod(for input: PaymentMethodInput) async throws -> String {
        try await environment.addPaymentMethod(for: input)
    }
    
    /// returns the id for the newly created payment method
    public func editPaymentMethod(for paymentMethodId: String, with input: PaymentMethodInput) async throws {
        try await environment.editPaymentMethod(for: paymentMethodId, with: input)
    }
    
    public func delete(paymentMethodId: String) async throws {
        try await environment.delete(paymentMethodId: paymentMethodId)
    }
    
    public func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws {
        try await environment.guestUpdateCoreConsentsAgreement(agreed, country: country)
    }
    
    @MainActor
    public func sharedFreeNightAwardsView() -> some View {
        let awards = environment.guestInformation?.loyaltyInformation.awards.filter { $0.type == .freeNightAward } ?? []
        return FreeNightAwardsView(awardItems: awards)
    }
    
    @MainActor
    public func refreshLoyaltyProfile() async throws {
        guard let altCustomerId = environment.altCustomerId else { return }
        try await environment.refreshProfile(altCustomerId: altCustomerId, service: environment.uxlService)
    }
    
    @MainActor
    public func applyPreliminaryPushOptIn(updateTransactional: Bool, marketingOptIn: Bool) async throws {
        guard let guest = environment.guestInformation else { throw SecurityError.notLoggedIn }
        await PushNotificationService.shared.requestNotificationAuthorization()
        let transactionalOn = updateTransactional ? true : guest.isTransacationalPushOn
        try await environment.guestUpdateSubscriptions(transactionalOn, isMarketingOn: marketingOptIn)
        try await refreshLoyaltyProfile()
    }

    @MainActor
    public func sharedFreeNightAwardsView<Award: GuestAwardProtocol>(awards: [Award]) -> some View {
        FreeNightAwardsView(awardItems: awards)
    }
    
    @MainActor
    public func sharedDidiSeamlessView(for url: URL) -> some View {
        DidiSeamlessWebView(destinationURL: url)
            .environment(environment)
            .environment(authEnvironment)
    }

    internal func createSharedLoyaltyInfo(from guestInfo: GuestInformation) -> SharedLoyaltyInfo {
        let rewards = guestInfo.loyaltyInformation.rewards
        let profile = guestInfo.guestProfile
        let freeNightAwards = guestInfo.loyaltyInformation.awards.filter { $0.type == .freeNightAward }
        let certificates: String? = freeNightAwards.compactMap { $0.certificateNumber }.joined(separator: ",")
        // Calculate nights to next tier based on current tier
        let nightsToNextTier: Int? = {
            if rewards.eliteNightsToAchieve > 0 {
                return rewards.eliteNightsToAchieve
            }
            return nil
        }()
        
        let currentYearNights: Int? = guestInfo.loyaltyInformation.rewardsSummary.first?.totalNights ?? 0
        
        let rewardsDetails = guestInfo.loyaltyInformation.rewards
        let currentLevel = guestInfo.loyaltyTier
        let isLifeTime = guestInfo.loyaltyInformation.rewards.loyaltyTierLevelType.isLifetime
        let revenueToRenewCurrentLevel = max(currentLevel.requiredRevenue ?? 0 - rewardsDetails.totalRevenue, 0)
        let renewed = isLifeTime || (rewardsDetails.eliteNightsToRenewCurrent <= 0 && revenueToRenewCurrentLevel <= 0)
        let notAchievedNextLevel = rewardsDetails.nextLevelTypeDescription?.isEmpty == false && (rewardsDetails.eliteNightsToAchieve > 0 || revenueToRenewCurrentLevel > 0)
        let hasRenewed = notAchievedNextLevel && renewed
        let address = guestInfo.contactInformation.addresses.first { $0.primary } ?? guestInfo.contactInformation.addresses.first
        
        let countOfPhones = guestInfo.contactInformation.phones.count
        let altCustomerId = guestInfo.altCustomerId
        
        return SharedLoyaltyInfo(
            altCustomerId: altCustomerId,
            memberNumber: rewards.number,
            currentPointsBalance: rewards.currentPointsBalance,
            freeNightAwardsCount: guestInfo.loyaltyInformation.awards.count(where: { $0.type == .freeNightAward }),
            nightlyUpgradeAwardsCount: guestInfo.loyaltyInformation.awards.count(where: { $0.type == .nightlyUpgrade }),
            nightlyUpgradeAwardDetails: guestInfo.loyaltyInformation.awards
                .filter { $0.type == .nightlyUpgrade }
                .map { NightlyUpgradeAwardDetail(count: $0.count, expirationDate: $0.expires) },
            certificates: certificates,
            tierLevel: rewards.loyaltyTier,
            tierLevelType: rewards.loyaltyTierLevelType,
            rewardsLevel: rewards.rewardsLevel,
            activeBenefitCount: rewards.loyaltyTier.activeBenefitCount,
            nightsToNextTier: nightsToNextTier,
            currentYearNights: currentYearNights,
            lifetimeNights: rewards.eliteLifetimeNights,
            givenName: profile.givenName,
            surname: profile.surname,
            localGivenName: profile.localGivenName,
            localSurname: profile.localSurname,
            contactInfo: profile.contactInformation?.toSharedContactInfo(),
            languageCode: profile.languageCode,
            birthday: profile.birthday,
            hasRenewed: hasRenewed,
            enrollmentDate: guestInfo.loyaltyInformation.rewards.enrollmentDate,
            promoCodeWithStatus: guestInfo.guestProfile.promotions
                .filter { $0.isRegistered }
                .map { "\($0.id)-\($0.status?.code ?? "")" }
                .joined(separator: ";"),
            memberCountry: address?.countryName,
            memberState: address?.stateProvince,
            isTransacationalPushOn: guestInfo.isTransacationalPushOn,
            countOfPhones: countOfPhones
        )
    }
    
    public func navigateTo(_ destination: LoyaltyNavigationDestination) {
        Task { @MainActor in
            switch (destination) {
                
            case .benefits:
                await environment.launchProgramBenefits()
            case .personalInfo:
                await environment.navigateToEditProfileScreen()
            case .promotionsAndOffers:
                await environment.navigateToPromotionOfferScreen()
            }
        }
    }
}

public extension LoyaltyTierLevelType {
    var localizedLifetimeName: LocalizedStringResource? {
        switch self {
        case .SILVER_LIFETIME_MEMBER:
            return .Loyalty.lifetimeSilverEliteTitle
        case .GOLD_LIFETIME_MEMBER:
            return .Loyalty.lifetimeGoldEliteTitle
        case .PLATINUM_LIFETIME_MEMBER, .TITANIUM_LIFETIME_ELITE_MEMBER:
            return .Loyalty.lifetimePlatinumEliteTitle
        default: return nil
        }
    }
}

// MARK: - Views
public extension LoyaltyModule {
    @MainActor @ViewBuilder
    func mainView() -> some View {
        ContentView()
            .environment(environment)
            .environment(wishlistEnvironment)
    }

    @MainActor
    @ViewBuilder
    func benefitsView(tier: Common.LoyaltyTier? = nil) -> some View {
        BenefitsScreen(activeTier: tier ?? environment.currentTier)
            .environment(environment)
    }
    
    @MainActor
    @ViewBuilder
    func newPromotionsView(
        onPromotionSelected: @escaping (_ promotionId: String, _ shouldAutoRegister: Bool) -> Void
    ) -> some View {
        if environment.promotionsModel?.newPromotions.isEmpty ?? false {
            EmptyView()
        } else {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.PersonalInfo.promotionsActivity)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                NewPromotionsListView(shouldShowOverLay:  false, onPromotionSelected: onPromotionSelected)
                    .padding(.top, -.space.xLarge)
            }
            .environment(environment)
            .padding(.top, .space.xLarge)
        }
    }

    @MainActor
    @ViewBuilder
    func promotionDetailView(promotionId: String, shouldAutoRegister: Bool) -> some View {
        PromotionDetailScreen(promotionId: promotionId, shouldAutoRegister: shouldAutoRegister)
            .environment(environment)
    }
}

/// Can be used for testing
extension LoyaltyModule {
    @MainActor @ViewBuilder
    func testView<Content: View>(@ViewBuilder content: @escaping (LoyaltyEnvironment) -> Content) -> some View {
        content(environment)
            .environment(environment)        
    }
}

struct WithEnvironment<Content: View>: View {
    @Environment(LoyaltyEnvironment.self) var environment
    let content: (LoyaltyEnvironment) -> Content
    
    init(@ViewBuilder content: @escaping (LoyaltyEnvironment) -> Content) {
        self.content = content
    }
    
    var body: some View {
        content(environment)
    }
}

extension View {
    public func loyaltyEnvironment(_ module: LoyaltyModule) -> some View {
        modifier(PresentationModifier(presentationHandler: module.presentationHandler))
            .modifier(DidiSeamlessAuthModifier())
            .environment(module.environment)
    }
}

struct PresentationModifier: ViewModifier {
    @State var presentationHandler: LoyaltyModule.PresentationHandler
    
    init(presentationHandler: LoyaltyModule.PresentationHandler) {
        self.presentationHandler = presentationHandler
    }
    
    func body(content: Content) -> some View {
        content
            .sheet(item: $presentationHandler.presentation) { item in
                switch item {
                case .didi(let url):
                    BonvoyNavigationStack {
                        DidiSeamlessWebView(destinationURL: url)
                    }
                }
            }
    }
}

extension LoyaltyModule {
    enum PresentationDestination: Identifiable, Hashable {
        var id: Int { self.hashValue }
        
        case didi(URL)
    }
    
    @MainActor
    @Observable
    class PresentationHandler {
        var presentation: PresentationDestination? = nil
    }
}

extension LoyaltyModule: DeeplinkModule {
    
    public func handleDeeplink(url: URL) -> Bool {
        switch url.fidName?.lowercased() {
        case "pr":
            if case .loggedOut = environment.loginState {
                authEnvironment.launchSignIn()
            }
            environment.navigationControl.push(AccountRootNavigation.promotionsAndOffers)
        case "prdt":
            if case .loggedOut = environment.loginState {
                authEnvironment.launchSignIn()
            }
            if let prid = url.lowercasedQueryParameters["prid"] {
                environment.navigationControl
                    .push(AccountRootNavigation.promotionLoader(prid))
            }
        case "prrg":
            if case .loggedOut = environment.loginState {
                authEnvironment.launchSignIn()
            }
            if let prid = url.lowercasedQueryParameters["prid"] {
                environment.navigationControl
                    .push(AccountRootNavigation.promotionLoader(prid))
            }
        case "jmr":
            if case .loggedOut = environment.loginState {
                authEnvironment.launchEnrollment()
            }
        case "aa":
            if case .loggedOut = environment.loginState {
                authEnvironment.launchSignIn()
            } else {
                environment.switchToAccountActivity()
            }
            return true
        default:
            return false
        }
        return true
    }
}
