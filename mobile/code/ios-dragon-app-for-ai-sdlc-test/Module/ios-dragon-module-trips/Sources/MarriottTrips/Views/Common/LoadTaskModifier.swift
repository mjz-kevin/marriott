//
//  LoadTaskModifier.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/1/25.
//

import SwiftUI

struct LoadTaskModifier: ViewModifier {
    let action: () async throws -> Void

    @State private var hasLoaded = false
    @State private var isLoading = false

    func body(content: Content) -> some View {
        content.task {
            guard !hasLoaded && !isLoading else { return }

            isLoading = true

            defer {
                isLoading = false
            }

            do {
                try await action()
                hasLoaded = true
            } catch {
                // On error, allow retry
            }
        }
    }
}

struct LoadTaskWithIDModifier<ID: Equatable>: ViewModifier {
    let id: ID
    let action: () async throws -> Void

    @State private var loadedID: ID?
    @State private var isLoading = false

    func body(content: Content) -> some View {
        content.task(id: id) {
            guard loadedID != id && !isLoading else { return }

            isLoading = true

            defer {
                isLoading = false
            }

            do {
                try await action()
                loadedID = id
            } catch {
                // On error, allow retry
            }
        }
    }
}

extension View {
    func loadTask(perform action: @escaping () async throws -> Void) -> some View {
        modifier(LoadTaskModifier(action: action))
    }

    func loadTask<ID: Equatable>(
        id: ID,
        perform action: @escaping () async throws -> Void
    ) -> some View {
        modifier(LoadTaskWithIDModifier(id: id, action: action))
    }
}
