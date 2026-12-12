DirectKey™ Mobile Framework - iOS
==================================

Release Notes - TRFramework v4.5.1 (Winter 2025 Sustaining)
----------------------------------------------------------
1. Add support for uploading key local time on all tracking events.
2. SQL Cipher Updated to 4.6.1
3. Add new fields to TROwner object: punch list enabled, test install enabled
4. Updated minimum OS to iOS 14
5. Add support for test open option for Install operation
6. Add TRFrameworkErrorTemperatureOutOfRange (0x3F)
7. Next Gen 9032 Error prevention
8. Add support for new remoteReboot operation

Release Notes - TRFramework v4.5.0 (Supra MVP 0.6 Release)
----------------------------------------------------------
1. Add support for Legacy Lockbox 
2. Add support for Remote Programming
3. Add support for L2Cap flashing 
4. Add support for claiming Next Gen module
5. Add support for returning Next Gen module
6. Battery Status bytes added to tracking upload 
7. Additional error information included in info dictionary on server errors.
8. Request and Correlation ID headers added to all network calls.
9. Handle server lockout.
10. Add support for Next Gen authorization action checks.
11. Allow Non DKT keys to perform limited read config operation.
12. Add support for reading Next Gen access hours.

Release Notes - TRFramework v4.4.0 (Supra MVP 0.5 Release)
-------------------------------------------------------------------
1. Added support for Supra iBox BTLE.
2. Added support for Remote Programming.


Release Notes - TRFramework v4.3.4 (Summer 2024 Sustaining Release)
----------------------------------------------------
1. Never use BLE Gatt name when determining system code.
2. Retry the 4C command on a 9086 error.


Release Notes - TRFramework v4.3.3 (Punchlist Hot fix - Summer 2024)
----------------------------------------------------
1. Add TRFrameworkErrorNetworkApiCallActive (0x2C) to prevent one off network calls to conflict with a sync.


Release Notes - TRFramework v4.3.1 (Spring 2024 Sustaining Release)
----------------------------------------------------
1. Added support for Punchlist Auth Token


Release Notes - TRFramework v4.3.0 (Fall 2023 Sustaining Release)
----------------------------------------------------
1. Improved code commenting throughout framework.
2. PauseDiscovery now defaults to YES for all DKOperationRequests
3. Install now logs the 03 program device operation.
4. US18709 – Add api to check for broker session locked.


Release Notes - TRFramework v4.2.1 (May 2023 Hotfix)
----------------------------------------------------
1. Fixed build script issue that was preventing ARM64 Simulator slices from
being produced in the final XCFramework.

Release Notes - TRFramework v4.2.0 (Winter 2022/2023 Sustaining Release)
-------------------------------------------------------------------
1. Added support for Serene multi-connect.
2. Added support for server encryption mode 3 (UTF8 support).
3. Upload module versions after readConfig or writeConfig operation.
4. Update module connection state if a host session is started while scanning.
5. Added support for base mode.
 - TRHostSession replaced with generic DKModuleSession
 - TRHostSession marked deprecated.
6. Include additional fields in tracking data upload
 - LastCommand
 - Operating System Version
 - Framework Version
 

Release Notes - TRFramework v4.1.0 (Fall 2022 Sustaining Release)
-------------------------------------------------------------------
1. Added TRFlashStateNotStarted to enum TRFlashState
2. Added property startTime, endTime, completionError to TRDeviceFlashRequest
3. Added support for flashing multiple devices at the same time
4. Added boolean parameter to DKOperationRequest allowing applications to control whether scanning is paused when performing device operations.
5. Added intentType parameter to DKOperationRequest


Release Notes - TRFramework v4.0.6 (May 2022 Sustaining Release)
----------------------------------------------------------------
1. Fixed issue that resulted in 9A36 error happening on device operations.


Release Notes - TRFramework v4.0.5 (February 2022 Sustaining Release)
------------------------------------------------------------------
1. Add crash prevention code in crypto internals.

When the safety code triggers, there are two new underlying errors that can be returned:
    
// Error code returned when client fails to encrypt a frame to send
EKKeyboxErrorCodePrepareEncryptedFrameFailed = 0x9A36,

// Error code returned when client fails to decrypt a received frame
EKKeyboxErrorCodeDecryptFrameFailed = 0x9A37,
    
These translate to a TRFramework error of TRFrameworkErrorDeviceCommunicationFailure. 

2. Add database logging of several error conditions that might have led to a crash.


Release Notes - TRFramework v4.0.4 (September 2021 Sustaining Release)
------------------------------------------------------------------
1. Update firmware flashing to verify product code before attempting to flash firmware.


Release Notes - TRFramework v4.0.3 (July 2021 Sustaining Release)
------------------------------------------------------------------
1. Internal defect fixes related to tethering.  No public api or behavior changes.


Release Notes - TRFramework v4.0.2 (April 2021 Sustaining Release)
------------------------------------------------------------------
1. Minimum OS is now 12.0

2. New property on TRDiscoveryRequest called includeOwnerPermissions.  This is a toggle to allow
calling applications to have owner permissions returned as well as device permissions.  See header
for more details.

3. New api's for performing operations on DirectKey modules.  The new structure of the api's follows a
common pattern where a request object is passed into the method and a response object is 
returned in the callback.

a. Primary Open (DKPrimaryOpenRequest/DKPrimaryOpenResponse)
This replaces the old requestOpen method.  Primary open is the main unlock operation on a directKey module.

b. Secondary Open (DKSecondaryOpenRequest/DKSecondaryOpenResponse)
Secondary open is a new api added to the DirectKey framework.  This supports an alternate open operation
that is dependant on the module.  Examples are a real estate lockbox shackle or a battery door.

c. Read Audit Log (DKReadAuditLogRequest/DKReadAuditLogResponse)
New operation that will directly read primary open operations out of a DirectKey module.

