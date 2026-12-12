TRFramework iOS API Diffs - v1.6 to v2.0
----------------------------------------

1. TRDevice.h

New Enums:

typedef NS_ENUM(NSUInteger, TRDeviceConnectionState)
{
    TRDeviceConnectionStateDisconnected,
    TRDeviceConnectionStateConnecting,
    TRDeviceConnectionStateConnected,
    TRDeviceConnectionStateAuthenticating,
    TRDeviceConnectionStateAuthenticated,
    TRDeviceConnectionStateAuthenticatingOther,
    TRDeviceConnectionStateAuthenticatedOther,
    TRDeviceConnectionStateDisconnecting,
};

New C Methods:

NSString* _Nonnull TRDeviceConnectionStateToString(TRDeviceConnectionState state);

New Properties:

@property (nonatomic, copy, readonly, nonnull)      NSString*   setId;
@property (nonatomic, strong, readonly, nonnull)    NSDictionary<NSString*, NSString*>* metaData;

New Methods:

- (TRDeviceConnectionState) connectionState;

- (NSTimeInterval) lastActionActiveDuration;

- (NSTimeInterval) lastActionConnectDuration;

- (NSTimeInterval) lastActionUserIntentDuration;

- (nullable NSString*) sessionStateOnIntent;


2. TRDiscoveryRequest.h

New Block Declarations:

typedef void (^TRDiscoveryRequestScanStartedBlock)(TRDiscoveryRequest* _Nonnull request);
typedef void (^TRDiscoveryRequestScanEndedBlock)(TRDiscoveryRequest* _Nonnull request);
typedef void (^TRDiscoveryRequestNearbyDevicesChangedBlock)(TRDiscoveryRequest* _Nonnull request, NSArray<TRDevice*>* _Nonnull listOfDevices);
typedef void (^TRDiscoveryRequestErrorEncounteredBlock)(TRDiscoveryRequest* _Nonnull request, BOOL discoveryHalted, NSError* _Nonnull error);
typedef void (^TRDiscoveryRequestDeviceEnteredIntentRegionBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);
typedef void (^TRDiscoveryRequestDeviceExitedIntentRegionBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);
typedef BOOL (^TRDiscoveryRequestShouldConnectBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);
typedef BOOL (^TRDiscoveryRequestShouldAuthenticateBlock)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

Updated Block Properties:

@property (nonatomic, copy, nullable) TRDiscoveryRequestScanStartedBlock discoveryStartedCallback;
@property (nonatomic, copy, nullable) TRDiscoveryRequestNearbyDevicesChangedBlock nearbyDevicesChangedCallback;
@property (nonatomic, copy, nullable) TRDiscoveryRequestScanEndedBlock discoveryEndedCallback;
@property (nonatomic, copy, nullable) TRDiscoveryRequestErrorEncounteredBlock errorEncounteredCallback;
@property (nonatomic, copy, nullable) TRDiscoveryRequestDeviceEnteredIntentRegionBlock deviceEnteredIntentRegion;
@property (nonatomic, copy, nullable) TRDiscoveryRequestDeviceExitedIntentRegionBlock deviceExitedIntentRegion;

New Block Properties:

@property (nonatomic, copy, nullable) TRDiscoveryRequestShouldConnectBlock deviceShouldConnect;
@property (nonatomic, copy, nullable) TRDiscoveryRequestShouldAuthenticateBlock deviceShouldAuthenticate;

New properties:

@property (nonatomic, strong, nullable) NSNumber*         clearOutOfRangeDevices;

@property (nonatomic, copy, nullable) NSString* pinCodeForAuthentication;

3. TROwner.h

New Properties:

@property (nonatomic, readonly, nonnull) NSString *webUrl;

New Methods:

- (nonnull NSArray<NSString*>*)imageNames;

- (nullable UIImage*) loadImage:(nonnull NSString*)name;

- (void) invalidateLogo;

- (void) deleteLogo;

- (void) invalidateImage:(nonnull NSString*)imageName;

