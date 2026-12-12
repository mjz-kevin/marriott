//
//  File.swift
//  CommonUI
//
//  Created by Tag on 2025/8/4.
//

import SwiftUI
import CommonUI

struct TagListView: View {
    @State var expandableCardViewSelected: Bool = false
    
    var body: some View {
        List {
            Section("OverlayTagView") {
                OverlayTagView(
                    icon: .china(type: .pets),
                    text: "Tag",
                    isFullCornerRadius: true
                )
            }
        }
        .listStyle(.plain)
        .navigationTitle(Text("Tags"))
    }
}


#Preview {
    NavigationStack {
        TagListView()
    }
}

