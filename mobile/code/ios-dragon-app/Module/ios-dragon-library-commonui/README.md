# CommonUI
Built from specs: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=0-1&m=dev as of 10/17/24

### Theme
`Theme` protocol defines categories and their specific colors.  `DefaultTheme` is the default theme implementation as defined in figma.  Colors are designated by their color token value.  

An environment key for the theme is setup, so SwiftUI views can access the theme by utilizing this method and then accessing the desired value:
```swift
    @Environment(\.colorTheme) var theme: Theme
    
    theme.backgroundColor.baseBackground.colorValue
```
The colors within the theme are defined using `UnifiedColorSchemeColor` which provides `uiColorValue` and `colorValue` for UIKit/SwiftUI given a defined light and dark value.  Using the color values this way allows support for light and dark color schemes given the different color token names for each.

A theme override/scoped theme can be set using the provided view modifier `.colorTheme(_ theme: Theme)`

### Colors
The color tokens are defined in `ColorPaletteToken`, which organizes them into groups, following figma.  Each color token group specifies the token name/key and `ColorTokenBridgeable` provides automatic retrieval of the corresponding asset contained in the ColorPalette asset catalog.

### Brand Colors
`Color` extension defining the hotel brands and the individual brand colors.  These values map to the corresponding color values contained in the BrandColors asset catalog.  
```swift
    Color.HotelBrand.acHotels.category(.brandBackground)
```

### Icons
`Image` extension supporting creating a series of vector bonvoy icons.  The Icons are defined by the `Icon` enum, and have 5 different types. `Hospitality`, `Loyalty`, `SocialMedia`, `System`, `Weather`
```swift
    Image(icon: .loyalty(type: .ambassador))
``` 

### Opacity
`Color` extension defining opacity tokens.
```swift
    Color.opacity(from: .opacity07)
```

### Borders
View Modifier to add a border to a view through an overlay.  `BorderStyle`, `BorderWidth`, `BorderRadius` map to defined border type tokens.
```swift
View
    .border(color: .blue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthStandard, borderRadius: borderRadius)
```

### Shadows
View Modifier to add a drop shadow to a view.  `ShadowType` maps to defined drop shadow token.
```swift
View
    .shadow(type: .shadow01)
```

### Spacing
Spacing tokens are defined in `SpaceToken`, which has methods to provide a spacing view.  Either a clear color that occupies the provided axis or a spacer which will occupy the same axis as the parent stack view.
```swift
SpaceToken.spaceSmall.view(for .horizontal)

HStack {
    SpaceToken.spaceSmall.spacerView()
}
```

### Buttons
#### Primary Button
```swift
// Basic Primary Button
PrimaryButton("Primary Large") {
    print("Button Pressed")
}
// Branded Primary Button
PrimaryButton("Primary Large", isBranded: true) {
    print("Button Pressed")
}
.environment(\.hotelBrand, .moxyHotels) // Brand is set via hotelBrand environment variable

// Small Primary Button with Icon 
PrimaryButton("Small", type: .small, icon: .system(type: .filter)) {
    print("Small Button Pressed")
}
```

#### Secondary Button
```swift
SecondaryButton("Secondary Large") { print("Secondary Button Pressed") }
SecondaryButton("Button", type: .small) { print("Secondary Small Button Pressed") }
SecondaryButton("Button", type: .round(icon: .system(type: .arrow_forward))) { print("Secondary Forward Button Pressed")}
     
```

#### Tertiary Button
```swift
TertiaryButton("Button") { print("No Icon Activated")}
TertiaryButton("Button", type: .leftIcon(icon: .system(type: .search))) { print("Search Button Activated")}
TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_forward))) { print("Search Button Activated")}
TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_right))) { print("Search Button Activated")}

TertiaryButton("Button", type: .underline) {
    print("Underline Button Activated")
}

TertiaryButton("Button", type: .leftIconWithCounter(counter: counter)) {
    counter += 1
}
```

#### Overlay Button
```swift

OverlayButton("Overlay Button", icon: .hospitality(type: .activity)) {
    print("Action Pressed")
}

OverlayButton("Overlay Button") {
    print("Action Pressed")
}
        
OverlayButton(icon: .system(type: .plus)) {
    print("ActionPressed")
}
```

#### Square Button
```swift
SquareButton(icon: .system(type: .arrow_back)) {
    print("Square Button")
}
            
SquareButton(icon: .system(type: favorited ? .heart_filled : .heart_outline), isSizeSmall: true) {
    print("Heart Button")
    favorited.toggle()
}
```

#### ToolTip Button
```swift
ToolTipButton("Tool Tip") { print("Tip Clicked") }
```

### Chips & Filters
#### ActionChip
A Chip that acts like a button
```swift 
// With Bonvoy Icon
ActionChip("Hawaii", icon: .hospitality(type: .location))
// With Image
ActionChip("Hawaii", image: Image(systemName: "location"))
```
#### FilterChip
A Chip that is used to display state of a filter, and used to launch the Filters
```swift 
FilterChip("Filter", type: .dropdown, state: .active, toggle: $present)
```
#### SelectionChip
A Chip that is used for the toggle.
```swift
SelectionChip("Label", isSelected: $selected)
```

