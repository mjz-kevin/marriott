//
//  AnswerSubmissionErrorResponse.h
//  BVSDK
//
//  Copyright © 2016 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionErrorResponse.h>
#import <BVSDK/BVSubmittedAnswer.h>
#import <Foundation/Foundation.h>

/// Failed answer submission response.
@interface BVAnswerSubmissionErrorResponse
    : BVSubmissionErrorResponse <BVSubmittedAnswer *>
@end
