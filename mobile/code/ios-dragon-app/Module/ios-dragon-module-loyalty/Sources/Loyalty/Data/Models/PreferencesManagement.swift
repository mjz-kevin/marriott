//
//  PreferencesManagement.swift
//  Loyalty
//
//  Created by James Kennedy on 12/18/24.
//

import Foundation
import SwiftUI
import UXL


@Observable
class PreferencesManagement {
    let uxlService: ApolloGQLService
    let altCustomerId: String
    
    
    
    init(uxlService: ApolloGQLService, altCustomerId: String) {
        self.uxlService = uxlService
        self.altCustomerId = altCustomerId
    }
    
    func hydrate() {
        
    }
}
