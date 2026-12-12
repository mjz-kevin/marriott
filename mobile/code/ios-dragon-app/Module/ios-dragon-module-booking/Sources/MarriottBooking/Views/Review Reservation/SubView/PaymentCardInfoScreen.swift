//
//  PaymentCardInfoScreen.swift
//  MarriottBooking
//
//  Created by iwang632 on 2026/1/4.
//

import SwiftUI
import CommonUI

struct PaymentCardInfoScreen: View {
    @Environment(\.locale) var locale: Locale
    var paymentInfo: PaymentMethodInfo
    
    var body: some View {
        HStack(alignment: .top, space: .spaceSmall) {
            VStack(alignment: .leading, space: .spaceSmall) {
                HStack(alignment: .center) {
                    paymentInfo.creditCardImage
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 24)
                        .padding(.trailing, with: .spaceSmall)
                        .accessibilityIdentifier("cardIcon")
                    Text("••••")
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .padding(.trailing, with: SpaceToken.spaceSmall)
                        .accessibilityIdentifier("moreDots")
                    Text(paymentInfo.cardNumber.suffix(4))
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("lastFour")
                    Spacer(minLength: SpaceToken.spaceLarge.size)
                }.frame(minHeight: 24)
                if let errorText = paymentInfo.errorText(from: locale) {
                    HStack(alignment: .center, space: .spaceSmall) {
                        Image(icon: .system(type: .alert))
                            .resizable()
                            .frame(width: SpaceToken.spaceLarge.size, height: SpaceToken.spaceLarge.size)
                            .foregroundStyle(.theme.text.error)
                            .accessibilityIdentifier("errorIcon")
                        Text(errorText)
                            .textStyle(.errorExtraSmall)
                            .foregroundStyle(.theme.text.error)
                            .accessibilityIdentifier("errorText")
                    }
                    .padding(.top, .space.small)
                }
            }
            Spacer()
            Text(paymentInfo.cardComments)
                .padding(.top, .space.small)
                .textStyle(.labelExtraSmall)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("label1Text")
        }
    }
}
