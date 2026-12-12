//
//  Untitled.swift
//  MarriottTrips
//
//  Created by Alan Downs on 6/19/25.
//

import Foundation
import Common
import CommonUI

//protocol SalesforceRequest {
//    var propertyCode: String? { get }
//    var chatIncidentId: String { get }
//    var since: Date { get }
//    var until: Date { get }
//    var numberOfMessages: Int { get }
//}

/**
 This Request class is used to read messages and other conversation details from the Salesforce
 service based on the Salesforce "case id". It calls a custom endpoint which was created to be
 more mobile friendly by only returning the details we need to present the chat conversation to
 the hotel guest. This call (in addition to its other work) effectively maps the Salesforce Case
 Id to the Salesforce conversation "feed element id".
 */
struct ReadChatMessagesSalesforceRequest {
    let caseId: String
    let direction: MessagesDirection?
    let limit: Int
    let propertyCode: String?
    
    var urlQueryItems: [URLQueryItem] {
        var queryItems = [URLQueryItem]()
        queryItems.append(URLQueryItem(name: "CaseNumber", value: caseId))
        queryItems.append(URLQueryItem(name: "Limit", value: "\(limit)"))
        
        switch direction {
        case .before(timestamp: let date):
            queryItems.append(URLQueryItem(name: "Type", value: "previous"))
            queryItems.append(URLQueryItem(name: "TimeStamp", value: dateFormatter.string(from: date)))
        case .after(timestamp: let date):
            queryItems.append(URLQueryItem(name: "Type", value: "next"))
            queryItems.append(URLQueryItem(name: "TimeStamp", value: dateFormatter.string(from: date)))
        default:
            break
        }
        
        return queryItems
    }
    
    private var dateFormatter: DateFormatter {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd'+'HH:mm:ss"
        dateFormatter.locale = Locale(identifier: "en_US_POSIX")
        dateFormatter.timeZone = TimeZone(secondsFromGMT: 0)
        
        return dateFormatter
    }
}

extension ReadChatMessagesSalesforceRequest {
    enum MessagesDirection {
        case before(timestamp: Date)
        case after(timestamp: Date)
    }
}

struct SendChatMesssageSalesforceRequest {
    let message: String
    let feedElementId: String
    let propertyCode: String?
    
    // where does propertycode go
    var bodyParameters: [String: AnyHashable] {
        [
            "body": [
                "messageSegments": [
                    ["type": "Text", "text": message]
                ]
            ]
        ]
    }
}
