package com.marriott.mrt.core.target;


import com.adobe.marketing.mobile.target.TargetRequest;

/**
 * Class ties  feature flag and response of the request together and sends back to caller.
 */
public class FeatureFlagTargetRequest extends TargetRequest {

    public FeatureFlagTargetRequest(final String name, final FeatureCallback featureCallback) {
        super(name, null, null, s -> featureCallback.onFeatureFlagReceived(name, s));
    }
}