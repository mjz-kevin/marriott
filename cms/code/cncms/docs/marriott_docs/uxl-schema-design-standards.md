# Schema Design Standards

These guidelines serve to ensure that incoming schema fall in line with existing schema, and that the schema may evolve more cleanly over time. Contributors should follow these guidelines when designing schema for UXL, and technical leads should ensure that these guidelines are complied with in new schema.

With that said, the below should be considered guidelines and not strict rules; there may be differences time to time in what is implemented. The goal of the below is to gently guide everyone on the path to better schema, not to stringently define every outcome and block any exceptions to rules.

## Root Query and Mutation Design[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#root-query-and-mutation-design)

### Queries[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#queries)

For queries, observe two principles:

1.  Namespace the query to the appropriate MGP domain. (e.g., marketing)
2.  Ensure the name reflects the entity being fetched, as well as what it is being fetched by.

Consider the below example:

`extend type Query: {   marketing: MarketingQuery! } type MarketingQuery: {   coBrand: CoBrandQuery! } type CoBrandQuery {   anonymousChasePrefillBySpid(input: AnonymousChasePrefillBySpidInput): ChasePrefill }`

_Note: The above is modified from our actual schema to better demonstrate the standards._

This sample query has the following properties: it is namespaced, into the marketing domain, and the marketing domain’s coBrand subdomain. It is also labeled to demonstrate the type of argument used to perform the entity fetch.

#### Query Namespacing[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#query-namespacing)

Query namespaces begin at the root level with the domain, followed by an optional subdomain, with queries under either level. All domains are of type \_DomainTypename_Query!. Query is singular, e.g., `DomainTypenameQueries` is **incorrect**.

Namespacing the query into the proper domain will avoid potential conflicts with other features. It also enables easier finding of features by associating features to their respective domains.

_Note: Namespacing has not yet been finalized. At some point, a comprehensive list of MGP domains and features will exist, and when this is created, these standards will link you there to help you understand where your feature needs to be placed._

#### Specifying Input Parameter in Name[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#specifying-input-parameter-in-name)

Including what the entity is being fetched by helps clients more quickly distinguish which call they need to make to get their data, given what information they have.

To label the query properly for the argument, consider the following guidelines:

- If the item is being fetched by one or two easily summarizable parameters, include them in the name.
- If what is being fetched is a list of entities, and the input is flexible and too large to summarize, label the field a ‘search’

If the entity you are fetching is trivial (mapping a simple API, for example), or the arguments are not summarizable, there may be differences in naming convention. Discuss with your reviewer; the above guidelines are not strict.

#### Add Top-Level Queries Sparingly[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#add-top-level-queries-sparingly)

Avoid creating new top level queries unless unavoidable. If a feature relates to an existing type, particularly a core type such as Product, that feature should exist as a field on that type.

For a concrete example, note the photoGallery query on a PropertyRoomType:

```graphql
type PropertyRoomType @key(fields: "id") {
  """
  Room type identifier
  """
  id: ID!

  """
  DAC Images
  """
  photoGallery(
    """
    Maximum number of images to return. Omit or set to null for all.
    """
    limit: Int
  ): PropertyRoomTypePhotoGalleryResponse
}
```

The photoGallery field will resolve by making a call to our assets service, with the appropriate room type / pool code extracted from the ID. This allows us to add this feature to all queries which resolve PropertyRoomType in any way at once, and allows clients to now fetch a relevant room type and its images in one HTTP request.

Compare this to a theoretical top-level query:

```graphql
type ProductQuery {
  # Returns a gallery of photos for the given property‑room‑type.
  # The argument `roomTypeId` is required and must be a GraphQL ID.
  photosForPropertyRoomType(roomTypeId: ID!): PropertyRoomTypePhotoGalleryResponse
}
```

This is far less ideal; since it is on its own query, the logic cannot be reused by anything holding a property room type, and the client must make several calls to UXL to fetch this data instead of one.

#### Query Naming Antipatterns[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#query-naming-antipatterns)

Avoid creating queries which are not specific in how they are being retrieved, e.g.,

```graphql
# What is this fetching by?
travelInsurance: TravelInsurancePolicyResponse
```

