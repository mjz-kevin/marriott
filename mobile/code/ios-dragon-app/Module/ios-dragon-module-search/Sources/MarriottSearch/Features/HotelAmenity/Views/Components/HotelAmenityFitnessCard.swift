//
//  HotelAmenityCard1.swift
//  MarriottShop
//
//  Created by Tao on 2025/8/19.
//

import SwiftUI
import CommonUI

extension HotelAmenity {
    struct FitnessCard<Content: View>: View {
        @Environment(\.colorTheme) var colorTheme
        
        let title: LocalizedStringResource
        let subtitle: LocalizedStringResource?
        let items: [(name: LocalizedStringResource, content: String)]
        let extraContent: () -> Content
        
        var body: some View {
            VStack(spacing: 0) {
                VStack(alignment: .leading, space: .spaceLarge) {
                    Text(title)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    if let subtitle {
                        Text(subtitle)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                    }
                    
                    ForEach(Array(items.enumerated()), id: \.offset) { (_, element) in
                        VStack(alignment: .leading, space: .spaceSmall) {
                            Text(element.name)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                            Text(element.content)
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.default)
                        }
                    }
                }
                .padding(.vertical, .space.large)
                
                extraContent()
            }
            .safeAreaPadding(.horizontal, .space.large)
            .background(.theme.background.content)
            .clipShape(
                RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
            )
            .shadow(type: .shadow02)
        }
    }

}
