//
//  BVSubmittedPhoto.h
//  BVSDK
//
//  Copyright © 2018 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVPhoto.h>
#import <BVSDK/BVSubmittedType.h>

@interface BVSubmittedPhoto : BVSubmittedType

@property(nonnull) BVPhoto *photo;

@end
