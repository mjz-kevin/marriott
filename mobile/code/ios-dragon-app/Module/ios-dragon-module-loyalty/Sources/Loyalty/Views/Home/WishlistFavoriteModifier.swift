//
//  WishlistFavoriteModifier.swift
//  Loyalty
//
//  Created by iwang632 on 2025/10/15.
//


import SwiftUI
import CommonUI
import CommonData

struct WishlistFavoriteModifier: ViewModifier {
    @Environment(\.snackbar) var snackbar
    @Binding var selectedProperty: PropertyData?
        
    func body(content: Content) -> some View {
        content
            .sheet(item: $selectedProperty) { property in
                NavigationStack {
                    WishlistAddPropertyView(property: property) { message in
                        if let message: String, !message.isEmpty {
                            snackbar.show(message:  message, style: .standard, actions: [
                                .dismiss,
                                .button(title: WishlistScreen.WishlistLocalizable.toastChangeCTAButtonTitle.localizedString, action: {
                                    self.selectedProperty = property
                                })
                            ])
                        }
                    }
                }
            }
    }
}

extension View {
    func wishlistFavorite(selectedProperty: Binding<PropertyData?>) -> some View {
        modifier(WishlistFavoriteModifier(selectedProperty: selectedProperty))
    }
}
