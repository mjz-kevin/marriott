//
//  BVReviewHighlightsResponse.h
//  BVSDK
//
//  Copyright © 2020 Bazaarvoice. All rights reserved.
// 

#import <Foundation/Foundation.h>
#import <BVSDK/BVReviewHighlights.h>

@interface BVReviewHighlightsResponse : NSObject

@property(nonnull) BVReviewHighlights *reviewHighlights;

- (nonnull instancetype)initWithApiResponse:(nonnull NSDictionary *)apiResponse;

@end
