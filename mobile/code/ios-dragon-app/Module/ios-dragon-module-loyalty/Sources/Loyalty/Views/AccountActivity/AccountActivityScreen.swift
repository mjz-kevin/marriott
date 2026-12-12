//
//  AccountActivityScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/12/24.
//

import SwiftUI
import CommonUI

enum AccountActivityDateFilterType: String, CaseIterable, Identifiable {
    var id: Self { return self }
    
    case last24Months = "AADF_24M"
    case last12Months = "AADF_12M"
    case last6Months = "AADF_6M"
    case last3Months = "AADF_3M"
    case currentMonth = "AADF_CM"
    case currentYear = "AADF_CY"
    case monthlyBalances = "AADF_MB"
    
    func localizedString() -> LocalizedStringResource {
        switch self {
        case .last24Months:
            .Activity.aadf24M
        case .last12Months:
            .Activity.aadf12M
        case .last6Months:
            .Activity.aadf6M
        case .last3Months:
            .Activity.aadf3M
        case .currentYear:
            .Activity.aadfCy
        case .currentMonth:
            .Activity.aadfCm
        case .monthlyBalances:
            .Activity.aadfMb
        }
    }
}

enum AccountActivityTypeFilterType: String, CaseIterable, Identifiable {
    var id: Self { return self }
    
    case all = "AATF_ALL"
    case reward = "AATF_REWARD"
    case stay = "AATF_STAY"
    case bonus = "AATF_BONUS"
    case awards = "AATF_AWARDS"
    case transfer = "AATF_TRANSFER"
    case badge = "AATF_BADGE"
    case other = "AATF_OTHER"
    case additions = "AATF_ADDITIONS"
    case deductions = "AATF_DEDUCTIONS"
    case qualifying = "AATF_QUALIFYING"
    
    func localizedString() -> LocalizedStringResource {
        switch self {
        case .all:
            .Activity.aatfAll
        case .reward:
            .Activity.aatfReward
        case .stay:
            .Activity.aatfStay
        case .bonus:
            .Activity.aatfBonus
        case .awards:
            .Activity.aatfAwards
        case .transfer:
            .Activity.aatfTransfer
        case .badge:
            .Activity.aatfBadge
        case .other:
            .Activity.aatfOther
        case .additions:
            .Activity.aatfAdditions
        case .deductions:
            .Activity.aatfDeductions
        case .qualifying:
            .Activity.aatfQualifying
        }
    }
}

