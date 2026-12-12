//
//  PreferencesService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 6/2/25.
//

import Foundation
import Common

struct CommunicationPreferences {
    var revisionToken: String
    var preferredLanguage: String?
    var communicationOptions: [CommunicationOptionInput] = []
    var targetedAdvertising: Bool? = nil
    var personalization: Bool? = nil
}

extension CommunicationPreferences: Samplable {
    static var sample: CommunicationPreferences {
        .init(revisionToken: "A_REVISION_TOKEN",
              preferredLanguage: "en",
              communicationOptions: [
                .init(key: .init(type: .transactional, method: .sms), subscribed: true),
                .init(key: .init(type: .transactional, method: .push), subscribed: false)
              ]
        )
    }
    
    static var sampleUpdated: CommunicationPreferences {
        .init(revisionToken: "A_REVISION_TOKEN_UPDATED",
              preferredLanguage: "zh",
              communicationOptions: [
                .init(key: .init(type: .transactional, method: .sms), subscribed: true),
                .init(key: .init(type: .transactional, method: .push), subscribed: true)
              ]
        )
    }
}

@MainActor
protocol PreferencesService {
    func guestCommunicationPreferences() -> any AsyncSequence<CommunicationPreferences, Error>
    func guestUpdateCommunicationPreferences(options: [CommunicationOptionInput]?, personalizationOptedOut: Bool?, targetedAdvertising: Bool?) async throws
    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws
    /// When `true`, refreshes profile/revision token but does not sync push opt-in UserDefaults
    func refreshGuestData(skipPushNotificationSync: Bool) async throws
}

struct MockPreferencesService: PreferencesService {
    var initialDelay: Int = 1
    var updateDelay: Int = 1

    var dealWithError: Error? = nil
    
    func guestCommunicationPreferences() -> any AsyncSequence<CommunicationPreferences, any Error> {
        AsyncThrowingStream { continuation in
            Task {
                try? await Task.sleep(for: .seconds(initialDelay))
                
                guard dealWithError == nil else {
                    
                    continuation.finish(throwing: dealWithError)
                    return
                }
                
                continuation.yield(.sample)
                try? await Task.sleep(for: .seconds(updateDelay))
                continuation.finish()
            }
        }
    }
    
    func guestUpdateCommunicationPreferences(options: [CommunicationOptionInput]?, personalizationOptedOut: Bool?, targetedAdvertising: Bool?) async throws {}
    
    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws { }
    func refreshGuestData(skipPushNotificationSync: Bool) async throws {}
}

extension LoyaltyEnvironment: PreferencesService {
    func guestCommunicationPreferences() -> any AsyncSequence<CommunicationPreferences, any Error> {
        AsyncThrowingStream { continuation in
            Task {
                guard let altCustomerId else {
                    continuation.finish(throwing: SecurityError.notLoggedIn)
                    return
                }
                let query = LoyaltyUXLGraph.IOSChinaGuestCommunicationPreferencesQuery(customerId: altCustomerId)
                
                do {
                    let result = try await uxlService.fetch(query: query)
                    
                    guard let customer = result.data?.customer, let revisionToken = customer.revisionToken else {
                        continuation.finish(throwing: UXLError.unknown)
                        return
                    }
                    
                    let preferredLanguageCode = customer.profile?.preferredLanguage?.code
                    let pushMethod: String = CommunicationOptionMethod.push.rawValue
                    let tranPushKey: String = CommunicationOptionType.transactional.rawValue + pushMethod
                    let markPushKey: String = CommunicationOptionType.marketing.rawValue + pushMethod
                    var keys: [String] = []
                    var communicationOptions = customer.communicationOptions?.compactMap { option in
                        guard let option, let type = CommunicationOptionType(rawValue: option.type?.code ?? ""), let method = CommunicationOptionMethod(rawValue: option.method?.code ?? "") else {
                            return nil as CommunicationOptionInput?
                        }
                        // This is used to prevent the same communications in the dictionary,
                        // or else which will lead to crash
                        let key: String = (option.type?.code ?? "") + (option.method?.code ?? "")
                        // ignore remote market push and transactional push,
                        // take use of local market push / transactional push directly
                        if !keys.contains(key) && key != markPushKey && key != tranPushKey {
                            keys.append(key)
                            return CommunicationOptionInput(key: .init(type: type, method: method), subscribed: option.subscribed ?? false)
                        }
                        return nil
                    }

                    // take use of local market push / transactional push directly
                    let transactionalPushKey: CommunicationOptionInputKey = .init(type: .transactional, method: .push)
                    communicationOptions?.append(CommunicationOptionInput(key: transactionalPushKey, subscribed: customer.isTransactionalPushOn))
                    
                    let marketingPushKey: CommunicationOptionInputKey = .init(type: .marketing, method: .push)
                    communicationOptions?.append(CommunicationOptionInput(key: marketingPushKey, subscribed: customer.isMarketingPushOn))

                    Task {
                        try await PushNotificationService.shared.registService(userId: altCustomerId, transacationalPushOptIn: customer.isTransactionalPushOn, marketingPushOptIn: customer.isMarketingPushOn)
                    }

                    let targetdAdvertisingValue = customer.featuresByGroup?.privacyConsentFeatures?.first(where: {
                        $0?.feature?.code == "allow-targeted-advertising" || $0?.feature?.code == "allow_targeted_advertising"
                    })??.value
                    let targetdAdvertising = targetdAdvertisingValue != nil ? targetdAdvertisingValue == "Y" : nil
                    
                    let personalizationValue = customer.featuresByGroup?.preferencesFeatures?.first(where: {
                        $0?.feature?.enumCode == .optedOutPersonalization
                    })??.value
                    let personalization = personalizationValue != nil ? personalizationValue == "Y" : nil
                    
                    let options = CommunicationPreferences(revisionToken: revisionToken, preferredLanguage: preferredLanguageCode, communicationOptions: communicationOptions ?? [], targetedAdvertising: targetdAdvertising, personalization: personalization)
                    
                    continuation.yield(options)
                } catch {
                    continuation.finish(throwing: error)
                }
                
                continuation.finish()
            }
        }
    }
    
