package com.marriott.mrt.core.network.services.adobe_target.request;

public interface AdobeTargetBatchCallback {

    void onTargetResponseReceived(String targetName, String value);
}
