//
//  RoomTypeSectionView.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/8/4.
//

import SwiftUI
import CommonUI

struct RoomTypeSectionView: View {
    var section: RoomTypeSection
    var selectAction: ((RoomTypeSection) -> Void)?
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack {
                Text(section.title)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.vertical, .space.large)
                Spacer()
            }
            .padding(.bottom, -.space.large)
            ListCheckBoxOptionalList(dataList: section.sectionList,
                                     selectedItems: section.sectionList.compactMap { $0.isSelected },
                                     selectAction: { selectedRoomTypeItems in
                let tempSection: RoomTypeSection = .init(title: section.title, sectionList: self.section.sectionList.compactMap { item in
                    let isSelected: Bool = (selectedRoomTypeItems.compactMap { $0.title }).contains(item.title)
                    return .init(title: item.title, isSelected: isSelected)
                })
                self.selectAction?(tempSection)
            })
        }
    }
}

#Preview{
    RoomTypeSectionView(section:
            .init(title: "BED TYPE",
                             sectionList: [
                                RoomTypeItem(title: "King"),
                                RoomTypeItem(title: "Queen"),
                                RoomTypeItem(title: "Double"),
                                RoomTypeItem(title: "1 + Room")
                             ]))
    .appMargin()
    Spacer()
}
