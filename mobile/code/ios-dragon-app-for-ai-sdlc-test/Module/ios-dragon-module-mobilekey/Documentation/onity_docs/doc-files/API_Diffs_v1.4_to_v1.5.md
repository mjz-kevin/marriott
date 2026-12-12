TRFramework iOS API Diffs - v1.4 to v1.5
------------------------------------

1. All Headers - Nullability contracts added to all public interfaces to make Swift integration easier.

2. TRDevice.h

@property (nonatomic, readonly, nonnull) NSString*   cardCategoryName;
@property (nonatomic, readonly, nonnull) NSString*   cardCategoryDescription;
@property (assign, readonly) BOOL isWithinIntentRegion;
@property (assign, readonly) BOOL didEnterIntentRegion;
@property (assign, readonly) BOOL didExitIntentRegion;

// Gets the Owner of this device
- (nullable TROwner*) getOwner;

2. TRDiscoveryRequest.h

New callbacks:

//Callback when a device has crossed the 'Intent to Open' region, can be nil.
@property (nonatomic, copy, nullable) void (^deviceEnteredIntentRegion)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

//Callback when a device has crossed out of the 'Intent to Open' region, can be nil.
@property (nonatomic, copy, nullable) void (^deviceExitedIntentRegion)(TRDiscoveryRequest* _Nonnull request, TRDevice* _Nonnull device);

New Constants:

extern NSInteger const kTRDiscoveryRequestDefaultRssiOutOfRangeFilterLevel;
extern float const kTRDiscoveryRequestDefaultRssiAverageParam;
extern NSTimeInterval const kTRDiscoveryRequestDefaultOutOfRangeTimeout;
extern BOOL const kTRDiscoveryRequestDefaultAllowDupBeacons;
extern float const kTRDiscoveryRequestDefaultIntentToOpenRssi;
extern NSTimeInterval const kTRDiscoveryRequestDefaultIntentToOpenTime;

Changed Constants:

extern NSTimeInterval const kTRDiscoveryRequestDefaultUpdateFrequency;

New properties:

@property (nonatomic, strong, nullable) NSNumber*         rssiOutOfRangeFilterLevel;
@property (nonatomic, strong, nullable) NSNumber*         allowDuplicateBeacons;
@property (nonatomic, strong, nullable) NSNumber*         intentToOpenRssi;
@property (nonatomic, strong, nullable) NSNumber*         intentToOpenTime;

New Class Methods:

+ (nonnull NSNumber*) defaultRssiFilterLevel;
+ (void) setDefaultRssiFilterLevel:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultRssiOutOfRangeFilterLevel;
+ (void) setDefaultRssiOutOfRangeFilterLevel:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultRssiAverageParam;
+ (void) setDefaultRssiAverageParam:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultOutOfRangeTimeout;
+ (void) setDefaultOutOfRangeTimeout:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultUpdateFrequency;
+ (void) setDefaultUpdateFrequency:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultAllowDupBeacons;
+ (void) setDefaultAllowDupBeacons:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultIntentToOpenRssi;
+ (void) setDefaultIntentToOpenRssi:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultIntentToOpenTime;
+ (void) setDefaultIntentToOpenTime:(nullable NSNumber*)value;



3. NSError

@interface NSError (TRFramework)

- (TRFrameworkError) trErrorCode;

@end

4. New Classes

a. TROwner.h
b. TRKeychain.h

5. TRFramework.h

New Methods:

- (void) countAuthorizedDevices:(nonnull void (^)(NSUInteger count))callback;
- (void) listAuthorizedDevices:(nullable NSNumber*)offset limit:(nullable NSNumber*)limit callback:(nonnull void (^)(NSArray* _Nonnull listOfDevices, NSError* _Nullable error))callback;
- (void) listOwners:(nonnull void (^)(NSArray* _Nonnull listOfOwners, NSError* _Nullable error))callback;
- (BOOL) isDebugLoggingEnabled;
- (void) logDebug:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logInfo:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logWarn:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logError:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
+ (BOOL) checkKeychainAccessLevel;


