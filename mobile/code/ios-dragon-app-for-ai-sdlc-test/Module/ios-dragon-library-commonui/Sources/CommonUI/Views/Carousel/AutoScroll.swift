//
//  AutoScroll.swift
//  CommonUI
//
//  Created by Tao on 2026/4/28.
//  

import SwiftUI
import Common

struct AutoScrollingCarouselViewModifier: ViewModifier {
    @State var index: CarouselIndex?
    @State var scrollPosition = ScrollPosition()
    
    let timeInterval: TimeInterval
    
    init(timeInterval: TimeInterval) {
        self.timeInterval = timeInterval
    }
    
    func body(content: Content) -> some View {
        content
            .scrollPosition($scrollPosition, anchor: .leading)
            .onPreferenceChange(CarouselSelectionPreference.self) { index in
                self.index = index
            }
            .task(id: timeInterval) {
                let timer = AsyncTimerSequence.repeating(every: .seconds(timeInterval))
                for await _ in timer {
                    self.scrollToNext()
                }
            }
    }
    
    func scrollToNext() {
        guard let next = index?.advanced(by: 1) else {
            return
        }
        withAnimation(.smooth) {
            scrollPosition.scrollTo(id: next.id)
        }
    }
}
