//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/24.
//  

import Foundation
import CommonUI
import SwiftUI

extension SearchSuggestion {    
    struct PlaceSuggestionView: View {
        @Environment(\.colorTheme) var colorTheme
        @Environment(\.mobileConfig) var mobileConfig
        
        var suggestion: PlaceSuggestion
        var highlight: String?
        
        var text: String? {
            mobileConfig.citySuggestionMappings.mappedText(
                description: suggestion.description,
                primaryDescription: suggestion.primaryDescription,
                secondaryDescription: suggestion.secondaryDescription,
                forQuery: highlight ?? ""
            )
        }
        
        var body: some View {
            if let name = text {
                HStack(spacing: .space.large) {
                    suggestionIcon
                    renderedText(name)
                        .multilineTextAlignment(.leading)
                    Spacer()
                }
                .frame(height: 48)
            }
        }
        
        @ViewBuilder
        func renderedText(_ textRendered: String) -> some View {
            Group {
                if let keyword = highlight, let range = textRendered.range(of: keyword) {
                    let before = String(textRendered[..<range.lowerBound])
                    let match = String(textRendered[range])
                    let after = String(textRendered[range.upperBound...])
                    
                    Text(before) + Text(match).fontWeight(.bold) + Text(after)
                    
                } else {
                    Text(textRendered)
                        
                }
            }

            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
            .lineLimit(2)
        }
        
        var suggestionIcon: some View {
            RoundedRectangle(cornerRadius: 8)
                .frame(width: 48, height: 48, alignment: .center)
                .foregroundStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
                .overlay {
                    Image.icon(.hospitality(type: .location))
                        .resizable()
                        .frame(width: 16, height: 16)
                }
        }
        
        
    }

}
