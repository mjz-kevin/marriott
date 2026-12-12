TRFramework iOS API Diffs - v1.5 to v1.6
------------------------------------

1. TRFramework.h

- (void) pingServer:(nonnull void (^)(NSError* _Nullable error, NSDictionary* _Nullable serverResponse, NSNumber* _Nonnull duration))callback;

@property (nonatomic, readonly, nullable) TRHostSession* activeHostSession;

2. TRDevice.h

New Properties:

@property (assign, readonly) BOOL hasActiveHostSession;

New Methods:

- (BOOL) hasPermission;

3. TRDiscoveryRequest.h

New Constants:

extern NSInteger const kTRDiscoveryRequestDefaultRssiOutOfRangeFilterLevel;

New Properties:

@property (nonatomic, strong, nullable) NSNumber*         rssiOutOfRangeFilterLevel;
@property (nonatomic, strong, nullable) NSNumber*         filterByPermission;

New Class Methods:

+ (nonnull NSNumber*) defaultRssiOutOfRangeFilterLevel;
+ (void) setDefaultRssiOutOfRangeFilterLevel:(nullable NSNumber*)value;

+ (nonnull NSNumber*) defaultFilterByPermission;
+ (void) setDefaultFilterByPermission:(nullable NSNumber*)value;

4. TRFrameworkErrors.h

TRFrameworkErrorHostCommandNotSupported         = 0x0A,

5. TRSyncRequest

New Properties:

@property (nonatomic, strong, readonly) NSDate*		syncEndTime;

New Methods:

- (NSTimeInterval) syncDuration;

6. TRHostSession.h (NEW FILE)
