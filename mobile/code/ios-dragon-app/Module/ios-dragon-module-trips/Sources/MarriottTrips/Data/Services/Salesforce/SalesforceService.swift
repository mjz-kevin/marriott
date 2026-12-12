//
//  Untitled.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/19/25.
//

import Foundation
import UXL

// HTTP header key names
//static NSString *const kMRTMessageIdHeaderKey = @"MessageID";
//static NSString *const kSalesforcePrettyPrintHeaderKey = @"X-PrettyPrint";
// customer id loaded from build config (global app)

@MainActor
final class SalesforceService: MessageService, Sendable {
    fileprivate let configuration: TripsModuleConfiguration.SalesforceConfiguration
    fileprivate let urlSession: URLSession
    
    init(configuration: TripsModuleConfiguration.SalesforceConfiguration, authorizationToken: String) {
        self.configuration = configuration
        
        let configuration = URLSessionConfiguration.default
        configuration.httpAdditionalHeaders = [
            URLRequest.HeaderKey.Authorization: BearerToken(authorizationToken),
            "Accept": "application/json"
        ]
        
        urlSession = URLSession(configuration: configuration)
    }
}

extension SalesforceService {
    func startChatConversation(request: ReadChatMessagesSalesforceRequest) async throws -> (feedId: String, messages: [ChatMessage]) {
        let messageReadingPath = "/apexrest/v1.0/chatmessages"

        guard var urlComponents = URLComponents(string: "\(configuration.baseUrl)\(messageReadingPath)") else {
            throw SalesforceServiceError.invalidUrl
        }
          
        urlComponents.queryItems = request.urlQueryItems
        guard let url = urlComponents.url else {
            throw SalesforceServiceError.invalidUrl
        }

        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "GET"

        let (data, response) = try await urlSession.data(for: urlRequest)
        
        guard (response as? HTTPURLResponse)?.statusCode != 401 else {
            throw SalesforceServiceError.invalidSessionId
        }
        
        let decoder = JSONDecoder()
        let isoFormatter = ISO8601DateFormatter()
        isoFormatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        decoder.dateDecodingStrategy = .custom { decoder in
            let container = try decoder.singleValueContainer()
            let dateString = try container.decode(String.self)
            guard let date = isoFormatter.date(from: dateString) else {
                throw DecodingError.dataCorruptedError(in: container, debugDescription: "Cannot decode date string \(dateString)")
            }
            return date
        }
        let decodedResponse = try decoder.decode(ReadChatMessageResponse.self, from: data)

        return (feedId: decodedResponse.feedId, messages: decodedResponse.chatMessages)
    }
    
    func readChatMessages(request: ReadChatMessagesSalesforceRequest) async throws -> [ChatMessage] {
        let messageReadingPath = "/apexrest/v1.0/chatmessages"

        guard var urlComponents = URLComponents(string: "\(configuration.baseUrl)\(messageReadingPath)") else {
            throw SalesforceServiceError.invalidUrl
        }
        
        urlComponents.queryItems = request.urlQueryItems
        guard let url = urlComponents.url else {
            throw SalesforceServiceError.invalidUrl
        }
        
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "GET"
        
        let (data, _) = try await urlSession.data(for: urlRequest)

        let decoder = JSONDecoder()
        let isoFormatter = ISO8601DateFormatter()
        isoFormatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        decoder.dateDecodingStrategy = .custom { decoder in
            let container = try decoder.singleValueContainer()
            let dateString = try container.decode(String.self)
            guard let date = isoFormatter.date(from: dateString) else {
                throw DecodingError.dataCorruptedError(in: container, debugDescription: "Cannot decode date string \(dateString)")
            }
            return date
        }
        let decodedResponse = try decoder.decode(ReadChatMessageResponse.self, from: data)

        return decodedResponse.chatMessages
    }
    
