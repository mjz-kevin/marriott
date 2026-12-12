//
//  ListCheckBoxOptionalList.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/7/31.
//

import CommonUI
import SwiftUI

protocol OptionalListItem: Sendable, Hashable {
    var id: String { get }
    var title: String { get }
}

struct ListCheckBoxOptionalList<Element>: View where Element: OptionalListItem {
    var dataList: [Element]
    @State var selectedItems: [Bool]
    var selectAction: (([Element]) -> Void)?
    
    private func listCheckBox(with index: Int) -> some View {
        VStack(spacing: .zero) {
            LabeledContent(dataList[index].title) {
                Checkbox(isChecked: $selectedItems[index])
            }
            .textStyle(.subtitleLarge)
            .foregroundStyle(.theme.text.default)
            .padding(.bottom, with: .spaceLarge)
        }
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(dataList.indices, id:\.self ) { index in
               listCheckBox(with: index)
            }
        }
        .onChange(of: selectedItems) { oldValue, newValue in
            let selectedResults: [Element] =
            newValue.enumerated().compactMap { (index, isSelected) in
                isSelected ? dataList[index] : nil
            }
            selectAction?(selectedResults)
        }
        .onChange(of: dataList) { oldValue, newValue in
            selectedItems = [Bool](repeating: false, count: dataList.count)
        }
    }
}

#Preview {
    ListCheckBoxOptionalList<RoomTypeItem>(dataList: [
        RoomTypeItem(title: "King"),
        RoomTypeItem(title: "Queen"),
        RoomTypeItem(title: "Double"),
        RoomTypeItem(title: "1 + Room")
    ], selectedItems: [true, false, true, false])
    .appMargin()
}
