TRFramework iOS API Diffs - v3.2 to v3.4
----------------------------------------

1. New Classes 
	- DKCoreData

2. TRFramework

New static methods:

+ (nonnull NSString*) buildBranch;
+ (nonnull NSString*) buildCommitHash;
+ (nonnull NSString*) buildDate;

- (void) logDebug:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logInfo:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logWarn:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;
- (void) logError:(nonnull NSString*)category action:(nonnull NSString*)action duration:(nullable NSNumber*)duration deviceSerialNumber:(nullable NSNumber*)deviceSerialNumber message:(nonnull NSString*)message otherContext:(nullable NSString*)otherContext;



3. TRSyncRequest

New constants:

extern NSString * __nonnull const TRSyncNotificationKeySyncRequest;
extern NSString * __nonnull const TRSyncNotificationKeyTriggeredFrom;

4. TRKeychain renamed to DKKeychain
