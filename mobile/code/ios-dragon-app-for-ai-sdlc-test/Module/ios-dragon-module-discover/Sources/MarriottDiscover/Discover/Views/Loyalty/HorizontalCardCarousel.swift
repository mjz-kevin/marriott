//
//  HorizontalCardCarousel.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/5/6.
//

import SwiftUI
import Foundation
import SwiftData
import CommonUI
import CommonData

struct HorizontalCard {
    let code: String
    let tracking: LoyaltySubPageModel.Tracking?
}

struct HorizontalCardSection: NativeContentComponent {
    let type: NativeContent.ComponentType = .horizontalCard
    let header: ComponentHeader?
    var models: [HorizontalCard]
    let tracking: LoyaltySubPageModel.Tracking?
}

struct HorizontalCardCarousel: View {
    @Environment(SharedEnvironment.self) private var sharedEnvironment
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    let section: HorizontalCardSection
    @Binding private var isHidden: Bool
    @Query private var properties: [Property]
    @State private var isLoading: Bool = true
    @State private var pointsByPropertyId: [String: Int] = [:]

    private var propertyCodes: [String] {
        section.models.compactMap { model in
            model.code
                .trimmingCharacters(in: .whitespacesAndNewlines)
                .nilIfEmpty()
        }
    }

    private var displayCards: [HorizontalCardDisplayModel] {
        propertyCodes.compactMap { model(for: $0) }
    }

    private func model(for code: String) -> HorizontalCardDisplayModel? {
        guard let property = properties.first(where: { $0.id == code }) else { return nil }
        return HorizontalCardDisplayModel(
            property: property,
            pointsText: pointsText(for: property.id),
            tracking: section.models.first(where: { $0.code == code })?.tracking
        )
    }

    private func pointsText(for propertyId: String) -> String? {
        pointsByPropertyId[propertyId].map { "\($0.formatted(.number)) 积分 / 住宿" }
    }

