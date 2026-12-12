import Testing
@testable import MarriottSearch

@Test func example() async throws {
    // Write your test here and use APIs like `#expect(...)` to check expected conditions.
}

@Test func filterSheetKeepsCurrentTabUntilNextSectionStarts() {
    typealias Section = SearchResults.FilterSheet.Section

    #expect(Section.allCases == [.displayPreference, .amenities, .brands])

    #expect(
        SearchResults.FilterSheet.selectedSection(minY: [:]) == .displayPreference
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: 120,
                .amenities: 800,
                .brands: 1600
            ]
        ) == .displayPreference
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -180,
                .amenities: 90,
                .brands: 920
            ]
        ) == .displayPreference
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -420,
                .amenities: 8,
                .brands: 640
            ]
        ) == .amenities
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -900,
                .amenities: -360,
                .brands: 12
            ]
        ) == .brands
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -200,
                .amenities: 32,
                .brands: 700
            ]
        ) == .amenities
    )

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -200,
                .amenities: 33,
                .brands: 700
            ]
        ) == .displayPreference
    )
}

@Test func filterSheetTabTapIgnoresIntermediateSectionsUntilTargetArrives() {
    typealias Section = SearchResults.FilterSheet.Section

    let passingAmenities = SearchResults.FilterSheet.selectionAfterGeometryUpdate(
        selectedTab: .brands,
        programmaticTarget: .brands,
        minY: [
            .displayPreference: -420,
            .amenities: 8,
            .brands: 640
        ]
    )
    #expect(passingAmenities.selectedTab == .brands)
    #expect(passingAmenities.programmaticTarget == .brands)

    let arrivedAtBrands = SearchResults.FilterSheet.selectionAfterGeometryUpdate(
        selectedTab: .brands,
        programmaticTarget: .brands,
        minY: [
            .displayPreference: -900,
            .amenities: -360,
            .brands: 12
        ]
    )
    #expect(arrivedAtBrands.selectedTab == .brands)
    #expect(arrivedAtBrands.programmaticTarget == nil)

    let followUserScroll = SearchResults.FilterSheet.selectionAfterGeometryUpdate(
        selectedTab: .displayPreference,
        programmaticTarget: nil,
        minY: [
            .displayPreference: -420,
            .amenities: 8,
            .brands: 640
        ]
    )
    #expect(followUserScroll.selectedTab == .amenities)
    #expect(followUserScroll.programmaticTarget == nil)
}

@Test func filterSheetSectionSelectionAccountsForPinnedTabHeight() {
    typealias Section = SearchResults.FilterSheet.Section

    #expect(
        SearchResults.FilterSheet.selectedSection(
            minY: [
                .displayPreference: -420,
                .amenities: 96,
                .brands: 640
            ],
            threshold: 104
        ) == .amenities
    )

    let arrivedAtAmenities = SearchResults.FilterSheet.selectionAfterGeometryUpdate(
        selectedTab: .amenities,
        programmaticTarget: .amenities,
        minY: [
            .displayPreference: -420,
            .amenities: 96,
            .brands: 640
        ],
        threshold: 104
    )
    #expect(arrivedAtAmenities.selectedTab == .amenities)
    #expect(arrivedAtAmenities.programmaticTarget == nil)
}

@Test func filterSheetScrollDestinationPlacesSectionBelowPinnedTabs() {
    #expect(
        SearchResults.FilterSheet.scrollDestination(
            currentOffset: 240,
            targetMinY: 480,
            pinnedHeaderHeight: 56
        ) == 664
    )

    #expect(
        SearchResults.FilterSheet.scrollDestination(
            currentOffset: 120,
            targetMinY: -300,
            pinnedHeaderHeight: 56
        ) == 0
    )
}
