# Mobile Key Flow Documentation

## Overview

Mobile Key allows guests to use their mobile device as a virtual key to access their hotel room. The system supports three lock vendors:
- **Onity** - Managed by `OnityManager`
- **Ving (AssaAbloy)** - Managed by `VingManager`
- **Saflok (Kaba)** - Managed by `SaflokManager`

This document explains the complete flow from device registration through key download to unlocking a door.

---

## System Architecture

### Key Components

#### **App Layer**
- **MobileKeyRepository** (`/app/.../mobile_key/MobileKeyRepository.kt`)
  - Main entry point for all mobile key operations
  - Coordinates between KeyManager (SDK layer) and backend (MPG/DTT)
  - Handles provisioning, registration, binding, download, and unlock operations

#### **Lock Framework Layer**
- **KeyManager** (`/lockframework/.../KeyManager.kt`)
  - Abstracts vendor-specific SDK implementations
  - Routes requests to appropriate vendor manager (Onity, Ving, Saflok)
  - Manages key storage in Room database
  - Handles SDK initialization and lifecycle

- **Vendor Managers**
  - `OnityManager` - Onity SDK integration
  - `VingManager` - Ving/AssaAbloy SDK integration
  - `SaflokManager` - Saflok/Kaba SDK integration

#### **Backend Systems**
- **MPG (Marriott Property Gateway)** - Legacy system for mobile key management
- **DTT (Digital Transformation)** - New GraphQL-based system replacing MPG
  - Feature flag: `MRT_DTT_TRIPS_DOMAIN_ENABLED` controls which system is used

#### **Storage**
- **Room Database** (`RoomKeyDao`)
  - Stores downloaded keys locally
  - Provides reactive `Flow` for key updates
  - Keys stored per vendor with confirmation number mapping

---

## Complete Mobile Key Flow