d. Read Module Config (DKReadConfigRequest/DKReadConfigResponse)
Replaces the old readBrokerConfig operation.  This operation reads various settings and parameters
out of the DirectKey module.

e. Write Module Config (DKWriteConfigRequest/DKWriteConfigResponse)
Replaces the old writeBrokerConfig operation.  This operation writes various settings and parameters
into the DirectKey module.

4. Support for module code authentication

DirectKey compatible devices all have a module code that can be used to authenticate with that device.  In other
markets this has alternate uses, such as opening the shackle of a real estate lockbox.  Except for 
primary open, all other operations potentially support module code authentication.  In the new constructors for
the various request objects, calling applications can pass either user pin authentication or module code authentication.

5. Support for Automatic Audit Log reads

When configured by the core server, all operations can potentially perform a number of audit log reads prior to 
executing the operation.  This functionality exists so that device activity records can be uploaded into the system
even if the mobile device that did the operation is offline and never sync's.  Subsequent attempts to perform
operations will read out N number of primary opens and upload those to the server.  There is a small impact to
open performance when this is used, since it involves extra BLE communication with the module.

a. Calling applications can inspect the number of automatic audit log reads by calling the TRFramework
method getAutomaticAuditLogReadCount.

6. Support for Reduced Instruction Set communication mode (Mode 7)

TRFramework now supports DirectKey modules that use the reduced instruction set mode of communication.  Calling
applications don't need to make any code changes to take advantage of this new mode.  When a DirectKey module
supports reduced instruction set, TRFramework will automatically select this mode.

7. Support for ECC communication mode (Mode 8)

TRFramework now supports DirectKey modules that use the ECC mode of communication.  Calling
applications don't need to make any code changes to take advantage of this new mode.  When a DirectKey module
supports ECC communication, TRFramework will automatically select this mode.

8. Support for dynamic inspection of module capabilities

New DirectKey modules have an extended BLE scan response that contains information about what kind of capabilites the
module supports as well as information on runtime capabilites that can have different states.  The main BLE advertisement
also has new bits to deliver additional capabilities information.

The new BLE friendly name format will look something like this:

Serial Number . System Code . Capabilities

An example is:
85000002.ECE00021.BDUQEYAA

TRDevice has several new properties to return these new capabilities:
a.  New property 'advertisement' that returns a new object DKModuleAdvertisement that has information
extracted from these new capabilities.

b. New methods 'supportsModeX' that can be used to query whether a DirectKey module supports any of the new modes
of communication.

9. New instance method on TRFramework needsToSync() that returns a boolean indicating if the key needs to sync.
This can be used by calling applications that do not use autosync to tap into the framework's autosync logic that 
determines whether a sync needs to be done or not.

10. Support for Binary Firmware Images

Firmware flashing for new DirectKey modules will use a new binary firmware image format. 

11. Support for SideLoad firmware

In additional to downloading firmware files from the server, TRFramework also supports sideloading firmware locally.

12. In memory caching of credentials.  
At run time, as the framework queries its local database for credentials, it will save in
memory some of these objects, to reduce database accesses for common items.

13. New TRFramework methods to initiate a Quick Connect or Quick Auth
a. TRFramework:requestConnection
b. TRFramework:requestAuthenticate

These methods allow calling applications to directly trigger a quick connect or a quick auth, instead of
relying on the TRDisocveryRequest callbacks. 

c. Quick Auth/Connect callbacks are marked deprecated in TRDiscoveryRequest 

14. SQLCipher Upgraded to 4.4.2

This is an invisible change to calling apps, but the version of SQL Cipher included in TRFramework
has been upgraded to 4.4.2 versions.  The first time an application is run with the new TRFramework,
it will perform a migration on database to the latest SQLCipher schema.  Calling applications do not
have to perform any code to allow this migration to happen.

15. Removed Deprecated Error Codes

TRFrameworkErrorInvalidAuthCode                 = 0x02,
TRFrameworkErrorDiscoveryActive                  = 0x05,
TRFrameworkErrorCredentialSyncFailure         = 0x10,
TRFrameworkErrorCredentialsInvalidated        = 0x20,

16. Support for Tethering

A new feature of the DirectKey 3.0 module with Mode 7 Reduced Instruction Set is called 'tethering'.  This is a feature
that is invisible to calling applications and the framework will just use it as instructed by the server.  
With this feature, the framework can perform a quick auth with a module and then disconnect the BLE
connection, and then when the calling application requests the open, the framework will connect

17. Correlation ID

Added a new feature to the framework where each operation has a correlation id field.  By default the framework  will
populate this with a random guid string.  The calling application can also pass in any string value.  This is used to tie
related operations together.  For example, when a primary open is done with the remote RTC udpate option enabled,
and the framework has to attempt the RTC update, all three operations will share the same correlation id.  Calling applications
can pass in a custom correlation ID to logically tie operations together, i.e. - multiple retries by a user in one session.

The correlation ID is uploaded with each tracking record and exists in the additional notes field with the key 'corId'.  The value
is also uploaded as a direct value but the server does not support storing it as its own column yet.

18. Additional 9A29 Logging

Any attempt to call a module operation that fails will result in a tracking record being saved and uploaded to the database.  This 
includes things like device active, invalid parameters, etc.

19. AuthenticatedOther Logic Changes

When quick auth is used to authenticate, a session is established with a DirectKey module.  In scenario's where
multiple permissions exist, TRFramework will indicate a status of 'AuthenticatedOther' on a TRDevice object.
In the past, attempting an open operation when in this state would result in an error 0x06 / 9A27 
'authentication mismatch error'.  This underlying error code has been removed from the framework.

Now, if a session in authenticated and an open operation is attempting using ANY TRDevice object,
the operation will just complete using the already authenticated session.

