//
//  SectionStack.swift
//  CommonUI
//
//  Created by Paul Kim on 3/26/25.
//

import SwiftUI

//struct SectionStack<Content: View>: View {
//    
//    @Environment(\.sectionStackStyle) private var style
//
//    @ViewBuilder var content: Content
//
//    var body: some View {
//        if #available(iOS 18.0, *) {
//            Group(sections: content) { sectionCollection in
//                let configuration = SectionStackStyleConfiguration(sectionCollection: sectionCollection)
//                AnyView(style.makeBody(configuration: configuration))
//            }
//        } else {
//            content
//        }
//    }
//    
//}
//
//
//// MARK: - Style Protocol
//
//protocol SectionStackStyle: DynamicProperty {
//    associatedtype Body: View
//    
//    typealias Configuration = SectionStackStyleConfiguration
//    
//    @MainActor @ViewBuilder
//    func makeBody(configuration: Configuration) -> Body
//}
//
//
//// MARK: - Style Configuration
//@MainActor
//struct SectionStackStyleConfiguration {
//
//    fileprivate let _sectionCollection: Any?
//    
//    // MARK: - API to get the typed SectionCollection (iOS 18 only)
//
//    @available(iOS 18.0, *)
//    var sectionCollection: SectionCollection {
//        return _sectionCollection as! SectionCollection
//    }
//
//    @available(iOS 18.0, *)
//    init(sectionCollection: SectionCollection) {
//        self._sectionCollection = sectionCollection
//    }
//    
//    /// Fallback initializer for iOS 17.
//    init() {
//        self._sectionCollection = nil
//    }
//}
//
//// MARK: - Environment
//
//struct SectionStackStyleKey: @preconcurrency EnvironmentKey {
//    @MainActor
//    static let defaultValue: any SectionStackStyle = DefaultSectionStackStyle()
//}
//
//extension EnvironmentValues {
//    var sectionStackStyle: any SectionStackStyle {
//        get { self[SectionStackStyleKey.self] }
//        set { self[SectionStackStyleKey.self] = newValue }
//    }
//}
//
//extension View {
//    func sectionStackStyle(_ style: some SectionStackStyle) -> some View {
//        environment(\.sectionStackStyle, style)
//    }
//}
//
//// MARK: - Default Style
//struct DefaultSectionStackStyle: SectionStackStyle {
//
//    func makeBody(configuration: Configuration) -> some View {
//        if #available(iOS 18.0, *) {
//            ForEach(configuration.sectionCollection) { section in
//                section.content
//            }
//        } else {
//            EmptyView()
//        }
//    }
//}
//
//extension SectionStackStyle where Self == DefaultSectionStackStyle {
//    static var `default`: Self { .init() }
//}
//
//
//
//struct BoxedSectionStackStyle: SectionStackStyle {
//    
//    func makeBody(configuration: Configuration) -> some View {
//        VStack {
//            if #available(iOS 18.0, *) {
//                ForEach(configuration.sectionCollection) { section in
//                    VStack(alignment: .leading, space: .spaceLarge) {
//                        if !section.header.isEmpty {
//                            section.header
//                                .textStyle(.subtitleLarge)
//                                .foregroundStyle(.theme.text.default)
//                        }
//                        section.content
//                            .textStyle(.bodySmall)
//                            .foregroundStyle(.theme.text.default)
//                        if !section.footer.isEmpty {
//                            section.footer
//                                .textStyle(.subtitleLarge)
//                                .foregroundStyle(.theme.text.default)
//                        }
//                    }
//                    .frame(maxWidth: .infinity, alignment: .leading)
//                    .safeAreaPadding(
//                        EdgeInsets(
//                            top: section.containerValues.sectionTopPadding ?? 24,
//                            leading: section.containerValues.sectionLeadingPadding ?? 32,
//                            bottom: section.containerValues.sectionBottomPadding ?? 24,
//                            trailing: section.containerValues.sectionTrailingPadding ?? 32
//                        )
//                    )
//                    .background(.theme.background.content)
//                    .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
//                }
//            } else {
//                EmptyView()
//            }
//        }
//    }
//    
//}
//
//extension SectionStackStyle where Self == BoxedSectionStackStyle {
//    static var boxed: Self { .init() }
//}
//
//
//
//
//#Preview {
//    SectionStack {
//        Section("Top") {
//            Text("Hello")
//        }
//        
//        Section("Top") {
//            ListStack {
//                ListImageLink(image: Image("Preview/Golf", bundle: .module), title: "Golf") {
//                    
//                }
//                
//                ListLink("Link", leadingIcon: .system(type: .mail)) {
//                    
//                }
//                
//                ListItemSmall("Small Item", leadingIcon: .system(type: .account)) {
//                    Text("Some body text")
//                } onTap: {
//                    
//                }
//            }
//        }
//        
//        Text("what the")
//    }
//    .sectionStackStyle(.boxed)
//    
//    Text("what the")
//}