### Controls
#### Checkbox 
Easy Checkbox, basically a button with on / off state.
```swift
@State var checkedState = false 
// ...
Checkbox("Label", isChecked: $checkedState) // Label is hidden used for accessibility
```
#### DoubleSlider
A slider meant to create ClosedRanges
```swift 
@State var closedRange = 25...75

DoubleSliderView(
                selection: $selection,
                in: 0...100,
                minimumDistance: 10
            )
// With Bottom Overlay
            .overlay(alignment: .bottom) {
                    HStack {
                        Text("0")
                            .font(.caption2)
                            .foregroundStyle(.gray)
                        
                        Spacer()
                        
                        Text("100")
                            .font(.caption2)
                            .foregroundStyle(.gray)
                    }
                    .offset(y: 20)
                }

```

#### Dropdown
A dropdown, probably meant to be used in Form or list 
```swift
    @State var hotelBrandColors: Color.HotelBrand = .acHotels

    Dropdown("Brand Colors", items: Color.HotelBrand.allCases, selection: $hotelBrandColors)
```

#### Stepper
A Stepper to increment or decrement
```swift 
// No Range
BonvoyStepper(value: $rangedStepperValueWithStep)
// With Range
BonvoyStepper(value: $rangedStepperValueWithStep, range: 3...9)
// With Range and step by that amount.
BonvoyStepper(value: $rangedStepperValueWithStep, range: 3...9, step: 3)

```
### ScrollableHStack
A LazyHStack that automatically     has a ScrollView that is view aligned. Use similar to HStack
```swift 
    ScrollableHStack(type: .fixedWidthLarge) {
        ForEach(colors, id: \.self) { color in
            RoundedRectangle(cornerRadius: 10.0)
                .frame(width: 150, height: 150)
                .foregroundStyle(color)
        }
    }
    .safeAreaPadding(.horizontal, 20) // Match the Padding required.
```

### Text
Fonts are defined in a `Font` extension.  Since these custom fonts are packaged as part of this framework, they must be registered accordingly and then can be used:
```swift
Font.registerMarriottFonts()

Font.marriott(name: .swiss721BT_Medium, size: 30)
```
Mostly, fonts shouldn't be used frequently as opposed to the `TextStyleModifier` view modifier provided which appropirately defines the typography tokens with not only font, but size, weight, line height, and kerning.
``` swift
Text("Example")
    .textStyle(.titleSmall)
```

### Color Asset Resources
 - `BrandColors` Color assets by hotel brand and type (namespaced)
 - `ColorPalette` Individual color asset tokens
 - `Shadows` Shadow token colors
 - `Icons` Icon image assets

### Font Resources
 - Swiss721BT-Black
 - Swiss721BT-BlackCondensed
 - Swiss721BT-Bold
 - Swiss721BT-BoldCondensed
 - Swiss721BT-Heavy
 - Swiss721BT-Light
 - Swiss721BT-Medium
 - Swiss721BT-Regular
 - Swiss721BT-Thin

## Navigation Components

### BonvoyTabBar
A customizable tab bar component that follows Marriott Bonvoy design patterns. The tab bar system consists of several components that work together to provide a complete navigation solution with visibility management.

#### Components Overview

1. **TabBarItem Protocol** - Defines the requirements for tab bar items
2. **TabBarIcon Enum** - Flexible icon system supporting assets, SF Symbols, and CommonUI icons
3. **BonvoyTabBar** - The generic tab bar component 
4. **BonvoyTabView** - Container that combines TabView with BonvoyTabBar
5. **Visibility Management** - Preference keys and modifiers to control tab bar visibility

#### Basic Implementation

##### 1. Define Your Tab Items
Create an enum conforming to `TabBarItem` protocol:

```swift
import CommonUI
import SwiftUI

enum AppTabItem: TabBarItem {
    case home
    case search
    case profile
    
    var icon: TabBarIcon {
        switch self {
        case .home: 
            return .asset(name: "Icons/Home")
        case .search: 
            return .systemImage(name: "magnifyingglass")
        case .profile: 
            return .bonvoyIcon(.system(type: .profile))
        }
    }
    
    var selectedIcon: TabBarIcon {
        switch self {
        case .home: 
            return .asset(name: "Icons/HomeSelected")
        case .search: 
            return .systemImage(name: "magnifyingglass.circle.fill")
        case .profile: 
            return .bonvoyIcon(.system(type: .profile_filled))
        }
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .home: return LocalizedStringResource("tab_home", defaultValue: "Home")
        case .search: return LocalizedStringResource("tab_search", defaultValue: "Search")
        case .profile: return LocalizedStringResource("tab_profile", defaultValue: "Profile")
        }
    }
}
```

##### 2. Use BonvoyTabView Container
The easiest way to implement the tab bar is using `BonvoyTabView`:

```swift
struct ContentView: View {
    @State private var selectedTab: AppTabItem = .home
    
    var body: some View {
        BonvoyTabView(selection: $selectedTab) {
            HomeView()
                .tag(AppTabItem.home)
            
            SearchView()
                .tag(AppTabItem.search)
            
            ProfileView()
                .tag(AppTabItem.profile)
        }
    }
}
```

