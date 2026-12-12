# Sheet Presentation Patterns

## Overview

The Loyalty module uses consistent sheet presentation patterns for modal dialogs and forms. These patterns create a cohesive, polished user experience with standardized sizing, corner radius, and CTA placement.

## Core Patterns

### Pattern 1: Dynamic Height Modal Sheet (Auto-sized)

**Use Case**: Small informational sheets, tooltips, benefit descriptions
**Characteristics**: Auto-calculates height based on content, single CTA

```swift
// Custom modifier approach
struct ModalStructuredViewModifier: ViewModifier {
    @State var sheetContentHeight: CGFloat = 0

    func body(content: Content) -> some View {
        VStack {
            content
                .background {
                    GeometryReader { proxy in
                        Color.clear
                            .task {
                                sheetContentHeight = proxy.size.height
                            }
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
        }
        .presentationDetents([.height(sheetContentHeight + 50.0)])
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }
}

// Convenience extension
extension View {
    func presizedModalSheet<Item: Identifiable, Content: View>(
        item bindingItem: Binding<Item?>,
        content: @escaping (Item) -> Content
    ) -> some View {
        self.sheet(item: bindingItem) { bindingItem in
            content(bindingItem)
                .modifier(ModalStructuredViewModifier())
        }
    }

    func presizedModalSheet<Content: View>(
        isPresented: Binding<Bool>,
        content: @escaping () -> Content
    ) -> some View {
        self.sheet(isPresented: isPresented) {
            content()
                .modifier(ModalStructuredViewModifier())
        }
    }
}
```

**Usage Example**:
```swift
.presizedModalSheet(item: $selectedBenefit) { benefit in
    BenefitDescriptionView(benefit: benefit)
}
```

**Key Points**:
- Height auto-calculated with 50pt buffer
- `.presentationCornerRadius(36.0)` for consistency
- `.presentationDragIndicator(.visible)` for affordance
- Content uses `.fixedSize(horizontal: false, vertical: true)` for proper measurement

---

### Pattern 2: Info Sheet with SafeAreaInset CTA

**Use Case**: Informational sheets with primary action, award details, rewards info
**Characteristics**: Scrollable content, sticky bottom CTA, dismiss button

```swift
struct RewardsInfoSheet: View {
    @Environment(\.dismiss) var dismiss

    let info: RewardInfo
    let ctaAction: () -> Void

    var body: some View {
        VStack(alignment: .center, space: .demiXLarge) {
            VStack(space: .spaceLarge) {
                dismissButton  // Top-right X button

                info.image
                    .frame(height: 100)

                Text(info.title)
                    .textStyle(.titleSmall)

                Text(info.infoDescription)
                    .textStyle(.bodyMedium)
                    .multilineTextAlignment(.center)
            }

            if let instructions = info.instructionDescription {
                HorizontalDivider()

                VStack(alignment: .leading, space: .spaceMedium) {
                    if let instructionHeader = info.instructionHeader {
                        Text(instructionHeader)
                            .textStyle(.subtitleSmall)
                    }
                    Text(instructions)
                        .textStyle(.bodySmall)
                }
                .padding(.bottom, with: .spaceLarge)
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                Button {
                    self.ctaAction()
                    self.dismiss()
                } label: {
                    Text(info.ctaTitle)
                }
                .buttonStyle(.primaryButton)
                .appMargin()
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }

    var dismissButton: some View {
        HStack {
            Spacer()
            Button {
                dismiss()
            } label: {
                Image(icon: .system(type: .clear))
            }
            .buttonStyle(.plain)
        }
    }
}
```

**Key Structural Elements**:

1. **Dismiss Button Pattern**:
```swift
var dismissButton: some View {
    HStack {
        Spacer()
        Button {
            dismiss()
        } label: {
            Image(icon: .system(type: .clear))
        }
        .buttonStyle(.plain)
    }
}
```

2. **SafeAreaInset CTA Pattern**:
```swift
.safeAreaInset(edge: .bottom) {
    VStack {
        HorizontalDivider()
        Button {
            // Action
            dismiss()
        } label: {
            Text("Button Label")
        }
        .buttonStyle(.primaryButton)
        .appMargin()
    }
}
```

3. **Optional CTA Pattern** (conditional on data):
```swift
.safeAreaInset(edge: .bottom) {
    if info.type == .freeNightAward {
        VStack {
            HorizontalDivider()
            Button {
                self.ctaAction()
                self.dismiss()
            } label: {
                Text("Redeem Now")
            }
            .buttonStyle(.primaryButton)
            .appMargin()
        }
    }
}
```

**Spacing Standards**:
- Top padding: `.spaceXLarge`
- Horizontal padding: `.spaceXLarge`
- Main VStack spacing: `.demiXLarge`
- Content sections: `.spaceLarge`
- CTA uses `.appMargin()` for consistent edge padding

---

### Pattern 3: Medium/Large Detent Forms

