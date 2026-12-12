//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/19.
//

import SwiftUI
import SwiftData
import CommonUI
import CommonData

extension SearchResults.MapView.CardStack {
    struct Card: View {
        let item: SearchResults.Item
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchResults.ViewModel.self) var viewModel
        @Environment(\.navControl) private var navControl
        @Environment(\.analytics) var tracker
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        
        @Query var properties: [Property]
        var property: Property? {
            properties.first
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
            let shape = RoundedRectangle(cornerRadius: .borderRadius.large)
            VStack(alignment: .leading, spacing: 0) {
                imageView
                    .onTapGesture {
                        openHotelDetail()
                    }
                basicInfoView
                    .contentShape(.rect)
                    .onTapGesture {
                        onTapHotelInfo()
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        SearchAnalytics.ListAndMap.mapRateAreaCTA
                    }
            }
            .clipShape(shape)
            .background {
                shape
                    .fill(.theme.background.card)
                    .strokeBorder(.theme.border.card, lineWidth: 1)
            }
            .taskOnChange(of: item, initial: true) { _, _ in
                guard let property, property.isNeedFetchMedia else {
                    return
                }
                try? await sharedEnvironment.propertyStore.fetchBasicInfo(for: item.propertyId)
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
                .aspectRatio(311.0 / 116.0, contentMode: .fit)
                .frame(maxWidth: .infinity)
                .overlay(alignment: .bottomLeading) {
                    if let property,
                       let brandCode = property.brand?.id {
                        BrandLogoImage(
                            brandCode: brandCode,
                            propertyCode: property.id,
                            layout: .threeByTwo,
                            alignment: .bottomLeading,
                            renderingMode: .template(AnyShapeStyle(.white))
                        )
                        .frame(width: 81)
                        .padding(.space.large)
                    }
                }
        }
        
        var targetRateStatus: Rate.Status {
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
        
        var basicInfoView: some View {
            Group {
                if let property,
                   let name = property.name,
                   let brandId = property.brand?.id {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Group {
                            Text(name)
                                .lineLimit(1)
                                .multilineTextAlignment(.leading)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        Group {
                            switch targetRateStatus {
                            case.availableForSale, .success:
                                HStack(spacing: .space.demiLarge) {
                                    hotelShortInfoView
                                    Spacer()
                                    rateView
                                }
                            case .openingSoon:
                                openingSoonText
                            case .callToBook:
                                callToBookText
                            case .soldOut:
                                HStack(spacing: .space.demiLarge) {
                                    hotelShortInfoView
                                    Spacer()
                                    soldOutText
                                }
                            case .closedDueToMaxOcc, .maxOccupancy:
                                HStack(spacing: .space.demiLarge) {
                                    hotelShortInfoView
                                    Spacer()
                                    maxOccupancyText
                                }
                            case .larFailed, .unavailable, .notAvailable, .notBookable:
                                HStack(spacing: .space.demiLarge) {
                                    hotelShortInfoView
                                    Spacer()
                                    unavaliableRateText
                                }
                            }
                        }
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                    }
                } else {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        SkeletonText(length: .full)
                        HStack(spacing: .space.medium) {
                            SkeletonText(length: .full)
                            Spacer()
                            SkeletonText(length: .half, alignment: .trailing)
                        }
                    }
                }
            }
            .padding(.space.large)
            .contentShape(.rect)
        }
        
        @ViewBuilder
        var hotelShortInfoView: some View {
            if let property,
               let brandId = property.brand?.id {
                HStack(spacing: .space.demiLarge) {
                    if let starRating = property.starRating, 0 < starRating {
                        RatingInfoView(rating: starRating, tooltipMessage: .ratingInfoMessage)
                        divider
                    }
                    
                    if let brandTier = BrandLogo(code: brandId)?.tier {
                        Text(brandTier.localizedName)
                    }
                }
            }
        }
        
        var rateView: some View {
            RateView(
                cash: item.lowestRates.allAvailableCashRate.lowestCash,
                points: item.lowestRates.allAvailablePointsRate.lowestPoints,
                isDateFlexible: searchCriteriaEnvironment.searchCriteria.dates.isFlexible,
                includeTaxAndFees: searchCriteriaEnvironment.searchCriteria.includeTaxAndFees
            )
            .layoutPriority(1)
            .fixedSize(horizontal: true, vertical: true)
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
        
        var callToBookText: some View {
            Text(.searchResultsCallToBook)
        }
        
        var divider: some View {
            VStack(spacing: 4) {
                ForEach(0..<3) { _ in
                    Circle()
                        .frame(width: 1, height: 1)
                }
            }
        }
    }
}

private extension SearchResults.MapView.CardStack.Card {
    func openHotelDetail() {
        searchEnvironment.selectedItem = item
        navControl.navigateToHotelDetail(propertyId: item.propertyId)
        tracker.track(event: SearchAnalytics.ListAndMap.mapPropertyImageCTA)
    }
    
    func onTapHotelInfo() {
        switch targetRateStatus {
        case.availableForSale, .success:
            onClickPrice()
        case .larFailed:
            openRoomList()
        case .callToBook:
            callToBook()
        case .openingSoon, .soldOut, .unavailable, .notAvailable, .notBookable:
            editDates()
        case .closedDueToMaxOcc, .maxOccupancy:
            editGuestsAndRooms()
        }
    }
    
    func callToBook() {
        if let phone = property?.contact?.phoneNumber {
            if let url = URL(string: "tel://\(phone)") {
                UIApplication.shared.open(url)
            }
        }
    }
    
    func editGuestsAndRooms() {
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
    
    func editDates() {
        openCalendarSheet()
    }
    
    func onClickPrice() {
        if searchCriteriaEnvironment.searchCriteria.dates.isFlexible {
            openCalendarSheet()
        } else {
            openRoomList()
        }
    }
    
    func openCalendarSheet() {
        let offer = mbopInfoEnvironment.offer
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
        if let property = property {
            searchEnvironment.selectedItem = item
            navControl.push(SearchDestination.roomList(propertyId: property.id))
        }
    }
}
