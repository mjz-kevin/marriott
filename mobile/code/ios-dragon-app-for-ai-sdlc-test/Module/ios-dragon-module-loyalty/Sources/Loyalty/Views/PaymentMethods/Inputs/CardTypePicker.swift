//
//  CardTypePicker.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/24/25.
//

import SwiftUI
import UXL 
import CommonUI


struct CardTypePicker: View {
    @Binding var cardType: String

    var pickerData: [PickerData] = []

    var body: some View {
        PickerInput(value: $cardType, options: pickerData)

    }
}

#Preview {
    @Previewable @State var myCardTypeSelection: String = ""

    VStack {
        CardTypePicker(cardType: $myCardTypeSelection)
    }
    .previewLocale()
}

