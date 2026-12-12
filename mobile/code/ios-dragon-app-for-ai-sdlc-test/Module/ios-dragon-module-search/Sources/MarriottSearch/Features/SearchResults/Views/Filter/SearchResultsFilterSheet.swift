//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/20.
//

import SwiftUI
import SwiftData
import Common
import CommonUI
import CommonData

extension SearchResults {
    struct FilterSheet: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(\.authEnvironment) var authEnvironment
        @Environment(ViewModel.self) var viewModel
        @Environment(\.dismiss) var dismiss
        @Environment(\.analytics) var tracker
        
        @State var scrollPosition = ScrollPosition()
        @State var selectedTab: Section = .displayPreference
        @State var programmaticScrollTarget: Section?
        @State var sectionMinY: [Section: CGFloat] = [:]
        @State var anchorLinksHeight: CGFloat = 0
        @State var scrollOffsetY: CGFloat = 0
        @State var isLoading: Bool = false
        
        @State var isShowCurrencyPicker: Bool = false
        @State var isSavedForFuture: Bool = false
        
        @State var filterOption: FilterOption = .init()
        @State var searchCriteria: NewSearchCriteria
        @State var itemsRaw: [SearchResults.Item]?
        @State var itemsDisplay: [SearchResults.Item]?
        @State var properties: [Property]?
        
        @State var minPoints: Int?
        @State var maxPoints: Int?
        @State var minCash: CGFloat?
        @State var maxCash: CGFloat?
        @State var maxDistance: CGFloat?
        
        init(filterOption: FilterOption, searchCriteria: NewSearchCriteria) {
            self._filterOption = State(wrappedValue: filterOption)
            self._searchCriteria = State(wrappedValue: searchCriteria)
        }
        
        var displayedCurrency: Binding<CurrencySelection> {
            .init {
                if let currency = searchCriteria.currency {
                    CurrencySelection(id: currency)
                } else {
                    .specified(.cny)
                }
            } set: { newValue in
                searchCriteria.currency = newValue.id
            }
        }
        
        var body: some View {
            LazyVStack(alignment: .leading, spacing: 0, pinnedViews: [.sectionHeaders]) {
                SwiftUI.Section {
                    VStack(alignment: .leading, spacing: 0) {
                        displayPreferenceSection
                            .filterSection(.displayPreference, minY: updateSectionMinY)
                            .padding(.bottom, .space.demiXLarge)
                        facetsSection
                            .filterSection(.amenities, minY: updateSectionMinY)
                            .padding(.bottom, .space.demiXLarge)
                        brandsSection
                            .filterSection(.brands, minY: updateSectionMinY)
                    }
                    .scrollTargetLayout()
                    .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                    .safeAreaPadding(.bottom, .spaceRole.appMargin)
                } header: {
                    anchorLinks
                }
            }
            .onScrollPhaseChange { _, newPhase in
                // Finger drag should take over; programmatic scrollTo uses `.animating`.
                if newPhase == .tracking {
                    programmaticScrollTarget = nil
                    selectedTab = Self.selectedSection(
                        minY: sectionMinY,
                        threshold: sectionSelectionThreshold
                    )
                }
            }
            .scaffold(
                largeTitle: String(localized: .searchResultsFilterTitle),
                leading: .custom(AnyView(EmptyView())),
                actions: [
                    .dismiss(action: dismiss.callAsFunction)
                ],
                accessory: AnyView(
                    TertiaryButton(.filterClearAll) {
                        filterOption = .init()
                    }
                ),
                needDismiss: false,
                scrollPosition: $scrollPosition,
                scrollOffset: $scrollOffsetY,
                showsDivider: false
            )
            .safeAreaInset(edge: .bottom, spacing: 0) {
                footer
            }
            .presentationBackground(.theme.background.content)
            .styledSheet()
            .oneTimeTask {
                Task {
                    if case .success(let items) = viewModel.dataState {
                        let lowestRates = items.map {
                            SearchLowestRate(propertyId: $0.propertyId, rates: $0.lowestRates, distance: $0.distance)
                        }
                        try await updateRawItems(rates: lowestRates)
                        updateProperties()
                        updateFilterOptions()
                        updateDisplayItems()
                    }
                }
            }
            .onChange(of: searchCriteria, initial: true) { oldValue, newValue in
                if newValue != oldValue {
                    isLoading = true
                    Task {
                        do {
                            let lowestRates = try await searchEnvironment.rateService.getLowestRates(
                                for: authEnvironment.altCustomerId,
                                searchCriteria: searchCriteria ?? searchCriteriaEnvironment.searchCriteria
                            )
                            try await updateRawItems(rates: lowestRates)
                            updateProperties()
                            cleanSelectedFilters()
                            updateFilterOptions()
                            updateDisplayItems()
                            isLoading = false
                        } catch {
                            itemsRaw = nil
                            updateFilterOptions()
                            isLoading = false
                        }
                    }
                }
            }
            .onChange(of: filterOption, initial: true) { oldValue, newValue in
                if newValue != oldValue {
                    // No property changes, hence only calculate based on existing, skip 1-3
                    updateDisplayItems()
                }
            }
            .trackViewAnalytics(for: .onAppear) {
                SearchAnalytics.SearchFilter.screenViewed
            }
        }
        
