//
//  WelcomeNotificaitonSheet.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/16/25.
//

import SwiftUI
import CommonUI
import Common
import Lottie

struct ProfileRefreshNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme
    
    var userName: String = ""
    var phoneNumber: String
    var emailAddress: String?
    
    init(phoneNumber: String, emailAddress: String?) {
        self.phoneNumber = phoneNumber
        self.emailAddress = emailAddress
    }
        
    var body: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        Rectangle()
            .fill(.theme.solidOverlay.modal)
            .overlay(alignment: .bottom) {
                VStack(spacing: 0) {
                    Spacer()
                    VStack(alignment: .center, space: .spaceLarge) {
                        HStack(spacing: 0) {
                            Spacer()
                            Button {
                                notificationNudgeManager.dismissNotification()
                            } label: {
                                Image(icon: .system(type: .clear))
                            }.buttonStyle(.plain)
                                .accessibilityIdentifier("dismissButton")
                                .padding([.top, .trailing], with: .spaceXLarge)
                        }
                        Image.icon(.hospitality(type: .shield), size: .extraLarge)
                        Text(.Main.nudgeProfileRefreshTitle)
                            .textStyle(.titleSmall)
                        Text(.Main.nudgeProfileRefreshMessage)
                            .textStyle(.bodyMedium)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, with: .demiXLarge)
                        
                        HorizontalDivider()
                            .frame(height: 0.5)
                            .padding(.horizontal, with: .demiXLarge)
                            .padding(.top, with: .spaceMedium)
                        
                        HStack(spacing: 0) {
                            VStack(alignment: .leading, spacing: 0) {
                                Text(.Main.nudgeProfileRefreshPersonalInformation)
                                    .textStyle(.subtitleLarge)
                                    .padding(.bottom, with: .spaceSmall)
                                Text(.Main.nudgeProfileRefreshPhoneNumber(phoneNumber: phoneNumber))
                                    .textStyle(.bodyMedium)
                                if let emailAddress {
                                    Text(verbatim: LocalizedStringResource.Main.nudgeProfileRefreshEmailAddress(emailAddress: emailAddress).toString())
                                        .textStyle(.bodyMedium)
                                        .fixedSize(horizontal: false, vertical: true)
                                }
                            }
                            .padding(.horizontal, with: .demiXLarge)
                            .padding(.vertical, with: .spaceMedium)
                            Spacer()
                        }
                        
                        HorizontalDivider()
                            .frame(height: 0.5)
                        
                        VStack(alignment: .center, spacing: 0) {
                            PrimaryButton(.Main.nudgeProfileRefreshCtaConfirm) {
                                notificationNudgeManager.dismissNotification()
                            }
                            .padding(.top, with: .spaceMedium)
                            .padding(.horizontal, with: .demiXLarge)
                            
                            TertiaryButton(.Main.nudgeProfileRefreshCtaEdit, type: .rightIcon(icon: .system(type: .arrow_right))) {
                                notificationNudgeManager.dismissNotification()
                                mainEnvironment.showPersonalInfo()
                            }
                        }
                    }
                    .padding(.bottom, getSafeArea().bottom)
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
                .padding(.top, getSafeArea().top)
                
            }
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .ignoresSafeArea()
    }
}

#Preview {
    CelebrationNotification(type: .birthday(userName: "Brittany", tier: .gold))
        .environment(MainEnvironment())
}
