//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/27/25.
//

import SwiftUI
import CommonUI

struct ConfirmationNumberInput: View {
    @Environment(\.colorTheme) var colorTheme
    
    var placeholder: LocalizedStringResource
    @Binding var text: String
    @Binding var shouldShowInfo: Bool
        
    @State private var focused: Bool = false
    @State private var infoIconVisible: Bool = true
    @FocusState private var isFocused: Bool
    
    var errorMessage: String?
    
    init(_ placeholder: LocalizedStringResource,
         text: Binding<String>,
         shouldShowInfo: Binding<Bool>,
         errorMessage: String? = nil) {
        self.placeholder = placeholder
        self._text = text
        self.errorMessage = errorMessage
        self._shouldShowInfo = shouldShowInfo
    }
    
    var body: some View {
        VStack {
            TextInput(placeholder, text: $text, isSecured: false, errorMessage: errorMessage)
                .focused($isFocused)
                .overlay(alignment: .trailing) {
                    if infoIconVisible {
                        Button {
                            shouldShowInfo.toggle()
                        } label: {
                            Image.icon(.system(type: .information))
                                .resizable()
                                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                                .foregroundStyle(.theme.icon.default)
                        }
                    }
                }
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("confirmationNumberField")
            
            subText

        }
        .onChange(of: isFocused) {_, newValue in
            self.focused = newValue
            self.infoIconVisible = !newValue
        }
    }
    
    struct Localizable {
        static var findReservationConfirmationNumberSubtitle: LocalizedStringResource {
            .init(
                "find_reservation_confirmation_number_subtitle",
                defaultValue: "Marriott-booked reservations only contain numbers.",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation confirmation number subtitle"
            )
        }
    }
    
    @ViewBuilder var subText: some View {
        if focused {
            HStack {
                Text(Localizable.findReservationConfirmationNumberSubtitle)
                    .textStyle(.labelExtraSmall)
                    .foregroundColor(colorTheme.textColor.alternateText.colorValue)
                    .accessibilityIdentifier("confirmationNumberSubtext")

                Spacer()
            }
        } else {
            EmptyView()
        }
    }
}

//#Preview {
//    ConfirmationNumberInput()
//}
