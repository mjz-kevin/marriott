//
//  TRLocationProvider.h
//  TRFramework
//
//  Created by Ryan DeVore on 9/21/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <CoreLocation/CoreLocation.h>

/**
 This interface abstracts the task of gathering a location for TRFramework.
 Because location services often require user interaction and have many
 application specific impacts, it is up to TRFramework consumers to provide the
 location.

 Location (if available), is attached to tracking audit records, so if in use,
 implementors should make sure a reasonable location is obtained prior to
 performing an openDevice command.

 _Author Ryan DeVore_<br>
 _Since 1.0.0_
 */
@protocol TRLocationProvider <NSObject>

@required

/**
 @return a `CLLocation` object that will be used to attach to a Key Device Activity record
 */
- (nullable CLLocation*) currentLocation;

@end
