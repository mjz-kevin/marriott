//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/18/25.
//

import Foundation
import UXL

@Observable
final class ChatMessage: Identifiable, @unchecked Sendable {
    private(set) var type: MessageType
    /// Show skeleton loading on the message
    private(set) var isLoading: Bool = false
    /// Message content
    let text: String?
    /// Sequence number of the message in the session sent by the guest
    private(set) var ordinal: UInt
    /// Sequence number for the response message sent by the agent
    private(set) var subOrdinal: UInt
    /// Salesforce Id
    private(set) var serviceId: String?
    let sender: Sender?
    /// Message is pre scripted for guest or agent
    let prescriptive: Bool = false
    /// creation date at MPG
    private(set) var serviceCreationDate: Date?
    private(set) var status: Status?
    let isActive: Bool
    /// Service request id related to the chat message.  If provided, GW incident ID will be sent
    let serviceRequestId: String?
    
    var formattedMessageTime: String? {
        guard let serviceCreationDate else { return nil }
                
        let dateFormatter = DateFormatter()
        dateFormatter.timeZone = TimeZone.current
        dateFormatter.dateFormat = "EEEE hh:mm a"
        
        return dateFormatter.string(from: serviceCreationDate)
    }
    
    init(type: MessageType, isLoading: Bool, text: String?, ordinal: UInt, subOrdinal: UInt, serviceId: String?, sender: Sender?, serviceCreationDate: Date?, status: Status?, isActive: Bool, serviceRequestId: String?) {
        self.type = type
        self.isLoading = isLoading
        self.text = text
        self.ordinal = ordinal
        self.subOrdinal = subOrdinal
        self.serviceId = serviceId
        self.sender = sender
        self.serviceCreationDate = serviceCreationDate
        self.status = status
        self.isActive = isActive
        self.serviceRequestId = serviceRequestId
    }
    
    private func setServiceId() {
        serviceId = String(format: "03%lu.03%lu", ordinal, subOrdinal)
    }
    
    func setOrdinal(_ value: UInt) {
        ordinal = value
        setServiceId()
    }
    
    func setSubOrdinal(_ value: UInt) {
        subOrdinal = value
        setServiceId()
    }
    
    func setMessageType() -> MessageType {
        if type == .unknown, sender == .guest {
            type = .sent
        } else if type == .unknown, sender != nil {
            type = .recieved
        }
        
        return type
    }
    
    func setValues(with dictionary: [String: String]) {
        if let messageDateString = dictionary["messageDate"], let messageDate = try? messageDateString.asDate() {
            self.serviceCreationDate = messageDate
        }
    }
    
    func setAsError() {
        self.isLoading = false
        self.status = .failed
    }
}

// MARK: - Type definitions
extension ChatMessage {
    enum MessageType {
        case unknown     // Unknown type
        case sent        // Message was sent from the device
        case recieved    // Message was received by the device
        case canned      // Message is informational
        case pending     // Message has been sent by the device but not acknowledged by the API
        case error       // Message is displaying an error
    }
    
    enum Sender: String {
        case guest = "Guest"
        case agent = "Agent"
    }
    
    // Guestware Status
    enum Status: String {
        case accepted   // submitted to GW
        case created    // created in GW
        case failed     // failed submission or creation in GW
    }
}

// MARK: - Existing convenience mapping
extension ChatMessage {
    var wasSent: Bool {
        type == .sent
    }
    
    var wasRecieved: Bool {
        type == .recieved
    }
    
    var wasSentOrRecieved: Bool {
        wasSent || wasRecieved
    }
    
    var isCanned: Bool {
        type == .canned
    }
}

// MARK: - Compatibility mapping
extension ChatMessage {
    var showSkeleton: Bool {
        isLoading
    }
    
    var sequence: UInt {
        ordinal
    }
    
    var subSequence: UInt {
        subOrdinal
    }
    
    var messageId: String? {
        serviceId
    }
    
    var messageDate: Date? {
        serviceCreationDate
    }
    
    var endSession: Bool {
        isActive == false
    }
    
    var requestId: String? {
        serviceRequestId
    }
}

extension ChatMessage: Equatable, Hashable {
    func hash(into hasher: inout Hasher) {
        hasher.combine(text)
        hasher.combine(serviceId)
    }
    
    static func == (lhs: ChatMessage, rhs: ChatMessage) -> Bool {
        lhs.text == rhs.text &&
        lhs.serviceId == rhs.serviceId
    }
}

extension ChatMessage {
    static func mocks() -> [ChatMessage] {
        let sentDate = Calendar.current.date(byAdding: .hour, value: -5, to: Date())!
        let sentMessage = ChatMessage(type: .sent, isLoading: false, text: "Hi, I'd like some help rescheduling my hotel booking.", ordinal: 0, subOrdinal: 0, serviceId: "0.0", sender: .guest, serviceCreationDate: sentDate, status: .accepted, isActive: true, serviceRequestId: nil)
        
        let cannedDate = Calendar.current.date(byAdding: .minute, value: 1, to: sentDate)!
        let cannedMessage = ChatMessage(type: .canned, isLoading: false, text: "Give us a few moments while we get you set up with a representative. You can close this chat window and get notified when a representative is ready.", ordinal: 0, subOrdinal: 1, serviceId: "0.1", sender: .agent, serviceCreationDate: cannedDate, status: .accepted, isActive: true, serviceRequestId: nil)
        
        let receivedDate = Calendar.current.date(byAdding: .hour, value: 2, to: sentDate)!
        let receivedMessage = ChatMessage(type: .recieved, isLoading: false, text: "Hi, I’m Lara and i’ll be helping you out today. I see you’re staying at the W in Barcelona. What time were you looking to reschedule your booking to?", ordinal: 0, subOrdinal: 2, serviceId: "0.2", sender: .agent, serviceCreationDate: receivedDate, status: .accepted, isActive: true, serviceRequestId: nil)
        
        let errorDate = Calendar.current.date(byAdding: .hour, value: 1, to: sentDate)!
        let errorMessage = ChatMessage(type: .sent, isLoading: false, text: "What are the long term parking options located near the hotel?", ordinal: 1, subOrdinal: 0, serviceId: "1.0", sender: .guest, serviceCreationDate: errorDate, status: .failed, isActive: true, serviceRequestId: nil)
        
        let newDate = Date.now
        let newMessage = ChatMessage(type: .sent, isLoading: false, text: "Hello, I have another request...", ordinal: 2, subOrdinal: 0, serviceId: "2.0", sender: .guest, serviceCreationDate: newDate, status: .accepted, isActive: true, serviceRequestId: nil)
        
        return [sentMessage, cannedMessage, receivedMessage, errorMessage, newMessage]
    }
}
