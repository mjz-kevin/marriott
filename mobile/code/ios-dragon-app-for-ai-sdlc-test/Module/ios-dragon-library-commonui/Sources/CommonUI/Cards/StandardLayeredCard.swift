//
//  StandardLayeredCard.swift
//  Common
//
//  Created by Bain Kennedy on 11/18/24.
//

import SwiftUI
import Common

public enum StandardLayeredCardOverlayType: String, CaseIterable {
    case limitedTimeOffer
    case memberExclusive
    case overlayWithText
}

public enum StandardLayeredCardType: String, CaseIterable {
    case square
    case portrait
    case rectangle
    case landscape
    case fullWidth
    
    var size: CGSize {
        switch self {
        case .square:
            return .init(width: 311, height: 311)
        case .portrait:
            return .init(width: 171, height: 311)
        case .rectangle:
            return .init(width: 311, height: 252)
        case .landscape:
            return .init(width: 311, height: 184)
        case .fullWidth:
            return .init(width: 375, height: 446)
        }
    }
    
    var overlineTextStyle: TextStyleModifier.Style {
        return .overline
    }
    
    var headlineTextStyle: TextStyleModifier.Style {
        switch self {
        case .portrait:
            return .subtitleLarge
        default:
            return .subtitleExtraLarge
        }
    }
    
    var bodyTextStyle: TextStyleModifier.Style {
        return  .bodySmall
    }
}

public struct StandardLayeredCard: View {
    @Environment(\.colorTheme) var colorTheme
    
    var type: StandardLayeredCardType = .square
    var sourceContent: SourceContent?
    
    var action: (() -> Void)?
    
    public init(type: StandardLayeredCardType, sourceContent: SourceContent? = nil, action: (() -> Void)? = nil) {
        self.type = type
        self.sourceContent = sourceContent
        self.action = action
    }
    
    public var body: some View {
        Button {
           action?()
        } label: {
            AsyncImageView(url: sourceContent?.imageURL)
                .frame(width: type.size.width, height: type.size.height)
                .shadeImageOverlay()
                .clipShape(RoundedRectangle(cornerRadius: 10))
                .shadow(type: .shadow05)
                .overlay(alignment: .bottomLeading) { bottomLeading() }
                .overlay(alignment: .topLeading) {
                    if let overlayLabel = sourceContent?.overlayLabel {
                        StyledOverlayLabel(tag: .style(overlayLabel))
                    }
                }
                .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
                .padding(.vertical, 20)
        }
        .buttonStyle(.navStyle)
    }
    

    @ViewBuilder
    func bottomLeading() -> some View {
        if let sourceContent {
            VStack(alignment: .leading) {
                Text(sourceContent.headlineText)
                    .textStyle(type.headlineTextStyle)
                    .lineLimit(3)
                    .fontWeight(.medium)
                if let bodyText = sourceContent.bodyText {
                    Text(bodyText)
                        .lineLimit(3)
                        .textStyle(type.bodyTextStyle)
                }
            }
            .padding()
        }
    }
}

struct SLCTypeView: View {
    let featuredContent = SourceContent.destinationSourceContent
    var type: StandardLayeredCardType
    
    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(featuredContent) { content in
                StandardLayeredCard(type: type, sourceContent: content)
            }
        }
        .scrollClipDisabled()
    }
}

#Preview("Standard Layered Card") {
    @Previewable @State var fontsLoaded: Bool = false
   
    
    NavigationStack {
        List(StandardLayeredCardType.allCases, id: \.self) { type in
            if fontsLoaded {
                Section(type.rawValue) {
                    SLCTypeView(type: type)
                }
                .listRowSeparator(.hidden)
                .listSectionSeparator(.hidden)
            }
        }
        .listStyle(.plain)
        .navigationTitle("Standard Layered Card")
        .task {
            Font.registerMarriottFonts()
            fontsLoaded = true
        }
    }
    
    
    
}







