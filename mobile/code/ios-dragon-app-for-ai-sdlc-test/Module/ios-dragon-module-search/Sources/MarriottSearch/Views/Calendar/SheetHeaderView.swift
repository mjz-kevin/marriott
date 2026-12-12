//
//  Untitled.swift
//  MarriottShop
//
//  Created by mai092 on 2025/6/5.
//

import SwiftUI
import CommonUI
import Common

struct SheetHeaderView<LeftItem: View, RightItem: View, TitleItem: View>: View {
    var noDivider: Bool
    var showDragIndicator: Bool
    var leftItem: () -> LeftItem
    var rightItem: () -> RightItem
    var titleItem: () -> TitleItem
    
    init(
        noDivider: Bool = false,
        showDragIndicator: Bool = true,
         @ViewBuilder leftItem: @escaping () -> LeftItem = { EmptyView() },
         @ViewBuilder rightItem: @escaping () -> RightItem = { EmptyView() },
         @ViewBuilder titleItem: @escaping () -> TitleItem
    ) {
        self.noDivider = noDivider
        self.showDragIndicator = showDragIndicator
        self.leftItem = leftItem
        self.rightItem = rightItem
        self.titleItem = titleItem
    }

    var body: some View {
        VStack {
            ZStack {
                HStack {
                    leftItem()
                    Spacer()
                    rightItem()
                }
                titleItem()
                    .frame(maxWidth: .infinity)
                    .multilineTextAlignment(.center)
                    .layoutPriority(1)
            }
            .foregroundStyle(.theme.text.default)
            .frame(height: 40)
            .padding(.top, .space.demiLarge)
            .padding(.horizontal, .spaceRole.appMargin)
            .if(showDragIndicator) {
                $0.presentationDragIndicator(.visible)
            }
            
            if !noDivider {
                HorizontalDivider()
            }
        }
    }
}

#Preview {
    Color.clear
        .sheetAdaptable(isPresented: .constant(true)) {
            VStack {
                SheetHeaderView {
                    Image(icon: .system(type: .clear))
                } rightItem: {
                    Text("Edit")
                        .textStyle(.subtitleMedium)
                } titleItem: {
                    Text("Title")
                        .textStyle(.subtitleMedium)
                }
            }
            Color.gray
                .frame(height: 100)
                .padding(.horizontal, .spaceRole.appMargin)
        }
        .previewLocale()
}
