//
//  ListBillingInformation.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/7/25.
//

import SwiftUI

public struct PaymentMethodInfo: Identifiable, Hashable, Sendable {
    public let id: String
    public let encodedPaymentMethod: String?
    public var cardNumber: String
    public var cardType: CardType
    public var expirationMonth: Int
    public var expirationYear: Int
    public var cardNickname: String?
    public var primaryCard: Bool = false
    public var postalCode: String?
    public var cardPurposeCode: String?
    public var revisionToken: String
    
    public init(id : String, cardNumber: String, encodedPaymentMethod: String?, cardType: CardType, expirationMonth: Int, expirationYear: Int, cardNickname: String? = nil, primaryCard: Bool = false, postalCode: String? = nil, revisionToken: String, cardPurposeCode: String? = nil) {
        self.id = id
        self.encodedPaymentMethod = encodedPaymentMethod
        self.cardNumber = cardNumber
        self.cardType = cardType
        self.expirationMonth = expirationMonth
        self.expirationYear = expirationYear
        self.cardNickname = cardNickname
        self.primaryCard = primaryCard
        self.postalCode = postalCode
        self.cardPurposeCode = cardPurposeCode
        self.revisionToken = revisionToken
    }
    
    public var creditCardImage: Image {
        switch cardType {
        case .visa:
            return Image("card_visa", bundle: .module)
        case .amex:
            return Image("card_american_express", bundle: .module)
        case .carteBlanche:
            return Image("card_carte_blanche", bundle: .module)
        case .dinersClub:
            return Image("card_diners_club", bundle: .module)
        case .enroute:
            return Image("card_enroute", bundle: .module)
        case .masterCard:
            return Image("card_mastercard", bundle: .module)
        case .airPlus:
            return Image("card_air_plus", bundle: .module)
        case .discover:
            return Image("card_discover", bundle: .module)
        case .unionPay:
            return Image("card_union_pay", bundle: .module)
        case .creditBureau:
            return Image("card_jcb", bundle: .module)
        case .marriottRewardsVisa:
            return Image("card_unidentified", bundle: .module)
        case .coBrand:
            return Image("card_visa_boundless", bundle: .module)
        case .unknown:
            return Image("card_unidentified", bundle: .module)
        }
    }
    
    var toExpirationDate: Date? {
        var components = DateComponents()
        components.year = self.expirationYear
        components.month = self.expirationMonth
        components.day = 1
        components.hour = 0
        components.minute = 0
        components.second = 0
        
        return Calendar.current.date(from: components)
    }
    
    var isExpired: Bool {
       guard let expirationDate = toExpirationDate else {
           return false
       }
       return expirationDate <= Date.now
    }
    
    public var isValid: Bool {
        return !isExpired && !isExpiringSoon
    }
    
    public var cardComments: String {
        if let cardNickname: String {
            return cardNickname
        } else if let cardPurposeCode: String {
            return CardPurposeType(rawValue: cardPurposeCode)?.typeDescription ?? ""
        }
        return ""
    }
    
    var isExpiringSoon: Bool {
        guard let expirationDate = toExpirationDate else {
            return false
        }
        
        let diff = Calendar.current.dateComponents([.day], from: Date.now, to: expirationDate).day
        if let diff = diff {
            return diff < 365
        } else {
            return false
        }
    }
    
    public func expirationDateString(from locale: Locale) -> String? {
        if let toExpirationDate: Date {
            let formatter = DateFormatter()
            formatter.locale = locale
            formatter.setLocalizedDateFormatFromTemplate("MM/yy")
            return formatter.string(from: toExpirationDate)
        }
        return nil
    }
    
    public func errorText(from locale: Locale) -> String? {
        if isExpired {
            return String(localized: LocalizedStringResource("card_expired", defaultValue: "Your card is expired", bundle: .atURL(Bundle.module.bundleURL)))
        } else if isExpiringSoon, let expirationDateString = expirationDateString(from: locale) {
            return String(localized: LocalizedStringResource("card_expiring_soon", defaultValue: "Your card is expiring on", bundle: .atURL(Bundle.module.bundleURL))) +  expirationDateString
        }
        return nil
    }
}