        enum Section: String, Identifiable, CaseIterable, Hashable {
            var id: String { rawValue }
            
            case displayPreference
            case amenities
            case brands
            
            var localizedName: LocalizedStringResource {
                switch self {
                case .displayPreference:
                        .searchResultsFilterSectionPreferences
                case .amenities:
                        .searchResultsFilterSectionFacilities
                case .brands:
                        .searchResultsFilterSectionBrands
                }
            }
        }
        var anchorLinks: some View {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: .space.medium) {
                    ForEach(Section.allCases) { section in
                        let isSelected = section == selectedTab
                        let action = {
                            programmaticScrollTarget = section
                            selectedTab = section
                            withAnimation(.smooth) {
                                scrollToSection(section)
                            }
                        }

                        Button(action: action) {
                            Text(section.localizedName)
                                .textStyle(.buttonSmall)
                                .foregroundStyle(
                                    isSelected
                                    ? .theme.text.defaultReverse
                                    : .theme.text.default
                                )
                                .lineLimit(1)
                                // Keep both selected and unselected labels 8pt from the button edges.
                                .padding(.vertical, 8)
                                .padding(.horizontal, .space.large)
                                .background {
                                    if isSelected {
                                        Capsule()
                                            .fill(.theme.background.action)
                                    }
                                }
                        }
                        .buttonStyle(.navStyle)
                        .fixedSize(horizontal: true, vertical: false)
                        .accessibilityIdentifier("filterTab_\(section.rawValue)")
                    }
                }
            }
            .scrollBounceBehavior(.basedOnSize, axes: .horizontal)
            .animation(nil, value: selectedTab)
            .appMargin()
            // Keep the divider centered between the tabs and the section title below.
            .safeAreaPadding(.top, .space.medium)
            .safeAreaPadding(.bottom, .space.demiLarge)
            .overlay(alignment: .bottom) {
                HorizontalDivider()
            }
            .background(.theme.background.content)
            .onGeometryChange(for: CGFloat.self) { proxy in
                proxy.size.height
            } action: { _, newHeight in
                anchorLinksHeight = newHeight
            }
        }

        var sectionSelectionThreshold: CGFloat {
            anchorLinksHeight + 32
        }

        func scrollToSection(_ section: Section) {
            guard let targetMinY = sectionMinY[section] else { return }
            scrollPosition.scrollTo(
                y: Self.scrollDestination(
                    currentOffset: scrollOffsetY,
                    targetMinY: targetMinY,
                    pinnedHeaderHeight: anchorLinksHeight
                )
            )
        }

        static func scrollDestination(
            currentOffset: CGFloat,
            targetMinY: CGFloat,
            pinnedHeaderHeight: CGFloat
        ) -> CGFloat {
            max(0, currentOffset + targetMinY - pinnedHeaderHeight)
        }
        
        func updateSectionMinY(_ section: Section, minY: CGFloat) {
            sectionMinY[section] = minY
            let selection = Self.selectionAfterGeometryUpdate(
                selectedTab: selectedTab,
                programmaticTarget: programmaticScrollTarget,
                minY: sectionMinY,
                threshold: sectionSelectionThreshold
            )
            selectedTab = selection.selectedTab
            programmaticScrollTarget = selection.programmaticTarget
        }
        
        static func selectionAfterGeometryUpdate(
            selectedTab: Section,
            programmaticTarget: Section?,
            minY: [Section: CGFloat],
            threshold: CGFloat = 32
        ) -> (selectedTab: Section, programmaticTarget: Section?) {
            if let target = programmaticTarget {
                if selectedSection(minY: minY, threshold: threshold) == target {
                    return (target, nil)
                }
                return (target, target)
            }
            return (selectedSection(minY: minY, threshold: threshold), nil)
        }
        
        static func selectedSection(
            minY: [Section: CGFloat],
            threshold: CGFloat = 32
        ) -> Section {
            Section.allCases.last { section in
                (minY[section] ?? .greatestFiniteMagnitude) <= threshold
            } ?? .displayPreference
        }
    }
}

