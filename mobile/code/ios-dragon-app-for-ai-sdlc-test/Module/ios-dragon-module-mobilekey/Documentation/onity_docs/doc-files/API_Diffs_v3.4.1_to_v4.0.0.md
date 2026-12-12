TRFramework iOS API Diffs - v3.4.1 to v4.0.0
--------------------------------------------
1. TRDiscoveryRequest

New instance properties:

@property (nonatomic, strong, nullable) NSNumber* includeOwnerPermissions;

New static properties:

+ (nullable NSNumber*) defaultIncludeOwnerPermissions;
+ (void) setDefaultIncludeOwnerPermissions:(nullable NSNumber*)value;

Deprecated block callbacks:
deviceShouldConnect
deviceShouldAuthenticate

Deprecated Properties:
pinCodeForAuthentication


2. New Classes 
	- DKCoreData
	- DKCredentialProtocolVersion
	- DKOperationAuthentication
	- DKOperationResponse
	- DKPrimaryOpenResponse
	- DKOperationRequest
	- DKPrimaryOpenRequest
	- DKAuditLogRecord
 	- DKReadAuditLogRequest
 	- DKReadAuditLogResponse
    - DKTracking
    - DKDownloadType
    - DKSecondaryOpenRequest
    - DKSecondaryOpenResponse
    - DKReadConfigRequest
    - DKReadConfigResponse
    - DKTimedAccess
    - DKWriteConfigRequest
    - DKWriteConfigResponse
    
3. TRFramework

New static methods:

+ (nonnull NSString*) buildBranch;
+ (nonnull NSString*) buildCommitHash;
+ (nonnull NSString*) buildDate;

New instance methods:
- (void) primaryOpen:(nonnull DKPrimaryOpenRequest*)request completionBlock:(nonnull DKPrimaryOpenBlock)callback;
- (BOOL) needsToSync;
- (void) readAuditLog:(nonnull DKReadAuditLogRequest*)request progressBlock:(nonnull DKReadAuditLogProgressBlock)progressBlock completionBlock:(nonnull DKReadAuditLogCompletionBlock)callback;
- (void) secondaryOpen:(DKSecondaryOpenRequest *)request completionBlock:(DKSecondaryOpenBlock)callback
- (void) readConfig:(nonnull DKReadConfigRequest*)request completionBlock:(nonnull DKReadConfigBlock)callback
- (void) writeConfig:(nonnull DKWriteConfigRequest*)request completionBlock:(nonnull DKWriteConfigBlock)callback;


Deprecated Methods
- (void) readBrokerConfig:(nonnull TRDevice*)device pinCode:(nonnull NSString*)pinCode completionBlock:(nonnull void (^)(TRBrokerConfig* _Nullable brokerConfig, NSError* _Nullable error))callback 
- (void) writeBrokerConfig:(nonnull TRDevice*)device pinCode:(nonnull NSString*)pinCode config:(nonnull TRBrokerConfig*)config completionBlock:(nonnull void (^)(NSError* _Nullable error))callback  
           
4. TRDevice
New instance methods:
- (BOOL) supportsMode6; 
- (BOOL) supportsMode7;
- (BOOL) supportsMode8;

New properties:
-(NSInteger) getAutomaticAuditLogReadCount;


5. TRBrokerConfig
New properties:
- (BOOL) timedAccessSupported;
- (BOOL) timedAccessEnabled;
- (NSUInteger) numberOfTimeslotsSupported;
- (NSArray<DKTimedAccess*>*) timedAccessList;
- (void) setTimedAccess:(nonnull DKTimedAccess*)timedAccess atIndex:(NSUInteger)index;
- (BOOL) moduleCodeSupported;
- (NSString *) moduleCode;
- (BOOL) accessCodeSupported;
- (BOOL) accessCodeRequired;
- (NSString *) accessCode;
- (BOOL) advancedBeaconingSupported;
- (UInt16) burstModeDuration;
- (UInt16) burstModeRate;
- (UInt8) burstTxPower;
- (UInt16) normalModeRate;
- (UInt8) normalTxPower;
- (UInt16) lowPowerModeRate;
- (UInt8) lowPowerTxPower;



















