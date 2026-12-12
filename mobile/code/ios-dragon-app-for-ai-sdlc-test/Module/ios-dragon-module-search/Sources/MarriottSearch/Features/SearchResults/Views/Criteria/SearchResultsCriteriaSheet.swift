//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/22.
//

import SwiftUI
import Common
import CommonUI
import CommonData

extension SearchResults {
    struct CriteriaSheet: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(ViewModel.self) var viewModel
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(\.searchTrackingSource) var trackingSource
        @Environment(\.analytics) var tracker
        
        @State var specialRateText: LocalizedStringResource = .criteriaSheetAddSpecialRate
        
        @State var isShow = false
        
        @State var tempSearchCriteriaEnvironment: SearchCriteriaEnvironment
        var searchCriteria: NewSearchCriteria {
            tempSearchCriteriaEnvironment.searchCriteria
        }
        
        var isUsePointsBinding: Binding<Bool> {
            Binding(
                get: { tempSearchCriteriaEnvironment.searchCriteria.isUsePoints },
                set: { isUsePoints in
                    tempSearchCriteriaEnvironment.searchCriteria.isUsePoints = isUsePoints
                    if isUsePoints {
                        tracker.track(event: SearchAnalytics.SearchCriteriaHeader.usePointsCTA(source: trackingSource))
                    }
                }
            )
        }
        
        @State var shouldShowRoomsAndGuestsSelectionSheet = false
        
        init(searchCriteria: NewSearchCriteria) {
            tempSearchCriteriaEnvironment = .init(searchCriteria: searchCriteria)
        }
        
        var body: some View {
            GeometryReader { proxy in
                ZStack(alignment: .top) {
                    if viewModel.isToggleCriteriaSheet {
                        Color.black.opacity(isShow ? 0.5 : 0)
                        
                        VStack(spacing: .space.large) {
                            VStack(spacing: 0) {
                                AppBar(title: String(localized: .criteriaSheetTitle))
                                rows
                            }
                            .zIndex(1)
                            
                            Button {
                                withAnimation(.smooth, completionCriteria: .logicallyComplete) {
                                    isShow = false
                                } completion: {
                                    viewModel.isToggleCriteriaSheet = false
                                }
                            } label: {
                                ZStack {
                                    Circle()
                                        .fill(.theme.background.actionReverse)
                                        .frame(width: 48, height: 48)
                                    Image.icon(.system(type: .clear), size: .medium, color: .default)
                                }
                            }
                            .offset(y: isShow ? 0 : -proxy.size.height * 2)
                            
                        }
                        .offset(y: isShow ? 0 : -proxy.size.height)
                        .safeAreaPadding(.top, proxy.safeAreaInsets.top)
                    }
                }
                .ignoresSafeArea()
            }
            .onAppear {
                withAnimation(.smooth) {
                    isShow = true
                }
            }
            .sheetAdaptable(isPresented: $shouldShowRoomsAndGuestsSelectionSheet) {
                SearchHome.RoomGuestSelectionView(roomsAndGuests: searchCriteria.roomsAndGuests) { result in
                    tempSearchCriteriaEnvironment.searchCriteria.roomsAndGuests = result
                    shouldShowRoomsAndGuestsSelectionSheet = false
                } onDismiss: { _ in
                    shouldShowRoomsAndGuestsSelectionSheet = false
                }
            }
        }
        
        var iconColor: ThemeStyleToken.Icon {
            .default
        }
        
        var textColor: ThemeStyle {
            .theme.text.default
        }
        
        var rows: some View {
            VStack(spacing: .space.large) {
                VStack(spacing: .space.medium) {
                    Group {
                        CriteriaRow {
                            locationRow(disabled: mbopInfoEnvironment.isMBOPFlow)
                        }
                        .disabled(mbopInfoEnvironment.isMBOPFlow)
                        
                        CriteriaRow { datesRow }
                        CriteriaRow { roomsAndGuestsRow }
                        CriteriaRow {
                            ratesRow(disabled: mbopInfoEnvironment.isMBOPFlow)
                        }
                        .disabled(mbopInfoEnvironment.isMBOPFlow)
                    }
                    .frame(height: 56)
                }
                
                pointsRow
                ctaRow
            }
            .appMargin()
            .padding(.vertical, .space.large)
            .foregroundStyle(textColor)
            .background(.theme.background.content)
        }
        
        @ViewBuilder
        func locationRow(disabled: Bool) -> some View {
            HStack(spacing: .space.large) {
                Image.icon(
                    .hospitality(type: .location),
                    size: .small,
                    color: disabled ? .alternate : .default
                )
                Button {
                    searchEnvironment.sheet = .location(
                        searchCriteriaEnvironment: tempSearchCriteriaEnvironment
                    ) {
                        let criteria = tempSearchCriteriaEnvironment.searchCriteria
                        guard criteria.isRecentlySearch(in: searchEnvironment.recentSeachStore) else { return }
                        searchCriteriaEnvironment.searchCriteria = criteria
                        withAnimation {
                            viewModel.isToggleCriteriaSheet = false
                        }
                    }
                    
                    tracker.track(event: SearchAnalytics.SearchCriteriaHeader.locationCTA(source: trackingSource))
                } label: {
                    Text(verbatim: tempSearchCriteriaEnvironment.displayedLabel ?? tempSearchCriteriaEnvironment.searchCriteria.label)
                        .textStyle(.bodySmall)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .lineLimit(1)
                        .foregroundStyle(disabled ? .theme.text.alternate : .theme.text.default)
                }
            }
        }
        
