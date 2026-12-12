//
//  Request.swift
//  MBoxes
//
//  Created by Ethan on 2025/9/2.
//

public extension Mbox {
    
    struct Request: Sendable {
        
        let name: Name
        let parameters: [Parameter: String]
        let defaultContent: String?
        
        public init(name: Name, parameters: [Parameter: String] = [:], defaultContent: String? = nil) {
            self.name = name
            self.parameters = parameters
            self.defaultContent = defaultContent
        }
    }
    
    struct TypedRequest: Sendable {
        
        let name: Name
        let parameters: [Parameter: String]
        let responseType: MboxComponent.Type
        let defaultContent: String?
        
        public init<T: MboxComponent>(name: Name, parameters: [Parameter: String] = [:], responseType: T.Type, defaultContent: String? = nil) {
            self.name = name
            self.parameters = parameters
            self.responseType = responseType
            self.defaultContent = defaultContent
        }
    }
}
