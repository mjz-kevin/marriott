//
//  FlowLayout.swift
//  CommonUI
//
//  Created by Bain Kennedy on 11/22/24.
//

import SwiftUI

public struct FlowLayout: Layout {
    public typealias Cache = CacheData
    
    let verticalSpacing: CGFloat
    let horizontalSpacing: CGFloat
    let horizontalAlignment: HorizontalAlignment
    let verticalAlignment: VerticalAlignment
    let isHorizontalSpaceFilled: Bool
    let maxRows: Int?
    
    public init(spacing: CGFloat = 0) {
        self.init(
            horizontalSpacing: spacing,
            verticalSpacing: spacing,
            horizontalAlignment: .leading,
            verticalAlignment: .top
        )
    }
    
    public init(
        horizontalSpacing: CGFloat = .space.medium,
        verticalSpacing: CGFloat = .space.medium,
        horizontalAlignment: HorizontalAlignment = .leading,
        verticalAlignment: VerticalAlignment = .center,
        isHorizontalSpaceFilled: Bool = true,
        maxRows: Int? = nil
    ) {
        self.horizontalSpacing = horizontalSpacing
        self.verticalSpacing = verticalSpacing
        self.horizontalAlignment = horizontalAlignment
        self.verticalAlignment = verticalAlignment
        self.isHorizontalSpaceFilled = isHorizontalSpaceFilled
        self.maxRows = maxRows
    }
    
    final class Row {
        let origin: CGPoint = .zero
        let spacing: CGFloat
        let maxWidth: CGFloat
        private(set) var frames: [CGRect]
        
        var availableWidth: CGFloat { maxWidth - rect.width }
        private(set) var rect: CGRect
        
        init(
            maxWidth: CGFloat,
            spacing: CGFloat,
            frames: [CGRect] = [],
        ) {
            self.frames = frames
            self.maxWidth = maxWidth
            self.spacing = spacing
            self.rect = CGRect(origin: .zero, size: .zero)
        }
        
        func canPlaceSize(_ size: CGSize) -> Bool {
            return spacing + size.width <= availableWidth
        }

        func placeElement(size: CGSize, offsetY: CGFloat) {
            let originPoint = frames.last.map {
                CGPoint(x: $0.maxX + spacing, y: origin.y + offsetY)
            } ?? CGPoint(x: origin.x, y: origin.y + offsetY)
            add(CGRect(origin: originPoint, size: size))
        }
        
        func add(_ rect: CGRect) {
            frames.append(rect)
            self.rect = self.rect.union(rect)
        }
    }
    
    public struct CacheData {
        var rows: [Row] = []
        let verticalSpacing: CGFloat
        var size: CGSize {
            return size(prefix: rows.count)
        }
        
        func size(prefix: Int) -> CGSize {
            let width = rows.lazy.map(\.rect.width).max() ?? 0
            let prefix = rows.prefix(prefix)
            let height: CGFloat = prefix
                .map(\.rect.height).reduce(0, +) + CGFloat(prefix.count - 1) * verticalSpacing
            return CGSize(width: width, height: height)
        }
    }
    
    public func makeCache(subviews: Subviews) -> CacheData {
        CacheData(verticalSpacing: verticalSpacing)
    }
    
    public func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout Cache) -> CGSize {
        guard !subviews.isEmpty else { return .zero }
        
        cache.rows = []
        let maxWidth = proposal.width ?? .infinity
        func initializeRow(origin: CGPoint) -> Row {
            let row = Row(
                maxWidth: maxWidth,
                spacing: horizontalSpacing
            )
            cache.rows.append(row)
            return row
        }
        
        var row = initializeRow(origin: .zero)
        var emptyRow: Row { Row(maxWidth: maxWidth, spacing: horizontalSpacing) }
        
        for subview in subviews {
            var maxHeight: CGFloat {
                (proposal.height ?? .infinity) - cache.size.height - verticalSpacing
            }
            let proposedSize = ProposedViewSize(
                CGSize(width: maxWidth, height: maxHeight)
            )
            
            let subviewSize = subview.sizeThatFits(proposedSize)
            let verticalDimension: CGFloat = -subview.dimensions(
                in: proposedSize
            )[verticalAlignment]
            
            if row.canPlaceSize(subviewSize) {
                row.placeElement(size: subviewSize, offsetY: verticalDimension)
            } else {
                row = initializeRow(origin: CGPoint(x: row.origin.x, y: 0))
                row.placeElement(
                    size: CGSize(
                        width: subviewSize.width,
                        height: subviewSize.height
                    ),
                    offsetY: verticalDimension
                )
            }
        }
        let size = cache.size
        return CGSize(
            width: min(
                isHorizontalSpaceFilled ? .infinity : size.width,
                proposal.width ?? .infinity
            ),
            height: min(
                cache.size(prefix: maxRows ?? cache.rows.count).height,
                proposal.height ?? size.height
            )
        )
    }

    public func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout Cache) {
        guard !cache.rows.isEmpty else { return }
        
        var subviewIterator = subviews.makeIterator()
        let layoutWidth = min(
            isHorizontalSpaceFilled ? .infinity : cache.size.width,
            proposal.width ?? .infinity
        )
        var minY = bounds.minY - verticalSpacing
        
        for row in cache.rows {
            minY += verticalSpacing
            let offsetX: CGFloat = {
                switch horizontalAlignment {
                case .leading: return 0
                case .center: return (layoutWidth - row.rect.width) * 0.5
                case .trailing: return (layoutWidth - row.rect.width)
                default: return 0
                }
            }()
            
            for rect in row.frames {
                guard let subview = subviewIterator.next() else { return }
                subview.place(
                    at: CGPoint(
                        x: bounds.minX + rect.origin.x + offsetX,
                        y: minY + (rect.minY - row.rect.minY)
                    ),
                    proposal: ProposedViewSize(rect.size)
                )
            }
            minY += row.rect.height
        }
    }
}

