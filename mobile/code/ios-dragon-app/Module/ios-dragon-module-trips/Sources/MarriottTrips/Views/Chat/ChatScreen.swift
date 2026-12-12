//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/30/25.
//

import SwiftUI
import CommonUI

struct ChatScreenContainerView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var environmentTrip: Trip?
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.dismiss) private var dismiss

    var confirmationNumber: String? = nil
    
    @State private var fetchedTrip: Trip?
    @State private var messageStore: MessageStore? = nil
    
    private var trip: Trip? {
        environmentTrip ?? fetchedTrip
    }
    
    var body: some View {
        Group {
            if let trip {
                chatContentView(trip: trip)
            } else {
                loadingView
            }
        }
        .task {
            await loadTripIfNeeded()
        }
    }
    
    @ViewBuilder
    private func chatContentView(trip: Trip) -> some View {
        VStack {
            headerView(trip: trip)
            if let messageStore {
                ChatScreen()
                    .environment(messageStore)
            } else {
                Spacer()
                ProgressView()
                Spacer()
            }
        }
        .environment(trip)
        .task(id: trip.id) {
            if messageStore == nil {
                messageStore = try? await dataStore.send(
                    action: .getMessageStore(trip),
                    requestId: "getMessageStore-\(trip.id)"
                )
            }
        }
    }
    
    private var loadingView: some View {
        VStack {
            Spacer()
            ProgressView()
            Spacer()
        }
    }
    
    private func loadTripIfNeeded() async {
        guard environmentTrip == nil, let confirmationNumber else {
            return
        }
        
        do {
            let trip = try await dataStore.send(
                action: .fetchTripByConfirmation(confirmationNumber: confirmationNumber, segments: .chatScreen, force: false),
                requestId: "ChatScreenContainerView-\(confirmationNumber)"
            )
            self.fetchedTrip = trip
        } catch {
            print("Failed to load trip for chat screen: \(error)")
        }
    }
    
    @ViewBuilder
    func headerView(trip: Trip) -> some View {
        VStack(alignment: .center) {
            Rectangle()
                .frame(width: 42, height: 4)
                .foregroundColor(theme.iconColor.iconAlt.colorValue)
                .cornerRadius(2.5)
                .padding(.vertical, 8)
            
            HStack(alignment: .center, space: .spaceMedium) {
                if let brandCode = trip.property.brand.code {
                    BrandLogoImage(brandCode: brandCode, layout: .threeByTwo, alignment: .center, renderingMode: .template(AnyShapeStyle(.white)))
                        .frame(height: 20)
                        .background(
                            brandColor?.category(.brandActionBackground)
                                .frame(width: 36, height: 36)
                                .cornerRadius(18)
                        )
                }
                
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(trip.property.name ?? "")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                        .frame(alignment: .leading)
                    
                    Text(trip.stayLocalDateRange, format: .localDate.interval.monthDay)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(theme.textColor.alternateText.colorValue)
                        .frame(alignment: .leading)
                }
                .frame(maxWidth: .infinity)
                
                Spacer()
                
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(theme.iconColor.iconDefault.colorValue)
                        .padding(.bottom, 16)
                }

            }
            .padding(.horizontal, with: .spaceXLarge)
//            .padding(.vertical, 12)
        }
    }
}