extension SearchResults.FilterSheet {
    // Call order 1: Get all rates
    func updateRawItems(rates: [SearchLowestRate]) async throws {
        var searchCriteria: NewSearchCriteria {
            self.searchCriteria ?? searchCriteriaEnvironment.searchCriteria
        }
        
        let calculatedRates = rates.map { searchLowestRate in
            SearchLowestRate(
                propertyId: searchLowestRate.propertyId,
                rates: searchLowestRate.rates.map { rate in
                    if case let .points(points) = rate.mode {
                        var newAmount = points.amount * searchCriteria.roomsAndGuests.roomsCount
                        return Rate(
                            category: rate.category,
                            mode: .points(.init(amount: newAmount)),
                            status: rate.status
                        )
                    } else {
                        return rate
                    }
                },
                distance: searchLowestRate.distance
            )
        }
        
        let currency = searchCriteria.currency ?? "CNY"
        
        var currencyConvertedRates: [SearchLowestRate] = []
        
        if currency == CurrencySelection.hotelCurrencyId {
            currencyConvertedRates = rates
        } else {
            for rate in rates {
                let convertedRate = await SearchLowestRate(
                    propertyId: rate.propertyId,
                    rates: rate.rates.converted(to: currency, with: sharedEnvironment.newCurrencyExchanger),
                    distance: rate.distance
                )
                currencyConvertedRates.append(convertedRate)
            }
        }
        
        self.itemsRaw = try currencyConvertedRates.enumerated().map {
            let persistentIdentifier = try sharedEnvironment.propertyStore.persistentIdentifier(for: $0.element.propertyId)
            return SearchResults.Item(
                propertyId: $0.element.propertyId,
                propertyPersistentId: persistentIdentifier,
                lowestRates: $0.element.rates,
                distance: $0.element.distance
            )
        }
    }
    
    // Call order 2: Get all related properties based on raw items
    func updateProperties() {
        if let itemsRaw {
            let properties = try? sharedEnvironment.propertyStore.propertiesOnMainContext(for: itemsRaw.map(\.propertyPersistentId))
            self.properties = properties
        }
    }
    
    // Call order 3: Reset slider bounds after new rate data; preserve facet selections (including new property option)
    func cleanSelectedFilters() {
        minPoints = nil
        maxPoints = nil
        minCash = nil
        maxCash = nil
        maxDistance = nil
        
        filterOption.resetSelectedRanges()
    }
    
    // Call order 4: Once all rates and properties ready, can calculate the new filter options
    func updateFilterOptions() {
        if let itemsRaw {
            let ratesStack = itemsRaw.compactMap(\.lowestRates)
            let allRates = ratesStack.flatMap(\.self)
            
            if searchCriteria.isUsePoints {
                // Points Range
                if let lowestPoints = ratesStack.compactMap(\.lowestPointsRate).lowestPoints?.amount {
                    minPoints = lowestPoints
                }
                if let highestPoints = ratesStack.compactMap(\.lowestPointsRate).highestPoints?.amount {
                    maxPoints = highestPoints
                }
            } else if !ratesStack.flatMap(\.allCashRate).containDifferenctCurrency {
                // Cash Range
                if let targetCash = ratesStack.compactMap(\.lowestCashRate).lowestCash {
                    let lowestCash = searchCriteria.includeTaxAndFees ? targetCash.total.amount : targetCash.net.amount
                    // Safe range padding
                    minCash = lowestCash.cgFloatValue.rounded(.down)
                }
                if let targetCash = ratesStack.compactMap(\.lowestCashRate).highestCash {
                    let highestCash = searchCriteria.includeTaxAndFees ? targetCash.total.amount : targetCash.net.amount
                    // Safe range padding
                    maxCash = highestCash.cgFloatValue.rounded(.up)
                }
            }
            
            // Distance
            if let distance = itemsRaw.compactMap(\.distance).max() {
                // Safe range padding
                maxDistance = CGFloat(distance + 1)
            }
            
            let properties = try? sharedEnvironment.propertyStore.propertiesOnMainContext(for: itemsRaw.compactMap(\.propertyPersistentId))
            self.properties = properties
        }
    }
    
