# Discover Module - iOS Dragon

The Discover module is a core business vertical in the Marriott Dragon iOS application, responsible for Discover tab, Native campaign page, and availability management.

## Table of Contents
- [Architecture Overview](#architecture-overview)
- [Module Structure](#module-structure)
- [Integration with Other Modules](#integration-with-other-modules)
- [Key Components](#key-components)

## Architecture Overview

The discover module follows a clean architecture pattern with clear separation of concerns:

```
┌────────────────────────────────────────────────────────────────────┐
│                         Main App                                   │
├────────────────────────────────────────────────────────────────────┤
│                                                                    │
│  ┌─────────────────┐  ┌──────────────┐  ┌──────────────┐           │
│  │ Discover Module │  │Booking Module│  │Loyalty Module│           │
│  └─────────────────┘  └──────────────┘  └──────────────┘           │
│            │                  │                  │                 │
│            └──────────────────┼──────────────────┘                 │
│                               │                                    │
│  ┌───────────────────────────────────────────────────────┐         │
│  │                       CommonData                      │         │
│  │     (SearchCriteria, PropertyData, RateTypes, etc.)   │         │
│  └───────────────────────────────────────────────────────┘         │
│  ┌───────────────────────────────────────────────────────┐         │
│  │                          UXL                          │         │
│  └───────────────────────────────────────────────────────┘         │
│  ┌───────────────────────────────────────────────────────┐         │
│  │                       CommonUI                        │         │
│  │     (Design System, Themes, Shared Components)        │         │
│  └───────────────────────────────────────────────────────┘         │
│  ┌───────────────────────────────────────────────────────┐         │
│  │                         Common                        │         │
│  │             (Formatters, Common Models)               │         │
│  └───────────────────────────────────────────────────────┘         │
└────────────────────────────────────────────────────────────────────┘

```

## Module Structure

### Internal Architecture

```
Discover Module
├── DiscoverModule.swift           (Main module entry point)
│
├── Campaign
│   ├── Views/
│   │   └── CampaignSkeletonView.swift
│   │
│   ├── CampaignScreen.swift
│   └── CampaignScreenViewModel.swift
│
├── Common
│   ├── Presentation/
|   ├── ViewModifiers/
│   └── Views/
│
└── ContentService/
    ├── CampaignContentServiceImpl.swift
    ├── ContentService.swift
    ├── MboxName.swift
    └── Model/
```

## Integration with Other Modules

### Module Communication Pattern

The Discover module communicates with other modules through:

1. **DiscoverModuleDelegate Protocol** - Enables other modules to provide screens and functionality

## Key Components

### discoverModule

The main entry point for the module:

```swift
@MainActor
@Observable
public class DiscoverModule {
    let configuration: DiscoverModuleConfiguration
    
    public init(configuration: DiscoverModuleConfiguration) {
        self.configuration = configuration
    }
}
```

# License

Copyright © Marriott International. All rights reserved.
