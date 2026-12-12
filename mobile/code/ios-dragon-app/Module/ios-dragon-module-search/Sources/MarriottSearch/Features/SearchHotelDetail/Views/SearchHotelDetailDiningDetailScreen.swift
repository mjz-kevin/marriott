//
//  DiningDetailsHomeView.swift
//  MarriottBooking
//
//  Created by John Suarez on 7/2/25.
//

import CommonData
import CommonUI
import SwiftUI
import Common

extension SearchHotelDetail {
    public struct DiningDetailScreen: View {
        @Environment(\.dismiss) private var dismiss
        @Environment(\.openURL) var openURL
        @Environment(\.deepLinkGenerator) var deepLinkGenerator
        
        @State private var scrollOffset: CGFloat = 0
        @State private var carouselState: CarouselState?
        @State private var showShareSheet: Bool = false
        
        let restaurant: Property.Restaurant

        public init(restaurant: Property.Restaurant) {
            self.restaurant = restaurant
        }

        public var body: some View {
            let primaryCtaLabel = optionalPrimaryCtaLabel
            let primaryCta = optionalPrimaryCta
            let imageUri = restaurant.images.first?.url ?? ""

            if imageUri.isEmpty {
                VStack(alignment: .leading) {
                    HStack {
                        HStack {
                            Button {
                                dismiss()
                            } label: {
                                Image.icon(.system(type: .arrow_back))
                                    .frame(width: 24, height: 24)
                            }
                            .buttonStyle(.plain)
                            Spacer()
    //                        Button {
    //                            showShareSheet = true
    //                        } label: {
    //                            Image.icon(.system(type: .share_ios))
    //                                .frame(width: 24, height: 24)
    //                        }
    //                        .buttonStyle(.plain)
                        }
                        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                    }
                    DiningDetailInfoView(
                        restaurant: restaurant,
                        primaryCtaLabel: primaryCtaLabel
                    )
                    .padding(.top, .space.demiXLarge)
                    .background(.theme.background.content)
                    Spacer()
                }
                .toolbarVisibility(.hidden, for: .navigationBar)
                .safeAreaPadding(.top)
                .frame(maxHeight: .infinity)
                .safeAreaInset(edge: .bottom) {
                    VStack {
                        if primaryCta != nil {
                            Divider()
                                .padding(.bottom, .space.large)
                            primaryCta
                        }
                    }
                    .background(.theme.background.content)
                }
                .background(.theme.background.content)
            } else {
                CardOverlayScrollView {
                    HeroView(imageUrls: imageUrls, scrollOffset: $scrollOffset, carouselState: $carouselState)
                } content: {
                    VStack(alignment: .leading) {
                        DiningDetailInfoView(
                            restaurant: restaurant,
                            primaryCtaLabel: primaryCtaLabel
                        )
                        .padding(.bottom, 312)
                        .background(.theme.background.content)
                    }
                    .padding(.top, .space.demiXLarge)
                    .background(.theme.background.content)
                } stickyHeader: {
                    HStack {
                        Button(action: {
                            dismiss()
                        }) {
                            Image(icon: .system(type: .arrow_back))
                        }
                        .buttonStyle(.plain)
                        Spacer()
                        Text(restaurant.name)
                            .textStyle(.subtitleMedium)
                        Spacer()
                    }
                    .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                    .padding(.bottom, .space.large)
                    .background(.theme.background.content)
                }
//                onScrollOffsetChanged: { offset in
//                    scrollOffset = min(0, offset)
//                }
                .safeAreaInset(edge: .bottom) {
                    VStack {
                        if primaryCta != nil {
                            Divider()
                                .padding(.bottom, .space.large)
                            primaryCta
                        }
                    }
                    .background(.theme.background.content)
                }
                .toolbarVisibility(.hidden, for: .navigationBar)
                .background(.theme.background.content)
            }
        }
        
