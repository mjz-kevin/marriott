//
//  SearchResultsListCard.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import SwiftUI
import Common
import CommonUI
import CommonData
import SwiftData
import Observation

extension SearchResults.ListView {
    struct ListCard: View {
        let item: SearchResults.Item
        @Query var properties: [Property]
        var property: Property? {
            properties.first
        }
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) private var searchCriteriaEnvironment: SearchCriteriaEnvironment?
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(SearchResults.ViewModel.self) var viewModel
        @Environment(\.navControl) var navControl
        @Environment(\.analytics) var tracker
        
        @State var isViewedRecently: Bool = false
        @State var specialRate: LocalizedStringResource?
        
        var isGroupBooking: Bool {
            item.groupBookingContext != nil
        }
        
        var tag: LocalizedStringResource? {
            if property?.isNewProperty ?? false {
                return LocalizedStringResource.searchResultsNewOpening
            } else if isViewedRecently {
                return LocalizedStringResource.recentlyViewed
            } else {
                return nil
            }
        }
        
        var offer: Offer? {
            mbopInfoEnvironment.offer
        }

        init(item: SearchResults.Item) {
            self.item = item
            let propertyId: String = item.propertyId
            let predicate = #Predicate<Property> { property in
                property.id == propertyId
            }
            _properties = Query(filter: predicate)
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: 0) {
                imageView
                mainView
            }
            .background(.theme.background.card)
            .taskOnChange(of: item, initial: true) { oldValue, newValue in
                isViewedRecently = searchEnvironment.recentViewedStore.containsProperty(id: newValue.propertyId)
                if let searchCriteriaEnvironment {
                    specialRate = getSpecialRateText(
                        allCashRate: newValue.lowestRates.allAvailableCashRate,
                        searchCriteria: searchCriteriaEnvironment.searchCriteria
                    )
                } else {
                    specialRate = nil
                }
                guard let property, property.isNeedFetchMedia else {
                    return
                }
                try? await sharedEnvironment.propertyStore.fetchBasicInfo(for: item.propertyId)
            }
            .taskOnChange(of: searchEnvironment.recentViewedStore.properties.map(\.id), initial: true) { oldValue, newValue in
                isViewedRecently = newValue.contains(item.propertyId)
            }
        }
        
        var imageURLs: [String?] {
            if let media = property?.media {
                var gallery = media.gallery
                gallery[.preferred] = media.primary
                return gallery
                    .sorted(using: SortDescriptor(\.key.sortPriority))
                    .flatMap(\.value).map(\.path)
            } else {
                return []
            }
        }
        
        @ViewBuilder
        var imageView: some View {
            HeroCarousel(marriottImageURLs: imageURLs, scrollBehavior: .finite)
            .aspectRatio(375.0 / 196.0, contentMode: .fit)
            .frame(maxWidth: .infinity)
            .overlay(alignment: .topLeading) {
                if let tag {
                    OverlayTagView(text: tag, isFullCornerRadius: true)
                        .padding(.space.large)
                }
            }
            .overlay(alignment: .bottomLeading) {
                if let property = property,
                   let brandCode = property.brand?.id {
                    BrandLogoImage(
                        brandCode: brandCode,
                        propertyCode: property.id,
                        layout: .threeByTwo,
                        alignment: .bottomLeading,
                        renderingMode: .template(AnyShapeStyle(.white))
                    )
                    .frame(width: 104)
                    .padding(.space.large)
                }
            }
            .contentShape(.rect)
            .onTapGesture {
                openPropertyDetail()
                if let tag {
                    tracker.track(event: SearchAnalytics.ListAndMap.propertyImageCTA(ribbonType: tag.toString()))
                }
            }
        }
        
        var targetRateStatus: Rate.Status {
            if searchCriteriaEnvironment == nil {
                if item.lowestRates.contains(where: { [.availableForSale, .success].contains($0.status) }) {
                    return .availableForSale
                }
                return .soldOut
            }

            guard let searchCriteriaEnvironment else {
                return .soldOut
            }

            if let targetRate = item.lowestRates.targetRate(isUsePoints: searchCriteriaEnvironment.searchCriteria.isUsePoints),
               let property,
               let openingDate = property.openingDate?.parsedDate,
               let isBookable = property.isBookable {
                // Ignore status code, shadow same logic as global iOS
                if searchCriteriaEnvironment.searchCriteria.dates.checkIn.compare(openingDate) == .orderedAscending {
                    return .openingSoon
                } else if !isBookable {
                    return .callToBook
                } else if [
                    .success,
                    .availableForSale,
                    .maxOccupancy,
                    .closedDueToMaxOcc,
                    .unavailable,
                    .notAvailable
                ].contains(targetRate.status) {
                    return targetRate.status
                }
            }
            return .soldOut
        }

        private var isDateFlexible: Bool {
            searchCriteriaEnvironment?.searchCriteria.dates.isFlexible ?? false
        }

        private var includeTaxAndFees: Bool {
            if isGroupBooking { return false }
            return searchCriteriaEnvironment?.searchCriteria.includeTaxAndFees ?? false
        }
        
        @ViewBuilder
        var mainView: some View {
            VStack(alignment: .leading, spacing: .space.medium) {
                propertyInfoView
                rateInfoView
                bookingEndDateNoteView
            }
            .foregroundStyle(.theme.text.alternate)
            .padding(.space.large)
            .contentShape(.rect)
            .onTapGesture {
                onClickPrice()
            }
        }

        @ViewBuilder
        var bookingEndDateNoteView: some View {
            if isGroupBooking,
               let bookingEndDateNoteText {
                Text(bookingEndDateNoteText)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .allowsHitTesting(false)
            }
        }

        private var bookingEndDateNoteText: String? {
            guard let bookingEndDate = item.bookingEndDate else { return nil }

            let calendarDayTimeZone: TimeZone = .gmt8
            let today = LocalDate(from: Date(), timeZone: calendarDayTimeZone)
            let bookingEndDay = LocalDate(from: bookingEndDate, timeZone: calendarDayTimeZone)
            guard today <= bookingEndDay else { return nil }

            let dateText = formatBookingEndDateComponent(bookingEndDay)
            return String(localized: .groupBookingBookingEndDate(dateText))
        }

        private func formatBookingEndDateComponent(_ day: LocalDate) -> String {
            let marriottDate: MarriottDate = .calendarDay(year: day.year, month: day.month, day: day.day)
            return (try? marriottDate.formatted(.chineseYearMonthDay, timeZone: .gmt8)) ?? ""
        }
        
        var propertyInfoView: some View {
            HStack(alignment: .top, spacing: .space.large) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    if let property = property,
                       let name = property.name,
                       let brandId = property.brand?.id {
                        VStack(alignment: .leading, spacing: .space.small) {
                            Group {
                                Text(name)
                                    .multilineTextAlignment(.leading)
                                    .fixedSize(horizontal: false, vertical: true)
                            }
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                            .allowsHitTesting(false)
                            
                            DividedHStack(spacing: .space.demiLarge) {
                                if let starRating = property.starRating, 0 < starRating {
                                    ratingView(starRating: starRating)
                                }
                                locationAnnotationView
                                if let brandTier = Brand(rawValue: brandId)?.tier {
                                    brandTierView(brandTier: brandTier)
                                }
                            } divider: {
                                divider
                            }
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                        }
                    } else {
                        VStack(alignment: .leading, spacing: .space.demiLarge) {
                            SkeletonText(length: .full)
                            SkeletonText(length: .full)
                        }
                        .allowsHitTesting(false)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(.rect)
                .onTapGesture {
                    openPropertyDetail()
                }
                
                switch targetRateStatus {
                case .availableForSale, .success:
                    VStack(alignment: .trailing, spacing: .space.small) {
                        RateView(
                            cash: item.lowestRates.allAvailableCashRate.lowestCash,
                            points: item.lowestRates.allAvailablePointsRate.lowestPoints,
                            isDateFlexible: isDateFlexible,
                            includeTaxAndFees: includeTaxAndFees
                        )
                        if isGroupBooking {
                            Text(.groupBookingTaxFeeNotIncluded)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .multilineTextAlignment(.trailing)
                        }
                    }
                    .layoutPriority(1)
                    .fixedSize(horizontal: true, vertical: true)
                    .allowsHitTesting(false)
                case .callToBook:
                    callToBookButton
                case .larFailed:
                    checkRoomsButton
                case .openingSoon, .soldOut, .unavailable, .notAvailable, .notBookable:
                    checkDatesButton
                case .closedDueToMaxOcc, .maxOccupancy:
                    editGuestsButton
                }
            }
        }
        
        @ViewBuilder
        func ratingView(starRating: Double) -> some View {
            RatingInfoView(
                rating: starRating,
                tooltipMessage: LocalizedStringResource.ratingInfoMessage
            )
        }
        
        @ViewBuilder
        var locationAnnotationView: some View {
            if mbopInfoEnvironment.mbopInfo != nil {
            } else if searchCriteriaEnvironment == nil {
                if let city = property?.contact?.address?.city {
                    HStack(spacing: .space.small) {
                        Image.icon(.hospitality(type: .location), size: .extraSmall)
                        Text(city)
                    }
                    .allowsHitTesting(false)
                }
            } else if case .properties = searchCriteriaEnvironment?.searchCriteria.searchFactor {
                if let city = property?.contact?.address?.city {
                    HStack(spacing: .space.small) {
                        Image.icon(.hospitality(type: .location), size: .extraSmall)
                        Text(city)
                    }
                    .allowsHitTesting(false)
                }
            } else {
                if let distance = item.distance {
                    var distanceString: String {
                        let measurement = Measurement(value: distance, unit: UnitLength.meters)
                        let converted = measurement.converted(to: .kilometers)
                        
                        let formatter = MeasurementFormatter()
                        formatter.unitOptions = .providedUnit
                        formatter.numberFormatter.maximumFractionDigits = 2
                        
                        return formatter.string(from: converted)
                    }
                    
                    HStack(spacing: .space.small) {
                        Image.icon(.hospitality(type: .location), size: .extraSmall)
                        Text(distanceString)
                    }
                    .allowsHitTesting(false)
                }
            }
        }
        
        @ViewBuilder
        func brandTierView(brandTier: BrandTier) -> some View {
            Text(brandTier.localizedName)
                .allowsHitTesting(false)
        }
        
        @ViewBuilder
        var rateInfoView: some View {
            Group {
                switch targetRateStatus {
                case.availableForSale, .success:
                    if searchCriteriaEnvironment == nil {
                        EmptyView()
                    } else {
                        VStack(alignment: .leading, spacing: .space.medium) {
                            if let title = mbopInfoEnvironment.mbopInfo?.title {
                                mbopRateText(title: title)
                            } else {
                                specialRatesText
                            }
                        }
                    }
                case .openingSoon:
                    openingSoonText
                case .soldOut:
                    soldOutText
                case .unavailable, .notAvailable:
                    unavaliableRateText
                case .closedDueToMaxOcc, .maxOccupancy:
                    maxOccupancyText
                default:
                    EmptyView()
                }
            }
            .textStyle(.bodyExtraSmall)
        }
        
        @ViewBuilder
        var openingSoonText: some View {
            if let openingDate = property?.openingDate?.parsedDate {
                Text(.searchResultsOpeningSoon(openingDate: openingDate.formatted(.dateTime.year().month())))
            }
        }
        
        @ViewBuilder
        var maxOccupancyText: some View {
            if let maxNumberInRooms = property?.maxNumberInRooms {
                Text(.searchResultsMaxGuestCount(count: maxNumberInRooms))
            }
        }
        
        var soldOutText: some View {
            Text(.searchResultsSoldOut)
        }
        
        var unavaliableRateText: some View {
            Text(.searchResultsRateUnavailable)
        }
        
        var callToBookButton: some View {
            PrimaryButton(.searchResultsCallToBook, type: .small) {
                if let phone = property?.contact?.phoneNumber {
                    if let url = URL(string: "tel://\(phone)") {
                        UIApplication.shared.open(url)
                    }
                }
            }
        }
        
        var checkDatesButton: some View {
            PrimaryButton(.searchResultsCheckDates, type: .small) {
                openCalendarSheet()
            }
        }
        
        var editGuestsButton: some View {
            PrimaryButton(.searchResultsEditGuests, type: .small) {
                guard let searchCriteriaEnvironment else { return }
                searchEnvironment.sheet = .roomsAndGuests(
                    roomsAndGuests: searchCriteriaEnvironment.searchCriteria.roomsAndGuests,
                    onApply: { result in
                        searchCriteriaEnvironment.searchCriteria.roomsAndGuests = result
                        searchEnvironment.sheet = nil
                    },
                    onDismiss: { _ in
                        searchEnvironment.sheet = nil
                    }
                )
            }
        }
        
        var checkRoomsButton: some View {
            PrimaryButton(.searchResultsCheckRooms, type: .small) {
                onClickPrice()
            }
        }
        
        @ViewBuilder
        func mbopRateText(title: String) -> some View {
            HStack(spacing: .space.small) {
                Image.icon(.hospitality(type: .tag), size: .small)
                    .foregroundStyle(.theme.icon.actionAlternate)
                Text(verbatim: title)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .multilineTextAlignment(.leading)
            }
            .allowsHitTesting(false)
        }
        
        @ViewBuilder
        var specialRatesText: some View {
            if let specialRate {
                Text(specialRate)
                    .foregroundStyle(.theme.text.alternate)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .multilineTextAlignment(.leading)
                    .allowsHitTesting(false)
            }
        }
        
        var divider: some View {
            VStack(spacing: 4) {
                ForEach(0..<3) { _ in
                    Circle()
                        .frame(width: 1, height: 1)
                }
            }
            .allowsHitTesting(false)
        }
        
        func openPropertyDetail() {
            if let property = property {
                searchEnvironment.selectedItem = item
                navControl.navigateToHotelDetail(propertyId: property.id)
                
                tracker.track(event: SearchAnalytics.ListAndMap.propertyImageOrInfoCTA)
            }
        }
        
        func onClickPrice() {
            if searchCriteriaEnvironment == nil {
                openRoomList()
            } else if searchCriteriaEnvironment?.searchCriteria.dates.isFlexible == true {
                openCalendarSheet()
            } else {
                openRoomList()
            }
            tracker.track(event: SearchAnalytics.ListAndMap.rateAreaCTA)
        }

        func openCalendarSheet() {
            guard let searchCriteriaEnvironment else {
                openRoomList()
                return
            }
            searchEnvironment.sheet = .calendar(
                propertyId: item.propertyId,
                onDatesSelected: { checkInDate, checkOutDate, _ in
                    if let message = offer?.dateValidation(checkInDate: checkInDate, checkOutDate: checkOutDate) {
                        return message
                    } else {
                        openRoomList()
                        return nil
                    }
                },
                searchCriteriaEnvironment: searchCriteriaEnvironment,
                offer: offer
            )
        }
        
        func openRoomList() {
            if let groupContext = item.groupBookingContext {
                navControl.push(
                    SearchDestination.groupBookingRoomList(
                        propertyId: item.propertyId,
                        context: groupContext
                    )
                )
            } else if let property = property {
                searchEnvironment.selectedItem = item
                navControl.push(SearchDestination.roomList(propertyId: property.id))
            }
        }
        
        /// Count selected special filters that match an available cash rates. (To align with RLM implementation)
        func getSpecialRateText(allCashRate: [Rate], searchCriteria: NewSearchCriteria) -> LocalizedStringResource? {
            let options = searchEnvironment.specialRateOptionsStore.options
            let selectedSpecials = searchCriteria.rateCategories.filter {
                $0 != .standard && $0 != .points
            }
            let matchingSpecials = selectedSpecials.filter { special in
                allCashRate.contains { $0.category == special }
            }

            switch matchingSpecials.count {
            case 0:
                return nil
            case 1:
                let special = matchingSpecials[0]
                if let desc = options.first(where: { $0.category == special })?.desc
                    ?? special.desc {
                    let displayName = desc
                        .replacingOccurrences(of: "(\(special.value ?? ""))", with: "")
                    return LocalizedStringResource.searchResultsCardSpecialRateAvailable(rate: displayName)
                }
                return nil
            default:
                let codeDesc = matchingSpecials.compactMap { special in
                    options.first(where: { $0.category == special })?.desc ?? special.desc
                }.first ?? ""
                return LocalizedStringResource.searchResultsCardSpecialRates(count: matchingSpecials.count)
            }
        }
    }
}