What this means for a multiple permission scenario is that if you authenticate with payload A,
and then attempt to open with payload B, the framework will just trigger the open using the already
authenticated session and payload A will be delivered to the module.


Release Notes - TRFramework v3.4.0 (Passive Scanning + September 2020 Sustaining)
----------------------------------------------------------------------------------------------------

1. Added new framework init option - TRFrameworkConfigPassiveScanningEnabled
See TRFramework.h for more details.

2. Added plist checks to initWithPassword
 - On iOS 12, checks for NSBluetoothPeripheralUsageDescription
 - On iOS 13, NSBluetoothAlwaysUsageDescription
 - On iOS 11 and below, no checks are done
 - If required plist entry is not present, initWithPassword returns a 0x30 (invalid api call error)
 
 3. Trigger autosync from UIApplication.didBecomeActiveNotification

4. Suppress autosync complete notification on TRFrameworkErrorSyncActive

5. Add TRSyncRequest and String to autosync notification user info.

extern NSString * __nonnull const TRSyncNotificationKeySyncRequest;
extern NSString * __nonnull const TRSyncNotificationKeyTriggeredFrom;

6. Updated autosync logic to trigger if there are any pending beacon logs or debug logs.

7. Additional logging on UIApplicationDelegate methods:
did finish launching
did receive memory warning
will terminate
handle significant time change
handle background refresh status change

8. When passive scanning is enabled and the app is not in the foreground, scanning will not
fail when BLE is off.  Instead the scan will attempt to resume when the BLE state changes to powered on.

9. Wrap calls to sync with UIApplication background task handler.
10. Wrap calls to internal scanning restart with UIApplication background task handler.
11. Add a sync guid to debug log calls for sync endpoints.

12. For all debug log entries, append app state, phone locked state, and phone battery info to the log line.
13. Log framework init options

14. New interface DKCoreData to expose factory methods for creating encrypted core data store.  This
is a passthrough feature to allow calling apps to use the same encrypted core data stack that 
DKFramework uses. 

15. Minimum OS is now 10.0

16. TRKeychain renamed to DKKeychain

17. New static methods on TRFramework to return build time information

+ (nonnull NSString*) buildBranch;
+ (nonnull NSString*) buildCommitHash;
+ (nonnull NSString*) buildDate;

18. TRHostSession - added field validation to multiple methods

sendCommand - If null data is passed in, an Invalid Param error is returned.
sendCommand/sendOpen - If session is not started, return Invalid Api Call error.

19. Keychain caching

The framework now limits its interacation with the iOS keychain to only happen during the initSharedFramework
method call.  The existing code did read/write checks to verify permission levels, and those
are the same.  The framework will now read out the keychain values it needs and cache them
for use in static variables for the life of the framework.  

Keychain access level checks have been removed from individual operations, as those methods no
longer trigger keychain accesses.

20. New logging overloads - Expose logging methods that have deviceSerialNumber as a parameter.
Use these if logging something about a particular device.

- (void) logDebug:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logInfo:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logWarn:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logError:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;


Release Notes - TRFramework v3.2.0
-------------------------------------------

1. Database structures have changed, and will automatically be upgraded when installing 
the new framework over an existing 3.1.0.x version or earlier.
2.  Added support for isInventoryOwner, meteringRequired  property on TROwner.
3.  Added support for isInventoryOwner, meteringRequired  property on TROwnerData.
4.  Added the following error codes:

    TRFrameworkErrorTransferNotAllowed              = 0x31
    TRFrameworkErrorLicenseNotFound                 = 0x32,
    
5. Add new noncoredata model class - TRMetering.

6. Added new methods to TRServer:
        uploadInstallAssignmentDevice
        downloadMeterings: To retrive the latest metering records of owner from Server
7. Added new constant for Metering api Endpont in TRserver
        #define METERING_ENDPOINT @"Metering"
8. Added new enum for responce handler in TRServer
        TRArrayResponseHandler
        
9. Added new method listMeterings to retrive the latest metering records for Owner from downloadMeterings API

10. Updated the logic in assignRoomOnServer
 
 Added Direct online call for Put device, if error is nill then it will continue with Sync by uploadPendingChangesToServer  


Release Notes - TRFramework v3.1.0
-------------------------------------------

1. Added beacon logging functionality.  When enabled the framework will log all beacons
while scanning.  To enable, calling apps must set the beaconLoggingMode property of
TRDiscoveryRequest.  There are three modes:

Off - Beacon logging is disabled
First - Only the first unique beacon per device per discovery request is logged
All - All beacons are logged. NOTE - this will generate a large amount of data and should
only be used in debug or diagnostics scenarios.

2. Added TRFeature enum.  This enum represents functionality that is available in 
TRFramework but may not be available in the credential server yet.  

3. Removed the following fields from the tracking notes JSON data:
reason
state,
kbErrCode
trErrCode

All of this data is available in their own columns in the activity database.
StartSessionReason
SessionStateOnIntent
KeyboxErrorCode
FrameworkErrorCode

4. Added the following fields to tracking notes JSON data:

connMode - This is the connection mode used for the operation.  Mode 6 is the default for
fully encrypted communication.  Mode 4 is the fallback partially encrypted mode.

5. Updated Verbose Logging

a. Bluetooth Central State changes
    1. Logged on framework init
    2. Logged when central state changes (BT on/off/etc)
b. App State Changes
c. Phone Lock State Changes
d. Discovery Events
    1. Start
    2. Stop
    3. Errors
    NOTE - individual beacons are not logged via debug logging.
e. Broker Session - Log error paths when fallback to connection mode 4 is used.
f. Broker Session - Start Session errors (BTLE checks, pin code checks, etc)
   
6. Geolocation sync 

Geolocation sync is a new way to fetch permissions based on a GPS location and a radius.
To use Geolocation sync, implement TRSyncGeolocationProvider and pass the provider to
TRFramework.syncGeoLocationProvider. Once set on the framework, all sync's will use 
the new geo location based permissions request.

