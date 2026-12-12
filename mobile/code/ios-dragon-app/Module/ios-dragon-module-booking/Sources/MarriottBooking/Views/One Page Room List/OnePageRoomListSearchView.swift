//
//  OnePageRoomListSearchView.swift
//  MarriottBooking
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct OnePageRoomListSearchView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.searchEditingMode) var searchEditingMode
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
    @Environment(\.snackbar) private var snackbar

    @Bindable var filterModel: RoomListFilterModel
    @Binding var searchSheetType: SearchSheetType?
    @State private var isLoading = false

    private let searchCriteria: SearchCriteria

    private var groupBookingDates: NewSearchCriteria.Dates? {
        guard groupBookingEnvironment.isActiveGroupBooking,
              let context = groupBookingEnvironment else { return nil }
        return searchCriteriaEnvironment.searchCriteria.dates.applyingGroupBookingRestrictions(context)
    }

    init(
        filterModel: RoomListFilterModel,
        searchCriteria: SearchCriteria,
        searchSheetType: Binding<SearchSheetType?>
    ) {
        self.filterModel = filterModel
        self.searchCriteria = searchCriteria
        self._searchSheetType = searchSheetType
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            searchBox
                .disabled(isLoading)
                .padding(.horizontal, .spaceRole.cardMarginDefault)
            if !groupBookingEnvironment.isActiveGroupBooking {
                FiltersView(
                    filterModel: filterModel,
                    searchSheetType: $searchSheetType,
                    searchCriteria: searchCriteria
                )
            }
        }
        .sheetAdaptable(item: $searchSheetType) { sheet in
            if let delegate = dataStore.searchCriteriaEditingDelegate,
                let property = state.currentProperty {
                switch sheet {
                case .checkInCheckOutDates:
                    AnyView(
                        delegate.dateSelectionView(
                            property: property,
                            searchCriteria: searchCriteria,
                            offer: mbopInfoEnvironment.offer,
                            onDatesSelected: { checkInDate, checkOutDate, _ in
                                if mbopInfoEnvironment.isMBOPFlow {
                                    return mbopInfoEnvironment.offer?.dateValidation(
                                        checkInDate: checkInDate,
                                        checkOutDate: checkOutDate
                                    )
                                }
                                if groupBookingEnvironment.isActiveGroupBooking {
                                    return groupBookingDates?.validateGroupBookingStayDates(
                                        checkInDate: checkInDate,
                                        checkOutDate: checkOutDate
                                    )
                                }
                                return nil
                            }
                        )
                    )
                case .roomsAndGuests:
                    AnyView(delegate.roomsAndGuestView(
                        isPetSelectable: property.additionalInformation.policyInformation?.petsAllowed ?? true,
                        roomsAndGuests: searchCriteriaEnvironment.searchCriteria.roomsAndGuests,
                        onApply: { newValue in
                            searchCriteriaEnvironment.searchCriteria.roomsAndGuests = newValue
                            searchSheetType = nil
                        }, onDismiss: { _ in
                            searchSheetType = nil
                        })).environment(\.searchEditingMode, searchEditingMode)
                case .specialRates:
                    AnyView(delegate.specialRateView(categories: searchCriteria.rateTypes.asNewRateCategory, onApply: {
                        let selectedCategories = $0
                        searchCriteria.rateTypes = selectedCategories.asLegacyCategory
                        searchCriteriaEnvironment.searchCriteria.rateCategories = selectedCategories
                        updateMbopOfferSelection(with: selectedCategories)
                        searchSheetType = nil
                    }))
                }
            }
        }
        .onChange(of: searchCriteriaEnvironment.searchCriteria) {
            let newCriteria = searchCriteriaEnvironment.searchCriteria
            searchCriteria.checkInDate = newCriteria.dates.checkIn
            searchCriteria.checkOutDate = newCriteria.dates.checkOut
            searchCriteria.roomsAndGuests = newCriteria.roomsAndGuests.asLegacyRoomsAndGuests
        }
        .oneTimeTask {
            isLoading = true
            defer { isLoading = false }
            let propertyId = state.currentProperty?.id ?? dataStore.propertyId
            guard !propertyId.isEmpty else {
                return
            }
            try? await dataStore.additionalPropertyInformation(propertyId: propertyId, categories: [.policies])
        }
    }

    private var searchBox: some View {
        HStack(alignment: .center, spacing: 0) {
            dateView
                .layoutPriority(1)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            VerticalDivider()
            roomGuestsAndPetView
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .frame(maxWidth: .infinity, minHeight: 53, maxHeight: 53)
        .border(
            color: colorTheme.borderColor.borderDefault.colorValue,
            borderStyle: .borderStyleSolid,
            borderWidth: .borderWidthThin,
            borderRadius: .borderRadiusLarge
        )
    }

    @ViewBuilder
    private var dateView: some View {
        Button {
            if let message = groupBookingDates?.groupBookingCalendarSelectionBlockedMessage {
                snackbar.show(message: message, style: .error, actions: [.dismiss])
                return
            }
            searchSheetType = .checkInCheckOutDates
        } label: {
            if let checkIn = searchCriteria.checkInDate,
               let checkOut = searchCriteria.checkOutDate {
                HStack(alignment: .center, spacing: .space.small) {
                    Image(icon: .hospitality(type: .calendar))
                        .resizable()
                        .frame(width: 16, height: 16)
                    HStack(spacing: 0) {
                        Text(checkIn, formatter: localizedMonthAndDayFormatter)
                            .textStyle(.bodySmall)
                        Text(.to)
                            .textStyle(.bodySmall)
                        Text(checkOut, formatter: localizedMonthAndDayFormatter)
                            .textStyle(.bodySmall)
                    }
                    .offset(y: -1)
                    .fixedSize(horizontal: true, vertical: false)
                    Spacer()
                }
                .foregroundStyle(.theme.text.default)
                .padding(.horizontal, .space.large)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
            }
        }
        .trackInteractionAnalytics(for: .onTap) {
            BookingAnalytics.OnePageRoomList.datesCTA
        }
    }

    private var localizedMonthAndDayFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.dateFormat = "M月d日"
        return formatter
    }

    private var roomGuestsAndPetView: some View {
        Button {
            searchSheetType = .roomsAndGuests
        } label: {
            HStack(alignment: .center, spacing: .space.small) {
                Image(icon: .system(type: .sign_in))
                    .resizable()
                    .frame(width: 16, height: 16)
                Text(roomsGuestsPetDescription)
                    .textStyle(.bodySmall)
                    .lineLimit(1)
                    .offset(y: -1)
                Spacer(minLength: 0)
            }
            .foregroundStyle(.theme.text.default)
            .padding(.leading, .space.large)
            .padding(.trailing, 12)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        }
        .trackInteractionAnalytics(for: .onTap) {
            BookingAnalytics.OnePageRoomList.guestsCTA
        }
    }

    private var roomsGuestsPetDescription: String {
        let roomsAndGuests = searchCriteria.roomsAndGuests
        let totalRooms: String = LocalizedStringResource.totalRooms(roomsAndGuests.roomsCount).toString()
        let totalGuestsCount = roomsAndGuests.adultsCount + roomsAndGuests.childrenCount
        let totalGuests: String = LocalizedStringResource.totalGuests(totalGuestsCount).toString()
        let pet: String = LocalizedStringResource.pet.toString()
        var texts: [String] = [totalRooms, totalGuests]
        if roomsAndGuests.hasPets {
            texts.append(pet)
        }
        return texts.joined(separator: .localizedComma)
    }

    private func updateMbopOfferSelection(with categories: [CommonData.Rate.Category]) {
        guard let offerClusterCode = mbopInfoEnvironment.mbopInfo?.clusterCode else { return }

        let isOfferSelected = categories.contains { category in
            guard case let .cluster(value, _) = category else { return false }
            return value.caseInsensitiveCompare(offerClusterCode) == .orderedSame
        }
        if !isOfferSelected {
            mbopInfoEnvironment.offer = nil
        }
        filterModel.setOfferScope(
            isOfferSelected ? .validOffers : .allRooms,
            offerClusterCode: isOfferSelected ? offerClusterCode.lowercased() : ""
        )
    }
}