    func sendChatMessage(request: SendChatMesssageSalesforceRequest) async throws {
        let messageSendingPath = "/data/v36.0/connect/communities/\(configuration.communityId)/chatter/feed-elements/\(request.feedElementId)/capabilities/comments/items"

        guard let urlComponents = URLComponents(string: "\(configuration.baseUrl)\(messageSendingPath)") else {
            throw SalesforceServiceError.invalidUrl
        }
        
        guard let url = urlComponents.url else {
            throw SalesforceServiceError.invalidUrl
        }
        
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "POST"
        urlRequest.addValue("false", forHTTPHeaderField: "X-Chatter-Entity-Encoding")
        urlRequest.addValue("application/json", forHTTPHeaderField: "Content-Type")
        
        urlRequest.httpBody = try? JSONSerialization.data(withJSONObject: request.bodyParameters)
        
        let (_, _) = try await urlSession.data(for: urlRequest)
        
        // looks like response is not needed, all messages are pulled after
        // parse response
//        let decoder = JSONDecoder()
//        decoder.dateDecodingStrategy = .iso8601
    }
}

extension SalesforceService {
    enum ResponseKey: String {
        case feedId = "feedId"
        case chatMessages = "chatMessages"
    }
    
    enum SalesforceServiceError: Error {
        case invalidUrl
        case invalidSessionId
    }
    
    struct ReadChatMessageResponse: Decodable {
        let feedId: String
        let chatMessages: [ChatMessage]
        
        enum CodingKeys: String, CodingKey {
            case comments
            case records
            case feedId
            case guestId
        }
        
        enum MessageCodingKeys: String, CodingKey {
            case text
            case id
            case user
            case createdDate
        }
        
        init(from decoder: any Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)
            let feedId = try container.decode(String.self, forKey: .feedId)
            self.feedId = feedId

            var chatMessages = [ChatMessage]()

            if container.contains(.comments) {
                let guestId = try container.decode(String.self, forKey: .guestId)
                let commentsContainer = try container.nestedContainer(keyedBy: CodingKeys.self, forKey: .comments)
                var recordsContainer = try commentsContainer.nestedUnkeyedContainer(forKey: .records)

                while recordsContainer.isAtEnd == false {
                    let messageContainer = try recordsContainer.nestedContainer(keyedBy: MessageCodingKeys.self)

                    let messageText = try messageContainer.decode(String.self, forKey: .text)
                    let messageId = try messageContainer.decode(String.self, forKey: .id)

                    let userContainer = try messageContainer.nestedContainer(keyedBy: MessageCodingKeys.self, forKey: .user)
                    let userId = try userContainer.decode(String.self, forKey: .id)
                    let createdDate = try messageContainer.decode(Date.self, forKey: .createdDate)

                    chatMessages.append(ChatMessage(type: guestId == userId ? .sent : .recieved, isLoading: false, text: messageText, ordinal: 0, subOrdinal: 0, serviceId: nil, sender: guestId == userId ? .guest : .agent, serviceCreationDate: createdDate, status: nil, isActive: true, serviceRequestId: nil))
                }
            }

            self.chatMessages = chatMessages
        }
    }
    
    struct SendChatMessageResponse: Decodable {
        let message: ChatMessage
        
        enum CodingKeys: String, CodingKey {
            case body
            case text
            case createdDate
            case id
        }
        
        init(from decoder: any Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)
            let bodyContainer = try container.nestedContainer(keyedBy: CodingKeys.self, forKey: .body)
            
            let messageText = try bodyContainer.decode(String.self, forKey: .text)
            let messageDate = try container.decode(Date.self, forKey: .createdDate)
            let messageId = try container.decode(String.self, forKey: .id)
            
            message = ChatMessage(type: .sent, isLoading: false, text: messageText, ordinal: 0, subOrdinal: 0, serviceId: messageId, sender: .guest, serviceCreationDate: messageDate, status: nil, isActive: true, serviceRequestId: nil)
        }
    }
}
