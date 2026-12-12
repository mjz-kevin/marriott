# Mboxes

Mboxes encapsulates a singleton Mbox that utilizes Adobe Target's SDK to request data. This singleton supports requesting a single Mbox or multiple Mboxes at once and returns a dictionary.

## Initialization of Mbox
1. Configuration is required before use; otherwise, a fatalError("Mbox must be configured before use. Call configure(with delegate: MboxDelegate) first.")will occur.
2. Avoid multiple configurations. Otherwise, a fatalError("Mbox already configured. Ignoring new configuration.")will be triggered.
3. During configuration, pass an object that conforms to the MboxDelegate protocol.
4. The MboxDelegate returns an dictionary of parameters, which are globally shared. Set the required data based on business needs. The defaultParameter will be used as the segmentation key to access the corresponding segment data in the Mbox.
```swift
struct MBoxHarnessApp: App {

    @State var mainEnvironment = MainEnvironment()

    init() {
        Mbox.configure(with: mainEnvironment)
    }
}

final class MainEnvironment: MboxDelegate {
    
    var defaultParameter: [MBoxes.Mbox.Parameter : String] {
        [.memberLevel: "Basic", .region: "Shanghai"]
    }
}
```

## Using the Mbox Singleton to Request Data for a Single Mbox
```swift
let data: TestStruct = try await Mbox.shared.fetchMBox(with: .init(name: .discover_destination))

struct TestStruct: MboxComponent {
   let name: String?
}
```
1. The fetchMBox method requires a parameter of type Mbox.Request.
   1. name: The Name defines the Mbox name. It is recommended to define it as shown below before use.
```swift
extension Mbox.Name {
 
   static let discover_destination: Self = "CNAPP_Destination_iOS_Dev"
}
```
   2. parameters: [Parameter: String]: If there are specific parameters for a particular request, pass them here. However, for global parameters, it is recommended to include them in the defaultParameterof MboxDelegate.
   3. defaultContent: String?: If you wish to return a specified default content when the request fails, specify it through this parameter.
      1. Note: This String must exactly match the data specification of the returned JSON for the specified Mbox; otherwise, decoding will fail.
      2. Note: Once defaultContentis used and successfully decoded, the Mbox request will no longer throw an error.

## Using the Mbox Singleton to Request Multiple Target Data
```swift
do {
   let data = try await Mbox.shared.fetchMBoxes(with: [
       .init(name: .discover_destination, responseType: TestStruct.self),
       .init(name: .ncp_homeHero, responseType: NativeCampainPageBaseModel.self),
       .init(name: .discover_dailyPoster, responseType: TestStruct.self)
   ])
   let discover_destinationData = data[.discover_destination] as? TestStruct
   content1 = discover_destinationData?.name ?? "No Content"
   let ncp_homeHeroData = data[.ncp_homeHero] as? NativeCampainPageBaseModel
   content2 = ncp_homeHeroData?.lineupItems?.first?.sourceContent?.first?.body ?? "No Content"
   let discover_dailyPosterData = data[.discover_dailyPoster] as? TestStruct
   content3 = discover_dailyPosterData?.name ?? "No Content"
} catch {
   content1 = "error"
   content2 = "error"
   content3 = "error"
}
```
1. The fetchMboxes method requires an array of Mbox.TypedRequest.
   1. The order of the array does not affect the result.
   2. Multiple Mbox requests consolidate all data into a single request.
   3. Compared to Mbox.Request, an additional required field responseType must be provided here. Please specify the data type corresponding to the Mbox.
   4. The returned result is a dictionary where the keys are Mbox.Name. Therefore, use Mbox.Name to retrieve the corresponding model.

## SafeDecode
1. All response models must conform to the MboxComponent protocol.
2. Mbox automatically handles data decoding and employs a comprehensive set of safeDecode rules, making it safer, more efficient, and convenient. It does not introduce any new APIs, so no additional learning is required to benefit from the following magical features:
   1. Since Mbox data is a complete JSON string manually entered, all fields are considered optional. Avoid defining non-optional fields to prevent significant data loss due to operational errors. safeDecodesafely handles missing fields by decoding them as nilwithout throwing errors and continues decoding the remaining fields.
   2. safeDecode provides secure and efficient solutions for field decoding. For all details, refer to `SafeDecoderTests.swift`, which includes detailed unit tests covering various scenarios.
      1. Can decode a URL-type string into URL?.
      2. Can fallback decode a string-type Int (e.g., "1") into Int?, whether the field is in an array or dictionary.
      3. Automatically fallback decodes to nilwhen a field is missing or mismatched.
      4. Can fallback decode "true"or "True"into the correct boolean value.
      5. Can decode enum-type strings into the defined enum.
      6. Can decode array-wrapped enum-type strings into [enum].
      7. Can decode array-wrapped enum-type Ints into [enum].
      8. Can decode Date-type strings into Date?. Note: All Dates in Mbox must be in the timezone-aware ISO 8601 format.
      9. Can decode complex multi-dimensional arrays.

# Harness App
The ContentView in Harness includes an async func fetchData() method. You can perform simple data testing within this method.

# Other
Please disable the Netskope Client on your Mac; otherwise, you will not receive any data back from Adobe Target.
