import Apollo
import Foundation
import MarriottMobileKey
import Observation
import UXL

@MainActor
@Observable
class MainEnvironment {
    // MARK: - Tab State

    var selectedTab: MobileKeyHarnessTabItem = .keys
    var selectedPluginType: PluginType = .mock

    // MARK: - Module

    let mobileKeyModule: MobileKeyModule

    // MARK: - Services

    let credentialManager: CredentialManagerActor
    let fetcher: FetcherAsync
    let mobileKeyService: UXLMobileKeyService

    let authEnvironment: AuthEnvironment
    
    private var guestData: (any GuestData)?
    
    var customerId: String? { guestData?.customerId }
    var altCustomerId: String? { guestData?.altCustomerId }
    
    // MARK: - Initialization

    init(
        configuration: ApolloGQLServiceConfiguration = .tst1Environment.copyConfig(url: "https://gatewaydsapstg1.marriott.com/v1/graph/experimental", credential: .init(clientId: "marriott_ios", clientSecret: "We1THVeH2keikRKtb3pJTTYbSnSfomzAHTO3ho0aNqqdIuEP9Bw7EL7rS5C6pson")),
        credentialManager: CredentialManagerActor = CredentialManagerActor.withKeychain
    ) {
        // Initialize credential manager
        self.credentialManager = credentialManager

        // Initialize fetcher (FetcherAsync protocol, implemented by ApolloGQLService)
        do {
            self.fetcher = try ApolloGQLService(
                configuration: configuration,
                credentialManager: credentialManager
            )
        } catch {
            fatalError("Failed to initialize Apollo service: \(error)")
        }

        // Initialize mobile key service
        self.mobileKeyService = UXLMobileKeyService(fetcher: fetcher)

        // Initialize auth environment (must be before MobileKeyModule)
        self.authEnvironment = AuthEnvironment(fetcher: fetcher, credentialManager: credentialManager)

        // Initialize MobileKey module with the service and auth environment
        let moduleConfig = MobileKeyModuleConfiguration(
            mobileKeyService: mobileKeyService,
            authEnvironment: authEnvironment,
            plugins: []
        )
        self.mobileKeyModule = MobileKeyModule(configuration: moduleConfig)

        // Register MainEnvironment with auth environment
        Task {
            await authEnvironment.register(module: self)
        }

        // Register plugins after module initialization
        registerPlugins()
    }

    // MARK: - Plugin Registration

    private func registerPlugins() {
        // Register Onity plugin with development configuration
        let onityPlugin = MobileKeyPluginOnity(configuration: .development)
        mobileKeyModule.registerPlugin(onityPlugin)

        // Register Ving plugin with development configuration
        let vingPlugin = MobileKeyPluginVing(configuration: .development)
        mobileKeyModule.registerPlugin(vingPlugin)

        // Register Saflok plugin with development configuration
        // Note: For real usage, techPassword should come from vault (SAFLOK_KEY)
        let saflokConfig = SaflokConfiguration.builder()
            .development()  // Uses integration URL
            .techPassword("")  // Empty for harness - set via SaflokFrameworkView
            .build()
        let saflokPlugin = MobileKeyPluginSaflok(configuration: saflokConfig)
        mobileKeyModule.registerPlugin(saflokPlugin)

        // Register Mock plugin
        let mockPlugin = MobileKeyPluginMock(vendorId: "Mock")
        mobileKeyModule.registerPlugin(mockPlugin)
    }

    // MARK: - View Model Access

    /// Get a view model for a specific vendor
    func viewModel(for type: PluginType) -> MobileKeyVendorViewModel? {
        return mobileKeyModule.viewModel(for: type.rawValue)
    }

    /// Get a plugin for a specific vendor
    func plugin(for type: PluginType) -> MobileKeyPlugin {
        guard let plugin = mobileKeyModule.plugin(for: type.rawValue) else {
            fatalError("Plugin not registered for vendor: \(type.rawValue)")
        }
        return plugin
    }

    // MARK: - Status Queries

    /// Get status for all registered vendors
    func allPluginStatuses() async -> [(vendor: String, initialized: Bool, registered: Bool)] {
        return await mobileKeyModule.vendorStatuses()
    }
}


extension MainEnvironment: @MainActor AuthAwareObserver {
    func observeAuthState(_ stream: some AsyncSequence<UXL.AuthState, Never>) async {
        for await authState in stream {
            await updateAuthState(authState)
        }
    }
    
    private func updateAuthState(_ state: AuthState) async {
        switch state {
        case .loggedIn(let guestData):
            self.guestData = guestData
        default:
            guestData = nil
        }
    }
}
