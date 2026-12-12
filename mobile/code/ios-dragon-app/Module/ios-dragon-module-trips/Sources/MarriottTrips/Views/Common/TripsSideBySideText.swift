//
//  TripsSideBySideText.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/18.
//

import SwiftUI
import CommonUI

struct TripsSideBySideText: View {
    typealias TextStyle = TextStyleModifier.Style
    let leadingText: LocalizedStringResource
    let trailingText: LocalizedStringResource
    let textStyle: TextStyle
    let themeStyle: ThemeStyle
    
    public init(leadingText: LocalizedStringResource,
                trailingText: LocalizedStringResource,
                textStyle: TextStyle = .bodyMedium,
                themeStyle: ThemeStyle = .text.default) {
        self.leadingText = leadingText
        self.trailingText = trailingText
        self.textStyle = textStyle
        self.themeStyle = themeStyle
    }
        
    var body: some View {
        HStack(space: .spaceLarge) {
            Text(leadingText)
                .textStyle(textStyle)
                .foregroundStyle(themeStyle)
                .frame(maxWidth: .infinity, alignment: .leading)
            Spacer()
            Text(trailingText)
                .textStyle(textStyle)
                .foregroundStyle(themeStyle)
                .frame(alignment: .trailing)
        }
    }
}

#Preview {
    TripsSideBySideText(leadingText: "leading",
                   trailingText: "trailing",
                   textStyle: .bodySmall,
                   themeStyle: .theme.text.alternate
    )
    .padding()
    .previewFontLoading()
}
