//
//  GiftCardDetailScreen.swift
//  Loyalty
//
//  Created by mhou516 on 2026/6/10.
//

import SwiftUI
import Common
import CommonUI
import UXL

struct GiftCardDetailScreen: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.analytics) private var analytics
    @Environment(\.colorTheme) var colorTheme

    @State private var toastErrorMessage: String?
    @State private var currentTask: Task<Void, Never>?
    @State private var showUseRedeemGiftCardNudge = false
    @State private(set) var cardInfo: GiftCardInfo?
    @State private var isRedeeming = false
    
    @State private var isLocked: Bool
    @State private var isUpdatingLock = false
    @State private var showLockConfirmation = false
    @State private var skipLockConfirmation = false
    @State private var showReportLostConfirmation = false
    @State private var showRemoveConfirmation = false
    
    @State private var isRemoving = false
    @State private var isReportingLost = false
    @State private var didPresentUseFlowOnAppear = false

    let giftCard: GiftCard
    var previewTransactionHistoryLoadState: GiftCardTransactionHistoryLoadState? = nil
    var presentUseFlowOnAppear = false
    var currentGiftCard: GiftCard? {
        loyaltyEnvironment.giftCardWalletSummary.cards.first { giftCard in
            giftCard.id == self.giftCard.id
        }
    }

    init(
        giftCard: GiftCard,
        previewTransactionHistoryLoadState: GiftCardTransactionHistoryLoadState? = nil,
        presentUseFlowOnAppear: Bool = false
    ) {
        self.giftCard = giftCard
        self.previewTransactionHistoryLoadState = previewTransactionHistoryLoadState
        self.presentUseFlowOnAppear = presentUseFlowOnAppear
        _isLocked = State(initialValue: giftCard.displayStatus == .locked)
    }

    var body: some View {
        ScrollView {
            VStack(spacing: .space.demiLarge) {
                cardSection
                if showRedeemCardButton {
                    useGiftCardButton
                }
                if isRedeeming {
                    paymentDetailsLoadingSkeleton
                } else {
                    paymentDetailsView
                }
                actionsSection
            }
            .padding(.horizontal, .space.xLarge)
            .padding(.top, .space.large)
            .background(.theme.background.content)
            
            if currentGiftCard?.displayStatus != .lost {
                GiftCardTransactionHistorySection(
                    giftCard: giftCard,
                    previewLoadState: previewTransactionHistoryLoadState
                )
                .appMargin()
                .background(.theme.background.base)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(.theme.background.base)
        .navigationBarBackButtonHidden(true)
        .toolbarBackground(.theme.background.content, for: .navigationBar)
        .toolbarBackground(.visible, for: .navigationBar)
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .arrow_back))
                }
                .foregroundStyle(.theme.text.default)
                .buttonStyle(.plain)
                .accessibilityIdentifier("giftCardDetailBackButton")
            }
        }
        .showToast($toastErrorMessage)
        .sheetAdaptable(isPresented: $showUseRedeemGiftCardNudge) {
            RedeemGiftCardNudgeView { _ in
                showUseRedeemGiftCardNudge = false
                redeemGiftCard()
            }
        }
        .trackViewAnalytics(for: .onAppear) {
            LoyaltyAnalytics.GiftCards.homeScreenViewed
        }
        .onDisappear(perform: {
            currentTask?.cancel()
        })
        .onAppear {
            presentUseFlowIfNeeded()
            loyaltyEnvironment.markGiftCardsViewed()
        }
        .alert(
            .GiftCards.giftCardsDetailLockDialogTitle,
            isPresented: $showLockConfirmation
        ) {
            Button(role: .cancel) {
                showLockConfirmation = false
                isLocked = false
            } label: {
                Text(.GiftCards.giftCardsDetailLockDialogCancel)
            }
            Button(role: .destructive) {
                showLockConfirmation = false
                skipLockConfirmation = true
                isLocked = true
                updateLockState(isLocked: true)
            } label: {
                Text(.GiftCards.giftCardsDetailLockDialogConfirm)
            }
        } message: {
            Text(.GiftCards.giftCardsDetailLockDialogMessage)
        }
        .alert(
            .GiftCards.giftCardsDetailReportLostDialogTitle,
            isPresented: $showReportLostConfirmation
        ) {
            Button(role: .cancel) {
                showReportLostConfirmation = false
            } label: {
                Text(.GiftCards.giftCardsDetailReportLostDialogCancel)
            }
            Button(role: .destructive) {
                showReportLostConfirmation = false
                reportLostGiftCard()
            } label: {
                Text(.GiftCards.giftCardsDetailReportLostDialogConfirm)
            }
        } message: {
            Text(.GiftCards.giftCardsDetailReportLostDialogMessage)
        }
        .alert(
            .GiftCards.giftCardsDetailRemoveDialogTitle,
            isPresented: $showRemoveConfirmation
        ) {
            Button(role: .cancel) {
                showRemoveConfirmation = false
            } label: {
                Text(.GiftCards.giftCardsDetailRemoveDialogCancel)
            }
            Button(role: .destructive) {
                showRemoveConfirmation = false
                removeGiftCard()
            } label: {
                Text(.GiftCards.giftCardsDetailRemoveDialogConfirm)
            }
        } message: {
            Text(.GiftCards.giftCardsDetailRemoveDialogMessage)
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .hideBonvoyTabBar()
        .accessibilityIdentifier("giftCardDetailScreen")
    }
    
    @ViewBuilder
    private var paymentDetailsView: some View {
        if paymentDetailSection.count > 0 {
            ForEach(paymentDetailSection) { section in
                switch section {
                case .numberAndPin(let number, let pin):
                    VStack(alignment: .leading, spacing: .space.large) {
                        cardInfoSection(number: number, pin: pin)
                    }
                    .padding(.space.large)
                    .background(.theme.background.base)
                    .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("giftCardDetailInfoSection")
                case .expirationDate(let date, let isExpired):
                    VStack(alignment: .leading, spacing: .space.large) {
                        expirationView(for: date, isExpired: isExpired)
                    }
                    .padding(.space.large)
                    .background(.theme.background.base)
                    .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("giftCardDetailInfoSection")
                case .statusInstructions(let type):
                    statusMessageBanner(for: type)
                        .padding(.zero)
                        .accessibilityIdentifier("giftCardDetailInfoSection")
                }
            }
        }
    }
    
    private func expirationView(for date: String, isExpired: Bool = true) -> some View {
        GiftCardDetailInfoRow(label: .GiftCards.giftCardsDetailCardExpired,
                              value: date,
                              isError: isExpired,
                              accessibilityIdentifierPrefix: "giftCardDetailCardExpired")
    }
    
    private var showRedeemCardButton: Bool {
        currentGiftCard?.apiDisplayStatus == .active && cardInfo == nil && !isRedeeming
    }

    private var useGiftCardButton: some View {
        PrimaryButton(
            .GiftCards.giftCardsDetailUseButton,
            type: .large,
            isLoading: isRedeeming
        ) {
            redeemGiftCardNudge()
        }
        .disabled(isRemoving || isReportingLost || isUpdatingLock || isRedeeming || cardInfo != nil)
        .accessibilityIdentifier("giftCardDetailUseButton")
    }
    
    private func redeemGiftCardNudge() {
        analytics.track(event: LoyaltyAnalytics.GiftCards.useCardCTA)
        if !loyaltyEnvironment.redeemNudgeNotShow {
            showUseRedeemGiftCardNudge.toggle()
            toastErrorMessage = nil
        } else {
            redeemGiftCard()
        }
    }

    private func presentUseFlowIfNeeded() {
        guard presentUseFlowOnAppear, !didPresentUseFlowOnAppear, showRedeemCardButton else { return }
        didPresentUseFlowOnAppear = true
        redeemGiftCardNudge()
    }
    
    @ViewBuilder
    private func cardInfoSection(number: String, pin: String) -> some View {
        GiftCardDetailInfoRow(
            label: .GiftCards.giftCardsCardNumberLabel,
            value: number,
            accessibilityIdentifierPrefix: "giftCardDetailCardNumber"
        )

        GiftCardDetailInfoRow(
            label: .GiftCards.giftCardsPinLabel,
            value: pin,
            accessibilityIdentifierPrefix: "giftCardDetailPin"
        )
        
        readyMessageBanner
    }

    @ViewBuilder
    private func statusMessageBanner(for type: Self.PaymentDetailsSection.StatusInstructionType) -> some View {
        switch type {
        case .lostOrStolenWarning:
            MessageInline(message: LocalizedStringResource.GiftCards.giftCardsDetailStolenLostMessage.toString())
                .environment(\.messageInlineStyle, .attention)
        case .cardLocked:
            MessageInline(message: LocalizedStringResource.GiftCards.giftCardsDetailLockedMessage.toString())
                .environment(\.messageInlineStyle, .attention)
        }
    }
    
    private var readyMessageBanner: some View {
        HStack(alignment: .top, spacing: .space.large) {
            Image(icon: .system(type: .check))
                .resizable()
                .scaledToFit()
                .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                .foregroundStyle(.theme.text.success)
                .accessibilityIdentifier("giftCardDetailReadyIcon")

            Text(.GiftCards.giftCardsDetailReadyMessage)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .fixedSize(horizontal: false, vertical: true)
                .accessibilityIdentifier("giftCardDetailReadyMessage")
        }
        .padding(.space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.content)
        .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
        .accessibilityIdentifier("giftCardDetailReadyBanner")
    }
    
    private enum PaymentDetailsLoadingSkeletonMetrics {
        static let lineHeight: CGFloat = 12
        static let labelWidth: CGFloat = 39
        static let valueWidth: CGFloat = 156
    }

    private var paymentDetailsLoadingSkeleton: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            paymentDetailsSkeletonRow
            paymentDetailsSkeletonRow
        }
        .padding(.space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.base)
        .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
        .accessibilityIdentifier("giftCardDetailLoadingSkeleton")
    }

    private var paymentDetailsSkeletonRow: some View {
        HStack(alignment: .center) {
            SkeletonText(
                size: .custom(height: PaymentDetailsLoadingSkeletonMetrics.lineHeight),
                length: .customWidth(PaymentDetailsLoadingSkeletonMetrics.labelWidth)
            )
            Spacer()
            SkeletonText(
                size: .custom(height: PaymentDetailsLoadingSkeletonMetrics.lineHeight),
                length: .customWidth(PaymentDetailsLoadingSkeletonMetrics.valueWidth)
            )
        }
    }

    private func giftCardSkeletonBar(width: CGFloat, height: CGFloat) -> some View {
        SkeletonText(
            size: .custom(height: height),
            length: .customWidth(width)
        )
    }

    private var actionsSection: some View {
        VStack(spacing: 0) {
            ForEach(cardActionSection) { section in
                switch section {
                case .lockOrUnlockCard:
                    lockCardView
                    HorizontalDivider()
                case .reportLostOrStolen:
                    reportCardLostView
                case .removeCard:
                    removeCardView
                }
            }
        }
        .accessibilityIdentifier("giftCardDetailActionsSection")
    }
    
    private var lockCardView: some View {
        ListSwitch(
            isOn: $isLocked,
            heading: .GiftCards.giftCardsDetailLockCard,
            icon: .system(type: .lock),
            type: .medium
        )
        .padding(.vertical, .space.large)
        .disabled(isUpdatingLock)
        .onChange(of: isLocked) { oldValue, newValue in
            guard !isUpdatingLock else { return }
            if skipLockConfirmation {
                skipLockConfirmation = false
                return
            }
            if newValue, !oldValue {
                analytics.track(event: LoyaltyAnalytics.GiftCards.lockCardCTA)
                isLocked = false
                showLockConfirmation = true
            } else if !newValue, oldValue, !showLockConfirmation {
                analytics.track(event: LoyaltyAnalytics.GiftCards.lockCardCTA)
                updateLockState(isLocked: false)
            }
        }
        .accessibilityIdentifier("giftCardDetailLockToggle")
    }
    
    @ViewBuilder
    private var reportCardLostView: some View {
        Button {
            analytics.track(event: LoyaltyAnalytics.GiftCards.reportLostCTA)
            showReportLostConfirmation = true
            toastErrorMessage = nil
        } label: {
            LinkListItem(
                type: .medium,
                headline: .GiftCards.giftCardsDetailReportLost,
                leadingIcon: .system(type: .alert),
                showNavLink: true,
                noDivider: true
            )
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("giftCardDetailReportLostButton")
        if cardActionSection.count > 1 {
            HorizontalDivider()
        }
    }
    
    private var removeCardView: some View {
        Button {
            analytics.track(event: LoyaltyAnalytics.GiftCards.removeCardCTA)
            showRemoveConfirmation = true
            toastErrorMessage = nil
        } label: {
            GiftCardDetailDestructiveActionRow(
                title: .GiftCards.giftCardsDetailRemoveCard
            )
        }
        .buttonStyle(.plain)
        .disabled(isRemoving)
        .accessibilityIdentifier("giftCardDetailRemoveButton")
    }

    @MainActor
    private func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpError(let _, let message) {
            toastErrorMessage = message
        } catch UXLError.badServer(let message) {
            toastErrorMessage = message
        } catch UXL.ElevatedTokenError.userCancelled {
            toastErrorMessage = LocalizedStringResource.GiftCards.gitftCardsRedeemCancelledMessage.toString()
        } catch {
            toastErrorMessage = LocalizedStringResource.Loyalty.loyaltyGeneralServerErrorMessage.toString()
        }
    }
    
    private func redeemGiftCard() {
        guard !isRedeeming else { return }
        currentTask?.cancel()
        
        isRedeeming = true
        currentTask = Task {
            defer { isRedeeming = false }
            await handleError {
                try await authEnvironment.withHighRiskTransactionHandling {
                    let info = try await loyaltyEnvironment.redeemGiftCard(giftCard)
                    cardInfo = info
                    currentTask = nil
                }
            }
        }
    }

    private func updateLockState(isLocked: Bool) {
        toastErrorMessage = nil
        isUpdatingLock = true
        currentTask?.cancel()
        currentTask = Task {
            defer {
                isUpdatingLock = false
                skipLockConfirmation = false
            }
            do {
                cardInfo = nil
                try await loyaltyEnvironment.manageGiftCard(
                    giftCard,
                    actionType: isLocked ? .hold : .restore
                )
            } catch {
                isUpdatingLock = true
                self.isLocked = !isLocked
                isUpdatingLock = false
                
                if case UXLError.httpError(let _, let message) = error {
                    toastErrorMessage = message
                } else if case UXLError.badServer(let message) = error {
                    toastErrorMessage = message
                } else {
                    toastErrorMessage = ""
                }
            }
        }
    }

    private func reportLostGiftCard() {
        toastErrorMessage = nil
        guard !isReportingLost else { return }
        currentTask?.cancel()
        isReportingLost = true
        currentTask = Task {
            defer { isReportingLost = false }
            await handleError {
                try await loyaltyEnvironment.reportLostGiftCard(giftCard)
            }
        }
    }

    private func removeGiftCard() {
        toastErrorMessage = nil
        guard !isRemoving else { return }
        currentTask?.cancel()
        isRemoving = true
        currentTask = Task {
            defer { isRemoving = false }
            await handleError  {
                try await loyaltyEnvironment.removeGiftCard(giftCard)
                dismiss()
            }
        }
    }

    private var cardSection: some View {
        GiftCardPreviewView(
            giftCard: currentGiftCard ?? giftCard,
            mode: .detail,
            isLoading: isUpdatingLock || isRemoving || isReportingLost,
            accessibilityIdentifierPrefix: "giftCardDetailPreview"
        )
        .padding(.top, with: .spaceLarge)
        .frame(maxWidth: .infinity)
    }
}