7. Intent To Open 
a. Fixed an issue where the TRDiscoveryRequest.deviceEnteredIntentRegion and
deviceExitedIntentRegion did not always fire.
b. Updated Intent to open processing logic to only fire when discovery request callbacks are present.

8. Upload Tracking records for Read Broker Config (02) and Write Broker Config (03).


Release Notes - TRFramework v3.0.4
----------------------------------
1. Automatic sync

A. Added NSNotificationcenter to post notification when autosync completed. 
a. Notification name is "TRFrameworkAutoSyncEndedNotification"
b. Notification post with an object is NSErrror which is autosync error object.

2. Updated Payload

a. Added a new method TRFramework updatePayload.
b. Added payload validation i.e payload must be 0 to 400 char length and should be hex value string.
c. Auto sync will trigger after payload updated successfully.


Release Notes - TRFramework v3.0.3
----------------------------------
1. Fixed defect that caused BLE processing to ignore received packets.  This was an
edge case that is only encountered when using host session to send and receive 
arbitrary amounts of data.  Normal functionality is not affected.


Release Notes - TRFramework v3.0.2
----------------------------------
1. Added new method TRFramework setPendingUserPin.  When set, the framework will
include the user pin in an activity sync call to be validated  by the server.


Release Notes - TRFramework v3.0.0
----------------------------------
This is a major release of the framework to add support for the DirectKey Toolkit 
functionality, which includes device installation, diagnostics, and firmware flashing
capabilities.

See API_Diffs_v2.1.1_to_v3.0.md for a high level overview of new interfaces.

Sync Changes:

1. When a local device has the DKT flag enabled, a framework sync will new call new endpoints
to download device names, firmware, as well as upload pending installation records.

Scanning Changes:

2. When a local device has the DKT flag enabled, the system sends down key owner permissions.
During scanning, any nearby broker with a matching key owner permission will have a 
TRDevice record added to the nearby device list.  Key Device permissions logic is unchanged.
For this reason, when a DKT key scans, there will be multiple TRDevice records returned.
The calling application can inspect the TRDevice.hasKeyDevicePermission/hasKeyOwnerPermission/
isKeyDevicePermission/isKeyOwnerPermission properties to determine whether
or not the permission is to be used for opening the lock or installing.  A key owner 
permission cannot be used to open the lock.

3. Automatic sync

The framework by default will automatically perform sync's to attempt to keep the permission
list updated as well as report activity to the server.  A new framework property 'autoSyncEnabled'
can turn this functionality off.  When enabled, the framework will perform the following logic:

A sync check is performed after the following events.
a. After any call to requestOpen finishes.
b. After successful authorization.
c. When a scan is started.
d. After framework initialization if the framework is authorized.
e. After discovery is started, if no devices are found within noDeviceOnScanSyncDelay seconds.

A sync check is simply a point in the application code where the framework will check to see 
if a sync is actually needed.  When the sync check is triggered, the following rules determine
whether or not a sync is performed:

a. If framework autosync flag is off, no sync is performed.
b. If the local device credential is expired, a full sync is done.
c. If there are pending tracking records to upload to the server, a full sync is done.
d. If there are no credentials stored in the local database, a full sync is done.
e. If credentials have not been downloaded in TRFramework.credentialSyncFrequency minutes,
a full sync is done.
f. Autosync is disabled during DKT Install and Flashing operations, as those operations already
perform network calls at various points.


Release Notes - TRFramework v2.1.2
--------------------------------
1. Revert scanning fixes from 2.1.1


Release Notes - TRFramework v2.1.1
--------------------------------

1. Remapped Error Code 90DC (Host Busy) from TRFW general comm error (
TRFrameworkErrorDeviceCommunicationFailure - 0x08) to 
maintainence required error (TRFrameworkErrorBrokerMaintenanceRequired - 0x26)

2. Additional Notes field for tracking records now contain a new field "pId" that contains the
permissionId used during the operation.

3. Set default broker message timeout to 2 seconds.  

4. Ignore devices when no system code auth cookie exists.

5. After two consecutive 9A03 errors when the last command is 0x31, emit new underlying
error 9A30 (TooManyInvalidFrameAcks).  This underlying error is mapped to framework 
error 0x19 (Authorization Invalidated).  The combination of consecutive 9A03 errors after
this one specific broker command is a hint that the initial key authorization is 
corrupt and the key needs to re-authorize.
	a. The limit on how many consecutive 9A03 errors is configurable via TRFramework

		public final int getInvalidFrameAckLimit()
		public final void setInvalidFrameAckLimit(int limit)

6. Fix random 9AFE errors.  Logic that would disconnect all active sessions after a sync has
been replaced with logic that will only disconnect sessions where the permission has been
removed from local storage.

7. Better disconnect handling during scanning when quick connect is used.  If devices 
are forcibly disconnected then they will disappear from the list after a short amount of
time.

8. Scanning logic fix for when the last device in the list goes out of range, the 
nearbyDevicesChanged callback is triggered so that the app should get called with an
empty list to reflect that nothing is nearby.


Release Notes - TRFramework v2.1
--------------------------------

1. Improved error handling in TRFramework:setAuthorizationCode

  a. Will now return TRFrameworkErrorInvalidApiCall if an
     authorization attempt is in progress.
  
  b. Will now return a TRFrameworkErrorInsufficientKeychainPermissions error
     if the framework has never been initalized and the keychain level does not
     allow keychain writes.

  c. Will return TRFrameworkErrorSyncActive if a sync is active when attempting
     to reset the framework.

  d. Will return TRFrameworkErrorDeviceActive is there are any active sessions
     to a device.  This includes any connected devices that would have been 
     connected via quick connect/quick auth.