```mermaid
sequenceDiagram
    autonumber

    participant User
    participant App as MobileKeyRepository
    participant KeyMgr as KeyManager
    participant Vendor as Vendor SDK<br/>(Onity/Ving/Saflok)
    participant Backend as MPG/DTT Backend
    participant RoomDB as Room Database

    Note over User,RoomDB: PHASE 1: RETRIEVE RESERVATION DETAILS

    User->>App: Book/View Reservation
    App->>Backend: Fetch Trip Details (GraphQL)
    Backend-->>App: TripDetailsModel<br/>(includes lockVendor, mobileKeyStatus)

    Note over App: Check if mobile key supported<br/>lockVendor != null

    Note over User,RoomDB: PHASE 2: DEVICE REGISTRATION

    rect rgb(220, 240, 255)
        Note over App,Backend: 2A: Check Registration Status

        App->>KeyMgr: isRegistered(vendor)
        KeyMgr->>Vendor: isEndpointSetup()
        Vendor-->>KeyMgr: boolean (registered status)
        KeyMgr-->>App: boolean

        alt Device Not Registered
            Note over App,Backend: 2B: Request Registration Token

            App->>Backend: getDeviceRegistrationToken()<br/>(deviceId, vendor, propertyCode)

            alt DTT Enabled (New System)
                Backend-->>App: Registration Token (via DTT GraphQL)
            else MPG (Legacy System)
                Backend-->>App: Registration Token (via MPG REST)
            end

            Note over App,Vendor: 2C: Register Device with Vendor SDK

            App->>KeyMgr: registerDevice(vendor, deviceId, token)
            KeyMgr->>Vendor: registerDevice(deviceId, token)

            Note over Vendor: Pre-Registration:<br/>Vendor cloud becomes aware<br/>of this device

            Vendor->>Vendor: Request verification from vendor cloud

            Note over Vendor: Vendor validates device<br/>and provisions endpoint

            Vendor-->>KeyMgr: MobileKeyRegistrationResult.Success
            KeyMgr-->>App: MobileKeyRegistrationResult.Success

            Note over App,Backend: 2D: Confirm Registration with Backend

            App->>Backend: confirmDeviceRegistration()<br/>(reservationInfo, vendor, deviceId)

            alt DTT Enabled
                Backend-->>App: DeviceRegistrationStatus.REGISTERED
            else MPG (Legacy)
                Note over App: Skip confirmation<br/>(handled in next step)
            end
        end
    end

    Note over User,RoomDB: PHASE 3: BIND RESERVATION TO DEVICE

    rect rgb(255, 250, 220)
        alt MPG Legacy System
            Note over App,Backend: Tell MPG this device/reservation<br/>is eligible for mobile key

            App->>Backend: bindReservationToMPG()<br/>(confirmationNumber, deviceId, vendor)
            Backend->>Backend: Link device to reservation<br/>in MPG system
            Backend-->>App: DeviceRegistrationStatus.REGISTERED
        end

        alt DTT System
            Note over App,Backend: Binding handled automatically<br/>during confirmDeviceRegistration
        end
    end

    Note over User,RoomDB: PHASE 4: KEY ISSUANCE (Front Desk Action)

    rect rgb(255, 230, 230)
        Note over Backend: Front desk associate assigns key<br/>via MPG Super Admin or Property System

        Backend->>Backend: Create digital key<br/>in vendor cloud
        Backend->>Backend: Update reservation:<br/>mobileKeyStatus = KEY_READY
        Backend->>App: Push Notification<br/>"Your key is ready"

        App->>App: Refresh Trip Details
        Backend-->>App: TripDetailsModel<br/>(mobileKeyStatus = KEY_READY)
    end

    Note over User,RoomDB: PHASE 5: KEY DOWNLOAD

    rect rgb(230, 255, 230)
        Note over App: Auto-trigger download when<br/>mobileKeyStatus = KEY_READY

        App->>KeyMgr: syncKey(vendor, confirmationNumber)
        KeyMgr->>Vendor: synchronizeKeys(withRemote = true)

        Note over Vendor: Contact vendor cloud<br/>to fetch available keys

        Vendor->>Vendor: Retrieve key(s) from vendor cloud
        Vendor-->>KeyMgr: Either.Success(List<RoomKey>)

        KeyMgr->>RoomDB: deleteKeysForVendor(vendor)
        KeyMgr->>RoomDB: insertKeys(keys)

        Note over KeyMgr: Find key matching<br/>confirmationNumber

        KeyMgr-->>App: MobileKeySyncResult.KeySynced(roomKey)

        App->>Backend: reportMobileKeyDownload()<br/>(download success/failure)

        Note over App: Track analytics:<br/>KeyDownloadSuccess
    end

    Note over User,RoomDB: PHASE 6: KEY USAGE (UNLOCK DOOR)

    rect rgb(240, 230, 255)
        User->>App: Tap "Unlock Door"

        App->>KeyMgr: unlock(confirmationNumber)
        KeyMgr->>RoomDB: getKeyForConfirmationNumber()
        RoomDB-->>KeyMgr: RoomKey

        KeyMgr->>Vendor: unlock(roomKey)

        Note over Vendor: Start BLE scanning<br/>for nearby locks

        Vendor->>Vendor: Discover lock via BLE
        Vendor->>Vendor: Establish secure connection
        Vendor->>Vendor: Send unlock request with key

        Note over Vendor: Lock validates:<br/>- Key matches lock<br/>- Key not expired<br/>- Timestamp valid

        Vendor-->>KeyMgr: Either.Success(LockInfo)
        KeyMgr-->>App: MobileKeyUnlockResult.Success

        App->>Backend: reportMobileKeyUsed()<br/>(unlock success, lockInfo)

        Note over App: Track analytics:<br/>Unlock Success

        App-->>User: "Door Unlocked" feedback
    end
```

---

## Detailed Phase Breakdown

### Phase 1: Retrieve Reservation Details

**Trigger**: User books a reservation or views an existing trip

**Purpose**: Determine if the property supports mobile key and which vendor to use

**Key Data Received**:
```kotlin
TripDetailsModel {
    confirmationNumber: String
    propertyCode: String
    status: Status (CHECK_IN_ELIGIBLE, etc.)
    mobileKeySupported: Boolean
    roomDetails: RoomDetails {
        lockVendor: MobileKeyVendor? (ONITY, VING, SAFLOK)
        mobileKeyStatus: MobileKeyStatus (NONE, KEY_READY, etc.)
        keyTimeIssued: String?
        roomNumber: String?
    }
    mobileKeyRegistrationStatus: DeviceRegistrationStatus?
}
```

**Decision Point**: If `lockVendor != null`, property supports mobile key → Proceed to registration

---

### Phase 2: Device Registration

**Trigger**: Automatically during trip provisioning when `status == CHECK_IN_ELIGIBLE`

**Purpose**: Register this specific device with the vendor's cloud system so it can receive digital keys

#### 2A: Check Current Registration Status

```kotlin
// Check if device is already registered
val isRegistered = keyManager.isRegistered(vendor) &&
                   mpgRegistrationStatus != DeviceRegistrationStatus.NOT_REGISTERED
```

#### 2B: Request Registration Token from Backend

**MPG Legacy Flow**:
```kotlin
legacyMobileKeyRegistrationBuilder.registerWithMPG(
    lockVendor = vendor.vendorName,
    deviceId = deviceId
)
// Returns: Either<String, ApiError> (token or error)
```

