//
//  ExpandableList.swift
//  CommonUI
//
//  Created by Paul Kim on 2/24/25.
//

import SwiftUI

public struct ExpandableList: View {
        
    // Switched from LocalizedStringResource to Text to allow callers to pass in formatted, styled, or interpolated text directly.
    // This provides more flexibility than limiting to static localization keys.
    
    var title: Text?
    var subtitle: Text?
    var bodyText: () -> Text
    var previewLineLimit: Int
    
    public init(
        title: Text? = nil,
        subtitle: Text? = nil,
        previewLineLimit: Int = 2,
        @ViewBuilder bodyText: @escaping () -> Text
    ) {
        self.title = title
        self.subtitle = subtitle
        self.previewLineLimit = previewLineLimit
        self.bodyText = bodyText
    }

    public var body: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            if let title {
                title
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("expandableListTitle")
            }
            
            VStack(alignment: .leading, space: .spaceSmall) {
                if let subtitle {
                    subtitle
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("expandableListsubtitle")
                }
                
                bodyText()
                    .asExpandablePreview(lineLimit: previewLineLimit)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
}


#Preview {
    ExpandableList(
        title: Text("Rate Details"),
        subtitle: Text("Summer Savings")
    ) {
        Text("Offer includes daily self-parking and a late checkout based on availability. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.")
    }
    .previewFontLoading()
}