This may not apply in some cases; for example, fetching an item with many inputs that does not have other ways of being fetched, and is not expected to add alternative methods of fetch.

---

Don’t include terms covered by GraphQL’s implicit design. For example, we should not name a query with “get,” since all queries implicitly fetch information. For example:

```graphql
type CommerceQuery {
  getTravelInsurance: TravelInsurancePolicyResponse
}
```

---

Don’t put the verb of a mutation after the name of the type it is creating or updating, e.g.,

```graphql
type CommerceMutation {
  travelInsuranceCreate: TravelInsuranceCreateResponse!
}
```

### Mutations[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#mutations)

```graphql
type CommerceMutation {
  createTravelInsurancePolicy: CreateTravelInsurancePolicyResponse!
  updateCart(input: UpdateCartInput!): UpdateCustomerPreferencesResponse!
}
```

Name mutations by the type of the mutation - `create`, `delete`, `remove`, or `update` - followed by the type they are mutating. The response type should be a non-nullable conforming to `<Create|Delete|Remove|Update><Type>Response`.

The response type should allow for surfacing the different kinds of errors which can arise from executing this mutation; see Errors for details. The mutation response should never be nullable - a client will want to be able to respond to what they have created appropriately.

For deletions, prefer `delete` over `remove`. However, if the context is appropriate (such as removing an item from a cart, where the entity (e.g. Item) is not destroyed but the link is severed), you may use `remove`.

### Inputs[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#inputs)

Arguments to a query or mutation should be kept in a single type referred to as `<Query / Mutation Name>Input`. The input object may hold identifiers, data, and any other inputs required for the particular mutation.