extension Array where Element == PaymentMethodInfo {
    public var expiringSoonCount: Int {
        filter { $0.isExpiringSoon && !$0.isExpired }.count
    }
}

public enum CardPurposeType: String, Sendable, Codable {
    case personal = "P"
    case business = "B"
    case other = "O"
    
    public var typeDescription: String {
        switch self {
        case .personal:
            LocalizedStringResource.cardPurposeTypePersonal.toString()
        case .business:
            LocalizedStringResource.cardPurposeTypeBusiness.toString()
        case .other:
            LocalizedStringResource.cardPurposeTypeOther.toString()
        }
    }
}


public enum CardType: String, Sendable, Codable {
    case amex = "A"
    case carteBlanche = "C"
    case dinersClub = "D"
    case enroute = "E"
    case masterCard = "M"
    case airPlus = "P"
    case discover = "R"
    case visa = "V"
    case unionPay = "UP"
    case creditBureau = "J"
    case marriottRewardsVisa = "MR"
    case unknown = "UNKNOWN"
    case coBrand = "COBRAND"
}

public enum BillingListInformationType {
    case manageCard(PaymentMethodInfo)
    case paymentInformation(PaymentMethodInfo?, showExpirationDate: Bool = true)
    case selectPayment(paymentMethod: PaymentMethodInfo, selected: Bool = false, onSelect: () -> Void)
}

public struct ListBillingInformation: View {
    @Environment(\.locale) var locale: Locale
    var type: BillingListInformationType

    public init(type: BillingListInformationType) {
        self.type = type 
    }
    
    public var body: some View {
        switch type {
        case .manageCard(let paymentMethodInfo):
            ListBillingInformationContent(
                creditCardNumber: paymentMethodInfo.cardNumber,
                cardTypeLabel: (paymentMethodInfo.primaryCard ? LocalizedStringResource("primary_card", bundle: .atURL(Bundle.module.bundleURL)) : nil),
                label1Text: paymentMethodInfo.cardComments,
                label2Text: paymentMethodInfo.isValid ? paymentMethodInfo.expirationDateString(from: locale) : nil,
                errorText: paymentMethodInfo.errorText(from: locale),
                leadingImage: paymentMethodInfo.creditCardImage
                )
        case .paymentInformation(let paymentMethodInfo, let showExpirationDate):
            if let paymentMethodInfo = paymentMethodInfo {
                ListBillingInformationContent(
                    heading: LocalizedStringResource("payment_information", bundle: .atURL(Bundle.module.bundleURL)),
                    creditCardNumber: paymentMethodInfo.cardNumber,
                    label1Text: paymentMethodInfo.cardComments,
                    label2Text: (paymentMethodInfo.isValid && showExpirationDate) ? paymentMethodInfo.expirationDateString(from: locale) : nil,
                    errorText: paymentMethodInfo.errorText(from: locale),
                    leadingImage: paymentMethodInfo.creditCardImage,
                    trailingIcon: nil
                    )
            } else {
                ListBillingInformationContent(
                    heading: LocalizedStringResource("payment_information", bundle: .atURL(Bundle.module.bundleURL)),
                    iconText: LocalizedStringResource("add_payment_method", bundle: .atURL(Bundle.module.bundleURL))
                    )
            }
        case .selectPayment(let paymentMethodInfo, let selected, let action):
            ListBillingInformationContent(
                creditCardNumber: paymentMethodInfo.cardNumber,
                label1Text: paymentMethodInfo.cardComments,
                errorText: paymentMethodInfo.errorText(from: locale),
                buttonLabel: paymentMethodInfo.isExpired ? LocalizedStringResource("remove", bundle: .atURL(Bundle.module.bundleURL)) : LocalizedStringResource("edit", bundle: .atURL(Bundle.module.bundleURL)),
                buttonAction: action,
                leadingImage: paymentMethodInfo.creditCardImage,
                trailingIcon: selected ? Icon.system(type: .check) : nil
            )
        }
    }
}


