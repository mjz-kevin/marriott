<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "WebSite",
  "name": "marriott-naming-conventions",
  "headline": "Marriott Naming Conventions",
  "description": "WORK IN PROGRESS Marriott Field Naming Conventions",
  "url": "https://git.marriott.com/pages/Productcore/marriott-naming-conventions/"
}
</script>

# [marriott-naming-conventions](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/)

# Marriott Naming Conventions

The purpose of this document is to establish consistent naming conventions and standards across all Marriott data models and APIs to ensure clarity, maintainability, and consistency throughout the organization.

This is not specific to just REST API conventions. For more details on the standards around REST, please see [this document](https://marriottcloud.atlassian.net/wiki/spaces/TIP/pages/262439264/MGP+-+API+Conventions).

## OTA Specification Reference[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#ota-specification-reference)

When naming conventions are not explicitly defined in this document, please refer to the [Open Travel Alliance (OTA) specification](https://www.opentravel.org/) and adhere to their standards as closely as possible. The OTA specification serves as the foundation for travel industry data standards and should be followed when Marriott-specific rules are not available.

## Popular Field Naming Conventions[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#popular-field-naming-conventions)

The following fields are frequently found within the ecosystem and should follow these naming standards:

| Field Description             | Recommendation        | Description                                   | Incorrect Names                               |
| ----------------------------- | --------------------- | --------------------------------------------- | --------------------------------------------- |
| Customer Identifier           | `customerId`          | Original customer identifier (Rewards Number) | `rewardsNumber`, `bonvoyNumber`, `customerID` |
| Alternate Customer Identifier | `alternateCustomerId` | Alternate customer identifier                 | `acid`, `altCustId`, `customerID`             |
| Check-in Capitalization       | `checkIn`             | Hotel check-in                                | `checkin`                                     |
| Check-out Capitalization      | `checkOut`            | Hotel check-out                               | `checkout`                                    |
| Active Status                 | `activeInd`           | Boolean active indicator                      | `isActive`, `active`                          |
| Reservation Status            | `reservationStatus`   | Enum field for reservation states             | `reservationStatusEnum`                       |
| Issue Date/Time               | `issueDateTime`       | When something was issued                     | `issueDt`, `issueDate`                        |
| Line Item Quantity            | `lineItemQuantity`    | Quantity of items                             | `lineItemQty`, `quantity`                     |
| Room Number                   | `roomNumber`          | Hotel room field                              | `number`, `roomNum`                           |

## Naming Conventions[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#naming-conventions)

Naming conventions focus on how to name individual fields and data structures.

### Field Naming Conventions[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#field-naming-conventions)

#### 1\. Field Names Use Lower Camel Case[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#1-field-names-use-lower-camel-case)

- **Rule**: Field names should always use lower camel case (no underscores)
- **Rationale**: Maintains consistency and follows modern programming conventions
- **Examples**:
  - ✅ `customerId`, `roomNumber`, `checkInDate`
  - ❌ `customer_id`, `room_number`, `check_in_date`
  - ❌ `roomrevenue dateearned` (spaces, not camel case)

#### 2\. Type/Class Names Use Upper Camel Case[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#2-typeclass-names-use-upper-camel-case)

- **Rule**: Type definitions, class names, and enum types should use upper camel case
- **Rationale**: Clear distinction between field names and type definitions
- **Examples**:
  - ✅ `CustomerId`, `ReservationStatusEnum`, `PaymentTypeEnum`
  - ❌ `customerId`, `reservationStatusEnum`, `paymentTypeEnum`

#### 3\. Enum Values Use Uppercase with Underscores[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#3-enum-values-use-uppercase-with-underscores)

- **Rule**: Enum values should be uppercase with underscores
- **Rationale**: Consistent enum value formatting across the organization
- **Examples**:
  - ✅ `ACTIVE`, `INACTIVE`, `PENDING_APPROVAL`, `CHECKED_IN`
  - ❌ `Active`, `inactive`, `pendingApproval`, `checkedIn`

#### 4\. ID Suffix Capitalization[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#4-id-suffix-capitalization)

- **Rule**: Use `Id` (uppercase I, lowercase d) for all ID fields
- **Rationale**: Consistent capitalization convention for identifier fields
- **Examples**:
  - ✅ `customerId`, `segmentId`, `reservationId`
  - ❌ `customerID`, `segmentid`, `segmentIDs`

#### 5\. Meaningful Field Names[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#5-meaningful-field-names)

- **Rule**: Use descriptive names instead of generic terms
- **Rationale**: Improves code readability and reduces confusion
- **Examples**:
  - ✅ `eventCreationDate`, `reservationCheckInDate`, `customerRegistrationDate`
  - ❌ `date`, `timestamp`, `value`

#### 6\. Boolean Field Naming[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#6-boolean-field-naming)

- **Rule**: Use `Ind` suffix for boolean fields (Marriott legacy convention)
- **Rationale**: Maintains consistency with existing Marriott systems and the OTA specification
- **Examples**:
  - ✅ `activeInd`, `validInd`, `enabledInd`
  - ❌ `isActive`, `isValid`, `isValidFlagInd`, `validFlagInd`, `enabled`

#### 7\. Enum Naming Convention[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#7-enum-naming-convention)

- **Rule**: Use `Enum` suffix for enum type definitions only, not for field names
- **Rationale**: Clear identification of enum types while keeping field names clean
- **Examples**:
  - ✅ Type: `ReservationStatusEnum`, `PaymentTypeEnum`, `RoomTypeEnum`
  - ✅ Field: `reservationStatus`, `paymentType`, `roomType`
  - ❌ Field: `reservationStatusEnum`, `paymentTypeEnum`, `roomTypeEnum`

#### 8\. Data Model Size Limit[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#8-data-model-size-limit)

- **Rule**: Try to keep entities under 30 attributes, at least for initial creation. Move attributes into sub-entities to keep a clean structure
- **Rationale**: Maintains model complexity and readability
- **Guidance**: If an entity exceeds 30 attributes, consider splitting into related entities with 1-1 relationships or sub-entities

#### 9\. Hyphenated Word Capitalization[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#9-hyphenated-word-capitalization)

- **Rule**: When there is a hyphen present in a word, the next letter should be capitalized
- **Rationale**: Consistent camelCase conversion for hyphenated terms
- **Examples**:
  - ✅ `checkIn`, `checkOut`
  - ❌ `checkin`, `checkout`

#### 10\. Entity Field Naming[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#10-entity-field-naming)

- **Rule**: Do not repeat entity name in field unless it’s a commonly used term
- **Rationale**: Clarity about field context and ownership
- **Examples**:
  - ✅ `Card.id` (Not `cardId`)
  - ✅ `Room.roomNumber` (not just `Room.number` since roomNumber is more recognizable than number, as it is )
  - ❌ `Card.cardAddress` (instead use Card.address)

#### 11\. Customer ID Consistency[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#11-customer-id-consistency)

- **Rule**: Use `customerId` (not `rewardsNumber` or `bonvoyNumber`) unless in partner context
- **Rationale**: Consistent customer identification across systems
- **Examples**:
  - ✅ `customerId`, `customerIdentifier`
  - ❌ `rewardsNumber`, `bonvoyNumber` (unless in partner context)

#### 12\. ID vs Identifier Usage[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#12-id-vs-identifier-usage)

- **Rule**: Use `Identifier` when tracking source information; use `Id` when referencing another entity
- **Rationale**: Clear distinction between source tracking and entity references
- **Examples**:
  - ✅ `sourceSystemIdentifier`, `organizationIdentifier` (source tracking)
  - ✅ `propertyId`, `customerId` (entity references)
  - ❌ `sourceSystemId` (should be `sourceSystemIdentifier`)

#### 13\. Entity Relationships Over IDs[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#13-entity-relationships-over-ids)

- **Rule**: Use entity relationships instead of just ID references when more properties are available
- **Rationale**: Better domain modeling and clearer data relationships
- **Examples**:
  - ✅ `property: Property!` (entity relationship)
  - ❌ `propertyCode: String!` (just ID reference)

#### 14\. Use String (Format) Scalars Over Raw Strings[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#14-use-string-format-scalars-over-raw-strings)

- **Rule**: Use custom String scalar types instead of generic String when format is known
- **Rationale**: Better type safety and clearer data expectations
- **Examples**:
  - ✅ Types: `Date` (for dates), `DateTime` (for timestamps), etc.
  - ❌ `startDate: String` (instead of `startDate: Date`)
  - ❌ `alternateCustomerId: String` (instead of `alternateCustomerId: ID`)

### Date Conventions[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#date-conventions)

#### 1\. DateTime Range Structure[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#1-datetime-range-structure)

- **Rule**: Use `startDateTime` and `endDateTime` for time ranges within a `DateTimeRange` object.
- **Format**: `DateTime = YYYY-MM-DDTHH:mm:ss.mmm+hh:mm` (ISO standard)
- **Rationale**: Prevents start dates from being outside of timespan
- **Examples**:
  - ✅ `startDateTime`, `endDateTime`
  - ❌ `start`, `startDate`, `startDt`

#### 2\. Date Range Structure[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#2-date-range-structure)

- **Rule**: Use `startDate` and `endDate` for date ranges within a `DateRange` object.
- **Format**: `Date = YYYY-MM-DD`
- **Rationale**: Clear distinction between date and datetime ranges

#### 3\. DateTime Suffix Convention[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#3-datetime-suffix-convention)

- **Rule**: Use `DateTime` suffix instead of abbreviated `Dt`
- **Rationale**: Clear and unambiguous naming for date/time fields
- **Examples**:
  - ✅ `issueDateTime`, `createdDateTime`, `updatedDateTime`
  - ❌ `issueDt`, `createdDt`, `updatedDt`

#### 4\. Prefer DateTime over Timestamp[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#4-prefer-datetime-over-timestamp)

- **Rule**: Use `DateTime` (ISO Date) over `Timestamp`
- **Rationale**: OTA prefers DateTime format, more standardized
- **Examples**:
  - ✅ `arrivalDateTime`, `businessDateTime`, `creationDateTime`
  - ❌ `arrivalTS`, `businessTS`, `cardAuthTS`, `creationTS`

## Naming Standards[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#naming-standards)

Naming standards focus on general patterns and principles to follow across all data models and systems.

### Rule 1. Required Identifier or Key[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#rule-1-required-identifier-or-key)

All data models should have at least one required identifier or key field. There shouldn’t be a data model that can return back an empty object.

**Rationale**: Caching side effects all the way to channels if something isn’t required.

### Rule 2. Spell out words over abbreviating[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#rule-2-spell-out-words-over-abbreviating)

Clarity over brevity. Spell out words instead of abbreviating, unless their abbreviation is confidently well known as an abbreviation and by any possible individual.

**Guidance**: Spell out words unless over 15 characters (research needed to determine exact threshold).

- ✅ **Good**: `Url`, `Id`, `Api`
- ❌ **Bad**: `Ara`, `Sna`, `Gnr`, `Oy`, `Qty`

### Rule 3. MI-First Naming vs Match-First Naming[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#rule-3-mi-first-naming-vs-match-first-naming)

**Rule**: Use MI-First Naming - do not always adopt naming from partners.

**Rationale**: Should we copy SaaS tools or require mappings to our best convention?

**Guidance**: Establish our own naming conventions rather than adopting external partner naming patterns.

### Code Review Checklist[](https://git.marriott.com/pages/Productcore/marriott-naming-conventions/#code-review-checklist)

- [ ] All fields use lower camel case
- [ ] Type/class names use upper camel case
- [ ] Enum values use uppercase with underscores
- [ ] ID fields use proper capitalization (`Id`)
- [ ] DateTime fields use `DateTime` suffix
- [ ] Boolean fields use `Ind` suffix
- [ ] Enum types use `Enum` suffix (not field names)
- [ ] Field names are meaningful and descriptive
- [ ] Data models have required identifier fields
- [ ] No abbreviations unless over 15 characters
- [ ] Hyphenated words capitalize letter after hyphen
- [ ] Entity relationships preferred over ID references when more properties available
- [ ] Use specific scalar types instead of generic String
- [ ] Data models kept under 30 attributes

Saved from URL: https://git.marriott.com/pages/Productcore/marriott-naming-conventions/