**DTT New Flow**:
```kotlin
registrationTokenBuilder.registerWithDTT(
    lockVendor = vendor,
    deviceId = deviceId,
    propertyCode = propertyCode
)
// Returns: Either<String, ApiError> (token or error)
```

**What is the Token?**
- Vendor-specific string that authorizes this device to register with vendor cloud
- Obtained from MPG/DTT which communicates with vendor's backend
- One-time use token valid for this registration attempt

#### 2C: Register Device with Vendor SDK

```kotlin
keyManager.registerDevice(vendor, deviceId, mpgToken)
```

**What Happens in Vendor SDK**:
1. **Pre-Registration**: Vendor SDK sends device info to vendor cloud
2. **Verification**: Vendor cloud validates the token
3. **Endpoint Setup**: Vendor cloud provisions an endpoint for this device
4. **Local Storage**: Vendor SDK stores registration credentials locally

**Timeout**: 15 seconds (defined in `KeyManager.REGISTRATION_TIMEOUT`)

**Possible Results**:
- `MobileKeyRegistrationResult.Success` - Device registered successfully
- `MobileKeyRegistrationResult.AlreadyRegistered` - Device was previously registered
- `MobileKeyRegistrationResult.RegistrationFailed` - Vendor SDK reported error
- `MobileKeyRegistrationResult.RegistrationTimeout` - Operation exceeded 15 seconds
- `MobileKeyRegistrationResult.MPGTokenRequestFailed` - Failed to get token from backend

#### 2D: Confirm Registration with Backend

**DTT Flow Only** (MPG handles differently):
```kotlin
confirmDeviceRegistrationBuilder.confirmDeviceRegistration(
    params = DTTConfirmDeviceRegistrationParams(
        customerId = customerId,
        deviceId = deviceId,
        reservationInfo = reservationInfo,
        mobileKeyVendor = vendor,
        vendorSdk = sdkVersion,
        isDeviceRegistered = true,
        registeredAt = timestamp
    )
)
```

**Purpose**: Inform DTT backend that device registration completed so it can update reservation status

---

### Phase 3: Bind Reservation to Device

**Trigger**: After successful registration, when trip status is CHECK_IN_ELIGIBLE

**Purpose**: Link this specific reservation to this registered device, making the reservation eligible to receive keys

#### MPG Legacy Flow

```kotlin
mobileKeyTripBindBuilder.bindWithMPG(
    tripId = confirmationNumber,
    deviceId = deviceId,
    propertyCode = propertyCode,
    lockVendor = vendor,
    startDate = startDate
)
```

**What Binding Does**:
- Associates the device's unique ID with the confirmation number in MPG
- Signals to the property system that this reservation can receive mobile keys
- Enables front desk to assign keys to this device

#### DTT Flow

Binding is handled automatically as part of `confirmDeviceRegistration` - no separate call needed.

---

### Phase 4: Key Issuance (Front Desk Action)

**Trigger**: Front desk associate or automated system assigns key

**Systems Used**:
- **MPG Super Admin UI**: `https://pspqa4.marriott.com/marriott/rcd/superadmin/`
- **Property Management System**: Direct integration at property

**What Front Desk Does**:
1. See reservation shows "Mobile Key Requested" status
2. Create digital key in property system
   - Specify room number
   - Set start/end date (key validity period)
3. Click "Assign key and send room ready"

**Backend Actions**:
1. Backend calls vendor cloud API to create key
2. Vendor cloud generates encrypted key data
3. Key associated with device's registered endpoint
4. Backend updates reservation: `mobileKeyStatus = KEY_READY`
5. Backend sends push notification to device

**Push Notification**:
- Triggers app to refresh trip details
- App sees `mobileKeyStatus = KEY_READY`
- App automatically initiates key download

---

### Phase 5: Key Download

**Trigger**:
- Automatic when `mobileKeyStatus = KEY_READY` and no key exists
- Manual when user taps "Download Key" button
- Push notification received

#### Download Process

```kotlin
// App initiates download
mobileKeyRepository.downloadKeys(
    vendor = vendor,
    confirmationNumber = confirmationNumber,
    startDate = startDate,
    endDate = endDate,
    propertyCode = propertyCode,
    roomNumber = roomNumber,
    autoDownload = true
)
```

**KeyManager Sync Flow**:
```kotlin
keyManager.syncKey(vendor, confirmationNumber)
  ↓
vendorManager.synchronizeKeys(withRemote = true)
  ↓
// Vendor SDK contacts vendor cloud
// Retrieves all keys available for this device endpoint
  ↓
roomKeyDao.deleteKeysForVendor(vendor)  // Clear old keys
roomKeyDao.insertKeys(keys)              // Store new keys
  ↓
// Find key matching confirmation number
val matchingKey = keys.firstOrNull { it.confirmationNumber == confirmationNumber }
```

