//
//  TripsTabView.swift
//  LoyaltyHarnessApp
//
//  Created for demonstrating wishlist functionality
//

import SwiftUI
import CommonUI
import CommonData
@testable import Loyalty

struct TripsTabView: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.snackbar) var snackbar
    
    @State private var isInWishlist: Bool = false
    @State private var isCheckingWishlist: Bool = false
    @State private var showMessage: String = ""
    
    // Fake property data for testing
    let fakePropertyId = "NYCLX"  // JW Marriott Beijing
    let fakePropertyName = "JW Marriott Hotel Beijing"
    let fakePropertyBrand = "JW Marriott"
    let fakePropertyLocation = "Beijing, China"
    let fakePropertyImageUrl = AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/BJSJS/bjsjs-exterior-0001-hor-clsc.jpg"
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.large) {
                // Header
                Text("My Upcoming Trip")
                    .textStyle(.subtitleMedium)
                    .padding(.horizontal, .spaceRole.appMargin)
                    .padding(.top, .space.large)
                
                // Fake property card
                VStack(alignment: .leading, spacing: 0) {
                    // Property Image
                    AsyncImage(url: URL(string: fakePropertyImageUrl)) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .aspectRatio(16/9, contentMode: .fill)
                                .frame(height: 200)
                                .clipped()
                        case .failure(_):
                            Rectangle()
                                .fill(.gray.opacity(0.2))
                                .frame(height: 200)
                                .overlay {
                                    Image(systemName: "photo")
                                        .font(.largeTitle)
                                        .foregroundStyle(.gray)
                                }
                        case .empty:
                            Rectangle()
                                .fill(.gray.opacity(0.2))
                                .frame(height: 200)
                                .overlay {
                                    ProgressView()
                                }
                        @unknown default:
                            EmptyView()
                        }
                    }
                    .overlay(alignment: .topTrailing) {
                        // Heart button
                        Button {
                            handleWishlistToggle()
                        } label: {
                            ZStack {
                                Circle()
                                    .fill(.white)
                                    .frame(width: 40, height: 40)
                                
                                if isCheckingWishlist {
                                    ProgressView()
                                        .scaleEffect(0.8)
                                } else {
                                    Image(systemName: isInWishlist ? "heart.fill" : "heart")
                                        .font(.system(size: 20))
                                        .foregroundStyle(isInWishlist ? .theme.icon.action : .theme.icon.basic)
                                }
                            }
                        }
                        .padding(.space.medium)
                        .disabled(isCheckingWishlist)
                    }
                    
                    // Property Details
                    VStack(alignment: .leading, spacing: .space.small) {
                        Text(fakePropertyBrand)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.alternate)
                        
                        Text(fakePropertyName)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                        
                        HStack(spacing: .space.small) {
                            Image(systemName: "location.fill")
                                .font(.caption)
                                .foregroundStyle(.theme.text.alternate)
                            Text(fakePropertyLocation)
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                        
                        // Booking details
                        HStack {
                            VStack(alignment: .leading, spacing: .space.small) {
                                Text("Check-in")
                                    .textStyle(.labelSmall)
                                    .foregroundStyle(.theme.text.alternate)
                                Text("Jan 15, 2025")
                                    .textStyle(.bodyMedium)
                                    .foregroundStyle(.theme.text.default)
                            }
                            
                            Spacer()
                            
                            VStack(alignment: .leading, spacing: .space.small) {
                                Text("Check-out")
                                    .textStyle(.labelSmall)
                                    .foregroundStyle(.theme.text.alternate)
                                Text("Jan 18, 2025")
                                    .textStyle(.bodyMedium)
                                    .foregroundStyle(.theme.text.default)
                            }
                            
                            Spacer()
                        }
                        .padding(.top, .space.medium)
                    }
                    .padding(.space.large)
                }
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: 12))
                .padding(.horizontal, .spaceRole.appMargin)
                
                // Instructions
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text("Wishlist Testing")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                    
                    Text("• Tap the heart button to add/remove this property from wishlists")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                    
                    Text("• When filled, the property is in at least one wishlist")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                    
                    Text("• This demonstrates cross-module wishlist functionality")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                    
                    Text("Property ID: \(fakePropertyId)")
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .padding(.top, .space.small)
                }
                .padding(.spaceRole.appMargin)
                .padding(.top, .space.large)
                
                Spacer()
            }
        }
        .task {
            await checkWishlistStatus()
        }
        .onChange(of: showMessage) { oldValue, newValue in
            if !newValue.isEmpty {
                snackbar.show(message: newValue, style: .standard, actions: [
                    .dismiss,
                    .button(title: WishlistScreen.WishlistLocalizable.toastChangeCTAButtonTitle.localizedString, action: {
                        mainEnvironment.showingWishlistModal.toggle()
                    })
                ])
            }
        }
    }
    
    private func checkWishlistStatus() async {
        isCheckingWishlist = true
        defer { isCheckingWishlist = false }
        
        // Check if property is in any wishlist via delegate
        // We need to implement this in the loyalty module
        // For now, just set to false
        isInWishlist = await mainEnvironment.isPropertyInWishlist(propertyId: fakePropertyId)
    }
    
    private func handleWishlistToggle() {
        // Call the delegate to show wishlist selection
        mainEnvironment.launchWishlistExperience(propertyId: fakePropertyId) { message in
            self.showMessage = message ?? ""
            Task {
                await checkWishlistStatus()
            }
        }
    }
}

#Preview {
    NavigationStack {
        TripsTabView()
            .navigationTitle("My Trips")
    }
    .previewMainEnvironment()
}
