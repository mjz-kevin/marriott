//
//  MyProfileScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/12/24.
//

import SwiftUI
import Common
import CommonUI
import UXL

private let defaultContentOffset: CGFloat = 235
private let profileTransitionDuration: TimeInterval = 0.35

enum ProfileNavigation: String, Hashable {
    case lifetimeStatus
}

extension ProfileNavigation: NavigationDestination {
    var view: some View {
        switch self {
        case .lifetimeStatus:
            LifetimeStatusScreen()
        }
    }
}

struct MyProfileScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.snackbar) var snackbar
    @Environment(\.featureFlags) var featureFlags

    var initialContentOffset: CGFloat = 0
    @State var contentOffset: CGFloat = 0
    @State var showICPInfo: Bool = false
    @State var showSignOutConfirmationAlert: Bool = false
    @State var profileUrl: URL? = nil
    @State var transactionId: String?
    
    var tier: LoyaltyTier { loyaltyEnvironment.currentTier ?? .member }
    var isLoyaltyQRVAvailable: Bool {
        featureFlags.mRTLoyaltyQualifiedRateValidation
    }
    var isLoyaltyCorporateQRVAvailable: Bool {
        featureFlags.mRTLoyaltyCorporateQualifiedRateValidation
    }
    var shouldShowVerifiedSpecialRate: Bool {
        !(loyaltyEnvironment.userRelationshipInfo?.rates.isEmpty ?? true) && isLoyaltyQRVAvailable
    }
   
    var contentBackground: Color { colorTheme.backgroundColor.contentBackground.colorValue }
    var memberSinceDate: Date { loyaltyEnvironment.guestInformation?.memberSince ?? Date() }
    var verifyPhoneMessage: String {
        "\(LocalizedStringResource.Settings.profileVerifyYourPhoneNumber.localizedString) \n" +
        LocalizedStringResource.Settings.profileVerifyMobilePhoneNumberMessageContent.localizedString
    }
    var registeredPhoneNumber: String? {
        loyaltyEnvironment.guestInformation?.contactInformation.mobilePhone?.number.formattedStringForCNPhone
    }
    var rewardNumber: String? {
        loyaltyEnvironment.customerId
    }
    
    var appVersionNumber: String {
        loyaltyEnvironment.delegate?.appVersion() ?? ""
    }
    
    func verificationView(from id: String) -> some View {
        VerificationScreen(type:
                .init(
                    registerPhoneInput: .init(phone: registeredPhoneNumber ?? "", rewardsNumber: rewardNumber ?? ""),
                    transactionId: id,
                    completion: { isAuthenticated, message in
                        if isAuthenticated {
                            showRegisterMobilePhoneSuccessMessage()
                        } else if let message: String {
                            showError(message)
                        }
                    })
        )
    }
    
    var body: some View {
        ZStack(alignment: .top) {
            ScrollView {
                VStack(space: .spaceSmall) {
                    VStack(space: .spaceSmall) {
                        HStack {
                            Spacer()
                            Button {
                                dismissProfile()
                            } label: {
                                Image(systemName: "xmark")
                                    .frame(alignment: .trailing)
                            }
                            .accessibilityIdentifier("dismissButton")
                            .buttonStyle(.navStyle)
                        }
                        .padding(.bottom)
                        tierBadge
                            .padding(.bottom, SpaceToken.spaceMedium.size)
                        
                        if let guestInformation = loyaltyEnvironment.guestInformation {
                            Text(guestInformation.fullName)
                                .textStyle(.titleSmall)
                                .accessibilityIdentifier("guestName")
                        }
                        Text(memberSinceDate(memberSinceDate))
                            .textStyle(.bodyExtraSmall)
                            .accessibilityIdentifier("memberSinceDate")
                        Button {
                            if let customerId = loyaltyEnvironment.customerId {
                                UIPasteboard.general.string = customerId
                                snackbar.show(message: LocalizedStringResource.Settings.profileHubCopySuccessfullyMessageText.toString(), duration: .automatic, actions: [.dismiss])
                            }
                        } label: {
                            HStack {
                                if let customerId = loyaltyEnvironment.customerId {
                                    Text(customerId)
                                    Image(systemName: "document.on.document")
                                } else {
                                    Text(LocalizedStringResource.Settings.settingsSectionIdLoading)
                                }
                            }
                            .textStyle(.bodyExtraSmall)
                        }
                        .padding(.bottom)
                        .accessibilityIdentifier("customerId")
                        
                        
                        ProfileAchievementsView(
                            tier: tier,
                            nights: loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.eliteLifetimeNights ?? 0,
                            programPartners:  loyaltyEnvironment.guestInformation?.loyaltyInformation.programPartners
                        )
                    }
                    .safeAreaPadding([.horizontal, .bottom], SpaceToken.spaceXLarge.size)
                    .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
                }
                .modifier(OffsetAnimation(offset: -contentOffset))
                
                VStack(spacing: SpaceToken.spaceXLarge.size) {
                    myProfileSection
                    settingsSection
                    versionSection
                }
                .padding(with: .spaceXLarge)
                .mainContentBackground()
                .offset(y: -10)
                .modifier(OffsetAnimation(offset: contentOffset))
                .ignoresSafeArea(edges: .bottom)
            }
            .sheet(isPresented: $showICPInfo) {
                BonvoyNavigationStack {
                    ICPInfo()
                }
            }
        }
        .onAppear {
            contentOffset = initialContentOffset - defaultContentOffset
            withAnimation(.easeInOut(duration: profileTransitionDuration)) {
                contentOffset = 0
            }
        }
        .onDisappear {
            snackbar.dismissAll()
        }
        .task {
            try? await loyaltyEnvironment.refreshPaymentMethods()
        }
        .oneTimeTask {
            if isLoyaltyQRVAvailable && loyaltyEnvironment.userRelationshipInfo == nil {
                try? await loyaltyEnvironment.fetchUserRelationshipInformation(isCorporateEnabled: isLoyaltyCorporateQRVAvailable)
            }
        }
        .oneTimeTask {
            let isMobileAuthEnabled = await loyaltyEnvironment.checkMobileAuthEnabled()
            if !isMobileAuthEnabled {
                snackbar.show(message: verifyPhoneMessage, duration: .interactive, actions: [
                    .dismiss,
                    .button(title: LocalizedStringResource.Settings.profileVerifyYourPhoneNumber.localizedString, action: {
                        Task {
                            if let transactionId: String = await requestOTP() {
                                self.transactionId = transactionId
                            }
                        }
                    })
                ])
            }
        }
        .background {
            tier.loyaltyGradientHeaderView(ratio: .oneToTwoPointFive)
        }
        .alert(LocalizedStringResource.Settings.settingsLogOutConfirmationDialogTitle, isPresented: $showSignOutConfirmationAlert) {
            Button(LocalizedStringResource.Settings.settingsLogOutConfirmationDialogCancel, role: .cancel) {}
            Button(LocalizedStringResource.Settings.settingsLogOutConfirmationDialogConfirm) {
                showSignOutConfirmationAlert = false
                loyaltyEnvironment.guestSignOut()
                Task {
                    try? await authEnvironment.signOut()
                }
            }
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .navigationDestination(item: $profileUrl) { item in
            WrappedWebView(url: item)
        }
        .sheet(item: $transactionId) { id in
            verificationView(from: id)
        }
        .navigationDestination(for: MyProfileNavigation.self) { $0.view }
        .navigationDestination(for: Settings.self) { $0.view }
        .navigationDestination(for: ProfileNavigation.self) { $0.view }
        .navigationDestination(for: PrivacyAccountManagementRoutes.self) { $0.view }
        .navigationBarBackButtonHidden(true)
    }
    
    var myProfileSection: some View {
        VStack(alignment: .leading) {
            sectionHeader(title: LocalizedStringResource.Settings.settingsSectionMyProfile)
                .accessibilityIdentifier("myProfileSectionHeader")
            ForEach(MyProfileNavigation.allCases, id: \.self) { navItem in
                myProfileNavigationItem(with: navItem)
                
                if shouldShowVerifiedSpecialRate {
                    if navItem != .verifiedSpecialRate {
                        Divider()
                    }
                } else if .preferences != navItem && .verifiedSpecialRate != navItem {
                    Divider()
                }
            }
        }
        .buttonStyle(.plain)
    }
    
    var settingsSection: some View {
        VStack(alignment: .leading) {
            sectionHeader(title: LocalizedStringResource.Settings.settingsSectionSettings)
                .padding(.top, with: .spaceLarge)
                .accessibilityIdentifier("settingsSectionHeader")
            ForEach(Settings.profileScreenMenuOptions, id: \.self) { navItem in
                if navItem == .signOut {
                    Button {
                        showSignOutConfirmationAlert = true
                    } label: {
                        HStack {
                            Text(navItem.labelText)
                                .accessibilityIdentifier("settingsLabel")
                            Spacer()
                            Image(icon: .system(type: .arrow_right))
                        }
                        .padding(.vertical, with: .spaceMedium)
                        .contentShape(Rectangle())
                    }
                    .textStyle(.subtitleLarge)
                    .listRowBackground(contentBackground)
                    .accessibilityIdentifier("\(navItem)")
                } else if navItem == .collectedPersonalInfo || navItem == .thirdPartyData {
                    if let item: AppLinkName = navItem.urlItem,
                       let link: String = appConfig.link(for: item, locale: "zh") {
                        Button {
                            profileUrl = URL(string: link)
                        } label: {
                            HStack {
                                Text(navItem.labelText)
                                    .accessibilityIdentifier("settingsLabel")
                                Spacer()
                                Image(icon: .system(type: .arrow_right))
                            }
                            .padding(.vertical, with: .spaceMedium)
                            .contentShape(Rectangle())
                        }
                        .textStyle(.subtitleLarge)
                        .listRowBackground(contentBackground)
                        .accessibilityIdentifier("\(navItem)")
                    } else {
                        EmptyView()
                    }
                } else {
                    NavigationLink(value: navItem) {
                        HStack {
                            Text(navItem.labelText)
                                .accessibilityIdentifier("settingsLabel")
                            Spacer()
                            Image(icon: .system(type: .arrow_right))
                        }
                        .padding(.vertical, with: .spaceMedium)
                        .contentShape(Rectangle())
                    }
                    .textStyle(.subtitleLarge)
                    .listRowBackground(contentBackground)
                    .accessibilityIdentifier("\(navItem)")
                }
                
                
                if .signOut != navItem {
                    Divider()
                }
            }
        }
        .buttonStyle(.plain)
    }
    
    var versionSection: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(.Settings.appVersionLabel(appVersionNumber))
                .accessibilityIdentifier("appVersionLabel")
            Button {
                withAnimation {
                    showICPInfo.toggle()
                }
            } label: {
                Text(.Settings.appIcpText)
                    .textStyle(.bodySmall)
                    .padding(.vertical, SpaceToken.spaceMedium.size)
                    .accessibilityIdentifier("licenseLabel")
            }
            
            Text(.Settings.appProfileBottomMessage)
                .accessibilityIdentifier("affiliateText")

        }
        .textStyle(.bodyExtraSmall)
        .foregroundStyle(colorTheme.textColor.alternateTextInverse.colorValue)
        .padding(0)
    }
    
    var tierBadge: some View {
        ZStack {
            Image("Star", bundle: .module)
                .resizable()
                .frame(width: 44, height: 44)
                .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
                .accessibilityIdentifier("tierBadge")
                .overlay {
                    Image(icon: .loyalty(type: .elite_status))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(tier.bannerGradient())
                        .accessibilityIdentifier("tierStatusIcon")
                }
        }
    }
    
    func myProfileItem(with navItem: MyProfileNavigation) -> some View {
        NavigationLink(value: navItem) {
            HStack {
                navItem.label
                Spacer()
                Image(icon: .system(type: .arrow_right))
            }
            .padding(.vertical, with: .spaceMedium)
            .contentShape(Rectangle())
            .accessibilityElement(children: .contain)
        }
        .textStyle(.subtitleLarge)
        .listRowBackground(contentBackground)
        .accessibilityIdentifier("\(navItem)")
    }

    @ViewBuilder
    private func myProfileRowTracked(
        _ navItem: MyProfileNavigation,
        tap: LoyaltyAnalytics.AccountProfile
    ) -> some View {
        myProfileItem(with: navItem)
            .trackInteractionAnalytics(for: .onTap, { tap })
    }
    
    @ViewBuilder
    func myProfileNavigationItem(with navItem: MyProfileNavigation) -> some View {
        switch navItem {
        case .personalInformation:
            myProfileRowTracked(navItem, tap: .personInfoCTA)
        case .preferences:
            myProfileRowTracked(navItem, tap: .preferenceCTA)
        case .wallet:
            myProfileRowTracked(navItem, tap: .walletCTA)
        case .verifiedSpecialRate:
            if shouldShowVerifiedSpecialRate {
                myProfileItem(with: navItem)
            }
        }
    }
    
    @ViewBuilder
    func sectionHeader(title: LocalizedStringResource) -> some View {
        Text(title)
            .textStyle(.overline)
            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
    }
    
    func requestOTP() async -> String? {
        guard let registeredPhoneNumber: String else { return nil }
        var result: String?
        await handleError {
            result = try await authEnvironment.requestOTPforPhoneNumber(
                phoneNumber: registeredPhoneNumber,
                emailAddress: "",
                checkAccountAssociation: true
            )
        }
        return result
    }
    
    @MainActor
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXL.UXLError.httpStatus(let code, let message) {
            if (code == "phone.duplicate.marriott.account.already.exists") {
                showError(LocalizedStringResource.Settings.enrollmentJoinApiErrorDuplicatePhone.localizedString)
            } else if (code == "email.phone.duplicate.marriott.account.already.exists") {
                showError(LocalizedStringResource.Settings.enrollmentJoinApiErrorDuplicatePhoneAndEmailAddress.localizedString)
            } else if (code == "consumers.apicommon.rsa.401") {
                showError(LocalizedStringResource.Settings.otpRsa401ErrorMessage.localizedString)
            } else {
                showError(message)
            }
        } catch UXL.UXLError.badServer(let message) {
            showError(message)
        } catch {
            showError(nil)
        }
    }
    
    func showError(_ message: String?) {
        snackbar.show(message: message ?? LocalizedStringResource.Settings.enrollmentJoinApiError.localizedString,
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    func showRegisterMobilePhoneSuccessMessage() {
        snackbar.show(message: LocalizedStringResource.Settings.editPersonalInformationProfile.localizedString,
                      actions: [.dismiss])
    }
    
    func memberSinceDate(_ date: Date) -> LocalizedStringResource {
        LocalizedStringResource.Loyalty.loyaltyMemberSinceDate(
            DateFormatter.stringFromLocalizedTemplate(date: date, format: .custom("yyyyMM"))
        )
    }

    private func dismissProfile() {
        withAnimation(.easeInOut(duration: profileTransitionDuration)) {
            contentOffset = initialContentOffset - defaultContentOffset
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + profileTransitionDuration) {
            var transaction = Transaction(animation: .easeInOut(duration: profileTransitionDuration))
            transaction.disablesAnimations = true
            withTransaction(transaction) {
                loyaltyEnvironment.navigationControl.pop()
            }
        }
    }
}

extension Settings: NavigationDestination {
    var view: some View {
        switch self {
        case .security:
            SecurityScreen()
        case .changePassword:
            ChangePasswordScreen()
        case .signOut:
            GuestSignOutScreen()
        case .memberSupport:
            MemberSupportScreen()
        case .privacy:
            PrivacyAccountManagementScreen()
        @unknown default:
            Text(rawValue)
        }
    }
}

struct GuestSignOutScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    var body: some View {
        ProgressView()
            .task { self.loyaltyEnvironment.guestSignOut() }
    }
}

private struct OffsetAnimation: AnimatableModifier {
    var offset: CGFloat

    nonisolated var animatableData: CGFloat {
        get { offset }
        set { offset = newValue }
    }

    func body(content: Content) -> some View {
        content
            .offset(x: 0, y: offset)
    }
}

#Preview(traits: .loyalty, .chinese) {
    NavigationStack {
        MyProfileScreen()
    }
}