    // Call order 4: Once new filter options is ready, filter then show results
    func updateDisplayItems() {
        if let properties {
            itemsDisplay = itemsRaw?
                .filtered(
                    by: filterOption,
                    and: searchCriteria,
                    with: properties
                )
        }
    }
}

// MARK: Display Preference
extension SearchResults.FilterSheet {
    var displayPreferenceSection: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            isTaxIncludedToggle
            isOnlyRoomAvaliableHotelsToggle
            displayedCurrencyPicker
            cashRangeSlider
            pointsRangeSlider
            locationRangeSlider
        }
    }
    
    @ViewBuilder
    var isTaxIncludedToggle: some View {
        HStack(spacing: .zero) {
            Text(.searchResultsCardIncludeTaxAndFees)
                .textStyle(.subtitleLarge)
                .lineLimit(1)
                .accessibilityIdentifier("includeTaxesLabel")
            
            Spacer()
            
            Toggle(
                .searchResultsCardIncludeTaxAndFees,
                isOn: $searchCriteria.includeTaxAndFees
            )
            .labelsHidden()
            .tint(AnyShapeStyle(.theme.uiElement.switchTrackOn))
            .accessibilityIdentifier("taxesIncludedToggle")
        }
        
        HorizontalDivider()
    }
    
    @ViewBuilder
    var isOnlyRoomAvaliableHotelsToggle: some View {
        HStack(spacing: .zero) {
            Text(.searchResultsFilterAvailableRoomsOnly)
                .textStyle(.subtitleLarge)
                .lineLimit(1)
                .accessibilityIdentifier("availableRoomsOnlyLabel")
            
            Spacer()
            
            Toggle(
                .searchResultsFilterAvailableRoomsOnly,
                isOn: $searchCriteria.roomAvaliableHotelOnly
            )
            .labelsHidden()
            .tint(AnyShapeStyle(.theme.uiElement.switchTrackOn))
            .accessibilityIdentifier("availableRoomsOnlyToggle")
        }
        
        HorizontalDivider()
    }
    
    @ViewBuilder
    var displayedCurrencyPicker: some View {
        HStack {
            Text(.searchResultsFilterScreenCurrency)
                .textStyle(.subtitleLarge)
                .lineLimit(1)
                .accessibilityIdentifier("currencyLabel")
            
            Spacer()
            
            HStack(spacing: .space.small) {
                Text(
                    displayedCurrency.wrappedValue == .hotelCurrency
                    ? String(localized: .hotelLocalCurrency)
                    : displayedCurrency.wrappedValue.id
                )
                    .textStyle(.buttonSmall)
                Image.icon(
                    .system(type: .arrow_down),
                    size: .small,
                    color: .default
                )
            }
            .onTapGesture {
                isShowCurrencyPicker.toggle()
            }
        }
        .sheet(isPresented: $isShowCurrencyPicker) {
            DisplayedCurrencyPicker(selectedCurrency: displayedCurrency)
                .snackbarContainer()
        }
        
        HorizontalDivider()
    }
    
    struct DisplayedCurrencyPicker: View {
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.snackbar) var snackbar
        @Environment(\.dismiss) var dismiss
        
        @State var tempCurrency: CurrencySelection
        @Binding var selectedCurrency: CurrencySelection
        
        init(selectedCurrency: Binding<CurrencySelection>) {
            _tempCurrency = State(initialValue: selectedCurrency.wrappedValue)
            _selectedCurrency = selectedCurrency
        }
        
        var body: some View {
            VStack(spacing: 0) {
                AppBar(
                    title: "",
                    actions: [
                        .text(.done) {
                            if tempCurrency != .hotelCurrency,
                               !sharedEnvironment.newCurrencyExchanger.canExchange(currency: tempCurrency.id) {
                                snackbar.show(
                                    message: String(localized: .currencyConvertFailed),
                                    icon: .system(type: .alert),
                                    style: .error
                                )
                            } else {
                                selectedCurrency = tempCurrency
                                dismiss()
                            }
                        }
                    ],
                    isShowDivider: true
                )
                Picker("", selection: $tempCurrency) {
                    Text(.hotelLocalCurrency)
                        .tag(CurrencySelection.hotelCurrency)
                    ForEach(ExchangeableCurrency.Display, id: \.code) { currency in
                        Text(currency.code)
                            .tag(CurrencySelection(id: currency.code))
                    }
                }
                .pickerStyle(.wheel)
                .frame(maxHeight: .infinity)
            }
            .presentationBackground(.theme.background.base)
            .presentationDetents([.height(300)])
            .accessibilityIdentifier("activityFilterPicker")
        }
    }
    
    @ViewBuilder
    var cashRangeSlider: some View {
        let selectedCurrency = displayedCurrency.wrappedValue
        
        if !searchCriteria.isUsePoints,
           let minCash = minCash,
           let maxCash = maxCash,
           maxCash > minCash {
            let selectedCashRangeBinding = Binding {
                filterOption.selectedCashRange ?? minCash...maxCash
            } set: { newValue in
                if newValue == minCash...maxCash {
                    filterOption.selectedCashRange = nil
                } else {
                    filterOption.selectedCashRange = newValue
                }
            }
            
            // Price Range Slider
            VStack(alignment: .leading, spacing: .space.large) {
                let localizedCurrency: String =
                selectedCurrency == .hotelCurrency
                ? String(localized: .hotelLocalCurrency)
                : selectedCurrency.id
                Text(.searchResultsFilterCashRangeLabel(currency: localizedCurrency))
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("priceRangeLabel")
                ListSlider(
                    selection: selectedCashRangeBinding,
                    in: minCash...maxCash,
                    minimumDistance: 1
                )
                .accessibilityElement(children: .contain)
                .overlay(alignment: .bottom) {
                    HStack {
                        Text(
                            Int(selectedCashRangeBinding.wrappedValue.lowerBound),
                            format: .number
                        )
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("lowerPrice")
                        
                        Spacer()
                        
                        Text(
                            Int(selectedCashRangeBinding.wrappedValue.upperBound),
                            format: .number
                        )
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("higherPrice")
                    }
                    .offset(y: 28)
                }
                .tint(AnyShapeStyle(.theme.text.default))
            }
            .padding(.bottom, 20)
        }
    }
    
    @ViewBuilder
    var pointsRangeSlider: some View {
        if searchCriteria.isUsePoints,
           let minPoints = minPoints,
           let maxPoints = maxPoints,
           maxPoints > minPoints {
            let selectedPointsRangeBinding = Binding {
                filterOption.selectedPointsRange ?? CGFloat(minPoints)...CGFloat(maxPoints)
            } set: { newValue in
                if newValue == CGFloat(minPoints)...CGFloat(maxPoints) {
                    filterOption.selectedPointsRange = nil
                } else {
                    filterOption.selectedPointsRange = newValue
                }
            }
            
            // Price Range Slider
            VStack(alignment: .leading, spacing: .space.large) {
                Text(.searchResultsFilterPointsRangeLabel)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("pointsRangeLabel")
                ListSlider(
                    selection: selectedPointsRangeBinding,
                    in: CGFloat(minPoints)...CGFloat(maxPoints),
                    minimumDistance: 1
                )
                .accessibilityElement(children: .contain)
                .overlay(alignment: .bottom) {
                    HStack {
                        Text(
                            Int(selectedPointsRangeBinding.wrappedValue.lowerBound),
                            format: .number
                        )
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("lowerPoints")
                        
                        Spacer()
                        
                        Text(
                            Int(selectedPointsRangeBinding.wrappedValue.upperBound),
                            format: .number
                        )
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("higherPoints")
                    }
                    .offset(y: 28)
                }
                .tint(AnyShapeStyle(.theme.text.default))
            }
            .padding(.bottom, 20)
        }
    }
    
    @ViewBuilder
    var locationRangeSlider: some View {
        if let maxDistance = maxDistance {
            let selectedDistanceRangeBinding = Binding {
                filterOption.selectedDistanceRange ?? maxDistance
            } set: { newValue in
                if newValue == maxDistance {
                    filterOption.selectedDistanceRange = nil
                } else {
                    filterOption.selectedDistanceRange = newValue
                }
            }
            
            // Price Range Slider
            VStack(alignment: .leading, spacing: .space.large) {
                Text(.searchResultsFilterDistanceRangeLabel)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("pointsRangeLabel")
                
                ListSlider(
                    value: selectedDistanceRangeBinding,
                    in: CGFloat(0)...CGFloat(maxDistance)
                )
                .accessibilityElement(children: .contain)
                .overlay(alignment: .bottom) {
                    HStack {
                        let textFormat = FloatingPointFormatStyle<Double>.number.precision(.fractionLength(0))
                        
                        Spacer()
                        
                        Text(
                            Double(selectedDistanceRangeBinding.wrappedValue / 1000),
                            format: textFormat
                        )
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("higherDistance")
                    }
                    .offset(y: 28)
                }
                .tint(AnyShapeStyle(.theme.text.default))
            }
            .padding(.bottom, 20)
            
            HorizontalDivider()
        }
    }
}

