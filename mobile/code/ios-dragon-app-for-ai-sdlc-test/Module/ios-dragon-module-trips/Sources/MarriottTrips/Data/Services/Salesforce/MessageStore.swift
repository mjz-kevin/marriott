//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/27/25.
//

import Foundation
import SwiftUI

enum MessageStoreError: Error {
    case postMessageFailed
    case fetchMessagesFailed
    case retryPostMessageFailed
    case retryMessageInvalid
    case missingFeedId
    case missingPropertyId
}

@MainActor
@Observable
final class MessageStore: @unchecked Sendable {
    fileprivate let serviceRequestId: String
    fileprivate var feedId: String?
    fileprivate let propertyId: String
    fileprivate let configuration: TripsModuleConfiguration.SalesforceConfiguration
    
    fileprivate let messageService: MessageService & Sendable
    fileprivate var pollingTask: Task<(), Never>? = nil
    
    private(set) var messages = [ChatMessage]()
    private(set) var sentReceivedMessages = [ChatMessage]()
    
    /// Creates a message store for the chat session
    /// Token and service request operations must be done before starting a chat session
    /// - Parameters:
    ///   - configuration: Service configuration values
    ///   - authorizationToken: Service token (from CRM token query)
    ///   - serviceRequestId: Chat service request id (from service request mutation)
    ///   - propertyId: Property id for the chat session/trip
    init(configuration: TripsModuleConfiguration.SalesforceConfiguration, authorizationToken: String, serviceRequestId: String, propertyId: String) {
        self.messageService = SalesforceService(configuration: configuration, authorizationToken: authorizationToken)
        
        self.serviceRequestId = serviceRequestId
        self.feedId = nil
        self.propertyId = propertyId
        self.configuration = configuration
        
        Task {
            do {
                try await startChatConversation()
                await setupPollingTask()
            } catch {
                print(error)
            }
        }
    }
    
    convenience init(configuration: TripsModuleConfiguration.SalesforceConfiguration, authorizationToken: String, serviceRequestId: String, trip: Trip) throws {
        guard let propertyId = trip.property.id else { throw MessageStoreError.missingPropertyId }
        
        self.init(configuration: configuration, authorizationToken: authorizationToken, serviceRequestId: serviceRequestId, propertyId: propertyId)
    }
    
    /// Initializer for mock/testing/previews
    init() {
        self.messageService = MockMessageService()
        self.serviceRequestId = "test"
        self.feedId = "test"
        self.propertyId = "test"
        self.configuration = .init()
    }
    
    /// Stop the polling task
    deinit {
        Task { [weak self] in
            await self?.pollingTask?.cancel()
        }
    }
    
    /// Starts the chat conversation.  Reads messages for any previous data and sets the session feed id provided by the service response.
    func startChatConversation() async throws {
        let readRequest = ReadChatMessagesSalesforceRequest(caseId: serviceRequestId, direction: .before(timestamp: .now), limit: configuration.messageBatchSize, propertyCode: propertyId)
        let (feedId, messages) = try await messageService.startChatConversation(request: readRequest)
        
        self.feedId = feedId
        
        if messages.isEmpty {
            self.messages.append(contentsOf: messages)
            sortMessages()
        }
    }
    
    /// Posts a message to the conversation.  If the feed id is not present, then the start conversation operation will be performed
    /// Newer messages will be fetched after posting the message to update the conversation data
    /// Messages that aren't successfully posted are marked as an error and can be resent
    /// - Parameter text: Chat message text to send
    func postMessage(text: String) async throws {
        // fetch messages to get ids (initial)
        if feedId == nil {
            try await startChatConversation()
        }
        guard let feedId else { throw MessageStoreError.missingFeedId }
        
        do {
            let sendRequest = SendChatMesssageSalesforceRequest(message: text, feedElementId: feedId, propertyCode: propertyId)
            try await messageService.sendChatMessage(request: sendRequest)
        } catch {
            print(error)
            
            let lastOrdinal = messages.compactMap(\.ordinal).last ?? 0
            let newOrdinal = lastOrdinal + 1
            let message = ChatMessage(type: .sent, isLoading: true, text: text, ordinal: newOrdinal, subOrdinal: 0, serviceId: nil, sender: .guest, serviceCreationDate: Date.now, status: .created, isActive: true, serviceRequestId: nil)
            message.setAsError()
            addMessage(message)
            
            throw MessageStoreError.postMessageFailed
        }
        
        try await fetchNewerMessages()
    }
    
