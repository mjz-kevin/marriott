//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/28.
//

import SwiftUI
import CommonUI

struct HotelBillUnavailableScreen: View {
    enum Reason {
        case hotelNotUploaded
        case noLongerAvailable
    }

    @State private var scrollOffset: CGFloat = 0

    let propertyName: String?
    let hotelContact: String
    let reason: Reason

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.demiLarge) {
                VStack(alignment: .leading, spacing: .space.demiLarge) {
                    Text(reasonText)
                        .textStyle(.bodyMedium)
                        .accessibilityIdentifier("reasonText")
                    hotelInformation
                    HorizontalDivider()
                }
                Text(Localizable.unavailableFooterText)
                    .textStyle(.bodyExtraSmall)
                    .accessibilityIdentifier("unavailableFooterText")
            }
            .foregroundStyle(.theme.text.default)
            .padding(.horizontal, .space.xLarge)
        }
        .scaffold(largeTitle: String(localized: HotelBillScreen.Localizable.hotelBillTitle))
        .background(.theme.background.content)
    }

    var hotelInformation: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            if let propertyName {
                Text(propertyName)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("propertyName")
            }

            Text(hotelContact)
                .textStyle(.subtitleMedium)
                .accessibilityIdentifier("hotelContact")
        }
    }

    var reasonText: LocalizedStringResource {
        switch reason {
        case .hotelNotUploaded:
                return Localizable.hotelNotUploaded
        case .noLongerAvailable:
                return Localizable.noLongerAvailable
        }
    }
}

extension HotelBillUnavailableScreen {
    struct Localizable {
        
        static var hotelNotUploaded: LocalizedStringResource {
            return .init(
                "hotel_bill_hotel_not_uploaded",
                defaultValue: "It seems the hotel hasn't uploaded your bill yet. Please contact the front desk for help:",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel Bill Hotel Not Uploaded"
            )
        }
        
        static var noLongerAvailable: LocalizedStringResource {
            return .init(
                "hotel_bill_hotel_no_longer_available",
                defaultValue: "Your bill is no longer available. Please contact the front desk for your bill.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel Bill Hotel No Longer Available"
            )
        }
        
        static var unavailableFooterText: LocalizedStringResource {
            return .init(
                "hotel_bill_unavailable_footer_text",
                defaultValue: "If you made your reservation through a different booking service, you will need to access your bill through them.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel Bill Unavailable Footer Text"
            )
        }
    }
}

#Preview {
    HotelBillUnavailableScreen(
        propertyName: "JW Marriott Hotel Beijing",
        hotelContact: "+1 (303) 463-6699",
        reason: .noLongerAvailable
    )
    .previewFontLoading()
}