// MARK: Amenities
extension SearchResults.FilterSheet {
    var facetsSection: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            ForEach(Property.Facet.Category.allCases) { category in
                facetsCategoryView(category: category)
            }
            HorizontalDivider()
        }
    }
    
    @ViewBuilder
    func facetsCategoryView(category: Property.Facet.Category) -> some View {
        let allFacets = Property.Facet.allCases.filter { $0.category == category }
        VStack(alignment: .leading, spacing: .space.large) {
            Text(category.localized)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
            
            FlowLayout(spacing: .space.medium) {
                ForEach(allFacets) { facet in
                    var boolBinding = Binding<Bool> {
                        filterOption.selectedFacetIds.contains(facet.id)
                    } set: { newValue in
                        if newValue {
                            filterOption.selectedFacetIds.insert(facet.id)
                        } else {
                            filterOption.selectedFacetIds.remove(facet.id)
                        }
                    }
                    Toggle(facet.localized, isOn: boolBinding)
                        .toggleStyle(FacetToggleStyle(facet: facet))
                }
                if category == .hotelType {
                    var boolBinding = Binding<Bool> {
                        filterOption.selectedNewProperty == true
                    } set: { newValue in
                        filterOption.selectedNewProperty = newValue
                    }
                    Toggle(.propertyFacetNewHotel, isOn: boolBinding)
                        .toggleStyle(FacetToggleStyle(facet: nil))
                }
            }
        }
    }
}

