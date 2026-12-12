//
//  LoyaltyCardSheetModifier.swift
//  Loyalty
//
//  Created by mhou516 on 5/19/26.
//

import SwiftUI

enum LoyaltyCardSheetLayout {
    static var maxHeight: CGFloat { UIScreen.main.bounds.height * 0.9 }
    static var height: CGFloat { min(UIScreen.main.bounds.height * 0.78, maxHeight) }
}

private struct LoyaltyCardSheetModifier: ViewModifier {
    @Binding var isPresented: Bool
    let loyaltyEnvironment: LoyaltyEnvironment

    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $isPresented) {
                LoyaltyCardScreen()
                    .environment(loyaltyEnvironment)
                    .frame(maxHeight: .infinity)
                    .presentationDetents([.height(LoyaltyCardSheetLayout.height)])
                    .presentationContentInteraction(.scrolls)
                    .presentationDragIndicator(.hidden)
                    .presentationCornerRadius(30)
            }
    }
}

extension View {
    func loyaltyCardSheet(
        isPresented: Binding<Bool>,
        loyaltyEnvironment: LoyaltyEnvironment
    ) -> some View {
        modifier(LoyaltyCardSheetModifier(isPresented: isPresented, loyaltyEnvironment: loyaltyEnvironment))
    }
}
