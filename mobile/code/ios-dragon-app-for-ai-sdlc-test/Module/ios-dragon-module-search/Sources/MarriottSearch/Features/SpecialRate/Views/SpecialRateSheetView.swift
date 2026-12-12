//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/18.
//

import SwiftUI
import CommonUI
import CommonData
import Common
@preconcurrency import Combine

extension SpecialRate {
    struct SheetView: View {
        
        struct Model: Equatable {
            var option: SpecialRate.Option
            var isSelectable: Bool
            var errorMessage: LocalizedStringResource?
        }
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment

        @Environment(\.dismiss) private var dismiss
        @Environment(\.colorTheme) private var theme
        @Environment(\.analytics) var analytics
        @Environment(\.featureFlags) var featureFlags
        @Environment(\.analytics) var tracker
        @State private var textInput = ""
        @State private var isEditing = false
        @State private var errorMessage: String?
        @State private var shouldSaveForFuture: Bool = false
        @State private var inputErrorReason: InputErrorReason?
        @State private var isProcessingRateAdding: Bool = false
        @State private var addRateTask: Task<Void, Never>?
        @FocusState private var isCodeTextFocused: Bool
        
        var offer: (title: String, clusterCode: String)? {
            mbopInfoEnvironment.mbopInfo
        }
        
        private let maxSelections = 5
        
        // TODO: Needs Localization
        private enum InputErrorReason: String {
            case tooShort = "请输入有效代码"
            case nonAlphanumerics = "请输入仅包含字母数字的企业或推广活动代码"
            case blockedByFeatureFlag = "很抱歉，当前房价类型暂不支持"
        }
        
        var selectedCountWioutPoints: Int {
            models.count { model in
                model.option.category != .points && model.option.isSelected
            }
        }
        
        var selectedCount: Int {
            models.count(where: \.option.isSelected)
        }
        
        @State var models: [Model] = []
        
        let initialCategories: [CommonData.Rate.Category]
        let specialRateOptionsStore: SpecialRate.OptionsStore
        var rateService: RateService {
            RateService(fetcher: sharedEnvironment.fetcher)
        }
        let onApply: ([CommonData.Rate.Category]) -> Void
        
        init(
            selectedCategories: [CommonData.Rate.Category],
            specialRateOptionsStore: SpecialRate.OptionsStore = .default,
            onApply: @escaping ([CommonData.Rate.Category]) -> Void
        ) {
            self.initialCategories = selectedCategories
            self.specialRateOptionsStore = specialRateOptionsStore
            self.onApply = onApply
        }
        
        var body: some View {
            VStack(spacing: .space.large) {
                header
                sheetContent
                HorizontalDivider()
                footer
            }
            .background(.theme.background.content)
            .onChange(of: models, initial: false) { _, newValue in
                updateSelectableItemsIfNeeded()
            }
            .oneTimeTask {
                initializeModels()
            }
            .trackViewAnalytics(for: .onAppear) {
                SearchAnalytics.SpecialRate.screenViewed
            }
        }
        
        private var header: some View {
            let title = LocalizedStringResource.SpecialRate.title.toString()
            let actionText: LocalizedStringResource = isEditing ? .SpecialRate.editModeSave : .SpecialRate.edit
            return AppBar(
                title: title,
                leading: .icon(.system(type: .clear), action: {
                    dismiss()
                }),
                actions: [.text(actionText, action: { isEditing.toggle() })],
                isShowDivider: true
            )
        }
        
