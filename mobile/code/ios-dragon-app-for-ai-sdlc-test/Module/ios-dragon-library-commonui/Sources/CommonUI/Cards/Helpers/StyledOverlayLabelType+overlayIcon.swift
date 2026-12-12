//
//  StyledOverlayLabelType.swift
//  CommonUI
//
//  Created by Greg Gruse on 12/6/22.
//  Added by Bain Kennedy on 11/19/24.
//

import Foundation
import Common
import SwiftUI

public extension StyledOverlayLabelType {
    var overlayIcon: Icon {
        switch self {
        case .memberExclusive: Icon.system(type: .lock)
        case .limitedTimeOffer: Icon.hospitality(type: .alarm)
        case .newPromotion: Icon.hospitality(type: .promotion_achieved)
        }
    }
}

public extension StyledOverlayLabel {
    
    enum Tag {
        case text(String)
        case style(StyledOverlayLabelType)
        
        public var title: LocalizedStringResource {
            switch self {
            case .text(let string): .init(stringLiteral: string)
            case .style(let style): style.overlayText
            }
        }
        
        public var icon: Icon? {
            switch self {
            case .text: nil
            case .style(let style): style.overlayIcon
            }
        }
    }
}

public struct StyledOverlayLabel: View {
    @Environment(\.colorTheme) var colorTheme
    
    var tag: Tag
    
    public init(tag: Tag = .style(.memberExclusive)) {
        self.tag = tag
    }
    
    public var body: some View {
        HStack(alignment: .top, spacing: SpaceToken.spaceSmall.size) {
            if let icon = tag.icon {
                Image(icon: icon)
                    .resizable()
                    .frame(width: 12, height: 12)
                    .accessibilityIdentifier("overlayIcon")
            }
            Text(tag.title)
                .accessibilityIdentifier("overlayText")
        }
        .padding(with: .spaceMedium)
        .background {
            colorTheme.solidOverlayColor.overlayBlur.colorValue
        }
        .clipShape(RoundedRectangle(cornerRadius: 8))
        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        .textStyle(.bodyExtraSmall)
        .padding(with: .spaceLarge)
    }
}

public extension View {
    func styledOverlayLabel(_ type: StyledOverlayLabelType = .memberExclusive) -> some View {
        overlay(alignment: .topLeading) {
            StyledOverlayLabel(tag: .style(type))
        }
        .padding()
    }
}

#Preview {
    VStack {
        Image("Preview/Golf", bundle: .module)
            .resizable()
            .frame(height: 187)
            .shadeImageOverlay()
            .clipShape(RoundedRectangle(cornerRadius: 10.0))
            .styledOverlayLabel(.newPromotion)
        
        Image("Preview/Golf", bundle: .module)
            .resizable()
            .frame(height: 187)
            .shadeImageOverlay()
            .clipShape(RoundedRectangle(cornerRadius: 10.0))
            .styledOverlayLabel(.memberExclusive)
    }
}