enum GiftCardTransactionHistoryLoadState {
    case loading
    case loaded([GiftCardTransaction])
    case failed
}

private struct GiftCardTransactionHistorySection: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment

    let giftCard: GiftCard
    let previewLoadState: GiftCardTransactionHistoryLoadState?

    @State private var loadState: GiftCardTransactionHistoryLoadState = .loading
    @State private var isHistoryVisible = true
    @State private var hasMoreTransactions = false
    @State private var isLoadingNextPage = false
    @State private var hasReachedEndOfTransactions = false
    @State private var nextTransactionPage = 1

    private enum Metrics {
        static let pageSize = 10
        static let firstPage = 1
        static let skeletonHeight: CGFloat = 112
        static let skeletonTitleWidth: CGFloat = 156
        static let skeletonStoreWidth: CGFloat = 78
        static let skeletonDateWidth: CGFloat = 156
        static let skeletonAmountWidth: CGFloat = 78
        static let skeletonPrimaryLineHeight: CGFloat = 12
        static let skeletonSecondaryLineHeight: CGFloat = 8
    }

    var body: some View {
        Group {
            switch loadState {
            case .loading:
                loadingSkeleton
            case .loaded(let transactions):
                transactionHistoryContent {
                    transactionList(transactions)
                }
            case .failed:
                transactionHistoryContent {
                    errorView
                }
            }
        }
        .task(id: giftCard.id) {
            await loadTransactionHistory()
        }
        .accessibilityIdentifier("giftCardTransactionHistorySection")
    }

    private func transactionHistoryContent<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            header

            if isHistoryVisible {
                content()
            }
        }
        .padding(.vertical, with: .spaceLarge)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var header: some View {
        HStack(spacing: SpaceToken.spaceMedium.size) {
            Text(.GiftCards.giftCardsTransactionHistoryTitle)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("giftCardTransactionHistoryTitle")

            Spacer()

            Button {
                isHistoryVisible.toggle()
            } label: {
                Image(icon: .system(type: isHistoryVisible ? .visability_off : .visability))
                    .resizable()
                    .scaledToFit()
                    .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
            }
            .foregroundStyle(.theme.text.alternate)
            .buttonStyle(.plain)
            .accessibilityIdentifier("giftCardTransactionHistoryVisibilityButton")
        }
    }

    private var loadingSkeleton: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            SkeletonText(
                size: .custom(height: Metrics.skeletonPrimaryLineHeight),
                length: .customWidth(Metrics.skeletonTitleWidth)
            )

            ZStack(alignment: .topTrailing) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(
                        size: .custom(height: Metrics.skeletonPrimaryLineHeight),
                        length: .customWidth(Metrics.skeletonStoreWidth)
                    )

                    SkeletonText(
                        size: .custom(height: Metrics.skeletonSecondaryLineHeight),
                        length: .customWidth(Metrics.skeletonDateWidth)
                    )
                }
                .frame(maxWidth: .infinity, alignment: .leading)

                SkeletonText(
                    size: .custom(height: Metrics.skeletonPrimaryLineHeight),
                    length: .customWidth(Metrics.skeletonAmountWidth),
                    alignment: .trailing
                )
            }
        }
        .padding(.top, with: .spaceXLarge)
        .frame(maxWidth: .infinity, alignment: .leading)
        .frame(height: Metrics.skeletonHeight, alignment: .topLeading)
        .accessibilityIdentifier("giftCardTransactionHistorySkeleton")
    }

    private func transactionList(_ transactions: [GiftCardTransaction]) -> some View {
        VStack(spacing: 0) {
            ForEach(Array(transactions.enumerated()), id: \.offset) { index, transaction in
                GiftCardTransactionHistoryRow(
                    transaction: transaction,
                    currencyCode: giftCard.cardCurrency,
                    showsDivider: index < transactions.count - 1
                )
            }

            if hasMoreTransactions {
                viewMoreButton
            } else if hasReachedEndOfTransactions {
                Text(.GiftCards.giftCardsTransactionHistoryEndMessage)
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        .padding(.top, with: .spaceLarge)
        .accessibilityIdentifier("giftCardTransactionHistoryList")
    }

    private var viewMoreButton: some View {
        HStack {
            Spacer()
            SecondaryButton(.viewMore, type: .small) {
                startLoadingNextTransactionHistoryPage()
            }
            .disabled(isLoadingNextPage)
            .opacity(isLoadingNextPage ? 0 : 1)
            .accessibilityIdentifier("giftCardTransactionHistoryViewMoreButton")
            Spacer()
        }
        .padding(.top, with: .spaceLarge)
    }

    private var errorView: some View {
        VStack(spacing: SpaceToken.spaceLarge.size) {
            Text(.GiftCards.giftCardsTransactionHistoryErrorMessage)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .multilineTextAlignment(.center)
                .accessibilityIdentifier("giftCardTransactionHistoryErrorMessage")

            SecondaryButton(.GiftCards.giftCardsTransactionHistoryRetryButton, type: .small) {
                Task {
                    await loadTransactionHistory()
                }
            }
            .accessibilityIdentifier("giftCardTransactionHistoryRetryButton")
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, with: .spaceXLarge)
        .accessibilityIdentifier("giftCardTransactionHistoryErrorView")
    }

    @MainActor
    private func loadTransactionHistory() async {
        hasMoreTransactions = false
        isLoadingNextPage = false
        hasReachedEndOfTransactions = false
        nextTransactionPage = Metrics.firstPage

        if let previewLoadState {
            loadState = previewLoadState
            if case .loaded(let transactions) = previewLoadState {
                updateTransactionHistoryPagination(
                    withNewTransactionCount: transactions.count,
                    totalTransactionCount: transactions.count
                )
            }
            return
        }

        loadState = .loading

        do {
            let history = try await loyaltyEnvironment.fetchGiftCardTransactionHistory(
                for: giftCard,
                offset: transactionHistoryOffset(for: nextTransactionPage)
            )
            loadState = .loaded(history.transactions)
            updateTransactionHistoryPagination(
                withNewTransactionCount: history.transactions.count,
                totalTransactionCount: history.transactions.count
            )
        } catch {
            loadState = .failed
        }
    }

    @MainActor
    private func startLoadingNextTransactionHistoryPage() {
        guard !isLoadingNextPage else { return }
        isLoadingNextPage = true
        Task {
            await loadNextTransactionHistoryPage()
        }
    }

    @MainActor
    private func loadNextTransactionHistoryPage() async {
        guard hasMoreTransactions,
              case .loaded(let transactions) = loadState else {
            isLoadingNextPage = false
            return
        }

        defer { isLoadingNextPage = false }

        do {
            let history = try await loyaltyEnvironment.fetchGiftCardTransactionHistory(
                for: giftCard,
                offset: transactionHistoryOffset(for: nextTransactionPage)
            )
            let updatedTransactions = transactions + history.transactions
            loadState = .loaded(updatedTransactions)
            updateTransactionHistoryPagination(
                withNewTransactionCount: history.transactions.count,
                totalTransactionCount: updatedTransactions.count
            )
        } catch {
            hasMoreTransactions = true
            hasReachedEndOfTransactions = false
        }
    }

    private func transactionHistoryOffset(for page: Int) -> Int {
        ((page - 1) * Metrics.pageSize) + 1
    }

    @MainActor
    private func updateTransactionHistoryPagination(withNewTransactionCount newTransactionCount: Int, totalTransactionCount: Int) {
        if totalTransactionCount < Metrics.pageSize {
            hasMoreTransactions = false
            hasReachedEndOfTransactions = true
        } else if newTransactionCount >= Metrics.pageSize {
            hasMoreTransactions = true
            hasReachedEndOfTransactions = false
            nextTransactionPage += 1
        } else {
            hasMoreTransactions = false
            hasReachedEndOfTransactions = true
        }
    }
}

private struct GiftCardTransactionHistoryRow: View {
    let transaction: GiftCardTransaction
    let currencyCode: String?
    let showsDivider: Bool

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                    Text(transaction.displayStoreName)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(2)
                        .accessibilityIdentifier("giftCardTransactionHistoryStoreName")

                    Text(transaction.displayTransactionDateText)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("giftCardTransactionHistoryDate")
                }

                Spacer(minLength: SpaceToken.spaceLarge.size)

                Text(displayAmountText)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(1)
                    .multilineTextAlignment(.trailing)
                    .accessibilityIdentifier("giftCardTransactionHistoryAmount")
            }
            .padding(.vertical, with: .spaceLarge)

            if showsDivider {
                HorizontalDivider()
                    .accessibilityIdentifier("giftCardTransactionHistoryDivider")
            }
        }
        .accessibilityIdentifier("giftCardTransactionHistoryRow")
    }

    private var displayAmountText: String {
        let amountText = transaction.displayAmountText
        guard amountText != "--", let currencyCode = currencyCode?.nilIfBlank() else {
            return amountText
        }
        guard !amountText.hasSuffix(" \(currencyCode)") else {
            return amountText
        }
        return "\(amountText) \(currencyCode)"
    }
}

