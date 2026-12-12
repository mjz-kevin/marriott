//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 10/10/25.
//

import SwiftUI
import Common

public struct BaseCreditCardInput: View {
    @Binding var cardNumber: String
    @Binding var expirationMonth: Int?
    @Binding var expirationYear: Int?
    @Binding var selectedCreditCardTypeCode: String
    var creditCardTypes: [PickerData] = [PickerData(key: "", label: "")]
    
    
    @State var expirationDate: String
    
    @State var cardNumberError: String?
    @State var cardTypeError: String?
    @State var expirationDateError: String?
    
    @State var cardNumberChanged: Bool = false
    @State var cardTypeChanged: Bool = false
    @State var expirationDateChanged: Bool = false
    
    var showErrors: Bool = false
    var isValid: ((Bool) -> Void)?
    
    @FocusState var cardNumberFocused: Bool
    @FocusState var expiratoinDateFocused: Bool
    
    public init(
        cardNumber: Binding<String>,
        expirationMonth: Binding<Int?>,
        expirationYear: Binding<Int?>,
        selectedCardTypeCode: Binding<String>,
        creditCardTypes: [PickerData],
        showErrors: Bool,
        isValid: ((Bool) -> Void)? = nil
    ) {
        self._cardNumber = cardNumber
        self._expirationMonth = expirationMonth
        self._expirationYear = expirationYear
        self._selectedCreditCardTypeCode = selectedCardTypeCode
        self.creditCardTypes = creditCardTypes
        if let month = expirationMonth.wrappedValue, let year = expirationYear.wrappedValue {
            self.expirationDate =  "\(String(format: "%02d", month))/\(String(year).suffix(2))"
        } else {
            self.expirationDate = ""
        }
        self.showErrors = showErrors
        self.isValid = isValid
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            TextInput(.paymentMethodCardNumber,
                      text: $cardNumber,
                      errorMessage: cardNumberError)
                .keyboardType(.asciiCapableNumberPad)
                .submitLabel(.done)
                .focused($cardNumberFocused)
                .onChange(of: cardNumberFocused) {
                    if !cardNumberChanged {
                        cardNumberChanged = true
                        cardNumber = ""
                    }
                }
                .onChange(of: cardNumber) { _, newValue in
                    if cardNumberChanged {
                        let formattedCardNumber = formatCreditCardNumber(cardNumber: newValue, cardTypeCode: selectedCreditCardTypeCode)
                        if formattedCardNumber != cardNumber {
                            cardNumber = formattedCardNumber
                        }
                        selectedCreditCardTypeCode = detectCreditCardType(cardNumber: newValue)?.rawValue ?? ""
                    }
                    validateCardNumber()
                }
                .foregroundStyle(.theme.text.default)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("creditCardInput")
            
            PickerInput(.paymentMethodCardType,
                        value: $selectedCreditCardTypeCode,
                        errorMessage: cardTypeError,
                        options: creditCardTypes,
                        optionSelectionType: .table
            )
            .onChange(of: selectedCreditCardTypeCode) { _, newValue in
                cardTypeChanged = true
                if cardNumberChanged {
                    let formattedCardNumber = formatCreditCardNumber(cardNumber: cardNumber, cardTypeCode: newValue)
                    if formattedCardNumber != cardNumber {
                        cardNumber = formattedCardNumber
                    }
                }
                validateCardNumber()
                validateCardType()
            }
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("creditCardTypePicker")
            
            TextInput(
                .paymentMethodExpiration,
                placeholder: .paymentMethodExpirationPlaceholder,
                text: $expirationDate,
                errorMessage: expirationDateError
            )
            .keyboardType(.asciiCapableNumberPad)
            .submitLabel(.next)
            .focused($expiratoinDateFocused)
            .onChange(of: expiratoinDateFocused) { _, newValue in
                if !expirationDateChanged {
                    expirationDateChanged = true
                }
            }
            .onChange(of: expirationDate) { _, newValue in
                let digitsOnly = newValue.filter { $0.isNumber }
                let valid = newValue.range(of: "^(0[1-9]|1[0-2])/[0-9]{2}$", options: .regularExpression) != nil
                
                let number = String(digitsOnly.prefix(4))
                let formattedExpirationDate = formatTextField(number, chunkSize: 2, separator: "/")
                if formattedExpirationDate != expirationDate {
                    expirationDate = formattedExpirationDate
                }
                
                if valid, let month = Int(number.prefix(2)), let year = Int(number.suffix(2)), isInFuture(month: month, year: year) {
                    self.expirationMonth = month
                    self.expirationYear = year
                    
                } else {
                    self.expirationMonth = nil
                    self.expirationYear = nil
                }
                
                validateExpirationDate()
            }
            .onChange(of: showErrors) { oldValue, newValue in
                validateCardNumber()
                validateCardType()
                validateExpirationDate()
            }
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("creditCardExpirationInput")
        }
    }
    
    func validateCardNumber() {
        if (showErrors || cardNumberChanged) && !isValidCreditCardNumber(cardNumber: cardNumber, cardTypeCode: selectedCreditCardTypeCode) {
            cardNumberError = String(localized: .paymentMethodCardNumberError)
            isValid?(false)
        } else {
            cardNumberError = nil
            isValid?(cardTypeError == nil && expirationDateError == nil)
        }
    }
    
    func validateCardType() {
        if (showErrors || cardTypeChanged) && selectedCreditCardTypeCode.isEmpty {
            cardTypeError = String(localized: .paymentMethodCardTypeError)
            isValid?(false)
        } else {
            cardTypeError = nil
            isValid?(cardNumberError == nil && expirationDateError == nil)
        }
    }
    
    func validateExpirationDate() {
        if (showErrors || expirationDateChanged) && (expirationMonth == nil || expirationYear == nil) {
            isValid?(false)
            expirationDateError = String(localized: .paymentMethodExpirationDateError)
        } else {
            isValid?(cardTypeError == nil && cardNumberError == nil)
            expirationDateError = nil
        }
    }
    
    func isInFuture(month: Int, year: Int) -> Bool {
        var components = DateComponents()
        components.year = 2000 + year
        components.month = month
        components.day = 1

        let calendar = Calendar.current
        guard let targetDate = calendar.date(from: components) else {
            return false
        }

        let now = Date()
        let currentComponents = calendar.dateComponents([.year, .month], from: now)
        guard let currentDate = calendar.date(from: currentComponents) else {
            return false
        }

        return targetDate > currentDate
    }
}