        private var sheetContent: some View {
            VStack(spacing: 0) {
                ScrollView {
                    Color.clear
                        .frame(maxWidth: .infinity)
                        .frame(height: 1)
                    
                    ForEach(Array($models.enumerated()), id: \.offset) { (index, model) in
                        RateItemView(
                            option: model.option,
                            isEditing: model.wrappedValue.option.category.isEditable ? isEditing : false,
                            isSelectable: model.wrappedValue.isSelectable,
                            error: model.wrappedValue.errorMessage,
                            onClick: {
                                if model.wrappedValue.isSelectable {
                                    model.option.isSelected.wrappedValue.toggle()
                                    clearAllErrorMessage()
                                } else {
                                    clearAllErrorMessage()
                                    model.errorMessage.wrappedValue = .SpecialRate.maxCategoryAmountAlertMessage
                                }
                            },
                            onDelete: { option in
                                guard index < models.count else { return }
                                specialRateOptionsStore.remove(option.category)
                                models.remove(at: index)
                            }
                        )
                        .padding(.bottom, .space.demiXLarge)
                    }
                }
                .animation(.smooth, value: models)
                .scrollIndicators(.never)
                
                VStack {
                    // TODO: - Bonvoy Text Field V2?
                    ZStack(alignment: .leading) {
                        HStack {
                            TextField("", text: $textInput)
                                .foregroundStyle(.theme.text.default)
                                .autocapitalization(.allCharacters)
                                .autocorrectionDisabled()
                                .focused($isCodeTextFocused)
                                .offset(y: textInput.isEmpty ? 0 : 10)
                                .animation(.spring(), value: textInput.isEmpty)
                                .onChange(of: textInput) { _, newValue in
                                    let textInput = String(newValue.prefix(20))
                                    inputErrorReason = isInputContainingNonAlphaumerics(textInput) ? .nonAlphanumerics : nil
                                    self.textInput = textInput
                                }
                                .onSubmit {
                                    Task {
                                        await performAddAction()
                                    }
                                }
                            
                            Spacer()
                            
                            if isProcessingRateAdding {
                                ProgressView()
                            } else if !textInput.isEmpty && inputErrorReason == nil {
                                Button(action: {
                                    Task {
                                        await performAddAction()
                                        isCodeTextFocused = false
                                    }
                                }) {
                                    Text(String(localized: "Add", bundle: .module))
                                        .textStyle(.bodyExtraSmall)
                                        .foregroundStyle(.theme.text.default)
                                        .underline()
                                }
                            }
                        }
                        
                        Text(.SpecialRate.addPromoPlaceholder)
                            .allowsHitTesting(false)
                            .textStyle(textInput.isEmpty ? .bodySmall : .bodyExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .offset(y: textInput.isEmpty ? 0 : -10)
                            .animation(.spring(), value: textInput.isEmpty)
                    }
                    .padding()
                    .overlay(
                        RoundedRectangle(cornerRadius: .borderRadius.large)
                            .stroke(
                                inputErrorReason == nil ? theme.borderColor.actionBorder.colorValue : theme.borderColor.messageBorderError.colorValue,
                                lineWidth: 1
                            )
                    )

                    if inputErrorReason != nil {
                        HStack(spacing: .space.small) {
                            Image(systemName: "exclamationmark.circle")
                                .resizable()
                                .padding(2)
                                .frame(width: 16, height: 16)
                            Text(inputErrorReason?.rawValue ?? "")
                                .textStyle(.errorExtraSmall)
                            Spacer()
                        }
                        .foregroundStyle(.theme.text.error)
                    }
                }
            }
            .padding(.bottom, .space.large)
            .padding(.horizontal, .spaceRole.appMargin)
            .background(.theme.background.content)
        }
        
        private var footer: some View {
            VStack {
                Button {
                    shouldSaveForFuture.toggle()
                    if shouldSaveForFuture {
                        tracker.track(event: SearchAnalytics.SpecialRate.saveForFutureCTA)
                    }
                } label: {
                    HStack {
                        Text(.SpecialRate.saveForFutureSearch)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Checkbox(isChecked: .constant(shouldSaveForFuture))
                            .allowsHitTesting(false)
                    }
                    .padding(.bottom, .space.large)
                    .contentShape(.rect)
                }
                
                PrimaryButton(.SpecialRate.ctaApply) {
                    if shouldSaveForFuture {
                        let storedMbopOption = (offer?.clusterCode).flatMap { offerRateId in
                            specialRateOptionsStore.options.first(where: { $0.category.value == offerRateId })
                        }
                        
                        specialRateOptionsStore.update(
                            models.map(\.option)
                                .compactMap { option in
                                    if option.category == storedMbopOption?.category {
                                        return nil
                                    } else {
                                        return option
                                    }
                                }
                        )
                    }
                    onApply(models.filter(\.option.isSelected).map({
                        let category = $0.option.category
                        switch category {
                        case .standard:
                            return category
                        case .cluster:
                            return .cluster(value: category.value ?? "", desc: $0.option.desc)
                        }
                    }))
                }
            }
            .padding(.vertical, .spaceRole.cardMarginDefault)
            .padding(.horizontal, .spaceRole.appMargin)
            .background(.theme.background.content)
        }
        
        func initializeModels() {
            var storedOptions = specialRateOptionsStore.options
                .map { option in
                    var result = option
                    result.isSelected = initialCategories.contains(where: { $0 == option.category })
                    return result
                }

            var offerOption: SpecialRate.Option? {
                if let (desc, code) = offer {
                    let offerCategory = Rate.Category.cluster(value: code, desc: desc)
                    return SpecialRate.Option(
                        category: offerCategory,
                        desc: desc,
                        isSelected: initialCategories.contains { $0.matches(offerCategory) }
                    )
                } else {
                    return nil
                }
            }

            let storedCategories = storedOptions.map(\.category)
            let unstoredOptions = initialCategories
                .filter { category in
                    !storedCategories.contains(category) && offerOption?.category.matches(category) != true
                }
                .map { category in
                    SpecialRate.Option(category: category, desc: category.desc ?? "", isSelected: true)
                }
            
            if let offerOption {
                if let index = storedOptions.firstIndex(where: { $0.category.matches(offerOption.category) }) {
                    storedOptions[index] = offerOption
                } else {
                    storedOptions.append(offerOption)
                }
            }
            storedOptions += unstoredOptions
            
            models = storedOptions
                .map { option in
                    return Model(
                        option: option,
                        isSelectable: true
                    )
                }
        }
        
        func clearAllErrorMessage() {
            for model in $models where model.wrappedValue.errorMessage != nil {
                model.errorMessage.wrappedValue = nil
            }
        }

        private func updateSelectableItemsIfNeeded() {
            if selectedCount == 0 {
                $models.first?.wrappedValue.option.isSelected = true
            }
            
            for model in $models.filter({ $0.wrappedValue.option.category != .points }) where model.wrappedValue.option.isSelected == false {
                model.isSelectable.wrappedValue = selectedCountWioutPoints < maxSelections
            }
        }
        
        @MainActor
        private func performAddAction() async {
            guard inputErrorReason == nil else { return }
            
            let inputRateCode = textInput.trimmingCharacters(in: .whitespaces).uppercased()
            guard !inputRateCode.isEmpty else { return }
            let restrictedCodes: Set<String> = ["MMP", "MMF", "MM4", "QCC", "MMB", "MM6", "Z96", "MMA"]
            if !featureFlags.exploreRateCodeEnabled && restrictedCodes.contains(inputRateCode) {
                inputErrorReason = .blockedByFeatureFlag
                return
            }

            // ignore duplicated input
            guard !models.lazy.compactMap(\.option.category.value).contains(inputRateCode) else {
                textInput = ""
                return
            }

            guard !isInputTooShort(inputRateCode) else {
                inputErrorReason = .tooShort
                return
            }
            
            isProcessingRateAdding = true
            defer {
                isProcessingRateAdding = false
            }
            
            let publisher = PassthroughSubject<(String, String), Never>()
            Task.detached {
                try? await Task.sleep(nanoseconds: 5 * 1_000_000_000)
                publisher.send((code: inputRateCode, desc: inputRateCode))
                publisher.send(completion: .finished)
            }
            Task.detached {
                let rateCollection = try? await rateService.getRateCollection(clusterCode: inputRateCode)
                if let clusterCodeDescription = rateCollection?.clusterCodeDescription, clusterCodeDescription != inputRateCode {
                    publisher.send((code: inputRateCode, desc: clusterCodeDescription + "(\(inputRateCode))"))
                } else {
                    publisher.send((code: inputRateCode, desc: inputRateCode))
                }
                publisher.send(completion: .finished)
            }
            
            var it = publisher.values.makeAsyncIterator()
            let (code, desc) = await it.next() ?? (code: inputRateCode, desc: inputRateCode)
            addRate(value: code, desc: desc)
        }
        
        func addRate(value: String, desc: String) {
            let isSelectable = selectedCountWioutPoints < maxSelections
            let error: LocalizedStringResource? = isSelectable ? nil : .SpecialRate.maxCategoryAmountAlertMessage
            
            if !isSelectable {
                for model in $models where model.wrappedValue.errorMessage != nil {
                    model.wrappedValue.errorMessage = nil
                }
            }
            
            models.append(
                Model(
                    option: SpecialRate.Option(
                        category: .cluster(value: value),
                        desc: desc,
                        isSelected: isSelectable
                    ),
                    isSelectable: isSelectable,
                    errorMessage: error
                )
            )
            
            specialRateOptionsStore.append(
                SpecialRate.Option(
                    category: .cluster(value: value),
                    desc:  desc,
                    isSelected: false
                )
            )
        }
        
        private func isInputContainingNonAlphaumerics(_ textInput: String) -> Bool {
            !textInput.unicodeScalars.allSatisfy({
                CharacterSet.alphanumerics.contains($0)
            })
        }
        
        private func isInputTooShort(_ textInput: String) -> Bool {
            textInput.count < 2
        }
    }
}

fileprivate extension Rate.Category {
    func matches(_ category: Rate.Category) -> Bool {
        switch (self, category) {
        case (.standard, .standard):
            true
        case (.cluster(let lhs, _), .cluster(let rhs, _)):
            lhs.caseInsensitiveCompare(rhs) == .orderedSame
        default:
            false
        }
    }

    var isEditable: Bool {
        return !SpecialRate.OptionsStore.DefaultCategaries.contains(self)
    }
}

extension SpecialRate.SheetView {
    struct RateItemView: View {
        @Binding var option: SpecialRate.Option
        @State var errorMessage: LocalizedStringResource?
        
