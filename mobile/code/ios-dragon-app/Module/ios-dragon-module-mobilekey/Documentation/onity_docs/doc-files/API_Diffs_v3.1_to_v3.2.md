TRFramework iOS API Diffs - v3.1 to v3.2
------------------------------------------------

1. TROwner: 
New Properties:

@property (nonatomic, readonly, nonnull) NSNumber *meteringRequired;
@property (nonatomic, readonly, nonnull) NSNumber *isInventoryOwner;

2. TROwnerData:
New Properties:

@property (nonatomic, readonly, nonnull) NSNumber *meteringRequired;
@property (nonatomic, readonly, nonnull) NSNumber *isInventoryOwner;

3. TRServer

New Methods:

- (void) downloadMeterings:(NSManagedObjectContext*)context
                          completion:(TRArrayResponseHandler)completion;

- (void) uploadInstallAssignmentDevice:(TRDeviceEntity*)device
                                                  context:(NSManagedObjectContext*)context
                                            completion:(TRErrorResponseHandler)completion;

New constant:
#define METERING_ENDPOINT @"Metering"

New Enums:
typedef void (^TRArrayResponseHandler)(NSError* error, NSArray* response);

4. TRFrameworkErrors

New Error Codes:

TRFrameworkErrorTransferNotAllowed              = 0x31,
TRFrameworkErrorLicenseNotFound                 = 0x32,

5. TRFramework

New Methods: 

- (void) listMeterings:(nonnull void (^)(NSError* _Nullable error, NSArray<TRMetering*>* _Nullable listOfMeterings))callback


6. (NEW Class) TRMetering











