//
//  JSONDecoder+Utils.swift
//  MBoxes
//
//  Created by Ethan on 2025/8/28.
//

import Foundation

public extension JSONDecoder {
    
    static func decode<T: Codable>(from json: String?) throws -> T {
        do {
            guard let json else { throw DecodingError.valueNotFound(T.self, .init(codingPath: [],
                                                                                  debugDescription: "valueNotFound")) }
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try decoder.decode(T.self, from: Data(json.utf8))
        } catch {
            throw error
        }
    }
}

extension MboxComponent {
    
    static func decode(from json: String?) throws -> Self {
        do {
            guard let json else { throw DecodingError.valueNotFound(Self.self, .init(codingPath: [],
                                                                                     debugDescription: "valueNotFound")) }
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try decoder.decode(Self.self, from: Data(json.utf8))
        } catch {
            throw error
        }
    }
}
