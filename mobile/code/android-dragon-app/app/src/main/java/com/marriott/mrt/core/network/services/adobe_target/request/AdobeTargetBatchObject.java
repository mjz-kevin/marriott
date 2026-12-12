package com.marriott.mrt.core.network.services.adobe_target.request;

import com.adobe.marketing.mobile.target.TargetParameters;
import com.adobe.marketing.mobile.target.TargetRequest;
import com.marriott.mrt.core.util.AdobeUtils;

public class AdobeTargetBatchObject extends TargetRequest {

    public AdobeTargetBatchObject(final String targetName, final AdobeTargetBatchCallback adobeTargetBatchCallback) {
        super(targetName, new TargetParameters.Builder().parameters(AdobeUtils.mRequestDictionary).build(), null, s -> {
            if (adobeTargetBatchCallback != null) {
                adobeTargetBatchCallback.onTargetResponseReceived(targetName, s);
            }
        });
    }

    public AdobeTargetBatchObject(final String targetName, TargetParameters parameters,final AdobeTargetBatchCallback adobeTargetBatchCallback) {
        super(targetName, parameters, null, s -> {
            if (adobeTargetBatchCallback != null) {
                adobeTargetBatchCallback.onTargetResponseReceived(targetName, s);
            }
        });
    }
}
