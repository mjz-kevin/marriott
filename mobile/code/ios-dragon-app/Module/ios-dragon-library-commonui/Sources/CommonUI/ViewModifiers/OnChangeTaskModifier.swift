//
//  OnChangeTaskModifier.swift
//  CommonUI
//
//  Created by iwang632 on 2026/3/3.
//

import SwiftUI

struct OnChangeTaskModifier<V: Equatable & Sendable>: ViewModifier {
    @State private var task: Task<Void, Never>? = nil
    @State private var isInitialActionExecuted: Bool = false
    
    let value: V
    let initial: Bool
    let priority: TaskPriority
    let action: (V, V) async -> Void
    
    func body(content: Content) -> some View {
        content
            .onChange(of: value, initial: false) { oldValue, newValue in
                task?.cancel()
                task = Task(priority: priority) {
                    await action(oldValue, newValue)
                }
            }
            .onChange(of: value, initial: initial) { oldValue, newValue in
                if initial, isInitialActionExecuted == false {
                    task?.cancel()
                    task = Task(priority: priority) {
                        await action(oldValue, newValue)
                    }
                    isInitialActionExecuted = true
                }
            }
    }
}

extension View {
    public func taskOnChange<V>(
        of value: V,
        initial: Bool = false,
        priority: TaskPriority = .userInitiated,
        _ action: @escaping (_ oldValue: V, _ newValue: V) async -> Void
    ) -> some View where V : Equatable & Sendable {
        modifier(OnChangeTaskModifier(value: value, initial: initial, priority: priority, action: action))
    }
}
