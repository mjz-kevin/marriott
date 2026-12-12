//
//  WelcomeNotificaitonSheet.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/16/25.
//

import SwiftUI
import Common
import CommonUI

struct AnnualEliteProgramNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.appConfig) var appConfig
    
    var tier: LoyaltyTier
    var currentYear: Int {
        Calendar.current.component(.year, from: Date())
    }
    @State var showCreditCardWebView: Bool = false
    @State var showSheet: Bool = false
    
    var body: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        
        Rectangle()
            .fill(Color.clear)
            .background {
                if showSheet {
                    Rectangle()
                        .fill(.theme.solidOverlay.modal)
                        .transition(.opacity)
                }
            }
            .overlay(alignment: .bottom) {
                if showSheet {
                    VStack(spacing: 0) {
                        VStack(alignment: .leading, spacing: 0) {
                            HStack(space: .spaceLarge) {
                                HStack(spacing: 0) {
                                    Spacer()
                                    Button {
                                        notificationNudgeManager.dismissNotification()
                                    } label: {
                                        Image(icon: .system(type: .clear))
                                    }.buttonStyle(.plain)
                                        .accessibilityIdentifier("dismissButton")
                                        .padding(.bottom, with: .demiXLarge)
                                }
                                
                            }
                            OverlayTagView(icon: .hospitality(type: .calendar), text: .Main.nudgeAnnualEliteTag, isFullCornerRadius: true)
                                .padding(.bottom, with: .demiXLarge)
                            
                            Text(.Main.nudgeAnnualEliteTitle(year: String(currentYear)))
                                .textStyle(.titleSmall)
                                .padding(.bottom, with: .spaceDemiLarge)
                            
                            Text(.Main.nudgeAnnualEliteMessage1(currentYear: String(currentYear), nextYear: String(currentYear + 1)))
                                .textStyle(.bodyMedium)
                        }
                        .foregroundStyle(.theme.text.defaultInverse)
                        .padding(.horizontal, with: .spaceXLarge)
                        .padding(.vertical, with: .demiXLarge)
                        .background {
                            tier.bannerGradientView()
                                .scaleEffect(x: -1)
                        }
                        .clipped()
                        
                        VStack(alignment: .leading, space: .spaceLarge) {
                            Text(.Main.nudgeAnnualEliteMessage2)
                                .textStyle(.bodyMedium)
                            Button(action: {
                                notificationNudgeManager.dismissNotification()
                                mainEnvironment.showPromotionsAndOffers()
                            }, label: {
                                LinkListItem(headline: .Main.nudgeAnnualEliteCta1, leadingIcon: .hospitality(type: .tag))
                            })
                            Button(action: {
                                notificationNudgeManager.dismissNotification()
                                showCreditCardWebView = true
                            }, label: {
                                LinkListItem(headline: .Main.nudgeAnnualEliteCta2, leadingIcon: .system(type: .key_station), noDivider: true)
                            })
                        }
                        .padding(.horizontal, with: .spaceXLarge)
                        .padding(.top, with: .demiXLarge)
                    }
                    .foregroundStyle(.theme.text.default)
                    .background(
                        colorTheme.backgroundColor.contentBackground.colorValue
                    )
                    .clipShape(.rect(
                        topLeadingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius,
                        bottomLeadingRadius: 0,
                        bottomTrailingRadius: 0,
                        topTrailingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius
                    ))
                    .transition(.move(edge: .bottom))
                }
            }
            .sheet(isPresented: $showCreditCardWebView) {
                WrappedWebView(url: URL(string: appConfig.link(for: .creditCardsUrl)!)!)
            }
            .onAppear {
                withAnimation {
                    showSheet = true
                }
            }
    }
}

#Preview {
    @Previewable @State var display = false
    VStack {
        PrimaryButton("show", action: {
            display = true
        })
    }
    .frame(maxWidth: .infinity, maxHeight: .infinity)
    .overlay {
        if display {
            AnnualEliteProgramNotification(tier: .gold)
                .environment(MainEnvironment())
        }
    }
}
