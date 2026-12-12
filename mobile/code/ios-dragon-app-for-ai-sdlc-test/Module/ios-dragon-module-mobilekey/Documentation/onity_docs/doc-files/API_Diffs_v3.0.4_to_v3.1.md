TRFramework iOS API Diffs - v3.0.4 to v3.1
------------------------------------------------

1. TRFramework

New Methods:

func hasFeature(_ feature: TRFeature) -> Bool

New Properties:

@property (nonatomic, strong, nullable) NSObject<TRSyncGeoLocationProvider>* syncGeolocationProvider;

2. New Enums
TRFeature
TRBeaconLoggingMode

3. TRDiscoveryRequest

New constant:
kTRDiscoveryRequestDefaultBeaconLoggingMode

New property:
@property (assign) TRBeaconLoggingMode beaconLoggingMode;

New methods:

+ (TRBeaconLoggingMode) defaultBeaconLoggingMode;
+ (void) setDefaultBeaconLoggingMode:(TRBeaconLoggingMode)value;

4. New Protocols

TRSyncGeoLocationProvider