//
//  PickerInput.swift
//  Common
//
//  Created by Bain Kennedy on 12/17/24.
//

import SwiftUI


public enum PickerInputType {
    case keyboard
    case table
}

/// Picker Input
/// TODO: Needs to handle full screen picker Input
public struct PickerInput: View {
    @Environment(\.colorTheme) var colorTheme
    
    var placeholder: LocalizedStringResource = ""
    var label: LocalizedStringResource? = nil
    
    @Binding var value: String
    @State private var focused: Bool = false
    @FocusState private var isFocused: Bool
    
    @State private var showTable: Bool = false
    
    var errorMessage: String? = nil
    
    var options: [PickerData]
    var optionSelectionType: PickerInputType = .keyboard
    
    
    
    public init(_ placeholder: LocalizedStringResource = "", value: Binding<String>, errorMessage: String? = nil, options: [PickerData], optionSelectionType: PickerInputType = .keyboard, label: LocalizedStringResource? = nil) {
        self.placeholder = placeholder
        self._value = value
        self.errorMessage = errorMessage
        self.options = options
        self.optionSelectionType = optionSelectionType
        self.label = label
    }
    
     
    public var body: some View {
        InputWrapper(title: label ?? placeholder, input: {
            HStack(space: .spaceMedium) {
                textField
                    .frame(height: 25)
                    .focused($isFocused)
                    .accessibilityIdentifier("pickerTextfield")
                Spacer()
                if case .keyboard = optionSelectionType {
                    Image(systemName: "chevron.down")
                        .rotationEffect(focused ? .degrees(180) : .zero)
                }
            }
        }, errorMessage: errorMessage)
        .sheet(isPresented: $showTable, content: {
            InputPickerTable(value: $value, pickerData: options)
        })
        .onChange(of: isFocused) { _, newValue in
            withAnimation {
                self.focused = newValue
            }
        }
        .onTapGesture {
            isFocused = true
        }
    }
    
    
    @ViewBuilder
    var textField: some View {
        switch optionSelectionType {
        case .table:
            Button {
                self.showTable.toggle()
            } label: {
                HStack {
                    Text(selectedLabel)
                        .textStyle(.formInputLarge)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .contentShape(Rectangle())
                    Spacer()
                    Image(systemName: "chevron.down")
                        .rotationEffect(focused ? .degrees(180) : .zero)
                        .padding(.trailing, -.space.large)
                }
            }
            .accessibilityIdentifier("textFieldButtonSelectionType")
            
        default:
            InputPickerTextField(selectedValue: $value, pickerData: options)
                .frame(maxWidth: .infinity, alignment: .leading)
                .textStyle(.formInputLarge)
                .tint(.clear)
                .autocorrectionDisabled()
        }
        
    }
    
    var selectedLabel: String {
        guard value.isEmpty == false else { return " " }
        
        return options.first { $0.key == value }?.label ?? ""
    }
    
    var placeholderStringInTextField: String {
        String(localized: placeholder)
    }
}


public struct PickerData {
    var key: String
    var label: String
    
    public init(key: String, label: String) {
        self.key = key
        self.label = label
    }
}

fileprivate struct InputPickerTable: View {
    @Environment(\.dismiss) var dismiss
    @Binding var value: String
    
    @State private var searchText: String = ""
    
    let pickerData: [PickerData]
    let prompt: LocalizedStringResource = "Make a selection"
    
    var dataWithSearch: [PickerData] {
        guard !searchText.isEmpty else { return pickerData }
        let searchableText = searchText.uppercased()
        return pickerData.filter { $0.label.uppercased().contains(searchableText) || $0.key.uppercased().contains(searchableText) }
    }
    
    var body: some View {
        NavigationStack {
            List(dataWithSearch, id: \.key) { item in
                Button {
                    self.value = item.key
                    dismiss()
                } label: {
                    HStack {
                        Text(item.label)
                        Spacer()
                        if item.key == self.value {
                            Image(systemName: "checkmark")
                        }
                    }
                }
                .accessibilityIdentifier("\(item)Button")
                .contentShape(Rectangle())
            }
            .listStyle(.plain)
            .searchable(text: $searchText,
                        placement: .navigationBarDrawer(displayMode: .always),
                        prompt: Text(prompt))
        }
        
    }
}


fileprivate struct InputPickerTextField: UIViewRepresentable {
    class Coordinator: NSObject {
        @Binding var selectedValue: String
        let pickerData: [PickerData]
        
        init(selectedValue: Binding<String>, pickerData: [PickerData]) {
            _selectedValue = selectedValue
            self.pickerData = pickerData
        }
    }
    
    @Binding var selectedValue: String
    let pickerData: [PickerData]

    func makeCoordinator() -> Coordinator {
        Coordinator(selectedValue: $selectedValue, pickerData: pickerData)
    }
    
    func makeUIView(context: Context) -> UITextField {
        let textField = NoSelectionTextField(frame: .zero)
        textField.font = TextStyleModifier.Style.formInputLarge.values.font
        textField.isEnabled = false
        textField.delegate = context.coordinator
        textField.autocorrectionType = .no
        textField.autocapitalizationType = .none
        
        // Create UIPickerView
        let picker = UIPickerView()
        picker.delegate = context.coordinator
        picker.dataSource = context.coordinator
        
        textField.inputView = picker
        textField.text = selectedLabel()
        textField.frame = CGRect(origin: .init(x: 0, y: 0), size: .init(width: 100, height: 10))
        return textField
    }
    
    func updateUIView(_ uiView: UITextField, context: Context) {
        uiView.text = selectedLabel()
    }
    
    func selectedLabel() -> String {
        pickerData.first { $0.key == selectedValue }?.label ?? ""
    }
}

extension InputPickerTextField.Coordinator: UIPickerViewDelegate, UIPickerViewDataSource {
    func numberOfComponents(in pickerView: UIPickerView) -> Int { 1 }
    func pickerView(_ pickerView: UIPickerView, numberOfRowsInComponent component: Int) -> Int {
        pickerData.count
    }
    func pickerView(_ pickerView: UIPickerView, titleForRow row: Int, forComponent component: Int) -> String? {
        pickerData[row].label
    }
    func pickerView(_ pickerView: UIPickerView, didSelectRow row: Int, inComponent component: Int) {
        selectedValue = pickerData[row].key
    }
}

extension InputPickerTextField.Coordinator: UITextFieldDelegate {
    // UITextFieldDelegate: Disable text changes
    func textField(_ textField: UITextField,
                   shouldChangeCharactersIn range: NSRange,
                   replacementString string: String) -> Bool {
        return false
    }
}



#Preview {
    @Previewable @State var text1: String = ""
    
    let pickerOptions = ["Sample 1", "Sample 2"].map { PickerData(key: $0, label: $0)}
    
    let languageOptions = Locale.preferredLanguages.map { PickerData(key: $0, label: Locale(identifier: $0).localizedString(forIdentifier: $0) ?? $0)}
    
    VStack {
        HStack {
            PickerInput("Sample", value: $text1, options: pickerOptions)
            
            InputWrapper(title: "Placeholder", input: {
                TextField("Placeholder", text: $text1)
            }, errorMessage: "Sample Here")
        }
        TextInput("Sample", text: $text1)
        
        HStack {
            PickerInput("Preferred Languages", value: $text1, options: languageOptions, optionSelectionType: PickerInputType.table )
                
//            TextInput("Sample", text: $text1)
        }
    
    }
    .safeAreaPadding()
    .previewLocale()
    
}
