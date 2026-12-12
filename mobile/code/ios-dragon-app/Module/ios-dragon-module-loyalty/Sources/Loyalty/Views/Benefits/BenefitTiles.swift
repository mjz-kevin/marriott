//
//  BenefitTiles.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/8/24.
//

import SwiftUI
import CommonUI
import CommonData

struct Item: Identifiable {
    var id: UUID = UUID()
    var name: String
}

struct BenefitTileGrid: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    let loyaltyBenefits = LoyaltyBenefits()
    
    var currentTier: LoyaltyTier
    
    @State var selectedBenefit: Benefit?
    
    var currentBenefits: [Benefit] {
        loyaltyBenefits.benefits(for: currentTier)
    }
    
    var isSignedIn: Bool {
        authEnvironment.altCustomerId != nil
    }
    
    static func convert(item: String) -> Item {
        return Item(name: item)
    }

    var body: some View {
        let columns = [
            GridItem(.adaptive(minimum: 100)),
        ]
        
        VStack {
            LazyVGrid(columns: columns, spacing: 0) {
                ForEach(Array(currentBenefits.enumerated()), id: \.element.id ) { index, item in
                    Button(action: {
                        guard isSignedIn else { return }
                        withAnimation {
                            self.selectedBenefit = item
                        }
                    }) {
                        BenefitTileView(benefit: item, currentTier: currentTier)
                            .transition(.asymmetric(insertion: .sequentialInsertion(index: index), removal: .simultaneousRemoval))
                            .padding(.vertical, 10)
                            .scaleEffect(1.0)
                    }
                    .accessibilityIdentifier("benefitsTileButton")
                }
            }
            Spacer()
        }
        .sheetAdaptable(item: $selectedBenefit, content: { benefit in
            BenefitDescriptionView(benefit: benefit, currentTier: currentTier) { ctaLink in
                if let url: URL = .init(string: ctaLink), DidiAuthenticator.isDidiDestinationURL(with: ctaLink) {
                    loyaltyEnvironment.navigateToAuthenticateWebView(url: url)
                } else {
                    loyaltyEnvironment.navigationControl.push(WebNav.externalWebView(url: ctaLink))
                }
                self.selectedBenefit = nil
            }
                .presentationDragIndicator(.visible)
                .presentationCornerRadius(36.0)
        })
    }
}


extension AnyTransition {
    static func sequentialInsertion(index: Int) -> AnyTransition {
        let insertion = AnyTransition.opacity
            .combined(with: .scale(scale: 0.5, anchor: .center))
            .animation(Animation.easeOut.delay(Double(index) * 0.1 + 0.33))
        return insertion
    }

    static var simultaneousRemoval: AnyTransition {
        AnyTransition.opacity
            .combined(with: .scale(scale: 0.5, anchor: .center))
            .animation(.easeIn)
    }
}


#Preview(traits: .loyalty, .chinese) {
    @Previewable @Environment(LoyaltyEnvironment.self) var environment
    @Previewable @State var currentTier: LoyaltyTier = .member
    let tiers: [LoyaltyTier]  = [.member, .silver, .gold, .platinum, .titanium, .ambassador]
    @Bindable var env = environment
    BonvoyNavigationStack(navigationControl: $env.navigationControl) {
        VStack {
            Picker("Tier", selection: $currentTier.animation()) {
                ForEach(tiers, id: \.rawValue) { tier in
                    Text(String(tier.name.first!.uppercased()))
                        .tag(tier)
                }
            }
            .pickerStyle(.segmented)
            
            ScrollView {
                BenefitTileGrid(currentTier: currentTier)
            }
        }
        .navigationDestination(WebNav.self)
    }
}


