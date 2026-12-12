//
//  BookingAnalytics+OnePageRoomList.swift
//  MarriottBooking
//

import Common

private extension AnalyticsIdentifier {
    static let AAnalyticsTaxesAndFeesToggle: Self = "mhr.taxesAndFeesToggle"
}

extension BookingAnalytics {
    enum OnePageRoomList: AnalyticsEvent {
        case screenViewed
        case hotelDetailsCTA
        case datesCTA
        case guestsCTA
        case roomTypeCTA
        case usePointsCTA(isChecked: Bool)
        case specialRateCTA
        case includeTaxesAndFeesCTA
        case includeTaxesAndFeesFinalState(isEnabled: Bool)
        case enterRoomGalleryCTA
        case viewRoomDetailsCTA
        case expandRateListCTA
        case collapseRateListCTA
        case expandMoreRatesCTA
        case viewRateDetailsCTA
        case bookCTA
        case backToTopCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .hotelDetailsCTA, .datesCTA, .guestsCTA, .roomTypeCTA, .usePointsCTA, .specialRateCTA,
                 .enterRoomGalleryCTA, .viewRoomDetailsCTA, .expandRateListCTA, .collapseRateListCTA,
                 .expandMoreRatesCTA, .viewRateDetailsCTA, .bookCTA, .backToTopCTA:
                .action("link_click")
            case .includeTaxesAndFeesCTA, .includeTaxesAndFeesFinalState: .action(nil)
            }
        }

        var pageName: String {
            Self.pageName
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .hotelDetailsCTA:
                linkClickProperties(linkDescription: "Hotel Details Viewed")
            case .datesCTA:
                linkClickProperties(linkDescription: "Date Selector Opened")
            case .guestsCTA:
                linkClickProperties(linkDescription: "Rooms and Guest Menu Opened")
            case .roomTypeCTA:
                linkClickProperties(linkDescription: "Filter Menu Opened")
            case .usePointsCTA(let isChecked):
                linkClickProperties(
                    linkDescription: isChecked ? "Use Points Checked" : "Use Points Unchecked"
                )
            case .specialRateCTA:
                linkClickProperties(linkDescription: "Special Rates Input Opened")
            case .enterRoomGalleryCTA:
                linkClickProperties(linkDescription: "Enter Room Gallery")
            case .viewRoomDetailsCTA:
                linkClickProperties(linkDescription: "View Room Details")
            case .expandRateListCTA:
                linkClickProperties(linkDescription: "Expand Rate List")
            case .collapseRateListCTA:
                linkClickProperties(linkDescription: "Collapse Rate List")
            case .expandMoreRatesCTA:
                linkClickProperties(linkDescription: "Expand More Rates")
            case .viewRateDetailsCTA:
                linkClickProperties(linkDescription: "View Rate Details")
            case .bookCTA:
                linkClickProperties(linkDescription: "Book")
            case .backToTopCTA:
                linkClickProperties(linkDescription: "Back to Top")
            case .includeTaxesAndFeesCTA:
                [
                    .AAnalyticsToggleInteraction: 1,
                    .AAnalyticsToggleType: "Taxes and Fees",
                ]
            case .includeTaxesAndFeesFinalState(let isEnabled):
                [
                    .AAnalyticsTaxesAndFeesToggle: isEnabled ? "Enabled" : "Disabled",
                    .AAnalyticsToggleFinalState: 1,
                ]
            }
        }

        private static let pageName = "Booking Path|Room and Rate List"

        private func linkClickProperties(linkDescription: String) -> [AnalyticsIdentifier: any Codable] {
            [
                .AAnalyticsLinkClicks: 1,
                .AAnalyticsUri: "\(Self.pageName):loc=Body:linkDescription=\(linkDescription)",
            ]
        }
    }
}
