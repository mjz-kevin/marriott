//
//  WishlistSelectionView.swift
//  LoyaltyHarnessApp
//
//  Simplified wishlist selection for testing cross-module functionality
//

import SwiftUI
import CommonUI
import CommonData
import Loyalty
import UXL

struct WishlistSelectionView: View {
    @Environment(AuthEnvironment.self) var authEnvironment
    
    let propertyId: String
    var completion: ((String?) -> Void)?
    
    private var property: PropertyData {
        PropertyData.property(with: propertyId)
    }
    
    var body: some View {
        // Show the actual WishlistAddPropertyView
        if authEnvironment.guestDataState.guestData == nil {
            BonvoyNavigationStack {
                WishlistNonLoginView()
            }
        } else {
            BonvoyNavigationStack {
                WishlistAddPropertyView(property: property) { message in
                    completion?(message)
                }
            }
        }
    }
}

struct WishlistNonLoginView: View {
    @Environment(AuthEnvironment.self) var authEnvironment
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        VStack(alignment: .center, spacing: .space.xLarge) {
            Text(LocalizedStringResource.Main.wishlistSaveThisProperty)
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(.theme.text.default)
            Text(LocalizedStringResource.Main.wishlistSigninToSavePropertyMessage)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
            PrimaryButton(LocalizedStringResource.Main.consentViewViewOnlyFooterCtaJoin) {
                dismiss()
                authEnvironment.launchEnrollment()
            }
            TertiaryButton(LocalizedStringResource.Main.consentViewViewOnlyFooterCtaSignIn, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                dismiss()
                authEnvironment.launchSignIn()
            }
            .padding(.bottom, .space.large)
        }
        .background(.theme.background.content)
        .appMargin()
        .scaffold(title: "")
        .presentationDetents([.fraction(0.4)])
        .presentationCornerRadius(30)
        .presentationDragIndicator(.visible)
    }
}

extension PropertyData {
    public static func property(with propertyId: String) -> PropertyData {
        PropertyData(
            id: propertyId,
            name: "",
            contact: nil,
            brandCode: "",
            brandName: "",
            reviewCount: 0,
            starRating: 0,
            gmtOffset: "",
            currency: "",
            openingDate: "",
            newProperty: false,
            latitude: 0,
            longitude: 0,
            maxNumberInRooms: 0,
            mobileKeyEnabled: false,
            bookable: true,
            hasSpa: true,
            hasGolf: true,
            hasFitness: true,
            isResort: true,
            hasUniquePropertyLogo: false,
            imagesByCategory: [:],
            matchingSearchFacets: [""],
            descriptions: [],
            acceptedPaymentMethods: nil
        )
    }
}

#Preview {
    NavigationStack {
        WishlistSelectionView(propertyId: "BJSJS")
    }
}
