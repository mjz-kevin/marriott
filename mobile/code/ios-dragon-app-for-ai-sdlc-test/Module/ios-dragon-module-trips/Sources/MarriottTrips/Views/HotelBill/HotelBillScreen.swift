//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/14.
//

import SwiftUI
import CommonUI

struct HotelBillScreen: View {
    @Environment(DataStore.self) private var dataStore
    @Environment(Trip.self) private var trip
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) private var brandColor
//    @Environment(\.navControl) var navControl
    
    @State private var scrollOffset: CGFloat = 0
    
    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                Group {
//                    hotelInformationView
                    HorizontalDivider()
                        .padding(.vertical, .space.large)
                    
                    GuestInformationView()
                    
                    SpaceToken.spaceXXLarge.spacerView()
                    ChargeContentView()
                }
                .padding(.horizontal, SpaceToken.appMargin.size)
                
                SpaceToken.spaceXLarge.spacerView()
                BillCommentsView()
            }
        }
        .onScrollOffsetChange { scrollOffset = $0 }
        .collapsibleHeader(
            navigationTitle: "Title",
            scrollOffset: $scrollOffset,
            titleContent: { _, displayMode in
//                headerView
            },
            pinnedContent: {
                EmptyView()
            },
            toolbarTrailingContent: {
                Button {
                    //TODO: implement share, what do we share here?
                } label: {
                    Image(icon: .system(type: .share_ios))
                        .foregroundStyle(theme.iconColor.iconDefault.colorValue)
                }
            }
        )
        .background(.theme.background.content)
    }
    
//    var headerView: some View {
//        HStack {
//            VStack(alignment: .leading, space: .spaceMedium) {
//                Text(trip.property.name?.uppercased() ?? "")
//                    .textStyle(.overline)
//                    .foregroundStyle(.theme.text.alternate)
//                Text(Localizable.hotelBillTitle)
//                    .textStyle(.titleSmall)
//                    .foregroundStyle(.theme.text.default)
//            }
//            .padding(.bottom, .space.xLarge)
//            Spacer()
//        }
//        .padding(.leading, .space.xLarge)
//    }
    
//    var hotelInformationView: some View {
//        VStack(alignment: .leading, spacing: .space.large) {
//            Text(Localizable.hotelBillTitle)
//                .textCase(.uppercase)
//                .textStyle(.overline)
//                .foregroundStyle(.theme.text.alternate)
//            
//            if let contactData = trip.property.address {
//                VStack(alignment: .leading, space: .spaceMedium) {
//                    HStack {
//                        VStack(alignment: .leading) {
//                            Text(contactData.address)
//                            Text("\(contactData.city), \(contactData.stateProvince) \(contactData.postalCode)")
//                            Text(contactData.country)
//                        }
//                        .textStyle(.subtitleMedium)
//                        
//                        Spacer()
//                        
//                        Button {
//                            // dataStore.openMapsFor(trip: trip)
//                        } label: {
//                            Image(icon: .hospitality(type: .directions))
//                        }
//                        .foregroundStyle(.theme.text.default)
//                    }
//                    
//                    if let phoneNumber = trip.property?.contact?.phones.first {
//                        Text(phoneNumber)
//                            .foregroundColor(brandColor?.category(.brandTextLink))
//                            .textStyle(.subtitleMedium)
//                            .onTapGesture {
//                                if let url =  URL(string: "tel://\(phoneNumber)"), UIApplication.shared.canOpenURL(url) {
//                                    UIApplication.shared.open(url)
//                                }
//                            }
//                    }
//                }
//            }
//        }
//    }
}

extension HotelBillScreen {
    struct Localizable {
        
        static var hotelBillTitle: LocalizedStringResource {
            return .init(
                "hotel_bill_title",
                defaultValue: "Hotel Bill",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hotel Bill title"
            )
        }
        
        static var addressLabel: LocalizedStringResource {
            return .init(
                "address_label",
                defaultValue: "Address",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Address label"
            )
        }
        