**RoomKey Data Structure**:
```kotlin
@Entity
data class RoomKey(
    @PrimaryKey val id: String,
    val confirmationNumber: String,
    val roomNumber: String,
    val vendor: MobileKeyVendor,
    val dateIssued: Date,
    val expirationDate: Date,
    val propertyCode: String,
    // Encrypted key data stored by vendor SDK (not accessible to app)
)
```

**Key Storage**:
- Keys stored in Room database (`RoomKeyDao`)
- Actual cryptographic key material managed by vendor SDK (not exposed to app)
- App only stores metadata for key lookup and display

**Reporting**:
- Success/failure reported to MPG/DTT backend
- Analytics tracked (download initiated, success/failure)
- Embrace crash reporting for diagnostics

---

### Phase 6: Key Usage (Unlock Door)

**Trigger**: User taps "Unlock Door" button in app

#### Unlock Process

```kotlin
// App initiates unlock
mobileKeyRepository.unlockDoor(
    confirmationNumber = confirmationNumber,
    propertyCode = propertyCode,
    startDate = startDate,
    endDate = endDate,
    vendor = vendor
)
```

**KeyManager Unlock Flow**:
```kotlin
keyManager.unlock(confirmationNumber)
  ↓
// Retrieve key from Room DB
val roomKey = roomKeyDao.getKeyForConfirmationNumber(confirmationNumber)
  ↓
vendorManager.unlock(roomKey)
  ↓
// Vendor SDK performs BLE unlock sequence
```

**BLE Unlock Sequence** (Vendor SDK handles this):
1. **Start BLE Scanning**: Search for nearby locks advertising on BLE
2. **Lock Discovery**: Identify locks in range (vendor-specific UUIDs)
3. **Connection**: Establish secure BLE connection to lock
4. **Authentication**: Exchange encrypted handshake using key credentials
5. **Unlock Command**: Send unlock request with encrypted key data
6. **Validation**: Lock verifies:
   - Key matches this lock's room number
   - Current time within key validity period (dateIssued → expirationDate)
   - Key not revoked
7. **Unlock Action**: Lock activates motor to unlock door
8. **Response**: Lock sends success/failure response back to device

**Timeout**: 10 seconds (defined in `KeyManager.UNLOCK_TIMEOUT`)

**Possible Results**:
```kotlin
sealed class MobileKeyUnlockResult {
    data class Success(val lockInfo: LockInfo) // Lock details (ID, battery, etc.)
    data class UnlockFailed(val error: MobileKeyError) // Lock rejected unlock
    object Timeout // No lock found or response within 10 seconds
    object KeyNotFound // No key in database for this confirmation number
}
```

**LockInfo Data** (on success):
```kotlin
data class LockInfo(
    val lockId: String,      // Unique lock identifier
    val batteryLevel: Int?,  // Lock battery percentage
    val rssi: Int?,          // Bluetooth signal strength
    val timestamp: Long      // Unlock timestamp
)
```

**Reporting**:
- Unlock result reported to MPG/DTT backend
- Lock details (lockInfo) sent for diagnostics
- Analytics tracked (unlock success/failure)
- Embrace crash reporting

---

## Error Handling

### Registration Errors

**Common Failures**:
- **No Device ID**: Device doesn't have Guest Services device ID
- **Token Request Failed**: Backend couldn't generate token
- **Registration Timeout**: Vendor SDK took > 15 seconds
- **SDK Error**: Vendor-specific error (network, credentials, etc.)

**Error Flow**:
```kotlin
MobileKeyRegistrationResult.RegistrationFailed(error, token)
  ↓
Reported to MPG/DTT with error details
  ↓
Embrace logs error for crash reporting
  ↓
User may see "Registration Failed" message
```

### Download Errors

**Common Failures**:
- **No Key Found**: Key exists in vendor cloud but not for this confirmation number
- **Sync Failed**: Network error or vendor cloud unavailable

**Retry Logic**:
- Auto-retry on next trip details refresh
- Manual retry via "Download Key" button

### Unlock Errors

**Common Failures**:
- **Timeout**: No lock found in range within 10 seconds
- **Key Expired**: Current time outside key validity period
- **Wrong Room**: Key doesn't match lock's room number
- **Low Battery**: Lock battery too low to unlock
- **Bluetooth Off**: Device Bluetooth disabled