- (void) deleteImage:(nonnull NSString*)imageName;


4. TRFrameworkError.h

Deprecated Error Codes:

TRFrameworkErrorInvalidAuthCode __attribute__((deprecated))                = 0x02,
TRFrameworkErrorDiscoveryActive __attribute__((deprecated))                = 0x05,
TRFrameworkErrorCredentialSyncFailure __attribute__((deprecated))          = 0x10,
TRFrameworkErrorCredentialsInvalidated __attribute__((deprecated))         = 0x20,

New Error Codes:

TRFrameworkErrorUserCancelled                    = 0x0B,
TRFrameworkErrorDeviceCommandPending             = 0x0C,
TRFrameworkErrorInsufficientKeychainPermissions  = 0x0D,

5. TRFramework.h

New Constants:

extern NSString * __nonnull const TRFrameworkConfigBrokerMessageTimeout;
extern NSString * __nonnull const TRFrameworkBluetoothStateChangedNotification;
extern NSTimeInterval const kTRFrameworkDefaultBrokerMessageTimeout;

New Block Declarations:

typedef void (^TRDeviceOperationBlock)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error);
typedef void (^TRDeviceBlock)(TRDevice* _Nonnull device);

New properties:

@property (nonatomic, assign) NSTimeInterval defaultBrokerMessageTimeoutInterval;

Updated Methods:

- (nonnull NSArray<TRLogEntry*>*) listDebugLogs:(nullable NSNumber*)offset limit:(nullable NSNumber*)limit;
    
New Methods:

- (void) requestOpen:(nonnull TRDevice*)device
			 pinCode:(nonnull NSString*)pinCode
	 completionBlock:(nonnull TRDeviceOperationBlock)callback;

- (void) requestOpen:(nonnull TRDevice*)device
			 pinCode:(nonnull NSString*)pinCode
   updateRtcIfNeeded:(BOOL)updateRtcIfNeeded
	 completionBlock:(nonnull TRDeviceOperationBlock)callback;

- (void) remoteUpdateRtc:(nonnull TRDevice*)device
		 completionBlock:(nonnull TRDeviceOperationBlock)callback;

- (nonnull NSArray<TRDevice*>*) activeDevices;

- (nonnull NSArray<TRHostSession*>*) activeHostSessions;

- (BOOL) cancelRequest:(nonnull TRDevice*)device completionBlock:(nonnull TRDeviceBlock)callback;
    
- (nullable NSNumber*) currentBluetoothState;
    
- (void) clearClientMetaData;

- (nonnull NSDictionary<NSString*, NSString*>*) getAllClientMetaData;

- (nullable NSString*) getClientMetaDataValue:(nonnull NSString*)key;

- (void) setClientMetaDataValue:(nonnull NSString*)key value:(nonnull NSString*)value;

- (void) clearClientMetaDataValue:(nonnull NSString*)key;

Deprecated Properties:

@property (nonatomic, readonly, nullable) TRDevice* activeDevice DEPRECATED_ATTRIBUTE;
@property (nonatomic, readonly, nullable) TRHostSession* activeHostSession DEPRECATED_ATTRIBUTE;

Deprecated Constants:

extern NSString * __nonnull const TRFrameworkConfigBluetoothPowerAlert DEPRECATED_ATTRIBUTE; // Unused by the framework

Deprecated Methods:

- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
     completionBlock:(nonnull void (^)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error))callback
frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

- (void) requestOpen:(nonnull TRDevice*)device
             pinCode:(nonnull NSString*)pinCode
   updateRtcIfNeeded:(BOOL)updateRtcIfNeeded
     completionBlock:(nonnull void (^)(TRDevice* _Nonnull device, BOOL success, NSError* _Nullable error))callback
 frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

- (void) remoteUpdateRtc:(nonnull TRDevice*)device
         completionBlock:(nonnull TRDeviceOperationBlock)callback
     frameworkReadyBlock:(nullable void(^)(void))frameworkReadyCallback DEPRECATED_ATTRIBUTE;

