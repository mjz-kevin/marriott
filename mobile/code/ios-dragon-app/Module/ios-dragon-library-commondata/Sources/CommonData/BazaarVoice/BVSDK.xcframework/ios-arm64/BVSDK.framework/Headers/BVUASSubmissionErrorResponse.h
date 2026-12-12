//
//  BVUASSubmissionErrorResponse.h
//  BVSDK
//
//  Copyright © 2017 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionErrorResponse.h>
#import <BVSDK/BVSubmittedUAS.h>
#import <Foundation/Foundation.h>

/// Failed UAS submission response
@interface BVUASSubmissionErrorResponse
    : BVSubmissionErrorResponse <BVSubmittedUAS *>
@end
