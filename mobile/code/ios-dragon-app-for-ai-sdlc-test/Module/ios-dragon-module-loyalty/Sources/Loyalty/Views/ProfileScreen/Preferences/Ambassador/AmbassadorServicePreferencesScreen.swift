//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/28/25.
//

import SwiftUI
import CommonUI

struct AmbassadorServicePreferencesScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    
    let lookupGroups: [LookupGroup]
    @State var selectedCodes: Set<String> = Set()
    @State var favoriteBusinessBrands: Set<BrandLogo> = Set()
    @State var favoriteLeisureBrands: Set<BrandLogo> = Set()
    @State var contactOptionCodes: [String] = []
    @State var contactOptionTimeCodes: [String] = []
    @State var selectedTravelTypeTab = 0
    let gridColumns = [
        GridItem(.flexible(), spacing: 0),
        GridItem(.flexible(), spacing: 0),
        GridItem(.flexible(), spacing: 0),
        GridItem(.flexible(), spacing: 0)
    ]
    @State var gridCellWidth: CGSize = CGSizeZero
    @State var gridEnabled: Bool = true
    @State var submitted: Bool = false
    @State var showSaveAlert: Bool = false
    @Binding var originalSelectedCodes: Set<String>
    @Binding var originalFavoriteBusinessBrands: Set<BrandLogo>
    @Binding var originalFavoriteLeisureBrands: Set<BrandLogo>
    
    init(lookupGroups: [LookupGroup], selectedCodes: Binding<Set<String>>, favoriteBusinessBrands: Binding<Set<BrandLogo>>, favoriteLeisureBrands: Binding<Set<BrandLogo>>) {
        self.lookupGroups = lookupGroups
        self.selectedCodes = selectedCodes.wrappedValue
        self._originalSelectedCodes = selectedCodes
        self.favoriteBusinessBrands = favoriteBusinessBrands.wrappedValue
        self._originalFavoriteBusinessBrands = favoriteBusinessBrands
        self.favoriteLeisureBrands = favoriteLeisureBrands.wrappedValue
        self._originalFavoriteLeisureBrands = favoriteLeisureBrands
    }
    
    var body: some View {
        TrackableScrollView(title: .Preferences.ambassadorService, onDismiss: {
            onDismiss()
        }) {
            VStack(alignment: .leading, spacing: 0) {
                Text(Localizable.heading1)
                    .padding(.vertical, with: .demiXLarge)
                
                ForEach(lookupGroups.toFeatureValues(for: .contactOptions)) { value in
                    HStack {
                        RadioButton(isSelected: Binding(get: {
                            selectedCodes.contains(value.code)
                        }, set: { selected in
                            var codes = selectedCodes
                            codes.subtract(contactOptionCodes)
                            if selected {
                                codes.insert(value.code)
                            } else {
                                codes.remove(value.code)
                            }
                            selectedCodes = codes
                            
                        }), label: value.label)
                            .textStyle(.subtitleLarge)
                        .padding(.vertical, with: .spaceLarge)
                    }
                    .buttonStyle(.plain)
                    
                    HorizontalDivider()
                }
                
                Text(Localizable.heading2)
                    .padding(.vertical, with: .demiXLarge)
                
                ForEach(lookupGroups.toFeatureValues(for: .contactTimeOptions)) { value in
                    HStack {
                        AmbassadorPreferencesCheckbox(label: value.label, isChecked: Binding(get: {
                            selectedCodes.contains(value.code)
                        }, set: { selected in
                            if selected {
                                selectedCodes.insert(value.code)
                            } else {
                                selectedCodes.remove(value.code)
                            }
                        }))
                    }
                    .buttonStyle(.plain)
                    
                    HorizontalDivider()
                }
                
                Text(Localizable.heading3)
                    .padding(.vertical, with: .demiXLarge)
                
                TravelTypeTabBar(
                    tabs: [Localizable.businessTravel, Localizable.leisureTravel],
                    selectedIndex: $selectedTravelTypeTab
                )
                LazyVGrid(columns: gridColumns, spacing: 0) {
                    ForEach(brands, id: \.self) { item in
                        HotelBrandGridItem(logo: item, selected: Binding(get: {
                            selectedBrands.contains(item)
                        }, set: { selected in
                            selectBrand(brand: item, selected: selected)
                        }), enabled: gridEnabled, size: gridCellWidth)
                    }
                }
                .clipped()
                .onFrameChange(coordinateSpace: .local) {
                    gridCellWidth = CGSize(width: $0.width / 4, height: $0.width / 4)
                }
            }
            .appMargin()
        }
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, disabled: submitted) {
            submit()
        }
        .hideBonvoyTabBar()
        .onChange(of: selectedTravelTypeTab) { oldValue, newValue in
            if newValue == 0 {
                gridEnabled = favoriteBusinessBrands.count < 3
            } else {
                gridEnabled = favoriteBusinessBrands.count < 3
            }
        }
        .task {
            contactOptionCodes = lookupGroups.toFeatureValues(for: .contactOptions).map { $0.code }
            contactOptionTimeCodes = lookupGroups.toFeatureValues(for: .contactTimeOptions).map { $0.code }
        }
        .alert(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertTitle), isPresented: $showSaveAlert) {
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTAExit)) {
                dismiss()
            }
            Button(String(localized: AmbassadorPreferencesScreen.Localizable.saveAlertCTASave)) {
                submit()
            }
        } message : {
            Text(AmbassadorPreferencesScreen.Localizable.saveAlertMessage)
        }
    }
    
    func submit() {
        Task {
            submitted = true
            defer { submitted = false }
            
            let contactOptionCode = lookupGroups.codes(for: .contactOptions, selectedCodes: selectedCodes).first
            let contactTimeOptionCodes = lookupGroups.codes(for: .contactTimeOptions, selectedCodes: selectedCodes)
            let favoriteBusinessBrands = Array(favoriteBusinessBrands.compactMap { logo in
                logo.rawValue
            })
            let favoriteLeisureBrands = Array(favoriteLeisureBrands.compactMap { logo in
                logo.rawValue
            })
            
            do {
                _ = try await loyaltyEnvironment.updateAmbassadorServicePreferences(
                    contactOptionCode: contactOptionCode,
                    contactOptionTimeCodes: contactTimeOptionCodes,
                    favoriteBusinessBrands: favoriteBusinessBrands,
                    favoriteLeisureBrands: favoriteLeisureBrands
                )
                self.originalSelectedCodes = self.selectedCodes
                self.originalFavoriteBusinessBrands = self.favoriteBusinessBrands
                self.originalFavoriteLeisureBrands = self.favoriteLeisureBrands
                dismiss()
            } catch LoyaltyError.updateError(let message) {
                showErrorMessage(message)
            } catch {
                showErrorMessage()
            }
        }
    }
    
    func onDismiss() -> Bool {
        if originalSelectedCodes != selectedCodes || originalFavoriteLeisureBrands != favoriteLeisureBrands || originalFavoriteBusinessBrands != favoriteBusinessBrands {
            showSaveAlert = true
            return false
        }
        return true
    }
    
    var selectedBrands: Set<BrandLogo> {
        if selectedTravelTypeTab == 0 {
            favoriteBusinessBrands
        } else {
            favoriteLeisureBrands
        }
    }
    
    func selectBrand(brand: BrandLogo, selected: Bool) {
        var selectedBrands = selectedTravelTypeTab == 0 ? favoriteBusinessBrands : favoriteLeisureBrands
        
        if selected {
            selectedBrands.insert(brand)
        } else {
            selectedBrands.remove(brand)
        }
        if selectedTravelTypeTab == 0 {
            favoriteBusinessBrands = selectedBrands
        } else {
            favoriteLeisureBrands = selectedBrands
        }
        gridEnabled = selectedBrands.count < 3
    }
    
    func showErrorMessage(_ message: String? = nil) {
        snackbar.show(message: message ?? LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
}

struct HotelBrandGridItem: View {
    @Environment(\.colorTheme) var colorTheme
    
    var logo: BrandLogo
    @Binding var selected: Bool
    var enabled: Bool
    var size: CGSize
    
    var body: some View {
        BrandLogoImage(logo, renderingMode: .template(AnyShapeStyle(color)))
            .padding(with: .spaceLarge)
            .frame(width: size.width, height: size.height)
            .background(selected ? .theme.background.action : .theme.background.actionReverse)
                .onTapGesture {
                    if enabled || selected {
                        withAnimation {
                            selected.toggle()
                        }
                    }
                }
                .border(colorTheme.borderColor.borderDefault.colorValue, width: 1)
    }
    
    var color: SwiftUI.Color {
        if selected {
            return colorTheme.backgroundColor.contentBackground.colorValue
        } else if (enabled) {
            return colorTheme.backgroundColor.actionBackground.colorValue
        } else {
            return colorTheme.iconColor.iconAltInverse.colorValue
        }
    }
}

struct AmbassadorPreferencesCheckbox: View {
    var label: String
    @Binding var isChecked: Bool
    
    var body: some View {
        HStack(alignment: .center, space: .spaceLarge) {
            Checkbox(isChecked: $isChecked)
            Text(label)
                .textStyle(.buttonLarge)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.vertical, with: .spaceLarge)
    }
}

struct TravelTypeTabBar: View {
    let tabs: [LocalizedStringResource]
    @Binding var selectedIndex: Int
    
    @State var tabRects: [CGRect]
    @State var componentRect: CGRect = CGRect()
    
    init(tabs: [LocalizedStringResource], selectedIndex: Binding<Int>) {
        self.tabs = tabs
        self._selectedIndex = selectedIndex
        self.tabRects = Array(repeating: CGRect(), count: tabs.count)
    }
    
    var body: some View {
        HStack(alignment: .center, space: .spaceLarge) {
            Spacer()
            ForEach(Array(tabs.enumerated()), id: \.offset) { index, tabLabel in
                Text(tabLabel)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(selectedIndex == index ? .theme.text.default : .theme.text.alternate)
                    .onFrameChange(coordinateSpace: .global) {
                        tabRects[index] = $0
                    }
                    .onTapGesture {
                        withAnimation {
                            self.selectedIndex = index
                        }
                    }
                Spacer()
            }
        }
        .onFrameChange(coordinateSpace: .global) { rect in
            componentRect = rect
        }
        .padding(.bottom, with: .spaceMedium)
        .overlay(alignment: .bottomLeading) {
            Capsule()
                .fill(.theme.icon.decorative)
                .offset(x: tabRects[selectedIndex].minX - componentRect.minX)
                .frame(width: tabRects[selectedIndex].width, height: 3)
        }
    }
}

extension AmbassadorServicePreferencesScreen {
    struct Localizable {
        static var heading1: LocalizedStringResource {
            .init(
                "preference_ambassador_service_heading1",
                defaultValue: "How would you prefer the Ambassador Service team to contact you?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Service Heading 1"
            )
        }
        
        static var heading2: LocalizedStringResource {
            .init(
                "preference_ambassador_service_heading2",
                defaultValue: "When is the best time to contact you by phone?",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Service Heading 2"
            )
        }
        
        static var heading3: LocalizedStringResource {
            .init(
                "preference_ambassador_service_heading3",
                defaultValue: "Bookmark your 3 favorite hotel brands from our Marriott Bonvoy portfolio by travel type.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Service Heading 1"
            )
        }
        
        static var businessTravel: LocalizedStringResource {
            .init(
                "preference_ambassador_service_business_travel",
                defaultValue: "Business Travel",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Service Business Travel"
            )
        }
        
        static var leisureTravel: LocalizedStringResource {
            .init(
                "preference_ambassador_service_leisure_travel",
                defaultValue: "Leisure Travel",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Ambassador Service Leisure Travel"
            )
        }
    }
}

@MainActor
private let brands: [BrandLogo] = [
    .acHotels,
    .aloft,
    .apartmentsByMarriott,
    .autographCollection,
    .citizenM,
    .cityExpress,
    .courtyard,
    .deltaHotels,
    .designHotels,
    .edition,
    .element,
    .fairfield,
    .fourPoints,
    .fourPointsFlex,
    .gaylordHotels,
    .homesAndVillas,
    .jwMarriott,
    .leMeridien,
    .marriott,
    .marriottExecutiveApartments,
    .marriottVacationClub,
    .mgmCollection,
    .moxyHotels,
    .outdoorCollection,
    .seriesByMarriott,
    .proteaHotels,
    .renaissanceHotels,
    .residenceInn,
    .sheraton,
    .springhillSuites,
    .stRegis,
    .studiores,
    .theLuxuryCollection,
    .theRitzCarlton,
    .towneplaceSuites,
    .tributePortfolio,
    .wHotels,
    .westin
 ]

#Preview(traits: .english, .loyalty) {
    @Previewable @State var selectedCodes: Set<String> = Set([])
    @Previewable @State var favoriteBusinessBrands: Set<BrandLogo> = Set([])
    @Previewable @State var favoriteLeisureBrands: Set<BrandLogo> = Set([])
    
    AmbassadorServicePreferencesScreen(
        lookupGroups: [
            LookupGroup(id: .contactOptions, label: "", lookupItems: [
                LookupItem(code: "EML", description: nil, label: "Email", enumCode: "EML"),
                LookupItem(code: "PH", description: nil, label: "Phone", enumCode: "PH"),
                LookupItem(code: "BOTH", description: nil, label: "Both", enumCode: "BOTH"),
                LookupItem(code: "NC", description: nil, label: "I prefer not to be contacted", enumCode: "NC")
            ]),
            LookupGroup(id: .contactTimeOptions, label: "", lookupItems: [
                LookupItem(code: "MOR", description: nil, label: "Morning", enumCode: "MOR"),
                LookupItem(code: "AFT", description: nil, label: "Afternoon", enumCode: "AFT"),
                LookupItem(code: "EVE", description: nil, label: "Evening", enumCode: "EVE")
            ])
        ], selectedCodes: $selectedCodes, favoriteBusinessBrands: $favoriteBusinessBrands, favoriteLeisureBrands: $favoriteLeisureBrands
    )
}
