//
//  DKAuthorizationAction.h
//  TRFramework
//
//  Created by Ryan DeVore on 5/20/24.
//  Copyright © 2024 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Enumeration describing the different types of credential authorization actions.

 _Author Ryan DeVore_
_Since 4.5.0_
*/
typedef NS_ENUM(NSUInteger, DKAuthorizationAction)
{
    /**
     The credential may be used for Primary Open.
    
     _Author Ryan DeVore_
     _Since 4.5.0_
     */
    DKAuthorizationActionPrimaryOpen,
    
    /**
     The credential may be used for Secondary Open.
    
     _Author Ryan DeVore_
     _Since 4.5.0_
     */
    DKAuthorizationActionSecondaryOpen,
    
    /**
     The credential may be used for both Primary and Secondary Open.
    
     _Author Ryan DeVore_
     _Since 4.5.0_
     */
    DKAuthorizationActionPrimaryAndSecondaryOpen,
  
};

/**
 Returns a human readable string for a given `DKAuthorizationAction` enum

 @return Non-null String representation of a `DKAuthorizationAction`
 
 _Author Ryan DeVore_
 _Since 4.5.0_
*/
NSString* _Nonnull DKAuthorizationActionToString(DKAuthorizationAction action);