**Error Messages**:
- Normalized error codes (`ErrorListNormalized` in LockFramework)
- User-friendly messages displayed in app
- Technical details logged for support

---

## Special Flows

### In-Stay Key Request

**Scenario**: Guest checked in physically (no mobile key) but property supports mobile key

**Flow**:
```
TripDetailsModel.status == IN_STAY
  AND
TripDetailsModel.inStayMobileKeyEligible == true
  ↓
Show "Request Mobile Key" button in stay details
  ↓
User taps button
  ↓
Trigger registration → binding → wait for front desk to assign
  ↓
Download when KEY_READY
```

### Shared Mobile Key (SMK)

**Scenario**: Primary guest shares key with additional guest

**Key Differences**:
- Recipient has `sharedKeyToken` parameter
- Uses shared key API endpoints
- Additional reporting for SMK-specific analytics
- Recipient can download without owning reservation

### Key Expiration

**Automatic Expiration**:
- Keys have `expirationDate` (typically checkout day + 1)
- Lock validates timestamp during unlock
- Expired keys trigger `MobileKeyError.KEY_EXPIRED`

**No Auto-Deletion**:
- Keys remain in Room DB after expiration
- UI should hide expired keys
- Next download sync will replace old keys

---

## Testing in QA

### Create Test Key

1. **Make Reservation** in test environment (UAT2, TST1, etc.)
2. **Create Key** via MPG interface:
   - URL: http://207.158.136.169:7551/login
   - Credentials: TempUser / TempPassword
   - Select room number, days, and property
   - Property determines vendor:
     - NYCEL → Kaba/Saflok
     - BOSLW → Ving
     - WASSV → Onity

3. **Assign Key** via Super Admin:
   - URL: https://pspqa4.marriott.com/marriott/rcd/superadmin/
   - Navigate to Mobile Guest Services
   - Enter property Marsha code
   - Find reservation → Click "Assign"
   - Enter room number → "Send key and room ready"

4. **Download in App**:
   - App should receive push notification
   - Key auto-downloads
   - Test unlock at property (if available)

### Debug Tools

**Android Debug Menu**:
- View MobileKeyRepository logs
- See registered vendors
- Check key download status
- View key metadata

**Embrace**:
- Track unlock/download transaction timing
- View failure reasons
- Monitor SDK performance

---

## Code Entry Points

### Main Repository
```kotlin
// File: app/.../mobile_key/MobileKeyRepository.kt

// Complete flow (auto-runs during check-in)
suspend fun provisionMobileKeyIfNeeded(
    tripDetails: TripDetailsModel,
    registrationType: MobileKeyRegistrationType
): DeviceRegistrationStatus?

// Manual operations
suspend fun registerDevice(vendor: MobileKeyVendor, ...): MobileKeyRegistrationResult
suspend fun bindReservationToMPG(...): LoadingState<DeviceRegistrationStatus?>
suspend fun downloadKeys(vendor: MobileKeyVendor, ...): MobileKeySyncResult
suspend fun unlockDoor(confirmationNumber: String, ...): MobileKeyUnlockResult
```

### KeyManager (Lock Framework)
```kotlin
// File: lockframework/.../KeyManager.kt

suspend fun isRegistered(vendor: MobileKeyVendor): Boolean
suspend fun registerDevice(vendor: MobileKeyVendor, deviceId: String, mpgToken: String): MobileKeyRegistrationResult
suspend fun syncKey(vendor: MobileKeyVendor, confirmationNumber: String): MobileKeySyncResult
suspend fun unlock(confirmationNumber: String): MobileKeyUnlockResult
suspend fun keyForConfirmationNumber(confirmationNumber: String): RoomKey?
```

---

## Feature Flags

### MRT_DTT_TRIPS_DOMAIN_ENABLED

**When Enabled** (DTT Flow):
- Use `registrationTokenBuilder.registerWithDTT()`
- Use `confirmDeviceRegistrationBuilder.confirmDeviceRegistration()`
- Binding handled automatically
- Report download/unlock to OSD (new system)

**When Disabled** (MPG Legacy Flow):
- Use `legacyMobileKeyRegistrationBuilder.registerWithMPG()`
- Use `mobileKeyTripBindBuilder.bindWithMPG()`
- Separate confirmation not needed
- Report download/unlock to MPG diagnostics

---

## Additional Resources

- **Lock Framework README**: `/lockframework/README.md`
- **Mobile Key Repository**: `/app/.../mobile_key/MobileKeyRepository.kt`
- **KeyManager**: `/lockframework/.../KeyManager.kt`
- **Confluence Documentation**: https://confluence.marriott.com/display/DBU4/Mobile+Key
