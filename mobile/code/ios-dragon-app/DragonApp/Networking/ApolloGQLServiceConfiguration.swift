//
//  ApolloGQLServiceConfiguration.swift
//  DragonApp
//
//  Created by Tao on 2026/5/13.
//  

import Foundation
import UXL
import MarriottKeys
import Common
import CommonData

extension ApolloGQLServiceConfiguration {
    nonisolated static let `default`: ApolloGQLServiceConfiguration = {
        let keys: Keys = {
            let isDynamicHostFeatureEnabled = FeatureFlagsManager.shared.configuration.featureFlags.mMRTDynamicHostFeature
            if isDynamicHostFeatureEnabled,
               let dynamicHostUrl = MobileConfigManager.shared.configuration.dynamicHostUrl, dynamicHostUrl.isValidURL,
               let validURL = URL(string: dynamicHostUrl) {
                let defaultKeys = KeyRing.getDefaultKeys()
                return MarriottKeys.APIKeys(
                    apiClientId: defaultKeys.apiClientId,
                    apiClientSecret: defaultKeys.apiClientSecret,
                    baseUrl: validURL.appending(path: "/v1/graph").absoluteString
                )
            } else {
                return KeyRing.getDefaultKeys()
            }
        }()
        
        let config = ApolloGQLServiceConfiguration.appConfig(keys: keys)
        return config.copyConfig(
            httpInterceptors: [CBDTInterceptor.self, AkamaiBMPGraphQLInterceptor.self, EdgeOneInterceptor.self],
            eapiInterceptors: [
                CBDTInterceptor(),
                AkamaiBMPEAPIInterceptor(),
                EdgeOneInterceptor(),
                EAPIBasicAuthOnlyInterceptor(
                    basicCredential: config.basicCredential
                ),
                EAPIPropertyCodeInterceptor(),
                QRVAuthenticator.AuthInterceptor()
            ]
        )
    }()
}
