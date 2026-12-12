//
//  WishlistMapAnnotation.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/20.
//

import SwiftUI
import CommonUI

struct WishlistMapAnnotation: View {
    @Binding var isSelected: Bool
    
    var body: some View {
        Button(action: {
            withAnimation(.default) {
                isSelected.toggle()
            }
        }, label: {
            if isSelected {
                WishlistIcon.mapAnnotationSelected.image
                    .resizable()
                    .frame(width: WishlistIcon.mapAnnotationSelected.imageSize.width,
                           height: WishlistIcon.mapAnnotationSelected.imageSize.height)
            } else {
                WishlistIcon.mapAnnotationUnSelected.image
                    .resizable()
                    .frame(width: WishlistIcon.mapAnnotationUnSelected.imageSize.width,
                           height: WishlistIcon.mapAnnotationUnSelected.imageSize.height)
            }
        })
    }
}
