//
//  BVReviewSubmissionResponse.h
//  BVSDK
//
//  Copyright © 2016 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionResponse.h>
#import <BVSDK/BVSubmittedReview.h>
#import <Foundation/Foundation.h>

/// Successful review submission response.
@interface BVReviewSubmissionResponse
    : BVSubmissionResponse <BVSubmittedReview *>
@end
