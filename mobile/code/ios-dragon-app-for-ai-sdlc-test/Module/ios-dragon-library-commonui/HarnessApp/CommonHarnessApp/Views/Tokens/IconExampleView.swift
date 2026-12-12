//
//  IconExampleView.swift
//  Common
//
//  Created by Bain Kennedy on 10/21/24.
//
import SwiftUI
import CommonUI

struct IconExampleView: View {
    @State var showIconTapped: Bool = false
    @State var pressedIcon: String? = nil
    let columns = [
        GridItem(.adaptive(minimum: 24))
    ]

    var body: some View {
        ScrollView {
            Group {
                VStack(alignment: .leading) {
                    Text("Hospitality").font(.largeTitle)
                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Icon.Hospitality.allCases, id: \.self) { iconType in
                            Image(icon: .hospitality(type: iconType))
                                .onTapGesture {
                                    pressedIcon = iconType.rawValue
                                    showIconTapped.toggle()
                                }
                        }
                    }
                }
                VStack(alignment: .leading) {
                    Text("Loyalty").font(.largeTitle)
                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Icon.Loyalty.allCases, id: \.self) { iconType in
                            Image(icon: .loyalty(type: iconType))
                                .onTapGesture {
                                    pressedIcon = iconType.rawValue
                                    showIconTapped.toggle()
                                }
                        }
                    }
                }
                VStack(alignment: .leading) {
                    Text("SocialMedia").font(.largeTitle)
                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Icon.SocialMedia.allCases, id: \.self) { iconType in
                            Image(icon: .socialMedia(type: iconType))
                                .onTapGesture {
                                    pressedIcon = iconType.rawValue
                                    showIconTapped.toggle()
                                }
                        }
                    }
                }
                VStack(alignment: .leading) {
                    Text("System").font(.largeTitle)
                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Icon.System.allCases, id: \.self) { iconType in
                            Image(icon: .system(type: iconType))
                                .onTapGesture {
                                    pressedIcon = iconType.rawValue
                                    showIconTapped.toggle()
                                }
                        }
                    }
                }
                VStack(alignment: .leading) {
                    Text("Weather").font(.largeTitle)
                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Icon.Weather.allCases, id: \.self) { iconType in
                            Image(icon: .weather(type: iconType))
                                .onTapGesture {
                                    pressedIcon = iconType.rawValue
                                    showIconTapped.toggle()
                                }
                        }
                    }
                }
            }
            .padding()
        }
        .navigationTitle(Text("Icons"))
        .alert("Icon Pressed", isPresented: $showIconTapped, presenting: pressedIcon) { details in
            Button("OK") {
                self.showIconTapped.toggle()
            }
        } message: { details in
            Text(details)
        }
    }
}


#Preview {
    IconExampleView()
}
