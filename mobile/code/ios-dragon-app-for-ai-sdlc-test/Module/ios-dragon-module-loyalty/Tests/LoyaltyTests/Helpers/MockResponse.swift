//
//  MockUXLResponse.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/3/25.
//

import Foundation


enum MockResponse: String {
    case paymentMethodExample
    case paymentMethodsList
    case guestProfile
    case personalizedStayFeatures
    case guestAccountActivity
    case preferenceEditorValuesInterests
    
    var jsonURL: URL? {
        let bundle = Bundle.module
        
        return bundle.url(forResource: self.rawValue, withExtension: "json")
    }
    
    var data: Data? {
        return Data.mockDataResponse(mock: self)
    }
}


extension Data {
    static func mockDataResponse(mock: MockResponse) -> Data? {
        guard let url = mock.jsonURL else { return nil }
        
        return try? Data(contentsOf: url)
    }
}
