// The Swift Programming Language
// https://docs.swift.org/swift-book

import SwiftUI

public class TestModule {
    let dataController: DataController
    let environment: MainEnvironment
    
    public init() {
        dataController = TestModuleDataControler()
        environment = MainEnvironment(dataController: dataController)
    }
    
    public func hello() -> String {
        return "world"
    }
    
    @MainActor
    @ViewBuilder public func entryView() -> some View {
        ModuleEntryView()
            .environment(environment)
    }
}