func formatCreditCardNumber(cardNumber: String, cardTypeCode: String?) -> String {
    let clean = sanitizeCreditCardNumber(cardNumber).prefix(19)
    if (0...4).contains(clean.count) {
        return "\(clean)"
    } else if (5...8).contains(clean.count) {
        return "\(clean.prefix(4)) \(clean.dropFirst(4))"
    } else {
        if (cardTypeCode?.uppercased() == CardType.amex.rawValue) {
            if (clean.count <= 10) {
                return "\(clean.prefix(4)) \(clean.dropFirst(4))"
            } else {
                return "\(clean.prefix(4)) \(clean.dropFirst(4).prefix(6)) \(clean.dropFirst(10))"
            }
        } else {
            if (clean.count <= 12) {
                return "\(clean.prefix(4)) \(clean.dropFirst(4).prefix(4)) \(clean.dropFirst(8))"
            } else {
                return "\(clean.prefix(4)) \(clean.dropFirst(4).prefix(4)) \(clean.dropFirst(8).prefix(4)) \(clean.dropFirst(12))"
            }
        }
    }
}

public func sanitizeCreditCardNumber(_ cardNumber: String) -> String {
    return cardNumber.filter {$0.isNumber }.replacingOccurrences(of: " ", with: "")
}

func detectCreditCardType(cardNumber: String) -> CardType? {
    let cleanCardNumber = sanitizeCreditCardNumber(cardNumber)
    do {
        if try /^3[47]\d{13}$/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.amex
        } else if try /^62[0-9]{0,14}/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.unionPay
        } else if try /^6[0-9]{0,15}$/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.discover
        } else if try /^5[1-5][0-9]{0,14}$/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.masterCard
        } else if try /^4[0-9]{0,15}$/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.visa
        } else if try /^(?:30|36|38|39)[0-9]{0,14}/.wholeMatch(in: cleanCardNumber) != nil {
            return CardType.dinersClub
        } else {
            return nil
        }
    } catch {
        return nil
    }
}
    
public func getMaskedCreditCardNumber(lastFour: String, cardTypeCode: String?) -> String {
    if (cardTypeCode?.uppercased() == CardType.amex.rawValue) {
        return "•••• •••••• •\(lastFour)"
    } else {
        return "•••• •••• •••• \(lastFour)"
    }
}

func isValidCreditCardNumber(cardNumber: String, cardTypeCode: String?) -> Bool {
    if CardType.amex.rawValue == cardTypeCode?.uppercased() {
        return cardNumber.count >= 15
    } else {
        return cardNumber.count >= 17
    }
}

func formatTextField(_ string: String, chunkSize: Int, separator: String = " ") -> String {
    let cleaned = string.replacingOccurrences(of: " ", with: "")
    var result = ""
    
    for (index, character) in cleaned.enumerated() {
        if index > 0 && index % chunkSize == 0 {
            result += separator
        }
        
        result += String(character)
    }
    
    return result

}

#Preview {
    @Previewable @State var cardNumber = ""
    @Previewable @State var expirationMonth: Int? = nil
    @Previewable @State var expirationYear: Int? = nil
    @Previewable @State var selectedCreditCardType: String = ""
    
    BaseCreditCardInput(cardNumber: $cardNumber, expirationMonth: $expirationMonth, expirationYear: $expirationYear, selectedCardTypeCode: $selectedCreditCardType, creditCardTypes: [PickerData(key: "", label: ""), PickerData(key: "V", label: "Visa")], showErrors: false)
}
