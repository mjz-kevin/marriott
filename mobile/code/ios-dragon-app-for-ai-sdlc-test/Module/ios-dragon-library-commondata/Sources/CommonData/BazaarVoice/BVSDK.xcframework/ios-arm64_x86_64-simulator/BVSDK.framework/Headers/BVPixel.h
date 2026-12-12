//
//  BVPixel.h
//  Bazaarvoice SDK
//
//  Copyright 2016 Bazaarvoice Inc. All rights reserved.
//

#import <Foundation/Foundation.h>

#import <BVSDK/BVAnalyticEvent.h> // All events implement for of BVAnalyticEvent

// Event types that can be tracked.
#import <BVSDK/BVConversionEvent.h>
#import <BVSDK/BVFeatureUsedEvent.h>
#import <BVSDK/BVImpressionEvent.h>
#import <BVSDK/BVInViewEvent.h>
#import <BVSDK/BVPageViewEvent.h>
#import <BVSDK/BVPersonalizationEvent.h>
#import <BVSDK/BVTransactionEvent.h>
#import <BVSDK/BVViewedCGCEvent.h>

/// Static class used to queue Conversion events
@interface BVPixel : NSObject

/**
 Adds the event to be queued for upload.

 @param event The type of <BVAnalyticEvent> to be tracked (e.g. BVPageViewEvent,
 BVImpressionEvent)
 */
+ (void)trackEvent:(nonnull id<BVAnalyticEvent>)event;

@end
