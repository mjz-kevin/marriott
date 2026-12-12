//
//  CarouselScrollTargetBehavior.swift
//  Carousel
//
//  Created by Tao on 2026/4/26.
//

import SwiftUI

struct CarouselScrollTargetBehavior: ScrollTargetBehavior {
    let coordinator: CarouselCoordinator
    let spacing: CGFloat
    let isViewAligned: Bool
    
    func updateTarget(_ target: inout ScrollTarget, context: TargetContext) {
        if target == context.originalTarget, target.rect.minX == 0, context.velocity.dx == 0 {
            /// Set initial state
            target.rect.origin.x = context.contentSize.width * 0.5 + spacing * 0.5
            return
        }
        
        if #available(iOS 18.4, *) { } else {
            if context.containerSize.width < abs(context.originalTarget.rect.minX - target.rect.minX) {
                target.rect.origin.x = min(
                    max(
                        context.originalTarget.rect.minX - context.containerSize.width,
                        target.rect.minX
                    ),
                    context.originalTarget.rect.minX + context.containerSize.width
                )
            }
        }
        
        guard isViewAligned else { return }
        
        let sectionWidthAndSpacing = coordinator.sectionWidth + spacing
        
        let section = floor(target.rect.minX / sectionWidthAndSpacing)
        let sectionMinX = section * sectionWidthAndSpacing
        let inSectionMidX = target.rect.midX - sectionMinX
        
        guard let targetRect = coordinator.inSectionBounds.first(where: { (_, rect) in rect.minX - spacing <= inSectionMidX && inSectionMidX < rect.maxX })?.rect else {
            target.rect.origin.x = (section + 1) * sectionWidthAndSpacing
            return
        }
        target.rect.origin.x = sectionMinX + targetRect.minX
    }
    
    @available(iOS 18.4, *)
    func properties(context: PropertiesContext) -> Properties {
        var properties = Properties()
        properties.limitsScrolls = true
        return properties
    }
}