struct ChatScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(MessageStore.self) private var messageStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.scenePhase) private var scenePhase
    
    @State private var inputText: String = ""
    @FocusState private var inputIsFocused: Bool
    @State private var isSendingMsg = false
    
    @State private var lastFocusState = false
    
    var body: some View {
        VStack {
            HorizontalDivider()
            contentView
            inputView
                .padding(.horizontal, with: .spaceLarge)
        }
        .presentationCornerRadius(24)
        .background(theme.backgroundColor.contentBackground.colorValue)
    }
    
    var contentView: some View {
        ScrollViewReader { proxy in
            ScrollView {
                VStack {
                    if messageStore.messages.isEmpty {
                        Text("Welcome to chat with \(trip.property.brand.name ?? ""). Send us a message and representative will be pleased to help.")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(theme.textColor.alternateText.colorValue)
                    }
                    
                    ForEach(Array(messageStore.messages.enumerated()), id: \.1.id) { (index, message) in
                        // check if current message has date, and if a timestamp needs to be displayed
                        if let currentMessageDate = message.serviceCreationDate {
                            let previousMessages = messageStore.messages.prefix(upTo: index)
                            let lastMessageDate = previousMessages.compactMap({ $0.serviceCreationDate }).last ?? Date.distantPast
                            
                            let componentsDelta = Calendar.current.dateComponents([.hour], from: lastMessageDate, to: currentMessageDate)
                            let hoursDelta = componentsDelta.hour ?? 0
                            let shouldInsertTimestamp = abs(hoursDelta) >= 1
                            
                            messageRow(message, insertTimestamp: shouldInsertTimestamp)
                        } else {
                            messageRow(message)
                        }
                    }
                    
                    Spacer()
                }
            }
            .contentMargins(SpaceToken.appMargin.size)
            .scrollIndicators(.hidden)
            .onChange(of: messageStore.messages) { _, messages in
                if let last = messages.last, inputIsFocused {
                    withAnimation {
                        proxy.scrollTo(last.id, anchor: .bottom)
                    }
                }
            }
        }
    }
    
    func messageRow(_ message: ChatMessage, insertTimestamp: Bool = false) -> some View {
        VStack {
            if insertTimestamp {
                Text(message.formattedMessageTime ?? "")
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(theme.textColor.alternateText.colorValue)
                    .frame(maxWidth: .infinity, alignment: .center)
                    .padding(.vertical, with: .spaceMedium)
            }
            
            HStack {
                if message.sender == .guest {
                    Spacer(minLength: 60)
                }
                
                VStack {
                    Text(message.text ?? "")
                        .textStyle(.bodySmall)
                        .foregroundStyle(message.sender == .agent ? theme.textColor.defaultText.colorValue : brandColor?.category(.brandActionReverse) ?? .white)
                }
                .padding(.horizontal, with: .spaceLarge)
                .padding(.vertical, 10)
                .background(
                    message.sender == .agent ? theme.backgroundColor.baseBackground.colorValue : brandColor?.category(.brandActionBackground) ?? .black
                )
                .clipShape(
                    UnevenRoundedRectangle(
                        topLeadingRadius: 14,
                        bottomLeadingRadius: message.sender == .agent ? 0 : 14,
                        bottomTrailingRadius: message.sender == .agent ? 14 : 0,
                        topTrailingRadius: 14,
                        style: .circular
                    )
                )
                
                if message.sender == .agent {
                    Spacer(minLength: 60)
                }
            }
            
            if message.status == .failed {
                HStack(space: .spaceSmall) {
                    Spacer()
                    Image(icon: .system(type: .alert))
                        .resizable()
                        .frame(width: 16, height: 16)
                        .foregroundStyle(theme.textColor.errorText.colorValue)
                    Text("Not sent, tap to try again")
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(theme.textColor.errorText.colorValue)
                        .onTapGesture {
                            Task {
                                try? await messageStore.retryPostMessage(message)
                            }
                        }
                }
//                .padding(.vertical, 2)
            }
        }
    }
    
    var inputView: some View {
        HStack(alignment: .center, space: .demiXLarge) {
            TextField("Type a message...", text: $inputText, axis: .vertical)
                .textStyle(.bodyMedium)
                .foregroundStyle(theme.textColor.defaultText.colorValue)
                .lineLimit(3)
                .focused($inputIsFocused)
                .onSubmit {
                    submitMessage()
                }
            
            if isSendingMsg {
                ProgressView()
            } else {
                Image(icon: .system(type: .arrow_forward))
                    .resizable()
                    .scaledToFit()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(inputIsFocused ? theme.iconColor.iconDefault.colorValue : theme.iconColor.iconDisabled.colorValue)
                    .onTapGesture {
                        submitMessage()
                    }
            }
        }
        .padding(.horizontal, with: .spaceLarge)
        .padding(.vertical, 20)
        .frame(maxWidth: .infinity, alignment: .bottomLeading)
        .background(theme.backgroundColor.contentBackground.colorValue)
        .cornerRadius(14)
        .overlay(
            RoundedRectangle(cornerRadius: 14)
            .inset(by: 0.5)
            .stroke(inputIsFocused ? theme.borderColor.actionBorder.colorValue : theme.borderColor.borderDefault.colorValue, lineWidth: 1)
        )
        .onChange(of: scenePhase) { _, newPhase in
            // fix the keyboard issues when screen lock or the app enter foreground from background
            switch newPhase {
            case .inactive:
                lastFocusState = inputIsFocused
                inputIsFocused = false
            case .active:
                if lastFocusState {
                    DispatchQueue.main.async {
                        inputIsFocused = true
                    }
                }
            default:
                break
            }
        }
    }
    
    func submitMessage() {
        isSendingMsg = true
        Task { [inputText] in
            do {
                try await messageStore.postMessage(text: inputText)
            } catch {
                print("Failed to post message: \(error)")
                isSendingMsg = false
            }

            inputIsFocused = false
            self.inputText = ""
            isSendingMsg = false
        }
    }
}

#Preview("Container") {
    ChatScreenContainerView()
        .previewFontLoading()
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
}

#Preview("Sheraton") {
    VStack {
        Text("Presentation base view")
    }
    .sheet(isPresented: .constant(true)) {
        ChatScreen()
    }
    .previewFontLoading()
    .environment(DataStore.mockStore())
    .environment(TripBuilder.inStay)
    .environment(MessageStore.mockStore())
    .environment(\.hotelBrand, .sheraton)
}
