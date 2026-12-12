//
//  ProductStatistics.h
//  BVSDK
//
//  Copyright © 2016 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVGenericConversationsResult.h>
#import <BVSDK/BVReviewStatistic.h>
#import <Foundation/Foundation.h>

/*
 Statistics about a product - included in `BVBulkRatingsResponse`.
 */
@interface BVProductStatistics : BVGenericConversationsResult

@property(nullable) NSString *productId;
@property(nullable) BVReviewStatistic *reviewStatistics;
@property(nullable) BVReviewStatistic *nativeReviewStatistics;

@end