private struct GiftCardDetailInfoRow: View {
    let label: LocalizedStringResource
    let value: String
    var isError: Bool = false
    let accessibilityIdentifierPrefix: String

    var textStyle: ThemeStyle {
        isError ? .theme.text.error : .theme.text.default
    }
    
    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: .space.large) {
            Text(label)
                .textStyle(.bodyMedium)
                .foregroundStyle(textStyle)
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Label")

            Spacer(minLength: .space.large)

            Text(value)
                .textStyle(.subtitleMedium)
                .foregroundStyle(textStyle)
                .multilineTextAlignment(.trailing)
                .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Value")
        }
    }
}

private struct GiftCardDetailDestructiveActionRow: View {
    let title: LocalizedStringResource

    var body: some View {
        HStack(alignment: .center, spacing: .space.large) {
            Image.icon(.system(type: .delete))
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .foregroundStyle(.theme.text.error)
                .accessibilityIdentifier("giftCardDetailRemoveIcon")

            Text(title)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
                .accessibilityIdentifier("giftCardDetailRemoveTitle")

            Image(icon: .system(type: .arrow_right))
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .foregroundStyle(.theme.icon.default)
                .accessibilityIdentifier("giftCardDetailRemoveChevron")
        }
        .padding(.vertical, .space.large)
    }
}

