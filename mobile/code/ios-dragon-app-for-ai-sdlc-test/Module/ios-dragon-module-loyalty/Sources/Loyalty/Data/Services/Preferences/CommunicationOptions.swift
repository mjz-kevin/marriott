//
//  CommunicationOptions.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/29/25.
//

import Foundation

/// Communication Option Methods
enum CommunicationOptionMethod: String, Codable {
    case email = "EML"
    case sms = "SMS"
    case all = "ALL"
    case push = "PUSH"
    case ps = "PS"
    case postal = "POST"
    
    var lookupInput: LoyaltyUXLGraph.LookupInput {
        return .init(code: self.rawValue)
    }
}


/// Communication Option Types
enum CommunicationOptionType: String, Codable {
    case hotelDeals = "HTLDS"
    case program = "PRGRM"
    case partner = "PRTNR"
    case survey = "SRVY"
    case transactional = "TRNS"
    case marketing = "MRKT"
    case research = "RSRCH"
    case personalizedServices = "PSERVICES"
    case general = "GNRL"
    
    var lookupInput: LoyaltyUXLGraph.LookupInput {
        return .init(code: self.rawValue)
    }
}


struct CommunicationOptionInput: Equatable, Sendable, Codable {
    var key: CommunicationOptionInputKey
    var subscribed: Bool
    
    var uxlInput: LoyaltyUXLGraph.CustomerCommunicationOptionInput {
        return .init(

            type: .init(key.type.lookupInput),
            method: .init(key.method.lookupInput),
            subscribed: .some(subscribed)
        )
    }
}

struct CommunicationOptionInputKey: Hashable, Sendable, Codable {
    var type: CommunicationOptionType
    var method: CommunicationOptionMethod
}

struct CommunicationOptionsForm: Equatable {
    // Account & Trip Notifications
    var accountNotifySMS: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .transactional, method: .sms)]
        }
        set {
            communicationOptionInputs[.init(type: .transactional, method: .sms)] = newValue
        }
    }
    var accountNotifyPush: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .transactional, method: .push)]
        }
        set {
            communicationOptionInputs[.init(type: .transactional, method: .push)] = newValue
        }
    }
    
    // Group Offers & Marketing
    var groupOffersEmail: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .program, method: .email)]
        }
        set {
            communicationOptionInputs[.init(type: .program, method: .email)] = newValue
        }
    }
    var groupOffersSMS: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .marketing, method: .sms)]
        }
        set {
            communicationOptionInputs[.init(type: .marketing, method: .sms)] = newValue
        }
    }
    var groupOffersPostal: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .general, method: .postal)]
        }
        set {
            communicationOptionInputs[.init(type: .general, method: .postal)] = newValue
        }
    }
    var groupOffersPush: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .marketing, method: .push)]
        }
        set {
            communicationOptionInputs[.init(type: .marketing, method: .push)] = newValue
        }
    }
    
    // Misc
    var miscAuthorizedLicenseEmail: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .partner, method: .email)]
        }
        set {
            communicationOptionInputs[.init(type: .partner, method: .email)] = newValue
        }
    }
    
    var miscTargetedAdvertising: Bool?
    
    var miscShareOpinion: CommunicationOptionInput? {
        get {
            communicationOptionInputs[.init(type: .research, method: .all)]
        }
        set {
            communicationOptionInputs[.init(type: .research, method: .all)] = newValue
        }
    }
    var miscPersonalization: Bool?
    
    var communicationOptionInputs: [CommunicationOptionInputKey : CommunicationOptionInput]
    
    init(
        communicationOptionInputs: [CommunicationOptionInput],
         miscTargetedAdvertising: Bool? = nil,
         miscPersonalization: Bool? = nil
    ) {
        self.communicationOptionInputs = Dictionary(uniqueKeysWithValues: communicationOptionInputs.map {
            (CommunicationOptionInputKey(type: $0.key.type, method: $0.key.method), $0)
        })
        
        self.miscTargetedAdvertising = miscTargetedAdvertising
        self.miscPersonalization = miscPersonalization
    }
}

@Observable
class CommunicationOptionsFormModel {
    var current: CommunicationOptionsForm?
    private var original: CommunicationOptionsForm?
    private var service: PreferencesService
    var isCTALoading: Bool = false
    var isLoading: Bool = true
    
    init(service: PreferencesService) {
        self.service = service
    }
    
    @MainActor
    func load() async throws {
        let optionsResult = service.guestCommunicationPreferences()
        
        for try await options in optionsResult {
                        let miscTargetedAdvertising = options.targetedAdvertising
                        let miscPersonalization = options.personalization
            current = .init(
                communicationOptionInputs: options.communicationOptions,
                miscTargetedAdvertising: miscTargetedAdvertising,
                miscPersonalization: miscPersonalization
            )

            original = current
            isLoading = false
        }
    }
    
    @MainActor
    func save() async throws {
        isCTALoading = true
        guard let current, let original else {
            throw NSError()
        }
        
        // refresh revisionToken for the next API call but do not update push notification state.
        try await service.refreshGuestData(skipPushNotificationSync: true)
        let currentOptions = Array(current.communicationOptionInputs.values)
        
        var personalizedOptedOut: Bool? = nil
        if let originalValue = original.miscPersonalization, let currentValue = current.miscPersonalization, originalValue != currentValue {
            personalizedOptedOut = currentValue
        }
        
        var targetedAdvertising: Bool? = nil
        if let originalValue = original.miscTargetedAdvertising, let currentValue = current.miscTargetedAdvertising, originalValue != currentValue {
            targetedAdvertising = currentValue
        }
        
        defer {
            isCTALoading = false
        }
            
        do {
            try await service.guestUpdateCommunicationPreferences(
                options: currentOptions,
                personalizationOptedOut: personalizedOptedOut,
                targetedAdvertising: targetedAdvertising
            )
            
            try await service.refreshGuestData(skipPushNotificationSync: false)
            self.original = current
        }
    }
}