**Use Case**: Input forms, settings screens, create/edit workflows
**Characteristics**: User can expand to full screen if needed, scaffold navigation

```swift
struct WishlistModifyView: View {
    @Environment(\.dismiss) var dismiss
    @State var wishlistName: String = ""

    var body: some View {
        VStack(space: .spaceLarge) {
            HorizontalDivider()
            ScrollView {
                // Form content
                TextInput("Wishlist Name", text: $wishlistName)
            }
            .appMargin()
        }
        .scaffold(
            title: "Create Wishlist",
            leading: .dismiss(action: { dismiss() }),
            actions: [
                .text("Save", action: {
                    Task {
                        await saveWishlist()
                    }
                })
            ]
        )
        .presentationDetents([.medium, .large])
        .background(.theme.background.content)
    }
}
```

**Usage**:
```swift
.sheet(isPresented: $showCreateView) {
    NavigationStack {
        WishlistModifyView {
            // Completion handler
        }
    }
}
```

**Key Points**:
- Use `.scaffold()` for navigation bar with title and actions
- Provide both `.medium` and `.large` detents for flexibility
- Wrap in `NavigationStack` when presenting
- Background uses theme color: `.theme.background.content`

---

### Pattern 4: Fixed Height Pickers

**Use Case**: Small pickers, year selection, gender/state pickers
**Characteristics**: Fixed height, inline picker style

```swift
.sheet(isPresented: $showYearSelection) {
    Picker("Select Year", selection: $selectedYear) {
        ForEach(yearValues, id: \.self) {
            Text(verbatim: "\($0)")
                .tag($0)
        }
        .labelsHidden()
    }
    .pickerStyle(.inline)
    .presentationDetents([.height(160)])
}
```

**Common Fixed Heights**:
- Pickers: `.height(160)` - Standard for year, gender, state pickers
- Small info sheets: `.height(538)` - Year-end progress
- Fraction-based: `.fraction(0.4)` or `.fraction(0.5)` for proportional sizing

---

### Pattern 5: Scrollable Content with Sticky CTA

**Use Case**: Longer content sheets (terms, privacy, detailed info)
**Characteristics**: ScrollView with bottom-pinned CTA

```swift
struct AwardInfoSheet: View {
    @Environment(\.dismiss) var dismiss
    let info: Award
    let ctaAction: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .center, space: .demiXLarge) {
                dismissButton
                    .padding(.top)

                VStack(space: .spaceLarge) {
                    Image(icon: info.icon)
                        .resizable()
                        .frame(width: 48, height: 48)

                    Text(info.name)
                        .textStyle(.titleSmall)
                        .multilineTextAlignment(.center)

                    Text("Expires \(info.expires, format: .dateTime)")
                        .textStyle(.bodyMedium)
                }

                HorizontalDivider()

                VStack(alignment: .leading, space: .spaceMedium) {
                    Text("How to Redeem")
                        .textStyle(.subtitleSmall)
                    Text("Instructions here...")
                        .textStyle(.bodySmall)
                }

                HorizontalDivider()

                Text("Additional terms...")
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            if info.type == .freeNightAward {
                VStack {
                    HorizontalDivider()
                    Button {
                        self.ctaAction()
                        self.dismiss()
                    } label: {
                        Text("Redeem Now")
                    }
                    .buttonStyle(.primaryButton)
                    .appMargin()
                }
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }
}
```

---

## Design System Standards

### Presentation Corner Radius
Always use `.presentationCornerRadius(36.0)` for consistency across all sheets.

### Drag Indicator
Use `.presentationDragIndicator(.visible)` to provide visual affordance for dismissal.

### Spacing Tokens
- `.spaceXLarge` - Sheet horizontal padding (32pt)
- `.spaceLarge` - Section spacing (16pt)
- `.demiXLarge` - Main content spacing (20pt)
- `.spaceMedium` - Component spacing (8pt)
- `.spaceSmall` - Tight spacing (4pt)

Use the `.space` extension:
```swift
VStack(spacing: .space.large) { }
VStack(space: .spaceLarge) { }  // Alternative syntax
```

### CTA Button Styling
Primary CTAs always use:
```swift
Button {
    // Action
} label: {
    Text("Label")
}
.buttonStyle(.primaryButton)
.appMargin()  // Standard horizontal margins
```

### Dismiss Button
Standard placement and styling:
```swift
var dismissButton: some View {
    HStack {
        Spacer()
        Button {
            dismiss()
        } label: {
            Image(icon: .system(type: .clear))
        }
        .buttonStyle(.plain)
    }
}
```

---

## Common Presentation Detents

### Standard Sizes
- `.height(160)` - Pickers
- `.height(538)` - Year-end progress, achievement sheets
- `.medium` - Forms, settings (~50% screen)
- `.large` - Full content (~90% screen)
- `[.medium, .large]` - User-expandable forms
- `.fraction(0.4)` - 40% screen height
- `.fraction(0.5)` - 50% screen height

