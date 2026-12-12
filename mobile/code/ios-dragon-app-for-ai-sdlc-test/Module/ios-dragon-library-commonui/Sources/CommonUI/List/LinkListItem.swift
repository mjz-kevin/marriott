//
//  ListItemType.swift
//  Common
//
//  Created by Bain Kennedy on 11/21/24.
//

import SwiftUI

public enum LinkListItemType {
    case small
    case medium
    case large
    
    var headlineStyle: TextStyleModifier.Style {
        switch self {
        case .small: return .subtitleSmall
        case .medium: return .subtitleMedium
        case .large: return .subtitleLarge
        }
    }
    
    var secondaryTextStyle: TextStyleModifier.Style {
        return .bodySmall
    }
    
    var iconSize: CGFloat {
        switch self {
        case .small: return 16
        default: return 24
        }
    }
}

/// Link List Item is to be used for Typical List Replacements.  Instead of using standard SwiftUI List, these are meant to be used in a VStack
public struct LinkListItem: View {
    @Environment(\.colorTheme) var colorTheme
    
    var type: LinkListItemType = .large
    
    var headline: LocalizedStringResource
    var secondary: LocalizedStringResource? = nil
    
    var badgeCount: Int? = nil
    
    var leadingIcon: Icon?
    
    var showNavLink: Bool = true
    var trailingIcon: Icon?
    
    var noDivider: Bool = false
    var showMarker: Bool = false
    
    var isBranded: Bool = false
        
    public init(type: LinkListItemType = .large, headline: LocalizedStringResource, secondary: LocalizedStringResource? = nil, badgeCount: Int? = nil, leadingIcon: Icon? = nil, showNavLink: Bool = true, trailingIcon: Icon? = nil, noDivider: Bool = false, showMarker: Bool = false, isBranded: Bool = false) {
        self.type = type
        self.headline = headline
        self.secondary = secondary
        self.badgeCount = badgeCount
        self.leadingIcon = leadingIcon
        self.showNavLink = showNavLink
        self.trailingIcon = trailingIcon
        self.noDivider = noDivider
        self.showMarker = showMarker
        self.isBranded = isBranded
    }
    
    public var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                if let leadingIcon {
                    leadingIcon.image
                        .resizable()
                        .frame(width: type.iconSize, height: type.iconSize)
                        .accessibilityIdentifier("listLeadingIcon")
                        .if (isBranded) {view in
                            view.foregroundStyle(.brand.icon)
                        }
                }
                VStack(alignment: .leading, space: .spaceSmall) {
                    HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                        Text(headline)
                            .textStyle(type.headlineStyle)
                            .accessibilityIdentifier("listHeadline")
                        if let badgeCount {
                            Image(systemName: "\(badgeCount).circle.fill")
                                .accessibilityIdentifier("badgeCounter")
                        }
                        if showMarker {
                            Circle()
                                .fill(colorTheme.backgroundColor.messageBackgroundError.colorValue)
                                .frame(width: 10, height: 10)
                                .padding(.leading, with: .spaceMedium)
                                .padding(.trailing, with: .spaceSmall)
                                .accessibilityIdentifier("dataPrivacyMarker")
                        }
                        Spacer()
                    }
                    .padding(0)
                    if let secondary {
                        Text(secondary)
                            .textStyle(type.secondaryTextStyle)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .accessibilityIdentifier("listSecondaryText")
                    }
                }
                .padding(0)
                
                if let trailingIcon, !showNavLink {
                    Spacer()
                    trailingIcon.image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .accessibilityIdentifier("listTrailingIcon")
                }
            }
            .frame(maxWidth: .infinity)
            .overlay(alignment: .topTrailing) {
                if showNavLink {
                    Image(icon: .system(type: .arrow_right))
                        .resizable()
                        .frame(width: 24, height: 24)
                }
            }
            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
            .padding(.vertical, with: .spaceLarge)
            .background { Color.clear }
            
            if !noDivider {
                HorizontalDivider()
            }
        }
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    
    ScrollView {
        VStack(spacing: 0) {
            Group {
                Text("Large")
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", showNavLink: false)
                LinkListItem(type: .large, headline: "Lorem Ipsum", showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", badgeCount: 3, showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", badgeCount: 3, showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", badgeCount: 3, showNavLink: true)
                
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true)
                
                LinkListItem(type: .large, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", showNavLink: false, trailingIcon: Icon.system(type: .phone))
                LinkListItem(type: .large, headline: "Lorem Ipsum", badgeCount: 3, showNavLink: false, trailingIcon: Icon.system(type: .phone),  noDivider: true)
                LinkListItem(type: .large, headline: "Lorem Ipsum", badgeCount: 3, showNavLink: false, trailingIcon: Icon.system(type: .phone),  noDivider: true, showMarker: true)
            }
            
            Group {
                Text("Medium")
                
                LinkListItem(type: .medium, headline: "Lorem Ipsum", leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .medium, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .medium, headline: "Lorem Ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true)
            }
            
            Group {
                Text("Small")
                
                LinkListItem(type: .small, headline: "Lorem Ipsum", leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .small, headline: "Lorem Ipsum", secondary: "Secondary text lorem ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true)
                LinkListItem(type: .small, headline: "Lorem Ipsum", badgeCount: 3, leadingIcon: Icon.system(type: .phone), showNavLink: true, noDivider: true)
            }
        }
    }
    .previewFontLoading()
}


extension View {
    func border(width: CGFloat, edges: [Edge], color: Color) -> some View {
        overlay(EdgeBorder(width: width, edges: edges).foregroundColor(color))
    }
}

struct EdgeBorder: Shape {
    var width: CGFloat
    var edges: [Edge]

    func path(in rect: CGRect) -> Path {
        edges.map { edge -> Path in
            switch edge {
            case .top: return Path(.init(x: rect.minX, y: rect.minY, width: rect.width, height: width))
            case .bottom: return Path(.init(x: rect.minX, y: rect.maxY - width, width: rect.width, height: width))
            case .leading: return Path(.init(x: rect.minX, y: rect.minY, width: width, height: rect.height))
            case .trailing: return Path(.init(x: rect.maxX - width, y: rect.minY, width: width, height: rect.height))
            }
        }.reduce(into: Path()) { $0.addPath($1) }
    }
}
