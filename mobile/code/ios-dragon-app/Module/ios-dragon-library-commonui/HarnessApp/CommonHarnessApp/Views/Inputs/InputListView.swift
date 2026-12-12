//
//  InputListView.swift
//  CommonHarnessApp
//
//  Created by Bain Kennedy on 12/17/24.
//

import SwiftUI
import CommonUI

struct InputListView: View {
    @State var textInput: String = ""
    
    @State var pickerInput: String = ""
    @State var numberPicked: String = ""
    
    var body: some View {
        VStack {
            TextInput("Sample Placeholder", text: $textInput)
                .textContentType(.none)
                .keyboardType(.emailAddress)
                .autocorrectionDisabled()
                .accessibilityIdentifier("sampleTextField")
            PickerInput("Sample Picker", value: $pickerInput, options: ["Option 1", "Option 2", "Option 3"].map(pickerData(from:)))
                .accessibilityIdentifier("samplePicker")
            
            HStack {
                PickerInput("", value: $numberPicked, options: ["1", "2", "3", "4"].map(pickerData(from:)))
                    .frame(width: 60)
                    .accessibilityIdentifier("areaCodePicker")
                TextInput("Phone Number", text: $textInput)
                    .accessibilityIdentifier("phoneTextField")
            }
                
            Text("Sample")
            
        }
        .safeAreaPadding()
    }
    
    func pickerData(from: String) -> PickerData {
        PickerData(key: from, label: from)
    }
}

#Preview {
    @Previewable @State var showFonts = false
    VStack {
        if showFonts {
            InputListView()
        }
    }
    .task {
        Font.registerMarriottFonts()
        showFonts = true
    }
    
}
