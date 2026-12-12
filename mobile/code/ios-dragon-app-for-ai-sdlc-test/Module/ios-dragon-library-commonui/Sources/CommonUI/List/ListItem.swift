//
//  ListView.swift
//  CommonUI
//
//  Created by Paul Kim on 2/19/25.
//

import SwiftUI

extension HorizontalAlignment {
    /// A custom alignment for image titles.
    private struct TitleTextAlignment: AlignmentID {
        static func defaultValue(in context: ViewDimensions) -> CGFloat {
            context[HorizontalAlignment.leading]
        }
    }

    /// A guide for aligning titles.
    public static let titleTextAlignmentGuide = HorizontalAlignment(
        TitleTextAlignment.self
    )
}

extension VerticalAlignment {
    private struct TitleTextAlignment: AlignmentID {
        static func defaultValue(in context: ViewDimensions) -> CGFloat {
            context[VerticalAlignment.center]
        }
    }

    public static let titleTextAlignmentGuide = VerticalAlignment(
        TitleTextAlignment.self
    )
}

extension Alignment {

    static let titleTextAlignmentGuide = Alignment(
        horizontal: .titleTextAlignmentGuide,
        vertical: .titleTextAlignmentGuide
    )
}


public struct ListItemLayout<TitleContent: View, BodyContent: View, HeaderContent: View, LeadingContent: View, TrailingContent: View, FooterContent: View>: View {
    
    var overlineTextStyle: TextStyleModifier.Style {
        .overline
    }
    
    var titleTextStyle: TextStyleModifier.Style {
        .subtitleLarge
    }
    
    var bodyTextStyle: TextStyleModifier.Style {
        .bodySmall
    }
    
    var horizontalSpacing: CGFloat {
        .space.large
    }
    
    var headingSpacing: CGFloat {
        .space.medium
    }
    
    @ViewBuilder var titleContent: TitleContent
    @ViewBuilder var bodyContent: BodyContent
    @ViewBuilder var headerContent: HeaderContent
    @ViewBuilder var leadingContent: LeadingContent
    @ViewBuilder var trailingContent: TrailingContent
    @ViewBuilder var footerContent: FooterContent
    
    public init(
        @ViewBuilder titleContent: () -> TitleContent,
        @ViewBuilder bodyContent: () -> BodyContent,
        @ViewBuilder headerContent: () -> HeaderContent,
        @ViewBuilder leadingContent: () -> LeadingContent,
        @ViewBuilder trailingContent: () -> TrailingContent,
        @ViewBuilder footerContent: () -> FooterContent
    ) {
        self.titleContent = titleContent()
        self.bodyContent = bodyContent()
        self.headerContent = headerContent()
        self.leadingContent = leadingContent()
        self.trailingContent = trailingContent()
        self.footerContent = footerContent()
    }
    
    var leadingContentVerticalAlignment: VerticalAlignment = .titleTextAlignmentGuide
    var trailingContentVerticalAlignment: VerticalAlignment = .titleTextAlignmentGuide
    
    var headerContentHorizontalAlignment: HorizontalAlignment = .leading
    var footerContentHorizontalAlignment: HorizontalAlignment = .leading

    @ViewBuilder
    public var body: some View {
        VStack(alignment: headerContentHorizontalAlignment, space: .spaceLarge) {
            headerContent
            
            VStack(alignment: footerContentHorizontalAlignment) {
                HStack(alignment: leadingContentVerticalAlignment, spacing: horizontalSpacing) {
                    leadingContent
                    
                    HStack(alignment: trailingContentVerticalAlignment) {
                        VStack(alignment: .leading, spacing: 0) {
                            titleContent
                                .alignmentGuide(VerticalAlignment.titleTextAlignmentGuide) { context in
                                    context[VerticalAlignment.center]
                                }
                                .alignmentGuide(HorizontalAlignment.titleTextAlignmentGuide) { context in
                                    context[HorizontalAlignment.leading]
                                }
                            bodyContent
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        
                        trailingContent
                    }
                }
                
                footerContent
            }
        }
    }
    
}

struct ListItemView: View {
    
    @ViewBuilder
    var body: some View {
        ListItemLayout {
            Text("Title Text")
                .textStyle(.subtitleLarge)
        } bodyContent: {
            Text("Body text lorem ipsum")
                .textStyle(.bodySmall)
        } headerContent: {
            Text("Overline")
                .textCase(.uppercase)
        } leadingContent: {
            Image(icon: .hospitality(type: .breakfast))
                .constrain(width: 16, height: 16)
        } trailingContent: {
            Image(icon: .system(type: .arrow_right))
                .constrain(width: 16, height: 16)
        } footerContent: {
            Text("Here is some footer Text")
//                .alignmentGuide(HorizontalAlignment.titleTextAlignmentGuide) { context in
//                    context[.leading]
//                }
        }
    }
}

public struct ListLink: View {
        
    var leadingIcon: Icon
    var title: LocalizedStringResource
    var onTap: () -> Void
    
    public init(_ title: LocalizedStringResource, leadingIcon: Icon, onTap: @escaping () -> Void) {
        self.title = title
        self.leadingIcon = leadingIcon
        self.onTap = onTap
    }
    
