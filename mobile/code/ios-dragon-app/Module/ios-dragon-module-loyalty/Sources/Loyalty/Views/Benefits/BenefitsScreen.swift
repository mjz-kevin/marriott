//
//  BenefitsScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/7/24.
//

import SwiftUI
import CommonUI
import CommonData
import MBoxes

struct BenefitsScreen: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.dismiss) var dismiss
    @Environment(\.openURL) var openURL
    
    @State var activeTier: LoyaltyTier?
    @State var cobrandModel: CobrandModel?
    @State private var webURL: URL?
    
    var isFromLoyaltyCard: Bool = false
    init(activeTier: LoyaltyTier?, isFromLoyaltyCard: Bool = false) {
        self._activeTier =  .init(wrappedValue: activeTier)
        self.isFromLoyaltyCard = isFromLoyaltyCard
    }
    
    var body: some View {
        VStack(alignment: .leading) {
            VStack(alignment: .leading, spacing: 32) {
                Button {
                    dismiss()
                } label: {
                    Image(systemName: "arrow.left")
                        .foregroundStyle(.white)
                        .padding(11)
                        .frame(width: 46, height: 46, alignment: .center)
                        .background(Color.black.opacity(0.45))
                        .cornerRadius(8)
                        .blur(radius: 0.1)
                }
                .accessibilityIdentifier("backButton")

                
                ScrollViewReader { value in
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(space: .spaceLarge) {
                            ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                                LoyaltyTierBannerView(
                                    tier: tier,
                                    currentTier: environment.currentTier,
                                    enrollmentDate: environment.guestInformation?.loyaltyInformation.rewards.enrollmentDate
                                )
                                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: 10)
                                .id(tier)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("loyaltyBanner")
                                    
                            }
                        }
                        .fixedSize(horizontal: false, vertical: true)
                        .scrollTargetLayout()
                    }
                    .scrollTargetBehavior(.viewAligned)
                    .task { @MainActor in
                        if isFromLoyaltyCard {
                            try? await Task.sleep(for: .milliseconds(250))
                        } else {
                            await Task.yield()
                        }
                        value.scrollTo(activeTier)
                    }
                    .scrollPosition(id: $activeTier.animation())
                    .accessibilityIdentifier("loyaltyBannerView")
                }
                
                HStack {
                    Spacer()
                    pagingControl
                    Spacer()
                }
                .frame(alignment: .center)
                .padding(.bottom)
                .offset(y: -10)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("pagingControl")
                
            }
            .padding(.bottom)
            .appMargin()
            
            
            ScrollView {
                if let cobrandModel, activeTier == .silver {
                    CreditCardSmallView(
                        imageURL: cobrandModel.imageURL,
                        headlineTitle: cobrandModel.headlineText ?? "",
                        caption: cobrandModel.bodyText,
                        vertical: true
                    ) {
                        if let destination = cobrandModel.destinationURL.flatMap(URL.init(string:)) {
                            openLink(destination)
                        }
                    }
                    .accessibilityIdentifier("cobrandModel")
                    .fixedSize(horizontal: false, vertical: true)
                    .tint(LoyaltyTier.silver.tintColor())
                    .padding(.top, with: .demiXLarge)
                    .appMargin()
                }
                BenefitTileGrid(currentTier: activeTier ?? .member)
                    .padding(.vertical, with: .spaceMedium)
                    .appMargin()
            }
            .mainContentBackground()
            .padding(.top, -30)
            .ignoresSafeArea(edges: .bottom)
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("benefitsTileView")
            .toolbar(.hidden, for: .tabBar)
        }
        .navigationBarBackButtonHidden()
        .background {
            activeTier?.bannerGradientView()
                .ignoresSafeArea(edges: .top)
            background(for: activeTier ?? .member)
                .ignoresSafeArea(edges: [.top])
        }
        .hideBonvoyTabBar()
        .task {
            guard cobrandModel == nil else { return }
            cobrandModel = try? await environment.delegate?.cobrand(Mbox.Name.CNAPP_AccountLoyaltySilverBenefitsCoBrand, mboxParameters: [:], prequalFilter: CobrandModel.PrequalFilter.nonrespath)
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
    
    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
    
    @ViewBuilder
    func background(for tier: LoyaltyTier) -> some View {
        tier.bannerGradientView()
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .animation(.linear, value: activeTier)
    }
    
    func widthHeight(for tier: LoyaltyTier) -> CGFloat {
        activeTier == tier ? 5 : 4
    }
    
    func foreColor(for tier: LoyaltyTier) -> Color {
        activeTier == tier ? .white : .white.opacity(0.7)
    }
    
    var pagingControl: some View {
        HStack {
            ForEach(LoyaltyTier.allCases, id: \.self.rawValue) { tier in
                Button {
                    activeTier = tier
                } label: {
                    Image(systemName: "circle.fill")
                        .resizable()
                        .frame(width: widthHeight(for: tier), height: widthHeight(for: tier))
                        .foregroundStyle(foreColor(for: tier))
                        .accessibilityIdentifier("\(tier)Page")
                }
            }
        }
        .frame(alignment: .center)
    }
}

struct ContentBackgroundModifier: ViewModifier {
    @Environment(\.colorTheme) var colorTheme
    @State var showView: Bool = true
    
    func body(content: Content) -> some View {
        
        ZStack {
            if showView {
                VStack {
                    content
                }
                .background(colorTheme.backgroundColor.contentBackground.colorValue)
                .clipShape(UnevenRoundedRectangle(cornerRadii: RectangleCornerRadii(topLeading: 24, topTrailing: 24)))
            } else {
                Spacer()
            }

        }
        .frame(maxHeight: .infinity)
        .onAppear {
            withAnimation(.spring().delay(0.5)) {
                showView = true
            }
        }
    }
}

extension View {
    @ViewBuilder
    func mainContentBackground() -> some View {
        self.modifier(ContentBackgroundModifier())
    }
}

#Preview(traits: .loyalty, .english) {
    NavigationStack {
        BenefitsScreen(activeTier: .silver)
    }
}

#Preview("Chinese", traits: .loyalty, .chinese) {
    NavigationStack {
        BenefitsScreen(activeTier: .silver)
    }
}