private struct ListBillingInformationContent: View {
    @Environment(\.colorTheme) var colorTheme
    var heading: LocalizedStringResource? = nil
    var creditCardNumber: String? = nil
    var cardTypeLabel: LocalizedStringResource? = nil
    var label1Text: String? = nil
    var label2Text: String? = nil
    var iconText: LocalizedStringResource? = nil
    var errorText: String? = nil
    var buttonLabel: LocalizedStringResource? = nil
    var buttonAction: (() -> Void)? = nil
    var leadingImage: Image? = nil
    var trailingIcon: Icon? = Icon.system(type: .arrow_right)
    
    public var body: some View {
        if let heading {
            VStack(alignment: .leading, space: .spaceMedium) {
                HStack(alignment: .center, space: .spaceLarge) {
                    Text(heading)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    if let trailingIcon {
                        Spacer()
                        trailingIcon.image
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                    }
                }
                CreditCardInformation(creditCardNumber: creditCardNumber, cardTypeLabel: cardTypeLabel, label1Text: label1Text, label2Text: label2Text, iconText: iconText, buttonLabel: buttonLabel, buttonAction: buttonAction, errorText: errorText, leadingImage: leadingImage)
            }
        }
        else {
            HStack(alignment: .top, space: .spaceSmall) {
                CreditCardInformation(creditCardNumber: creditCardNumber, cardTypeLabel: cardTypeLabel, label1Text: label1Text, label2Text: label2Text, iconText: iconText, buttonLabel: buttonLabel, buttonAction: buttonAction, errorText: errorText, leadingImage: leadingImage)
                if let trailingIcon {
                    trailingIcon.image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                }
            }
        }
    }
}

private struct CreditCardInformation: View {
    @Environment(\.colorTheme) var colorTheme
    var creditCardNumber: String? = nil
    var cardTypeLabel: LocalizedStringResource? = nil
    var label1Text: String? = nil
    var label2Text: String? = nil
    var iconText: LocalizedStringResource? = nil
    var buttonLabel: LocalizedStringResource? = nil
    var buttonAction: (() -> Void)? = nil
    var errorText: String? = nil
    var leadingImage: Image? = nil
    