2. Improved error handling in TRFramework:resetSharedFramework

  a. Will now return TRFrameworkErrorInvalidApiCall if an
     authorization attempt is in progress.

  b. Will now return a TRFrameworkErrorInsufficientKeychainPermissions error
     if the framework has never been initalized and the keychain level does not
     allow keychain writes.

  c. Will return TRFrameworkErrorSyncActive if a sync is active when attempting
     to reset the framework.

  d. Will return TRFrameworkErrorDeviceActive is there are any active sessions
     to a device.  This includes any connected devices that would have been 
     connected via quick connect/quick auth.


3. Added overload to resetSharedFramework that takes a boolean to perform the
clear keychain function.  This should be used instead of [TRKeychain clearKeycain].

4. [TRKeychain clearKeychain] is now deprecated, but still functional.  To
reset the keychain callers should use [TRFramework resetSharedFramework:YES] which
will check for proper keychain permission prior to resetting the framework and
clearing the keychain.

5. Latitude/Longitude fields added to TRDevice.

6. Updated broker advertisement parsing to support future brokers that 
advertise more data.

7. Updated Tracking notes field to include additional fields:

   a. logTag - This is a GUID that will tie a key device activity record to
               a log record.  When debug logging is enabled for a key, every
               tracking record is uploaded with this guid as the other context.
               The log message will have the contents of the tracking record.
   b. connTO - Comm setup timeout used on this operation.
   c. bleTO - Connect timeout used on this operation.
   c. connAT - Max connect attempts used on this operation.
   d. plat - Device Platform
   e. os - OS Version
   f. fw - TRFramework Version
   g. retryErrors - Array of connect retry error codes

8. To accomodate additional tracking fields, several existing fields have
truncated field names:
   a. lastCommand -> lastCmd
   b. brokerBeaconMfgData -> bcn
   c. hostSessionId -> hsId  
   d. brokerRssi -> rssi
   e. startSessionReason -> reason
   f. sessionStateOnIntent -> state

9. To accomodate additional tracking fields, redundant fields have been removed
from the Notes field:
   a. connectTime
   b. commTime
   c. activeTime
   d. totalTime
   e. userIntentTime

10. [TRFramework pingServer] no longer includes security headers in the network 
call. This will prevent accidental sync token mismatch.

11. [TRKeychain clearKeychain] no longer queries all generic password entries.

12. Added new BTLE communication properties to TRFramework

a. Broker Comm Setup timeout (brokerCommSetupTimeout)

Comm Setup is the entire connection process, BTLE connect, service discovery,
characteristic setup.  This is an overall watchdog timeout around all of the
calls required to setup a connection with a broker.

b. Broker Connect Timeout (brokerConnectTimeout)

Timeout value for each internal BTLE Api call used during the connection sequence.
The connection process involves several BTLE Api Calls.

c. Broker Connect Attempts (brokerConnectAttempts)

During the comm setup phase of connecting to a broker, several BTLE api
calls are made.  If any of those timeout or return a connection error
(anything that would map to 0x11), then the connection logic will attempt
to retry the BTLE connection.

d. Old getBluetoothTimeoutInterval/setBluetoothTimeoutInterval has been marked deprecated.
This method is still functional and sets the Comm Setup timeout value.


Release Notes - TRFramework v2.0
--------------------------------

1. Database structures have changed, and will automatically be upgraded when installing 
the new framework over an existing 1.6.1.x version or earlier.

2. Add new Quick Connect and Quick Auth (Authentication) functionality
    a. BTLE code re-written from the ground up to support these new features.
    b. Improved connection retry logic
    c. When quick connect or auth is enabled for a device, then when that device
       is encountered during a scan, the connection and/or authentication attempt 
       will be made.
    d. Once connected, the broker will stop beaconing, so any other device nearby 
       that are scanning won't see that broker.
    e. To simulate scanning while connected, the framework periodically pings the 
       broker and gets an updated RSSI, so moving into and out of range should behave
       the same for a connected broker and an unconnected one.
    f. If no action is performed on a connected broker, the broker by default will 
       terminate the connection after a period of time.
    g. Quick Connect and Quick Auth will keep retrying when connections fail because 
       of BTLE connection or communication errors. On other errors that occur 
       (like expired credentials or incorrect pin), the framework will only attempt 
       one connection/authentication per discovery cycle.

3. New Broker Communication Metrics - With the new quick connect code, the metrics
are slightly different because the actual work of connection/communication can 
be split up. To keep an accurate way to compare old and new, the new framework 
keeps track of several different values:
    a. Connect Time - This is the total amount of time for the BTLE connection, 
       BTLE service discovery, and BTLE characteristic setup.  This matches the 
       legacy connection time metric.
    b. Communication Time - This is the total amount of time taking for transmitting
       data to and from the broker.  This matches the legacy comm time metric.
    c. Active Time - This is the sum of the connect and communication time.  This 
       matches the legacy total operation time metric.
    d. Total Time - This is the total time from first connection attempt to final 
       disconnect.  This does not map to any legacy data because for the cases of 
       quick connect and quick auth, there will be some amount of idle time between
       being connected/authenticated and when the open is requested.
    e. User Intent Time - This is a new metric that is meant to measure the 
       perceived user experience time.  It's meant to be the time when the user 
       presses a button on the UI to the time the lock opens.  For a case when the
       broker is connected or authenticated already, this time will be very short.  
       For cases when the broker is not connected, this will be closer to the 
       total operation time.

4.	New Tracking upload fields
    a. OperationConnectDurationMS – Operation connect time
    b. OperationTotalDurationMS – Operation total time
    c. OperationUserIntentDurationMS – Operation user intent time
    d. SessionStartReason (See below for more details)
    e. SessionStateOnIntent (See below for more details)

5.	Modified Tracking upload fields
    a. OperationDurationMS – Operation active time
    b. OperationCommDurationMS – Operation comm time

