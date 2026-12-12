//
//  HotelGalleryScreen.swift
//  MarriottShop
//
//  Created by John Suarez on 7/22/25.
//

import SwiftUI
import CommonData
import CommonUI

extension HotelGallery {
    struct Screen: View {
        enum Tab: Hashable, NavigationTabItem {
            var id: Int { hashValue }
            
            case all
            case category(Property.Media.Category)
            
            public var title: LocalizedStringResource {
                switch self {
                case .all:
                    return "全部"
                case .category(let category):
                    return category.displayName
                }
            }
            
            public var label: LocalizedStringResource? {
                nil
            }
        }
        
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.dismiss) private var dismiss

        @State var selectedImageIndex: Int? = nil
        @State var selectedCategoryTab: Tab = .all
        @State var selectedImages: [Property.MediaImage] = []
        @State var images: [(tab: Tab, images: [Property.MediaImage])] = []
        
        let property: Property
        let initialCategory: Property.Media.Category?

        init(property: Property, initialCategory: Property.Media.Category?) {
            self.property = property
            self.initialCategory = initialCategory
        }
        
        var body: some View {
            LazyVGrid(
                columns: [
                    GridItem(.flexible(), spacing: .space.small),
                    GridItem(.flexible(), spacing: .space.small),
                    GridItem(.flexible(), spacing: .space.small)
                ],
                spacing: .space.small
            ) {
                ForEach(Array(selectedImages.enumerated()), id: \.offset) { (index, image) in
                    AsyncImageView(marriottURL: image.url.absoluteString)
                        .aspectRatio(contentMode: .fill)
                        .onTapGesture {
                            selectedImageIndex = index
                        }
                }
            }
            .fullScreenCover(isPresented: isViewerPresented) {
                viewer.ignoresSafeArea(.all)
            }
            .background(.theme.background.content)
            .onChange(of: selectedCategoryTab, initial: true) { _, newValue in
                selectedImages = images.first(where: { $0.tab == newValue })?.images ?? []
            }
            .scaffold(
                title: LocalizedStringResource.HotelImageGallery.galleryTitle.toString(),
                bottom: AnyView(
                    NavigationTabView(
                        selectedTab: $selectedCategoryTab,
                        tabs: images.map(\.tab)
                    )
                    .appMargin()
                )
            )
            .oneTimeTask {
                do {
                    guard let media = property.media else {
                        self.images = []
                        return
                    }
                    
                    let hotelGallery: [(tab: Tab, images: [Property.MediaImage])] = ([(Property.Media.Category.preferred, media.primary)] + media.gallery.map { ($0.key, $0.value) })
                        .lazy
                        .sorted(by: { $0.0.sortPriority < $1.0.sortPriority })
                        .map { (categary, images) in
                            return (Tab.category(categary), images.compactMap(Property.MediaImage.init(origin:)))
                        }
                    let allSection: (tab: Tab, images: [Property.MediaImage]) = (
                        Tab.all,
                        hotelGallery.flatMap(\.images)
                    )
                    
                    self.images = [allSection] + hotelGallery
                    if let initialCategory {
                        self.selectedCategoryTab = .category(initialCategory)
                    } else {
                        self.selectedCategoryTab = .all
                    }
                    self.selectedImages = self.images.first(where: { $0.tab == selectedCategoryTab })?.images ?? []
                } catch {
                    
                }
            }
        }

        private var isViewerPresented: Binding<Bool> {
            Binding(
                get: { selectedImageIndex != nil },
                set: { if !$0 { selectedImageIndex = nil } }
            )
        }

        @ViewBuilder
        private var viewer: some View {
            if let index = selectedImageIndex {
                FullscreenImageViewer(
                    selectedIndex: $selectedImageIndex,
                    images: selectedImages ?? [],
                    startIndex: index
                )
            }
        }
    }
}
