//
//  SearchResultsCriteriaRow.swift
//  MarriottSearch
//
//  Created by Tao on 2026/2/13.
//  

import SwiftUI

extension SearchResults {
    struct CriteriaRow<Content: View>: View {
        @Environment(\.isEnabled) var isEnabled
        
        let content: Content
        
        init(@ViewBuilder contentBuilder: () -> Content) {
            self.content = contentBuilder()
        }
        
        var body: some View {
            content
                .padding(.leading, .space.large)
                .padding(.trailing, .space.demiLarge)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background {
                    RoundedRectangle(cornerRadius: .borderRadius.large)
                        .strokeBorder(.theme.border.default, lineWidth: 1)
                        .fill(isEnabled ? .theme.background.clear : .theme.background.actionTertiary)
                }
        }
    }
}
