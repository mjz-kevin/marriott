//
//  WelcomeNotificaitonSheet.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/16/25.
//

import SwiftUI
import CommonUI
import Lottie
import Common

enum WelcomeNotificationOrigin {
    case trips
    case other
}

struct WelcomeNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme
    
    @State var tracker = Tracker()
    
    var userName: String
    
    let circleSize: CGFloat = 144
    @State var showSheet: Bool = false
    @State var showAllElements: Bool = false
    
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
                        Circle()
                            .fill(.theme.icon.decorativeInverse)
                            .frame(width: circleSize, height: circleSize)
                        
                            .overlay(alignment: .center) {
                                LogoImage(logo: .marriottBonvoy, renderMode: .template)
                                    .foregroundStyle(.white)
                                    .frame(width: 82)
                            }
                            .padding(.bottom, -circleSize / 2)
                            .zIndex(1)
                        
                        VStack(space: .spaceLarge) {
                            Text(.Main.nudgeWelcomeTitle(name: userName))
                                .textStyle(.titleSmall)
                            Text(.Main.nudgeWelcomeMessage)
                                .textStyle(.bodyMedium)
                                .multilineTextAlignment(.center)
                            
                            PrimaryButton(.Main.nudgeWelcomeCta) {
                                notificationNudgeManager.dismissNotification()
                                mainEnvironment.selectedTab = .home
                                // In Android, if create account was triggered by trips, this button navigates to search location screen, since the iOS flow was changed (search hub), this doesn't really apply for the iOS app
                            }
                            .padding(.vertical, with: .demiXLarge)
                        }
                        .padding(.horizontal, with: .spaceXLarge)
                        .padding(.top, with: .demiXLarge)
                        .padding(.top, circleSize / 2)
                        .frame(maxWidth: .infinity)
                        .background(
                            colorTheme.backgroundColor.contentBackground.colorValue
                                .clipShape(.rect(
                                    topLeadingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius,
                                    bottomLeadingRadius: 0,
                                    bottomTrailingRadius: 0,
                                    topTrailingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius
                                ))
                        )
                    }
                    .overlay(alignment: .topTrailing) {
                        Button {
                            notificationNudgeManager.dismissNotification()
                        } label: {
                            Image(icon: .system(type: .clear))
                        }.buttonStyle(.plain)
                            .accessibilityIdentifier("dismissButton")
                            .padding(with: .spaceXLarge)
                            .padding(.top, circleSize / 2)
                    }
                    .ignoresSafeArea(edges: .bottom)
                    .transition(.move(edge: .bottom))
                }
            }
            .overlay {
                if showAllElements {
                    Lottie.LottieView(animation: .named("basic_member_celebration_confetti_10"))
                        .playing(loopMode: .playOnce)
                        .frame(maxWidth: .infinity, alignment: .top)
                        .allowsHitTesting(false)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .ignoresSafeArea()
            .onAppear {
                withAnimation {
                    
                    showSheet = true
                } completion: {
                    showAllElements = true
                }
            }
            
            .onAppear {
                tracker.track(event: "enroll_success_page", channel: .um)
                tracker.enterPage("enroll_success_page", channel: .um)
            }
            .onDisappear {
                tracker.exitPage("enroll_success_page", channel: .um)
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
            WelcomeNotification(userName: "Brittany!")
                .environment(MainEnvironment())
        }
    }
}