#Preview {
    @Previewable @State var horizontalSpacing: CGFloat = 10
    @Previewable @State var verticalSpacing: CGFloat = 10
    @Previewable @State var horizontalAlignment: String = "leading"
    @Previewable @State var verticalAlignment: String = "center"
    @Previewable @State var isHorizontalSpaceFilled: Bool = true
    @Previewable @State var maxRows: Int = 2
    
    LabeledContent {
        Slider(value: $horizontalSpacing, in: 0...40)
    } label: {
        Text("horizontalSpacing")
    }
    LabeledContent {
        Slider(value: $verticalSpacing, in: 0...40)
    } label: {
        Text("verticalSpacing")
    }
    Toggle("isHorizontalSpaceFilled", isOn: $isHorizontalSpaceFilled)
    
    Picker("horizontalAlignment", selection: $horizontalAlignment) {
        Text("leading").tag("leading")
        Text("center").tag("center")
        Text("trailing").tag("trailing")
    }
    .pickerStyle(.segmented)
    Picker("verticalAlignment", selection: $verticalAlignment) {
        Text("firstTextBaseline").tag("firstTextBaseline")
        Text("lastTextBaseline").tag("lastTextBaseline")
        Text("top").tag("top")
        Text("center").tag("center")
        Text("bottom").tag("bottom")
    }
    .pickerStyle(.segmented)
    HStack {
        Text("maxRow")
        Picker("maxRow", selection: $maxRows) {
            Text("1").tag(1)
            Text("2").tag(2)
            Text("3").tag(3)
            Text("4").tag(4)
            Text("5").tag(5)
        }
        .pickerStyle(.segmented)
    }
    
    FlowLayout(
        horizontalSpacing: horizontalSpacing,
        verticalSpacing: verticalSpacing,
        horizontalAlignment: {
            switch horizontalAlignment {
            case "leading": return HorizontalAlignment.leading
            case "center": return HorizontalAlignment.center
            case "trailing": return HorizontalAlignment.trailing
            default: return HorizontalAlignment.trailing
            }
        }(),
        verticalAlignment: {
            switch verticalAlignment {
            case "firstTextBaseline": return VerticalAlignment.firstTextBaseline
            case "lastTextBaseline": return VerticalAlignment.lastTextBaseline
            case "top": return VerticalAlignment.top
            case "center": return VerticalAlignment.center
            case "bottom": return VerticalAlignment.bottom
            default: return VerticalAlignment.bottom
            }
        }(),
        isHorizontalSpaceFilled: isHorizontalSpaceFilled,
        maxRows: maxRows
    ) {
        Text("121212121\n12121").background(.red)
            .alignmentGuide(VerticalAlignment.center) { d in 0 }
        Text("1212121212").background(.red)
            .alignmentGuide(VerticalAlignment.center) { d in d.height }
        Color.red.frame(width: 100, height: 40)
        Color.red.frame(width: 90, height: 50)
        Color.red.frame(width: 40, height: 60)
        Color.red.frame(width: 50, height: 80)
        Color.red.frame(width: 120, height: 70)
        Color.red.frame(width: 50, height: 40)
        Color.red.frame(width: 50, height: 40)
        Color.red.frame(width: 40, height: 60)
        Color.red.frame(width: 120, height: 70)
        Color.red.frame(width: 120, height: 70)
        Color.red.frame(width: 50, height: 40)
        Color.red.frame(width: 50, height: 40)
        Color.red.frame(width: 40, height: 60)
        Color.red.frame(width: 120, height: 70)
    }
    .background(.orange)
}
