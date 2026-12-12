//
//  BaseSnapshotTest.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 11/3/25.
//

import SnapshotTesting
import SwiftUI
import UIKit
import XCTest

class BaseSnapshot: XCTestCase {
    
    override func setUp() {
        super.setUp()
    }
    
    let devices: [ViewImageConfig] = [
        .iPhone13Pro,
        .iPhone13ProMax,
        .iPhoneSe,        
    ]

    func verifySnapshot<V: View>(
        _ view: V,
        on config: ViewImageConfig = .iPhone13Pro,
        delay: TimeInterval = 0.2,
        precision: Float = 0.99,
        perceptualPrecision: Float = 0.99,
        named name: String? = nil,
        file: StaticString = #filePath,
        testName: String = #function
    ) {
        // Disable animation
        let disabledAnimationView = view.transaction { transactions in
            transactions.animation = nil
            transactions.disablesAnimations = true
            
        }

        // Host controller
        let controller = UIHostingController(rootView: disabledAnimationView)

        // Render
        let window = UIWindow(
            frame: CGRect(origin: .zero, size: config.size ?? .zero)
        )
        window.rootViewController = controller
        window.makeKeyAndVisible()

        // Force layout
        controller.view.setNeedsLayout()
        controller.view.layoutIfNeeded()

        // Wait
        if delay > 0 {
            let expectation = XCTestExpectation(description: "waiting.")
            DispatchQueue.main.asyncAfter(deadline: .now() + delay) {
                expectation.fulfill()
            }
            XCTWaiter().wait(for: [expectation], timeout: delay + 1)
        }

        // Force layout again
        controller.view.setNeedsLayout()
        controller.view.layoutIfNeeded()

        // Take snapshot
        assertSnapshot(
            of: controller,
            as: .wait(for: delay, on: .image(
                on: config,
                precision: precision,
                perceptualPrecision: perceptualPrecision
            )),
            named: name,
            file: file,
            testName: testName
        )
    }

    func verifySnapshotColorScheme<V: View>(
        _ view: V,
        on config: ViewImageConfig = .iPhone13Pro,
        delay: TimeInterval = 0.2,
        named name: String? = nil,
        file: StaticString = #filePath,
        testName: String = #function
    ) {
        let colorSchemes: [ColorScheme] = [.light, .dark]

        for colorScheme in colorSchemes {
            let mode = colorScheme == .light ? "light" : "dark"
            let name = [name, mode]
                .compactMap { $0 }
                .joined(separator: "_")

            let configuredView = view.preferredColorScheme(colorScheme)

            verifySnapshot(
                configuredView,
                on: config,
                delay: delay,
                named: name,
                file: file,
                testName: testName
            )
        }
    }

}

extension BaseSnapshot {
    
    enum ModalyPresentationStyle {
        case sheet
        case fullScreen
    }
    // Modals
    
    func verifyModalSnapshotColorSchemes<Content: View, Modal: View>(
        _ content: Content,
        modal: Modal,
        modalStyle: ModalyPresentationStyle = .fullScreen,
        on config: ViewImageConfig = .iPhone13Pro,
        delay: TimeInterval = 0.5,
        named name: String? = nil,
        file: StaticString = #filePath,
        testName: String = #function
    ) {
        let wrapper = ModalWrapper(
            content: content, modal: modal, style: modalStyle
            )
        
        verifySnapshotColorScheme(
            wrapper,
            on: config,
            delay: delay,
            named: name,
            file: file,
            testName: testName
        )
    }
}

private struct ModalWrapper<Content: View, Modal: View>: View {
    let content: Content
    let modal: Modal
    let style: BaseSnapshot.ModalyPresentationStyle
    @State private var showModal = true
    
    var body: some View {
        content
            .modifier(ModalModifier(showModal: $showModal, modal: modal, style: style))
            .onAppear {
                showModal = true
            }
    }
}

private struct ModalModifier<Modal: View>: ViewModifier {
    @Binding var showModal: Bool
    let modal: Modal
    let style: BaseSnapshot.ModalyPresentationStyle
    
    func body(content: Content) -> some View {
        switch style {
            case .sheet:
                content.sheet(isPresented: $showModal) {
                    modal
                }
            case .fullScreen:
                content.fullScreenCover(isPresented: $showModal) {
                    modal
                }
        }
    }
}
