//
//  RoomTypeFilterView.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/8/10.
//

import SwiftUI
import CommonUI

struct RoomTypeFilterView: View {
    @Binding var isRoomTypeActive: Bool
    var filterModel: RoomTypeFilterModel
    var filterAction: (([RoomTypeSection]) -> Void)?
    
    var footerView: some View {
        VStack(spacing: .zero) {
            HorizontalDivider()
            PrimaryButton(.showResults) {
                isRoomTypeActive.toggle()
                filterModel.confirmSelectSections()
                filterAction?(filterModel.selectedFilterTypes)
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .spaceRole.cardMarginDefault)
        }
        .background(.theme.background.content)
    }
    
    var contentView: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            ForEach(0 ..< filterModel.sectionCount, id: \.self) { index in
                if !filterModel.sections[index].sectionList.isEmpty {
                    RoomTypeSectionView(section: filterModel.sections[index],
                                        selectAction: { selectedItems in
                        filterModel.tempSelectedSections[index] = selectedItems
                    })
                }
            }
        }
    }
    
    var body: some View {
        contentView
            .appMargin()
            .scaffold(
                largeTitle: LocalizedStringResource.filterYourResults.toString(),
                leading: .custom(AnyView(EmptyView())),
                actions: [
                    .dismiss(action: {
                        isRoomTypeActive.toggle()
                    })],
                accessory:
                    AnyView(
                        TertiaryButton(
                            .clear,
                            action: {
                                filterModel.clearFilters()
                            })
                    )
            )
            .safeAreaInset(edge: .bottom) {
                footerView
            }
            .toolbarVisibility(.hidden, for: .navigationBar)
    }
}

#Preview {
    NavigationStack {
        RoomTypeFilterView( isRoomTypeActive: .constant(true), filterModel: .init(sections: [
            .init(title: "BED TYPE", sectionList: [
                .init(title: "King", isSelected: true),
                .init(title: "Queen", isSelected: false),
                .init(title: "Double", isSelected: false)
            ]),
            .init(title: "VIEW TYPE", sectionList: [
                .init(title: "Garden View", isSelected: false),
                .init(title: "Swimming Pool", isSelected: true),
                .init(title: "City View", isSelected: false)
            ])
        ]))
    }
}