struct AccountActivityScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.openURL) private var openURL
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig
    
    @State var refreshTrigger: UUID = UUID()
    @State private var isLoadingActivities = false
    @State private var hasTriggeredPullRefresh = false
    @State var viewState: ViewState = .none
    @State var activities: [LoyaltyAccountActivity] = []
    @State var monthlyRewards: [MonthlyRewardSummary] = []
    
    @State var offset: CGFloat = 0
    @State var scrollPosition = ScrollPosition(edge: .top)
    @State var firstHeaderHeight: CGFloat = 124
    @State var secondHeaderHeight: CGFloat = 0
    @State var showStaticHeader: Bool = false
    @State var scrollViewHeight: CGFloat = 0
    
    @State var showDateFilterPicker: Bool = false
    @State var showTypeFilterPicker: Bool = false
    
    @State var selectedDateFilter: AccountActivityDateFilterType = .last24Months
    @State var selectedTypeFilter: AccountActivityTypeFilterType = .all
    @State private var pendingDateFilter: AccountActivityDateFilterType = .last24Months
    @State private var pendingTypeFilter: AccountActivityTypeFilterType = .all
    
    @State var showShareSheet: Bool = false
    @State var showStayOrBillView: Bool = false
    
    var tier: LoyaltyTier {
        loyaltyEnvironment.currentTier ?? .member
    }
    
    var totalNightsStayed: Int {
        loyaltyEnvironment.guestInformation?.totalNightsStayed ?? 0
    }
    
    var totalPoints: Int {
        loyaltyEnvironment.totalPoints
    }
    
    private var headerNavBar: some View {
        HStack(space: .spaceMedium) {
            Button(action: {
                dismiss()
            }) {
                Image.icon(.system(type: .arrow_back))
                    .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
            }
            .accessibilityIdentifier("backButton")
            Spacer()
            if showStaticHeader {
                Text(.Activity.accountActivityTitle)
                    .textStyle(.subtitleMedium)
                Spacer()
            }
            Button(action: {
                showShareSheet = true
            }) {
                Image.icon(.system(type: .share_ios))
                    .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
            }
            .accessibilityIdentifier("activityShareButton")
        }
        .appMargin()
        .padding(.top, .space.medium)
        .padding(.bottom, .space.demiLarge)
        .foregroundStyle(showStaticHeader ? .theme.text.default : .theme.text.defaultInverse)
        .background(
            showStaticHeader ? colorTheme.backgroundColor.headerBackground.colorValue : .clear,
            ignoresSafeAreaEdges: [.top, .leading, .trailing])
    }
    
    private var accountactivityHeader: some View {
        AccountActivityHeader(
            tier: tier,
            points: totalPoints,
            nights: totalNightsStayed,
            onSelectedDateFilterClicked: {
                pendingDateFilter = selectedDateFilter
                showDateFilterPicker.toggle()
            },
            selectedDateFilter: selectedDateFilter
        )
        .padding(.bottom, with: .demiXLarge)
        .offset(y: min(0, offset))
    }
    
    private var filterView: some View {
        VStack(alignment: .leading, spacing: 0) {
            ToolTipButton(.Activity.missingStayOrBillTextTitle) {
                showStayOrBillView.toggle()
            }
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity, alignment: .center)
            .background(.theme.background.base)
            
            ScrollView(.horizontal) {
                HStack(space: .spaceSmall) {
                    chip(.all)
                    chip(.reward)
                    chip(.stay)
                    chip(.bonus)
                    FilterChip(moreTypeFilterChipLabel, type: .dropdown, state: moreTypeFilterChipSelected ? .active : .inActive, toggle: $showTypeFilterPicker)
                        .accessibilityIdentifier("filterChip")
                }
            }
            .scrollIndicators(.hidden)
            .contentMargins(.horizontal, .space.xLarge, for: .scrollContent)
            .padding(.vertical, .space.medium)
            .background(.theme.background.base)
            .zIndex(2)
            .offset(y: max(0, offset - 179))
            .accessibilityIdentifier("filterScrollView")
            
            Text(.Activity.hotelBillAvailableText)
                .textStyle(.labelSmall)
                .padding(.top, .space.medium)
                .padding(.horizontal, .space.xLarge)
                .accessibilityIdentifier("hotelBillText")
            
            if selectedDateFilter != .monthlyBalances {
                HStack(spacing: 4) {
                    Spacer()
                    Text(.Activity.qualifyingActivity)
                        .accessibilityIdentifier("qualifyingActivityText")
                    Image(systemName: "star")
                }
                .textStyle(.overline)
                .textCase(.uppercase)
                .padding(.top, .space.large)
                .padding(.horizontal, .space.xLarge)
            }
        }
        .overlay {
            if offset < 0 {
                ProgressView()
                    .opacity(min(1.0, (-offset/80.0)))
                    .offset(y: max(0, offset) + 130)
            }
        }
        .foregroundStyle(.theme.text.alternate)
        .padding(.bottom, .space.large)
        .background(.theme.background.base)
        .zIndex(2)
        .onFrameChange(coordinateSpace: .global, perform: { rect in
            secondHeaderHeight = rect.height
        })
        .offset(y: min(0, offset))
    }
    
    private var missingStayRequestForm: some View {
        HStack(spacing: 0) {
            TertiaryButton(.Activity.missingStayRequestForm,
                           type: .rightIcon(icon: .system(type: .arrow_forward))) {
                if let urlString: String = appConfig.link(for: .accountMissingStayRequestUrl),
                   let url: URL = .init(string: urlString) {
                    loyaltyEnvironment.navigateToWrapperWebView(url: url)
                }
            }
            .frame(alignment: .leading)
            .padding(.top, .space.large)
            .padding(.bottom, .space.xLarge)
            .appMargin()
            .accessibilityIdentifier("missingStayButton")
            Spacer()
        }
    }
    
    private var filteredActivityList: some View {
        VStack(spacing: .zero) {
            if (filteredActivities.isEmpty) {
                emptyList()
            }
            ForEach(filteredActivities) { activity in
                NavigationLink(value: activity) {
                    AccountActivityListItem(model: activity)
                }
                .accessibilityIdentifier("activityListItem")
                HorizontalDivider()
                    .padding(.horizontal, with: .appMargin)
                
            }
        }
    }
    
    private var monthBalanceView: some View {
        VStack(spacing: .zero) {
            if (monthlyRewards.isEmpty) {
                emptyList()
                    
            }
            ForEach(monthlyRewards) { summary in
                MonthlyRewardSummaryView(
                    summary: summary)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("activitySummaryListItem")
                HorizontalDivider()
                    .padding(.horizontal, with: .appMargin)
            }
        }
    }
    
    private var loadingView: some View {
        HStack {
            Spacer()
            ProgressView()
                .frame(width: .spaceRole.iconXLarge, height: .spaceRole.iconXLarge, alignment: .center)
                .padding(.top, .space.xxLarge)
            Spacer()
        }
    }
    
    var body: some View {
        VStack(spacing: 0) {
            headerNavBar
            ScrollView {
                VStack(spacing: 0) {
                    accountactivityHeader
                    filterView
                    VStack(alignment: .leading, spacing: 0) {
                        if viewState == .loading {
                            loadingView
                        } else if selectedDateFilter == .monthlyBalances {
                            monthBalanceView
                        } else {
                            filteredActivityList
                        }
                        Spacer()
                        missingStayRequestForm
                    }
                    .frame(maxWidth: .infinity)
                    .frame(minHeight: scrollViewHeight - firstHeaderHeight - secondHeaderHeight)
                    .background(.theme.background.content)
                }
            }
            .scrollIndicators(.hidden)
            .scrollPosition($scrollPosition)
            .simultaneousGesture(
                DragGesture()
                    .onChanged { gesture in
                    }.onEnded{ _ in
                        if (offset < firstHeaderHeight && offset >= firstHeaderHeight / 2) {
                            withAnimation {
                                scrollPosition.scrollTo(y: firstHeaderHeight + .space.large)
                            }
                        } else if (offset > 0 && offset < firstHeaderHeight / 2) {
                            withAnimation {
                                scrollPosition.scrollTo(y: 0)
                            }
                        }
                    }
            )
            .onScrollOffsetChange {
                handlePullToRefreshIfNeeded(scrollOffset: $0)
                if showStaticHeader && $0 <= 44 {
                    withAnimation {
                        showStaticHeader = false
                    }
                } else if !showStaticHeader && $0 > 44 {
                    withAnimation {
                        showStaticHeader = true
                    }
                }
                showStaticHeader = $0 > 44
                offset = $0
            }
            .tint(.primary)
            .onFrameChange(coordinateSpace: .global, perform: { rect in
                scrollViewHeight = rect.height
            })
        }
        .background {
            colorTheme.backgroundColor.contentBackground.colorValue
                .padding(.top, (firstHeaderHeight + secondHeaderHeight))
                .frame(maxHeight: .infinity)
        }
        .background(alignment: .top) {
            tier.bannerGradientView()
                .frame(maxWidth: .infinity)
                .ignoresSafeArea(edges: .top)
        }
        .frame(maxWidth: .infinity)
        .taskOnChange(of: refreshTrigger, initial: true) { _, _ in
            await loadActivities()
        }
        .onChange(of: showDateFilterPicker) { _, isPresented in
            if isPresented {
                pendingDateFilter = selectedDateFilter
            }
        }
        .sheetAdaptable(isPresented: $showDateFilterPicker) {
            ZStack(alignment: .topTrailing) {
                Picker("", selection: $pendingDateFilter) {
                    ForEach(AccountActivityDateFilterType.allCases) { filter in
                        Text(filter.localizedString())
                    }
                }
                .pickerStyle(.wheel)
                .accessibilityIdentifier("activityDatePicker")

                filterConfirmBar {
                    selectedDateFilter = pendingDateFilter
                    showDateFilterPicker = false
                }
            }
            .background(.theme.background.base)
            .styledSheetIndicatorBackgroundClear(true)
            .presentationBackground(.theme.background.base)
            .presentationDetents([.large])
        }
        .onChange(of: showTypeFilterPicker) { _, isPresented in
            if isPresented {
                pendingTypeFilter = selectedTypeFilter
            }
        }
        .sheetAdaptable(isPresented: $showTypeFilterPicker) {
            ZStack(alignment: .topTrailing) {
                Picker("", selection: $pendingTypeFilter) {
                    ForEach(AccountActivityTypeFilterType.allCases) { filter in
                        Text(filter.localizedString())
                    }
                }
                .pickerStyle(.wheel)
                .accessibilityIdentifier("activityFilterPicker")

                filterConfirmBar {
                    selectedTypeFilter = pendingTypeFilter
                    showTypeFilterPicker = false
                }
            }
            .background(.theme.background.base)
            .styledSheetIndicatorBackgroundClear(true)
            .presentationBackground(.theme.background.base)
            .presentationDetents([.large])
        }
        .sheet(isPresented: $showShareSheet) {
            ShareSheetView()
        }
        .sheetAdaptable(isPresented: $showStayOrBillView) {
            StayBillScreen()
                .presentationDragIndicator(.visible)
                .presentationCornerRadius(30)
        }
        .navigationDestination(for: LoyaltyAccountActivity.self) { activity in
            AccountActivityDetailScreen(activity: activity)
        }
        .hideBonvoyTabBar()
        .toolbar(.hidden)
    }
    
    private static let pullToRefreshThreshold: CGFloat = -140
    @MainActor
    private func handlePullToRefreshIfNeeded(scrollOffset: CGFloat) {
        if scrollOffset < Self.pullToRefreshThreshold {
            guard !hasTriggeredPullRefresh, !isLoadingActivities else { return }
            hasTriggeredPullRefresh = true
            refreshTrigger = UUID()
        } else if scrollOffset >= Self.pullToRefreshThreshold {
            hasTriggeredPullRefresh = false
        }
    }

    @MainActor
    func loadActivities() async {
        guard !isLoadingActivities else { return }

        isLoadingActivities = true
        defer { isLoadingActivities = false }

        do {
            if viewState == .none {
                viewState = .loading
            }
            let refreshActivity = try loyaltyEnvironment.refreshActivity()
            for try await activityResponse in refreshActivity {
                self.activities = activityResponse.activity
                self.monthlyRewards = activityResponse.monthlyRewards
            }
            viewState = .success
        } catch {
            self.activities = []
            viewState = .failure
        }
    }
    
    private var moreTypeFilterChipSelected: Bool {
        switch (selectedTypeFilter) {
        case .all, .reward, .stay, .bonus:
            return true
        default:
            return false
        }
    }
    
    private var moreTypeFilterChipLabel: LocalizedStringResource {
        moreTypeFilterChipSelected ?
        .Activity.moreText : selectedTypeFilter.localizedString()
    }
    
    private var filteredActivities: [LoyaltyAccountActivity] {
        activities.filter { activity in
            matchesDateFilter(date: activity.startDate) && matchesTypeFilter(activity: activity)
        }
    }
    
    private func matchesDateFilter(date: Date) -> Bool {
        let today = Calendar.current.startOfDay(for: Date())
        switch selectedDateFilter {
        case .last24Months:
            return Calendar.current.date(byAdding: .month, value: -24, to: today)! <= date
        case .last12Months:
            return Calendar.current.date(byAdding: .year, value: -1, to: today)! <= date
        case .last6Months:
            return Calendar.current.date(byAdding: .month, value: -6, to: today)! <= date
        case .last3Months:
            return Calendar.current.date(byAdding: .month, value: -3, to: today)! <= date
        case .currentMonth:
            return Calendar.current.date(from: Calendar.current.dateComponents([.year, .month, .day], from: today))! <= date
        case .currentYear:
            return Calendar.current.date(from: Calendar.current.dateComponents([.year], from: today))! <= date
        default:
            return true
        }
    }
    
    private func matchesTypeFilter(activity: LoyaltyAccountActivity) -> Bool {
        let typeCode = activity.typeCode ?? ""
        switch selectedTypeFilter {
        case .reward:
            return typeCode.caseInsensitiveCompare("RWD EVENT") == .orderedSame
        case .stay:
            return typeCode.caseInsensitiveCompare("STAY") == .orderedSame
        case .bonus:
            return typeCode.caseInsensitiveCompare("BONUS") == .orderedSame
        case .awards:
            return typeCode.caseInsensitiveCompare("MRT_REWARDS") == .orderedSame
        case .transfer:
            return typeCode.caseInsensitiveCompare("TRANSFER") == .orderedSame
        case .badge:
            return typeCode.caseInsensitiveCompare("BADGE") == .orderedSame
        case .other:
            return typeCode.caseInsensitiveCompare("OTHER") == .orderedSame
        case .additions:
            return activity.totalEarning > 0
        case .deductions:
            return activity.totalEarning < 0
        case .qualifying:
            return activity.qualifying
        default:
            return true
        }
    }
    
    @MainActor
    private func chip(_ type: AccountActivityTypeFilterType) -> some View {
        SelectionChip(type.localizedString(), isSelected: Binding(get: {
            selectedTypeFilter == type
        }, set: {selected in
            if selected {
                selectedTypeFilter = type
            } else {
                selectedTypeFilter = .all
            }
            pendingTypeFilter = selectedTypeFilter
        }))
        .accessibilityIdentifier("\(type)Chip")
    }

    @MainActor
    private func filterConfirmBar(action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(.Activity.accountActivityFilterConfirmButton)
                .textStyle(.buttonMedium)
        }
        .buttonStyle(.plain)
        .foregroundStyle(.theme.text.default)
        .padding(.top, .space.large)
        .padding(.trailing, .space.xLarge)
        .accessibilityIdentifier("activityFilterPickerConfirmButton")
    }
    
    @MainActor
    private func emptyList() -> some View {
        VStack {
            Text(.Activity.noActivityFound)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("noActivityText")
        }
        .frame(maxWidth: .infinity)
        .padding(with: .spaceXLarge)
    }
}

#Preview(traits: .chinese, .loyalty) {
    NavigationStack {
        AccountActivityScreen()
    }
}

#Preview("English", traits: .english, .loyalty) {
    NavigationStack {
        AccountActivityScreen()
    }
}
