//
//  ExpandableTextModifier.swift
//  CommonUI
//
//  Created by Paul Kim on 2/24/25.
//

import SwiftUI

struct ExpandableTextModifier: ViewModifier {
    
    @State var isExpanded: Bool = false
    let previewLineLimit: Int
    
    init(previewLineLimit: Int) {
        self.previewLineLimit = previewLineLimit
    }
    
    func body(content: Content) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            content
                .lineLimit(isExpanded ? nil : previewLineLimit)
                .accessibilityIdentifier("expandableListBody")
            
            toggleView
        }
    }
    
    var toggleView: some View {
        Text(toggleText)
            .padding(.bottom, 2)
            .overlay(alignment: .bottom) {
                Rectangle()
                    .frame(height: 1)
            }
            .onTapGesture {
                isExpanded.toggle()
            }
            .textStyle(.bodyExtraSmall)
            .foregroundStyle(.theme.text.default)
            .accessibilityIdentifier("expandableListToggle")
    }
    
    var toggleText: String {
        isExpanded ? "Less" : "More"
    }
    
}

public extension Text {
    
    @MainActor
    func asExpandablePreview(lineLimit: Int = 2) -> some View {
        modifier(ExpandableTextModifier(previewLineLimit: lineLimit))
    }
}


#Preview {
    Text("Offer includes daily self-parking and a late checkout based on availability. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.")
        .asExpandablePreview()
        .textStyle(.bodySmall)
        .foregroundStyle(.theme.text.default)
        .previewFontLoading()
}
