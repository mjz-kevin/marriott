//
//  DKReadConfigRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 11/14/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

NS_ASSUME_NONNULL_BEGIN

/**
 A request to perform a Read Config operation on a DirectKey™ module
 
 To instantiate this object use the base class init:
 @code
 
 TRDevice* device = [self getSelectedDevice]; //A TRDevice obtained from a discovery
 NSString* pinCode = @"a user pin code";
 
 DKOperationAuthentication* operationAuthentication = [DKOperationAuthentication userPin:pinCode];
 DKReadConfigRequest* request = [[DKReadConfigRequest alloc] init:device authentication:operationAuthentication];
 
 @endcode
 */
@interface DKReadConfigRequest : DKOperationRequest

@end

NS_ASSUME_NONNULL_END
