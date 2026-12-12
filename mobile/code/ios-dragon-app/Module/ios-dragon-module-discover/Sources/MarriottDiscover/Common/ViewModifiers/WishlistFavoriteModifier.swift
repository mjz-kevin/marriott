//
//  WishlistFavoriteModifier.swift
//  MarriottShop
//
//  Created by iwang632 on 2025/10/10.
//

import SwiftUI
import CommonUI
import CommonData

struct WishlistFavoriteModifier: ViewModifier {
    @Environment(\.snackbar) var snackbar
    
    @Binding var showWishlistModal: Bool
    @Binding var isInWishlist: Bool
    @Binding var isCheckingWishlist: Bool
    
    var wishlistManager: PropertyWishlistManager?
    var propertyId: String
        
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showWishlistModal) {
                if let wishlistManager: PropertyWishlistManager {
                    AnyView(wishlistManager.propertyWishlistSelectionView(for: propertyId) { message in
                        if let message, !message.isEmpty {
                            Task { @MainActor in
                                snackbar.show(message: message, style: .standard, actions: [
                                    .dismiss,
                                    .button(title: String(localized: "wishListChangeCTAButtonTitle", table: "Discover", bundle: .module), action: {
                                        self.showWishlistModal.toggle()
                                    })
                                ])
                            }
                        }
                        Task {
                            await checkWishlistStatus()
                        }
                    })
                }
            }
            .task {
                await checkWishlistStatus()
            }
    }
    
    private func checkWishlistStatus() async {
        isCheckingWishlist = true
        defer { isCheckingWishlist = false }
        
        // Check if property is in any wishlist via delegate
        if let wishlistManager: PropertyWishlistManager {
            // We need to implement this in the loyalty module
            // For now, just set to false
            isInWishlist = await wishlistManager.isPropertyInWishlist(propertyId: propertyId)
        }
    }
}

extension View {
    func wishlistFavorite(
        showWishlistModal: Binding<Bool>,
        isInWishlist: Binding<Bool>,
        isCheckingWishlist: Binding<Bool>,
        manager: PropertyWishlistManager?,
        propertyId: String
    ) -> some View {
        modifier(
            WishlistFavoriteModifier(
                showWishlistModal: showWishlistModal,
                isInWishlist: isInWishlist,
                isCheckingWishlist: isCheckingWishlist,
                wishlistManager: manager,
                propertyId: propertyId
            )
        )
        .snackbarContainer()
    }
}
