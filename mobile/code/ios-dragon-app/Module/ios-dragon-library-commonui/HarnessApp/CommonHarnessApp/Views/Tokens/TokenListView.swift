//
//  TokensListView.swift
//  CommonHarnessApp
//
//  Created by Bain Kennedy on 10/21/24.
//
import SwiftUI
import CommonUI

enum TokenList: String, CaseIterable {
    case border = "Border"
    case brandColors = "Brand Colors"
    case icons = "Icons"
    case opacity = "Opacity"
    case space = "Space"
    case textStyle = "Text Style"
    case theme = "Theme"
    case viewShadow = "View Shadow"
}


struct TokenListView: View {
    var body: some View {
        VStack(spacing: 0) {
            ForEach(TokenList.allCases, id: \.self) { tokenType in
                NavigationLink(value: tokenType) {
                    LinkListItem(headline: LocalizedStringResource(stringLiteral: tokenType.rawValue))
                }
            }
        }
        .appMargin()
        .scaffold(title: "Tokens")
        .background(.theme.background.content)
        .navigationDestination(for: TokenList.self) { tokenType in
            tokenView(for: tokenType)
                .navigationTitle(Text(tokenType.rawValue))
        }
    }
    
    @ViewBuilder
    func tokenView(for token: TokenList) -> some View {
        switch token {
        case .border:
            BorderExampleView()
        case .brandColors:
            HotelBrandColorExampleView()
        case .icons:
            IconExampleView()
        case .opacity:
            OpacityExampleView()
        case .space:
            SpaceExampleView()
        case .textStyle:
            TextStyleExampleView()
        case .theme:
            ThemeExampleView()
        case .viewShadow:
            ViewShadowExampleView()
        
        }
    }
}

#Preview {
    NavigationStack {
        TokenListView()
    }
}
