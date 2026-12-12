//
//  TRSyncGeoLocationProvider.h
//  TRFramework
//
//  Created by Ryan DeVore on 2/23/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <CoreLocation/CoreLocation.h>
#import <TRFramework/TRLocationProvider.h>

/**
 Delegate callback used to deliver a geofence radius to a sync request
 */
@protocol TRSyncGeoLocationProvider <NSObject, TRLocationProvider>

@required

/**
 @return a radius in meters
 */
- (nonnull NSNumber*) syncRadius;

@end
