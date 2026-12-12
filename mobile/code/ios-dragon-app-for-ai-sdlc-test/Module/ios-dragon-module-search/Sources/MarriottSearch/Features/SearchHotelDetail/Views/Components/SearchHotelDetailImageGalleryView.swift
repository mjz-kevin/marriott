//
//  HotelImageGallerySection.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/25/25.
//

import SwiftUI
import CommonUI
import CommonData
import Common

extension SearchHotelDetail {
    struct ImageGalleryView: View {
        struct Model: Identifiable {
            var id: Property.Media.Category { category }
            
            let category: Property.Media.Category
            let title: LocalizedStringResource
            let imageURL: URL
        }
        
        @Environment(\.navControl) var navControl
        let models: [Model]
        let onCategoryClicked: (Property.Media.Category) -> Void
        let onCheckoutAllClicked: () -> Void

        init(
            models: [Model],
            onCategoryClicked: @escaping (Property.Media.Category) -> Void = { _ in },
            onCheckoutAllClicked: @escaping () -> Void = { }
        ) {
            self.models = models
            self.onCategoryClicked = onCategoryClicked
            self.onCheckoutAllClicked = onCheckoutAllClicked
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                // Header with Title and View All Button
                HStack(alignment: .center, spacing: .space.large) {
                    Text(.HotelDetail.imageGalleryTitle)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    TertiaryButton(.HotelDetail.viewAllButton, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        // TODO:
                        onCheckoutAllClicked()
                    }
                    // TODO:
                    //                        .trackInteractionAnalytics(for: .onTap) {
                    //                            ShopAnalytics.HotelDetails.propertyImageCTA
                    //                        }
                }
                
                if !models.isEmpty {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(alignment: .top, spacing: .space.large) {
                            ForEach(models) { model in
                                imageCategoryCard(model: model)
                            }
                        }
                    }
                }
                
                HorizontalDivider()
            }
        }
        
        @ViewBuilder
        func imageCategoryCard(model: Model) -> some View {
            VStack(spacing: .space.small) {
                // Image - Following Figma specs (80x80) with top alignment using classicHorizontal
                AsyncImageView(marriottURL: model.imageURL.absoluteString)
                    .aspectRatio(contentMode: .fill)
                    .frame(width: 80, height: 80, alignment: .top)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
                    .shadow(color: Color.black.opacity(0.07), radius: 10, x: 0, y: 4)
                
                // Category Title - Following Figma specs with proper font (14pt Medium)
                Text(model.title)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.center)
                    .frame(width: 80)
                    .lineLimit(2)
            }
            .onTapGesture {
                onCategoryClicked(model.category)
            }
        }
    }
}

extension Property.Media.Category {
    var sortPriority: Int {
        switch self {
        case .preferred: return 0
        case .hotelView: return 1
        case .guestRooms: return 2
        case .suites: return 3
        case .features: return 4
        case .dining: return 5
        case .recreationAndFitness: return 6
        case .spa: return 7
        case .activities: return 8
        case .eventsAndMeetings: return 9
        case .services: return 10
        case .nearbyAttractions: return 11
        case .floorPlans: return 12
        case .weddings: return 13
        }
    }
    
    var displayName: LocalizedStringResource {
        switch self {
        case .preferred: return .HotelImageGallery.preferred
        case .hotelView: return .HotelImageGallery.hotelView
        case .suites: return .HotelImageGallery.suites
        case .guestRooms: return .HotelImageGallery.guestRooms
        case .features: return .HotelImageGallery.features
        case .dining: return .HotelImageGallery.dining
        case .recreationAndFitness: return .HotelImageGallery.recreationAndFitness
        case .activities: return .HotelImageGallery.activities
        case .spa: return .HotelImageGallery.spa
        case .nearbyAttractions: return .HotelImageGallery.nearbyAttractions
        case .eventsAndMeetings: return .HotelImageGallery.eventsAndMeetings
        case .services: return .HotelImageGallery.services
        case .floorPlans: return .HotelImageGallery.floorPlans
        case .weddings: return .HotelImageGallery.weddings
        }
    }
}