    func guestUpdateCommunicationPreferences(options: [CommunicationOptionInput]?, personalizationOptedOut: Bool?, targetedAdvertising: Bool?) async throws {
        guard let altCustomerId, let revisionToken = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        var options = options
        var isTransactionalPushOn = UserDefaults.forUser(altCustomerId: altCustomerId).bool(forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)
        var isMarketingPushOn = UserDefaults.forUser(altCustomerId: altCustomerId).bool(forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
        if let transactionalPushIndex = options?.firstIndex(where: { $0.key == .init(type: .transactional, method: .push) }) {
            let transactionalPush = options?.remove(at: transactionalPushIndex)
            isTransactionalPushOn = transactionalPush?.subscribed ?? false
        }

        if let marketingPushIndex = options?.firstIndex(where: { $0.key == .init(type: .marketing, method: .push) }) {
            let marketingPush = options?.remove(at: marketingPushIndex)
            isMarketingPushOn = marketingPush?.subscribed ?? false
        }

        let communicationOptionsTask = Task {
            guard let options else { return }
            let inputOptions: [LoyaltyUXLGraph.CustomerCommunicationOptionInput] = options.map(\.uxlInput)
            let input = LoyaltyUXLGraph.UpdateCustomerCommunicationOptionsInput(customerId: altCustomerId,
                                                                                revisionToken: revisionToken,
                                                                                options: .some(inputOptions))
            let mutation = LoyaltyUXLGraph.IOSChinaMutateCommunicationPreferencesMutation(input: input)
            
            let result = try await uxlService.perform(mutation: mutation)
            if result.errors?.first != nil {
                throw NSError()
            }
        }
        
        let customerFeaturesTask = Task {
            var customerFeatures: [LoyaltyUXLGraph.CustomerFeaturesInput] = []
            if let personalizationOptedOut {
                let value: String = personalizationOptedOut ? "Y" : "N"
                customerFeatures.append(LoyaltyUXLGraph.CustomerFeaturesInput(value: value, code: .case(.optedOutPersonalization)))
            }
            
            if let targetedAdvertising {
                let value: String = targetedAdvertising ? "Y" : "N"
                customerFeatures.append(LoyaltyUXLGraph.CustomerFeaturesInput(value: value, code: .case(.allowTargetedAdvertising)))
            }
            
            if customerFeatures.isEmpty { return }
            
            let input = LoyaltyUXLGraph.AddCustomerFeaturesInput(customerId: altCustomerId, customerFeatures: customerFeatures)
            let mutation = LoyaltyUXLGraph.IOSChinaMutateCustomerFeaturesMutation(input: input)
            
            _ = try await uxlService.perform(mutation: mutation)
        }

        let subscriptionTask = Task {
            try await guestUpdateSubscriptions(isTransactionalPushOn, isMarketingOn: isMarketingPushOn)
        }

        try await subscriptionTask.value
        try await communicationOptionsTask.value
        try await customerFeaturesTask.value
    }

    func guestUpdateCoreConsentsAgreement(_ agreed: Bool, country: String) async throws {
        guard let altCustomerId, let _ = guestInformation?.contactInformation.revisionToken else { throw SecurityError.notLoggedIn }
        let value: String = agreed ? "Y" : "N"
        let input = LoyaltyUXLGraph.AddCustomerFeaturesInput(
            customerId: altCustomerId,
            customerFeatures: [
                LoyaltyUXLGraph.CustomerFeaturesInput(value: value, code: .case(.coreRequiredConsent)),
                LoyaltyUXLGraph.CustomerFeaturesInput(value: country, code: .case(.coreRequiredConsentCountry))
            ]
        )
        let mutation = LoyaltyUXLGraph.IOSChinaMutateCustomerFeaturesMutation(input: input)
        
        _ = try await uxlService.perform(mutation: mutation)
    }

    func guestUpdateSubscriptions(_ isTransactionOn: Bool, isMarketingOn: Bool) async throws {
        guard let altCustomerId else { throw SecurityError.notLoggedIn }
        UserDefaults.forUser(altCustomerId: altCustomerId).set(isMarketingOn, forKey: PushNotificationUserDefaultsKeys.marketingPushOptIn)
        UserDefaults.forUser(altCustomerId: altCustomerId).set(isTransactionOn, forKey: PushNotificationUserDefaultsKeys.transactionalPushOptIn)
        let input: LoyaltyUXLGraph.UpdateCustomerSubscriptionsInput = .init(customerId: altCustomerId, subscriptions: [
            .init(subscribed: .some(isTransactionOn),
                  type: .some(.init(code: "MGRS")),
                  brand: .some(.init(code: "All")),
                  method: .some(.init(code: "Push")),
                  deviceId: .some(BaseFoundation.deviceIdentifier),
                  guestServiceDeviceId: .some(BaseFoundation.deviceIdentifier),
                 )
        ])
        let mutation = LoyaltyUXLGraph.IOSChinaMutatePushSubscriptionsMutation(input: input)
        try await uxlService.perform(mutation: mutation)
        try await PushNotificationService.shared.registService(userId: altCustomerId,
                                                               transacationalPushOptIn: isTransactionOn,
                                                               marketingPushOptIn: isMarketingOn)
    }
}
