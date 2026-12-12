//
//  WishlistAddPropertyView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/13/25.
//

import SwiftUI
import CommonData
import CommonUI

enum WishlistEditNavigation: Hashable {
    case createAndAdd(property: PropertyData)
}

extension WishlistEditNavigation: NavigationDestination {
    var view: some View {
        WishlistModifiyView(property: property)
    }
    
    var property: PropertyData {
        switch self {
        case .createAndAdd(let property):
            return property
        }
    }
}

public struct WishlistAddPropertyView: View {
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss

    // Configurable
    var property: PropertyData
    
    // Used to instruct when action is complete.
    var completion: ((String?) -> Void)?
    
    
    private var propertyId: String { property.id }
    
    @State private var wishlistsWithProperties: Set<Wishlist> = .init()
    
    public init(property: PropertyData, completion: ((String?) -> Void)? = nil) {
        self.property = property
        self.completion = completion
    }
    
    func toggleAddWishList(_ wishlist: Wishlist) {
        let containedWishList: Wishlist? = wishlistsWithProperties.first { $0.id == wishlist.id }
        var wishlistTemp: Wishlist = containedWishList ?? wishlist
        let isPropertyInWishList: Bool = propertyIn(wishlist: wishlist)
        if isPropertyInWishList {
            // Remove it
            wishlistTemp.properties.removeAll(where: { $0.id == property.id })
        } else {
            // Add it
            wishlistTemp.properties.append(property)
        }
        
        if let containedWishList: Wishlist {
            wishlistsWithProperties.remove(containedWishList)
        }
        if !wishlist.isTheSameList(with: wishlistTemp) {
            wishlistsWithProperties.insert(wishlistTemp)
        } else {
            wishlistsWithProperties.remove(wishlistTemp)
        }
    }
    
    public var body: some View {
        if wishlistEnvironment.currentWishlists.isEmpty {
            WishlistModifiyView(property: property)
        } else {
            VStack(space:.spaceLarge) {
                HorizontalDivider()
                VStack(alignment: .leading, space: .spaceMedium) {
                    // Create Wishlist
                    NavigationLink(value: WishlistEditNavigation.createAndAdd(property: property)) {
                        HStack(alignment: .center, space: .spaceLarge) {
                            StandardCard(cardType: .type9) {
                                Image(icon: .system(type: .plus))
                                    .renderingMode(.template)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .padding(20)
                                    .accessibilityIdentifier("addWishlistImage")
                            }
                            Text(WishlistScreen.WishlistLocalizable.createWishlistCTALabel)
                                .textStyle(.labelSmall)
                                .accessibilityIdentifier("createWishlistText")
                            Spacer()
                        }
                        .appMargin()
                    }
                    .accessibilityIdentifier("createWishlistButton")
                    
                    ForEach(wishlistEnvironment.currentWishlists) { wishlist in
                        Button {
                            toggleAddWishList(wishlist)
                        } label: {
                            HStack(alignment: .center, space: .spaceLarge) {
                                StandardCard(cardType: .type9) {
                                    VStack {
                                        if let property: PropertyData = wishlist.properties.first,
                                           let imageURL: String = property.primaryImageUrl {
                                            AsyncImageView(marriottURL: imageURL, fit: .thumbnail)
                                                .frame(width: 65, height: 65)
                                                .accessibilityIdentifier("wishlistIcon")
                                        } else {
                                            Image(icon: .system(type: .heart_filled))
                                                .renderingMode(.template)
                                                .foregroundStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
                                                .padding(20)
                                                .accessibilityIdentifier("wishlistIcon")
                                        }
                                    }
                                    .background { colorTheme.backgroundColor.actionTertiary.colorValue }
                                }
                                VStack(alignment: .leading, space: .spaceMedium) {
                                    Text(wishlist.name ?? "")
                                        .textStyle(.labelSmall)
                                        .accessibilityIdentifier("addWishlistPropertyName")
                                    Text(.Wishlists.wishlistSavedPropertiesCount(wishlist.properties.count))
                                        .textStyle(.bodyExtraSmall)
                                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                                        .accessibilityIdentifier("addWishlistPropertyCount")
                                }
                                
                                Spacer()
                                Image.icon(.system(type: propertyIn(wishlist: wishlist) ? .heart_filled : .heart_outline))
                                    .renderingMode(.template)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .accessibilityIdentifier("createWishlistImage")
                            }
                        }
                    }
                    .appMargin()
                    .navigationDestination(for: WishlistEditNavigation.self) { $0.view }
                }
            }
            .scaffold(
                title: WishlistScreen.WishlistLocalizable.saveToWishlistTitle.localizedString,
                leading: .custom(AnyView(EmptyView())),
                actions: [
                    .text(WishlistScreen.WishlistLocalizable.saveToWishlistDoneButton, action: {
                        Task {
                            try await wishlistEnvironment.update(property: property, in: Array(wishlistsWithProperties)) { message in
                                completion?(message)
                            }
                            dismiss()
                        }
                    })
                ],
                needDismiss: false
            )
            .tint(colorTheme.textColor.defaultText.colorValue)
            .presentationDetents([.medium, .large])
            .background(.theme.background.content)
        }
    }
    
    func propertyIn(wishlist: Wishlist) -> Bool {
        let wishListTemp: Wishlist = wishlistsWithProperties.first { $0.id == wishlist.id } ?? wishlist
        return !wishListTemp.properties.filter { $0.id == property.id }.isEmpty
    }
}

#Preview("Wishlist Add Property", traits: .english, .wishlist) {
    @Previewable @State var showWishlistSelect: Bool = true
    @Previewable @Environment(WishlistEnvironment.self) var environment
    VStack {
        Button("Toggle View") { showWishlistSelect.toggle() }
    }
    .sheet(isPresented: $showWishlistSelect) {
        
        NavigationStack {
            
            WishlistAddPropertyView(property: .sample) { message in
                print(message ?? "")
            }
        
        }
        .task {
            try? await environment.handleWishlistFetch()
        }
        .environment(environment)
    }
}