    public var body: some View {
        HStack(alignment: .top, spacing: 0) {
            if let leadingImage {
                leadingImage
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(height: 24)
                    .padding(.trailing, with: .spaceSmall)
                    .accessibilityIdentifier("cardIcon")
            }
            VStack(alignment: .leading, space: .spaceSmall) {
                if let creditCardNumber {
                    HStack(alignment: .center) {
                        Text("••••")
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .padding(.trailing, with: SpaceToken.spaceSmall)
                            .accessibilityIdentifier("moreDots")
                        Text(creditCardNumber.suffix(4))
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .accessibilityIdentifier("lastFour")
                        Spacer(minLength: SpaceToken.spaceLarge.size)
                        if let cardTypeLabel {
                            Text(cardTypeLabel)
                                .textStyle(.labelExtraSmall)
                                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                                .accessibilityIdentifier("cardTypeLabel")
                        }
                    }.frame(minHeight: 24)
                }
                if let iconText {
                    HStack(alignment: .center, space: .spaceSmall) {
                        Image(icon: Icon.system(type: .information))
                            .resizable()
                            .frame(width: SpaceToken.demiXLarge.size, height: SpaceToken.demiXLarge.size)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .accessibilityIdentifier("cardTypeIcon")
                        Text(iconText)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                            .accessibilityIdentifier("cardIconText")
                    }
                    
                }
                if let label1Text {
                    Text(label1Text)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .accessibilityIdentifier("label1Text")
                }
                if let label2Text {
                    Text(label2Text)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .accessibilityIdentifier("label2Text")
                }
                if let errorText {
                    HStack(alignment: .center, space: .spaceSmall) {
                        Image(icon: .system(type: .alert))
                            .resizable()
                            .frame(width: SpaceToken.spaceLarge.size, height: SpaceToken.spaceLarge.size)
                            .foregroundStyle(colorTheme.textColor.errorText.colorValue)
                            .accessibilityIdentifier("errorIcon")
                        Text(errorText)
                            .textStyle(.errorExtraSmall)
                            .foregroundStyle(colorTheme.textColor.errorText.colorValue)
                            .accessibilityIdentifier("errorText")
                    }
                    
                }
                if let buttonLabel, let buttonAction {
                    TertiaryButton(buttonLabel, verticalPadding: 0, action: buttonAction)
                }
            }
        }
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    let validYear = Calendar.current.component(.year, from: Date()) + 2
    let validMonth = Calendar.current.component(.month, from: Date())
    
    let expiringDate = Date.now.addingTimeInterval(31 * 24 * 60 * 60)
    let expiringYear = Calendar.current.component(.year, from: expiringDate)
    let expiringMonth = Calendar.current.component(.month, from: expiringDate)
    
    let expiredDate = Date.now.addingTimeInterval(-31 * 24 * 60 * 60)
    let expiredYear = Calendar.current.component(.year, from: expiredDate)
    let expiredMonth = Calendar.current.component(.month, from: expiredDate)
    
    let validPaymentMethodInfo = PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: validMonth, expirationYear: validYear, cardNickname: "Purpose or Nickname", primaryCard: true, revisionToken: "1")
//    let validNoNicknamePaymentMethodInfo = PaymentMethodInfo(cardNumber: "12342234", cardType: .visa, expirationMonth: validMonth, expirationYear: validYear, primaryCard: true)
    let expiringSoonPaymentMethodInfo = PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: expiringMonth, expirationYear: expiringYear, cardNickname: "Purpose or Nickname", primaryCard: true, revisionToken: "1")
//    let expiringSoonNoNicknamePaymentMethodInfo = PaymentMethodInfo(cardNumber: "12342234", cardType: .visa, expirationMonth: expiringMonth, expirationYear: expiringYear, cardNickname: "Purpose or Nickname", primaryCard: true)
    let expiredPaymentMethodInfo = PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: expiredMonth, expirationYear: expiredYear, cardNickname: "Purpose or Nickname", primaryCard: true, revisionToken: "1")

    ScrollView {
        VStack {
            ListBillingInformation(type: .manageCard(validPaymentMethodInfo))
            Divider()
            ListBillingInformation(type: .manageCard(expiringSoonPaymentMethodInfo))
            Divider()
            ListBillingInformation(type: .manageCard(expiredPaymentMethodInfo))
            Divider()
            
            ListBillingInformation(type: .paymentInformation(PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: validMonth, expirationYear: validYear, primaryCard: true, revisionToken: "1"), showExpirationDate: false))
            Divider()
            ListBillingInformation(type: .paymentInformation(PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: validMonth, expirationYear: validYear, primaryCard: true, revisionToken: "1")))
            Divider()
            ListBillingInformation(type: .paymentInformation(nil))
            Divider()
            ListBillingInformation(type: .paymentInformation(PaymentMethodInfo(id: "1", cardNumber: "12342234", encodedPaymentMethod: UUID().uuidString, cardType: .visa, expirationMonth: expiringMonth, expirationYear: expiringYear, primaryCard: true, revisionToken: "1")))
            Divider()
            ListBillingInformation(type: .paymentInformation(validPaymentMethodInfo))
            Divider()
            ListBillingInformation(type: .selectPayment(paymentMethod: validPaymentMethodInfo, selected: true, onSelect: {}))
            Divider()
            ListBillingInformation(type: .selectPayment(paymentMethod: expiredPaymentMethodInfo, selected: false, onSelect: {}))
            Divider()
            ListBillingInformation(type: .selectPayment(paymentMethod: expiringSoonPaymentMethodInfo, selected: false, onSelect: {}))
        }.previewLocale("en")
    }
}