    public var body: some View {
        ListItemLayout {
            Text(title)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("listItemTitle")
        } bodyContent: {
            EmptyView()
        } headerContent: {
            EmptyView()
        } leadingContent: {
            Image(icon: leadingIcon)
                .renderingMode(.template)
                .constrain(width: 24, height: 24)
                .foregroundStyle(.brand.icon)
                .accessibilityIdentifier("listItemLeadingIcon")
        } trailingContent: {
            Image(icon: .system(type: .arrow_right))
                .constrain(width: 24, height: 24)
                .accessibilityIdentifier("listItemTrailingIcon")
        } footerContent: {
            EmptyView()
        }
        .contentShape(Rectangle())
        .onTapGesture {
            onTap()
        }
    }
    
}

public struct ListItemSmall<ItemBody: View>: View {
        
    var leadingIcon: Icon
    var title: LocalizedStringResource
    var isClickable: Bool = true
    @ViewBuilder var itemBody: ItemBody
    var onTap: (() -> Void)?
    
    public init(_ title: LocalizedStringResource, leadingIcon: Icon, isClickable: Bool = true, @ViewBuilder itemBody: () -> ItemBody, onTap: (() -> Void)?) {
        self.title = title
        self.leadingIcon = leadingIcon
        self.isClickable = isClickable
        self.itemBody = itemBody()
        self.onTap = onTap
    }
    
    public var body: some View {
        ListItemLayout {
            Text(title)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("listItemTitle")
        } bodyContent: {
            itemBody
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                .padding(.top, 8)
                .accessibilityIdentifier("listItemBody")
        } headerContent: {
            EmptyView()
        } leadingContent: {
            Image(icon: leadingIcon)
                .constrain(width: 24, height: 24)
                .foregroundStyle(.brand.icon)
                .accessibilityIdentifier("listItemLeadingIcon")
        } trailingContent: {
            if isClickable {
                Image(icon: .system(type: .arrow_right))
                    .constrain(width: 24, height: 24)
                    .accessibilityIdentifier("listItemTrailingIcon")
            }
        } footerContent: {
            EmptyView()
        }
        .onTapGesture {
            onTap?()
        }
    }
    
}

public struct ListImageLink: View {
    
    private var image: Image
    private var trailingIcon: Icon
    private var titleString: LocalizedStringResource
    private var bodyString: LocalizedStringResource?
    private var action: () -> Void
    
    public init(
        image: Image,
        title: LocalizedStringResource,
        body: LocalizedStringResource? = nil,
        trailingIcon: Icon = .system(type: .arrow_right),
        action: @escaping () -> Void
    ) {
        self.image = image
        self.titleString = title
        self.bodyString = body
        self.trailingIcon = trailingIcon
        self.action = action
    }
    
    public var body: some View {
        HStack(spacing: SpaceToken.spaceLarge.size) {
            image
                .layout(.square, contentMode: .fill)
                .cornerRadius(4) // TODO: space token
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(titleString)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                if let bodyString {
                    Text(bodyString)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            trailingIcon.image
                .constrain(width: 24, height: 24, contentMode: .fill) // TODO: space token
        }
        .frame(height: 40)
        .onTapGesture {
            action()
        }
    }
}

public struct ListImageItem: View {
    
    private var imageSource: (any ImageURLProviding)?
    private var trailingIcon: Icon
    private var titleString: LocalizedStringResource
    private var bodyString: LocalizedStringResource?
    private var action: () -> Void
    
    public init(
        imageSource: (any ImageURLProviding)?,
        title: LocalizedStringResource,
        body: LocalizedStringResource? = nil,
        trailingIcon: Icon = .system(type: .arrow_right),
        action: @escaping () -> Void
    ) {
        self.imageSource = imageSource
        self.titleString = title
        self.bodyString = body
        self.trailingIcon = trailingIcon
        self.action = action
    }
    
    public var body: some View {
        ListItemLayout {
            Text(titleString)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("listImageItemTitle")
        } bodyContent: {
            if let bodyString {
                Text(bodyString)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("listImageItemBody")
            } else {
                EmptyView()
            }
        } headerContent: {
            EmptyView()
        } leadingContent: {
            AsyncImageView(source: imageSource)
                .frame(width: 40, height: 40)
                .cornerRadius(4)
                .accessibilityIdentifier("listImageItemImage")
        } trailingContent: {
            trailingIcon.image
                .constrain(width: 24, height: 24)
                .accessibilityIdentifier("listImageItemTrailingIcon")
        } footerContent: {
            EmptyView()
        }
        .onTapGesture {
            action()
        }
    }
}



#Preview {
    
    @Previewable @State var optionASelected = true
    @Previewable @State var toggleValue = false
    
    ListStack {
//        ListImageLink(image: Image("Preview/Golf", bundle: .module), title: "Golf") {
//            
//        }
//        .border(.gray)
//        .padding(.vertical, 16)
        
        ListImageItem(
            imageSource: PlainImageURL(url: "https://picsum.photos/seed/listitem/200/200"),
            title: "List Image Item",
            body: "With async image loading"
        ) {
            
        }
        .border(.gray)
        .padding(.vertical, 16)
        
        ListLink("Link", leadingIcon: .system(type: .mail)) {
            
        }
        .border(.gray)
        .padding(.vertical, 16)
        
        ListItemSmall("Small Item", leadingIcon: .system(type: .account)) {
            Text("Some body text")
        } onTap: {
            
        }
        .border(.gray)
        .padding(.vertical, 16)

    }
    .border(.black)
//    .listStackSeparator(.hidden)
    .padding()
    .previewFontLoading()
}



