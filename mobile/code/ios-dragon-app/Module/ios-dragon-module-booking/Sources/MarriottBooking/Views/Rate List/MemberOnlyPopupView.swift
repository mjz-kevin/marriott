//
//  MemberOnlyPopupView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/10/27.
//

import SwiftUI
import CommonUI

struct MemberOnlyPopup: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.dismiss) var dismiss
    var body: some View {
        VStack {
            HStack {
                Spacer()
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                }
            }
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, .space.large)
            HorizontalDivider()
                .padding(.horizontal, -.spaceRole.appMargin)
            VStack(alignment: .center, spacing: .space.large) {
                Image(icon: .loyalty(type: .member_rates))
                    .resizable()
                    .frame(width: 40, height: 40)
                Text(.memeberExclusivePrice)
                    .textStyle(.titleSmall)
                    .foregroundStyle(.theme.text.default)
                Text(.memberOnlyRate)
                    .textStyle(.bodyMedium)
                    .multilineTextAlignment(.center)
                HorizontalDivider()
                    .padding(.horizontal, -.spaceRole.appMargin)
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .foregroundStyle(.theme.text.default)
        .background(.theme.background.content)
        .safeAreaInset(edge: .bottom, content: {
            VStack(alignment: .center, spacing: .space.large) {
                PrimaryButton(.joinMarriottBonvoy) {
                    authEnvironment.launchEnrollment()
                }
                TertiaryButton(.signInText, type: .rightIcon(icon: .system(type: .arrow_forward)), inverse: true) {
                    authEnvironment.launchSignIn()
                }
            }
            .padding(.top, .spaceRole.cardMarginDefault)
            .padding(.horizontal, .spaceRole.appMargin)
        })
    }
}

struct QRVMemberPopup: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.dismiss) var dismiss
    var body: some View {
        VStack {
            HStack {
                Spacer()
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                }
            }
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, .space.large)
            
            VStack(alignment: .center, spacing: .space.large) {
                Text(.QRV.joinSheetTitle)
                    .textStyle(.subtitleExtraLarge)
                    .foregroundStyle(.theme.text.default)
                Text(.QRV.joinSheetSubtitle)
                    .textStyle(.bodyMedium)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.theme.text.default)
                HorizontalDivider()
                    .padding(.horizontal, -.spaceRole.appMargin)
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .foregroundStyle(.theme.text.default)
        .background(.theme.background.content)
        .safeAreaInset(edge: .bottom, content: {
            VStack(alignment: .center, spacing: .space.large) {
                PrimaryButton(.signInText) {
                    authEnvironment.launchSignIn()
                }
                TertiaryButton(.joinMarriottBonvoy, type: .rightIcon(icon: .system(type: .arrow_forward)), inverse: true) {
                    authEnvironment.launchEnrollment()
                }
            }
            .padding(.top, .spaceRole.cardMarginDefault)
            .padding(.horizontal, .spaceRole.appMargin)
        })
    }
}

#Preview {
    @Previewable @State var isPresented: Bool = false
    
    Button(action: {
        isPresented.toggle()
    }, label: {
        Text("Show Sheet")
    })
        .sheetAdaptable(isPresented: $isPresented) {
            MemberOnlyPopup()
        }
}
