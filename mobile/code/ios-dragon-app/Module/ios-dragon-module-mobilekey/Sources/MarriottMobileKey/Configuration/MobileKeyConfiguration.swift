//
//  MobileKeyConfiguration.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-31.
//

import Foundation

// MARK: - Main Configuration

/// Configuration container for all vendor plugins
/// Use the chainable builder pattern to construct configurations
public struct MobileKeyConfiguration: Sendable {
    public let onity: OnityConfiguration
    public let ving: VingConfiguration
    public let saflok: SaflokConfiguration

    public static func builder() -> Builder {
        Builder()
    }

    // MARK: - Builder

    public final class Builder: @unchecked Sendable {
        private var onityBuilder = OnityConfiguration.Builder()
        private var vingBuilder = VingConfiguration.Builder()
        private var saflokBuilder = SaflokConfiguration.Builder()

        public init() {}

        @discardableResult
        public func onity(_ configure: (OnityConfiguration.Builder) -> OnityConfiguration.Builder) -> Self {
            onityBuilder = configure(onityBuilder)
            return self
        }

        @discardableResult
        public func ving(_ configure: (VingConfiguration.Builder) -> VingConfiguration.Builder) -> Self {
            vingBuilder = configure(vingBuilder)
            return self
        }

        @discardableResult
        public func saflok(_ configure: (SaflokConfiguration.Builder) -> SaflokConfiguration.Builder) -> Self {
            saflokBuilder = configure(saflokBuilder)
            return self
        }

        public func build() -> MobileKeyConfiguration {
            MobileKeyConfiguration(
                onity: onityBuilder.build(),
                ving: vingBuilder.build(),
                saflok: saflokBuilder.build()
            )
        }
    }
}

// MARK: - Onity Configuration

public struct OnityConfiguration: Sendable {
    public let syncUrl: String
    public let pinCode: String

    /// Default configuration for development
    public static let development = OnityConfiguration(
        syncUrl: "dkintekey.keytest.net",
        pinCode: "1234"
    )

    /// Default configuration for production
    public static let production = OnityConfiguration(
        syncUrl: "key.directkey.net",
        pinCode: "1234"
    )

    public static func builder() -> Builder {
        Builder()
    }

    // MARK: - Builder

    public final class Builder: @unchecked Sendable {
        private var syncUrl: String = "dkintekey.keytest.net"
        private var pinCode: String = "1234"

        public init() {}

        @discardableResult
        public func syncUrl(_ url: String) -> Self {
            self.syncUrl = url
            return self
        }

        @discardableResult
        public func pinCode(_ code: String) -> Self {
            self.pinCode = code
            return self
        }

        /// Use development defaults
        @discardableResult
        public func development() -> Self {
            self.syncUrl = OnityConfiguration.development.syncUrl
            self.pinCode = OnityConfiguration.development.pinCode
            return self
        }

        /// Use production defaults
        @discardableResult
        public func production() -> Self {
            self.syncUrl = OnityConfiguration.production.syncUrl
            self.pinCode = OnityConfiguration.production.pinCode
            return self
        }

        public func build() -> OnityConfiguration {
            OnityConfiguration(syncUrl: syncUrl, pinCode: pinCode)
        }
    }
}

// MARK: - Ving Configuration

public struct VingConfiguration: Sendable {
    public let applicationId: String
    public let lockServiceCode: Int

    public enum LockServiceCode: Int, Sendable {
        case starwood = 5
        case marriottDevelopment = 1
        case marriottProduction = 11
    }

    /// Default configuration for development
    public static let development = VingConfiguration(
        applicationId: "AAH-MAR",
        lockServiceCode: LockServiceCode.marriottDevelopment.rawValue
    )

    /// Default configuration for production
    public static let production = VingConfiguration(
        applicationId: "AAH-MAR",
        lockServiceCode: LockServiceCode.marriottProduction.rawValue
    )

    /// Starwood configuration (same for dev and prod)
    public static let starwood = VingConfiguration(
        applicationId: "AAH-MAR",
        lockServiceCode: LockServiceCode.starwood.rawValue
    )

    public static func builder() -> Builder {
        Builder()
    }

    // MARK: - Builder

    public final class Builder: @unchecked Sendable {
        private var applicationId: String = "AAH-MAR"
        private var lockServiceCode: Int = LockServiceCode.marriottDevelopment.rawValue

        public init() {}

        @discardableResult
        public func applicationId(_ id: String) -> Self {
            self.applicationId = id
            return self
        }

        @discardableResult
        public func lockServiceCode(_ code: Int) -> Self {
            self.lockServiceCode = code
            return self
        }

        @discardableResult
        public func lockServiceCode(_ code: LockServiceCode) -> Self {
            self.lockServiceCode = code.rawValue
            return self
        }

        /// Use development defaults
        @discardableResult
        public func development() -> Self {
            self.applicationId = VingConfiguration.development.applicationId
            self.lockServiceCode = VingConfiguration.development.lockServiceCode
            return self
        }

        /// Use production defaults
        @discardableResult
        public func production() -> Self {
            self.applicationId = VingConfiguration.production.applicationId
            self.lockServiceCode = VingConfiguration.production.lockServiceCode
            return self
        }

        /// Use Starwood configuration
        @discardableResult
        public func starwood() -> Self {
            self.applicationId = VingConfiguration.starwood.applicationId
            self.lockServiceCode = VingConfiguration.starwood.lockServiceCode
            return self
        }

