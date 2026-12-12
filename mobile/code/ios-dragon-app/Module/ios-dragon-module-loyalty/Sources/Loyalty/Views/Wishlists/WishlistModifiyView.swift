//
//  WishlistModifiyView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/7/25.
//

import SwiftUI
import CommonData
import CommonUI

struct WishlistModifiyView: View {
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    var wishlist: Wishlist? = nil
    var property: PropertyData? = nil
    
    var completion: (() -> Void)?
    
    var modify: Bool { wishlist != nil }
    
    @State var wishlistName: String = ""
    @State var wishlistNameErrors: String? = nil
    
    init(wishlist: Wishlist? = nil, property: PropertyData? = nil, completion: (() -> Void)? = nil) {
        self.wishlist = wishlist
        self.property = property
        self.completion = completion
    }
    
    @ViewBuilder
    private var wishlistIconView: some View {
        if let imageURL: String = property?.primaryImageUrl {
            AsyncImageView(marriottURL: imageURL, fit: .thumbnail)
                .frame(width: 85, height: 85)
                .accessibilityIdentifier("createWishlistImage")
        } else {
            Image(icon: .system(type: .heart_filled))
                .renderingMode(.template)
                .foregroundStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
                .padding(28)
                .accessibilityIdentifier("createWishlistImage")
        }
    }
    
    var body: some View {
        VStack(space: .spaceLarge) {
            HorizontalDivider()
            ScrollView {
                HStack(alignment: .top, space: .spaceLarge) {
                    StandardCard(cardType: .type9) {
                        wishlistIconView
                    }
                    TextInput(WishlistScreen.WishlistLocalizable.wishlistInputPlaceholder, text: $wishlistName, errorMessage: wishlistNameErrors)
                        .onChange(of: wishlistName, { _, newValue in
                            if newValue.count < 2 || newValue.count > 50 {
                                wishlistNameErrors = WishlistScreen.WishlistLocalizable.wishlistInvalidName.localizedString
                            } else if wishlistEnvironment.hasSameWishlist(for: newValue) && !modify {
                                wishlistNameErrors = WishlistScreen.WishlistLocalizable.wishlistExsitedName.localizedString
                            } else {
                                wishlistNameErrors = nil
                            }
                        })
                        .accessibilityIdentifier("wishlistTextfield")
                    
                }
            }
            .appMargin()
        }
        .scaffold(
            title: (modify ? WishlistScreen.WishlistLocalizable.renameWishlistLabel.localizedString : WishlistScreen.WishlistLocalizable.createWishlistCTALabel.localizedString),
            leading: .dismiss(action: {
                dismiss()
            }),
            actions: [
                .text(WishlistScreen.WishlistLocalizable.saveWishlistButton, action: {
                    Task {
                        if let wishlist {
                            await renameWishlist(wishlist: wishlist)
                        } else {
                            await createWishlist()
                        }
                    }
                })
            ],
            needDismiss: false
        )
        .task {
            self.wishlistName = wishlist?.name ?? property?.contactAddress ?? ""
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .presentationDetents([.medium, .large])
        .background(.theme.background.content)
    }
    
    func createWishlist() async {
        do {
            try await wishlistEnvironment.createWishlist(name: wishlistName, with: property)
            completion?()
            dismiss()
        } catch {
            if case WishlistError.wishlistNameLength = error {
                wishlistNameErrors = WishlistScreen.WishlistLocalizable.wishlistInvalidName.localizedString
            } else if case WishlistError.wishlistNameSame = error {
                wishlistNameErrors = WishlistScreen.WishlistLocalizable.wishlistExsitedName.localizedString
            }
        }
    }
    
    func renameWishlist(wishlist: Wishlist) async {
        do {
            try await wishlistEnvironment.renameWishlist(wishlist, to: wishlistName) {
                completion?()
            }
            dismiss()
        } catch {
            print("Error: \(error)")
        }
    }
}

#Preview("Wishlist Create View", traits: .english, .wishlist) {
    @Previewable @State var showCreateView: Bool = true
    
    VStack {
        Button("Toggle View") { showCreateView.toggle() }
    }
    .sheet(isPresented: $showCreateView) {
        NavigationStack {
            WishlistModifiyView() {
                print("Created!")
            }
        }
    }
}
