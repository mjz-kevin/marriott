//
//  ChipList.swift
//  Common
//
//  Created by Bain Kennedy on 10/23/24.
//

import SwiftUI
import CommonUI

enum ChipList: String, CaseIterable {
    case actionChip = "Action Chip"
    case filterChip = "Filter Chip"
    case selectionChip = "SelectionChip"
}


struct ChipListView: View {
    @State var selectionAction: Bool = false
    @State var bottomPresent: Bool = false
    @State var selectionChecked: Bool = false
    
    var body: some View {
        List {
            Section("Action Chip") {
                ScrollableHStack(type: .fixedWidthLarge) {
                    HStack {
                        ActionChip("Location", image: Image(systemName: "location"), stretch: false) {
                            print("Action Pressed")
                        }
                        ActionChip("Hawaii", icon: .hospitality(type: .location), stretch: true) {
                            print("Hawaii Pressed")
                        }
                    }
                }
                .listRowInsets(EdgeInsets())
                .padding(.vertical)
                .safeAreaPadding(.horizontal, 24)
            }
            Section("Filter Chip") {
                ScrollableHStack(type: .fixedWidthMedium) {
                    HStack {
                        FilterChip("Filter", type: .chip, state: .inActive, toggle: $bottomPresent)
                        FilterChip("Filter", type: .chip, state: .active, toggle: $bottomPresent)
                        FilterChip("Filter", type: .dropdown, state: .inActive, toggle: $bottomPresent)
                        FilterChip("Filter", type: .dropdown, state: .active, toggle: $bottomPresent)
                        FilterChip("Filter", type: .dropdown, state: .applied(number: 3), toggle: $bottomPresent)
                    }
                }
                .listRowInsets(EdgeInsets())
                .padding(.vertical)
                .safeAreaPadding(.horizontal, 24)
            }
            .sheet(isPresented: $bottomPresent) {
                Text("Show Filters")
            }
            Section("Selection Chip") {
                SelectionChip("My Selection", isSelected: $selectionChecked)
            }
            
        }
//        .ignoresSafeArea()
        .listStyle(.plain)
        .navigationTitle(Text("Chips & Filters"))
    }
}


#Preview {
    NavigationStack {
        ChipListView()
    }
}