        private var imageUrls: [String] {
            restaurant.images.compactMap( {
                $0.url
            })
        }

        private var optionalPrimaryCtaLabel: String? {
            switch true {
            case !(restaurant.reservationUrl?.isEmpty ?? true):
                "Make a Reservation"
            case !(restaurant.url?.isEmpty ?? true):
                "Visit Website"
            case !(restaurant.contactInformation?.numbers.isEmpty ?? true):
                "Call Restaurant"
            default:
                nil
            }
        }

        private var optionalPrimaryCta: AnyView? {
            switch optionalPrimaryCtaLabel {
            case "Make a Reservation":
                AnyView(
                    PrimaryButton(
                        .HotelDetail.makeReservation
                    ) {
                        if let urlString = restaurant.reservationUrl,
                            urlString.isEmpty == false,
                            let url = URL(string: urlString)
                        {
                            openURL(url)
                        }
                    }
                    .padding(.horizontal, .space.xLarge)
                    .padding(.bottom, .space.demiXLarge)
                )
            case "Visit Website":
                AnyView(
                    PrimaryButton(
                        .HotelDetail.visitWebsite
                    ) {
                        if let urlString = restaurant.url,
                            urlString.isEmpty == false,
                            let url = URL(string: urlString)
                        {
                            openURL(url)
                        }
                    }
                    .padding(.horizontal, .space.xLarge)
                    .padding(.bottom, .space.demiXLarge)
                )
            case "Call Restaurant":
                AnyView(
                    PrimaryButton(
                        .HotelDetail.callRestaurant
                    ) {
                        guard let contactInfo = restaurant.contactInformation,
                              let phone = contactInfo.numbers.first?.phoneNumber else {
                            return
                        }
                        var cleanPhone = phone.replacingOccurrences(
                            of: " ",
                            with: ""
                        )
                        cleanPhone = cleanPhone.replacingOccurrences(
                            of: ";",
                            with: ""
                        )
                        cleanPhone = cleanPhone.replacingOccurrences(
                            of: "ext=",
                            with: ";"
                        )
                        let phoneUrlString = "tel://\(cleanPhone)"

                        if let phoneUrl = URL(string: phoneUrlString),
                            UIApplication.shared.canOpenURL(phoneUrl)
                        {
                            UIApplication.shared.open(phoneUrl)
                        } else {
                            print("Unable to open: \(phoneUrlString)")
                            return
                        }
                    }
                    .padding(.horizontal, .space.xLarge)
                    .padding(.bottom, .space.demiXLarge)
                )
            default:
                nil
            }
        }
        
        struct HeroView: View {
            @Environment(\.safeAreaInsets) var safeAreaInsets
            @Environment(\.dismiss) var dismiss
            
            let imageUrls: [String]
            @Binding var scrollOffset: CGFloat
            @Binding var carouselState: CarouselState?
            
            var body: some View {
                HeroCarousel(marriottImageURLs: imageUrls, scrollBehavior: .finite)
                    .offset(y: scrollOffset / 2)
                    .ignoresSafeArea(edges: [.horizontal, .top])
                    .frame(maxWidth: .infinity, alignment: .center)
                    .aspectRatio(375 / 328, contentMode: .fill)
                    .environment(\.carouselIndicatorsDisabled, true)
                    .onPreferenceChange(CarouselStatePreferenceKey.self) { data in
                        carouselState = data
                    }
                    .overlay(alignment: .top)  {
                        HStack {
                            SquareButton(icon: .system(type: .arrow_back)) {
                                dismiss()
                            }
                            Spacer()
                        }
                        .safeAreaPadding(.top, safeAreaInsets.top)
                        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                    }
                    .overlay(alignment: .bottom) {
                        if let carouselState {
                            CarouselDotsIndicator(count: carouselState.count, selection: carouselState.index)
                                .offset(y: -40 + scrollOffset)
                        }
                    }
            }
        }
    }
}
