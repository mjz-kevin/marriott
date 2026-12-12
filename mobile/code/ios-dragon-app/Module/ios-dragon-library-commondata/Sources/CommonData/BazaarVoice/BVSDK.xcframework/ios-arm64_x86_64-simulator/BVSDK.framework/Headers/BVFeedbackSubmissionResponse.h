//
//  BVFeedbackSubmissionResponse.h
//  BVSDK
//
//  Copyright © 2016 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionResponse.h>
#import <BVSDK/BVSubmittedFeedback.h>
#import <Foundation/Foundation.h>

@interface BVFeedbackSubmissionResponse
    : BVSubmissionResponse <BVSubmittedFeedback *>
@end
