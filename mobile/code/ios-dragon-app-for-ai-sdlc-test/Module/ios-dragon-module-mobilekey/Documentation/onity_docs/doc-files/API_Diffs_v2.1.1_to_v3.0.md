TRFramework iOS API Diffs - v2.1.1 to v3.0.0
--------------------------------------------

1. TRFramework.h

New Constants:

extern NSUInteger const kTRFrameworkBrokerAdvertisementConstant;
extern NSString * __nonnull const kTRFrameworkDefaultInventoryApiUrl;
extern NSUInteger const kTRFrameworkDefaultCredentialSyncFrequency;

New Methods:

- (BOOL) isInstallerModeEnabled;

@property (nonatomic, copy) NSString* inventoryUrl;

- (void) readBrokerConfig:(nonnull TRDevice*)device
                  pinCode:(nonnull NSString*)pinCode
          completionBlock:(nonnull void (^)(TRBrokerConfig* _Nullable brokerConfig, NSError* _Nullable error))callback;

- (void) writeBrokerConfig:(nonnull TRDevice*)device
                   pinCode:(nonnull NSString*)pinCode
                    config:(nonnull TRBrokerConfig*)config
           completionBlock:(nonnull void (^)(NSError* _Nullable error))callback;

- (void) listDeviceNames:(nonnull TROwner*)owner completionBlock:(nonnull void (^)(NSArray<TRDeviceName*>* _Nonnull listOfDeviceNames))callback;

- (void) listFirmwareSets:(nonnull void (^)(NSArray<TRFirmwareSet*>* _Nonnull listOfFirmwareSets))callback;

- (void) installDevice:(nonnull TRDeviceInstallRequest*)request
               pinCode:(nonnull NSString*)pinCode
         progressBlock:(nonnull void (^)(TRDeviceInstallRequest* _Nonnull request))progressCallback
       completionBlock:(nonnull void (^)(TRDeviceInstallRequest* _Nonnull request, NSError* _Nullable error))callback;

- (void) cancelInstall:(nonnull TRDeviceInstallRequest*)request;

- (void) flashFirmware:(nonnull TRDeviceFlashRequest*)request
               pinCode:(nonnull NSString*)pinCode
         progressBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request))progressCallback
       completionBlock:(nonnull void (^)(TRDeviceFlashRequest* _Nonnull request, NSError* _Nullable error))callback;

- (void) cancelFlash:(nonnull TRDeviceFlashRequest*)request;

- (nullable NSString*) localDeviceSystemCode;
- (nullable TROwner*) localDeviceOwner;

New properties:

@property (nonatomic, assign) BOOL autoSyncEnabled;
@property (nonatomic, assign) NSUInteger credentialSyncFrequency;

Deleted Deprecated Properties and Methods:

@property (nonatomic, assign) NSTimeInterval defaultBluetoothTimeoutInterval DEPRECATED_ATTRIBUTE;
@property (nonatomic, readonly, nullable) TRDevice* activeDevice DEPRECATED_ATTRIBUTE; // Always returns nil, use activeDevices
@property (nonatomic, readonly, nullable) TRHostSession* activeHostSession DEPRECATED_ATTRIBUTE; // Always returns nil, use activeHostSessions
extern NSString * __nonnull const TRFrameworkConfigBluetoothPowerAlert DEPRECATED_ATTRIBUTE; // Unused by the framework

@end

// Request that the lock be opened.
- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
     completionBlock:(nonnull void (^)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error))callback
frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

// Request that the lock be opened.
- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
   updateRtcIfNeeded:(BOOL)updateRtcIfNeeded
     completionBlock:(nonnull void (^)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error))callback
 frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

// Request that the lock time be updated. This call involves a round trip to the server so should not
// be attempted unless network coverage is available.
- (void) remoteUpdateRtc:(nonnull TRDevice*)device
         completionBlock:(nonnull TRDeviceOperationBlock)callback
     frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

2. TRFrameworkErrors.h

New Error Codes:

TRFrameworkErrorPostFlashDiscoveryFailed = 0x0E,
TRFrameworkErrorPostFlashVersionCheckFailed = 0x0F,

3. TRDevice.h

New Methods:

- (BOOL) isKeyDevicePermission;
- (BOOL) isKeyOwnerPermission;
- (BOOL) hasKeyDevicePermission;
- (BOOL) hasKeyOwnerPermission;
- (nullable NSNumber*) rmsEventCounter;
- (nullable NSData*) rmsEncryptedEventData;
- (nonnull NSNumber*) authCookieNumber;

New Properties:

- (nullable NSString*) brokerSystemCode;

4. (NEW Class) TRBrokerConfig

5. (NEW Class) TRDeviceInstallRequest

6. (NEW Class) TRDeviceFlashRequest

7. (NEW Class) TRComponentVersion 

8. (NEW Class) TRFirmwareSet

9. (NEW Class) TRFirmwareImage

10. (NEW Class) TRFlashImageProgress




