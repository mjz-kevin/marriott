//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/16/25.
//

import SwiftUI

public struct ImagePagination: View {
    var currentPage: Int
    var pageCount: Int
    var action: () -> Void
    
    public init(currentPage: Int, pageCount: Int, action: @escaping () -> Void) {
        self.currentPage = currentPage
        self.pageCount = pageCount
        self.action = action
    }
    
    public var body: some View {
        Button {
            action()
        } label: {
            HStack(alignment: .center, space: .spaceSmall) {
                Image.icon(.system(type: .photo_gallery), size: .custom(size: CGSize(width: 20, height: 20)))
                Text("\(currentPage)/\(pageCount)")
                    .textStyle(.overline)
            }
            .foregroundStyle(.theme.text.defaultInverse)
        }
    }
}

#Preview {
    VStack {
        ImagePagination(currentPage: 1, pageCount: 64) {}
    }
    .frame(maxWidth: .infinity, maxHeight: .infinity)
    .background(Color.black)
}