// MARK: Brands
extension SearchResults.FilterSheet {
    var brandsSection: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            ForEach(BrandTier.allCases, id: \.rawValue) { tier in
                brandsTierView(tier: tier)
            }
        }
    }
    
    @ViewBuilder
    func brandsTierView(tier: BrandTier) -> some View {
        let allBrands = Self.classifiedBrands[tier] ?? []
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(spacing: 0) {
                Text(tier.localizedName)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .frame(maxWidth: .infinity, alignment: .leading)
                if searchCriteria.selectedBrandIds.isDisjoint(with: allBrands.map(\.id)) {
                    TertiaryButton(.selectAll) {
                        _ = allBrands.map { searchCriteria.selectedBrandIds.insert($0.id) }
                    }
                } else {
                    TertiaryButton(.clearAll) {
                        _ = allBrands.map { searchCriteria.selectedBrandIds.remove($0.id) }
                    }
                }
            }
            
            LazyVGrid(columns: Array(repeating: .init(.flexible()), count: 3), spacing: .space.large) {
                ForEach(allBrands, id: \.rawValue) { brand in
                    var boolBinding = Binding<Bool> {
                        searchCriteria.selectedBrandIds.contains(brand.id)
                    } set: { newValue in
                        if newValue {
                            searchCriteria.selectedBrandIds.insert(brand.id)
                        } else {
                            searchCriteria.selectedBrandIds.remove(brand.id)
                        }
                    }
                    Toggle(isOn: boolBinding) {
                        BrandLogoImage(brand, renderingMode: .template(AnyShapeStyle(boolBinding == nil ? .theme.text.alternateInverse : .theme.icon.default)))
                    }
                    .toggleStyle(BrandToggleStyle(disabled: boolBinding == nil))
                }
            }
        }
    }
}