#Preview("Gift Card Detail Loading", traits: .loyalty, .chinese) {
    NavigationStack {
        GiftCardDetailScreen(
            giftCard: GiftCard.previewDetailPromotional,
            previewTransactionHistoryLoadState: .loading
        )
    }
}

#Preview("Gift Card Detail Expired", traits: .loyalty, .chinese) {
    NavigationStack {
        GiftCardDetailScreen(
            giftCard: GiftCard(
                cardType: .existing,
                cardCurrency: "USD",
                cardCurrencyCode: "840",
                cardISO: "603628",
                cardStatus: .expired,
                certificateBalance: 105.88,
                certificateExpirationDate: "2026-06-10",
                hasHoldNotLost: false,
                isStoredValue: false,
                message: "Gift",
                senderName: nil,
                serialNumber: "260620914",
                cardSeen: true
            ),
            previewTransactionHistoryLoadState: .loaded(GiftCardTransactionHistory.preview.transactions)
        )
    }
}

#Preview("Gift Card Detail stolen", traits: .loyalty, .chinese) {
    NavigationStack {
        GiftCardDetailScreen(
            giftCard: GiftCard(
                cardType: .existing,
                cardCurrency: "USD",
                cardCurrencyCode: "840",
                cardISO: "603628",
                cardStatus: .onHold,
                certificateBalance: 105.88,
                certificateExpirationDate: "2026-06-10",
                hasHoldNotLost: false,
                isStoredValue: false,
                message: "Gift",
                senderName: nil,
                serialNumber: "260620914",
                cardSeen: true
            ),
            previewTransactionHistoryLoadState: .failed
        )
    }
}

