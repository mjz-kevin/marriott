//
//  PrimaryButtonView.swift
//  CommonHarnessApp
//
//  Created by iwang632 on 2025/7/23.
//

import SwiftUI
import Common
import CommonUI

struct PrimaryButtonView: View {
    let action: () -> Void = {
        print("Action Pressed")
    }
    
    var body: some View {
        VStack {
            List {
                Group {
                    Section("Loyalty Tier") {
                        ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                            PrimaryButton("\(tier.name)", type: .large, isTier: true, action: action)
                            .environment(\.loyaltyTier, tier)
                        }
                    }
                    Section("Primary Suggestion") {
                            PrimaryButton("Book for tonight?", type: .suggestion(edge: .bottom), action: action)
                    }
                }
                Group {
                    Section("Primary Rounded") {
                        PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), action: action)
                        PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("Add", type: .round, icon: .system(type: .plus), isBranded: true, action: action)
                            .disabled(true)
                    }
                }
                .environment(\.hotelBrand, .marriottHotels)
                
                Section("Primary Large Default ") {
                    PrimaryButton("Primary Large", action: action)
                    PrimaryButton("Primary Branded", isBranded: true, action: action)
                        .environment(\.hotelBrand, .moxyHotels)
                    PrimaryButton("Primary Branded", isBranded: true, action: action)
                }
                .environment(\.hotelBrand, .residenceInn)
                
                Section("Primary Wrap Content Large") {
                    PrimaryButton("Primary Wrap Content Large", type: .largeWrapContent, action: {})
                }
                .environment(\.hotelBrand, .residenceInn)
                
                Section("Primary Large Price") {
                    PrimaryButton("Book Now", currency: .init(amount: 12513.54, currencyCode: "CNY"), action: action)
                }
                Section("Primary Loading") {
                    PrimaryButton("Primary Loading", isLoading: true, action: action)
                    PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: action)
                        .environment(\.hotelBrand, .moxyHotels)
                    PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: action)
                    
                }
                .environment(\.hotelBrand, .renaissanceHotels)
                
                Section("Primary Disabled") {
                    PrimaryButton("Primary Disabled", action: action)
                        .disabled(true)
                }
                
                Group {
                    Section("Primary Medium Default") {
                        PrimaryButton("Primary Medium", type: .medium, action: action)
                        PrimaryButton("Primary Medium", type: .medium, isBranded: true, action: action)
                    }
                    
                    // TODO needs Icon
                    Section("Primary Medium Icon") {
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: action)
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: action)
                            .disabled(true)
                        
                    }
                    
                    Section("Primary Medium Loading") {
                        PrimaryButton("Loading", type: .medium, isLoading: true, action: action)
                        PrimaryButton("Loading", type: .medium, isLoading: true, isBranded: true, action: action)
                    }
                    
                    Section("Primary Medium Disabled") {
                        PrimaryButton("Primary Loading", type: .medium, action: action)
                            .disabled(true)
                    }
                }
                .environment(\.hotelBrand, .moxyHotels)
                
                Group {
                    Section("Primary Small Default") {
                        PrimaryButton("Primary Small", type: .small, action: action)
                    }
                    
                    // TODO needs Icon
                    Section("Primary Small Icon") {
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), action: action)
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), action: action)
                            .disabled(true)
                    }
                    
                    Section("Primary Small Loading") {
                        PrimaryButton("Primary Small", type: .small, isLoading: true, action: action)
                    }
                    
                    Section("Primary Small Disabled") {
                        PrimaryButton("Primary Small", type: .small, action: action)
                            .disabled(true)
                    }
                }
            }
        }
    }
}

#Preview {
    PrimaryButtonView()
        .task {
            Font.registerMarriottFonts()
        }
}