    /// Retries posting a message that failed to send.  If successful, the failed message is removed from local data and newer message data is retrieved
    /// - Parameter message: Chat message data which is flagged as failed to send previously
    func retryPostMessage(_ message: ChatMessage) async throws {
        guard message.type == .sent, message.status == .failed else { throw MessageStoreError.retryMessageInvalid }
        guard let messageText = message.text else { throw MessageStoreError.retryMessageInvalid }
        guard let feedId else { throw MessageStoreError.missingFeedId }
        
        do {
            let sendRequest = SendChatMesssageSalesforceRequest(message: messageText, feedElementId: feedId, propertyCode: propertyId)
            try await messageService.sendChatMessage(request: sendRequest)
        } catch {
            throw MessageStoreError.retryPostMessageFailed
        }
        
        removeMessage(message)
        try await fetchNewerMessages()
    }
    
    /// Retrieves newer messages based on the last message timestamp
    func fetchNewerMessages() async throws {
        let messsageDate = messages.compactMap(\.messageDate).last ?? Date.distantPast
        try await fetchMessages(direction: .after(timestamp: messsageDate))
    }
    
    /// Retrieves older messages based on the first message timestamp
    func fetchOlderMessages() async throws {
        let messageDate = messages.compactMap( \.messageDate).first ?? Date.distantFuture
        try await fetchMessages(direction: .before(timestamp: messageDate))
    }
}

fileprivate extension MessageStore {
    // add and reorder (based on timestamp first then salesforce id)
    func addMessage(_ message: ChatMessage) {
        guard messages.contains(where: { $0 == message }) == false else { return }
        
        messages.append(message)
        sortMessages()
    }
    
    func removeMessage(_ message: ChatMessage) {
        messages.removeAll(where: { $0 == message })
    }
    
    func setupPollingTask() async {
        guard Task.isCancelled == false, pollingTask == nil else { return }
        print("Setting up messages polling task...")
        
        let pollingTime = configuration.defaultPollingTime
        
        pollingTask = Task(priority: .utility) { [weak self] in
            while Task.isCancelled == false {
                guard self != nil else {
                    print("cancelling messages polling task")
                    self?.pollingTask?.cancel()
                    return
                }
                print("messages polling task - triggering update")
                
                try? await self?.fetchNewerMessages()
                try? await Task.sleep(for: .seconds(pollingTime))
            }
        }
    }
    
    func insertChatMessage(text: String, type: ChatMessage.MessageType, date: Date?, showSkeleton: Bool) {
        let messageDate = date ?? Date()
        let newMessage = ChatMessage(type: type, isLoading: false, text: text, ordinal: 0, subOrdinal: 0, serviceId: nil, sender: nil, serviceCreationDate: messageDate, status: nil, isActive: true, serviceRequestId: nil)
        
        messages.append(newMessage)
    }
    
    func sortMessages() {
        messages.sort { (message1, message2) -> Bool in
            guard let date1 = message1.messageDate, let date2 = message2.messageDate else {
                if message1.messageDate == nil && message2.messageDate == nil {
                    return message1.messageId ?? "" < message2.messageId ?? ""
                }
                return message1.messageDate == nil
            }

            if date1 == date2 {
                return message1.messageId ?? "" < message2.messageId ?? ""
            }
            return date1 < date2
        }
    }
    
    func fetchMessages(direction: ReadChatMessagesSalesforceRequest.MessagesDirection) async throws {
        let readRequest = ReadChatMessagesSalesforceRequest(caseId: self.serviceRequestId, direction: direction, limit: configuration.messageBatchSize, propertyCode: propertyId)
        let newMessages = try await messageService.readChatMessages(request: readRequest)
        
        let newMessageSet = Set(newMessages)
        messages.removeAll(where: { newMessageSet.contains($0) })
        messages.append(contentsOf: newMessages)
        sortMessages()
    }
}

extension MessageStore {
    static func mockStore() -> MessageStore {
        let store = MessageStore()
        store.messages = ChatMessage.mocks()
        
        return store
    }
}
