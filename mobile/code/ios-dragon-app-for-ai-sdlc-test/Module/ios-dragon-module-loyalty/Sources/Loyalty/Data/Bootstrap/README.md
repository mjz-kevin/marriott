# Bootstrap Loyalty

Because working with the GraphQL models is not really clean, we distill these down to more usable local models.

But to work without data is difficult so we need to work with mocks.  Theoretically a Screen should be responsible for retrieving models and passing it down to their view.

Even if this means grabbing from an Environment.  To better facilitate working with SwiftUI Previews Everything should confrom with a Samplable collection.

```swift
public protocol Samplable {
    associatedtype Item
    static var sample: Item { get }
    static var samples: [Item] { get }
}


struct SampleItem {
    var name: String
    var email: String
}

extension SampleItem: Samplable {
    static var sample: SampleItem { SampleItem(name: "User McGee", email: "user_mcgee@sampleemail.com") }
    static var samples: [SampeItem] {
        return [
            SampleItem.sample,
            SampleItem(name: "User 2", email: "user_2@sampleemail.com"),
            SampleItem(name: "User 3", email: "user_3@sampleemail.com"),
        ]
    }
}
```

