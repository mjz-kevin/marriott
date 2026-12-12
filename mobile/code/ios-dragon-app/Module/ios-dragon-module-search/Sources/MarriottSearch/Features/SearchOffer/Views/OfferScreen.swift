//
//  OfferDetails.swift
//  MarriottShop
//
//  Created by John Suarez on 9/26/25.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchOffer {
    public struct Screen: View {
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.dismiss) private var dismiss
        @Environment(\.navControl) private var navControl
        @Environment(\.colorTheme) var colorTheme
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchDeepLinkEnvironment.self) var searchDeepLinkEnvironment: SearchDeepLinkEnvironment

        @State private var offer: Offer? = nil
        @State private var scrollOffset: CGFloat = 0
        @State private var offerTerms: String? = nil
        @State private var sheetType: SheetType? = nil
        @State private var safeAreaInsets: EdgeInsets = EdgeInsets()
        
        let offerId: String
        let property: Property?

        public init(
            offerId: String,
            property: Property?
        ) {
            self.offerId = offerId
            self.property = property
        }

        public var body: some View {
            CardOverlayScrollView(
                background: {
                    Group {
                        if let offer, let imageUrl = offer.imageUrl?.nilIfEmpty() {
                            offerImageView(imageUrl)
                        } else if offer != nil {
                            fallbackOfferImageView
                        } else {
                            loadingOfferImageView
                        }
                    }
                    .overlay(alignment: .topLeading) {
                        squareDismissButton()
                    }
                },
                content: {
                    VStack(alignment: .leading) {
                        if let offer {
                            DetailsInfoView(
                                offer: offer,
                                termsAction: { terms in self.offerTerms = terms }
                            )
                        } else {
                            offerSkeleton
                        }
                    }
                    .padding(.top, .space.demiXLarge)
                    .background(.theme.background.content)
                    .ignoresSafeArea(edges: .bottom)
                },
                stickyHeader: {
                    offerStickyHeader
                }
            )
            .safeAreaInset(edge: .bottom, spacing: 0) {
                if let offer {
                    VStack {
                        Divider()
                            .padding(.bottom, .space.large)
                        PrimaryButton(
                            primaryButtonTitle
                        ) {
                            updateSearchAndNavigate()
                        }
                        .padding(.horizontal, .space.xLarge)
                    }
                    .background(.theme.background.content)
                }
            }
            .toolbarVisibility(.hidden, for: .navigationBar)
            .background(.theme.background.content)
            .onGeometryChange(for: EdgeInsets.self, of: \.safeAreaInsets, action: { newValue in
                safeAreaInsets = newValue
            })
            .onAppear {
                Task {
                    let offerResult = try await searchEnvironment.offerService
                        .offerById(
                            offerId: offerId,
                            limit: 1,
                            isMediaFromDac: true
                        )
                    await MainActor.run {
                        offer = offerResult
                    }
                }
            }
            .sheet(isPresented: showTermsView) {
                if let terms = offerTerms {
                    offerTermsView(terms)
                }
            }
            .sheet(item: $sheetType) {
                switch $0 {
                case let .datesSelection(onCompletion: onCompletion):
                    CalendarDayRatePicker(
                        offer: offer,
                        calendarService: searchEnvironment.calendarService,
                        rateService: searchEnvironment.rateService,
                        onDatesSelected: onCompletion
                    )
                    .snackbarContainer()
                }
            }
        }
        
        private var primaryButtonTitle: LocalizedStringResource {
            guard let participatinProperties = offer?.participatinProperties else { return .OfferDetails.offerDetailCta }
            return participatinProperties.count == 1 || property != nil
            ? .OfferDetails.offerDetailCta
            : .OfferDetails.offerDetailCtaMultiple("\(participatinProperties.count)")
        }

        private var showTermsView: Binding<Bool> {
            Binding(
                get: { offerTerms?.nilIfEmpty() != nil },
                set: { if !$0 { offerTerms = nil } }
            )
        }

        private func updateSearchAndNavigate() {
            guard let offer else { return }
            
            if let property {
                sheetType = .datesSelection(onCompletion: { checkInDate, checkOutDate, _ in
                    if let message = offer.dateValidation(checkInDate: checkInDate, checkOutDate: checkOutDate) {
                        return message
                    } else {
                        if let clusterCode = offer.clusterCode {
                            searchCriteriaEnvironment.searchCriteria.rateCategories = [.standard, .cluster(value: clusterCode, desc: offer.title)]
                            mbopInfoEnvironment.offer = offer
                        }
                        navControl.push(SearchDestination.roomList(propertyId: property.id))
                        sheetType = nil
                        return nil
                    }
                })
                return
            }

            let today = Date()
            let stayStartDate = offer.stayStartDate < today ? today : offer.stayStartDate
            
            if offer.numProperties == 1 && offer.participatinProperties?.count ?? 0 > 0,
               let propertyId = offer.participatinProperties?.first?.id {
                // GotoRLM from Deeplink but only one property
                
                Task {
                    let property = try await sharedEnvironment.propertyStore.propertyOnMainContext(for: propertyId)
                    if let clusterCode = offer.clusterCode {
                        searchCriteriaEnvironment.searchCriteria.addRateCategory(.cluster(value: clusterCode))
                        mbopInfoEnvironment.offer = offer
                    }
                    
                    navControl.push(SearchDestination.roomList(propertyId: property.id))
                }
                return
            }
            
            sheetType = .datesSelection(
                onCompletion: {
                    if let message = offer.dateValidation(checkInDate: $0, checkOutDate: $1) {
                        return message
                    } else {
                        if let propertyCodes = offer.participatinProperties?.map(\.id),
                           propertyCodes.count > 0 ,
                           let clusterCode = offer.clusterCode {
                            let parameter = DeeplinkResource.SearchResultsParameter(specialRate: clusterCode,
                                                                                    rooms: nil,
                                                                                    guests: nil,
                                                                                    dates: ($0, $1),
                                                                                    flexdates: $2,
                                                                                    facets: nil,
                                                                                    newProperty: nil,
                                                                                    queryType: .properties(propertyCodes))
                            searchDeepLinkEnvironment.deeplinkResource = .init(.searchResults(parameter: parameter, mbopOffer: offer))
                        }
                        sheetType = nil
                        return nil
                    }
                })
            }

        @ViewBuilder
        func offerImageView(_ imageUrl: String) -> some View {
            if let url = URL(string: imageUrl) {
                AsyncImageView.BasicView(url) { phase in
                    if case let .success(image) = phase {
                        image
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(maxWidth: .infinity)
                    } else {
                        SkeletonImage()
                            .aspectRatio(375.0 / 328.0, contentMode: .fit)
                            .frame(maxWidth: .infinity)
                            .clipped()
                    }
                }
                .ignoresSafeArea(edges: [.horizontal])
            }
        }
        
        @ViewBuilder
        func squareDismissButton() -> some View {
            SquareButton(icon: .system(type: .arrow_back)) {
                mbopInfoEnvironment.offer = nil
                dismiss()
            }
            .offset(x: .spaceRole.appMargin, y: safeAreaInsets.top)
        }

        @ViewBuilder
        var fallbackOfferImageView: some View {
            Rectangle()
                .aspectRatio(375.0 / 270.0, contentMode: .fit)
                .overlay {
                    MBopDefaultImage(index: 0)
                        .aspectRatio(contentMode: .fill)
                }
                .clipped()
                .ignoresSafeArea()
        }

        @ViewBuilder
        var offerStickyHeader: some View {
            if let offer,
               let urlString = offer.url,
               let url = URL(string: urlString) {
                AppBar(
                    title: offer.title,
                    leading: .back(action: dismiss.callAsFunction),
    //                actions: [
    //                    .custom(AnyView(
    //                        ShareLink(item: url) {
    //                            Image.icon(.system(type: .share_ios))
    //                                .foregroundStyle(.theme.icon.default)
    //                        }
    //                    ))
    //                ],
                    isShowDivider: true
                )
            }
        }

        @ViewBuilder
        func offerTermsView(_ terms: String) -> some View {
            VStack {
                HStack(spacing: 0) {
                    Button(
                        action: {
                            offerTerms = nil
                        },
                        label: {
                            Image.icon(.system(type: .clear))
                                .foregroundStyle(.theme.icon.default)
                        }
                    )
                    Spacer()
                    Text(.OfferDetails.offerTermsConditions)
                    Spacer()
                    Button(
                        action: {
                            dismiss()
                        },
                        label: {
                            Image.icon(.system(type: .clear))
                                .foregroundStyle(.theme.icon.default)
                        }
                    ).opacity(0)
                }
                .padding(.top)
                .safeAreaPadding(.horizontal, .spaceRole.appMargin)

                HorizontalDivider()
                    .padding(.vertical, .space.medium)

                ScrollView {
                    DeferredHTMLText(html: terms, textStyle: .bodyMedium, color: colorTheme.textColor.defaultText.colorValue)
                        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                        .presentationDetents([.fraction(0.4)])
                        .presentationDragIndicator(.visible)
                        .presentationCornerRadius(36.0)
                }
            }.background(.theme.background.content)
        }

        @ViewBuilder
        var loadingOfferImageView: some View {
            SkeletonImage()
                .ignoresSafeArea(edges: [.horizontal, .top])
                .frame(maxWidth: .infinity, alignment: .center)
                .aspectRatio(375 / 270, contentMode: .fill)
        }

        @ViewBuilder
        var offerSkeleton: some View {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                VStack(spacing: .space.large) {
                    Circle().frame(width: 24, height: 24).skeletonLoader()
                    SkeletonText(size: .large, length: .half, alignment: .center)
                }

                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(size: .medium, length: .eigth)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .full)
                    SkeletonText(size: .medium, length: .threeQuarters)
                    SkeletonText(size: .medium, length: .half)
                }
                .frame(maxWidth: .infinity)

                VStack(alignment: .leading, spacing: .space.large) {
                    SkeletonText(size: .small, length: .eigth)
                    SkeletonText(size: .small, length: .full)
                    SkeletonText(size: .small, length: .full)
                    SkeletonText(size: .small, length: .eigth)
                    SkeletonText(size: .small, length: .full)
                    SkeletonText(size: .small, length: .full)
                }
                .frame(maxWidth: .infinity)
            }
            .background(.theme.background.content)
            .frame(maxWidth: .infinity)
            .safeAreaPadding(.spaceRole.appMargin)
        }
    }
    
    
}

extension SearchOffer.Screen {
    enum SheetType: Identifiable, Equatable {
        static func == (lhs: SearchOffer.Screen.SheetType, rhs: SearchOffer.Screen.SheetType) -> Bool {
            lhs.id == rhs.id
        }
        
        var id: String {
            switch self {
            case .datesSelection: return "datesSelection"
            }
        }
        case datesSelection(onCompletion: ((Date, Date, Bool) -> String?)?)
    }
}

extension Date {
    func daysBetween(_ other: Date) -> Int {
        let calendar = Calendar.current
        let startOfSelf = calendar.startOfDay(for: self)
        let startOfOther = calendar.startOfDay(for: other)
        return calendar.dateComponents(
            [.day],
            from: startOfSelf,
            to: startOfOther
        ).day ?? 0
    }
}
