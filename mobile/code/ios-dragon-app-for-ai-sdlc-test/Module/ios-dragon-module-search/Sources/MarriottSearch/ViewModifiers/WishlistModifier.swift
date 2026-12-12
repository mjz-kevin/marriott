//
//  WishlistFavoriteModifier.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/10/10.
//

import SwiftUI
import CommonUI
import CommonData
import UXL

struct WishlistModifier: ViewModifier {
    @Environment(\.snackbar) var snackbar
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(SharedEnvironment.self) var sharedEnvironment
    
    @Binding var showWishlistModal: Bool
    @Binding var isInWishlist: Bool
    
    let propertyId: String
        
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showWishlistModal) {
                if let delegate = sharedEnvironment.delegate {
                    AnyView(delegate.propertyWishlistSelectionView(for: propertyId) { message in
                        Task {
                            await MainActor.run {
                                if let message: String, !message.isEmpty {
                                    snackbar.show(message: message, style: .standard, actions: [
                                        .dismiss,
                                        .button(title: LocalizedStringResource.HotelDetail.wishlistPropertySavedSuccessToastCtaButtonTitle.toString(), action: {
                                            self.showWishlistModal.toggle()
                                        })
                                    ])
                                }
                            }
                            await checkWishlistStatus()
                        }
                    })
                }
            }
            .taskOnChange(of: propertyId, initial: true) { oldValue, newValue in
                await checkWishlistStatus()
            }
            .taskOnChange(of: authEnvironment.altCustomerId, initial: true) { oldValue, newValue in
                await checkWishlistStatus()
            }
    }
    
    private func checkWishlistStatus() async {
        // Check if property is in any wishlist via delegate
        isInWishlist = await sharedEnvironment.delegate?.isPropertyInWishlist(propertyId: propertyId) ?? false
    }
}

extension View {
    func wishlistFavorite(
        showWishlistModal: Binding<Bool>,
        isInWishlist: Binding<Bool>,
        propertyId: String
    ) -> some View {
        modifier(
            WishlistModifier(
                showWishlistModal: showWishlistModal,
                isInWishlist: isInWishlist,
                propertyId: propertyId
            )
        )
    }
}
