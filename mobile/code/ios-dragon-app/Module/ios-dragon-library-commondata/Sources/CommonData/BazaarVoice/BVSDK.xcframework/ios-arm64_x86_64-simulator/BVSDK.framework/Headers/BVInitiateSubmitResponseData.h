//
//  BVInitiateSubmitResponseData.h
//  BVSDK
//
//  Copyright © 2019 Bazaarvoice. All rights reserved.
//

#import <BVSDK/BVSubmittedType.h>
#import <BVSDK/BVInitiateSubmitFormData.h>
#import <BVSDK/BVProduct.h>

@interface BVInitiateSubmitResponseData : BVSubmittedType

@property(nonnull) NSDictionary *products;
@property(nullable) NSString *userid;

@end