extension SearchResults.FilterSheet {
    var footer: some View {
        VStack(spacing: .space.large) {
            HorizontalDivider()
            
            // Confirmed not in first public release scope
//            HStack {
//                Text(.searchResultsFilterSaveForFutureSearches)
//                    .textStyle(.bodySmall)
//                    .foregroundStyle(.theme.text.default)
//                Spacer()
//                Checkbox(isChecked: $isSavedForFuture)
//            }
//            .safeAreaPadding(.horizontal, .spaceRole.appMargin)
//            .accessibilityIdentifier("saveCheckbox")
            
            PrimaryButton(
                isLoading ? .loading :
                itemsDisplay?.count ?? 0 == 0
                ? .searchResultsFilterScreenCtaNoResults
                : .searchResultsFilterScreenCtaShowResults(count: itemsDisplay?.count ?? 0),
                isLoading: isLoading
            ) {
                // When pets unchecked, uncheck in searchCriteria as well
                searchCriteria.roomsAndGuests.hasPets = filterOption.selectedFacetIds.contains(Property.Facet.petFriendly.rawValue)
                // Apply filters action
                viewModel.filterOption = filterOption
                searchCriteriaEnvironment.searchCriteria = searchCriteria
                // tracking
                tracker.track(event: trackShowResultsCTA)
                dismiss()
            }
            .contentTransition(.numericText())
            .animation(.smooth, value: itemsDisplay?.count)
            .disabled(isLoading)
            .safeAreaPadding(.horizontal, .spaceRole.appMargin)
            .accessibilityIdentifier("applyButton")
        }
        .background(.theme.background.content)
    }
    
    var trackShowResultsCTA: SearchAnalytics.SearchFilter {
        let facets = filterOption
            .selectedFacetIds
            .compactMap { Property.Facet(rawValue: $0) }
        let amenities = facets
            .filter { $0.category == .facilities }
            .map { $0.rawValue }
        let propertyTypes = facets
            .filter { $0.category == .hotelType }
            .map { $0.rawValue }
        
        return .showResultsCTA(
            amenities: amenities,
            brands: Array(searchCriteria.selectedBrandIds),
            propertyTypes: propertyTypes,
            includesTaxesAndFees: searchCriteria.includeTaxAndFees
        )
    }
}

extension SearchResults.FilterSheet {
    struct FacetToggleStyle: ToggleStyle {
        let facet: Property.Facet?
        
        func makeBody(configuration: Configuration) -> some View {
            HStack(spacing: .space.small) {
                if configuration.isOn {
                    Image.icon(.system(type: .check), size: .small, color: .default)
                } else if let icon = facet?.icon {
                    Image.icon(icon, size: .small, color: .default)
                }
                configuration.label
                    .textStyle(.buttonSmall)
                    .foregroundStyle(.theme.text.default)
            }
            .frame(height: 32)
            .padding(.leading, facet?.icon == nil ? .space.demiLarge : .space.medium)
            .padding(.trailing, .space.demiLarge)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.medium)
                    .fill(.theme.background.actionTertiary)
                    .strokeBorder(configuration.isOn ? AnyShapeStyle(.theme.border.action) : AnyShapeStyle(.clear), lineWidth: 1)
            }
            .animation(.smooth, value: configuration.isOn)
            .onTapGesture {
                configuration.isOn.toggle()
            }
        }
    }
    
    struct BrandToggleStyle: ToggleStyle {
        let disabled: Bool
        
        func makeBody(configuration: Configuration) -> some View {
            configuration.label
                .frame(width: 64, height: 93)
                .frame(maxWidth: .infinity)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.medium)
                        .fill(disabled ? .theme.background.base : .theme.background.actionTertiary)
                        .strokeBorder(configuration.isOn ? AnyShapeStyle(.theme.border.action) : AnyShapeStyle(.clear), lineWidth: 1)
                }
                .animation(.smooth, value: configuration.isOn)
                .onTapGesture {
                    configuration.isOn.toggle()
                }
                .disabled(disabled)
        }
    }
}

extension SearchResults.FilterSheet {
    static let classifiedBrands: [BrandTier: [BrandLogo]] =
        Dictionary(uniqueKeysWithValues: BrandTier.allCases.map { ($0, BrandLogo.logos(for: $0)) })
}

private extension View {
    func filterSection(
        _ section: SearchResults.FilterSheet.Section,
        minY: @escaping (SearchResults.FilterSheet.Section, CGFloat) -> Void
    ) -> some View {
        self
            // Keep section content 24 pt below the pinned tab divider,
            // matching the row-to-divider spacing within the section.
            .padding(.top, .space.demiXLarge)
            .id(section)
            .onGeometryChange(for: CGFloat.self) { proxy in
                proxy.frame(in: .scrollView(axis: .vertical)).minY
            } action: { _, newMinY in
                minY(section, newMinY)
            }
    }
}