extension OnePageRoomListSearchView {
    struct FiltersView: View {
        @Environment(DataStore.self) var dataStore
        @Environment(\.analytics) var analytics
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment

        @State var isPresentRoomType = false
        @State var isPresentSpecialRates = false
        @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true
        
        @Bindable var filterModel: RoomListFilterModel
        @Binding var searchSheetType: SearchSheetType?

        var searchCriteria: SearchCriteria

        var offerClusterCode: String {
            mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
        }

        var isRoomTypeVisible: Bool {
            if let rooms = filterModel.rooms, rooms.isEmpty && filterModel.filteredRoomTypeItemsCount == 0 {
                filterModel.initializeRoomSections(
                    with: dataStore.rooms,
                    offerClusterCode: offerClusterCode
                )
            }
            return filterModel.isRoomTypeVisible
        }

        @ViewBuilder
        var roomTypefilterChipView: some View {
            if (!dataStore.rooms.isEmpty || !filterModel.allRooms.isEmpty) && isRoomTypeVisible {
                if filterModel.filteredRoomTypeItemsCount > 0 {
                    FilterChip(
                        .roomType,
                        type: .dropdown,
                        state: .applied(number: filterModel.filteredRoomTypeItemsCount),
                        toggle: $isPresentRoomType
                    )
                } else {
                    FilterChip(.roomType, type: .dropdown, toggle: $isPresentRoomType)
                }
            }
        }