        @ViewBuilder
        var datesRow: some View {
            var shortFormat: Date.FormatStyle {
                .dateTime.month().day().weekday()
            }
            
            HStack(spacing: .space.large) {
                Image.icon(.hospitality(type: .calendar), size: .small, color: iconColor)
                Button {
                    searchEnvironment.sheet = .calendar(
                        onDatesSelected: { checkInDate, checkOutDate, _ in
                            mbopInfoEnvironment.offer?.dateValidation(
                                checkInDate: checkInDate,
                                checkOutDate: checkOutDate
                            )
                        },
                        searchCriteriaEnvironment: tempSearchCriteriaEnvironment,
                        offer: mbopInfoEnvironment.offer
                    )
                    
                    tracker.track(event: SearchAnalytics.SearchCriteriaHeader.datesCTA(source: trackingSource))
                } label: {
                    HStack(spacing: .space.small) {
                        Text(searchCriteria.dates.checkIn.formatted(shortFormat))
                            .textStyle(.bodySmall)
                            .fixedSize()
                        Image.icon(.system(type: .arrow_forward), size: .small, color: iconColor)
                        Text(searchCriteria.dates.checkOut.formatted(shortFormat))
                            .textStyle(.bodySmall)
                            .fixedSize()
                        if searchCriteria.dates.isFlexible {
                            Text(.searchCriteriaFlexibleDates)
                                .textStyle(.bodySmall)
                                .fixedSize()
                        }
                        Spacer()
                    }
                }
            }
        }
        
        var roomsAndGuestsRow: some View {
            HStack(spacing: .space.large) {
                Image.icon(.system(type: .sign_in), size: .small, color: iconColor)
                Button {
                    shouldShowRoomsAndGuestsSelectionSheet = true
                    
                    tracker.track(event: SearchAnalytics.SearchCriteriaHeader.roomGuestPetCTA(source: trackingSource))
                } label: {
                    Text(verbatim: searchCriteria.roomsAndGuests.formatted())
                        .textStyle(.bodySmall)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .lineLimit(1)
                }
            }
        }
        
        @ViewBuilder
        func ratesRow(disabled: Bool) -> some View {
            HStack(spacing: .space.large) {
                Image.icon(
                    .loyalty(type: .member_rates),
                    size: .small,
                    color: disabled ? .alternate : .default
                )
                Button {
                    searchEnvironment.sheet = .specialRates(
                        selectedCategories: searchCriteria.rateCategories,
                        onApply: { result in
                            tempSearchCriteriaEnvironment.searchCriteria.rateCategories = result
                            searchEnvironment.sheet = nil
                        }
                    )
                    
                    tracker.track(event: SearchAnalytics.SearchCriteriaHeader.specialPriceCTA(source: trackingSource))
                } label: {
                    Text(specialRateText)
                        .textStyle(.bodySmall)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .foregroundStyle(disabled ? .theme.text.alternate : .theme.text.default)
                }
            }
            .onChange(of: tempSearchCriteriaEnvironment.searchCriteria.rateCategories, initial: true) { oldValue, newValue in
                updateSpecialRateText(selectedCategories: newValue)
            }
        }
        
        @ViewBuilder
        var pointsRow: some View {
            VStack(spacing: .space.small) {
                Toggle(.criteriaSheetUsePoints, isOn: isUsePointsBinding)
                    .tint(Color.theme.uiElement.switchTrackOn)
                if let loyaltyInfo = sharedEnvironment.loyaltyInfo {
                    let isShowFreeNight = loyaltyInfo.freeNightAwardsCount > 0
                    
                    Group {
                        HStack(spacing: .space.large) {
                            Image.icon(.system(type: .star_filled), size: .small, color: .basic)
                            Text(.searchResultsYouHavePoints(count: loyaltyInfo.currentPointsBalance))
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                        
                        if isShowFreeNight {
                            HStack(spacing: .space.large) {
                                Image.icon(.loyalty(type: .free_night_award), size: .small, color: .basic)
                                Button {
                                    searchEnvironment.sheet = .freeNightAwards
                                } label: {
                                    Text(.searchResultsYouHaveFreeNight(count: loyaltyInfo.freeNightAwardsCount))
                                        .frame(maxWidth: .infinity, alignment: .leading)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                }
            }
            .padding(.vertical, .space.large)
        }
        
        var ctaRow: some View {
            PrimaryButton(.confirm) {
                withAnimation {
                    viewModel.isToggleCriteriaSheet = false
                }
                searchCriteriaEnvironment.searchCriteria = tempSearchCriteriaEnvironment.searchCriteria
                
                tracker.track(event: SearchAnalytics.SearchCriteriaHeader.confirmCTA(source: trackingSource, usePoints: searchCriteriaEnvironment.searchCriteria.isUsePoints))
            }
        }
        
        func updateSpecialRateText(selectedCategories: [Rate.Category]) {
            let invisibleCategories: [Rate.Category] = [.standard, .points]
            let visibleCategories = selectedCategories.filter { category in
                !invisibleCategories.contains(category)
            }
            
            let text = visibleCategories.prefix(2)
                .map { category in
                    if let mbopInfo = mbopInfoEnvironment.mbopInfo,
                       let clusterCode = category.value,
                       mbopInfo.clusterCode == clusterCode {
                        mbopInfo.title
                    } else {
                        searchEnvironment.specialRateOptionsStore.option(for: category)?.desc ?? category.value
                    }
                }
                .compactMap(\.self)
                .joined(separator: ", ")
            
            switch visibleCategories.count {
            case ...0:
                specialRateText = .criteriaSheetAddSpecialRate
            case 1...2:
                specialRateText = LocalizedStringResource(stringLiteral: text)
            default:
                specialRateText = LocalizedStringResource(stringLiteral: text + " +\(visibleCategories.count - 2)")
            }
        }

    }
}
