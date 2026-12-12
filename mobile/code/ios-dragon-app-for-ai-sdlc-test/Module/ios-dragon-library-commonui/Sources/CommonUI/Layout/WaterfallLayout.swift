//
//  WaterfallLayout.swift
//  CommonUI
//
//  Created by Tao on 2025/8/25.
//  

import SwiftUI

public struct WaterfallLayout: Layout {
    public let columnCount: Int
    public let horizontalSpacing: CGFloat
    public let verticalSpacing: CGFloat

    public init(
        columnCount: Int,
        horizontalSpacing: CGFloat = .space.large,
        verticalSpacing: CGFloat = .space.large
    ) {
        self.columnCount = columnCount
        self.horizontalSpacing = horizontalSpacing
        self.verticalSpacing = verticalSpacing
    }
    
    public func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard 0 < columnCount else { return .zero }
        
        let result = Waterfall(
            columnCount: columnCount,
            origin: .zero,
            width: proposal.replacingUnspecifiedDimensions().width,
            horizontalSpacing: horizontalSpacing,
            verticalSpacing: verticalSpacing,
            subviews: subviews
        )
        return result.bounds.size
    }

    public func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        guard 0 < columnCount else { return }

        let result = Waterfall(
            columnCount: columnCount,
            origin: bounds.origin,
            width: proposal.replacingUnspecifiedDimensions().width,
            horizontalSpacing: horizontalSpacing,
            verticalSpacing: verticalSpacing,
            subviews: subviews
        )
        
        result.columns
            .flatMap(\.items)
            .forEach { subview, frame in
                subview.place(
                    at: frame.origin,
                    proposal: .init(width: frame.width, height: frame.height)
                )
            }
    }
}

extension WaterfallLayout {
    struct Waterfall {
        final class Column {
            typealias Item = (view: LayoutSubview, rect: CGRect)
            
            private(set) var items: [Item]
            
            init(items: [Item] = []) {
                self.items = items
            }
            
            var height: CGFloat {
                return items.last?.rect.maxY.pixelAligned ?? 0
            }
            
            func add(_ item: Item) {
                items.append(item)
            }
        }
        
        let columns: [Column]
        let bounds: CGRect

        init(
            columnCount: Int,
            origin: CGPoint,
            width: CGFloat,
            horizontalSpacing: CGFloat,
            verticalSpacing: CGFloat,
            subviews: Subviews
        ) {
            let gapCount = max(0, columnCount - 1)
            let columnWidth = (width - CGFloat(gapCount) * horizontalSpacing) / CGFloat(columnCount)
            
            let columns = (0..<columnCount).map { _ in Column() }
            func shortestColumn() -> (Int, Column)? {
                return columns.enumerated().min { c0, c1 in
                    if c0.element.height < c1.element.height {
                        return true
                    } else {
                        return c0.offset < c1.offset
                    }
                }
            }
            
            subviews.enumerated().forEach { (index, subview) in
                let size = subview.sizeThatFits(.init(width: columnWidth, height: nil))
                let column: Column = shortestColumn()?.1 ?? columns[0]
                
                let lastFrame: CGRect = column.items.last?.rect ?? CGRect(
                    x: origin.x + columnWidth * CGFloat(index) + horizontalSpacing * CGFloat(index),
                    y: origin.y - verticalSpacing,
                    width: columnWidth,
                    height: .zero
                )
                column.add(
                    (
                        subview,
                        CGRect(
                            x: lastFrame.minX,
                            y: lastFrame.maxY + verticalSpacing,
                            width: lastFrame.width,
                            height: size.height
                        )
                    )
                )
            }
            
            self.columns = columns
            self.bounds = columns
                .compactMap(\.items.last?.rect)
                .reduce(into: .zero) {
                    $0 = $0.union($1)
                        .union(
                            CGRect(
                                x: origin.x,
                                y: origin.y,
                                width: width,
                                height: 0
                            )
                        )
                }
        }
    }
}

fileprivate extension CGFloat {
    
    var pixelAligned: Self {
        rounded(.toNearestOrAwayFromZero)
    }
}

#Preview {
    ScrollView {
        WaterfallLayout(columnCount: 2, horizontalSpacing: 20, verticalSpacing: 10) {
            Color.red
                .frame(height: 30)
            Color.orange
                .frame(height: 40)
            Color.pink
                .frame(height: 90)
            Color.blue
                .frame(height: 70)
            Color.green
                .frame(height: 100)
            Color.purple
                .frame(height: 80)
            Color.brown
                .frame(height: 60)
            Color.indigo
                .frame(height: 60)
        }
        .background(Color.gray.opacity(0.2))
    }
}


