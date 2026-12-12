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
    struct PlaceSuggestionInput: View {
        @Environment(\.colorTheme) var colorTheme
    //    @Environment(\.searchSheetPresentationSource) var presentationSource
        
        @Binding var text: String
        
        var searchByCurrentLocation: (() -> Void)? = nil
        
        @FocusState private var activeFocus: Bool
        
        var placeholderText: Text {
            Text(.SearchSuggestion.suggestionPlaceholder)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
        }
        
        var showLocateIcon: Bool {
            !activeFocus || text.isEmpty
        }
        
        var body: some View {
            HStack(spacing: .space.medium) {
                TextField("", text: $text, prompt: placeholderText)
                    .focused($activeFocus)
                    .submitLabel(.done)
                    .onSubmit {
                        activeFocus = false
                    }
                
#if DEBUG
                if text.count == 5 && text.rangeOfCharacter(from: .whitespaces) == nil {
                    let deeplink = "marriottcn://mobile?fid=hi&m=" + text
                    Link(destination: URL(string: deeplink)!) {
                        Image(icon: .system(type: .search))
                            .resizable()
                            .frame(width: 16, height: 16)
                            .padding(.leading, 8)
                    }
                }
#endif
                
                Button {
                    if !showLocateIcon {
                        clearText()
                    } else {
                        searchByCurrentLocationAction()
                    }
                } label: {
                    Image(icon: icon)
                        .resizable()
                        .frame(width: 16, height: 16)
                        .padding(.leading, 8)
                        .foregroundStyle(!showLocateIcon ? .theme.icon.alternate : .theme.icon.decorative)

                }
    //            .tapAreaPadding()
    //            .trackInteractionAnalytics(for: .onTap) {
    //                showLocateIcon ? ShopAnalytics.LocationSearchModal.nearbyCTA(source: presentationSource) : ShopAnalytics.LocationSearchModal.clearCTA(source: presentationSource)
    //            }
            }
            .textStyle(.bodySmall)
            .padding(.space.large)
            .border(color: colorTheme.borderColor.actionBorder.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusLarge)
            .animation(.default, value: showLocateIcon)
        }
        
        var icon: Icon {
            showLocateIcon ? Icon.china(type: .locate) : Icon.system(type: .cancel)
        }
        
        func clearText() {
            self.activeFocus = false
            self.text = ""
        }
        
        func searchByCurrentLocationAction() {
            self.activeFocus = false
            searchByCurrentLocation?()
        }
    }
}
