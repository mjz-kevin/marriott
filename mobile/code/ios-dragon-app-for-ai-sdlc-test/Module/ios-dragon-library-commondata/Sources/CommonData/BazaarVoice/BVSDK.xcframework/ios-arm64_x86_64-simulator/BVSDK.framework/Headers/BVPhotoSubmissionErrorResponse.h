//
//  BVPhotoSubmissionErrorResponse.h
//  BVSDK
//
//  Copyright © 2018 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmissionErrorResponse.h>
#import <BVSDK/BVSubmittedPhoto.h>

@interface BVPhotoSubmissionErrorResponse
    : BVSubmissionErrorResponse <BVSubmittedPhoto *>

@end
