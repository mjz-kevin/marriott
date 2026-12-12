TRFramework iOS API Diffs - v3.0.3 to v3.0.4
--------------------------------------------

1. TRFramework.h

New Methods:

Payload Update:

- (void) updatePayload:(nonnull TRPayloadRequest*)request
        pinCode:(nonnull NSString*)pinCode
        completionBlock:(nonnull void (^)(TRPayloadRequest* _Nonnull request, NSError* _Nullable error))callback;
        
Autosync Callback:

// Notification posted when an AutoSync is finished.
// Applications can use this to listen for error object in Autosync.
//
// Notification object is a NSError.
extern NSString * __nonnull const  TRFrameworkAutoSyncEndedNotification;
        