##### 3. Manual Implementation (Advanced)
For more control, you can manually compose the tab bar:

```swift
struct ContentView: View {
    @State private var selectedTab: AppTabItem = .home
    @State private var isTabBarVisible = true
    
    var body: some View {
        TabView(selection: $selectedTab) {
            // Your tab content
        }
        .toolbar(.hidden, for: .tabBar)
        .safeAreaInset(edge: .bottom) {
            if isTabBarVisible {
                BonvoyTabBar(selection: $selectedTab)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .onBonvoyTabBarHiddenChange { isHidden in
            withAnimation(.easeInOut(duration: 0.3)) {
                isTabBarVisible = !isHidden
            }
        }
    }
}
```

#### Visibility Management

Control tab bar visibility from any child view:

##### Hide Tab Bar
```swift
struct DetailView: View {
    var body: some View {
        VStack {
            // Your content
        }
        .hideBonvoyTabBar() // Tab bar will animate out
    }
}
```

##### Show Tab Bar
```swift
struct ListView: View {
    var body: some View {
        List {
            // Your content
        }
        .showBonvoyTabBar() // Ensure tab bar is visible
    }
}
```

##### Conditional Visibility
```swift
struct DynamicView: View {
    @State private var shouldHideTabBar = false
    
    var body: some View {
        VStack {
            // Your content
        }
        .bonvoyTabBarVisibility(!shouldHideTabBar)
    }
}
```

##### Observe Visibility State
```swift
struct ObserverView: View {
    @Environment(\.isBonvoyTabBarVisible) var isTabBarVisible
    
    var body: some View {
        VStack {
            Text("Tab bar is \(isTabBarVisible ? "visible" : "hidden")")
        }
        .onBonvoyTabBarVisibilityChange { isVisible in
            print("Tab bar visibility changed to: \(isVisible)")
        }
    }
}
```

#### Icon System

The `TabBarIcon` enum provides flexible icon options:

```swift
public enum TabBarIcon {
    case asset(name: String)           // Image from asset catalog
    case systemImage(name: String)      // SF Symbol
    case bonvoyIcon(Icon)              // CommonUI Icon type
    case custom(Image)                 // Any custom Image
}
```

This allows mixing different icon sources within the same tab bar:
- Use `.asset()` for custom designed icons in your asset catalog
- Use `.systemImage()` for SF Symbols
- Use `.bonvoyIcon()` to leverage CommonUI's icon library
- Use `.custom()` for any other Image source

#### Design Specifications

The BonvoyTabBar follows these design patterns:
- **Spacing**: Uses `.space.demiXLarge` for horizontal padding
- **Background**: Uses `.theme.background.content` 
- **Text Style**: Tab labels use `.buttonSmall` text style
- **Colors**: 
  - Selected: `.theme.text.default`
  - Unselected: `.theme.text.navDisabled`
- **Indicator**: Selected tab shows decorative capsule using `.theme.icon.decorative`
- **Animation**: Spring animation with 0.3s response time
- **Icons**: 24x24pt size, with 1.1x scale effect when selected

#### Complete Example

```swift
import SwiftUI
import CommonUI

// In your app target
enum MyAppTabs: TabBarItem {
    case home, book, trips, account
    
    var icon: TabBarIcon {
        switch self {
        case .home: 
            return .asset(name: "TabIcons/Home")
        case .book: 
            return .systemImage(name: "book")
        case .trips: 
            return .asset(name: "TabIcons/Trips")
        case .account: 
            return .bonvoyIcon(.loyalty(type: .member))
        }
    }
    
    var selectedIcon: TabBarIcon {
        switch self {
        case .home: 
            return .asset(name: "TabIcons/HomeSelected")
        case .book: 
            return .systemImage(name: "book.fill")
        case .trips: 
            return .asset(name: "TabIcons/TripsSelected")
        case .account: 
            return .bonvoyIcon(.loyalty(type: .member_filled))
        }
    }
    
    var title: LocalizedStringResource {
        switch self {
        case .home: return LocalizedStringResource("Home")
        case .book: return LocalizedStringResource("Book")
        case .trips: return LocalizedStringResource("Trips")
        case .account: return LocalizedStringResource("Account")
        }
    }
}

struct MyApp: View {
    @State private var selection: MyAppTabs = .home
    
    var body: some View {
        BonvoyTabView(selection: $selection) {
            NavigationStack {
                HomeView()
            }
            .tag(MyAppTabs.home)
            
            NavigationStack {
                BookingView()
            }
            .tag(MyAppTabs.book)
            
            NavigationStack {
                TripsListView()
                    .navigationDestination(for: Trip.self) { trip in
                        TripDetailView(trip: trip)
                            .hideBonvoyTabBar() // Hide tab bar in detail view
                    }
            }
            .tag(MyAppTabs.trips)
            
            NavigationStack {
                AccountView()
            }
            .tag(MyAppTabs.account)
        }
    }
}
```

# Harness App
TBD