        public func build() -> VingConfiguration {
            VingConfiguration(applicationId: applicationId, lockServiceCode: lockServiceCode)
        }
    }
}

// MARK: - Saflok Configuration

public struct SaflokConfiguration: Sendable {
    public let appId: UInt
    public let appIdString: String
    public let techUser: String
    public let techPassword: String
    public let backendUrl: String
    public let minPhoneRSSI: Int
    public let minWatchRSSI: Int

    // MARK: - Environment URLs

    /// Development/Integration backend URL
    public static let developmentUrl = "https://integration.legicconnect.com/public"

    /// QA and Production backend URL
    public static let productionUrl = "https://api.legicconnect.com/public"

    // MARK: - Static Configuration Factories

    /// Development configuration with default URL
    /// - Parameter techPassword: Password from vault (SAFLOK_KEY)
    public static func development(techPassword: String) -> SaflokConfiguration {
        SaflokConfiguration(
            appId: 10_007,
            appIdString: "10007",
            techUser: "WalletMarriottTechUser",
            techPassword: techPassword,
            backendUrl: developmentUrl,
            minPhoneRSSI: -65,
            minWatchRSSI: -85
        )
    }

    /// QA configuration (uses production URL)
    /// - Parameter techPassword: Password from vault (SAFLOK_KEY)
    public static func qa(techPassword: String) -> SaflokConfiguration {
        SaflokConfiguration(
            appId: 10_007,
            appIdString: "10007",
            techUser: "WalletMarriottTechUser",
            techPassword: techPassword,
            backendUrl: productionUrl,
            minPhoneRSSI: -65,
            minWatchRSSI: -85
        )
    }

    /// Production configuration
    /// - Parameter techPassword: Password from vault (SAFLOK_KEY)
    public static func production(techPassword: String) -> SaflokConfiguration {
        SaflokConfiguration(
            appId: 10_007,
            appIdString: "10007",
            techUser: "WalletMarriottTechUser",
            techPassword: techPassword,
            backendUrl: productionUrl,
            minPhoneRSSI: -65,
            minWatchRSSI: -85
        )
    }

    public static func builder() -> Builder {
        Builder()
    }

    // MARK: - Builder

    public final class Builder: @unchecked Sendable {
        private var appId: UInt = 10_007
        private var appIdString: String = "10007"
        private var techUser: String = "WalletMarriottTechUser"
        private var techPassword: String = ""
        private var backendUrl: String = SaflokConfiguration.developmentUrl
        private var minPhoneRSSI: Int = -65
        private var minWatchRSSI: Int = -85

        public init() {}

        @discardableResult
        public func appId(_ id: UInt, string: String? = nil) -> Self {
            self.appId = id
            self.appIdString = string ?? String(id)
            return self
        }

        @discardableResult
        public func techUser(_ user: String) -> Self {
            self.techUser = user
            return self
        }

        @discardableResult
        public func techPassword(_ password: String) -> Self {
            self.techPassword = password
            return self
        }

        @discardableResult
        public func backendUrl(_ url: String) -> Self {
            self.backendUrl = url
            return self
        }

        /// Use development defaults (integration URL)
        @discardableResult
        public func development() -> Self {
            self.backendUrl = SaflokConfiguration.developmentUrl
            return self
        }

        /// Use QA defaults (production URL)
        @discardableResult
        public func qa() -> Self {
            self.backendUrl = SaflokConfiguration.productionUrl
            return self
        }

        /// Use production defaults
        @discardableResult
        public func production() -> Self {
            self.backendUrl = SaflokConfiguration.productionUrl
            return self
        }

        @discardableResult
        public func rssiThresholds(phone: Int, watch: Int) -> Self {
            self.minPhoneRSSI = phone
            self.minWatchRSSI = watch
            return self
        }

        public func build() -> SaflokConfiguration {
            SaflokConfiguration(
                appId: appId,
                appIdString: appIdString,
                techUser: techUser,
                techPassword: techPassword,
                backendUrl: backendUrl,
                minPhoneRSSI: minPhoneRSSI,
                minWatchRSSI: minWatchRSSI
            )
        }
    }
}

// MARK: - Convenience Extensions

extension MobileKeyConfiguration {
    /// Create a development configuration
    /// Uses integration URL for Saflok: https://integration.legicconnect.com/public
    /// - Parameter saflokPassword: Saflok tech password from vault (SAFLOK_KEY)
    public static func development(
        saflokPassword: String
    ) -> MobileKeyConfiguration {
        builder()
            .onity { $0.development() }
            .ving { $0.development() }
            .saflok { $0.development().techPassword(saflokPassword) }
            .build()
    }

    /// Create a QA configuration
    /// Uses production URL for Saflok: https://api.legicconnect.com/public
    /// - Parameter saflokPassword: Saflok tech password from vault (SAFLOK_KEY)
    public static func qa(
        saflokPassword: String
    ) -> MobileKeyConfiguration {
        builder()
            .onity { $0.development() }  // QA uses dev Onity settings
            .ving { $0.development() }   // QA uses dev Ving settings
            .saflok { $0.qa().techPassword(saflokPassword) }
            .build()
    }

    /// Create a production configuration
    /// Uses production URL for Saflok: https://api.legicconnect.com/public
    /// - Parameter saflokPassword: Saflok tech password from vault (SAFLOK_KEY)
    public static func production(
        saflokPassword: String
    ) -> MobileKeyConfiguration {
        builder()
            .onity { $0.production() }
            .ving { $0.production() }
            .saflok { $0.production().techPassword(saflokPassword) }
            .build()
    }
}
