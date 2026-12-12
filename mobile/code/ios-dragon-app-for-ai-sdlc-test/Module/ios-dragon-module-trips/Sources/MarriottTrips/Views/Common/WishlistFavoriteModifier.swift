//
//  WishlistFavoriteModifier.swift
//  MarriottTrips
//
//  Created by iwang632 on 2025/10/11.
//


import SwiftUI
import CommonUI
import CommonData

struct WishlistFavoriteModifier: ViewModifier {
    @Environment(\.snackbar) var snackbar
    @Environment(\.viewFetcher) var viewFetcher
    
    @Binding var showWishlistModal: Bool
    @Binding var isInWishlist: Bool
    @Binding var isCheckingWishlist: Bool
    
    var propertyId: String
        
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $showWishlistModal) {
                AnyView(viewFetcher.requestPropertyWishlistSelectionView(for: propertyId) { message in
                    Task {
                        await MainActor.run {
                            if let message: String, !message.isEmpty {
                                snackbar.show(message: message, style: .standard, actions: [
                                    .dismiss,
                                    .button(title: String(localized: Localizable.toastChangeCTAButtonTitle), action: {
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
        isInWishlist = await viewFetcher.requestIsPropertyInWishlist(propertyId: propertyId)
    }
    
    private struct Localizable {
        static var toastChangeCTAButtonTitle: LocalizedStringResource {
            .init(
                "wishlist_property_saved_success_toast_cta_button_title",
                defaultValue: "Change",
                table: "Trip",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title to display on toast after successful saving and removing from wishlist."
            )
        }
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
