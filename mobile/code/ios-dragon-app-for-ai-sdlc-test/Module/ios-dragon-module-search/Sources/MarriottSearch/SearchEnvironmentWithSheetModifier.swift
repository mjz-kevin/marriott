//
//  SearchEnvironmentWithSheetModifier.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/2/28.
//

import SwiftUI
import CommonData
import CommonUI

public extension View {
    
    @ViewBuilder
    @MainActor
    func deeplinkEnvironment(with deeplinkSearchModule: SearchModule) -> some View {
        modifier(SearchEnvironmentWithSheetModifier(deeplinkSearchModule: deeplinkSearchModule))
    }
}

private struct SearchEnvironmentWithSheetModifier: ViewModifier {
    
    @Environment(\.authEnvironment) var authEnvironment
    let deeplinkSearchModule: SearchModule
    
    func body(content: Content) -> some View {
        @Bindable var searchDeepLinkEnvironment = deeplinkSearchModule.deepLinkEnvironment
        
        content
            .fullScreenCoverWithAuth(
                item: $searchDeepLinkEnvironment.deeplinkResource,
                environment: authEnvironment,
                content: {
                    deeplinkSearchModule
                        .deeplinkView(deeplinkResource: $0)
            })
    }
}

extension SearchModule {
    
    @MainActor
    func deeplinkView(deeplinkResource: DeeplinkResource) -> some View {
        withDeeplinkEnvironment(
            withNavigationStack(
                withSheets(
                    withNavigationDestination(
                        DeeplinkView(delegate: delegate, searchDeeplinkResource: deeplinkResource)
                    )
                )
            )
        )
        .environment(environment)
        .snackbarContainer()
    }
}

private extension SearchModule {
    
    func withDeeplinkEnvironment<Content: View>(_ content: Content) -> some View {
        content.modifier(SearchWithDeeplinkEnvironmentModifier())
    }
}

private struct SearchWithDeeplinkEnvironmentModifier: ViewModifier {
    
    @State var searchCriteriaEnvironment: SearchCriteriaEnvironment = .init(searchCriteria: NewSearchCriteria.default, kind: .nonOrganic)
    
    func body(content: Content) -> some View {
        content
            .environment(searchCriteriaEnvironment)
    }
}