#Preview("Gift Card Detail Active", traits: .loyalty, .chinese) {
    NavigationStack {
        GiftCardDetailScreen(
            giftCard: GiftCard(
                cardType: .existing,
                cardCurrency: "USD",
                cardCurrencyCode: "840",
                cardISO: "603628",
                cardStatus: .active,
                certificateBalance: 588,
                certificateExpirationDate: "2026-09-10",
                hasHoldNotLost: false,
                isStoredValue: false,
                message: "Gift",
                senderName: nil,
                serialNumber: "260620914",
                cardSeen: true
            ),
            previewTransactionHistoryLoadState: .loading
        )
    }
}

private extension GiftCard {
    static let previewDetailPromotional = GiftCard(
        cardType: .existing,
        cardCurrency: "USD",
        cardCurrencyCode: "840",
        cardISO: "603628",
        cardStatus: .active,
        certificateBalance: 105.88,
        certificateExpirationDate: "2026-06-10",
        hasHoldNotLost: false,
        isStoredValue: false,
        message: "Gift",
        senderName: nil,
        serialNumber: "260620914",
        cardSeen: true
    )
}

private extension GiftCardTransactionHistory {
    static let previewTransactions = [
        GiftCardTransaction(amount: "-24.80 USD", storeName: "深圳万豪酒店", transactionLocalDate: "2026-04-09", transactionLocalTime: "14:20:00"),
        GiftCardTransaction(amount: "+100.00 USD", storeName: "上海雅居乐万豪侯爵酒店", transactionLocalDate: "2026-04-08", transactionLocalTime: "10:12:00")
    ]

    static let preview = GiftCardTransactionHistory(
        totalRows: previewTransactions.count,
        transactions: previewTransactions
    )
}
