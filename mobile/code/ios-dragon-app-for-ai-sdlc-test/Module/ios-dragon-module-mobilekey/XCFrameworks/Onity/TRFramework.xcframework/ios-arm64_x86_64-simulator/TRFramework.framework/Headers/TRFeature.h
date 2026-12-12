//
//  TRFeature.h
//  TRFramework
//
//  Created by Ryan DeVore on 2/15/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Enumeration describing optional features of the DirectKey platform that have
 availability tied to the version of server that the framework is authorized against.

 @note Use `TRFeatureToString` to retrieve a string representation of the
 `TRFeature`
 
_Author Ryan DeVore_<br>
_Since 3.1.0_
*/
typedef NS_ENUM(NSUInteger, TRFeature)
{
    /**
     Beacon Logging - This determines whether or not the server supports
     Aggregate Health Data (ie - Beacon Logging).  When this feature is
     enabled, the framework has the capability to log beacons and upload them
     to the server.
    
     Callers need to set the ``TRDiscoveryRequest.beaconLoggingMode``
     parameter in order to use this functionality.
    
     _Since 3.1.0_
     */
    TRFeatureBeaconLogging,
    
    /**
     Geolocation Sync - This determines whether or not the server supports the
     geolocation based permissions sync.  When this feature is enabled, the
     framework has the capability to downloadp permissions based on GPS
     location.
     
     Callers need to implement `TRSyncGeoLocationProvider` and call
     ``TRFramework.syncGeolocationProvider`` in order to use this
     functionality.
     
      _Since 3.1.0_
     */
    TRFeatureGeolocationSync,
    
    /**
     Public Keys - This determines whether or not the server supports the
     public key download
     
     _Since 4.5.0_
     */
     TRFeaturePublicKeys,
    
    /**
     Binary Firmware Sets - This determines whether or not the server supports
     downloading binary firmware sets
     
     _Since 4.0.1_
     */
     TRFeatureBinaryFirmwareSets,
    
    /**
     AuthToken - This determines whether or not the server supports downloading a JWT used to
     authenticate with the DirectKey backend.
     
     _Since 4.3.1_
     */
    TRFeatureAuthToken,
};

/**
 Returns a human readable string for a given `TRFeature` enum

 @return Non-null String representation of a `TRFeature`
 
 _Author Ryan DeVore_
 _Since 3.1.0_
*/
NSString* _Nonnull TRFeatureToString(TRFeature feature);

