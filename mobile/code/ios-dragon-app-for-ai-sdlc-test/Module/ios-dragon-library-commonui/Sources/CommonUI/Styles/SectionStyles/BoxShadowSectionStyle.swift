//
//  BoxShadowSectionStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 4/7/25.
//

import SwiftUI

public struct BoxShadowSectionStyle: SectionStyle {

    public func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            configuration.section.header
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            configuration.section.content
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
            configuration.section.footer
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
        }
//        .padding(
//            EdgeInsets(
//                top: 24,
//                leading: 32,
//                bottom: 24,
//                trailing: 32
//            )
//        )
//        .safeAreaPadding(
//            EdgeInsets(
//                top: configuration.section.containerValues.sectionTopPadding ?? 24,
//                leading: configuration.section.containerValues.sectionLeadingPadding ?? 32,
//                bottom: configuration.section.containerValues.sectionBottomPadding ?? 24,
//                trailing: configuration.section.containerValues.sectionTrailingPadding ?? 32
//            )
//        )
        
//        .contentMargins(.all,
//            EdgeInsets(
//                top: configuration.section.containerValues.sectionTopPadding ?? 24,
//                leading: configuration.section.containerValues.sectionLeadingPadding ?? 32,
//                bottom: configuration.section.containerValues.sectionBottomPadding ?? 24,
//                trailing: configuration.section.containerValues.sectionTrailingPadding ?? 32
//            ),
//                        for: .automatic
//        )
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.content)
        .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
    }

}


//public extension SectionStyle where Self == BoxShadowSectionStyle {
//    @available(*, deprecated, message: "Not provided by domains")
//    static var boxShadow: Self { .init() }
//}


#Preview {
    
    VStack {
        Section {
            Text("Content")
        } header: {
            Text("Header")
        }
//        .sectionStyle(.boxShadow)
        
        Section {
            Text("Content")
        } header: {
            Text("Header")
        } footer: {
            Text("Footer")
        }
//        .sectionStyle(.boxShadow)
        
        Section("Top") {
            ListStack {
                ListImageLink(image: Image("Preview/Golf", bundle: .module), title: "Golf") {
                    
                }
                
                ListLink("Link", leadingIcon: .system(type: .mail)) {
                    
                }
                
                ListItemSmall("Small Item", leadingIcon: .system(type: .account)) {
                    Text("Some body text")
                } onTap: {
                    
                }
            }
            .listStackStyle(.separatedList)
        }
//        .sectionStyle(.boxShadow)
    }
    
}

