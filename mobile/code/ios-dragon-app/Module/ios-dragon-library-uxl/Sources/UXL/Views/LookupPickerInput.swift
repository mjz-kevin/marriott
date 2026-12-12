//
//  LookupPickerInput.swift
//  UXL
//
//  Created by Bain Kennedy on 6/3/25.
//

import SwiftUI
import CommonUI
import Apollo

public struct LookupPickerInput: View {
    @Environment(\.fetcher) var fetcher
    
    let placeholder: LocalizedStringResource
    let label: LocalizedStringResource?
    let lookupType: UXLGraph.LookupType
    
    @Binding var selectedValue: String
    
    let inputType: PickerInputType
    let errorMessage: String?
    var hide: Bool = false
    var showEmptySelection: Bool
    
    @State private var options: [PickerData]? = nil
    
    /**
     - hide can be used to trigger loading the lookups without actually showing the UI
     - If showEmptySelection is true, a selection option will be added at the beginning with code = "" and label = "Select"
     */
    
    public init(_ placeholder: LocalizedStringResource, type: UXLGraph.LookupType, selectedValue: Binding<String>, pickerType: PickerInputType = .keyboard, errorMessage: String? = nil, hide: Bool = false, label: LocalizedStringResource? = nil, showEmptySelection: Bool = false) {
        self.placeholder = placeholder
        self.lookupType = type
        self.inputType = pickerType
        self._selectedValue = selectedValue
        self.errorMessage = errorMessage
        self.hide = hide
        self.label = label
        self.showEmptySelection = showEmptySelection
    }
    
    
    public var body: some View {
        VStack {
            if !hide {
                if let options {
                    PickerInput(placeholder, value: $selectedValue, errorMessage: errorMessage, options: options, optionSelectionType: inputType, label: label)
                        .tint(.primary)
                } else {
                    InputWrapper(title: label ?? placeholder, input: {
                        SkeletonText(length: .full)
                            .frame(height: 25)
                    })
                }
            }
        }
        .task {
            guard options == nil else { return }
            let query = UXLGraph.IOSChinaLookupsByTypeQuery(types: [.case(lookupType)])
            do {
                let results = try fetcher.fetchStream(query: query)
                for try await result in results {
                    guard let lookup = result.data?.lookupsByTypes.first, let lookups = lookup?.lookups else { continue }
                    var initialLookups = lookups.compactMap { $0 }
                    // Seems random but alpha order begins to matter
                    if initialLookups.count > 10 {
                        initialLookups = initialLookups.sorted(by: { $0.label ?? $0.description ?? "" < $1.label ?? $0.description ?? "" })
                    }
                    let emptySelectionString = LocalizedStringResource.LookupPickerInput.emptySelection.toString()
                    self.options = (showEmptySelection ? [PickerData(key: "", label: emptySelectionString)] : []) + initialLookups
                        .compactMap {
                            guard let label = $0.label ?? $0.description else { return nil }
                            return PickerData(key: $0.code, label: label)
                        }
                }
                // if the results contains error, will set the options with empty array
                if self.options == nil {
                    self.options = []
                }
            } catch {
                UXLUtility.log("Cancel Pressed", .error)
            }
            
        }
    }
}

#if DEBUG

struct PreviewPickerForm {
    var langCode: String = ""
    var countrySelection: String = ""
}

#Preview("Lookup Picker Input", traits: .fetcher) {
    @Previewable @State var form: PreviewPickerForm = .init()
    
    VStack(alignment: .leading, space: .spaceMedium) {
        Text("Country Selected: \(form.countrySelection)")
        Text("Lang Code: \(form.langCode)")
        HorizontalDivider()
        LookupPickerInput("Country", type: .countries, selectedValue: $form.countrySelection, pickerType: .table)
        LookupPickerInput("Preferred Language", type: .languages, selectedValue: $form.langCode)
    }
    .safeAreaPadding(.horizontal)
}

#endif
