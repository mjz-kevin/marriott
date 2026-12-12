# UXL

The gateway to the Marriott UXL API system. The idea is that the ios-dragon-library-uxl will receive initial configuration, and take care of the rest.

Mostly used to facilitate Apollo Query / Mutation requests, but will now support REST based requests.

However UXL also contains the login and enrollment features for the Dragon App and any of it's Harness Apps.

The main usage of UXL is generally it's `ApolloGQLService` which has two required inputs, and one optional input (for setting up a URLSessionClient (for Cert Pinning))

For GraphQL operations, a signature header is added to all API calls. The signatures need to be supplied in a file called Resources/gql_operation_signatures.json. It will be processed by an SPM build plugin and converted into a Swift enum called GQLOperationSignatures. The build pluign execution only triggers if gql_operation_signatures.json has changed since the last build.

---

## Table of Contents

- [Apollo Code Generation](#apollo-code-generation)
- [UXL Configuration](#uxl-configuration)
- [UXL ApolloGQLService Usage](#uxl-apollogqlservice-usage)
- [User Auth / Enrollment](#user-auth--enrollment)
  - [Setting Up AuthEnvironment](#setting-up-authenvironment)
    - [Basic Setup](#basic-setup)
    - [Installing AuthEnvironment](#installing-authenvironment)
  - [Accessing AuthEnvironment](#accessing-authenvironment)
  - [Observing Authentication State](#observing-authentication-state)
- [Modal Presentations with Authentication](#modal-presentations-with-authentication)
  - [sheetWithAuth](#sheetwithauth)
  - [fullScreenCoverWithAuth](#fullscreencoverwithauth)
  - [Why Use These Modifiers?](#why-use-these-modifiers)
- [Elevated Token Operations (High-Risk Transactions)](#elevated-token-operations-high-risk-transactions)
  - [Basic Usage](#basic-usage)
  - [How It Works](#how-it-works)
  - [What Gets Handled Automatically](#what-gets-handled-automatically)
  - [Making Operations Support Elevated Tokens](#making-operations-support-elevated-tokens)
  - [Example: Complete Flow](#example-complete-flow)
- [Complete Example](#complete-example)

---

## Apollo Code Generation 

to update the apollo cli tool run from the cli:

```
swift package --allow-writing-to-package-directory apollo-cli-install
./apollo-ios-cli generate
```

## UXL Configuration 

Apollo Service Configuration will generally look something like this:

```swift
let baseUrl = "https://gatewaydsaptst1.marriott.com/v1/graph"
let clientId = "marriott_ios"
let clientSecret = "##redacted##"

let config = ApolloGQLServiceConfiguration(url: baseUrl, clientId: clientId, clientSecret: clientSecret, globalCachePolicy: .fetchIgnoringCacheData)
let credentialManager = UXLCredentialManager() // The storage for credential tokens 
let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)

```

## UXL ApolloGQLService Usage 

Theoretically you would have generated your Apollo Query or Mutation you could set one up similar to our Lookup Query.

```swift 

// Assuming you have apolloService Initialized

let lookupTypes: [GraphQLEnum<UXLGraph.LookupType>] = [.case(.countries)]
let lookupQuery = UXLGraph.DragonLookupsByTypeQuery(types: lookupTypes)

let lookupResult = try await apolloService.fetch(query: lookupQuery, cachePolicy: .returnCacheDataElseFetch, context: nil, queue: .main) 

if let lookupsByTypes = lookupResult.data?.lookupsByTypes {
    let lookups = lookupsByTypes.compactMap(\.?.lookups)
    let labels = lookups.flatMap { String($0.label) }

    print("Labels: \(labels)")
}


```



## User Auth / Enrollment

### Setting Up AuthEnvironment

The `AuthEnvironment` is the central coordinator for all authentication flows including sign-in, enrollment, and elevated token operations.

#### Basic Setup

```swift
import UXL

// Initialize Apollo service and credential manager
let config = ApolloGQLServiceConfiguration.tst1Environment
let credentialManager = CredentialManagerActor.withKeychain
let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)

// Create AuthEnvironment
let authEnvironment = AuthEnvironment(fetcher: apolloService, credentialManager: credentialManager)
```

#### Installing AuthEnvironment

At your app's root level, install the `AuthEnvironment` using the `.authEnvironment()` modifier:

```swift
@main
struct MyApp: App {
    let authEnvironment: AuthEnvironment

    init() {
        // Initialize auth environment
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = CredentialManagerActor.withKeychain
        let apolloService = try! ApolloGQLService(configuration: config, credentialManager: credentialManager)
        self.authEnvironment = AuthEnvironment(fetcher: apolloService, credentialManager: credentialManager)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .authEnvironment(authEnvironment)  // Install at root
        }
    }
}
```

The `.authEnvironment()` modifier:
- Installs the environment for all child views
- Automatically presents authentication sheets when needed
- Manages the root authentication handler

### Accessing AuthEnvironment

Access the `AuthEnvironment` in any child view using the environment:

```swift
struct MyView: View {
    @Environment(\.authEnvironment) var authEnvironment

    var body: some View {
        VStack {
            Button("Sign In") {
                authEnvironment.launchSignIn()
            }

            Button("Enroll") {
                authEnvironment.launchEnrollment()
            }

            Button("Sign Out") {
                Task {
                    try await authEnvironment.signOut()
                }
            }
        }
    }
}
```

### Observing Authentication State

Modules can observe authentication state changes by conforming to `AuthAwareObserver`:

```swift
@MainActor
class MyModule: AuthAwareObserver {
    func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await authState in stream {
            switch authState {
            case .loggedIn(let guestData):
                print("User logged in: \(guestData.customerId)")
            case .loggedOut:
                print("User logged out")
            case .authenticating:
                print("Authentication in progress")
            case .unknown:
                print("Auth state unknown")
            }
        }
    }
}

// Register the observer
Task {
    await authEnvironment.register(module: myModule)
}
```

---

## Modal Presentations with Authentication

When presenting sheets or full-screen covers that may trigger authentication flows, use the specialized modifiers to ensure proper auth context management.

### sheetWithAuth

Use `.sheetWithAuth()` instead of `.sheet()` when the presented view might trigger authentication:

```swift
struct ParentView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var showSettings = false

    var body: some View {
        Button("Show Settings") {
            showSettings = true
        }
        .sheetWithAuth(
            isPresented: $showSettings,
            environment: authEnvironment
        ) {
            SettingsView()
        }
    }
}
```

**With Item Binding:**

```swift
struct ParentView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var selectedItem: MyItem?

    var body: some View {
        Button("Show Details") {
            selectedItem = MyItem(id: "123")
        }
        .sheetWithAuth(
            item: $selectedItem,
            environment: authEnvironment
        ) { item in
            DetailView(item: item)
        }
    }
}
```

**With Dismiss Callback:**

```swift
.sheetWithAuth(
    isPresented: $showSheet,
    environment: authEnvironment,
    onDismiss: {
        print("Sheet dismissed")
        // Cleanup logic
    }
) {
    MySheetContent()
}
```

### fullScreenCoverWithAuth

Use `.fullScreenCoverWithAuth()` for full-screen presentations:

```swift
struct ParentView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var showOnboarding = false

    var body: some View {
        Button("Start Onboarding") {
            showOnboarding = true
        }
        .fullScreenCoverWithAuth(
            isPresented: $showOnboarding,
            environment: authEnvironment
        ) {
            OnboardingFlow()
        }
    }
}
```

### Why Use These Modifiers?

The `*WithAuth` modifiers ensure:
1. **Layered Auth Handling**: Each modal gets its own `AuthViewHandler` for independent authentication flows
2. **Proper Cleanup**: Auth handlers are automatically cleaned up when modals are dismissed
3. **Nested Modals**: Parent and child modals don't interfere with each other's auth flows
4. **Swipe Dismissal**: Properly handles auth cleanup even when dismissed via swipe gesture

**Example of Nested Modals:**

```swift
struct Level1View: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var showLevel2 = false

    var body: some View {
        VStack {
            Button("Show Level 2") {
                showLevel2 = true
            }

            // This view can trigger auth independently
            Button("Sign In (Level 1)") {
                authEnvironment.launchSignIn()
            }
        }
        .sheetWithAuth(isPresented: $showLevel2, environment: authEnvironment) {
            Level2View()  // This can also trigger auth without conflicting
        }
    }
}

struct Level2View: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var showLevel3 = false

    var body: some View {
        VStack {
            // Independent auth flow for this layer
            Button("Sign In (Level 2)") {
                authEnvironment.launchSignIn()
            }

            Button("Show Level 3") {
                showLevel3 = true
            }
        }
        .sheetWithAuth(isPresented: $showLevel3, environment: authEnvironment) {
            Level3View()
        }
    }
}
```

---

## Elevated Token Operations (High-Risk Transactions)

Some operations require elevated authentication (re-authentication with MFA). The `withHighRiskTransactionHandling` wrapper automatically handles these flows.

### Basic Usage

Wrap any operation that might require elevated authentication:

```swift
struct AccountSettingsView: View {
    @Environment(\.authEnvironment) var authEnvironment

    var body: some View {
        Button("Toggle MFA") {
            Task {
                await authEnvironment.withHighRiskTransactionHandling {
                    try await updateMFASettings()
                }
            }
        }
    }

    func updateMFASettings() async throws {
        let mutation = UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation(
            input: .init(customerId: "123", mfaOptIn: true)
        )
        _ = try await apolloService.perform(mutation: mutation)
    }
}
```

### How It Works

1. **Operation Execution**: Your operation runs normally
2. **Elevated Token Required**: If the API returns `ElevatedTokenRequiredError`, it's automatically caught
3. **MFA Challenge**: The user is presented with MFA verification
4. **Retry**: After successful verification, the operation is automatically retried with the elevated token
5. **Completion**: The operation completes transparently

### What Gets Handled Automatically

The wrapper handles:
- **Error Detection**: Identifies when elevated token is required
- **MFA Presentation**: Shows appropriate MFA challenge UI
- **Token Management**: Manages elevated token lifecycle
- **Operation Retry**: Retries the operation after authentication
- **Error Propagation**: Propagates errors if authentication fails

### Making Operations Support Elevated Tokens

To make a GraphQL mutation support elevated token handling:

1. **Conform to `ElevatedTokenOperation`:**

```swift
// In your GraphQL extensions file
extension UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation: ElevatedTokenOperation {
    public static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
        guard let typedData = data as? Data else { return nil }

        guard let highRiskTransaction = typedData.highRiskTransaction,
              let updateCustomerAuthPreference = highRiskTransaction.updateCustomerAuthPreference else {
            return nil
        }

        return updateCustomerAuthPreference.extractElevatedTokenError()
    }
}
```

2. **Implement Error Extraction:**

```swift
extension UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference: ElevatedTokenErrorExtractable {
    public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
        guard let error = asElevatedTokenRequiredError else { return nil }
        return error.fragments.iOSChinaElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
    }
}
```

3. **Include the Fragment:**

Your mutation must include the elevated token error fragment:

```graphql
mutation iOSChinaMutateGuestAuthPreferencesMutation($input: HrtUpdateCustomerAuthPreferenceInput!) {
  highRiskTransaction {
    updateCustomerAuthPreference(input: $input) {
      ... on HrtUpdateCustomerAuthPreferenceSuccessResponse {
        mfaOptIn
      }
      ...iOSChinaUXLResponseStatusFragment
      ...iOSChinaElevatedTokenRequiredErrorFragment
    }
  }
}
```

### Example: Complete Flow

```swift
struct SecuritySettingsView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.apolloService) var apolloService
    @State private var mfaEnabled = false

    var body: some View {
        Toggle("Enable MFA", isOn: $mfaEnabled)
            .onChange(of: mfaEnabled) { _, newValue in
                Task {
                    await updateMFA(enabled: newValue)
                }
            }
    }

    func updateMFA(enabled: Bool) async {
        await authEnvironment.withHighRiskTransactionHandling {
            guard let customerId = authEnvironment.altCustomerId else {
                throw AuthError.noCustomerId
            }

            let input = UXLGraph.HrtUpdateCustomerAuthPreferenceInput(
                customerId: customerId,
                mfaOptIn: enabled
            )

            let mutation = UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation(input: input)

            let result = try await apolloService.perform(mutation: mutation)

            if let success = result.data?.highRiskTransaction?.updateCustomerAuthPreference?.asHrtUpdateCustomerAuthPreferenceSuccessResponse {
                print("MFA updated: \(success.mfaOptIn ?? false)")
            }
        }
    }
}
```

---

## Complete Example

Here's a complete example showing all authentication features working together:

```swift
import SwiftUI
import UXL

@main
struct DragonApp: App {
    let authEnvironment: AuthEnvironment

    init() {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = CredentialManagerActor.withKeychain
        let apolloService = try! ApolloGQLService(configuration: config, credentialManager: credentialManager)
        self.authEnvironment = AuthEnvironment(fetcher: apolloService, credentialManager: credentialManager)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .authEnvironment(authEnvironment)
        }
    }
}

struct ContentView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var showSettings = false

    var body: some View {
        VStack {
            Button("Show Settings") {
                showSettings = true
            }
        }
        .sheetWithAuth(isPresented: $showSettings, environment: authEnvironment) {
            SettingsView()
        }
    }
}

struct SettingsView: View {
    @Environment(\.authEnvironment) var authEnvironment
    @State private var mfaEnabled = false

    var body: some View {
        Form {
            Section("Security") {
                Toggle("Enable MFA", isOn: $mfaEnabled)
                    .onChange(of: mfaEnabled) { _, newValue in
                        Task {
                            // Elevated token handling is automatic
                            await authEnvironment.withHighRiskTransactionHandling {
                                try await updateMFAPreference(enabled: newValue)
                            }
                        }
                    }
            }

            Section("Account") {
                Button("Sign Out") {
                    Task {
                        try await authEnvironment.signOut()
                    }
                }
            }
        }
    }

    func updateMFAPreference(enabled: Bool) async throws {
        // Your mutation call here
    }
}
```


