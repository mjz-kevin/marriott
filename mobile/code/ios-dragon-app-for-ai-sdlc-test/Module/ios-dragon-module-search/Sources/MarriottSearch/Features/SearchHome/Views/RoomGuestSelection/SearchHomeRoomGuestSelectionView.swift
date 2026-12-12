//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/22.
//  

import Foundation
import SwiftUI
import CommonUI
import CommonData

extension SearchHome {
    struct RoomGuestSelectionView: View {
        typealias AgeOption = TextInputSelect<NewSearchCriteria.RoomsAndGuests.Age>.Option
        
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(\.colorTheme) var colorTheme
        @Environment(\.searchEditingMode) var searchEditingMode
        
        @State private var childrenCount: Int
        @State private var showPetPolicySheet: Bool = false
        @State private var petPolicyDragOffsetY: CGFloat = 0
        @State private var roomsAndGuests: NewSearchCriteria.RoomsAndGuests
        @State private var petPolicySheetHeight: CGFloat = 300
        @State private var childrenAgeOptions: [AgeOption] = {
            var result: [AgeOption] = [AgeOption(
                label: LocalizedStringResource.SearchHub.roomsAndGuestsAge012Months.toString(),
                value: 0
            )]
            for i in 1...17 {
                result.append(
                    AgeOption(label: "\(i)", value: i)
                )
            }
            return result
        }()
        
        let maxGuestCount = 7
        let isPetSelectable: Bool
        let onApply: (NewSearchCriteria.RoomsAndGuests) -> Void
        let onDismiss: (NewSearchCriteria.RoomsAndGuests) -> Void
        
        init(
            isPetSelectable: Bool = true,
            roomsAndGuests: NewSearchCriteria.RoomsAndGuests,
            onApply: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void = { _ in },
            onDismiss: @escaping (NewSearchCriteria.RoomsAndGuests) -> Void = { _ in },
        ) {
            self.isPetSelectable = isPetSelectable
            self._childrenCount = State(initialValue: roomsAndGuests.childrenCount)
            self._roomsAndGuests = State(initialValue: roomsAndGuests)
            self.onApply = onApply
            self.onDismiss = onDismiss
        }
        
        var body: some View {
            ZStack(alignment: .bottom) {
                VStack(spacing: 0) {
                    sheetHeader
                    sheetContent
                }
                .background(.theme.background.content)
                .safeAreaInset(edge: .bottom) {
                    VStack {
                        HorizontalDivider()
                        PrimaryButton(.SearchHub.roomsAndGuestsApply) {
                            // Update SearchCriteria directly
                            onApply(roomsAndGuests)
                        }
                    }
                    .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                    .padding(.vertical)
                    .background(.theme.background.content)
                }
            }
            .frame(maxWidth: .infinity)
            .animation(.interactiveSpring(response: 0.28, dampingFraction: 0.92), value: showPetPolicySheet)
            .overlay { petPolicyView }
            .trackViewAnalytics(for: .onAppear) {
                SearchAnalytics.RoomGuest.screenViewed
            }
        }
        
        private var sheetHeader: some View {
            SheetHeaderView(
                showDragIndicator: false,
                rightItem: {
                    Button {
                        onDismiss(roomsAndGuests)
                    } label: {
                        Image(icon: .system(type: .clear))
                            .foregroundStyle(.theme.text.default)
                    }
                }
            ) {
                Text(.SearchHub.roomsAndGuestsTitle)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
            }
            .background(.theme.background.content)
        }
        
