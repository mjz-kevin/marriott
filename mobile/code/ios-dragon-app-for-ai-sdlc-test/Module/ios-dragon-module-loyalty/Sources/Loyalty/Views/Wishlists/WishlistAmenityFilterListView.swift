//
//  WishlistAmenityFilterListView.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/21.
//

import SwiftUI
import CommonUI

enum WishlistAmenitySelectionType: CaseIterable {
    case buttons
    case list
}

struct ListSectionHeaderView: View {
    let title: LocalizedStringResource
    let textAlingment: Alignment
    
    init(title: LocalizedStringResource, textAlignment: Alignment) {
        self.title = title
        self.textAlingment = textAlignment
    }

    var body: some View {
        VStack(alignment: .leading) {
            Text(title)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .frame(maxWidth: .infinity, maxHeight: 20.0, alignment: textAlingment)
                .padding([.top, .bottom], .space.demiLarge)
        }
    }
}

struct WishlistIconCheckBox: View {
    let filterOption: PropertyAmenity
    @Binding var isSelected: Bool

    var body: some View {
        HStack(alignment: .center) {
            Image.icon(filterOption.icon)
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
            Spacer()
            HStack(alignment: .center) {
                Text(filterOption.title)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .padding(.trailing, .space.medium)
                Spacer()
                Checkbox(filterOption.title, isChecked: $isSelected)
            }
            .padding(.leading, .space.medium)
        }
    }
}

struct WishlistAmenityFilterListView: View {
    var wishlistMap: WishlistMap
    let selectionType: WishlistAmenitySelectionType
    
    init(wishlistMap: WishlistMap, selectionType: WishlistAmenitySelectionType) {
        self.wishlistMap = wishlistMap
        self.selectionType = selectionType
    }
    
    private let verticalAdaptiveLayout: [GridItem] = [
        GridItem(.adaptive(minimum: 120))
    ]

    var body: some View {
        switch selectionType {
        case .buttons:
            ForEach(wishlistMap.mapOptionList.hotelTypeSections, id: \.self) { section in
                let selectionCount = wishlistMap.propertyHeaderSelectionCount
                Section(header:
                            ListSectionHeaderView(title: (section.sectionTitle.uppercased() + selectionCount).localizedStringResource,
                                          textAlignment: .leading)) {
                    LazyVGrid(columns: verticalAdaptiveLayout, alignment: .leading) {
                        ForEach(wishlistMap.mapOptionList.hotelItems(for: section), id: \.self) { hotelType in
                            SelectionChip(hotelType.title.localizedStringResource,
                                          isSelected: wishlistMap.isWishlistPropertyTypeItemSelected(for: hotelType))
                            .disabled(wishlistMap.isEnabledPropertyType(for: hotelType))
                        }
                    }.id(UUID().uuidString)
                        .padding(.top, -.space.small)
                }
            }
            
        case .list:
            VStack(spacing: .zero) {
                ForEach(wishlistMap.mapOptionList.filterSectionsOptions, id: \.self) { section in
                    let count = wishlistMap.mapOptionList.amenityHeaderSelectionCount(for: section)
                    Section(header: ListSectionHeaderView(title: (section.sectionTitle + count).localizedStringResource, textAlignment: .leading)) {
                        ForEach(wishlistMap.mapOptionList.filterItems(for: section), id: \.self) { amenity in
                            WishlistIconCheckBox(filterOption: amenity, isSelected: wishlistMap.isWishlistAmenityListItemSelected(for: amenity))
                            .disabled(wishlistMap.isEnabled(for: amenity))
                            .padding(.vertical, .space.large)
                        }
                    }
                }
            }
            .appMargin()
            .padding(.bottom, .space.large)
        }
    }
}
