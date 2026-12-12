package com.marriott.mrt.core.target;

public interface FeatureCallback {

    void onFeatureFlagReceived(String featureFlag, String value);
}
