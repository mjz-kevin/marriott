//
//  EnvironmentOverride.swift
//  DragonApp
//
//  Created by Tao on 2026/5/13.
//

import MarriottKeys
import Common
import Foundation

extension KeyRing {
    public static func getDefaultKeys() -> Keys {
#if DEBUG
        /// 默认走 Dev Settings（预设 / JSON 导入）。本地需固定环境时，注释掉下一行并改用下方的 `APIKeys`。
        /// 含真实密钥的改动勿提交；CI 会用 EnvironmentOverride.swift.envsubst 生成 Release 版本。
        ///
        ///
        if APIEnvironmentStore.usesCustomClientID {
            return APIEnvironmentStore.currentKeys
        } else {
            return getEnabledKeys()
        }
        // return APIKeys(
        //     apiClientId: "marriott_ios",
        //     apiClientSecret: "your_secret",
        //     baseUrl: "https://your-environment.example.com"
        // )
#endif
    }
    
#if DEBUG
    static func getEnabledKeys() -> Keys {
        struct DynamicKeys: Keys {
            var apiClientId: String { origin.apiClientId }
            var apiClientSecret: String { origin.apiClientSecret }
            var baseUrl: String { origin.baseUrl }
            
            var origin: Keys {
                if FeatureFlagsManager.shared.configuration.featureFlags.mMRTCNClientIDEnabled {
                    return CNEnvKeys()
                } else {
                    return EnvKeys()
                }
            }
        }
        return DynamicKeys()
    }
#endif
}

#if DEBUG
func EnvKeys() -> APIKeys {
    return APIKeys(
        apiClientId: APIKeySecrets.ClientID.marriottIOS,
        apiClientSecret: APIKeySecrets.Secret.marriottNonPerf,
        baseUrl: APIEnvironmentStore.currentKeys.baseUrl
    )
}

func CNEnvKeys() -> APIKeys {
    return APIKeys(
        apiClientId: APIKeySecrets.ClientID.cnMarriottIOS,
        apiClientSecret: APIKeySecrets.Secret.cnMarriott,
        baseUrl: APIEnvironmentStore.currentKeys.baseUrl
    )
}
#endif