        static var guestInformationLabel: LocalizedStringResource {
            return .init(
                "guest_information_label",
                defaultValue: "guest information",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Guest Information label"
            )
        }
        
        static var checkInLabel: LocalizedStringResource {
            return .init(
                "check_in_label",
                defaultValue: "check in",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check in label"
            )
        }
        
        static var checkOutLabel: LocalizedStringResource {
            return .init(
                "check_out_label",
                defaultValue: "check out",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check out label"
            )
        }
        
        static var roomNumberLabel: LocalizedStringResource {
            return .init(
                "room_number_label",
                defaultValue: "room No.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Room number label"
            )
        }
        
        static var guestNumberLabel: LocalizedStringResource {
            return .init(
                "guest_number_label",
                defaultValue: "guest No.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Guest number label"
            )
        }
        
        static var memberNumberLabel: LocalizedStringResource {
            return .init(
                "member_number_label",
                defaultValue: "member No.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Member number label"
            )
        }
        
        static var groupNumberLabel: LocalizedStringResource {
            return .init(
                "group_number_label",
                defaultValue: "group No.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Group number label"
            )
        }
        
        static var chargesHeader: LocalizedStringResource {
            return .init(
                "charges_header",
                defaultValue: "Charges",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Charges header"
            )
        }
        
        static var creditsHeader: LocalizedStringResource {
            return .init(
                "credits_header",
                defaultValue: "Credits",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Credits header"
            )
        }
        
        static var descriptionLabel: LocalizedStringResource {
            return .init(
                "description_label",
                defaultValue: "Description",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Description label"
            )
        }
        
        static var totalChargesText: LocalizedStringResource {
            return .init(
                "total_charges_text",
                defaultValue: "Total Charges",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Total Charges text"
            )
        }
        
        static var totalBalanceText: LocalizedStringResource {
            return .init(
                "total_balance_text",
                defaultValue: "Total Balance",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Total Balance text"
            )
        }
        
        static var authenticityTitle: LocalizedStringResource {
            return .init(
                "authenticity_title",
                defaultValue: "Authenticity of Hotel Bills",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Authenticity of Hotel Bills title"
            )
        }
        
        static var authenticityBody: LocalizedStringResource {
            return .init(
                "authenticity_Body",
                defaultValue: "Marriott retains official records of all charges and credits to your account and will honor only these records.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Authenticity of Hotel Bills body"
            )
        }
        
        static var privacyTitle: LocalizedStringResource {
            return .init(
                "privacy_title",
                defaultValue: "Privacy",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy title"
            )
        }
        
        static func privacyBody(statement: String) -> LocalizedStringResource {
            return .init(
                "privacy_body",
                defaultValue: "Your privacy is important to us. For full details please view our \(statement).",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy title"
            )
        }
        
        static var privacyStatement: LocalizedStringResource {
            return .init(
                "privacy_statement_text",
                defaultValue: "Privacy Statement",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Statement text"
            )
        }
        
        static var creditsTitle: LocalizedStringResource {
            return .init(
                "credits_title",
                defaultValue: "Credit of Marriott Bonvoy Points",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Credits title"
            )
        }
        
        static var creditsBody: LocalizedStringResource {
            return .init(
                "credits_body",
                defaultValue: "After a stay, it may take up to 7 days for Marriott Bonvoy points to be credited to your account.",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Credits body"
            )
        }
        
        static var questionsHeadline: LocalizedStringResource {
            return .init(
                "questions_headline",
                defaultValue: "Questions About Your Bill?",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Questions Headline"
            )
        }
        
        static func questionsSecondaryText(phoneNumber: String) -> LocalizedStringResource {
            return .init(
                "questions_secondary_text",
                defaultValue: "Please contact your hotel directly at \(phoneNumber)",
                table: "Hotel Bill",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Questions secondary text"
            )
        }
    }
}
#Preview {
    NavigationStack {
        HotelBillScreen()
            .previewFontLoading()
            .environment(DataStore.mockStore())
            .environment(TripBuilder.checkedOut)
            .environment(\.hotelBrand, .cityExpress)
    }
}
