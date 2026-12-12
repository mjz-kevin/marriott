//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 10/17/25.
//

import SwiftUI

struct WishlistWrapperView<Content: View>: View {
    @State private var showWishlistModal: Bool = false
    @State private var isInWishlist: Bool = false
    @State private var isCheckingWishlist: Bool = false
    
    let propertyId: String
    let content: (_ isInWishlist: Bool, _ showModal: Binding<Bool>) -> Content
    
    var body: some View {
        content(isInWishlist, $showWishlistModal)
            .wishlistFavorite(showWishlistModal: $showWishlistModal,
                              isInWishlist: $isInWishlist,
                              isCheckingWishlist: $isCheckingWishlist,
                              propertyId: propertyId)
    }
}

#Preview {
    WishlistWrapperView(propertyId: "") { isInWishlist, $showModal in
        VStack {
            Text("\(isInWishlist ? "Added" : "Not added")")
                .padding()
        }
        .background(isInWishlist ? Color.green : Color.red)
        .onTapGesture {
            showModal = true
        }
    }
}
