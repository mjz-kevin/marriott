//
//  ContentBaseModel.swift
//  MBoxes
//
//  Created by Ethan on 2025/9/15.
//

public struct ContentBaseModel<T: MboxComponent>: MboxComponent {
    
    public let lineupItems: [LineupItem]?
    
    public struct LineupItem: MboxComponent {
        
        public let source: [String]?
        public let sourceContent: [T]?
        public let sourceIdentifier: String?
        public let sourceSubIdentifier: String?
        public let sourceParameters: [String: String]?
    }
}

public struct BlankModel: MboxComponent {}
