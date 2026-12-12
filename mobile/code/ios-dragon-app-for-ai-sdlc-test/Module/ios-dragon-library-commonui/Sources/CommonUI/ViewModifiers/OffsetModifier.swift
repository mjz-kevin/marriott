//
//  OffsetModifier.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/3/24.
//
import SwiftUI

public struct OffsetModifier: ViewModifier {
    var containerName: String? = nil
    @Binding var offset: CGFloat
    
    @State private var startOffset: CGFloat?
    
    public init(containerName: String? = nil, offset: Binding<CGFloat>) {
        self.containerName = containerName
        self._offset = offset
    }
   
    var coordinateSpace: CoordinateSpace {
        containerName != nil ? .named(containerName!) : .global
    }
    
    public func body(content: Content) -> some View {
        content
            .overlay(
                GeometryReader { reader in
                    Color.clear
                        .onAppear {
                            if startOffset == nil {
                                startOffset = reader.frame(in: coordinateSpace).minY
                            }
                        }
                        .onChange(of: reader.frame(in: coordinateSpace).minY) { _, newOffset in
                            if let startOffset = startOffset {
                                offset = newOffset - startOffset
                            }
                        }
                }
            )
    }
}

public extension View {
    func trackOffset(container: String? = nil, offset: Binding<CGFloat>) -> some View {
        self.modifier(OffsetModifier(containerName: container, offset: offset))
    }
}


public extension View {
    
    func getScreenBound() -> CGRect{
        return UIScreen.main.bounds
    }
    
    func getSafeArea() -> UIEdgeInsets{
        guard let screen = UIApplication.shared.connectedScenes.first as? UIWindowScene else{
            return UIEdgeInsets.zero
        }
        
        guard let safeArea = screen.windows.first?.safeAreaInsets else{
            return UIEdgeInsets.zero
        }
        
        return safeArea
    }
}


struct OffsetModifierPreviewView: View {
    @State var offset: CGFloat = 0.0
    let frameHeight: CGFloat = 175
    
    @State private var taskId = UUID()
    
    var body: some View {
        ZStack(alignment: .top) {
            ZStack {
               Text("Sample")
            }
            .frame(height: frameHeight)
            .frame(maxWidth: .infinity)
            .background(Color.blue.gradient.opacity(0.25))
            .offset(y: 0)
            .zIndex(1)
            
            ScrollView {
                VStack {
                    ForEach(1...6, id: \.self) { index in
                        Rectangle()
                            .fill(Color.red.gradient)
                            .frame(height: 200)
                            .cornerRadius(14)
                            
                    }
                }
                .trackOffset(offset: $offset)
                .padding(.top, frameHeight)
                
            }
            
            .navigationTitle("Offset")
            .safeAreaPadding(.horizontal)
            .refreshable {
                taskId = .init()
            }
            .task(id: taskId) {
                Task {
                    sleep(2)
                }
            }            
            .ignoresSafeArea()
        }
    }
    
    func getOffset() -> CGFloat{
        
        // stopping at when navbar size at 70....
        
        // reducing top edge...
        // since we ignored that edge...
        let checkSize = -offset < ((frameHeight) - getSafeArea().top) ? offset : -((frameHeight) - getSafeArea().top)
        
        print("Offset: \(offset) checkSize: \(checkSize) safeArea: \(getSafeArea().top)")
        
        return checkSize < 0 ? offset : 0
    }
    
    func maxOffset() -> CGFloat {
        max(-frameHeight, offset)
    }
    
}
