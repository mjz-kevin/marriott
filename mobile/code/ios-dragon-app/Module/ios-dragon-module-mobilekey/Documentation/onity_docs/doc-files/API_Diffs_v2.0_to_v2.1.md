TRFramework iOS API Diffs - v2.0 to v2.1
----------------------------------------

1. TRDevice.h

New Properties:

@property (nonatomic, strong, readonly, nullable)   NSNumber*   latitude;
@property (nonatomic, strong, readonly, nullable)   NSNumber*   longitude;

New Methods:

- (TRDeviceConnectionState) connectionState;

- (NSTimeInterval) lastActionActiveDuration;

- (NSTimeInterval) lastActionConnectDuration;

- (NSTimeInterval) lastActionUserIntentDuration;

- (nullable NSString*) sessionStateOnIntent;


2. TRKeychain.h

Deprecated methods:

+ (void) clearKeychain DEPRECATED_ATTRIBUTE;

3. TRFramework.h

New constants:

extern NSString * __nonnull const TRFrameworkConfigBrokerCommSetupTimeout;
extern NSString * __nonnull const TRFrameworkConfigBrokerConnectTimeout;
extern NSString * __nonnull const TRFrameworkConfigBrokerConnectAttempts;

extern NSTimeInterval const kTRFrameworkDefaultBrokerCommSetupTimeout;
extern NSUInteger const kTRFrameworkDefaultBrokerConnectAttempts;

Deprecated Constants:

extern NSString * __nonnull const TRFrameworkConfigDeviceCommTimeout DEPRECATED_ATTRIBUTE; // Replace by TRFrameworkConfigBrokerCommSetupTimeout

New properties:

@property (nonatomic, assign) NSTimeInterval defaultBrokerCommSetupTimeoutInterval;
@property (nonatomic, assign) NSTimeInterval defaultBrokerConnectTimeoutInterval;
@property (nonatomic, assign) NSUInteger defaultBrokerConnectAttempts;

Deprecated properties:

@property (nonatomic, assign) NSTimeInterval defaultBluetoothTimeoutInterval DEPRECATED_ATTRIBUTE;

New Methods:

+ (nullable NSError*) resetSharedFramework:(BOOL)clearKeychain;