        @ViewBuilder
        var roomTypeFilterView: some View {
            let sections: [RoomTypeSection] = filterModel.chosenRoomTypeFilters.isEmpty
                ? filterModel.roomTypeSections
                : filterModel.chosenRoomTypeFilters
            let filterModel: RoomTypeFilterModel = .init(sections: sections)

            RoomTypeFilterView(isRoomTypeActive: $isPresentRoomType, filterModel: filterModel) { roomTypeFilters in
                self.filterModel.filterRooms(
                    roomTypeFilters,
                    offerClusterCode: offerClusterCode
                )
            }
        }

        @ViewBuilder
        var pointsChip: some View {
            FilterChip(
                .points,
                state: isEnablePoints.wrappedValue ? .active : .inActive,
                toggle: isEnablePoints
            )
        }
        
        @ViewBuilder
        var taxesAndFeesChip: some View {
            FilterChip(
                .includeTaxesFees,
                state: isIncludeTaxAndFees ? .active : .inActive,
                toggle: $isIncludeTaxAndFees
            )
            .trackFirstInteractionAnalytics(
                for: .onTap,
                event: BookingAnalytics.OnePageRoomList.includeTaxesAndFeesCTA
            )
        }

        var isEnablePoints: Binding<Bool> {
            Binding {
                searchCriteria.isSearchingWithPoints
            } set: { flag in
                if var rateTypeForPoints = searchCriteria.rateTypes.first(where: { $0.category == .points }) {
                    searchCriteria.rateTypes.remove(rateTypeForPoints)
                    rateTypeForPoints.isSelected = flag
                    searchCriteria.rateTypes.insert(rateTypeForPoints)
                } else if flag {
                    searchCriteria.rateTypes.insert(RateTypeData(category: .points, isSelected: true))
                }
                analytics.track(event: BookingAnalytics.OnePageRoomList.usePointsCTA(isChecked: flag))
            }
        }

        var hasSpecialRate: Bool {
            searchCriteria.hasSpecialRateFilter
        }

        var body: some View {
            ScrollView(.horizontal) {
                HStack(spacing: .space.medium) {
                    roomTypefilterChipView
                        .trackInteractionAnalytics(for: .onTap) {
                            BookingAnalytics.OnePageRoomList.roomTypeCTA
                        }

                    pointsChip

                    FilterChip(
                        .specialRates,
                        type: .dropdown,
                        state: hasSpecialRate ? .active : .inActive,
                        toggle: $isPresentSpecialRates
                    )
                    .trackInteractionAnalytics(for: .onTap) {
                        BookingAnalytics.OnePageRoomList.specialRateCTA
                    }

                    taxesAndFeesChip
                }
            }
            .scrollIndicators(.hidden)
            .contentMargins(.horizontal, .spaceRole.cardMarginDefault, for: .scrollContent)
            .onChange(of: isPresentSpecialRates) { oldValue, newValue in
                if newValue != oldValue {
                    searchSheetType = .specialRates
                }
            }
            .onChange(of: dataStore.rooms, { _, newValue in
                filterModel.initializeRoomSections(
                    with: newValue,
                    isLoading: dataStore.isLoadingRooms ?? true,
                    offerClusterCode: offerClusterCode
                )
                if isRoomTypeVisible && !filterModel.chosenRoomTypeFilters.isEmpty {
                    filterModel.filterRooms(
                        filterModel.chosenRoomTypeFilters,
                        offerClusterCode: offerClusterCode
                    )
                }
            })
            .sheet(isPresented: $isPresentRoomType) {
                NavigationStack {
                    roomTypeFilterView
                }
            }
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    @Previewable @State var searchSheetType: SearchSheetType?

    OnePageRoomListSearchView(
        filterModel: .init(),
        searchCriteria: .init(),
        searchSheetType: $searchSheetType
    )
    .previewLocale()
    .previewFontLoading()
    .environment(dataStore)
    .environment(state)
}