        @ViewBuilder
        private var sheetContent: some View {
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    guestSelection
                    
                    AnimatedPresenceView(animation: .default) {
                        if roomsAndGuests.childrenCount > 0 {
                            childSelection
                                .padding(.top, .space.xLarge)
                        }
                    }
                    
                    Group {
                        if isPetSelectable {
                            petsSelection
                        } else {
                            MessageInline(message: "请注意本酒店不允许宠物入内。")
                                .environment(
                                    \.messageInlineStyle,
                                     MessageInline.Style(
                                        textColor: \.textColor.alternateText.colorValue,
                                        iconColor: \.textColor.alternateText.colorValue,
                                        borderColor: \.textColor.alternateText.colorValue,
                                        borderStyle: .borderStyleSolid,
                                        borderWidth: .borderWidthThin,
                                        borderRadius: .borderRadiusCardDefault
                                     )
                                )
                        }
                    }
                    .padding(.top, .space.xLarge)
                    .padding(.horizontal, .spaceRole.appMargin)
                }
            }
            .safeAreaPadding(.top, .space.large)
            .background(.theme.background.content)
        }
        
        private var guestSelection: some View {
            VStack(spacing: .space.xLarge) {
                if searchEditingMode != .modifyReservation {
                    ListStepper(
                        stepperValue: $roomsAndGuests.roomsCount,
                        subtitle: LocalizedStringResource.SearchHub.roomsAndGuestsRoomsCount.toString(),
                        min: 1,
                        max: 3
                    )
                }
                ListStepper(
                    stepperValue: $roomsAndGuests.adultsCount,
                    subtitle: LocalizedStringResource.SearchHub.roomsAndGuestsAdultsPerRoom.toString(),
                    min: 1,
                    max: maxGuestCount - roomsAndGuests.childrenCount
                )
                ListStepper(
                    stepperValue: $childrenCount,
                    subtitle: LocalizedStringResource.SearchHub.roomsAndGuestsChildrenPerRoom.toString(),
                    max: maxGuestCount - roomsAndGuests.adultsCount
                )
                .onChange(of: childrenCount, initial: false) { oldValue, newValue in
                    guard oldValue == roomsAndGuests.childrenAges.count else { return }
                    
                    withAnimation {
                        if oldValue < newValue {
                            roomsAndGuests.childrenAges.append(
                                contentsOf: Array(
                                    repeating: 0,
                                    count: newValue - oldValue
                                )
                            )
                        } else if newValue < oldValue {
                            roomsAndGuests.childrenAges.removeLast(oldValue - newValue)
                        }
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .background(.theme.background.content)
        }
        
        private var childSelection: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                Text(.SearchHub.roomsAndGuestsRatesDependOnAge)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                VStack(spacing: .space.xLarge) {
                    ForEach(Array($roomsAndGuests.childrenAges.enumerated()), id: \.offset) { (index, age) in
                        TextInputSelect(
                            title: LocalizedStringResource.SearchHub.roomsAndGuestsChildAgeFormat(index + 1).toString(),
                            options: childrenAgeOptions,
                            value: Binding<NewSearchCriteria.RoomsAndGuests.Age?>(
                                get: {
                                    age.wrappedValue
                                },
                                set: {
                                    age.wrappedValue = $0 ?? 0
                                }
                            )
                        )
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .background(.theme.background.content)
        }
        
        @ViewBuilder private var petsSelection: some View {
            LabeledContent(
                content: {
                    Toggle("", isOn: $roomsAndGuests.hasPets)
                },
                label: {
                    VStack(alignment: .leading) {
                        Text(.SearchHub.roomsAndGuestsTravelWithPets)
                            .textStyle(.subtitleSmall)
                            .foregroundStyle(.theme.text.default)
                        HStack(spacing: .space.small) {
                            Button {
                                showPetPolicySheet = true
                            } label: {
                                Text(.SearchHub.roomsAndGuestsMoreInfo)
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(.theme.text.alternate)
                            }
                            Image.icon(.system(type: .information), size: .extraSmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                }
            )
            .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
        }
        
        private var petPolicyView: some View {
            ZStack {
                if showPetPolicySheet {
                    Button(
                        action: { showPetPolicySheet = false },
                        label: { Color.clear }
                    )
                }
                
                Group {
                    if showPetPolicySheet {
                        petPolicyOverlay
                            .shadow(type: .shadow04)
                            .frame(maxHeight: .infinity, alignment: .bottom)
                            .transition(.move(edge: .bottom))
                    }
                }
                .animation(.smooth, value: showPetPolicySheet)
            }
        }
        
        private var petPolicyOverlay: some View {
            PetPolicyInfoSheet(onClose: {
                showPetPolicySheet = false
            })
            .frame(maxWidth: .infinity)
            .accessibilityAddTraits(.isModal)
            .accessibilityAction(.escape) {
                showPetPolicySheet = false
            }
        }
    }
}

extension SearchHome.RoomGuestSelectionView {
    struct PetPolicyInfoSheet: View {
        let onClose: () -> Void
        
        @State var idealHeight: CGFloat = 200
        @Environment(\.appConfig) var appConfig
        @State private var webURL: URL?
        
        var body: some View {
            VStack(spacing: 0) {
                SheetHeaderView(
                    showDragIndicator: false,
                    rightItem: {
                        Button {
                            onClose()
                        } label: {
                            Image(icon: .system(type: .clear))
                                .foregroundStyle(.theme.text.default)
                        }
                    }
                ) {
                    Text(.SearchHub.roomsAndGuestsTravelWithPets)
                        .textStyle(.subtitleMedium)
                }
                
                VStack(alignment: .leading, spacing: .space.large) {
                    Text(.SearchHub.roomsAndGuestsPetPolicyDescription)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                    
                    Button {
                        if let urlString = appConfig.link(for: .petPolicyMarriottURL),
                           let url = URL(string: urlString) {
                            webURL = url
                        }
                    } label: {
                        (
                            Text(.SearchHub.roomsAndGuestsPetPolicyServiceAnimalsPrefix)
                                .foregroundStyle(.theme.text.default)
                            + Text(.SearchHub.roomsAndGuestsPetPolicyServiceAnimalsLink)
                                .foregroundStyle(.theme.text.default)
                                .underline()
                        )
                        .textStyle(.bodySmall)
                    }
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, .space.large)
            }
            .background(.theme.background.content)
            .sheet(item: $webURL) { url in
                WrappedWebView(url: url, needDismiss: false)
            }
        }
    }
}

#Preview(traits: .chinese) {
    @Previewable @State var presented: Bool = true
    @Previewable @State var height: CGFloat = 800
    
    VStack {
        Button("show") {
            presented = true
        }
        .sheet(isPresented: $presented) {
            SearchHome.RoomGuestSelectionView(
                roomsAndGuests: .init()
            )
            .presentationDetents([.fraction(0.75)])
        }
    }
}
