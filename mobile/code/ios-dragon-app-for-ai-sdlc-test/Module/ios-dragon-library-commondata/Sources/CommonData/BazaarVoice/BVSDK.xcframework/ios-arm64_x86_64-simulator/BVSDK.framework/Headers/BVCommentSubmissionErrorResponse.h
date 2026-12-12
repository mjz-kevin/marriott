//
//  BVCommentSubmissionErrorResponse.h
//  BVSDK
//
//  Copyright © 2017 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionErrorResponse.h>
#import <BVSDK/BVSubmittedComment.h>

@interface BVCommentSubmissionErrorResponse
    : BVSubmissionErrorResponse <BVSubmittedComment *>
@end
