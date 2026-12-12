//
//  Untitled.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/19/25.
//

import Foundation

// HTTP header key names
//static NSString *const kMRTMessageIdHeaderKey = @"MessageID";
//static NSString *const kSalesforcePrettyPrintHeaderKey = @"X-PrettyPrint";
// customer id loaded from build config (global app)

protocol MessageService {
    func startChatConversation(request: ReadChatMessagesSalesforceRequest) async throws -> (feedId: String, messages: [ChatMessage])
    func readChatMessages(request: ReadChatMessagesSalesforceRequest) async throws -> [ChatMessage]
    func sendChatMessage(request: SendChatMesssageSalesforceRequest) async throws
}

@MainActor
final class MockMessageService: MessageService, @unchecked Sendable {
    private var lastSentMessage: ChatMessage? = nil
    private var messageCount: UInt = 10
    
    func startChatConversation(request: ReadChatMessagesSalesforceRequest) async throws -> (feedId: String, messages: [ChatMessage]){
        return ("mock", [])
    }
    
    func readChatMessages(request: ReadChatMessagesSalesforceRequest) async throws -> [ChatMessage] {
        guard let lastSentMessage else { return [] }
        self.lastSentMessage = nil
        
        return [lastSentMessage]
    }
    
    func sendChatMessage(request: SendChatMesssageSalesforceRequest) async throws {
        let message = ChatMessage(type: .sent, isLoading: false, text: request.message, ordinal: messageCount, subOrdinal: 0, serviceId: UUID().uuidString, sender: .guest, serviceCreationDate: Date.now, status: .created, isActive: true, serviceRequestId: nil)
        messageCount += 1
        lastSentMessage = message
    }
}



// check trip for chat service request, grab id
// create service request for chat option if it doesn't exist
// create message store with service request id, read messages, set feed id