    init(section: HorizontalCardSection, isHidden: Binding<Bool> = .constant(false)) {
        self.section = section
        self._isHidden = isHidden
        let codes = section.models.compactMap {
            $0.code.trimmingCharacters(in: .whitespacesAndNewlines).nilIfEmpty()
        }
        let predicate = #Predicate<Property> { property in
            codes.contains(property.id)
        }
        _properties = Query(filter: predicate)
    }

    private func carouselContent<Content: View>(
        count: Int,
        @ViewBuilder content: @escaping (Int) -> Content
    ) -> some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(0..<count, id: \.self) { index in
                content(index)
            }
        }
        .contentMargins(.horizontal, .space.xLarge, for: .scrollContent)
        .scrollClipDisabled()
        .padding(.horizontal, -.space.xLarge)
        .frame(height: 109)
    }

    private func carouselContent<Content: View>(
        items: [HorizontalCardDisplayModel],
        @ViewBuilder content: @escaping (Int, HorizontalCardDisplayModel) -> Content
    ) -> some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(Array(items.enumerated()),id: \.offset) { index, item in
                content(index, item)
            }
        }
        .contentMargins(.horizontal, .space.xLarge, for: .scrollContent)
        .scrollClipDisabled()
        .padding(.horizontal, -.space.xLarge)
        .frame(height: 109)
    }

    var body: some View {
        Group {
            if !displayCards.isEmpty {
                carouselContent(items: displayCards) { index, card in
                    HorizontalCardView(model: card) {
                        trackMerchandisingClick(index: index, card: card)
                    }
                    .trackMerchandisingLoad(tracking: card.tracking, position: index + 1)
                }
            } else if isLoading && !section.models.isEmpty {
                carouselContent(count: section.models.count) { _ in
                    HorizontalCardSkeletonView()
                }
            }
        }
        .task(id: propertyCodes) {
            await loadContent()
        }
    }

    private func loadContent() async {
        let codes = propertyCodes
        guard !propertyCodes.isEmpty else {
            isLoading = false
            pointsByPropertyId = [:]
            isHidden = true
            return
        }
        
        isLoading = true
        defer { isLoading = false }

        do {
            try await sharedEnvironment.propertyStore.fetchBasicInfo(for: Set(codes))
        } catch is CancellationError {
            return
        } catch { }
        isLoading = false

        let codesForLAR = Array(Set(displayCards.map(\.id)))
        guard !codesForLAR.isEmpty else {
            isHidden = true
            return
        }

        isHidden = false

        guard codesForLAR.contains(where: { pointsByPropertyId[$0] == nil }) else { return }

        pointsByPropertyId = [:]
        do {
            pointsByPropertyId = try await fetchPointsForNextMonday(codes: codesForLAR)
        } catch is CancellationError {
            return
        } catch {
            pointsByPropertyId = [:]
        }
    }
    
    private func trackMerchandisingClick(index: Int, card: HorizontalCardDisplayModel) {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: card.tracking?.lane,
            tracking: .init(
                analyticsName: card.tracking?.msg,
                analyticsCategory: card.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

private extension HorizontalCardCarousel {
    func fetchPointsForNextMonday(codes: [String]) async throws -> [String: Int] {
        let rateService = RateService(fetcher: sharedEnvironment.fetcher)
        let customerId = sharedEnvironment.loyaltyInfo?.altCustomerId
        let (checkIn, checkOut) = Self.nextMondayDateRange()
        let criteria = Self.searchCriteria(codes: codes, checkIn: checkIn, checkOut: checkOut)
        let rates = try await rateService.getLowestRates(for: customerId, searchCriteria: criteria)
        var result: [String: Int] = [:]
        Self.mergeLowestPoints(from: rates, into: &result)
        return result
    }

    static func nextMondayDateRange() -> (checkIn: Date, checkOut: Date) {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())
        let checkIn = calendar.nextDate(
            after: today,
            matching: DateComponents(weekday: 2),
            matchingPolicy: .nextTime
        ) ?? today
        let checkOut = calendar.date(byAdding: .day, value: 1, to: checkIn) ?? checkIn
        return (checkIn, checkOut)
    }

    static func searchCriteria(codes: [String], checkIn: Date, checkOut: Date) -> NewSearchCriteria {
        NewSearchCriteria(
            label: "",
            searchFactor: .properties(codes: codes),
            dates: .init(checkIn: checkIn, checkOut: checkOut),
            roomsAndGuests: .init(),
            rateCategories: [.points],
            sortOption: .lowestPrice,
            includeTaxAndFees: true,
            roomAvaliableHotelOnly: false,
            currency: "CNY"
        )
    }

    static func mergeLowestPoints(
        from rates: [SearchLowestRate],
        into lowestPointsByPropertyId: inout [String: Int]
    ) {
        for rate in rates {
            guard let points = lowestAvailablePoints(from: rate.rates) else { continue }
            lowestPointsByPropertyId[rate.propertyId] = min(
                lowestPointsByPropertyId[rate.propertyId] ?? points,
                points
            )
        }
    }

    static func lowestAvailablePoints(from rates: [Rate]) -> Int? {
        rates.compactMap { rate -> Int? in
            guard rate.category == .points,
                  rate.status.isAvaliable,
                  case .points(let points) = rate.mode else { return nil }
            return points.amount
        }
        .min()
    }
}

#Preview("Horizontal Card Carousel", traits: .discover) {
    HorizontalCardCarousel(
        section: .init(
            header: .init(title: "推荐兑换1", cta: nil, ctaUrl: nil, tracking: nil),
            models: [.init(code: "SHAJW", tracking: nil), .init(code: "MFMJW", tracking: nil), .init(code: "XIYMC", tracking: nil)],
            tracking: nil
        )
    )
    .padding(.horizontal, .space.xLarge)
}
