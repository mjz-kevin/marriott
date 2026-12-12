//
//  HomeContainerView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/18/25.
//
import SwiftUI
import CommonUI


struct HomeContainerView<HeaderContent: View, ScrollableHeaderContent: View, BodyContent: View>: View {
    var tier: LoyaltyTier = .silver

    var headerContent:  (() -> HeaderContent)? = nil
    var scollableHeaderContent: (() -> ScrollableHeaderContent)? = nil
    var bodyContent: (() -> BodyContent)
    
    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .top) {
                tier.bannerGradient()
                    .ignoresSafeArea(.all)

                
                VStack {
                    headerView
                        .padding(.bottom)
                    ScrollView {
                        scrollableHeaderView
                        bodyView
                    }
                }
                .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
                
            }
        }
    }
    
    @ViewBuilder
    var headerView: some View {
        VStack {
            HStack {
                Text("Christine Florez")
                Spacer()
                Image(systemName: "person")
            }
            .textStyle(.subtitleLarge)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .foregroundStyle(.white)
        
    }
    
    @ViewBuilder
    var scrollableHeaderView: some View {
        VStack {
            
        }
        
    }
    
    @ViewBuilder
    var bodyView: some View {
        VStack {
            Text("The Body View")
            Spacer()
        }
        .padding(.top)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background {
            Color.white.ignoresSafeArea()
        }
            
    
    }
}

extension HomeContainerView where HeaderContent == Never, ScrollableHeaderContent == Never {
    init(tier: LoyaltyTier, bodyContent: @escaping () -> BodyContent) {
        self.tier = tier
        self.bodyContent = bodyContent
    }
}

extension HomeContainerView where HeaderContent == Never {
    init(tier: LoyaltyTier, scrollableHeaderContent: @escaping () -> ScrollableHeaderContent, bodyContent: @escaping () -> BodyContent) {
        self.tier = tier
        self.scollableHeaderContent = scrollableHeaderContent
        self.bodyContent = bodyContent
    }
}

#Preview {
    NavigationStack {
        HomeContainerView(tier: .silver) {
            VStack { Text("Body Content") }
        }
    }
    .previewLocale()
}
