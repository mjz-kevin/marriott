//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/17.
//  

import Foundation
import CommonUI
import CommonData
import SwiftUI

extension HotelAmenity {
    struct Screen<GroupContent: View, FooterContent: View>: View {
        @State var itemGroups: [AmenityItemGroup] = []
        let title: LocalizedStringResource
        let initalItemGroups: [AmenityItemGroup]
        let groupContent: (AmenityItemGroup) -> GroupContent
        let footerContent: FooterContent
        
        init(
            title: LocalizedStringResource,
            initalItemGroups: [AmenityItemGroup],
            @ViewBuilder groupContent: @escaping (AmenityItemGroup) -> GroupContent,
            @ViewBuilder footerContent: @escaping () -> FooterContent = { EmptyView() }
        ) {
            self.title = title
            self.initalItemGroups = initalItemGroups
            self.groupContent = groupContent
            self.footerContent = footerContent()
        }

        var body: some View {
            TrackableScrollView(title: title) {
                LazyVStack(spacing: 0) {
                    ForEach(itemGroups, id: \.id) { itemGroup in
                        VStack(alignment: .leading) {
                            Button(action: {
                                withAnimation {
                                    guard let index = itemGroups.firstIndex(where: { $0.id == itemGroup.id }) else {
                                        return
                                    }
                                    itemGroups[index].isExpanded.toggle()
                                }
                            }) {
                                HStack {
                                    Text(itemGroup.header)
                                        .textStyle(.subtitleLarge)
                                        .padding(.trailing, .space.large)
                                    Spacer()
                                    Image.icon(
                                        .system(
                                            type: itemGroup.isExpanded
                                            ? .minus : .plus
                                        ),
                                        size: .medium,
                                        color: .action
                                    )
                                }
                                .containerShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                            
                            if itemGroup.isExpanded {
                                groupContent(itemGroup)
                                    .transition(.opacity)
                            }
                        }
                        .padding(.vertical, with: .spaceLarge)
                        
                        HorizontalDivider()
                    }
                    
                    footerContent
                }
                .safeAreaPadding(.vertical, SpaceToken.appMargin.size)
                .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
            }
//            .ignoresSafeArea(edges: .bottom)
            .oneTimeTask {
                self.itemGroups = initalItemGroups
            }
        }
    }

    
}


