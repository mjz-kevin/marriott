//
//  ExploreQRVView.swift
//  MarriottBooking
//
//  Created by Tao on 2026/3/9.
//  

import SwiftUI
import CommonUI

struct QRVSheetView<Content: View>: View {
    @Environment(\.dismiss) var dismiss
    
    let content: Content
    
    init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }
    
    var body: some View {
        VStack {
            SheetHeaderView(
                noDivider: true,
                rightItem: {
                    Button(
                        action: {
                            dismiss()
                        },
                        label: {
                            Image(icon: .system(type: .clear))
                                .renderingMode(.template)
                                .resizable()
                                .foregroundStyle(.theme.icon.default)
                                .padding(.space.small)
                                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        }
                    )
                },
                titleItem: { EmptyView() }
            )
            
            content
        }
        .background(.theme.background.content)
    }
}

struct ExploreQRVView: View {
    var body: some View {
        VStack(spacing: 0) {
            let imageSize: CGFloat = 40
            Image(icon: .loyalty(type: .verified_rates))
                .renderingMode(.template)
                .resizable()
                .foregroundStyle(.theme.icon.default)
                .frame(width: imageSize, height: imageSize)
            
            Spacer(minLength: .space.large)
            
            Text(.QRV.exploreTitle)
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(.theme.text.default)
            
            Spacer(minLength: .space.large)
            
            Text(.QRV.exploreContent)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
            
            Spacer(minLength: .space.xLarge)
            
            Text(.QRV.exploreDescription)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
            
            Spacer(minLength: .space.large)
        }
        .multilineTextAlignment(.center)
    }
}
