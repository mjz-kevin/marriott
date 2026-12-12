//
//  BrandInfoView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/11.
//  

import SwiftUI
import CommonUI

enum DiscoverViewSizeClass {
    case regular
    case compact
}

public struct BrandInfoView: View {
    let title: LocalizedStringResource?
    let bodyText: LocalizedStringResource?
    let primaryButtonText: LocalizedStringResource?
    let secondaryButtontext: LocalizedStringResource?
    let image: Image
    let primaryButtonAction: () -> Void
    let secondaryButtonAction: () -> Void
    
    public init(
        title: LocalizedStringResource? = nil,
        bodyText: LocalizedStringResource? = nil,
        primaryButtonText: LocalizedStringResource? = nil,
        secondaryButtontext: LocalizedStringResource? = nil,
        image: Image,
        primaryButtonAction: @escaping () -> Void = { },
        secondaryButtonAction: @escaping () -> Void = { }
    ) {
        self.title = title
        self.bodyText = bodyText
        self.primaryButtonText = primaryButtonText
        self.secondaryButtontext = secondaryButtontext
        self.image = image
        self.primaryButtonAction = primaryButtonAction
        self.secondaryButtonAction = secondaryButtonAction
    }
    
    public var body: some View {
        ZStack(alignment: .bottom) {
            Color.clear
                .overlay {
                    image.resizable().aspectRatio(contentMode: .fill)
                }
                .clipped()
            
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    if let title {
                        Text(title)
                            .textStyle(.subtitleLarge)
                    }
                        
                    Spacer(minLength: 10)
                    
                    if let secondaryButtontext {
                        TertiaryButton(
                            secondaryButtontext,
                            type: .rightIcon(icon: .system(type: .arrow_forward)),
                            action: secondaryButtonAction
                        )
                    }
                }
                .lineLimit(1)
                .padding(.bottom, with: .spaceSmall)
                
                if let bodyText {
                    Text(bodyText)
                        .textStyle(.bodyExtraSmall)
                        .padding(.bottom, with: .spaceLarge)
                }
                
                if let primaryButtonText {
                    Button(action: primaryButtonAction) {
                        Text(primaryButtonText)
                            .lineLimit(1)
                            .textStyle(.buttonSmall)
                            .padding(.vertical, with: .spaceMedium)
                            .padding(.horizontal, with: .spaceMedium)
                            .frame(maxWidth: .infinity)
                            .background {
                                Blur(style: .systemUltraThinMaterialDark)
                                    .clipShape(Capsule())
                            }
                    }
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.space.large)
            .background(.theme.gradientOverlay.discover)
        }
    }
}

#Preview {
    BrandInfoView(
        title: "艾迪逊酒店",
        bodyText: "创意设计、多彩美馔、精彩娱乐，艾迪逊酒店将生活时尚与豪华品味巧妙相融。",
        primaryButtonText: "探索该品牌",
        secondaryButtontext: "了解品牌",
        image: Image("image_brand_CY", bundle: .module)
    )
}