        @Environment(\.isEnabled) var isEnabled
        
        let isEditing: Bool
        let isSelectable: Bool
        let error: LocalizedStringResource?
        let onClick: () -> Void
        let onDelete: (SpecialRate.Option) -> Void
        
        init(
            option: Binding<SpecialRate.Option>,
            isEditing: Bool,
            isSelectable: Bool,
            error: LocalizedStringResource?,
            onClick: @escaping () -> Void,
            onDelete: @escaping (SpecialRate.Option) -> Void
        ) {
            self._option = option
            self.isEditing = isEditing
            self.isSelectable = isSelectable
            self.error = error
            self.onClick = onClick
            self.onDelete = onDelete
        }
        
        var body: some View {
            VStack {
                HStack {
                    if isEditing {
                        Button(action: { onDelete(option) }) {
                            Image(systemName: "minus.circle.fill")
                                .resizable()
                                .foregroundColor(.red)
                                .frame(width: 16, height: 16)
                        }
                        .padding(.trailing, .space.large)
                    }
                    
                    Button(
                        action: {
                            onClick()
                        },
                        label: {
                            HStack {
                                Text(option.desc)
                                    .textStyle(.buttonSmall)
                                    .foregroundStyle(
                                        isSelectable ? .theme.text.default : .theme.text.alternate
                                    )
                                
                                Spacer()
                                
                                Checkbox(isChecked: .constant(option.isSelected))
                                    .disabled(!isSelectable)
                                    .allowsHitTesting(false)
                            }
                            .contentShape(.rect)
                        }
                    )
                }
                
                if let error {
                    HStack(spacing: .space.small) {
                        Image(systemName: "exclamationmark.circle")
                            .resizable()
                            .padding(2)
                            .frame(width: 16, height: 16)
                        Text(error)
                            .textStyle(.errorExtraSmall)
                        Spacer()
                    }
                    .foregroundStyle(.theme.text.error)
                }
            }
        }
    }
}
