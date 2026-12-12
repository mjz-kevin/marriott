// The Swift Programming Language
// https://docs.swift.org/swift-book

import SwiftUI
import MBoxes
import Common
import CommonData
import CommonUI
import UXL

public class DiscoverModuleConfiguration {
    public weak var delegate: DiscoverModuleDelegate?
    
    public init(
        delegate: DiscoverModuleDelegate? = nil
    ) {
        self.delegate = delegate
    }
}

extension EnvironmentValues {
    @MainActor struct DiscoverModuleKey: @preconcurrency EnvironmentKey {
        static let defaultValue: DiscoverModule = DiscoverModule(customerId: nil, configuration: DiscoverModuleConfiguration())
    }
    
    var discoverModule: DiscoverModule {
        get { self[DiscoverModuleKey.self] }
        set { self[DiscoverModuleKey.self] = newValue }
    }
}

@MainActor
@Observable
public class DiscoverModule {
    let configuration: DiscoverModuleConfiguration
    public var mainContentCoordinator: MainContentCoordinator
    let environment: DiscoverEnvironment
    
    var discoverTab: DiscoverTab = .inspiration
    
    var inspirationScrollAnchor: ScrollPosition?
    var loyaltyContentId: String?
    var brandsScrollAnchor: ScrollPosition?
    
    public init(customerId: String?, configuration: DiscoverModuleConfiguration) {
        self.mainContentCoordinator = MainContentCoordinator(customerId: customerId)
        self.configuration = configuration
        self.environment = DiscoverEnvironment()
        DeeplinkManager.shared.register(self)
    }
    
    public func reset(_ customerId: String?) {
        mainContentCoordinator = MainContentCoordinator(
            customerId: customerId,
            contentService: mainContentCoordinator.contentService
        )
    }
}

extension DiscoverModule {
    @ViewBuilder
    public func mainScreen() -> some View {
        DiscoverScreen()
            .environment(\.discoverModule, self)
    }
    
    @ViewBuilder
    public func campaignScreen(mbox: String, ncpid: String) -> some View {
        CampaignScreen(
            viewModel: .init(
                service: CampaignMboxContentService(mbox: Mbox.Name(stringLiteral: mbox), ncpid: ncpid)
            )
        )
        .environment(\.discoverModule, self)
        .snackbarContainer()
    }
    
    @ViewBuilder
    public func campaignScreen(data: String, ncpid: String) -> some View {
        CampaignScreen(
            viewModel: .init(
                service: CampaignJSONContentService(mbox: .init(stringLiteral: ""), json: { data }, ncpid: ncpid)
            )
        )
        .environment(\.discoverModule, self)
        .snackbarContainer()
    }
}
