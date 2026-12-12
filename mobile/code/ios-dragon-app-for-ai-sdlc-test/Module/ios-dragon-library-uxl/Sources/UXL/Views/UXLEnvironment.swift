import SwiftUI 


public extension EnvironmentValues {
    @Entry var fetcher: any FetcherAsync = FetcherDefault()
}

public struct ApolloFetcherPreviewModifier: PreviewModifier {
    public static func makeSharedContext() throws -> ApolloGQLService {
#if DEBUG
        let configuration: ApolloGQLServiceConfiguration = .tst1Environment
#else
        let configuration: ApolloGQLServiceConfiguration = .securityProdEnviroment
#endif
        let credentialManager: CredentialManagerActor = .noStorage
        
        return try ApolloGQLService(configuration: configuration, credentialManager: credentialManager)
    }
    
    public func body(content: Content, context: ApolloGQLService) -> some View {
        content
            .environment(\.fetcher, context)
    }
    
}

extension PreviewTrait where T == Preview.ViewTraits {
    static let fetcher: Self = .modifier(ApolloFetcherPreviewModifier())
}