Multiple input fields should not be used in one given mutation, as this can become overcomplex for clients and UXL contributors alike. Pagination information is an exception; see [Paginated Lists](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#paginated-lists)

## Types[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#types)

### Prefixes[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#prefixes)

Prefix types as much as practically possible with their relevant team/domain/feature. For example, given a prefill response for American Express, written for CoBrand:

```graphql
# Prefer this type
type CoBrandChasePrefill {
  returnUrl: String
}

# Don't do this
type Prefill {
  returnUrl: String
}
```

Adding specificity to the types enables us to better evolve the graph, and avoid implying genericism to types which are not generic. In addition, prefixing types to the team or feature helps us to avoid potential naming collisions between unrelated teams at Marriott.

If you do not know the specifics of your feature, consult your product owner. Make sure that newly committed types are maximally specific.

### Field Naming[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#field-naming)

By contrast to type names, field names should not be overly specific, and in particular should omit what is already communicated by their types. For example:

```graphql
# Don't do this
type HotelRoom {
  # This is already implied to be a hotel room by the type
  hotelRoomPhotoGallery: HotelRoomPhotoGalleryResponse
}

# Instead do this
type HotelRoom {
  # Note the omission of the typename
  photoGallery: HotelRoomPhotoGalleryResponse
}
```

Booleans should prefer a prefix of ‘is’:

```graphql
type LineItemCertificateDetails {
  isCancellable: Boolean
}
```

### Nullability[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#nullability)

Most fields should be kept null by default. This is for several reasons:

1.  It is difficult to predict what fields will or will not be provided by a given service.
2.  UXL does not own the business logic of defaulting values, and cannot, including for legal reasons. Therefore, if data is not provided by a backing source, it is better to reflect that via a null.
3.  If a non-nullable field is added, it will break clients to remove that field from the schema, making it more difficult to evolve the graph.

There are exceptions. For example, Lists should be kept non-nullable by default, with the items of the list also defined as non-nullable:

```graphql
type Product {
  items: [Item!]!
}
```

It is easier for clients to deal with a blank list if the service does not return a list, so if a server returns null for a particular field, UXL should map it to `[]`. Null items should be filtered out of the list by UXL, so the client only deals with non-null values.

In addition, ID fields are generally non-nullable.

### Linking to Other Types[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#linking-to-other-types)

Prefer linking types together instead of providing raw IDs, as shown below:

```graphql
extend type Mutation {
  createOrder: CreateOrderResponse
}

type CreateOrderResponse {
  # Prefer to give them this, minimally in addition:
  order: Order
}

type Hotel implements Property {
  seoNickname: String
}

type Order {
  isGuestViewable: Boolean
  items: [OrderLineItem!]!
}

# OrderLineItem links to Property
# queries can now access the nested property
type OrderLineItem {
  property: Property
}
```

This allows a client to get data from nested relationships in one request, like the following query which fetches whether the order is guest viewable, then the seoNicknames of all properties in the order list:

```graphql
query IsGuestViewableSeoNicknameQuery($id: ID!) {
  createOrder(id: $id) {
    order {
      isGuestViewable
      items {
        property {
          seoNickname
        }
      }
    }
  }
}
```

Allowing linking between substantial entities, and making use of federation to supply these types for different operations across the graph, is imperative to enable the consumer to use UXL as a graph. Any time only an ID is provided, the client is forced to come back to UXL with a follow up request, which is not desireable - we want the client to be able to fetch as much data as it wants in as few round trips as possible. In addition, only returning IDs also makes it harder to discover relationships in the data.

### Scalars[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#scalars)

UXL has support for the following Scalars in GraphQL:

- `JSON` - a type representing arbitrary JSON data.
- `Date` - a type representing dates in the `YYYY-MM-DD` format.
- `DateTime` - a type representing datetimes in the format `YYYY-MM-DDTHH:MM:SSZ` (e.g., `2021-08-25T00:00:00Z`).
- `Timestamp` - a time provided in unix epoch time, in milliseconds. (e.g., 1508484583259)
- `BigInt` - a BigInteger value.
- `Void` - a type representing nothing at all.

## Pluralization[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#pluralization)

Types and field names should be singular, as follows:

```graphql
extend type Query {
  # Avoid plural field titles
  names: Names
}

# Avoid plural type names
type Names {
  first: String!
  last: String!
}
```

Lists, however, can and should be made plural:

```graphql
type Order {
  items: [Item!]!
}
```

## Lists[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#lists)

### Paginated Lists[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#paginated-lists)

For calls with paginated results, we should use the Relay Connection pattern. We use a subset of the pattern as follows:

```graphql
extend type Query {
  # Prefer this, which uses simple limit/offsets:
  items(
    input: ItemsInput
    sort: ItemSortInput!
    limit: Int!
    offset: Int
  ): ItemResponse!

  # The cursor version of this looks as follows (you'll need to implement cursor logic)
  items(
    input: ItemsInput
    sort: ItemSortInput!
    limit: Int!
    after: String
  ): ItemResponse!
}

# Params for getting the records from a downstream
input ItemsInput {
  # Specific for your scenario
  # e.g. search or filter by altCustId, propertyCode ...
}

input ItemSortInput {
  # E.g. ASC, DESC
  direction: SortDirection
}

union ItemResponse = ItemConnection | SomeNonCrashingError

type SomeNonCrashingError implements ResponseStatus {
  ...
}

type ItemConnection {
  edges: [ItemEdge!]!
  pageInfo: PageInfo!
}

type ItemEdge {
  node: Item!
}

type Item {
  # Your paginated item
}

"Pagination information"
type PageInfo @shareable {
  "When paginating forwards, are there more items?"
  hasNextPage: Boolean

  "When paginating backwards, are there more items?"
  hasPreviousPage: Boolean

  "When paginating backwards, the offset to continue."
  previousOffset: Int

  "When paginating, the current offset for the request."
  currentOffset: Int

  "When paginating forwards, the offset to continue."
  nextOffset: Int
}
```

Limit and offset parameters are kept in the arguments. They are kept separate from the input object, if one is present. The input limit should define the number of elements to return at once to the client, with the offset defining when to begin the frame of the above requested size.

Page information may be generated using the `generatePageInfoWithLinks` and the `generatePageInfoWithoutLinks` methods. The PageInfo total should be reflective of the total returned items from the service.

### Finite Lists[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#finite-lists)

If you are confident the size of the list is not going to exceed 200 items or 1MB in payload size, simply use an array for the list.

```graphql
type Order {
  items: [OrderLineItem!]!
}
```

## Errors[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#errors)

There are two cases for errors:

1.  The error is **incidentally occurring**.
2.  The error is **driven by input**.

For incidental errors, such as an authentication error, we simply throw these to the client. If it’s a Marriott error, this is as simple as calling `convertGlobalError(error)` on the error. For third-party errors, you may want to do additional massaging of the data before throwing.

By contrast, with errors that relate to the input arguments, we model these in the schema and expose them as a union type response to the user. This enables clients to meaningfully distinguish the error, and potentially take corrective action for the input. Below is an example of this (modified slightly from the actual schema to better reflect best practices):

```graphql
# The ResponseStatus interface is what all errors sent to the client conform to.
interface ResponseStatus {
  code: String!
  # HTTP Status Number for the error
  httpStatus: Int
  # EAPI domain errors (deprecated; prefer ResponseStatusError where possible)
  messages: [ResponseMessageContainer!]! @tag(name: "non-dtt")
  # MGP domain errors
  errors: [ResponseStatusError!]
}

# Generic implementation
type ResponseError implements ResponseStatus @shareable {
  code: String!
  httpStatus: Int
  messages: [ResponseMessageContainer!]! @tag(name: "non-dtt")
  errors: [ResponseStatusError!]
}

# Specify specific errors as well (shares the same interface)
type ProgramPartnerInvalidRelationshipTypeError
  implements ResponseStatus
  @shareable {
  code: String!
  httpStatus: Int
  messages: [ResponseMessageContainer!]! @tag(name: "non-dtt")
  errors: [ResponseStatusError!]
}

# Example type with a field that can fail
type ProgramPartners {
  # Field has a union response
  relationships: ProgramPartnerRelationshipResponse
}

# Union response includes both the item, specific errors, and ResponseError
# for multiple errors
union ProgramPartnerRelationshipResponse =
    ProgramPartnerRelationshipList
  | ProgramPartnerInvalidRelationshipTypeError
  | ResponseError

# Item on success
type ProgramPartnerRelationshipList {
  ...
}
```

All such input-driven errors should be reflected in the schema as above, with the specific errors that malformed inputs can create being tracked in their own error type conforming to ResponseStatus.

ResponseError should be provided in every Response union to represent multiple input errors. When multiple input errors occur simultaneously, the messages should be bundled together, and returned with the ResponseError type.

### Inline Statuses[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#inline-statuses)

Inline statuses on a successful response are deprecated - in general, an error should either be sent to the errors section for a non-input error, or an explicit typed error should be used for an input error.

There is one exception to this, for partial responses. If the service may return some partial response, where errors occurred but there is still useful data to return to the client, one may use inline statuses. Consider our schema for groupAvailability:

```graphql
extend type Query {
  groupAvailabilityByProperty(
    input: GroupAvailabilityInput!
  ): GroupAvailabilityResponse
}

"""
Input for fetching group availability across one or more properties.
Each property can individually fail while others succeed.
"""
input GroupAvailabilityInput {
  # This feature can fetch multiple properties.
  # In this API, each property can individually fail while others return data.
  properties: [GroupAvailabilityPropertyInput!]!
  startDate: Date!
  endDate: Date!
  numberOfRooms: Int!
  groupId: ID
}

"""
Union for the overall response (data or top-level errors).
"""
union GroupAvailabilityResponse =
    GroupAvailability
  | GroupAvailabilityMaximumRoomsExceededInputError
  | GroupAvailabilityHotelCountExceededInputError
  | GroupAvailabilityInvalidProductTypeCodeInputError
  | GroupAvailabilityMaximumNightsExceededInputError
  | GroupAvailabilityNoGuestRoomsAvailableError
  | ResponseError

"""
Union for inline (per-property or partial-data) status.
"""
union GroupAvailabilityStatus =
    ResponseSuccess # hardcoded success value
  | GroupAvailabilityInvalidProductTypeCodeInputError
  | ResponseError

type GroupAvailability {
  groupRates: [GroupAvailabilityGroupRate]
  # 'status' field holds ResponseSuccess object, or errors.
  status: [GroupAvailabilityStatus!]!
}

# Example of an error type
type GroupAvailabilityMaximumRoomsExceededInputError implements ResponseStatus {
  # ...fields...
}

# other errors defined in kind...
```

The entire call to groupAvailability may fail with a single or multiple errors, in which case, we use the union error type response pattern to return an error.

However, it is also possible that the service will return an error for a single property within the call, while still returning data for the other queried properties. Thus, the service returns _partial data_, and the best way to reflect that is an inline status array for errors.

When using inline statuses, return an array with one ResponseSuccess object when the call succeeds.

### Third-Party Errors[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#third-party-errors)

The above guidance particularly applies to Marriott’s EAPI or MGP errors. For third-party errors, try to map it to our existing error types. If this is not possible or practical, it may make sense to map to an ad-hoc error type.

All arrays should be required and non-null. The property or query referencing the array should be specified as plural.

## Warnings[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#warnings)

In addition to errors, there are cases where we get partial response, i.e., warning messages as part of success response.

```graphql
# The ResponseStatus interface is what all errors sent to the client conform to.
interface ResponseStatus {
  code: String!

  # MGP domain errors
  errors: [ResponseStatusError!]

  # HTTP Status Number for the error
  httpStatus: Int

  # EAPI domain errors (deprecated; prefer ResponseStatusError where possible)
  messages: [ResponseMessageContainer!]! @tag(name: "non-dtt")

  # DTT warnings
  warnings: [ResponseStatusWarning!]
}

# Fields from DTT - for example if an invalid keyword is passed in keyword search input
type ResponseStatusField {
  # Key - example: old.searchTerm
  key: String

  # Value - example: miam1
  value: String
}

# Warnings from DTT
type ResponseStatusWarning {
  # Unique identifier for each warning, for example: WARN-SEARCH-1000
  code: String

  # Textual content that describes the warning (always in English)
  devMessage: String

  # Warning fields
  fields: [ResponseStatusField!]

  # Textual content that describes the warning, in language of locale
  message: String
}

# Generic implementation
type ResponseSuccess implements ResponseStatus @shareable {
  code: String!
  errors: [ResponseStatusError!]
  httpStatus: Int
  messages: [ResponseMessageContainer!]! @tag(name: "non-dtt")
  warnings: [ResponseStatusWarning!]
}

# Search lowest available rates by keyword response
type SearchLowestAvailableRatesByKeywordConnection implements SearchLowestAvailableRatesConnection {
  # The list of lowest available rates wrapped by an edge
  edges: [SearchLowestAvailableRatesSearchEdge]!

  # Error or success status
  status: [SearchLowestAvailableRatesByKeywordStatus]

  # Total number of properties found
  total: Int
}

# Union response includes both the item, specific errors and warnings, ResponseError and ResponseSuccess
# for multiple errors or warnings
union SearchLowestAvailableRatesByKeywordStatus = ResponseError | ResponseSuccess
```

#### Sample DTT success response with warnings[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#sample-dtt-success-response-with-warnings)

```json
{
  "warnings": [
    {
      "code": "WARN-SEARCH-1000",
      "message": "The search input miam1 contained a misspelling and was corrected to miami and returned results successfully",
      "source": "unified-search-domain-api",
      "timestamp": "2024-09-10T15:23:53.580+00:00",
      "fields": [
        {
          "key": "old.searchTerm",
          "value": "miam1"
        },
        {
          "key": "new.searchTerm",
          "value": "miami"
        }
      ]
    },
    {
      "code": "136",
      "message": "Start Date can not be in the past",
      "source": "commerce-reservation-amp",
      "timestamp": "2024-09-12T08:22:04.000+00:00"
    },
    {
      "code": "135",
      "message": "End Date can not be in the past",
      "source": "commerce-reservation-amp",
      "timestamp": "2024-09-12T08:22:04.000+00:00"
    },
    {
      "message": "AMP Results Do Not Include Cluster Codes"
    },
    {
      "code": "50021",
      "message": "No room available for requested parameters",
      "source": "FLLFC"
    },
    {
      "code": "427",
      "message": "No Availability for Requested Dates",
      "source": "Rate Not Available",
      "fields": [
        {
          "key": "MIAAK",
          "value": "Rate Not Available"
        }
      ]
    }
  ],
  "propertyList": [
    {
      "basicInformation": {
        ...
      },
      "contactInformation": {
        ...
      },
      "reviews": {
        ...
      },
      "hotelMarketingCaption": "Adjacent to Sawgrass Mills shopping outlets, 0.9 mi to FLA Live Arena, 20 minutes to Ft. Lauderdale",
      "meetingAndBusinessEvents": [
        "Meeting event space"
      ],
      "offers": [
        {
          ...
        }
      ],
      "startDate": "2024-09-11",
      "endDate": "2024-09-12",
      "lengthOfStay": "1"
    }
  ],
  "total": 12
}
```

#### Sample UXL success response with warnings[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#sample-uxl-success-response-with-warnings)

```json
{
  "data": {
    "search": {
      "lowestAvailableRates": {
        "searchByKeyword": {
          "status": [
            {
              "__typename": "ResponseSuccess",
              "code": "SUCCESS",
              "httpStatus": 200,
              "errors": [],
              "warnings": [
                {
                  "code": "WARN-SEARCH-1000",
                  "devMessage": "The search input miam1 contained a misspelling and was corrected to miami and returned results successfully",
                  "message": "The search input miam1 contained a misspelling and was corrected to miami and returned results successfully",
                  "fields": [
                    {
                      "key": "old.searchTerm",
                      "value": "miam1"
                    },
                    {
                      "key": "new.searchTerm",
                      "value": "miami"
                    }
                  ]
                },
                {
                  "code": "136",
                  "devMessage": "Start Date can not be in the past",
                  "message": "Start Date can not be in the past",
                  "fields": []
                },
                {
                  "code": "135",
                  "devMessage": "End Date can not be in the past",
                  "message": "End Date can not be in the past",
                  "fields": []
                },
                {
                  "code": null,
                  "devMessage": "AMP Results Do Not Include Cluster Codes",
                  "message": "AMP Results Do Not Include Cluster Codes",
                  "fields": []
                },
                {
                  "code": "50021",
                  "devMessage": "No room available for requested parameters",
                  "message": "No room available for requested parameters",
                  "fields": []
                },
                {
                  "code": "427",
                  "devMessage": "No Availability for Requested Dates",
                  "message": "No Availability for Requested Dates",
                  "fields": [
                    {
                      "key": "MIAAK",
                      "value": "Rate Not Available"
                    }
                  ]
                }
              ]
            }
          ],
          "total": 12,
          "edges": [
            {
              "node": {
                "property": {
                  "..."
                },
                "rates": [
                  "..."
                ]
              }
            }
          ]
        }
      }
    }
  }
}
```

All such warning messages should be reflected in the schema as above.

ResponseSuccess should be provided in every Response union to represent multiple warnings. When multiple warnings occur simultaneously, the messages should be bundled together, and returned with the ResponseSuccess type.

## Naming Particulars[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#naming-particulars)

Do not use the term “ZIP Code,” or any derivative, instead preferring PostalCode:

```graphql
type Address {
  # Correct
  postalCode: String

  # Bad
  zip: String
  zipCode: String
}
```

The term “ZIP code” is USA specific; other countries more generically use “postal code” and this accomodation should be made for international client teams and users alike.

## What Logic Belongs in UXL[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#what-logic-belongs-in-uxl)

UXL is intended to house minimal logic relating mainly to presenting data in a GraphQL schema, orchestrating calls to retrieve that data, and sorting / filtering data from services which do not natively support it. It is also in charge of providing formats to clients in particular cases where reformatting data is desired.

UXL should not include logic encompassing complex data validation, database connections to Marriott data stores, or orchestrations requiring transactional (rollback) guarantees. These requirements are considered business logic, and belong in particular domain services.

## References[](https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards#references)

- Marriot Schema Design Guidelines: [https://marriottcloud.atlassian.net/wiki/spaces/GQL/pages/330424008/Schema+Design](https://marriottcloud.atlassian.net/wiki/spaces/GQL/pages/330424008/Schema+Design) 
- Yelp Schema Design Guidelines: [https://yelp.github.io/graphql-guidelines/](https://yelp.github.io/graphql-guidelines/) 

Last updated on October 6, 2025
Saved from URL: https://ui-dev-portal.fnd-uxl-test.test.cld.marriott.com/guides/schema-design-standards
