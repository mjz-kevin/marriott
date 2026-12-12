//
//  BVQuestionSubmissionErrorResponse.h
//  BVSDK
//
//  Copyright © 2016 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionErrorResponse.h>
#import <BVSDK/BVSubmittedQuestion.h>
#import <Foundation/Foundation.h>

/// Failed question submission response.
@interface BVQuestionSubmissionErrorResponse
    : BVSubmissionErrorResponse <BVSubmittedQuestion *>
@end
