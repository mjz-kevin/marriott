//
//  SwiftUIView.swift
//  MarriottShop
//
//  Created by Sebastian Dombrowski on 11/10/25.
//

import SwiftUI
import CommonUI
import Common
import CommonData

private let defaultImage = "/content/dam/marriott-renditions/dm-static-renditions/jw/greater-china/hws/s/shajw/en_us/photo/unlimited/assets/jw-shajw-hotel-exterior-26855-classic-hor.jpg"

extension RecentlyViewedProperties {
    struct HorizontalListView: View {
        struct Model: Identifiable {
            var id: String { propertyId }
            
            let propertyId: String
            let name: LocalizedStringResource
            let image: URL?
        }
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.navControl) private var navControl
        
        @State var models: [Model] = []
        
        var searchCriteria: NewSearchCriteria {
            searchCriteriaEnvironment.searchCriteria
        }
        
        var body: some View {
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.RecentlyViewed.recentlyViewedHeader)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                ScrollView(.horizontal) {
                    LazyHStack(spacing: .space.large) {
                        ForEach(models) { model in
                            RecentlyViewedCard(heading: model.name, imageUrl: model.image?.absoluteString) {
                                searchCriteriaEnvironment.searchCriteria = .default
                                searchCriteriaEnvironment.searchCriteria.dates.isFlexible = true
                                navControl.navigateToHotelDetail(propertyId: model.propertyId)
                            }
                            .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
                        }
                    }
                    .scrollTargetLayout()
                }
                .scrollClipDisabled()
                .scrollTargetBehavior(.viewAligned)
                .scrollIndicators(.never)
            }
            .taskOnChange(of: searchEnvironment.recentViewedStore.properties, initial: true) { oldValue, newValue in
                let properties: [Property] = (try? await sharedEnvironment.propertyStore.propertiesOnMainContext(for: newValue.map(\.id))) ?? []
  
                if Task.isCancelled { return }
                
                self.models = properties.compactMap { property -> Model? in
                    guard let name = property.name.flatMap(LocalizedStringResource.init(stringLiteral:)), let media = property.media else {
                        return nil
                    }
                    
                    let image: URL? = ([(CommonData.Property.Media.Category.preferred, media.primary)] + media.gallery.map { ($0.key, $0.value) })
                        .sorted(by: { $0.0.sortPriority < $1.0.sortPriority })
                        .lazy
                        .flatMap(\.1)
                        .compactMap { image in CommonData.Property.MediaImage(origin: image)?.url }
                        .first
                    
                    return Model(
                        propertyId: property.id,
                        name: name,
                        image: image
                    )
                }
            }
        }
    }
}

extension RecentlyViewedProperties {
    struct RecentlyViewedCard: View {
        @Environment(\.colorTheme) var colorTheme
        
        var heading: LocalizedStringResource
        var imageUrl: String?
        var onClick: () -> Void
        
        var body: some View {
            Button(action: {
                onClick()
            }, label: {
                HStack(alignment: .center, spacing: 0) {
                    ZStack() {
                        AsyncImageView(marriottURL: imageUrl, sizing: .fitSize(width: 200, height: 200))
                    }
                    .frame(width: 109, height: 109)
                    .clipped()
                    VStack(alignment: .leading, spacing: 0) {
                        Spacer()
                        Text(heading)
                            .textStyle(.subtitleMedium)
                            .multilineTextAlignment(.leading)
                            .fixedSize(horizontal: false, vertical: true)
                        Spacer()
                    }
                    .foregroundStyle(.theme.text.default)
                    .padding(with: .spaceLarge)
                    
                    Spacer()
                }
                .frame(height: 109)
                .frame(maxWidth: .infinity)
                .background(.theme.background.card, in: RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                .border(color:  colorTheme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthStandard, borderRadius: .borderRadiusCardDefault)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                .shadow(type: .shadow04)
            })
        }
    }
}

//#Preview {
//    VStack {
//        RecentlyViewedCard(
//            heading: LocalizedStringResource(stringLiteral: "进入预订的酒店"),
//            imageUrl: defaultImage
//        ) {
//            print("Recently viewed item clicked")
//        }
//        RecentlyViewedCard(
//            heading: LocalizedStringResource(stringLiteral: "JW Marriott Hotel Shanghai at Tomorrow Square"),
//            imageUrl: defaultImage
//        ) {
//            print("Recently viewed item clicked")
//        }
//    }
//    .environment(ShopEnvironment(serviceFactory: MockShopServiceFactory()))
//}
