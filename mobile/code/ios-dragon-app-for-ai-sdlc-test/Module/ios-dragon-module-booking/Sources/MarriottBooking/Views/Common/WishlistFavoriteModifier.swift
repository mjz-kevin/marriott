//
//  WishlistFavoriteModifier.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/10/10.
//

import SwiftUI
import CommonUI
import CommonData

struct WishlistFavoriteModifier: ViewModifier {
    @Environment(\.snackbar) var snackbar
    @Environment(DataStore.self) var dataStore
    
    @Binding var showWishlistModal: Bool
    @Binding var isInWishlist: Bool
    @Binding var isCheckingWishlist: Bool
    
    var propertyId: String
        
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showWishlistModal) {
                AnyView(dataStore.requestPropertyWishlistSelectionView(for: propertyId) { message in
                    Task {
                        await MainActor.run {
                            if let message: String, !message.isEmpty {
                                snackbar.show(message: message, style: .standard, actions: [
                                    .dismiss,
                                    .button(
                                        title: LocalizedStringResource.ReviewReservation.wishlistPropertySavedSuccessToastCtaButtonTitle.toString(),
                                        action: {
                                        self.showWishlistModal.toggle()
                                    })
                                ])
                            }
                        }
                        await checkWishlistStatus()
                    }
                })
            }
            .task {
                await checkWishlistStatus()
            }
    }
    
    private func checkWishlistStatus() async {
        isCheckingWishlist = true
        defer { isCheckingWishlist = false }
        
        // Check if property is in any wishlist via delegate
        isInWishlist = await dataStore.requestIsPropertyInWishlist(propertyId: propertyId)
    }
}

extension View {
    func wishlistFavorite(showWishlistModal: Binding<Bool>,
                          isInWishlist: Binding<Bool>,
                          isCheckingWishlist: Binding<Bool>,
                          propertyId: String) -> some View {
        modifier(WishlistFavoriteModifier(showWishlistModal: showWishlistModal,
                                          isInWishlist: isInWishlist,
                                          isCheckingWishlist: isCheckingWishlist,
                                          propertyId: propertyId))
    }
}