6.	Session Start Reason - This is a string indicating why the broker session 
was initiated in the first place.  Values are:
    a. Connect - Session was started by internal quick connect logic while scanning.
    b. Authenticate - Session was started by internal quick auth logic while scanning.
    c. RequestOpen - Session was started by a call to requestOpen from an app using TRFramework.
    d. UpdateRtc - Session was started by a call to remoteUpdateRtc from an app using TRFramework.
    e. HostSession - Session was started from a host session.

7.	Session State on Intent - This is the actual session state when a request 
open or remote rtc update is triggered.  Values are:
    a. Disconnected
    b. Connecting
    c. ServiceDiscovery
    d. CharacteristicDiscovery
    e. CharNotificationSetup
    f. Connected
    g. Authenticating
    h. Authenticated
    i. ClosingConnection
    j. CharNotificationTeardown
    k. Disconnecting
    l. WaitForRestart
    m. None

NOTE: This state value has more values than the public facing TRDevice connection
state. This value reflects the true state of the session object, whereas the 
TRDevice connection state shown in the TRFW tester UI combines some of these into
common states.

8.	TRDevice Connection State – This is an abbreviated list of states that are 
exposed on the TRDevice object for callers of the framework.  These values are:
    a. Disconnected
    b. Connecting
    c. Connected
    d. Authenticating
    e. Authenticated
    f. AuthenticatingOther
    g. AuthenticatedOther
    h. Disconnecting

9.	Note about TRDeviceConnectionState Authenticating Other and Authenticated 
Other - These are returned when the framework has authenticated with a different
permission.  In this state, the expected result is that an Error 0x6 is returned
if a requestOpen is attempted on that device.  During connection, all permissions
for a device are updated to show the Connecting/Connected state because that 
reflects what is physically happening.

10.	Add new error code TRFrameworkErrorInsufficientKeychainPermissions, returned
when initWithPassword is attempted when keychain access is not available.

11.	During an open operation, discovery is paused and then resumed when the 
operation is finished.

12.	Added support for cancelling a device operation.  Cancelling is a request to
cancel rather than an absolute cancel.  If the session has already gotten to a 
point where it has issued the unlock door command, it cannot be interrupted.  
On cancel, TRFrameworkErrorUserCancelled (0x0B) is returned.

13.	Added new error code TRFrameworkErrorDeviceCommandPending (0xC) that is 
returned when commands are sent too quickly to a broker.  This can happen by 
mis-using TRHostSession to send commands before prior ones finish.  This should
never occur during normal device operations outside of TRHostSession.

14.	Added support for webUrl property on TROwner.

15.	Added support for multiple images on TROwner.

16.	Added support for Client Meta Data.  Client Meta data is a String-String 
dictionary that callers of the framework can save inside TRFramework that
will get uploaded securely during an Activity or Full sync.

17.	Added interface to listen for Bluetooth state changes.

18.	Added method to query current Bluetooth state.

19. Add TRDevice setId property.
20. Deprecated the following error codes:

TRFrameworkErrorInvalidAuthCode                 = 0x02,
TRFrameworkErrorDiscoveryActive                 = 0x05,
TRFrameworkErrorCredentialSyncFailure           = 0x10,
TRFrameworkErrorCredentialsInvalidated          = 0x20,

21. Added the following error codes:

TRFrameworkErrorUserCancelled                    = 0x0B,
TRFrameworkErrorDeviceCommandPending             = 0x0C,
TRFrameworkErrorInsufficientKeychainPermissions  = 0x0D,

22. Remove 'frameworkReady' variants of request open.  These older methods are now
deprecated but still functional.  They will be removed entirely in a future
release.

23. Added nullable and nonnull tags throughout framework to make swift usage more precise.

24. Add support for interrupting device operations via the TRFramework.cancelRequest method.


Release Notes - TRFramework v1.6.1
----------------------------------
1. Add support for new meta data field on TRDevice.
2. Upload additional fields in tracking records for underlying broker and framework error codes.


Release Notes - TRFramework v1.6.0
----------------------------------
1. Fix issues raised by com.apple.CoreData.ConcurrencyDebug flag being enabled on calling application.
2. Add TRHostSession to support Broker <==> Host passthrough.  See TRHostSession.h for details.
3. Add TRDiscoveryRequest.filterByPermission flag.
4. Add pingServer method to TRFramework
5. Updated post sync handling when credentials are downloaded to selectively clear devices from an
active discovery that have had permissions removed, rather than just clearing the entire nearby
devices list.
6. Fix bug where TRDiscoveryRequest.rssiFilterLevel was not being used to filter incoming devices.


Release Notes - TRFramework v1.5.1
----------------------------------
1. Fix defect where scan results would stop being delivered if scanning was done when phone screen locked.


Release Notes - TRFramework v1.5.0
----------------------------------
1. Add allowDuplicateBeacons property to TRDiscoveryRequest. 
2. Fix typo in kTRDiscoveryRequestDefaultUpdateFrequency.
3. Add TRDiscoveryRequestDefaults category to TRDiscoveryRequest so that call apps can
store default values for discvory requests in the framework database.
4. Added "Intent to Open" functionality.  TRDiscoveryRequest has two new callbacks,
deviceEnteredIntentRegion and deviceExitedIntentRegion, as well as new properties
intentToOpenRssi and intentToOpenTime that configure this feature.
5. Add paging support to listAuthorizedDevices.
6. Add support for OwnerData endpoint
7. New server error code A009 to indicate a network failure (like airplane mode).  Maps
to existing TRFramework error 0x09 (TRFrameworkErrorSyncFailure).
8. Expose debug logging interface in TRFramework.  Debug logging entries are only
written if the key serial number has logging enabled on the backend.  New framework
methods are:
isDebugLoggingEnabled
logDebug
logInfo
logWarn
logError
9. Expose TRKeychain to give callers access to keychain helper methods that TRFramework users
10. Fix bug where TRFramework.activeDevice would return non-nil even after an operation was finished.
11. Fix bug where TRDiscoveryRequest defaults were not being saved properly to internal db.
12. Added rssiOutOfRangeFilterLevel to TRDiscoveryRequest.


