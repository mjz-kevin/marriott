//
//  LookupPickerType.swift
//  UXL
//
//  Created by iwang632 on 2026/1/19.
//


import SwiftUI
import CommonUI
import Common

public enum LookupPickerType : Sendable {
    case country
    case countryRegion
    
    var title: LocalizedStringResource {
        switch self {
        case .country:
            return .LookupPickerInput.countryText
        case .countryRegion:
            return .LookupPickerInput.provinceText
        }
    }
}

@Observable
final public class LookupPickerTableViewModel<T: CommonLookupProtocol> {
    @ObservationIgnored let lookupType: LookupPickerType
    var codes: [T] = []
    var searchText: String = ""
    var filteredCodes: [T] {
        guard !searchText.isEmpty else { return codes }
        return codes.filter {
            $0.code.contains(searchText) ||
            $0.description.contains(searchText) ||
            $0.label.contains(searchText)
        }
    }
    
    public init(lookupType: LookupPickerType) {
        self.lookupType = lookupType
        self.codes = codes
    }
}

public struct LookupPickerTable<T: CommonLookupProtocol>: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isSearching) var isSearching
    @Environment(\.dismiss) var dismiss
    @Environment(\.mobileConfig) var mobileConfig
    
    @State var viewModel: LookupPickerTableViewModel<T>
    @Binding var selectedCode: T
        
    public init(lookupType: LookupPickerType, selectedCode: Binding<T>) {
        self.viewModel = .init(lookupType: lookupType)
        self._selectedCode = selectedCode
    }
    
    var searchField: some View {
        SearchTextInput(searchText: $viewModel.searchText)
            .appMargin()
            .padding(.top, -.space.xLarge)
    }
    
    public var body: some View {
        VStack {
            if !viewModel.codes.isEmpty {
                ForEach(viewModel.filteredCodes) { lookupCode in
                    Button {
                        self.selectedCode = lookupCode
                        dismiss()
                    } label: {
                        HStack(alignment: .bottom) {
                            Text(lookupCode.label)
                                .textStyle(.subtitleLarge)
                                .foregroundStyle(.theme.text.default)
                                .padding(.vertical, .space.medium)
                            Spacer()
                        }
                    }
                    Divider()
                }
            }
        }
        .appMargin()
        .scaffold(title: viewModel.lookupType.title.toString(), bottom: AnyView(searchField))
        .background(.theme.background.content)
        .onChange(of: isSearching) { _, newValue in
            if !newValue {
                UXLUtility.log("Cancel Pressed")
            }
        }
        .task {
            if viewModel.lookupType == .country,
               let countries: [T] = mobileConfig.countries as? [T] {
                viewModel.codes = countries
            } else if viewModel.lookupType == .countryRegion,
                      let regions: [T] = mobileConfig.countryRegions as? [T] {
                viewModel.codes = regions
            }
        }
    }
}

#Preview(traits: .english) {
    @Previewable @State var selectedCode: CommonLookupItem = .init()
    @Previewable @State var showPicker: Bool = false
    VStack {
        Button {
            showPicker.toggle()
        } label: {
            Text("Select Province: \(selectedCode.description)")
        }
        .sheet(isPresented: $showPicker) {
            NavigationStack {
                LookupPickerTable<CommonLookupItem>(lookupType: .countryRegion, selectedCode: $selectedCode)
            }
        }
    }
}