### Dynamic Sizing
Use `ModalStructuredViewModifier` for content-driven height:
```swift
.presentationDetents([.height(sheetContentHeight + 50.0)])
```

---

## Accessibility

### Standard Identifiers
Always include accessibility identifiers:
```swift
Text("Title")
    .accessibilityIdentifier("sheetTitle")

Button("Dismiss") { }
    .accessibilityIdentifier("dismissSheetButton")

Button("Primary CTA") { }
    .accessibilityIdentifier("sheetCTA")
```

### Common Patterns
- Dismiss button: `"dismissSheetButton"` or `"{feature}DismissButton"`
- Primary CTA: `"sheetCTA"` or `"{feature}CTA"`
- Headers: `"{feature}Header"`
- Content: `"{feature}Description"`

---

## Complete Example: Info Sheet Template

```swift
struct InfoSheet: View {
    @Environment(\.dismiss) var dismiss

    let title: LocalizedStringResource
    let description: LocalizedStringResource
    let instructions: LocalizedStringResource?
    let ctaTitle: LocalizedStringResource
    let ctaAction: () -> Void

    var body: some View {
        VStack(alignment: .center, space: .demiXLarge) {
            VStack(space: .spaceLarge) {
                // Dismiss button (top-right)
                HStack {
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image(icon: .system(type: .clear))
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("dismissButton")
                }

                // Icon/Image (optional)
                Image(systemName: "info.circle")
                    .font(.system(size: 48))
                    .foregroundStyle(.theme.icon.default)

                // Title
                Text(title)
                    .textStyle(.titleSmall)
                    .multilineTextAlignment(.center)
                    .accessibilityIdentifier("sheetTitle")

                // Description
                Text(description)
                    .textStyle(.bodyMedium)
                    .multilineTextAlignment(.center)
                    .accessibilityIdentifier("sheetDescription")
            }

            // Optional instructions section
            if let instructions {
                HorizontalDivider()

                VStack(alignment: .leading, space: .spaceMedium) {
                    Text("How It Works")
                        .textStyle(.subtitleSmall)
                        .accessibilityIdentifier("instructionsHeader")

                    Text(instructions)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("instructions")
                }
                .padding(.bottom, with: .spaceLarge)
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                Button {
                    ctaAction()
                    dismiss()
                } label: {
                    Text(ctaTitle)
                }
                .buttonStyle(.primaryButton)
                .appMargin()
                .accessibilityIdentifier("sheetCTA")
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }
}

// Usage
.sheet(isPresented: $showSheet) {
    InfoSheet(
        title: "Sheet Title",
        description: "Description text",
        instructions: "Optional instructions",
        ctaTitle: "Got It"
    ) {
        // Action
    }
}
```

---

## Pattern Selection Guide

| Use Case | Pattern | Detents | SafeAreaInset |
|----------|---------|---------|---------------|
| Small info tooltip | Auto-sized Modal | `.height(calculated)` | Optional |
| Benefit/Award details | Info Sheet | Default or `.large` | Yes (CTA) |
| Picker (year, gender) | Fixed Height | `.height(160)` | No |
| Form (create/edit) | Medium/Large | `[.medium, .large]` | Yes (Save) |
| Scrollable content | Scrollable + CTA | `.large` or default | Yes (CTA) |
| Settings screen | Medium/Large | `[.medium, .large]` | Yes (Save) |

---

## Tips and Best Practices

1. **Always wrap sheets in NavigationStack** when using `.scaffold()`:
```swift
.sheet(isPresented: $show) {
    NavigationStack {
        MyFormView()
    }
}
```

2. **Use HorizontalDivider before CTAs** for visual separation:
```swift
VStack {
    HorizontalDivider()
    Button("Action") { }
        .buttonStyle(.primaryButton)
        .appMargin()
}
```

3. **Consistent dismiss patterns**:
   - Environment: `@Environment(\.dismiss) var dismiss`
   - Call: `dismiss()` (never `presentationMode.wrappedValue.dismiss()`)

4. **Theme colors over hardcoded**:
```swift
// Good
.foregroundStyle(.theme.text.default)
.background(.theme.background.content)

// Avoid
.foregroundStyle(.black)
.background(.white)
```

5. **Loading states in CTAs**:
```swift
PrimaryButton("Save", isLoading: isSaving) {
    // Action
}
```

6. **Completion handlers** for coordination:
```swift
struct CreateSheet: View {
    let completion: (() -> Void)?

    func save() {
        // Save logic
        completion?()
        dismiss()
    }
}
```

---

## Migration Notes

When migrating sheets from other patterns:

1. Replace custom corner radius with `.presentationCornerRadius(36.0)`
2. Add `.presentationDragIndicator(.visible)` if missing
3. Move bottom CTAs to `.safeAreaInset(edge: .bottom)` pattern
4. Use spacing tokens instead of hardcoded values
5. Add accessibility identifiers
6. Use theme colors instead of literals
7. Ensure dismiss button uses standard placement (top-right)