Release Notes - TRFramework v1.4.0
----------------------------------
1. Change to embedded framework.
2. Support Key Dispensor prototype.


Release Notes - TRFramework v1.3.0
----------------------------------
1. Upload additional diagnostic info in Activity Notes field.
2. Add new top level error codes:
- TRFrameworkErrorUndefinedDeviceFailure (0x29), fallback mapping for anything 9000 to 90FF that doesn't already get a mapping.
- TRFrameworkErrorInvalidApiCall (0x30), will be returned when api calls are made when internal state does not allow it.

3. Removed diagnostic logs in favor of generic debug logging.

The following methods were deleted from TRFramework
- (NSUInteger) countDiagnosticDeviceLogs;
- (NSUInteger) countDiagnosticServerLogs;
- (NSArray*) getDiagnosticDeviceLogs:(NSNumber*)offset limit:(NSNumber*)limit;
- (NSArray*) getDiagnosticServerLogs:(NSNumber*)offset limit:(NSNumber*)limit;
- (void) clearDiagnosticDeviceLog;
- (void) clearDiagnosticServerLog;

The following methods replace the above:
- (NSUInteger) countDebugLogs;
- (NSArray*) listDebugLogs:(NSNumber*)offset limit:(NSNumber*)limit;
- (void) clearDebugLog;

4. TRLogEntry changed for generic logging.


Release Notes - TRFramework v1.2.0
----------------------------------
1. Vendor ID stored in keychain.
2. Added TRFrameworkErrorServerTimeout.
3. Allow paging on diagnostic log api's.


Release Notes - TRFramework v1.1.0
----------------------------------
1. Batched activity upload.
2. Support for full body encryption with server.
  a. NOTE: This change requires a project change to reference libz.dylib in the consuming project.
3. Added a handful of properties to TRDevice to track communication metrics for BTLE
communication.
4. New public methods on TRFramework:

- (void) requestOpen:pinCode:updateRtcIfNeeded:completionBlock:frameworkReadyBlock;
- (void) remoteUpdateRtc:pinCode:completionBlock:frameworkReadyBlock;

5. The existing requestOpen:pinCode:completionBlock:frameworkReadyBlock method passes YES
to the new method.  This changes the default behavior of the open command to potentially
perform a remote RTC update on the broker.  The Remote RTC update is only attempted
if the lock is unable to be opened with a TRFrameworkErrorTimeValidationFailed error.  In this
case, the Remote RTC update is attempted and the open operation is tried again.


Release Notes - TRFramework v1.0.0
----------------------------------
1. BTLE & Broker comm stability improvements.
2. New error code TRFrameworkErrorPrivacyModeEnabled. Returned when lock has
privacy mode turned on.
3. Added new config option 'TRFrameworkConfigKeychainAccessLevel' 'for TRFramework:initWithPassword
4. New error code TRFrameworkErrorBrokerLockout. Returned when wrong pin code
has been entered too many times.
5. New error code TRFrameworkErrorBrokerMaintenanceRequired. Returned when lock has
a condition that should be looked at with a BMK (such as a low battery).


Release Notes - TRFramework v0.4.0
----------------------------------
1. Added support for new disconnect sequence on new brokers.
2. Added check for system code mismatch condition (the underlying cause of the
9028 errors seen in the field.)  This condition will now fail with a
TRFramework error TRFrameworkErrorDeviceCredentialsNotFound.
3. When key is disabled by the core api, delete all authorization cookies on sync.
4. Improved error messages for network failures on sync.
5. setAuthorizationCode will make network call to validate the authorization code.


Release Notes - TRFramework v0.3.x
----------------------------------
1. Added encrypted local storage.
2. Uses new hospitality backend services.
3. (BREAKING CHANGE) - Encrypted data store is not compatible with previoius
versions of TRFramework.  Consuming apps will be required to uninstall/re-install.
3. Public Interface changes:
   a. Removed sharedFrameworkWithOptions.
   b. Added initWithPassword:options.
   c. Adding pinCode to setAuthorizationCode.
   d. Changed syncURL from a readonly property to a get method.
   e. Removed deprected requestOpen method.
   f. Added resetFramework.
   g. Fixed spelling error on locationProvider property.
   h. Changed localDeviceSerialNumber from read only property to a get method.
4. New error codes:
TRFrameworkErrorInitFailureIncorrectPassword
TRFrameworkErrorIncorrectPinCode
TRFrameworkErrorInvalidDns changed to TRFrameworkErrorInvalidParam
5. Allow duplicate TRDevice object's while scanning.'
6. Added new methods to TRDevice:
   a. canConnect
   b. brokerBatteryCapacity
   c. lastActionDuration
   d. lastActionCommDuration
   e. connectRetries
7. Expose new diagnostic methods in TRFrmaework
   a. getDiagnosticDeviceLogs
   b. getDiagnosticServerLogs
   c. clearDiagnosticDeviceLog
   d. clearDiagnosticServerLog


Release Notes - TRFramework v0.2.1
----------------------------------
1. Fixed defect where localDeviceCredentialStartDate and localDeviceCredentialEndDate
would cause crash if called prior to authorization and initial sync.


Release Notes - TRFramework v0.2.0
----------------------------------
1. Fixed out of date code samples at the top of this file.
2. Added new methods to check local device credential expiration
a) isLocalDeviceUpToDate - Checks to see that the current device time is within the valid window
   for the local device credentials
