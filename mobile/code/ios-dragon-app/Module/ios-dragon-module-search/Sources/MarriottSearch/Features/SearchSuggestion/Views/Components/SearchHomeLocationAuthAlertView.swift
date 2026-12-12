//
//  LocationNotEnabledMessageView.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/23/25.
//

import SwiftUI
import CommonUI


extension SearchSuggestion {
    /// A message view displayed when location services are not enabled
    struct LocationAuthAlertView: View {
        
        // MARK: - Properties
        let onSettingsButtonTapped: () -> Void
        
        // MARK: - Environment
        @Environment(\.colorTheme) var colorTheme
        
        // MARK: - Body
        var body: some View {
            HStack(alignment: .top, spacing: .space.demiLarge) {
                // Information icon
                Image.icon(.system(type: .information), size: .small, color: .basic)
                    
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(.SearchSuggestion.locationNotEnabledTitle)
                        .textStyle(.subtitleSmall)
                        .fontWeight(.medium)
                        .foregroundStyle(.theme.text.default)
                    
                    Button(action: onSettingsButtonTapped) {
                        HStack(spacing: .space.small) {
                            Text(.SearchSuggestion.locationSettingsButton)
                                .textStyle(.buttonSmall)
                                .fontWeight(.medium)
                                .foregroundStyle(.theme.text.default)
                            
                            Image.icon(.system(type: .arrow_forward), size: .small, color: .default)
                        }
                    }
                    .buttonStyle(PlainButtonStyle())
                }
                
                Spacer()
            }
            .padding(.space.large)
            .background(.theme.background.content)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            .overlay(
                RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                    .strokeBorder(.theme.text.attention, lineWidth: .borderWidth.thin)
            )
        }
    }
}
