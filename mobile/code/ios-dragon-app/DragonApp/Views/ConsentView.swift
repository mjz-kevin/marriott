//
//  ConsentView.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/31/25.
//

import SwiftUI
import Common
import CommonUI

struct ConsentView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var onAccepted: () -> Void
    @State private var showRejectionAlert = false
    @State private var showViewOnlyScreen = false
    
    var body: some View {
        if showViewOnlyScreen {
            viewOnlyScreen
        } else {
            consentForm
        }
    }
    
    var consentViewText: AttributedString {
        let text = LocalizedStringResource.Main.consentViewText
        var attr = AttributedString(localized: text)
        for run in attr.runs {
            if run.link != nil {
                attr[run.range].underlineStyle = .single
            }
        }
        return attr
    }
    
    @ViewBuilder
    var consentForm: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(.Main.consentViewTitle)
                .textStyle(.titleSmall)
            Text(consentViewText)
                .textStyle(.bodySmall)
                .padding(.vertical, with: .demiXLarge)
                .tint(colorTheme.textColor.defaultText.colorValue)
            Spacer()
            PrimaryButton(.Main.consentViewCtaAccept) {
                onAccepted()
            }
            .padding(.bottom, with: .spaceSmall)
            SecondaryButton(.Main.consentViewCtaReject) {
                showRejectionAlert = true
            }
        }
        .foregroundStyle(.theme.text.default)
        .padding(.top, with: .spaceXXLarge)
        .padding(.horizontal, with: .demiXLarge)
        .alert(.Main.consentViewRejectedAlertTitle, isPresented: $showRejectionAlert) {
            Button(.Main.consentViewRejectedAlertCancel) {
                showViewOnlyScreen = true
            }
            Button(.Main.consentViewRejectedAlertOk, role: .cancel) {
                onAccepted()
            }
        } message: {
            Text(.Main.consentViewRejectedAlertMessage)
        }
        .background(.theme.background.content)
    }
    
    @ViewBuilder
    var viewOnlyScreen: some View {
        ScrollView {
            VStack(spacing: 0) {
                Image("view_only_background", bundle: .main)
                    .resizable()
                    .scaledToFit()
                    .frame(maxWidth: .infinity)
                    .overlay {
                        VStack(spacing: 0) {
                            LinearGradient(colors: [Color.black.opacity(0.6), Color.clear], startPoint: .top, endPoint: .bottom)
                            LinearGradient(colors: [Color.clear, Color.black.opacity(0.55), Color.black.opacity(0.55)], startPoint: .top, endPoint: .bottom)
                        }
                    }
                    .overlay {
                        VStack(spacing: 0) {
                            Image("BonvoyLogo", bundle: .main)
                                .resizable()
                                .scaledToFit()
                                .frame(height: 26)
                                .padding(.top, getSafeArea().top)
                                .padding(.top, with: .spaceLarge)
                            
                            Text(.Main.consentViewViewOnlySearchBar)
                                .frame(maxWidth: .infinity)
                                .padding(.horizontal, 48)
                                .padding(.vertical, with: .spaceLarge)
                                .background(.theme.background.content)
                                .clipShape(RoundedRectangle(cornerRadius: 100))
                                .overlay(alignment: .leading) {
                                    Image.icon(.system(type: .search))
                                        .padding(.horizontal, with: .spaceLarge)
                                        .foregroundStyle(.theme.icon.default)
                                }
                                .onTapGesture {
                                    onViewOnlyClick()
                                }
                                .padding(with: .spaceXLarge)
                                .foregroundStyle(.theme.text.alternate)
                            Spacer()
                            
                            VStack(alignment: .leading, spacing: 0) {
                                Text(.Main.consentViewViewOnlyHeaderTitle)
                                    .textStyle(.titleSmall)
                                Text(.Main.consentViewViewOnlyHeaderSubtitle)
                                HStack(space: .spaceLarge) {
                                    SecondaryButton(.Main.consentViewViewOnlyCtaSignIn, type: .smallFill, inverse: true) {
                                        onViewOnlyClick()
                                    }
                                    PrimaryButton(.Main.consentViewViewOnlyCtaJoin, type: .smallFill, inverse: true) {
                                        onViewOnlyClick()
                                    }
                                }
                                .frame(maxWidth: .infinity)
                                .padding(.top, with: .spaceLarge)
                            }
                            .padding(with: .spaceXLarge)
                        }
                        .foregroundStyle(.theme.text.defaultInverse)
                    }
                
                VStack(alignment: .leading, spacing: 0) {
                    Text(.Main.consentViewViewOnlyMemberBenefitsTitle)
                        .textStyle(.subtitleExtraLarge)
                        .padding(.horizontal, with: .spaceXLarge)
                    Text(.Main.consentViewViewOnlyMemberBenefitsMessage)
                        .textStyle(.bodySmall)
                        .padding(.top, with: .spaceMedium)
                        .padding(.horizontal, with: .spaceXLarge)
                    quickActionBar
                    
                    Text(.Main.consentViewViewOnlyBrandsTitle)
                        .textStyle(.subtitleLarge)
                        .padding(.top, with: .spaceXLarge)
                        .padding(.horizontal, with: .spaceXLarge)
                    VStack(space: .demiXLarge) {
                        ForEach(BrandTier.allCases, id: \.rawValue) {
                            brandSection(
                                title: $0.localizedName,
                                brandLogos: BrandLogo.logos(for: $0)
                            )
                        }
                    }
                    .padding(.top, with: .spaceLarge)
                    .padding(.bottom, with: .spaceXLarge)
                    
                    VStack(alignment: .center, spacing: 0) {
                        Text(.Main.consentViewViewOnlyFooterTitle)
                            .textStyle(.subtitleExtraLarge)
                        Text(.Main.consentViewViewOnlyFooterSubtitle)
                            .textStyle(.bodyMedium)
                            .padding(.top, with: .spaceMedium)
                        PrimaryButton(.Main.consentViewViewOnlyFooterCtaJoin, type: .largeWrapContent) {
                            onViewOnlyClick()
                        }
                        .padding(.top, with: .demiXLarge)
                        TertiaryButton(.Main.consentViewViewOnlyFooterCtaSignIn, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                            onViewOnlyClick()
                        }
                        .padding(.top, with: .spaceLarge)
                    }
                    .frame(maxWidth: .infinity)
                    .appMargin()
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, with: .spaceXLarge)
                .padding(.bottom, with: .spaceXXLarge)
                
                Spacer()
            }
            .background(.theme.background.content)
        }
        .ignoresSafeArea()
        .background(.theme.background.content)
        .safeAreaInset(edge: .bottom) {
            MessageSnackbar(item: .init(
                message: LocalizedStringResource.Main.consentViewViewOnlyFooterMessageText.toString(),
                icon: nil,
                duration: .interactive,
                actions: [.button(title: LocalizedStringResource.Main.consentViewViewOnlyFooterMessageCta.toString(), action: {
                    onViewOnlyClick()
                })]
            ))
        }
    }
    
    @ViewBuilder
    var quickActionBar: some View {
        ScrollView(.horizontal) {
            HStack(alignment: .top, space: .spaceLarge) {
                Button(action: {
                    onViewOnlyClick()
                }, label: {
                    CircularQuickActionCardView(
                       icon: .hospitality(type: .wifi),
                       title: .Main.consentViewViewOnlyQuickActionWifi,
                       type: .custom(ColorPaletteToken.LoyaltySolid.memberSolid.colorValue),
                       size: 76
                   )
                })
                Button(action: {
                    onViewOnlyClick()
                }, label: {
                    CircularQuickActionCardView(
                        icon: .loyalty(type: .member_rates),
                        title: .Main.consentViewViewOnlyQuickActionMemberRates,
                        type: .custom(ColorPaletteToken.LoyaltySolid.memberSolid.colorValue),
                        size: 76
                    )
                 })
                 Button(action: {
                     onViewOnlyClick()
                 }, label: {
                    CircularQuickActionCardView(
                        icon: .hospitality(type: .keyless_entry),
                        title: .Main.consentViewViewOnlyQuickActionMobileCheckIn,
                        type: .custom(ColorPaletteToken.LoyaltySolid.memberSolid.colorValue),
                        size: 76
                    )
                  })
                  Button(action: {
                      onViewOnlyClick()
                  }, label: {
                    CircularQuickActionCardView(
                        icon: .loyalty(type: .extra_free_nights),
                        title: .Main.consentViewViewOnlyQuickActionFreeNights,
                        type: .custom(ColorPaletteToken.LoyaltySolid.memberSolid.colorValue),
                        size: 76
                    )
               })
            }
            .padding(.top, with: .spaceLarge)
            .padding(.horizontal, with: .spaceXLarge)
        }
        .scrollIndicators(.hidden)
    }
    
    @ViewBuilder
    func brandSection(
        title: LocalizedStringResource,
        brandLogos: [BrandLogo]
    ) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(title)
                .textStyle(.subtitleMedium)
                .padding(.horizontal, with: .spaceXLarge)
            ScrollView(.horizontal) {
                HStack(space: .spaceLarge) {
                    ForEach(brandLogos, id: \.self) { brand in
                        Button(action: {
                            onViewOnlyClick()
                        }, label: {
                            BrandSelectionTile(logo: brand)
                                .padding(.top, with: .spaceLarge)
                        })
                    }
                }
                .padding(.horizontal, with: .spaceXLarge)
            }
            .scrollIndicators(.hidden)
        }
    }
    
    private func onViewOnlyClick() {
        showViewOnlyScreen = false
    }
}

#Preview {
    ConsentView() {}
}