b) localDeviceCredentialStartDate - Local device credential start
c) localDeviceCredentialEndDate - Local device credential end
3. Fix defect where framework ready was not called when certain BTLE errors occurred.
4. New TRFrameworkErrorCode's:
TRFrameworkErrorInvalidDns
TRFrameworkErrorAuthorizationInvalidated
TRFrameworkErrorCredentialsInvalidated


Release Notes - TRFramework v0.1.3
----------------------------------
1. Hotfix for empty TRDevice records while scanning. 


Release Notes - TRFramework v0.1.2
----------------------------------
1. Added TRFrameworkErrorTimeValidationFailed


Release Notes - TRFramework v0.1.1
----------------------------------
1. Update TRDiscoveryRequest with new field rssiFilterLevel.  This param is now used during
device discovery to filter devices.  Used along with the new averageRssiValue of TRDevice,
a device will stay in the list until its average RSSI falls below this threshold. Value
Defaults to -120.


Release Notes - TRFramework v0.1.0
----------------------------------
1. (BREAKING) Change setAuthorizationCode to take sync URL as a parameter
2. Make TRFramework.syncURL read only
3. Extend TRDevice with new fields: accessCategoryDescription, permissionId, permissionName, 
permissionDescription, averageRssiValue.
4. Prevent operating system popup on disconnects while app is backgrounded.
5. (BREAKING) - Internal data structures changed to accommodate security recommendations. 
This means app installs will need fully delete the honors app and re-install.


Release Notes - TRFramework v0.0.9
----------------------------------
1. Added new error code: TRFrameworkErrorBTLEDisconnected.  This is returned when the BTLE
connection is interrupted/lost while communicating with a device.  The recovery suggestion
in this case is to retry the operation.
2. Defect fixes to sync processing to fix intermittent crashes.


Release Notes - TRFramework v0.0.8
----------------------------------
1. Added new optional callback block to requestOpen method.  The new 'frameworkReady' callback
is invoked when TRFramework is ready to scan or connect to devices again.  The existing
callback is invoked after the broker returns a success response to the framework.  This
is the point at which the 'door can be opened'.  After this, TRFramework will disconnect
from the broker and wait until the disconnection process is complete.  This can be a one
or two second delay.
2. Enabled NSFileProtectionComplete on the core data store used by TRFramework.


Release Notes - TRFramework v0.0.6
----------------------------------
1. Prevent device operations if Bluetooth is disabled or unavailable (ie - iPhone 4).


Release Notes - TRFramework v0.0.5
----------------------------------
1. Added more descriptive error messages
2. Allow startDiscovery to be re-entrant.  If passed the same discovery request it will be a no-op essentially.  If
passed a different discovery request, the old one will be replaced by the new and the error callback on the old 
request will be triggered with an TRFrameworkErrorDiscoveryCancelled error.
3. Allow sync request to be initiated from any thread.  Framework will internally make sure the underlying 
NSURLConnection's are invoked from the proper thread.
4. Added connection timeout watchdog. Defaults to 60 seconds.  Can be set by TRFramework:defaultBluetoothTimeoutInterval.
5. Optimized open device time by reducing the number of commands sent to the device.











Integration Instructions
------------------------

1. Drag TRFramework.framework into your xcode project. 
Make sure to check "Copy items into destination group's folder".

2. Add #import <TRFramework/TRFramework.h> somewhere in your include path.

3. Add the following required Apple frameworks:
CoreLocation
CoreData
CoreBluetooth

4. Add the following dynamic libraries:
libz.tbd

5. (APP STORE BUILD NOTE) - There are two versions of TRFramework:
TRFramework.framework - This is a FAT library containing both device and simulator architectures, to be used during development
TRFramework-iphones.framework - This is a thin library containing only device architectures.

The app store won't allow embedded frameworks to be submitted that contain simulator architectures, and since they
are linked at runtime, the compiler can't automatically strip them out. 


Usage Instructions
------------------

1. Framework Initialization
Starting with version 0.3.0 of TRFramework, the local data store is encrypted. 
Before accessing [TRFramework sharedFramework] you must call [TRFramework initWithPassword:options].
This only needs to be done once per application run, and then TRFramework will
keep the encrypted database connection open.

2. Authorization
Authorization provides the initial identity to TRFramework.  There is one method
call required to perform this step:

[[TRFramework sharedFramework] setAuthorizationCode:authCode syncUrl:syncUrl pinCode:myPinCode completionBlock:...];

After authorization, the device is ready to do a sync to download credentials.

2. Synchronization
Synchronization is where the framework will communicate to the hospitality backend
in order to download device credentials.

Requesting a sync is done as follows:

a) Create the sync request and assign a callback
TRSyncRequest* request = [TRSyncRequest requestWithSyncType:TRSyncTypeFull];
request.syncCompletedCallback = ^(TRSyncRequest* request, BOOL syncCompleted, NSError* error)
{
    // Handle sync completion
};

b) Request a sync from the framework
[[TRFramework sharedFramework] requestSyncWithServer:request];

3. Device Discovery
The hospitality framework will only discover devices that the current user has
credentials for, so applications should not initiate a scan prior to downloading
credentials.

Discvory is done by first creating a TRDiscoveryRequest and then asking the 
framework to initiate the discovery.

a) Create a discovery request

TRDiscoveryRequest* discoveryRequest = [TRDiscoveryRequest discoveryRequest];
discoveryRequest.nearbyDevicesChangedCallback = ^(TRDiscoveryRequest* request, NSArray* listOfDevices)
{
};

b) Initiate the discovery
[[TRFramework sharedFramework] startDiscovery:discoveryRequest];


4. Open a device
After scanning for devices with the discovery methods above, you can open a device
with the following framework call:

[[TRFramework sharedFramework] requestOpen:device pinCode:pinCode completionBlock:^(TRDevice *device, BOOL success, NSError *error)
{

}
frameworkReadyBlock:^(void)
{
}];