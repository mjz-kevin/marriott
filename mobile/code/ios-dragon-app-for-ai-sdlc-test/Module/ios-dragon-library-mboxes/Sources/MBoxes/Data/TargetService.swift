//
//  TargetService.swift
//  MBoxes
//
//  Created by Bain Kennedy on 2/25/25.
//
import Foundation

public enum MBoxDataType {
    case destinationType(url: URL, title: String, imageURL: URL)
}

public protocol TargetService {
    func fetchMBox(with name: String,
                   parameters: [String: String]?,
                   locale: Locale) async throws -> [MBoxDataType]?
}


public class MockTargetService: TargetService {
    public init() { }
    
    public func fetchMBox(with name: String, parameters: [String: String]? = nil, locale: Locale = .current) async throws -> [MBoxDataType]? {
        return nil
    }
}
