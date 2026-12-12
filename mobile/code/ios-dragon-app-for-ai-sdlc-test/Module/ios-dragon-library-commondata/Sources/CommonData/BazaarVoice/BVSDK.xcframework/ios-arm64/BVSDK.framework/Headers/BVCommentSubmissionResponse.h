//
//  BVCommentSubmissionResponse.h
//  BVSDK
//
//  Copyright © 2017 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionResponse.h>
#import <BVSDK/BVSubmittedComment.h>

@interface BVCommentSubmissionResponse
    : BVSubmissionResponse <BVSubmittedComment *>
@end
